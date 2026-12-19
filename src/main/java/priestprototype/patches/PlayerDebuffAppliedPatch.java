package priestprototype.patches;

import basemod.ReflectionHacks;
import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import priestprototype.core.PowerCopyService;
import priestprototype.powers.PriestPower;

/** Observes the actual delta after Artifact and stacking have resolved. */
public final class PlayerDebuffAppliedPatch {
    @SpirePatch(clz = ApplyPowerAction.class, method = SpirePatch.CLASS)
    public static class Fields {
        public static SpireField<Integer> before = new SpireField<Integer>(() -> Integer.MIN_VALUE);
        public static SpireField<Boolean> handled = new SpireField<Boolean>(() -> false);
        public static SpireField<PowerCopyService.Snapshot> snapshot = new SpireField<PowerCopyService.Snapshot>(() -> null);
    }

    @SpirePatch(clz = ApplyPowerAction.class, method = "update")
    public static class TrackActualPlayerDebuffGain {
        @SpirePrefixPatch
        public static void before(ApplyPowerAction action) {
            if (Fields.before.get(action) != Integer.MIN_VALUE || action.target != AbstractDungeon.player) return;
            AbstractPower applying = ReflectionHacks.getPrivate(action, ApplyPowerAction.class, "powerToApply");
            PowerCopyService.Snapshot snapshot = PowerCopyService.appliedDebuffSnapshot(applying);
            if (snapshot == null) return;
            Fields.snapshot.set(action, snapshot);
            Fields.before.set(action, PowerCopyService.currentAmount(action.target, snapshot.kind));
        }

        @SpirePostfixPatch
        public static void after(ApplyPowerAction action) {
            int before = Fields.before.get(action);
            PowerCopyService.Snapshot snapshot = Fields.snapshot.get(action);
            if (!action.isDone || before == Integer.MIN_VALUE || snapshot == null || Fields.handled.get(action)) return;
            Fields.handled.set(action, true);
            int after = PowerCopyService.currentAmount(action.target, snapshot.kind);
            int gained = Math.max(0, after - before);
            if (gained > 0) PriestPower.onPlayerDebuffActuallyGained(snapshot.kind, gained, action.source);
        }
    }
}
