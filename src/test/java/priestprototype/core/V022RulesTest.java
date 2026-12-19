package priestprototype.core;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class V022RulesTest {
    @Test public void sermonHasAStableFloorAndScalesPerEnemy() {
        assertEquals(5, V022Rules.sermonGain(3, 2, 1));
        assertEquals(9, V022Rules.sermonGain(3, 2, 3));
        assertEquals(7, V022Rules.sermonGain(4, 3, 1));
        assertEquals(13, V022Rules.sermonGain(4, 3, 3));
    }

    @Test public void drainCountsKindsRatherThanLayers() {
        assertEquals(3, V022Rules.drainGain(3, 3, 0));
        assertEquals(6, V022Rules.drainGain(3, 3, 1));
        assertEquals(9, V022Rules.drainGain(3, 3, 2));
        assertEquals(4, V022Rules.drainGain(4, 4, 0));
        assertEquals(8, V022Rules.drainGain(4, 4, 1));
        assertEquals(12, V022Rules.drainGain(4, 4, 2));
    }

    @Test public void stigmataAlwaysGrantsItsBaseAmount() {
        assertEquals(2, V022Rules.stigmataGain(2, 2, false));
        assertEquals(4, V022Rules.stigmataGain(2, 2, true));
        assertEquals(3, V022Rules.stigmataGain(3, 3, false));
        assertEquals(6, V022Rules.stigmataGain(3, 3, true));
    }

    @Test public void exhaustRewardsCountOnlySuccessfulExhausts() {
        assertEquals(0, V022Rules.exhaustReward(0, 4));
        assertEquals(4, V022Rules.exhaustReward(1, 4));
        assertEquals(12, V022Rules.exhaustReward(3, 4));
        assertEquals(0, V022Rules.exhaustReward(-1, 4));
    }
}
