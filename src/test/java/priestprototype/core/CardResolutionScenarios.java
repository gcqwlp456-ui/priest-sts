package priestprototype.core;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.LocalizedStrings;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.MonsterGroup;
import com.megacrit.cardcrawl.monsters.exordium.Cultist;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.rooms.MonsterRoom;
import org.junit.Before;
import org.junit.Test;
import priestprototype.character.PriestCharacter;
import priestprototype.monsters.MirrorMonster;
import priestprototype.powers.PriestPower;
import sun.misc.Unsafe;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.Assert.*;

import priestprototype.cards.V02Card;
import priestprototype.cards.V02CardSpec;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.evacipated.cardcrawl.mod.stslib.patches.core.AbstractCreature.TempHPField;

public class CardResolutionScenarios {
    private PriestCharacter player;
    private RecordingManager queue;
    private List<AbstractMonster> enemies;
    private static class RecordingManager extends GameActionManager {
        @Override public void addToTop(AbstractGameAction action) { actions.add(0, action); }
        @Override public void addToBottom(AbstractGameAction action) {
            actions.add(action);
        }
    }
    private static <T> T headless(Class<T> type) throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe"); f.setAccessible(true);
        return type.cast(((Unsafe) f.get(null)).allocateInstance(type));
    }
    private static AbstractPower power(AbstractCreature owner, String id, int amount, boolean debuff) {
        AbstractPower p = new AbstractPower() { }; p.ID = id; p.amount = amount; p.owner = owner;
        p.type = debuff ? AbstractPower.PowerType.DEBUFF : AbstractPower.PowerType.BUFF;
        owner.powers.add(p); return p;
    }
    private <T extends AbstractMonster> T enemy(Class<T> type) throws Exception {
        T e = headless(type); e.powers = new ArrayList<>(); e.currentHealth = 50;
        enemies.add(e); return e;
    }
    private AbstractPower applied(AbstractGameAction action) throws Exception {
        assertTrue(action instanceof ApplyPowerAction);
        Field f = ApplyPowerAction.class.getDeclaredField("powerToApply"); f.setAccessible(true);
        return (AbstractPower) f.get(action);
    }
    @Before public void setup() throws Exception {
        CardCrawlGame.languagePack = headless(LocalizedStrings.class);
        player = headless(PriestCharacter.class); player.powers = new ArrayList<>();
        player.stance = headless(com.megacrit.cardcrawl.stances.NeutralStance.class);
        player.relics = new ArrayList<>(); player.isPlayer = true;
        AbstractDungeon.player = player;
        TempHPField.tempHp.initialize(AbstractCreature.class, "testThp");
        TempHPField.tempHp.set(player, 0);
        queue = new RecordingManager(); AbstractDungeon.actionManager = queue;
        MonsterRoom room = headless(MonsterRoom.class);
        room.monsters = new MonsterGroup(new AbstractMonster[]{}); enemies = room.monsters.monsters;
        MapRoomNode node = headless(MapRoomNode.class); node.room = room;
        AbstractDungeon.currMapNode = node;
    }
    private V02Card card(V02CardSpec spec, int base, int magic) throws Exception {
        V02Card c = headless(V02Card.class);
        Field f = V02Card.class.getDeclaredField("spec");
        f.setAccessible(true);
        f.set(c, spec);
        c.baseDamage = base;
        c.magicNumber = magic;
        c.damageTypeForTurn = DamageInfo.DamageType.NORMAL;
        return c;
    }

    private int output(int index) throws Exception {
        Field f = DamageAction.class.getDeclaredField("info");
        f.setAccessible(true);
        return ((DamageInfo) f.get(queue.actions.get(index))).output;
    }

    @Test public void invalidReplaysDoNothing() throws Exception {
        Cultist ordinary = enemy(Cultist.class);
        for (V02CardSpec spec : new V02CardSpec[]{V02CardSpec.FERRY, V02CardSpec.PATRICIDE,
                V02CardSpec.ACCEPT_VOW, V02CardSpec.COMMUNION, V02CardSpec.SACRIFICE, V02CardSpec.HOLY_HEALING}) {
            card(spec, 0, 4).use(player, ordinary);
        }
        assertTrue(queue.actions.isEmpty());
    }

    @Test public void paidReplayCannotGrantMoreEnergy() throws Exception {
        TempHPField.tempHp.set(player, 6);
        V02Card c = card(V02CardSpec.SACRIFICE, 0, 6);
        c.use(player, null);
        c.use(player, null);
        assertEquals(0, TemporaryHpService.get(player));
        assertEquals(1, queue.actions.size());
    }

    @Test public void chainPrayerPreviewAndPlayAgree() throws Exception {
        Cultist target = enemy(Cultist.class);
        V02Card c = card(V02CardSpec.CHAIN_PRAYER, 4, 2);
        queue.cardsPlayedThisTurn.add(card(V02CardSpec.HUNT, 6, 5));
        c.calculateCardDamage(target);
        assertEquals(6, c.damage);
        queue.cardsPlayedThisTurn.add(c);
        CardQueueItem item = headless(CardQueueItem.class);
        item.card = c;
        queue.cardQueue.add(item);
        c.calculateCardDamage(target);
        c.use(player, target);
        assertEquals(6, output(0));
        assertEquals(4, c.baseDamage);
    }

    @Test public void soulSeizeWaitsForStrength() throws Exception {
        Cultist target = enemy(Cultist.class);
        power(target, "Strength", 3, false);
        V02Card c = card(V02CardSpec.SOUL_SEIZE, 4, 3);
        c.use(player, target);
        assertEquals(2, queue.actions.size());
        player.powers.add(applied(queue.actions.remove(0)));
        queue.actions.remove(0).update();
        assertEquals(3, queue.actions.size());
        for (int i = 0; i < 3; i++) assertEquals(7, output(i));
    }

    @Test public void judgmentSnapshotsBeforePayingAndScalesEachEnemy() throws Exception {
        enemy(Cultist.class);
        Cultist vulnerable = enemy(Cultist.class);
        vulnerable.powers.add(new com.megacrit.cardcrawl.powers.VulnerablePower(vulnerable, 1, false));
        player.powers.add(new com.megacrit.cardcrawl.powers.StrengthPower(player, 2));
        TempHPField.tempHp.set(player, 10);
        V02Card c = card(V02CardSpec.JUDGMENT, 0, 0);
        Field multi = com.megacrit.cardcrawl.cards.AbstractCard.class.getDeclaredField("isMultiDamage");
        multi.setAccessible(true);
        multi.setBoolean(c, true);
        c.calculateCardDamage(null);
        c.use(player, null);
        assertEquals(0, TemporaryHpService.get(player));
        assertEquals(12, output(0));
        assertEquals(18, output(1));
    }

    @Test public void debuffDurationFollowsTurnInsteadOfRecipient() throws Exception {
        Cultist enemy = enemy(Cultist.class);
        for (boolean ended : new boolean[]{true, false}) {
            queue.turnHasEnded = ended;
            for (PowerCopyService.Kind k : new PowerCopyService.Kind[]{PowerCopyService.Kind.WEAK,
                    PowerCopyService.Kind.FRAIL, PowerCopyService.Kind.VULNERABLE}) {
                AbstractPower debuff = PowerCopyService.create(ended ? enemy : player, player,
                        new PowerCopyService.Snapshot(k, 1));
                Field flag = debuff.getClass().getDeclaredField("justApplied");
                flag.setAccessible(true);
                assertEquals(ended, flag.getBoolean(debuff));
            }
        }
    }

    @Test public void counterPrecedesQueuedHits() throws Exception {
        Cultist enemy = enemy(Cultist.class);
        queue.turnHasEnded = true;
        queue.actions.add(new priestprototype.actions.InstantAction(null));
        new PriestPower(player, PriestPower.Kind.COUNTER, 1).onAttacked(new DamageInfo(enemy, 5), 5);
        AbstractPower weak = applied(queue.actions.get(0));
        assertEquals("Weakened", weak.ID);
        weak.atEndOfRound();
        assertEquals(2, queue.actions.size());
    }

    @Test public void amplificationDoublesBothValues() throws Exception {
        for (PriestPower.Kind k : new PriestPower.Kind[]{PriestPower.Kind.BLOOD_KIN, PriestPower.Kind.ASCETIC}) {
            boolean blood = k == PriestPower.Kind.BLOOD_KIN;
            PriestPower p = new PriestPower(player, k, blood ? 3 : 4);
            p.stackPower(p.amount);
            p.doubleStacks();
            Field f = PriestPower.class.getDeclaredField(blood ? "secondaryAmount" : "triggerStacks");
            f.setAccessible(true);
            assertEquals(blood ? 12 : 16, p.amount);
            assertEquals(blood ? 8 : 4, f.getInt(p));
        }
    }

    @Test public void displayedIntentSurvivesMissingMove() throws Exception {
        Cultist target = enemy(Cultist.class);
        target.intent = AbstractMonster.Intent.ATTACK;
        for (String name : new String[]{"intentDmg", "intentMultiAmt"}) {
            Field f = AbstractMonster.class.getDeclaredField(name);
            f.setAccessible(true);
            f.setInt(target, name.equals("intentDmg") ? 7 : 3);
        }
        assertEquals(21, MonsterIntentService.visibleAttackTotal(target));
    }

    @Test public void sharedMiseryReflectsOnlyNewLayersTimesStacks() throws Exception {
        Cultist target = enemy(Cultist.class);
        PriestPower shared = new PriestPower(player, PriestPower.Kind.SHARED_MISERY, 2) {
            @Override public void flash() { }
        };
        player.powers.add(shared);
        queue.turnHasEnded = true;
        PriestPower.onPlayerDebuffActuallyGained(PowerCopyService.Kind.WEAK, 3, target);
        assertEquals(6, applied(queue.actions.get(0)).amount);
        assertSame(target, queue.actions.get(0).target);
    }

    @Test public void staleMirrorOrMotherCannotPayOut() throws Exception {
        Cultist mother = enemy(Cultist.class);
        MirrorMonster mirror = enemy(MirrorMonster.class);
        Field f = MirrorMonster.class.getDeclaredField("mother");
        f.setAccessible(true);
        f.set(mirror, mother);
        for (V02CardSpec spec : new V02CardSpec[]{V02CardSpec.FERRY, V02CardSpec.PATRICIDE}) {
            mother.isDead = true;
            mirror.isDead = false;
            card(spec, 0, 6).use(player, mirror);
            assertFalse(mirror.isDying);
            mother.isDead = false;
            mirror.isDead = true;
            card(spec, 0, 6).use(player, mirror);
        }
        assertTrue(queue.actions.isEmpty());
    }

    @Test public void proliferationUsesOriginalCurrentHealth() throws Exception {
        Cultist mother = enemy(Cultist.class);
        mother.currentHealth = 81;
        MirrorMonster mirror = enemy(MirrorMonster.class);
        mirror.currentHealth = 11;
        Field f = MirrorMonster.class.getDeclaredField("mother");
        f.setAccessible(true);
        f.set(mirror, mother);
        java.lang.reflect.Method hp = MirrorMonster.class.getDeclaredMethod("initialHp", AbstractMonster.class);
        hp.setAccessible(true);
        assertEquals(21, hp.invoke(null, mirror));
    }

    @Test public void silenceVowIsNotAnAmplificationChoice() throws Exception {
        player.powers.add(new PriestPower(player, PriestPower.Kind.SILENCE_VOW, 1));
        new priestprototype.actions.DoubleOneBuffAction(player).update();
        assertTrue(queue.actions.isEmpty());
    }

    @Test public void selfVulnerabilityTicksImmediately() throws Exception {
        card(V02CardSpec.PENANCE_V02, 0, 8).use(player, null);
        AbstractPower vulnerability = applied(queue.actions.get(0));
        queue.actions.clear();
        vulnerability.atEndOfRound();
        assertEquals(1, queue.actions.size());
    }

    @Test public void prayerStrikeIncludesRelicAndRefreshesWithoutAccumulating() throws Exception {
        V02Card c = card(V02CardSpec.PRAYER_STRIKE, 5, 0);
        c.tags = new ArrayList<>();
        java.lang.reflect.Method configure = V02Card.class.getDeclaredMethod("configure");
        configure.setAccessible(true);
        configure.invoke(c);
        player.relics.add(headless(com.megacrit.cardcrawl.relics.StrikeDummy.class));
        TempHPField.tempHp.set(player, 10);
        c.applyPowers();
        assertEquals(12, c.damage);
        c.calculateCardDamage(enemy(Cultist.class));
        assertEquals(12, c.damage);
        TempHPField.tempHp.set(player, 0);
        c.applyPowers();
        assertEquals(8, c.damage);
        assertEquals(5, c.baseDamage);
    }
}
