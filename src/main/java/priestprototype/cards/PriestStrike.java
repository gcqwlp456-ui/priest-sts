package priestprototype.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import priestprototype.PriestPrototype;

public class PriestStrike extends PriestCard {
    public static final String ID = PriestPrototype.makeID("PriestStrike");
    public PriestStrike() {
        super(ID, 1, CardType.ATTACK, CardRarity.BASIC, CardTarget.ENEMY);
        baseDamage = 6;
        tags.add(AbstractCard.CardTags.STARTER_STRIKE);
    }
    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, damage, damageTypeForTurn), AbstractGameAction.AttackEffect.SLASH_DIAGONAL));
    }
    @Override public void upgrade() { if (!upgraded) { upgradeName(); upgradeDamage(3); } }
    @Override public AbstractCard makeCopy() { return new PriestStrike(); }
}
