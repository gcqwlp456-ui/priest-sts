package priestprototype.core;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RelicReplacementServiceTest {
    @Test
    public void replacesOnlyWhenBothRelicsArePresent() {
        assertTrue(RelicReplacementService.shouldReplaceStarter(true, true));
        assertFalse(RelicReplacementService.shouldReplaceStarter(true, false));
        assertFalse(RelicReplacementService.shouldReplaceStarter(false, true));
        assertFalse(RelicReplacementService.shouldReplaceStarter(false, false));
    }
}
