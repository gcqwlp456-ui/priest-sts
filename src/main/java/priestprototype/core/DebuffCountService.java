package priestprototype.core;

import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.ConfusionPower;
import com.megacrit.cardcrawl.powers.DrawReductionPower;
import com.megacrit.cardcrawl.powers.EntanglePower;
import com.megacrit.cardcrawl.powers.HexPower;
import com.megacrit.cardcrawl.powers.NoDrawPower;
import com.megacrit.cardcrawl.powers.StrengthPower;

import java.util.HashSet;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Counts active, gameplay-relevant debuffs independently of the much narrower
 * copy whitelist. One power ID is one kind regardless of its stack amount.
 */
public final class DebuffCountService {
    private static final Set<String> EXCLUDED_INTERNAL_OR_DECK_MARKERS = new HashSet<String>();

    static {
        EXCLUDED_INTERNAL_OR_DECK_MARKERS.add(NoDrawPower.POWER_ID);
        EXCLUDED_INTERNAL_OR_DECK_MARKERS.add(DrawReductionPower.POWER_ID);
        EXCLUDED_INTERNAL_OR_DECK_MARKERS.add(EntanglePower.POWER_ID);
        EXCLUDED_INTERNAL_OR_DECK_MARKERS.add(ConfusionPower.POWER_ID);
        EXCLUDED_INTERNAL_OR_DECK_MARKERS.add(HexPower.POWER_ID);
    }

    private DebuffCountService() { }

    public static int countKinds(AbstractCreature creature) {
        return activePowerIds(creature).size();
    }

    static int countKinds(Iterable<AbstractPower> powers) {
        return activePowerIds(powers).size();
    }

    public static List<String> activePowerIds(AbstractCreature creature) {
        if (creature == null || creature.powers == null) return new ArrayList<String>();
        return activePowerIds(creature.powers);
    }

    static List<String> activePowerIds(Iterable<AbstractPower> powers) {
        Set<String> ids = new LinkedHashSet<String>();
        if (powers != null) {
            for (AbstractPower power : powers) if (isCounted(power)) ids.add(power.ID);
        }
        return new ArrayList<String>(ids);
    }

    public static int countLayers(AbstractCreature creature) {
        if (creature == null || creature.powers == null) return 0;
        return countLayers(creature.powers);
    }

    static int countLayers(Iterable<AbstractPower> powers) {
        if (powers == null) return 0;
        int total = 0;
        Set<String> counted = new HashSet<String>();
        for (AbstractPower power : powers) {
            if (!isCounted(power) || !counted.add(power.ID)) continue;
            total += StrengthPower.POWER_ID.equals(power.ID)
                    ? Math.max(0, -power.amount)
                    : Math.max(0, power.amount);
        }
        return total;
    }

    public static boolean isCounted(AbstractPower power) {
        return power != null && isCounted(power.ID, power.type, power.amount);
    }

    static boolean isCounted(String powerId, AbstractPower.PowerType type, int amount) {
        if (powerId == null || amount == 0 || EXCLUDED_INTERNAL_OR_DECK_MARKERS.contains(powerId)) return false;
        if (StrengthPower.POWER_ID.equals(powerId)) return amount < 0;
        return type == AbstractPower.PowerType.DEBUFF && amount > 0;
    }
}
