package priestprototype.potions;

import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import priestprototype.PriestPrototype;
import priestprototype.character.PriestCharacter;
import priestprototype.core.PriestPotionService;
import priestprototype.util.TextureLoader;

public final class MirrorHeartPotion extends BasePotion {
    public static final String ID = PriestPrototype.makeID("MirrorHeartPotion");
    public static final Color LIQUID = new Color(0.45f, 0.82f, 0.95f, 1.0f);

    public MirrorHeartPotion() {
        super(ID, 0, PotionRarity.RARE, PotionSize.HEART, LIQUID, null, null);
        playerClass = PriestCharacter.Enums.THE_PRIEST;
        isThrown = false;
        targetRequired = false;
        setSpotsImg(TextureLoader.getTexture(PriestPrototype.imagePath("potions/mirror_heart_mark.png")));
        spotsColor = Color.WHITE.cpy();
    }

    // Like other non-numeric potion effects, copy once even with Sacred Bark.
    @Override public int getPotency(int ascension) { return 0; }

    @Override public String getDescription() { return DESCRIPTIONS[0]; }

    @Override public void use(AbstractCreature target) {
        if (AbstractDungeon.getCurrRoom() != null && AbstractDungeon.getCurrRoom().monsters != null) {
            PriestPotionService.mirrorHeart(AbstractDungeon.player, AbstractDungeon.getCurrRoom().monsters.monsters);
        }
    }
}
