package oops.potions;

import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.actions.common.ObtainPotionAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.shrines.WeMeetAgain;
import com.megacrit.cardcrawl.helpers.CardHelper;
import com.megacrit.cardcrawl.potions.DexterityPotion;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.ObtainPotionEffect;

import static oops.OopsAllEntropicBrewMod.makeID;

public class BrewOfDexterity extends BasePotion {
    // Modify this ID
    public static final String ID = makeID(BrewOfDexterity.class.getSimpleName());

    // Modify this color
    private static final Color LIQUID_COLOR = CardHelper.getColor(124, 253, 1);
    private static final Color HYBRID_COLOR = LIQUID_COLOR;

    public BrewOfDexterity() {
        super(ID, PotionRarity.COMMON, PotionSize.S, LIQUID_COLOR, HYBRID_COLOR, null);
    }

    @Override
    public void use(AbstractCreature target) {
        int i;
        if (AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) {
            for(i = 0; i < AbstractDungeon.player.potionSlots; ++i) {
                // Modify this potion
                this.addToBot(new ObtainPotionAction(new DexterityPotion()));
            }
        } else if (AbstractDungeon.player.hasRelic("Sozu")) {
            AbstractDungeon.player.getRelic("Sozu").flash();
        } else for (i = 0; i < AbstractDungeon.player.potionSlots; ++i) {
            // Modify this potion
            AbstractDungeon.effectsQueue.add(new ObtainPotionEffect(new DexterityPotion()));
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
