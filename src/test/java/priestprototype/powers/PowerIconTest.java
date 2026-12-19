package priestprototype.powers;

import org.junit.Test;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

public class PowerIconTest {
    @Test public void eachKindHasDistinctNormalAndLargeIcons() throws Exception {
        for (int size : new int[]{48, 128}) {
            Set<Integer> seen = new HashSet<>();
            for (PriestPower.Kind kind : PriestPower.Kind.values()) {
                String path = "/priestprototype/images/powers/" + (size == 48 ? "" : "large/")
                        + kind.localId + "Power.png";
                try (InputStream in = getClass().getResourceAsStream(path)) {
                    assertNotNull(path, in);
                    BufferedImage icon = ImageIO.read(in);
                    assertEquals(path, size, icon.getWidth());
                    assertEquals(path, size, icon.getHeight());
                    assertEquals(path, 0, icon.getRGB(0, 0) >>> 24);
                    assertEquals(path, 255, icon.getRGB(size / 2, size / 2) >>> 24);
                    int[] pixels = icon.getRGB(0, 0, size, size, null, 0, size);
                    assertTrue(path, seen.add(java.util.Arrays.hashCode(pixels)));
                }
            }
        }
    }
}
