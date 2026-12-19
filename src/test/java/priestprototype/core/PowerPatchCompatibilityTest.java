package priestprototype.core;

import com.evacipated.cardcrawl.modthespire.patcher.PrefixPatchInfo;
import com.evacipated.cardcrawl.modthespire.patcher.PostfixPatchInfo;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import javassist.ClassClassPath;
import javassist.ClassPool;
import javassist.CtClass;
import org.junit.Test;
import priestprototype.patches.PriestBuffAdaptationPatch;
import static org.junit.Assert.assertTrue;

/** Uses the installed ModTheSpire patcher on real game bytecode, without starting a run. */
public class PowerPatchCompatibilityTest {
    private ClassPool pool() {
        ClassPool pool = new ClassPool(true);
        pool.insertClassPath(new ClassClassPath(ApplyPowerAction.class));
        pool.insertClassPath(new ClassClassPath(PriestBuffAdaptationPatch.class));
        return pool;
    }

    @Test public void adaptationAndExistingDebuffTrackingCanPatchTheSameUpdate() throws Exception {
        ClassPool pool = pool();
        CtClass action = pool.get("com.megacrit.cardcrawl.actions.common.ApplyPowerAction");
        new PrefixPatchInfo(action.getDeclaredMethod("update"), pool.get(
                "priestprototype.patches.PriestBuffAdaptationPatch").getDeclaredMethod("before")).doPatch();
        new PrefixPatchInfo(action.getDeclaredMethod("update"), pool.get(
                "priestprototype.patches.PlayerDebuffAppliedPatch$TrackActualPlayerDebuffGain").getDeclaredMethod("before")).doPatch();
        new PostfixPatchInfo(action.getDeclaredMethod("update"), pool.get(
                "priestprototype.patches.PlayerDebuffAppliedPatch$TrackActualPlayerDebuffGain").getDeclaredMethod("after")).doPatch();
        assertTrue(action.toBytecode().length > 0);
    }

    @Test public void enemyFrailCanPatchInstalledGameBlockMethod() throws Exception {
        ClassPool pool = pool();
        CtClass creature = pool.get("com.megacrit.cardcrawl.core.AbstractCreature");
        new PrefixPatchInfo(creature.getDeclaredMethod("addBlock"), pool.get(
                "priestprototype.patches.EnemyFrailBlockPatch").getDeclaredMethod("reduceNewEnemyBlock")).doPatch();
        assertTrue(creature.toBytecode().length > 0);
    }

    @Test public void enemyFrailTooltipCanPatchInstalledPower() throws Exception {
        ClassPool pool = pool();
        CtClass frail = pool.get("com.megacrit.cardcrawl.powers.FrailPower");
        new PostfixPatchInfo(frail.getDeclaredMethod("updateDescription"), pool.get(
                "priestprototype.patches.EnemyFrailDescriptionPatch").getDeclaredMethod("after")).doPatch();
        assertTrue(frail.toBytecode().length > 0);
    }

    @Test public void priestDexterityTooltipCanPatchInstalledPower() throws Exception {
        ClassPool pool = pool();
        CtClass dexterity = pool.get("com.megacrit.cardcrawl.powers.DexterityPower");
        new PostfixPatchInfo(dexterity.getDeclaredMethod("updateDescription"), pool.get(
                "priestprototype.patches.PriestDexterityDescriptionPatch").getDeclaredMethod("after")).doPatch();
        assertTrue(dexterity.toBytecode().length > 0);
    }
}
