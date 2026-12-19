package priestprototype.core;

import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Immutable, RNG-free description of the part of a monster move that a mirror
 * is allowed to reproduce. It deliberately contains no reference to the
 * mother's AI or move history.
 */
public final class MirrorIntentProfile {
    public enum ActionKind {
        ATTACK, ATTACK_BUFF, ATTACK_DEBUFF, ATTACK_DEFEND,
        DEFEND, BUFF, DEBUFF, STRONG_DEBUFF, DEFEND_DEBUFF, DEFEND_BUFF,
        WAIT
    }

    public final AbstractMonster.Intent displayIntent;
    public final ActionKind actionKind;
    public final int sourceBaseDamage;
    public final int hitCount;
    public final boolean multiDamage;
    public final boolean supported;

    private MirrorIntentProfile(AbstractMonster.Intent displayIntent, ActionKind actionKind,
                                int sourceBaseDamage, int hitCount, boolean multiDamage,
                                boolean supported) {
        this.displayIntent = displayIntent;
        this.actionKind = actionKind;
        this.sourceBaseDamage = Math.max(0, sourceBaseDamage);
        this.hitCount = Math.max(1, hitCount);
        this.multiDamage = multiDamage && this.hitCount > 1;
        this.supported = supported;
    }

    public static MirrorIntentProfile from(AbstractMonster.Intent sourceIntent, int baseDamage,
                                           int multiplier, boolean isMultiDamage) {
        AbstractMonster.Intent intent = sourceIntent == null ? AbstractMonster.Intent.UNKNOWN : sourceIntent;
        int hits = isMultiDamage && multiplier > 1 ? multiplier : 1;
        switch (intent) {
            case ATTACK:
                return attack(intent, ActionKind.ATTACK, baseDamage, hits, isMultiDamage);
            case ATTACK_BUFF:
                return attack(intent, ActionKind.ATTACK_BUFF, baseDamage, hits, isMultiDamage);
            case ATTACK_DEBUFF:
                return attack(intent, ActionKind.ATTACK_DEBUFF, baseDamage, hits, isMultiDamage);
            case ATTACK_DEFEND:
                return attack(intent, ActionKind.ATTACK_DEFEND, baseDamage, hits, isMultiDamage);
            case DEFEND:
                return nonAttack(intent, ActionKind.DEFEND);
            case BUFF:
                return nonAttack(intent, ActionKind.BUFF);
            case DEBUFF:
                return nonAttack(intent, ActionKind.DEBUFF);
            case STRONG_DEBUFF:
                return nonAttack(intent, ActionKind.STRONG_DEBUFF);
            case DEFEND_DEBUFF:
                return nonAttack(intent, ActionKind.DEFEND_DEBUFF);
            case DEFEND_BUFF:
                return nonAttack(intent, ActionKind.DEFEND_BUFF);
            case NONE:
            case SLEEP:
            case STUN:
                return new MirrorIntentProfile(intent, ActionKind.WAIT, 0, 1, false, true);
            default:
                // MAGIC, ESCAPE, DEBUG and UNKNOWN may represent summons, phase changes,
                // scripted exits or other unsafe AI. A mirror advertises UNKNOWN and waits.
                return new MirrorIntentProfile(AbstractMonster.Intent.UNKNOWN, ActionKind.WAIT,
                        0, 1, false, false);
        }
    }

    private static MirrorIntentProfile attack(AbstractMonster.Intent intent, ActionKind kind,
                                               int baseDamage, int hits, boolean multiDamage) {
        return new MirrorIntentProfile(intent, kind, baseDamage, hits, multiDamage, true);
    }

    private static MirrorIntentProfile nonAttack(AbstractMonster.Intent intent, ActionKind kind) {
        return new MirrorIntentProfile(intent, kind, 0, 1, false, true);
    }

    public boolean isAttack() {
        return actionKind == ActionKind.ATTACK || actionKind == ActionKind.ATTACK_BUFF
                || actionKind == ActionKind.ATTACK_DEBUFF || actionKind == ActionKind.ATTACK_DEFEND;
    }
}
