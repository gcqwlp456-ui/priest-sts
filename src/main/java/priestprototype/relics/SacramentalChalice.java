package priestprototype.relics;

import basemod.abstracts.CustomRelic;
import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import priestprototype.PriestPrototype;
import priestprototype.util.TextureLoader;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import priestprototype.core.TemporaryHpService;

public class SacramentalChalice extends CustomRelic {
    public static final String ID = PriestPrototype.makeID("SacramentalChalice");
    public static final int TURN_START_TEMP_HP = 2;
    public static final int BATTLE_START_TEMP_HP = 6;
    private static Texture image() { return TextureLoader.getTexture(PriestPrototype.relicPath("SacramentalChalice.png")); }
    private static Texture outline() { return TextureLoader.getTexture(PriestPrototype.relicPath("SacramentalChaliceOutline.png")); }
    public SacramentalChalice() { super(ID, image(), outline(), RelicTier.STARTER, LandingSound.MAGICAL); }
    @Override public void loadLargeImg() {
        if (largeImg == null) {
            largeImg = ImageMaster.loadImage(PriestPrototype.relicPath("large/SacramentalChalice.png"));
        }
    }
    @Override public void atTurnStart() {
        flash();
        TemporaryHpService.gain(AbstractDungeon.player, AbstractDungeon.player, TURN_START_TEMP_HP);
    }
    @Override public void atBattleStart() {
        flash();
        TemporaryHpService.gain(AbstractDungeon.player, AbstractDungeon.player, BATTLE_START_TEMP_HP);
    }
    @Override public String getUpdatedDescription() { return DESCRIPTIONS[0]; }
    @Override public AbstractRelic makeCopy() { return new SacramentalChalice(); }
}
