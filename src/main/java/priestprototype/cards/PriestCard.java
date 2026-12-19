package priestprototype.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import priestprototype.PriestPrototype;
import priestprototype.character.PriestCharacter;

public abstract class PriestCard extends CustomCard {
    protected PriestCard(String id, int cost, CardType type, CardRarity rarity, CardTarget target) {
        super(id, strings(id).NAME, image(id), cost, strings(id).DESCRIPTION,
                type, PriestCharacter.Enums.PRIEST_COLOR, rarity, target);
    }
    protected PriestCard(String id, int cost, CardType type, CardRarity rarity, CardTarget target, boolean defaultArt) {
        super(id, strings(id).NAME, defaultArt ? defaultImage(type) : image(id), cost, strings(id).DESCRIPTION,
                type, PriestCharacter.Enums.PRIEST_COLOR, rarity, target);
    }
    private static CardStrings strings(String id) { return CardCrawlGame.languagePack.getCardStrings(id); }
    private static String image(String id) {
        int separator = id.indexOf(':');
        String localId = separator >= 0 ? id.substring(separator + 1) : id;
        return PriestPrototype.imagePath("cards/" + localId + ".png");
    }
    private static String defaultImage(CardType type) {
        String folder = type == CardType.ATTACK ? "attack" : type == CardType.POWER ? "power" : "skill";
        return PriestPrototype.imagePath("cards/" + folder + "/default.png");
    }
}
