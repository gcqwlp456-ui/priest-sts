package priestprototype.powers;

import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import priestprototype.PriestPrototype;

public class HeresyGospelPower extends AbstractPower {
    public static final String POWER_ID = PriestPrototype.makeID("HeresyGospelPower");
    private static final PowerStrings STRINGS = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);

    public HeresyGospelPower(AbstractCreature owner, int amount) {
        this.ID = POWER_ID;
        this.name = STRINGS.NAME;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        loadRegion("brutality");
        updateDescription();
    }
    @Override public void updateDescription() { description = STRINGS.DESCRIPTIONS[0]; }
}
