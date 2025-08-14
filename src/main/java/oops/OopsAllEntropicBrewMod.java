package oops;

import basemod.*;
import basemod.interfaces.*;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.backends.lwjgl.LwjglFileHandle;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.evacipated.cardcrawl.modthespire.Loader;
import com.evacipated.cardcrawl.modthespire.ModInfo;
import com.evacipated.cardcrawl.modthespire.Patcher;
import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.localization.*;
import oops.ui.LabeledToggleButton;
import oops.ui.PotionSpawnEnum;
import oops.potions.BasePotion;
import oops.util.GeneralUtils;
import oops.util.TextureLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.scannotation.AnnotationDB;

import java.io.IOException;
import java.util.*;

@SpireInitializer
public class OopsAllEntropicBrewMod implements
        EditStringsSubscriber,
        PostInitializeSubscriber {
    public static ModInfo info;
    public static String modID;
    static { loadModInfo(); }
    private static final String resourcesFolder = checkResourcesPath();
    public static final Logger logger = LogManager.getLogger(modID);
    public static ArrayList<String> bannedPotions = new ArrayList<>();

    private ModPanel settingsPanel;
    public static SpireConfig modConfig = null;
    private final float xPos;
    private static final String defaultLanguage = "eng";
    private int currentPage = 1;
    private int nextPage = -1;
    private static final int itemsPerPage = 8;

    public static String makeID(String id) {
        return modID + ":" + id;
    }

    public static void initialize() {
        new OopsAllEntropicBrewMod();
    }

    public OopsAllEntropicBrewMod() {
        this.xPos = 385.0F;
        BaseMod.subscribe(this);
        logger.info(modID + " subscribed to BaseMod.");

        try {
            Properties defaults = new Properties();
            for (PotionSpawnEnum.Configs config : PotionSpawnEnum.Configs.values()) {
                defaults.put(config.key, Boolean.toString(true));
            }
            defaults.put("BannedPotions", "");

            modConfig = new SpireConfig(modID, "Config", defaults);
            String bannedPotionsString = modConfig.getString("BannedPotions");
            if (bannedPotionsString != null && !bannedPotionsString.isEmpty()) {
                bannedPotions.addAll(Arrays.asList(bannedPotionsString.split(",")));
            }

        } catch (IOException e) {
            logger.warn("Error creating SpireConfig: " + e.getMessage());
        }
    }

    private void createPotionToggleButton(PotionSpawnEnum.Configs data, float yPosition) {
        boolean isEnabled = modConfig.getBool(data.key);

        if (!isEnabled && !bannedPotions.contains(data.brewId)) {
            bannedPotions.add(data.brewId);
        }

        LabeledToggleButton newButton = new LabeledToggleButton(
                data.displayName,
                null,
                xPos,
                yPosition,
                Color.CYAN,
                FontHelper.panelNameFont,
                isEnabled,
                this.settingsPanel,
                l -> {},
                button -> {
                    if (modConfig != null) {
                        boolean newState = !modConfig.getBool(data.key);
                        modConfig.setBool(data.key, newState);

                        if (!newState) {
                            if (!bannedPotions.contains(data.brewId)) {
                                bannedPotions.add(data.brewId);
                            }
                        } else {
                            bannedPotions.remove(data.brewId);
                        }
                        saveConfig();
                    }
                }
        );
        registerUIElement(newButton);
    }

    private void clearUIElements() {
        this.settingsPanel.getRenderElements().clear();
        this.settingsPanel.getUpdateElements().clear();
    }

    private void addNavigationButtons() {
        int totalPotions = PotionSpawnEnum.Configs.values().length;
        int totalPages = (int) Math.ceil((double) totalPotions / itemsPerPage);

        if (currentPage > 1) {
            ModLabeledButton prevPageBtn = new ModLabeledButton("Previous Page", 720.0F, 795.0F, Color.WHITE, Color.YELLOW, FontHelper.cardTitleFont, this.settingsPanel, (button) -> {
                renderPage(currentPage - 1);
            });
            registerUIElement(prevPageBtn);
        }

        if (currentPage < totalPages) {
            ModLabeledButton nextPageBtn = new ModLabeledButton("Next Page", 970.0F, 795.0F, Color.WHITE, Color.YELLOW, FontHelper.cardTitleFont, this.settingsPanel, (button) -> {
                renderPage(currentPage + 1);
            });
            registerUIElement(nextPageBtn);
        }
    }

    private void renderPage(int pageNumber) {
        this.nextPage = pageNumber;
    }

    private void doRenderPage(int pageNumber) {
        clearUIElements();
        currentPage = pageNumber;

        addNavigationButtons();

        PotionSpawnEnum.Configs[] allPotions = PotionSpawnEnum.Configs.values();
        int startIndex = (pageNumber - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, allPotions.length);

        float startingYPos = 680.0f;
        float yPosDecrement = 60.0f;

        for (int i = startIndex; i < endIndex; i++) {
            PotionSpawnEnum.Configs data = allPotions[i];
            float currentYPos = startingYPos - (yPosDecrement * (i - startIndex));
            createPotionToggleButton(data, currentYPos);
        }
    }

    @Override
    public void receivePostInitialize() {
        registerPotions();
        this.settingsPanel = new ModPanel();
        Texture badgeTexture = TextureLoader.getTexture(imagePath("badge.png"));
        BaseMod.registerModBadge(badgeTexture, info.Name, GeneralUtils.arrToString(info.Authors), info.Description, this.settingsPanel);

        doRenderPage(1);

        BaseMod.subscribe((PostUpdateSubscriber) () -> {
            if (nextPage != -1) {
                doRenderPage(nextPage);
                nextPage = -1;
            }
        });
    }

    private void registerUIElement(IUIElement elem) {
        this.settingsPanel.addUIElement(elem);
    }

    private void saveConfig() {
        try {
            String configString = String.join(",", bannedPotions);
            modConfig.setString("BannedPotions", configString);
            modConfig.save();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public static void registerPotions() {
        new AutoAdd(modID)
                .packageFilter(BasePotion.class)
                .any(BasePotion.class, (info, potion) -> {
                    BaseMod.addPotion(potion.getClass(), null, null, null, potion.ID, potion.playerClass);
                });
    }

    /*----------Localization----------*/
    private static String getLangString() { return Settings.language.name().toLowerCase(); }

    @Override
    public void receiveEditStrings() {
        loadLocalization(defaultLanguage);
        if (!defaultLanguage.equals(getLangString())) {
            try {
                loadLocalization(getLangString());
            }
            catch (GdxRuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadLocalization(String lang) {
        BaseMod.loadCustomStringsFile(PotionStrings.class,
                localizationPath(lang, "PotionStrings.json"));
    }

    public static String localizationPath(String lang, String file) { return resourcesFolder + "/localization/" + lang + "/" + file; }
    public static String imagePath(String file) { return resourcesFolder + "/images/" + file; }

    private static String checkResourcesPath() {
        String name = OopsAllEntropicBrewMod.class.getName();
        int separator = name.indexOf('.');
        if (separator > 0)
            name = name.substring(0, separator);

        FileHandle resources = new LwjglFileHandle(name, Files.FileType.Internal);

        if (!resources.exists()) {
            throw new RuntimeException("\n\tFailed to find resources folder; expected it to be at  \"resources/" + name + "\"." +
                    " Either make sure the folder under resources has the same name as your mod's package, or change the line\n" +
                    "\t\"private static final String resourcesFolder = checkResourcesPath();\"\n" +
                    "\tat the top of the " + OopsAllEntropicBrewMod.class.getSimpleName() + " java file.");
        }
        if (!resources.child("images").exists()) {
            throw new RuntimeException("\n\tFailed to find the 'images' folder in the mod's 'resources/" + name + "' folder; Make sure the " +
                    "images folder is in the correct location.");
        }
        if (!resources.child("localization").exists()) {
            throw new RuntimeException("\n\tFailed to find the 'localization' folder in the mod's 'resources/" + name + "' folder; Make sure the " +
                    "localization folder is in the correct location.");
        }

        return name;
    }

    private static void loadModInfo() {
        Optional<ModInfo> infos = Arrays.stream(Loader.MODINFOS).filter((modInfo)->{
            AnnotationDB annotationDB = Patcher.annotationDBMap.get(modInfo.jarURL);
            if (annotationDB == null)
                return false;
            Set<String> initializers = annotationDB.getAnnotationIndex().getOrDefault(SpireInitializer.class.getName(), Collections.emptySet());
            return initializers.contains(OopsAllEntropicBrewMod.class.getName());
        }).findFirst();
        if (infos.isPresent()) {
            info = infos.get();
            modID = info.ID;
        }
        else {
            throw new RuntimeException("Failed to determine mod info/ID based on initializer.");
        }
    }
}