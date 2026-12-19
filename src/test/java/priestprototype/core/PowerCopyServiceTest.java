package priestprototype.core;

import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.FrailPower;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PowerCopyServiceTest {
    @Test public void frailUsesTheSameSnapshotForCopyingAndEvents() {
        AbstractPower frail = new AbstractPower() { };
        frail.ID = FrailPower.POWER_ID;
        frail.amount = 3;
        frail.type = AbstractPower.PowerType.DEBUFF;

        assertEquals(PowerCopyService.Kind.FRAIL, PowerCopyService.debuffSnapshot(frail).kind);

        PowerCopyService.Snapshot eventSnapshot = PowerCopyService.appliedDebuffSnapshot(frail);
        assertNotNull(eventSnapshot);
        assertEquals(PowerCopyService.Kind.FRAIL, eventSnapshot.kind);
        assertEquals(3, eventSnapshot.amount);
        assertTrue(PowerCopyService.isCopyableDebuff(eventSnapshot.kind));
    }

    @Test public void adaptedNativeBuffsKeepTheirDistinctIdsAndAmounts() {
        String[] ids = {"Ritual", "Plated Armor", "Curl Up", "Regenerate", "Regeneration", "Metallicize"};
        PowerCopyService.Kind[] kinds = {PowerCopyService.Kind.RITUAL, PowerCopyService.Kind.PLATED_ARMOR,
                PowerCopyService.Kind.CURL_UP, PowerCopyService.Kind.REGENERATE, PowerCopyService.Kind.REGEN,
                PowerCopyService.Kind.METALLICIZE};
        for (int i = 0; i < ids.length; i++) {
            AbstractPower power = new AbstractPower() { };
            power.ID = ids[i]; power.amount = i + 1; power.type = AbstractPower.PowerType.BUFF;
            PowerCopyService.Snapshot snapshot = PowerCopyService.removableBuffSnapshot(power);
            assertNotNull(ids[i], snapshot);
            assertEquals(kinds[i], snapshot.kind);
            assertEquals(i + 1, snapshot.amount);
            assertNull(PowerCopyService.debuffSnapshot(power));
        }
    }

    @Test public void expiredFrailAndDeckOnlyDebuffsAreNotCopied() {
        AbstractPower power = new AbstractPower() { };
        power.ID = FrailPower.POWER_ID; power.amount = 0;
        assertNull(PowerCopyService.debuffSnapshot(power));
        power.amount = -1;
        assertNull(PowerCopyService.debuffSnapshot(power));
        power.ID = "No Draw"; power.amount = 1;
        assertNull(PowerCopyService.debuffSnapshot(power));
        assertFalse(PowerCopyService.isCopyableDebuff(PowerCopyService.Kind.ARTIFACT));
    }

    @Test public void artifactIsRemovableButUnknownBossMechanicsAreNot() {
        AbstractPower artifact = new AbstractPower() { };
        artifact.ID = ArtifactPower.POWER_ID;
        artifact.amount = 2;
        artifact.type = AbstractPower.PowerType.BUFF;
        PowerCopyService.Snapshot supported = PowerCopyService.removableBuffSnapshot(artifact);
        assertNotNull(supported);
        assertEquals(PowerCopyService.Kind.ARTIFACT, supported.kind);
        assertEquals(2, supported.amount);

        AbstractPower bossMechanic = new AbstractPower() { };
        bossMechanic.ID = "Invincible";
        bossMechanic.amount = 200;
        bossMechanic.type = AbstractPower.PowerType.BUFF;
        assertNull(PowerCopyService.removableBuffSnapshot(bossMechanic));
    }
}
