package priestprototype.core;

import org.junit.Test;
import priestprototype.actions.CreateMirrorAction;
import priestprototype.relics.SacramentalChalice;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RuleMathTest {
    @Test public void mindFlaySpendsAtMostTwo() {
        assertEquals(0, RuleMath.mindFlayDamage(0, 4));
        assertEquals(4, RuleMath.mindFlayDamage(1, 4));
        assertEquals(8, RuleMath.mindFlayDamage(2, 4));
        assertEquals(8, RuleMath.mindFlayDamage(5, 4));
    }

    @Test public void mirrorRulesAreDeterministic() {
        assertEquals(1, RuleMath.mirrorHp(1));
        assertEquals(26, RuleMath.mirrorHp(101));
        assertEquals(0, RuleMath.mirrorDamage(1));
        assertEquals(5, RuleMath.mirrorDamage(10));
        assertEquals(7, RuleMath.mirrorDamage(10, true));
        assertEquals(5, CreateMirrorAction.MAX_LIVING_ENEMIES);
        assertEquals(3, RuleMath.sharedPainDamage(7));
    }

    @Test public void finalStarterRelicValuesAreCentralized() {
        assertEquals(6, SacramentalChalice.BATTLE_START_TEMP_HP);
        assertEquals(2, SacramentalChalice.TURN_START_TEMP_HP);
    }

    @Test public void v02ResourceMathUsesKindsAndFlooring() {
        assertEquals(6, RuleMath.debuffKindValue(2, 3));
        assertEquals(10, RuleMath.oneAndHalfFloor(7));
        assertEquals(0, RuleMath.spendUpTo(0, 99));
        assertEquals(2, RuleMath.spendUpTo(2, 99));
        assertEquals(7, RuleMath.spendUpTo(7, 99));
    }

    @Test public void sermonUsesOtherHpAndCap() {
        assertEquals(0, RuleMath.sermonDamage(0, 40));
        assertEquals(27, RuleMath.sermonDamage(27, 40));
        assertEquals(40, RuleMath.sermonDamage(100, 40));
    }

    @Test public void prayerStrikeScalesPerCompleteFiveTemporaryHp() {
        assertEquals(5, RuleMath.prayerStrikeDamage(-1));
        assertEquals(5, RuleMath.prayerStrikeDamage(0));
        assertEquals(5, RuleMath.prayerStrikeDamage(4));
        assertEquals(7, RuleMath.prayerStrikeDamage(5));
        assertEquals(9, RuleMath.prayerStrikeDamage(10));
        assertEquals(7, RuleMath.prayerStrikeDamage(0, 7, 2));
        assertEquals(11, RuleMath.prayerStrikeDamage(10, 7, 2));
    }

    @Test public void chainPrayerCountsOnlyCardsPlayedEarlierThisTurn() {
        assertEquals(4, RuleMath.chainPrayerDamage(0, 4, 2));
        assertEquals(10, RuleMath.chainPrayerDamage(3, 4, 2));
        assertEquals(13, RuleMath.chainPrayerDamage(3, 4, 3));
        assertEquals(4, RuleMath.chainPrayerDamage(-1, 4, 3));
    }

    @Test public void thousandWordsTriggersOnlyOnTheFifthCard() {
        assertFalse(RuleMath.isFifthCardThisTurn(4));
        assertTrue(RuleMath.isFifthCardThisTurn(5));
        assertFalse(RuleMath.isFifthCardThisTurn(6));
    }
}
