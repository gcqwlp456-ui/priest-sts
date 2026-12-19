package priestprototype.cards;

import org.junit.Test;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class CardPortraitTest {
    private BufferedImage image(String key) throws Exception {
        String path = "/priestprototype/images/" + key + ".png";
        try (InputStream in = getClass().getResourceAsStream(path)) {
            assertNotNull(path, in);
            return ImageIO.read(in);
        }
    }

    @Test public void everyPublishedPortraitFitsItsTypeAtBothSizes() throws Exception {
        for (int scale : new int[]{1, 2}) {
            String suffix = scale == 1 ? "" : "_p";
            Set<Integer> distinct = new HashSet<>();
            for (String type : new String[]{"attack", "skill", "power"}) {
                BufferedImage bg = image("cardui/" + 512 * scale + "/" + type);
                assertEquals(512 * scale, bg.getWidth());
                assertEquals(512 * scale, bg.getHeight());
                BufferedImage mask = image("cards/" + type + "/default" + suffix);
                Set<String> ids = new HashSet<>();
                for (V02CardSpec spec : V02CardSpec.values()) {
                    if (spec.inRewardPool && type.equals(spec.type.name().toLowerCase(Locale.ROOT))) {
                        ids.add(spec.localId);
                    }
                }
                if ("attack".equals(type)) { ids.add("PriestStrike"); ids.add("Brand"); }
                if ("skill".equals(type)) { ids.add("PriestDefend"); ids.add("Echo"); }
                for (String id : ids) {
                    BufferedImage portrait = image("cards/" + id + suffix);
                    int w = 250 * scale, h = 190 * scale;
                    assertEquals(id, w, portrait.getWidth());
                    assertEquals(id, h, portrait.getHeight());
                    int[] pixels = portrait.getRGB(0, 0, w, h, null, 0, w);
                    assertTrue(id, distinct.add(java.util.Arrays.hashCode(pixels)));
                    for (int y = 0; y < h; y++) {
                        for (int x = 0; x < w; x++) {
                            assertEquals(id, mask.getRGB(x,y) >>> 24, pixels[y*w+x] >>> 24);
                        }
                    }
                }
            }
            assertEquals(75, distinct.size());
        }
    }
}
