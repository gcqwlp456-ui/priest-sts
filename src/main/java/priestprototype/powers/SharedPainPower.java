package priestprototype.powers;

import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import priestprototype.PriestPrototype;

public class SharedPainPower extends AbstractPower {
    public static final String POWER_ID = PriestPrototype.makeID("SharedPainPower");
    private static final PowerStrings STRINGS = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public SharedPainPower(AbstractCreature owner, int amount) {
        ID = POWER_ID;
        name = STRINGS.NAME;
        this.owner = owner;
        this.amount = amount;
        type = PowerType.BUFF;
        loadRegion("rupture");
        updateDescription();
    }
    @Override public void updateDescription() { description = STRINGS.DESCRIPTIONS[0]; }
}
