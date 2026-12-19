package priestprototype.core;

public final class RuleMath {
    private RuleMath() { }

    public static int spendUpTo(int available, int requested) {
        return Math.min(Math.max(0, available), Math.max(0, requested));
    }

    public static int mindFlayDamage(int available, int perPoint) {
        return spendUpTo(available, 2) * Math.max(0, perPoint);
    }

    public static int mirrorHp(int motherCurrentHp) {
        return Math.max(1, (int) Math.ceil(Math.max(0, motherCurrentHp) * 0.25d));
    }

    public static int mirrorDamage(int baseDamage) {
        return mirrorDamage(baseDamage, false);
    }

    public static int mirrorDamage(int baseDamage, boolean empowered) {
        double ratio = empowered ? 0.75d : 0.50d;
        return baseDamage <= 0 ? 0 : Math.max(0, (int) Math.floor(baseDamage * ratio));
    }

    public static int debuffKindValue(int kinds, int perKind) {
        return Math.max(0, kinds) * Math.max(0, perKind);
    }

    public static int oneAndHalfFloor(int amount) {
        return (int) Math.floor(Math.max(0, amount) * 1.5d);
    }

    public static int prayerStrikeDamage(int temporaryHp) {
        return prayerStrikeDamage(temporaryHp, 5, 2);
    }

    public static int prayerStrikeDamage(int temporaryHp, int baseDamage, int bonusPerFive) {
        return Math.max(0, baseDamage) + (Math.max(0, temporaryHp) / 5) * Math.max(0, bonusPerFive);
    }

    public static int chainPrayerDamage(int cardsPreviouslyPlayed, int baseDamage, int bonusPerCard) {
        return Math.max(0, baseDamage) + Math.max(0, cardsPreviouslyPlayed) * Math.max(0, bonusPerCard);
    }

    public static boolean isFifthCardThisTurn(int includingCurrent) {
        return includingCurrent == 5;
    }

    public static int sharedPainDamage(int actualHpLoss) {
        return Math.max(0, actualHpLoss) / 2;
    }

    public static int sermonDamage(int otherLivingHp, int cap) {
        return Math.min(Math.max(0, otherLivingHp), Math.max(0, cap));
    }
}
