package priestprototype.patches;

import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.powers.AbstractPower;
import priestprototype.powers.AdaptedBuffPower;

/** Covers native relic/potion sources as well as cards without changing enemies. */
@SpirePatch(clz = ApplyPowerAction.class, method = "update")
public class PriestBuffAdaptationPatch {
    @SpirePrefixPatch
    public static void before(ApplyPowerAction __instance, @ByRef AbstractPower[] ___powerToApply) {
        ___powerToApply[0] = AdaptedBuffPower.adapt(__instance.target, ___powerToApply[0]);
    }
}
