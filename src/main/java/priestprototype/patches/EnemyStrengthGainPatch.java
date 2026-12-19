package priestprototype.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import basemod.ReflectionHacks;
import priestprototype.core.TemporaryHpService;
import priestprototype.powers.HeresyGospelPower;

public final class EnemyStrengthGainPatch {
    @SpirePatch(clz = ApplyPowerAction.class, method = SpirePatch.CLASS)
    public static class Fields {
        public static SpireField<Integer> before = new SpireField<>(() -> Integer.MIN_VALUE);
        public static SpireField<Boolean> rewarded = new SpireField<>(() -> false);
    }

    @SpirePatch(clz = ApplyPowerAction.class, method = "update")
    public static class TrackActualGain {
        @SpirePrefixPatch
        public static void before(ApplyPowerAction action) {
            if (Fields.before.get(action) != Integer.MIN_VALUE) return;
            AbstractPower applying = ReflectionHacks.getPrivate(action, ApplyPowerAction.class, "powerToApply");
            if (applying == null || !StrengthPower.POWER_ID.equals(applying.ID) || !(action.target instanceof AbstractMonster)) return;
            AbstractPower existing = action.target.getPower(StrengthPower.POWER_ID);
            Fields.before.set(action, existing == null ? 0 : Math.max(0, existing.amount));
        }

        @SpirePostfixPatch
        public static void after(ApplyPowerAction action) {
            int before = Fields.before.get(action);
            if (!action.isDone || before == Integer.MIN_VALUE || Fields.rewarded.get(action)) return;
            Fields.rewarded.set(action, true);
            if (AbstractDungeon.player == null || !AbstractDungeon.player.hasPower(HeresyGospelPower.POWER_ID)) return;
            AbstractPower current = action.target == null ? null : action.target.getPower(StrengthPower.POWER_ID);
            int after = current == null ? 0 : Math.max(0, current.amount);
            int delta = Math.max(0, after - before);
            if (delta > 0) {
                AbstractDungeon.player.getPower(HeresyGospelPower.POWER_ID).flash();
                TemporaryHpService.gain(AbstractDungeon.player, AbstractDungeon.player, delta);
            }
        }
    }
}
