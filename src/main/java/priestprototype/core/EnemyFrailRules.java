package priestprototype.core;

public final class EnemyFrailRules {
    private EnemyFrailRules() { }

    public static int adjustedBlock(int requestedBlock, boolean frailIsActive) {
        if (requestedBlock <= 0 || !frailIsActive) return requestedBlock;
        return (int) Math.floor(requestedBlock * 0.75F);
    }
}
