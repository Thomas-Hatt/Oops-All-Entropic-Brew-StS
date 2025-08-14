package oops.potions;

import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.actions.common.ObtainPotionAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.shrines.WeMeetAgain;
import com.megacrit.cardcrawl.helpers.CardHelper;
import com.megacrit.cardcrawl.potions.AncientPotion;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.ObtainPotionEffect;

import static oops.OopsAllEntropicBrewMod.makeID;

public class BrewOfAncients extends BasePotion {
    // Modify this ID
    public static final String ID = makeID(BrewOfAncients.class.getSimpleName());

    private static final Color LIQUID_COLOR = CardHelper.getColor(4,255, 248);
    private static final Color HYBRID_COLOR = LIQUID_COLOR;

    public BrewOfAncients() {
        super(ID, PotionRarity.UNCOMMON, PotionSize.FAIRY, LIQUID_COLOR, HYBRID_COLOR, null);

        // -- Character Specific --
        // playerClass = AbstractPlayer.PlayerClass.IRONCLAD;
        // labOutlineColor = Settings.RED_RELIC_COLOR;
    }

    @Override
    public void use(AbstractCreature target) {
        int i;
        if (AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) {
            for(i = 0; i < AbstractDungeon.player.potionSlots; ++i) {
                this.addToBot(new ObtainPotionAction(new AncientPotion()));
            }
        } else if (AbstractDungeon.player.hasRelic("Sozu")) {
            AbstractDungeon.player.getRelic("Sozu").flash();
        } else for (i = 0; i < AbstractDungeon.player.potionSlots; ++i) {
            AbstractDungeon.effectsQueue.add(new ObtainPotionEffect(new AncientPotion()));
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
