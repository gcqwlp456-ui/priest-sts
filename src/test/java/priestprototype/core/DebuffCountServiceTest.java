package priestprototype.core;

import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.ConfusionPower;
import com.megacrit.cardcrawl.powers.FrailPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DebuffCountServiceTest {
    @Test public void frailCountsAtAnyPositiveDuration() {
        assertTrue(DebuffCountService.isCounted(FrailPower.POWER_ID, AbstractPower.PowerType.DEBUFF, 1));
        assertTrue(DebuffCountService.isCounted(FrailPower.POWER_ID, AbstractPower.PowerType.DEBUFF, 3));
    }

    @Test public void weakVulnerableAndFrailAreIndependentKinds() {
        assertEquals(3, DebuffCountService.countKinds(Arrays.asList(
                power(FrailPower.POWER_ID, 3),
                power(WeakPower.POWER_ID, 1),
                power(VulnerablePower.POWER_ID, 2))));
        assertEquals(0, DebuffCountService.countKinds(Collections.<AbstractPower>emptyList()));
    }

    @Test public void expiredAndDeckStateMarkersDoNotCount() {
        assertFalse(DebuffCountService.isCounted(FrailPower.POWER_ID, AbstractPower.PowerType.DEBUFF, 0));
        assertFalse(DebuffCountService.isCounted(ConfusionPower.POWER_ID, AbstractPower.PowerType.DEBUFF, 1));
        assertFalse(DebuffCountService.isCounted("internal-marker", AbstractPower.PowerType.BUFF, 1));
    }

    @Test public void sourceOfTheDebuffIsDeliberatelyIrrelevant() {
        assertEquals(1, DebuffCountService.countKinds(Collections.singletonList(power(FrailPower.POWER_ID, 1))));
    }

    @Test public void atonementUsesTheSameDistinctIdsAsCountingCards() {
        assertEquals(Arrays.asList(FrailPower.POWER_ID, WeakPower.POWER_ID),
                DebuffCountService.activePowerIds(Arrays.asList(
                        power(FrailPower.POWER_ID, 3),
                        power(WeakPower.POWER_ID, 1),
                        power(FrailPower.POWER_ID, 1))));
    }

    @Test public void sufferingShieldGainsFourPerDistinctKind() {
        assertEquals(0, 4 * DebuffCountService.countKinds(Collections.<AbstractPower>emptyList()));
        assertEquals(4, 4 * DebuffCountService.countKinds(Collections.singletonList(power(FrailPower.POWER_ID, 1))));
        assertEquals(4, 4 * DebuffCountService.countKinds(Collections.singletonList(power(FrailPower.POWER_ID, 3))));
        assertEquals(8, 4 * DebuffCountService.countKinds(Arrays.asList(
                power(FrailPower.POWER_ID, 1), power(WeakPower.POWER_ID, 2))));
        assertEquals(12, 4 * DebuffCountService.countKinds(Arrays.asList(
                power(FrailPower.POWER_ID, 1),
                power(WeakPower.POWER_ID, 2),
                power(VulnerablePower.POWER_ID, 3))));
    }

    private static AbstractPower power(String id, int amount) {
        AbstractPower power = new AbstractPower() { };
        power.ID = id;
        power.amount = amount;
        power.type = AbstractPower.PowerType.DEBUFF;
        return power;
    }
}
