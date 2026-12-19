package priestprototype.core;

/** Pure deterministic calculations introduced by the V0.2.2 card update. */
public final class V022Rules {
    private V022Rules() { }

    public static int sermonGain(int base, int perEnemy, int livingEnemies) {
        return nonNegative(base) + nonNegative(perEnemy) * nonNegative(livingEnemies);
    }

    public static int drainGain(int base, int perDebuffKind, int debuffKinds) {
        return nonNegative(base) + nonNegative(perDebuffKind) * nonNegative(debuffKinds);
    }

    public static int stigmataGain(int base, int conditionalBonus, boolean targetHasDebuff) {
        return nonNegative(base) + (targetHasDebuff ? nonNegative(conditionalBonus) : 0);
    }

    public static int exhaustReward(int exhaustedCards, int perCard) {
        return nonNegative(exhaustedCards) * nonNegative(perCard);
    }

    private static int nonNegative(int value) { return Math.max(0, value); }
}
