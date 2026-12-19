package priestprototype.core;

import javassist.*;
import org.junit.Test;
import org.junit.runner.JUnitCore;
import org.junit.runner.Request;
import org.junit.runner.Result;
import static org.junit.Assert.assertTrue;

/** Isolated real game classes with presentation-only static startup disabled.
 * No combat method, service calculation or action constructor is rewritten.
 */
public class TemporaryHpServiceTest {
    private void scenario(String name) throws Exception {
        ClassPool pool = new ClassPool(true);
        pool.insertClassPath(new ClassClassPath(TemporaryHpServiceTest.class));
        pool.insertClassPath(new ClassClassPath(com.megacrit.cardcrawl.actions.AbstractGameAction.class));
        pool.insertClassPath(new ClassClassPath(priestprototype.core.TemporaryHpService.class));
        pool.insertClassPath(new ClassClassPath(basemod.abstracts.CustomPlayer.class));
        pool.insertClassPath(new ClassClassPath(com.evacipated.cardcrawl.mod.stslib.actions.tempHp.AddTemporaryHPAction.class));
        pool.insertClassPath(new ClassClassPath(com.evacipated.cardcrawl.modthespire.lib.SpirePatch.class));
        String[] presentationStartup = {
            "com.megacrit.cardcrawl.core.AbstractCreature",
            "com.megacrit.cardcrawl.monsters.AbstractMonster",
            "com.megacrit.cardcrawl.dungeons.AbstractDungeon",
            "com.megacrit.cardcrawl.characters.AbstractPlayer",
            "com.megacrit.cardcrawl.cards.AbstractCard",
            "com.megacrit.cardcrawl.relics.AbstractRelic",
            "com.megacrit.cardcrawl.characters.Ironclad",
            "com.megacrit.cardcrawl.monsters.exordium.Cultist",
            "com.megacrit.cardcrawl.cards.red.Strike_Red"
        };
        for (String type : presentationStartup) {
            CtClass c = pool.get(type);
            if (c.getClassInitializer() != null) c.getClassInitializer().setBody("{}");
        }
        // Installed legacy Chinese text-layout bytecode has an invalid stack-map table.
        // It is unrelated to combat and never exercised by these headless scenarios.
        pool.get("com.megacrit.cardcrawl.cards.AbstractCard")
                .getDeclaredMethod("initializeDescriptionCN").setBody("{}");
        Loader loader = new Loader(getClass().getClassLoader(), pool);
        loader.delegateLoadingOf("org.junit."); loader.delegateLoadingOf("org.hamcrest.");
        loader.delegateLoadingOf("org.apache.logging.");
        Class<?> scenarios = loader.loadClass("priestprototype.core.TemporaryHpServiceScenarios");
        Result result = new JUnitCore().run(Request.method(scenarios, name));
        for (org.junit.runner.notification.Failure failure : result.getFailures()) failure.getException().printStackTrace();
        assertTrue(result.getFailures().toString(), result.wasSuccessful());
    }
    @Test public void combinesSignedDexterityAndBlessingThenClamps() throws Exception { scenario("combinesSignedDexterityAndBlessingThenClamps"); }
    @Test public void zeroNegativeAndNullRequestsNeverCreateBonusOnlyEvents() throws Exception { scenario("zeroNegativeAndNullRequestsNeverCreateBonusOnlyEvents"); }
    @Test public void gainQueuesOneNativeActionWithOneCombinedBonus() throws Exception { scenario("gainQueuesOneNativeActionWithOneCombinedBonus"); }
    @Test public void directCardUsesRawMagicNumberAndAddsModifiersOnlyOnce() throws Exception { scenario("directCardUsesRawMagicNumberAndAddsModifiersOnlyOnce"); }
    @Test public void modifiersAreSnapshottedAtGainCallAndNotReapplied() throws Exception { scenario("modifiersAreSnapshottedAtGainCallAndNotReapplied"); }
    @Test public void previewsDoNotEnqueueOrMutateAnything() throws Exception { scenario("previewsDoNotEnqueueOrMutateAnything"); }
    @Test public void readsRecipientNotSourceAndDoesNotModifyEnemyGains() throws Exception { scenario("readsRecipientNotSourceAndDoesNotModifyEnemyGains"); }
    @Test public void otherCharactersKeepExistingBlessingButNoNewDexterityBonus() throws Exception { scenario("otherCharactersKeepExistingBlessingButNoNewDexterityBonus"); }
    @Test public void negativeFinalAmountDoesNotQueueDamageOrPayment() throws Exception { scenario("negativeFinalAmountDoesNotQueueDamageOrPayment"); }
    @Test public void relicBaseTwoAndBattleSixEachGetOneBonus() throws Exception { scenario("relicBaseTwoAndBattleSixEachGetOneBonus"); }
    @Test public void separateAbilityTriggersEachGetOneBonus() throws Exception { scenario("separateAbilityTriggersEachGetOneBonus"); }
    @Test public void adaptedArmorAndCurlUseSameServiceWithoutDoubleBonus() throws Exception { scenario("adaptedArmorAndCurlUseSameServiceWithoutDoubleBonus"); }
    @Test public void aggregateGainAddsOnceWhileSeparateEventsEachAddOnce() throws Exception { scenario("aggregateGainAddsOnceWhileSeparateEventsEachAddOnce"); }
    @Test public void frailDoesNotReduceDirectThpAndOverflowDoesNotTurnIntoLoss() throws Exception { scenario("frailDoesNotReduceDirectThpAndOverflowDoesNotTurnIntoLoss"); }
}
