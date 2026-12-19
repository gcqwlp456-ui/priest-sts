package priestprototype.powers;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.actions.common.ReducePowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.*;
import priestprototype.character.PriestCharacter;
import priestprototype.core.TemporaryHpService;

/** Priest adaptations keep native IDs so stacking, removal and copying agree. */
public class AdaptedBuffPower extends AbstractPower {
    public enum Kind {
        RITUAL(RitualPower.POWER_ID, "ritual"),
        PLATED_ARMOR(PlatedArmorPower.POWER_ID, "platedarmor"),
        CURL_UP(CurlUpPower.POWER_ID, "closeUp"),
        REGENERATE(RegenerateMonsterPower.POWER_ID, "regen"),
        METALLICIZE(MetallicizePower.POWER_ID, "armor");

        public final String powerId;
        final String region;
        Kind(String powerId, String region) { this.powerId = powerId; this.region = region; }
    }

    public final Kind kind;
    private boolean triggered;
    private String[] descriptions;

    public AdaptedBuffPower(AbstractCreature owner, Kind kind, int amount) {
        this(owner, kind, amount, true);
    }

    // Rendering is independent of combat callbacks, allowing headless regression tests.
    AdaptedBuffPower(AbstractCreature owner, Kind kind, int amount, boolean presentation) {
        this.owner = owner;
        this.kind = kind;
        this.ID = kind.powerId;
        this.amount = amount;
        this.type = PowerType.BUFF;
        if (presentation) {
            PowerStrings strings = CardCrawlGame.languagePack.getPowerStrings("priestprototype:Adapted" + kind.name());
            this.name = strings.NAME;
            this.descriptions = strings.DESCRIPTIONS;
            loadRegion(kind.region);
            updateDescription();
        }
    }

    public static AbstractPower adapt(AbstractCreature target, AbstractPower power) {
        if (!(target instanceof PriestCharacter) || power == null || power instanceof AdaptedBuffPower) return power;
        // Exact native classes only: do not replace another mod's subclasses/hidden state.
        Class<?> type = power.getClass();
        Kind kind = type == RitualPower.class ? Kind.RITUAL
                : type == PlatedArmorPower.class ? Kind.PLATED_ARMOR
                : type == CurlUpPower.class ? Kind.CURL_UP
                : type == RegenerateMonsterPower.class ? Kind.REGENERATE
                : type == MetallicizePower.class ? Kind.METALLICIZE : null;
        return kind == null ? power : new AdaptedBuffPower(target, kind, power.amount);
    }

    @Override public void updateDescription() {
        if (descriptions != null) description = descriptions[0] + amount + descriptions[1];
    }

    protected boolean active() {
        return amount > 0 && owner != null && !owner.isDeadOrEscaped() && !owner.isDying && !owner.halfDead;
    }

    @Override public void atStartOfTurn() {
        if (active() && kind == Kind.RITUAL) gainStrength();
    }

    @Override public void atEndOfTurnPreEndTurnCards(boolean isPlayer) {
        if (active() && isPlayer && (kind == Kind.PLATED_ARMOR || kind == Kind.METALLICIZE)) gainTemporaryHp();
    }

    @Override public void atEndOfTurn(boolean isPlayer) {
        if (active() && isPlayer && kind == Kind.REGENERATE) heal();
    }

    public static boolean qualifiesAttack(boolean hasAttacker, boolean selfAttack, DamageInfo.DamageType type, int output) {
        return hasAttacker && !selfAttack && type == DamageInfo.DamageType.NORMAL && output > 0;
    }

    protected boolean incomingAttack(DamageInfo info) {
        return info != null && qualifiesAttack(info.owner != null, info.owner == owner, info.type, info.output);
    }

    @Override public int onAttacked(DamageInfo info, int damageAmount) {
        // Count an actual attack even if block/temp HP absorbs it. HP_LOSS, thorns,
        // payment and zero-damage actions are not attacks for these adaptations.
        if (active() && incomingAttack(info)) {
            if (kind == Kind.PLATED_ARMOR) reducePlate();
            if (kind == Kind.CURL_UP && !triggered) {
                triggered = true; // latch before enqueuing: a multihit cannot trigger twice
                gainTemporaryHp();
                consumeCurl();
            }
        }
        return damageAmount;
    }

    protected void gainStrength() {
        flash();
        addToBot(new ApplyPowerAction(owner, owner, new StrengthPower(owner, amount), amount));
    }

    protected void gainTemporaryHp() {
        flash();
        TemporaryHpService.gain(owner, owner, amount);
    }

    protected void heal() {
        flash();
        addToBot(new HealAction(owner, owner, amount));
    }

    protected void reducePlate() {
        addToBot(new ReducePowerAction(owner, owner, ID, 1));
    }

    protected void consumeCurl() {
        addToBot(new RemoveSpecificPowerAction(owner, owner, ID));
    }
}
