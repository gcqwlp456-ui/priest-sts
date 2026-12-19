package priestprototype.core;

import com.evacipated.cardcrawl.mod.stslib.actions.tempHp.AddTemporaryHPAction;
import com.evacipated.cardcrawl.mod.stslib.patches.core.AbstractCreature.TempHPField;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.DexterityPower;
import priestprototype.character.PriestCharacter;
import priestprototype.powers.OnTemporaryHpPaid;
import priestprototype.powers.PriestPower;

import java.util.ArrayList;

public final class TemporaryHpService {
    private TemporaryHpService() { }

    public static int get(AbstractCreature creature) {
        if (creature == null) return 0;
        Integer value = TempHPField.tempHp.get(creature);
        return value == null ? 0 : Math.max(0, value);
    }

    /** Raw positive gain event. Snapshot modifiers once here, never in the storage action. */
    public static void gain(AbstractCreature target, AbstractCreature source, int amount) {
        int resolved = previewGain(target, amount);
        if (resolved > 0) {
            AbstractDungeon.actionManager.addToBottom(new AddTemporaryHPAction(target, source, resolved));
        }
    }

    /** Pure preview: callers must still pass the RAW amount to gain, not this result. */
    public static int previewGain(AbstractCreature target, int baseAmount) {
        if (target == null || baseAmount <= 0) return 0;
        int blessing = 0;
        if (target == AbstractDungeon.player) {
            AbstractPower power = target.getPower(PriestPower.id(PriestPower.Kind.BLESSING));
            if (power != null) blessing = Math.max(0, power.amount);
        }
        int dexterity = 0;
        if (target == AbstractDungeon.player && target instanceof PriestCharacter) {
            AbstractPower power = target.getPower(DexterityPower.POWER_ID);
            if (power != null) dexterity = power.amount;
        }
        // Zero/negative requests are not gain events. Clamp only after combining modifiers.
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE,
                (long) baseAmount + blessing + dexterity));
    }

    public static void setDirect(AbstractCreature target, int amount) {
        if (target == null) return;
        TempHPField.tempHp.set(target, Math.max(0, amount));
        target.healthBarUpdatedEvent();
    }

    public static int payUpTo(AbstractCreature target, int requested) {
        int paid = RuleMath.spendUpTo(get(target), requested);
        setDirect(target, get(target) - paid);
        notifyPaid(target, paid);
        return paid;
    }

    public static boolean canPay(AbstractCreature target, int exactAmount) {
        return exactAmount >= 0 && get(target) >= exactAmount;
    }

    public static boolean payExact(AbstractCreature target, int exactAmount) {
        if (!canPay(target, exactAmount)) return false;
        setDirect(target, get(target) - exactAmount);
        notifyPaid(target, exactAmount);
        return true;
    }

    public static int payAll(AbstractCreature target) { return payUpTo(target, get(target)); }

    private static void notifyPaid(AbstractCreature target, int paid) {
        if (target == null || paid <= 0 || target.powers == null) return;
        for (AbstractPower power : new ArrayList<AbstractPower>(target.powers)) {
            if (power instanceof OnTemporaryHpPaid) ((OnTemporaryHpPaid) power).onTemporaryHpPaid(paid);
        }
    }
}
