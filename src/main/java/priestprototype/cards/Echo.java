package priestprototype.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import priestprototype.PriestPrototype;
import priestprototype.actions.CreateMirrorAction;
import priestprototype.core.TemporaryHpService;
import priestprototype.monsters.MirrorMonster;

public class Echo extends PriestCard {
    public static final String ID = PriestPrototype.makeID("Echo");

    public Echo() {
        super(ID, 1, CardType.SKILL, CardRarity.BASIC, CardTarget.ENEMY);
        baseMagicNumber = magicNumber = 4;
    }

    @Override public boolean canUse(AbstractPlayer p, AbstractMonster m) {
        if (!super.canUse(p, m)) return false;
        if (m == null || m instanceof MirrorMonster) {
            cantUseMessage = "不能选择分身。";
            return false;
        }
        if (CreateMirrorAction.countLivingEnemies() >= CreateMirrorAction.MAX_LIVING_ENEMIES) {
            cantUseMessage = "场上敌人数量已达上限。";
            return false;
        }
        return true;
    }

    @Override public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new CreateMirrorAction(m));
        TemporaryHpService.gain(p, p, magicNumber);
    }

    @Override public void upgrade() { if (!upgraded) { upgradeName(); upgradeMagicNumber(2); } }
    @Override public AbstractCard makeCopy() { return new Echo(); }
}
