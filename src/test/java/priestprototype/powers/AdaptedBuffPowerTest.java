package priestprototype.powers;

import com.megacrit.cardcrawl.cards.DamageInfo;
import org.junit.Test;
import static org.junit.Assert.*;

/** Exercises real power callbacks, recording their effects without a graphics context. */
public class AdaptedBuffPowerTest {
    private static class RecordingPower extends AdaptedBuffPower {
        int strength, hp, healing, reductions, removals;
        boolean living = true, attacked = true;
        RecordingPower(Kind kind, int amount) { super(null, kind, amount, false); }
        @Override protected boolean active() { return living && amount > 0; }
        @Override protected boolean incomingAttack(DamageInfo info) { return attacked; }
        @Override protected void gainStrength() { strength += amount; }
        @Override protected void gainTemporaryHp() { hp += amount; }
        @Override protected void heal() { healing += amount; }
        @Override protected void reducePlate() { reductions++; amount--; }
        @Override protected void consumeCurl() { removals++; }
    }

    @Test public void ritualOnlyGrantsStrengthAtStartAndDoesNotDecay() {
        RecordingPower p = new RecordingPower(AdaptedBuffPower.Kind.RITUAL, 3);
        p.atEndOfTurn(true); p.atEndOfRound();
        assertEquals(0, p.strength);
        p.atStartOfTurn(); p.atStartOfTurn();
        assertEquals(6, p.strength); assertEquals(3, p.amount);
    }

    @Test public void platedArmorCountsBlockedAttacksAndNextEndUsesRemainingLayers() {
        RecordingPower p = new RecordingPower(AdaptedBuffPower.Kind.PLATED_ARMOR, 3);
        p.atEndOfTurnPreEndTurnCards(false);
        assertEquals(0, p.hp);
        p.atEndOfTurnPreEndTurnCards(true);
        assertEquals(3, p.hp);
        assertEquals(0, p.onAttacked(null, 0)); // all damage absorbed
        p.atEndOfTurnPreEndTurnCards(true);
        assertEquals(5, p.hp); assertEquals(2, p.amount);
        p.onAttacked(null, 4); p.onAttacked(null, 4); p.onAttacked(null, 4);
        assertEquals(3, p.reductions); assertEquals(0, p.amount);
    }

    @Test public void curlUpLatchesBeforeQueuedRemovalAndNeverReducesCurrentDamage() {
        RecordingPower p = new RecordingPower(AdaptedBuffPower.Kind.CURL_UP, 8);
        assertEquals(5, p.onAttacked(null, 5));
        p.onAttacked(null, 5); p.onAttacked(null, 0);
        assertEquals(8, p.hp); assertEquals(1, p.removals);
    }

    @Test public void nonAttackEventsDoNotConsumeEitherDefence() {
        for (AdaptedBuffPower.Kind kind : new AdaptedBuffPower.Kind[]{AdaptedBuffPower.Kind.CURL_UP, AdaptedBuffPower.Kind.PLATED_ARMOR}) {
            RecordingPower p = new RecordingPower(kind, 4); p.attacked = false;
            p.onAttacked(null, 4);
            assertEquals(0, p.hp + p.removals + p.reductions);
        }
    }

    @Test public void persistentRegenerationHealsOnlyAtOwnerEndAndKeepsStacks() {
        RecordingPower p = new RecordingPower(AdaptedBuffPower.Kind.REGENERATE, 4);
        p.atEndOfTurn(false); p.atStartOfTurn(); p.atEndOfRound();
        assertEquals(0, p.healing);
        p.atEndOfTurn(true); p.atEndOfTurn(true);
        assertEquals(8, p.healing); assertEquals(4, p.amount);
    }

    @Test public void metallicizeProducesTempHpOncePerOwnerEndWithoutDecay() {
        RecordingPower p = new RecordingPower(AdaptedBuffPower.Kind.METALLICIZE, 3);
        p.atEndOfTurnPreEndTurnCards(true); p.atEndOfTurn(true); p.atEndOfRound();
        assertEquals(3, p.hp); assertEquals(3, p.amount);
    }

    @Test public void deadOwnersCannotProduceEffects() {
        for (AdaptedBuffPower.Kind kind : AdaptedBuffPower.Kind.values()) {
            RecordingPower p = new RecordingPower(kind, 3); p.living = false;
            p.atStartOfTurn(); p.atEndOfTurnPreEndTurnCards(true); p.atEndOfTurn(true); p.onAttacked(null, 5);
            assertEquals(0, p.strength + p.hp + p.healing + p.reductions + p.removals);
        }
    }

    @Test public void onlyPositiveExternalNormalAttacksQualify() {
        assertTrue(AdaptedBuffPower.qualifiesAttack(true, false, DamageInfo.DamageType.NORMAL, 7));
        assertFalse(AdaptedBuffPower.qualifiesAttack(true, false, DamageInfo.DamageType.NORMAL, 0));
        assertFalse(AdaptedBuffPower.qualifiesAttack(true, true, DamageInfo.DamageType.NORMAL, 7));
        assertFalse(AdaptedBuffPower.qualifiesAttack(false, false, DamageInfo.DamageType.NORMAL, 7));
        assertFalse(AdaptedBuffPower.qualifiesAttack(true, false, DamageInfo.DamageType.HP_LOSS, 7));
        assertFalse(AdaptedBuffPower.qualifiesAttack(true, false, DamageInfo.DamageType.THORNS, 7));
    }
}
