package priestprototype.core;

import basemod.ReflectionHacks;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.EnemyMoveInfo;

/** Reads only an enemy's already-finalized visible move; it never rolls or advances AI. */
public final class MonsterIntentService {
    private MonsterIntentService() { }

    public static int visibleAttackTotal(AbstractMonster monster) {
        if (monster == null) return 0;
        EnemyMoveInfo move = null;
        try {
            move = ReflectionHacks.getPrivate(monster, AbstractMonster.class, "move");
        } catch (RuntimeException ignored) {
            // Fall back to the public, already-created intent fields.
        }
        int hits = 1;
        if (move != null) {
            if (move.isMultiDamage) hits = move.multiplier;
        } else {
            try {
                Integer count = ReflectionHacks.getPrivate(monster, AbstractMonster.class, "intentMultiAmt");
                if (count != null) hits = count;
            } catch (RuntimeException ignored) {
                // Unknown game version. Only the displayed per-hit damage is available.
            }
        }
        return visibleAttackTotal(monster.intent, monster.getIntentDmg(), hits);
    }

    static int visibleAttackTotal(AbstractMonster.Intent intent, int displayedDamage, int hits) {
        if (!isAttackIntent(intent) || displayedDamage <= 0) return 0;
        return Math.max(0, displayedDamage) * Math.max(1, hits);
    }

    private static boolean isAttackIntent(AbstractMonster.Intent intent) {
        return intent == AbstractMonster.Intent.ATTACK
                || intent == AbstractMonster.Intent.ATTACK_BUFF
                || intent == AbstractMonster.Intent.ATTACK_DEBUFF
                || intent == AbstractMonster.Intent.ATTACK_DEFEND;
    }
}
