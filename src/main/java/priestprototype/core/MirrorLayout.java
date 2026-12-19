package priestprototype.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Deterministic screen-space placement for the fixed-size Mirror Chalice hitbox. */
public final class MirrorLayout {
    private MirrorLayout() { }

    public static final class Rect {
        public final float x, y, width, height;

        public Rect(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = Math.max(0.0f, width);
            this.height = Math.max(0.0f, height);
        }

        public boolean intersects(Rect other) {
            return other != null && x < other.x + other.width && x + width > other.x
                    && y < other.y + other.height && y + height > other.y;
        }

        public float overlapArea(Rect other) {
            if (!intersects(other)) return 0.0f;
            float overlapWidth = Math.min(x + width, other.x + other.width) - Math.max(x, other.x);
            float overlapHeight = Math.min(y + height, other.y + other.height) - Math.max(y, other.y);
            return Math.max(0.0f, overlapWidth) * Math.max(0.0f, overlapHeight);
        }
    }

    public static final class Point {
        public final float drawX, drawY;

        public Point(float drawX, float drawY) {
            this.drawX = drawX;
            this.drawY = drawY;
        }
    }

    private static final class Candidate {
        final Point point;
        final int stableOrder;
        final float distance;

        Candidate(Point point, int stableOrder, float preferredX, float preferredY, int ordinal) {
            this.point = point;
            this.stableOrder = (stableOrder + ordinal * 5) % 18;
            float dx = point.drawX - preferredX;
            float dy = point.drawY - preferredY;
            this.distance = dx * dx + dy * dy;
        }
    }

    public static Point choose(float screenWidth, float screenHeight, float floorY,
                               float hitboxWidth, float hitboxHeight,
                               float preferredX, float preferredY, int ordinal,
                               List<Rect> obstacles) {
        float halfWidth = hitboxWidth / 2.0f;
        float minX = Math.max(screenWidth * 0.50f + halfWidth, screenWidth * 0.52f);
        float maxX = screenWidth * 0.975f - halfWidth;
        float minY = Math.max(floorY, screenHeight * 0.18f);
        float maxY = Math.min(screenHeight * 0.71f, screenHeight * 0.88f - hitboxHeight);

        float[] xFractions = {0.93f, 0.85f, 0.77f, 0.69f, 0.61f, 0.53f};
        float[] yOffsets = {screenHeight * 0.015f, screenHeight * 0.17f, screenHeight * 0.325f};
        List<Candidate> candidates = new ArrayList<>();
        int order = 0;
        for (float yOffset : yOffsets) {
            float y = clamp(floorY + yOffset, minY, maxY);
            for (float xFraction : xFractions) {
                float x = clamp(screenWidth * xFraction, minX, maxX);
                candidates.add(new Candidate(new Point(x, y), order++, preferredX, preferredY, ordinal));
            }
        }
        Collections.sort(candidates, new Comparator<Candidate>() {
            @Override public int compare(Candidate left, Candidate right) {
                int byDistance = Float.compare(left.distance, right.distance);
                return byDistance != 0 ? byDistance : Integer.compare(left.stableOrder, right.stableOrder);
            }
        });

        List<Rect> safeObstacles = obstacles == null ? Collections.<Rect>emptyList() : obstacles;
        Candidate bestFallback = candidates.get(0);
        float bestOverlap = Float.MAX_VALUE;
        for (Candidate candidate : candidates) {
            Rect hitbox = hitboxAt(candidate.point, hitboxWidth, hitboxHeight);
            float overlap = 0.0f;
            for (Rect obstacle : safeObstacles) overlap += hitbox.overlapArea(obstacle);
            if (overlap == 0.0f) return candidate.point;
            if (overlap < bestOverlap) {
                bestOverlap = overlap;
                bestFallback = candidate;
            }
        }
        return bestFallback.point;
    }

    public static Rect hitboxAt(Point point, float hitboxWidth, float hitboxHeight) {
        return new Rect(point.drawX - hitboxWidth / 2.0f, point.drawY, hitboxWidth, hitboxHeight);
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
