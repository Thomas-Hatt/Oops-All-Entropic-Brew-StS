package oops.potions;

import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.actions.common.ObtainPotionAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.shrines.WeMeetAgain;
import com.megacrit.cardcrawl.helpers.CardHelper;
import com.megacrit.cardcrawl.potions.AttackPotion;
import com.megacrit.cardcrawl.potions.BottledMiracle;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.ObtainPotionEffect;

import static oops.OopsAllEntropicBrewMod.makeID;

public class BrewOfMiracles extends BasePotion {
    // Modify this ID
    public static final String ID = makeID(BrewOfMiracles.class.getSimpleName());

    // Modify this color
    private static final Color LIQUID_COLOR = CardHelper.getColor(213, 185, 37);
    private static final Color HYBRID_COLOR = LIQUID_COLOR;

    public BrewOfMiracles() {
        super(ID, PotionRarity.COMMON, PotionSize.BOTTLE, LIQUID_COLOR, HYBRID_COLOR, null);

        // -- Character Specific --
        playerClass = AbstractPlayer.PlayerClass.WATCHER;
        labOutlineColor = Settings.PURPLE_RELIC_COLOR;
    }

    @Override
    public void use(AbstractCreature target) {
        int i;
        if (AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) {
            for(i = 0; i < AbstractDungeon.player.potionSlots; ++i) {
                // Modify this potion
                this.addToBot(new ObtainPotionAction(new BottledMiracle()));
            }
        } else if (AbstractDungeon.player.hasRelic("Sozu")) {
            AbstractDungeon.player.getRelic("Sozu").flash();
        } else for (i = 0; i < AbstractDungeon.player.potionSlots; ++i) {
            // Modify this potion
            AbstractDungeon.effectsQueue.add(new ObtainPotionEffect(new BottledMiracle()));
        }
    }

    public boolean canUse() {
        if (AbstractDungeon.actionManager.turnHasEnded && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) {
            return false;
        } else {
            return AbstractDungeon.getCurrRoom().event == null || !(AbstractDungeon.getCurrRoom().event instanceof WeMeetAgain);
        }
    }

    @Override
    public String getDescription() {
        return DESCRIPTIONS[0];
    }
}
