package priestprototype.core;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class EnemyFrailRulesTest {
    @Test public void tenBlockIsSevenWhileEnemyFrailIsActive() {
        assertEquals(7, EnemyFrailRules.adjustedBlock(10, true));
    }

    @Test public void blockIsUnchangedWithoutFrailOrAfterItEnds() {
        assertEquals(10, EnemyFrailRules.adjustedBlock(10, false));
    }

    @Test public void flooringIsDeterministic() {
        assertEquals(0, EnemyFrailRules.adjustedBlock(1, true));
        assertEquals(8, EnemyFrailRules.adjustedBlock(11, true));
    }

    @Test public void nonBlockActionsDoNotCreateOrRemoveBlock() {
        assertEquals(0, EnemyFrailRules.adjustedBlock(0, true));
        assertEquals(-1, EnemyFrailRules.adjustedBlock(-1, true));
    }

    @Test public void eachGainIsReducedIndependentlyWithoutTouchingExistingBlock() {
        int existingBlock = 6;
        assertEquals(20, existingBlock + EnemyFrailRules.adjustedBlock(10, true)
                + EnemyFrailRules.adjustedBlock(10, true));
        assertEquals(9, EnemyFrailRules.adjustedBlock(12, true));
    }
}
