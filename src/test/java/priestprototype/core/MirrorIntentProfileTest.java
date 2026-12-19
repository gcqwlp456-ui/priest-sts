package priestprototype.core;

import com.megacrit.cardcrawl.monsters.AbstractMonster;
import org.junit.Test;

import static org.junit.Assert.*;

public class MirrorIntentProfileTest {
    @Test public void attackAndMultiAttackKeepTheirIntentShape() {
        MirrorIntentProfile single = MirrorIntentProfile.from(AbstractMonster.Intent.ATTACK, 10, 1, false);
        assertEquals(AbstractMonster.Intent.ATTACK, single.displayIntent);
        assertEquals(1, single.hitCount);
        assertFalse(single.multiDamage);
        assertTrue(single.isAttack());

        MirrorIntentProfile multi = MirrorIntentProfile.from(AbstractMonster.Intent.ATTACK_DEBUFF, 8, 3, true);
        assertEquals(AbstractMonster.Intent.ATTACK_DEBUFF, multi.displayIntent);
        assertEquals(3, multi.hitCount);
        assertTrue(multi.multiDamage);
        assertEquals(4, RuleMath.mirrorDamage(multi.sourceBaseDamage));
        assertEquals(6, RuleMath.mirrorDamage(multi.sourceBaseDamage, true));
    }

    @Test public void standardNonAttackIntentsMapToMatchingActions() {
        assertEquals(MirrorIntentProfile.ActionKind.DEFEND,
                MirrorIntentProfile.from(AbstractMonster.Intent.DEFEND, -1, 1, false).actionKind);
        assertEquals(MirrorIntentProfile.ActionKind.BUFF,
                MirrorIntentProfile.from(AbstractMonster.Intent.BUFF, -1, 1, false).actionKind);
        assertEquals(MirrorIntentProfile.ActionKind.DEBUFF,
                MirrorIntentProfile.from(AbstractMonster.Intent.DEBUFF, -1, 1, false).actionKind);
        assertEquals(MirrorIntentProfile.ActionKind.DEFEND_BUFF,
                MirrorIntentProfile.from(AbstractMonster.Intent.DEFEND_BUFF, -1, 1, false).actionKind);
    }

    @Test public void unsafeSpecialIntentsBecomeVisibleUnknownWaits() {
        MirrorIntentProfile magic = MirrorIntentProfile.from(AbstractMonster.Intent.MAGIC, -1, 1, false);
        assertEquals(AbstractMonster.Intent.UNKNOWN, magic.displayIntent);
        assertEquals(MirrorIntentProfile.ActionKind.WAIT, magic.actionKind);
        assertFalse(magic.supported);
        assertFalse(magic.isAttack());
    }

    @Test public void profilesAreIndependentForMultipleMirrors() {
        MirrorIntentProfile first = MirrorIntentProfile.from(AbstractMonster.Intent.ATTACK, 12, 2, true);
        MirrorIntentProfile second = MirrorIntentProfile.from(AbstractMonster.Intent.DEFEND, -1, 1, false);
        assertEquals(AbstractMonster.Intent.ATTACK, first.displayIntent);
        assertEquals(2, first.hitCount);
        assertEquals(AbstractMonster.Intent.DEFEND, second.displayIntent);
        assertEquals(1, second.hitCount);
    }
}
