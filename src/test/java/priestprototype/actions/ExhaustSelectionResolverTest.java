package priestprototype.actions;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ExhaustSelectionResolverTest {
    @Test public void selectedItemIsProcessedEvenWhenItIsNoLongerInTheHandSet() {
        final Set<String> hand = new HashSet<>(Collections.singletonList("unselected"));
        final Set<String> exhausted = new HashSet<>();

        assertFalse(hand.contains("selected"));
        int count = ExhaustSelectionResolver.exhaustSelected(
                Collections.singletonList("selected"),
                new ExhaustSelectionResolver.Operation<String>() {
                    @Override public void apply(String item) { exhausted.add(item); }
                });

        assertEquals(1, count);
        assertTrue(exhausted.contains("selected"));
    }

    @Test public void nullSelectionsDoNotCreateFalseRewards() {
        int count = ExhaustSelectionResolver.exhaustSelected(
                Arrays.asList(null, null),
                new ExhaustSelectionResolver.Operation<Object>() {
                    @Override public void apply(Object item) { throw new AssertionError("must not run"); }
                });
        assertEquals(0, count);
    }
}
