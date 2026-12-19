package priestprototype.relics;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import priestprototype.PriestPrototype;
import priestprototype.actions.CreateMirrorAction;
import priestprototype.core.RelicReplacementService;
import priestprototype.core.TemporaryHpService;
import priestprototype.util.TextureLoader;

public class UniversalChalice extends CustomRelic {
    public static final String ID = PriestPrototype.makeID("UniversalChalice");

    public UniversalChalice() {
        super(ID, TextureLoader.getTexture(PriestPrototype.relicPath("SacramentalChalice.png")),
                TextureLoader.getTexture(PriestPrototype.relicPath("SacramentalChaliceOutline.png")),
                RelicTier.BOSS, LandingSound.MAGICAL);
    }

    @Override public void onEquip() {
        // Never mutate player.relics here: the boss-relic screen can call this
        // while OverlayMenu is iterating that same list.
        RelicReplacementService.scheduleStarterReplacement();
    }

    @Override public void atTurnStart() {
        flash();
        TemporaryHpService.gain(AbstractDungeon.player, AbstractDungeon.player,
                3 + CreateMirrorAction.countLivingEnemies());
    }

    @Override public String getUpdatedDescription() { return DESCRIPTIONS[0]; }
    @Override public AbstractRelic makeCopy() { return new UniversalChalice(); }
}
