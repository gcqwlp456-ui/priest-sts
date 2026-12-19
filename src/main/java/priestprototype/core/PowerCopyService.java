package priestprototype.core;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.*;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import priestprototype.character.PriestCharacter;
import priestprototype.powers.AdaptedBuffPower;

import java.util.ArrayList;
import java.util.List;

public final class PowerCopyService {
    private PowerCopyService() { }

    public enum Kind { STRENGTH, STRENGTH_DOWN, DEXTERITY, METALLICIZE, ARTIFACT, REGEN, REGENERATE, RITUAL, PLATED_ARMOR, CURL_UP, THORNS, INTANGIBLE, WEAK, VULNERABLE, FRAIL, POISON }

    public static final class Snapshot {
        public final Kind kind;
        public final int amount;
        public Snapshot(Kind kind, int amount) { this.kind = kind; this.amount = amount; }
    }

    public static List<Snapshot> positives(AbstractCreature source) { return snapshots(source, true); }
    public static List<Snapshot> removableBuffs(AbstractCreature source) { return positives(source); }
    public static List<Snapshot> debuffs(AbstractCreature source) { return snapshots(source, false); }
    /** One shared whitelist prevents Frail being doubled twice in self transformations. */
    public static List<Snapshot> selfDebuffs(AbstractCreature source) {
        return debuffs(source);
    }

    private static List<Snapshot> snapshots(AbstractCreature source, boolean positive) {
        List<Snapshot> result = new ArrayList<>();
        if (source == null || source.powers == null) return result;
        for (AbstractPower power : source.powers) {
            Snapshot value = snapshot(power, positive);
            if (value != null) result.add(value);
        }
        return result;
    }

    private static Snapshot snapshot(AbstractPower p, boolean positive) {
        if (p == null || p.amount == 0) return null;
        if (positive && p.amount > 0) {
            if (StrengthPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.STRENGTH, p.amount);
            if (DexterityPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.DEXTERITY, p.amount);
            if (MetallicizePower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.METALLICIZE, p.amount);
            if (ArtifactPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.ARTIFACT, p.amount);
            if (RegenPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.REGEN, p.amount);
            if (RegenerateMonsterPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.REGENERATE, p.amount);
            if (RitualPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.RITUAL, p.amount);
            if (PlatedArmorPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.PLATED_ARMOR, p.amount);
            if (CurlUpPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.CURL_UP, p.amount);
            if (ThornsPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.THORNS, p.amount);
            if (IntangiblePower.POWER_ID.equals(p.ID) || IntangiblePlayerPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.INTANGIBLE, p.amount);
        } else if (!positive && p.amount > 0) {
            if (WeakPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.WEAK, p.amount);
            if (VulnerablePower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.VULNERABLE, p.amount);
            if (PoisonPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.POISON, p.amount);
            if (FrailPower.POWER_ID.equals(p.ID)) return new Snapshot(Kind.FRAIL, p.amount);
        } else if (!positive && StrengthPower.POWER_ID.equals(p.ID) && p.amount < 0) {
            return new Snapshot(Kind.STRENGTH_DOWN, -p.amount);
        }
        return null;
    }

    public static Snapshot debuffSnapshot(AbstractPower power) { return snapshot(power, false); }
    public static Snapshot appliedDebuffSnapshot(AbstractPower power) {
        return debuffSnapshot(power);
    }
    public static Snapshot removableBuffSnapshot(AbstractPower power) { return snapshot(power, true); }

    public static boolean isCopyableDebuff(Kind kind) {
        return kind == Kind.STRENGTH_DOWN || kind == Kind.WEAK || kind == Kind.VULNERABLE || kind == Kind.POISON || kind == Kind.FRAIL;
    }

    public static int debuffKinds(AbstractCreature source) { return DebuffCountService.countKinds(source); }

    public static int debuffLayers(AbstractCreature source) {
        return DebuffCountService.countLayers(source);
    }

    public static boolean enemyTurn() {
        return AbstractDungeon.actionManager != null && AbstractDungeon.actionManager.turnHasEnded;
    }

    public static void apply(AbstractCreature target, AbstractCreature source, Snapshot snapshot) {
        if (target == null || snapshot == null || snapshot.amount <= 0) return;
        AbstractPower power = create(target, source, snapshot);
        if (power != null) {
            int stackAmount = snapshot.kind == Kind.STRENGTH_DOWN ? -snapshot.amount : snapshot.amount;
            AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(target, source, power, stackAmount));
        }
    }

    public static void applyAll(AbstractCreature target, AbstractCreature source, List<Snapshot> snapshots) {
        if (snapshots == null) return;
        for (Snapshot snapshot : snapshots) apply(target, source, snapshot);
    }

    public static void removeAll(AbstractCreature target, AbstractCreature source, List<Snapshot> snapshots) {
        if (target == null || snapshots == null) return;
        for (Snapshot snapshot : snapshots) {
            String id = powerId(snapshot.kind, target);
            if (id != null && target.hasPower(id)) AbstractDungeon.actionManager.addToBottom(new RemoveSpecificPowerAction(target, source, id));
        }
    }

    public static void remove(AbstractCreature target, AbstractCreature source, Snapshot snapshot) {
        if (target == null || snapshot == null) return;
        String id = powerId(snapshot.kind, target);
        if (id != null && target.hasPower(id)) {
            AbstractDungeon.actionManager.addToBottom(new RemoveSpecificPowerAction(target, source, id));
        }
    }

    public static AbstractPower create(AbstractCreature target, AbstractCreature source, Snapshot s) {
        if (target == null || s == null || s.kind == null || s.amount <= 0) return null;
        if (target instanceof PriestCharacter) {
            AdaptedBuffPower.Kind adapted = adaptedKind(s.kind);
            if (adapted != null) return new AdaptedBuffPower(target, adapted, s.amount);
        }
        switch (s.kind) {
            case STRENGTH: return new StrengthPower(target, s.amount);
            case STRENGTH_DOWN: return new StrengthPower(target, -s.amount);
            case DEXTERITY: return new DexterityPower(target, s.amount);
            case METALLICIZE: return new MetallicizePower(target, s.amount);
            case ARTIFACT: return new ArtifactPower(target, s.amount);
            case REGEN: return new RegenPower(target, s.amount);
            case REGENERATE: return target instanceof AbstractMonster
                    ? new RegenerateMonsterPower((AbstractMonster) target, s.amount) : new RegenPower(target, s.amount);
            case RITUAL: return new RitualPower(target, s.amount, target.isPlayer);
            case PLATED_ARMOR: return new PlatedArmorPower(target, s.amount);
            case CURL_UP: return target instanceof AbstractMonster ? new CurlUpPower(target, s.amount) : null;
            case THORNS: return new ThornsPower(target, s.amount);
            case INTANGIBLE:
                return target == AbstractDungeon.player ? new IntangiblePlayerPower(target, s.amount) : new IntangiblePower(target, s.amount);
            case WEAK: return new WeakPower(target, s.amount, enemyTurn());
            case VULNERABLE: return new VulnerablePower(target, s.amount, enemyTurn());
            case FRAIL: return new FrailPower(target, s.amount, enemyTurn());
            case POISON: return new PoisonPower(target, source == null ? AbstractDungeon.player : source, s.amount);
            default: return null;
        }
    }

    private static AdaptedBuffPower.Kind adaptedKind(Kind kind) {
        switch (kind) {
            case RITUAL: return AdaptedBuffPower.Kind.RITUAL;
            case PLATED_ARMOR: return AdaptedBuffPower.Kind.PLATED_ARMOR;
            case CURL_UP: return AdaptedBuffPower.Kind.CURL_UP;
            case REGENERATE: return AdaptedBuffPower.Kind.REGENERATE;
            case METALLICIZE: return AdaptedBuffPower.Kind.METALLICIZE;
            default: return null;
        }
    }

    private static String powerId(Kind kind, AbstractCreature target) {
        switch (kind) {
            case STRENGTH: return StrengthPower.POWER_ID;
            case STRENGTH_DOWN: return StrengthPower.POWER_ID;
            case DEXTERITY: return DexterityPower.POWER_ID;
            case METALLICIZE: return MetallicizePower.POWER_ID;
            case ARTIFACT: return ArtifactPower.POWER_ID;
            case REGEN: return RegenPower.POWER_ID;
            case REGENERATE: return RegenerateMonsterPower.POWER_ID;
            case RITUAL: return RitualPower.POWER_ID;
            case PLATED_ARMOR: return PlatedArmorPower.POWER_ID;
            case CURL_UP: return CurlUpPower.POWER_ID;
            case THORNS: return ThornsPower.POWER_ID;
            case INTANGIBLE: return target == AbstractDungeon.player ? IntangiblePlayerPower.POWER_ID : IntangiblePower.POWER_ID;
            case WEAK: return WeakPower.POWER_ID;
            case VULNERABLE: return VulnerablePower.POWER_ID;
            case FRAIL: return FrailPower.POWER_ID;
            case POISON: return PoisonPower.POWER_ID;
            default: return null;
        }
    }

    public static int currentAmount(AbstractCreature target, Kind kind) {
        if (target == null || kind == null) return 0;
        String id = powerId(kind, target);
        AbstractPower power = id == null ? null : target.getPower(id);
        if (power == null) return 0;
        return kind == Kind.STRENGTH_DOWN ? Math.max(0, -power.amount) : Math.max(0, power.amount);
    }
}
