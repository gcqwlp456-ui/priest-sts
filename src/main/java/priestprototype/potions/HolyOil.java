package priestprototype.potions;

import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import priestprototype.PriestPrototype;
import priestprototype.character.PriestCharacter;
import priestprototype.core.PriestPotionService;
import priestprototype.util.TextureLoader;

public final class HolyOil extends BasePotion {
    public static final String ID = PriestPrototype.makeID("HolyOil");
    public static final Color LIQUID = new Color(1.0f, 0.78f, 0.25f, 1.0f);

    public HolyOil() {
        super(ID, 12, PotionRarity.COMMON, PotionSize.SPHERE, LIQUID, null, null);
        playerClass = PriestCharacter.Enums.THE_PRIEST;
        isThrown = false;
        targetRequired = false;
        setSpotsImg(TextureLoader.getTexture(PriestPrototype.imagePath("potions/holy_oil_mark.png")));
        spotsColor = Color.WHITE.cpy();
    }

    @Override public int getPotency(int ascension) { return 12; }

    @Override public String getDescription() {
        return DESCRIPTIONS[0] + potency + DESCRIPTIONS[1];
    }

    @Override public void use(AbstractCreature target) {
        PriestPotionService.holyOil(AbstractDungeon.player, potency);
    }
}
