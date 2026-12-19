package priestprototype.core;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MirrorLayoutTest {
    private static final float WIDTH = 1920.0f;
    private static final float HEIGHT = 1080.0f;
    private static final float FLOOR = 280.0f;
    private static final float HB_W = 132.0f;
    private static final float HB_H = 158.0f;

    @Test public void fixedHitboxStaysInsideTheClickableEnemyArea() {
        MirrorLayout.Point point = MirrorLayout.choose(WIDTH, HEIGHT, FLOOR, HB_W, HB_H,
                1440.0f, FLOOR, 0, new ArrayList<MirrorLayout.Rect>());
        MirrorLayout.Rect hitbox = MirrorLayout.hitboxAt(point, HB_W, HB_H);
        assertTrue(hitbox.x >= WIDTH * 0.50f);
        assertTrue(hitbox.x + hitbox.width <= WIDTH);
        assertTrue(hitbox.y >= FLOOR);
        assertTrue(hitbox.y + hitbox.height < HEIGHT * 0.88f);
    }

    @Test public void largeBossHitboxIsAvoidedUsingItsActualBounds() {
        List<MirrorLayout.Rect> obstacles = new ArrayList<>();
        obstacles.add(new MirrorLayout.Rect(1120.0f, 180.0f, 620.0f, 650.0f));
        MirrorLayout.Point point = MirrorLayout.choose(WIDTH, HEIGHT, FLOOR, HB_W, HB_H,
                1430.0f, FLOOR, 0, obstacles);
        assertFalse(MirrorLayout.hitboxAt(point, HB_W, HB_H).intersects(obstacles.get(0)));
    }

    @Test public void repeatedMirrorsReceiveIndependentNonOverlappingHitboxes() {
        List<MirrorLayout.Rect> occupied = new ArrayList<>();
        occupied.add(new MirrorLayout.Rect(1260.0f, 225.0f, 260.0f, 350.0f));
        for (int i = 0; i < 4; i++) {
            MirrorLayout.Point point = MirrorLayout.choose(WIDTH, HEIGHT, FLOOR, HB_W, HB_H,
                    1390.0f, FLOOR, i, occupied);
            MirrorLayout.Rect hitbox = MirrorLayout.hitboxAt(point, HB_W, HB_H);
            for (MirrorLayout.Rect obstacle : occupied) assertFalse(hitbox.intersects(obstacle));
            occupied.add(new MirrorLayout.Rect(hitbox.x - 18.0f, hitbox.y - 60.0f,
                    hitbox.width + 36.0f, hitbox.height + 120.0f));
        }
    }
}
