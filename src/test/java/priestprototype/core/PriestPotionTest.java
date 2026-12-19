package priestprototype.core;

import javassist.*;
import org.junit.Test;
import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import static org.junit.Assert.assertTrue;

/** Real services, factories and action constructors; only presentation startup is bypassed. */
public class PriestPotionTest {
    @Test public void potionScenarios() throws Exception { runScenarios("PriestPotionScenarios"); }
    @Test public void cardScenarios() throws Exception { runScenarios("CardResolutionScenarios"); }

    private void runScenarios(String suite) throws Exception {
        ClassPool pool = new ClassPool(true);
        for (Class<?> c : new Class<?>[]{PriestPotionTest.class, PriestPotionService.class,
                com.megacrit.cardcrawl.actions.AbstractGameAction.class, basemod.abstracts.CustomPlayer.class,
                com.evacipated.cardcrawl.mod.stslib.actions.tempHp.AddTemporaryHPAction.class,
                com.evacipated.cardcrawl.modthespire.lib.SpirePatch.class}) {
            pool.insertClassPath(new ClassClassPath(c));
        }
        String[] startup = {"core.AbstractCreature", "monsters.AbstractMonster", "dungeons.AbstractDungeon",
                "characters.AbstractPlayer", "cards.AbstractCard", "relics.AbstractRelic", "core.CardCrawlGame",
                "monsters.exordium.Cultist", "localization.LocalizedStrings", "potions.AbstractPotion",
                "relics.StrikeDummy", "stances.NeutralStance", "helpers.Hitbox", "rooms.AbstractRoom", "rooms.MonsterRoom", "map.MapRoomNode", "relics.SacredBark"};
        for (String name : startup) {
            CtClass c = pool.get("com.megacrit.cardcrawl." + name);
            if (c.getClassInitializer() != null) c.getClassInitializer().setBody("{}");
        }
        pool.get("com.megacrit.cardcrawl.cards.AbstractCard").getDeclaredMethod("initializeDescriptionCN").setBody("{}");
        pool.get("com.megacrit.cardcrawl.potions.AbstractPotion").getDeclaredMethod("initializeImage").setBody("{}");
        pool.get("com.megacrit.cardcrawl.powers.AbstractPower").getDeclaredMethod("loadRegion").setBody("{}");
        for (CtMethod m : pool.get("priestprototype.util.TextureLoader").getDeclaredMethods("getTexture")) m.setBody("{ return null; }");
        CtClass localized = pool.get("com.megacrit.cardcrawl.localization.LocalizedStrings");
        for (String kind : new String[]{"Power", "UI", "Potion"}) {
            String method = kind.equals("Power") ? "getPowerStrings" : "get" + kind + "String";
            String type = "com.megacrit.cardcrawl.localization." + kind + "Strings";
            String field = kind.equals("UI") ? "TEXT" : "DESCRIPTIONS";
            localized.getDeclaredMethod(method).setBody("{ " + type + " s = new " + type + "(); s." + field
                    + " = new String[]{\"a\",\"b\",\"c\",\"d\",\"e\",\"f\",\"g\",\"h\"}; "
                    + (kind.equals("UI") ? "" : "s.NAME = $1;") + " return s; }");
        }
        // Supply the storage field normally injected at startup by ModTheSpire.
        CtClass creature = pool.get("com.megacrit.cardcrawl.core.AbstractCreature");
        creature.addField(CtField.make("public Integer testThp;", creature));
        creature.getDeclaredMethod("healthBarUpdatedEvent").setBody("{}");
        Loader loader = new Loader(getClass().getClassLoader(), pool);
        loader.delegateLoadingOf("org.junit."); loader.delegateLoadingOf("org.hamcrest.");
        loader.delegateLoadingOf("org.apache.logging.");
        Result result = new JUnitCore().run(loader.loadClass("priestprototype.core." + suite));
        for (org.junit.runner.notification.Failure f : result.getFailures()) f.getException().printStackTrace();
        System.out.println(suite + ": " + result.getRunCount() + ", failures: " + result.getFailureCount());
        assertTrue(result.getFailures().toString(), result.wasSuccessful());
    }
}
