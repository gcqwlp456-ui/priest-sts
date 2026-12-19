package priestprototype.core;

import com.evacipated.cardcrawl.mod.stslib.actions.tempHp.AddTemporaryHPAction;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.LocalizedStrings;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.MonsterGroup;
import com.megacrit.cardcrawl.monsters.exordium.Cultist;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.SacredBark;
import com.megacrit.cardcrawl.rooms.MonsterRoom;
import org.junit.Before;
import org.junit.Test;
import priestprototype.character.PriestCharacter;
import priestprototype.monsters.MirrorMonster;
import priestprototype.potions.HolyOil;
import priestprototype.potions.MirrorHeartPotion;
import priestprototype.powers.AdaptedBuffPower;
import priestprototype.powers.PriestPower;
import sun.misc.Unsafe;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.Assert.*;

public class PriestPotionScenarios {
    private PriestCharacter player;
    private RecordingManager queue;
    private List<AbstractMonster> enemies;
    private static class RecordingManager extends GameActionManager {
        Runnable afterEnqueue;
        @Override public void addToBottom(AbstractGameAction action) {
            actions.add(action);
            if (afterEnqueue != null) { Runnable callback = afterEnqueue; afterEnqueue = null; callback.run(); }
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
        player.relics = new ArrayList<>(); player.isPlayer = true;
        AbstractDungeon.player = player;
        queue = new RecordingManager(); AbstractDungeon.actionManager = queue;
        MonsterRoom room = headless(MonsterRoom.class);
        room.monsters = new MonsterGroup(new AbstractMonster[]{}); enemies = room.monsters.monsters;
        MapRoomNode node = headless(MapRoomNode.class); node.room = room;
        AbstractDungeon.currMapNode = node;
    }
    @Test public void holyOilGainsBeforeBroadCleanseAndDoesNotMutateDuringIteration() throws Exception {
        power(player, "Dexterity", -3, false);
        power(player, PriestPower.id(PriestPower.Kind.BLESSING), 2, false);
        power(player, "Poison", 5, true); power(player, "othermod:Bleeding", 4, true);
        power(player, "No Draw", -1, true); power(player, "Hex", 0, true);
        power(player, "Strength", -2, false); power(player, "Artifact", 2, false);
        int size = player.powers.size(); PriestPotionService.holyOil(player, 12);
        assertEquals(size, player.powers.size()); assertEquals(7, queue.actions.size());
        assertTrue(queue.actions.get(0) instanceof AddTemporaryHPAction); assertEquals(11, queue.actions.get(0).amount);
        for (int i = 1; i < queue.actions.size(); i++) assertTrue(queue.actions.get(i) instanceof RemoveSpecificPowerAction);
        assertFalse(PriestPotionService.cleanseIds(player).contains("Artifact"));
        assertFalse(PriestPotionService.cleanseIds(player).contains(PriestPower.id(PriestPower.Kind.BLESSING)));
    }
    @Test public void zeroThpStillCleansesAndPositiveStatsRemain() {
        power(player, "Dexterity", -20, false); power(player, "Strength", 3, false);
        PriestPotionService.holyOil(player, 12); assertEquals(1, queue.actions.size());
        assertTrue(queue.actions.get(0) instanceof RemoveSpecificPowerAction);
        assertEquals(Collections.singletonList("Dexterity"), PriestPotionService.cleanseIds(player));
    }
    @Test public void allSourcesAreSnapshottedBeforeFirstQueuedAction() throws Exception {
        Cultist a = enemy(Cultist.class); Cultist b = enemy(Cultist.class);
        power(player, "Weakened", 2, true); power(a, "Strength", 3, false); power(b, "Strength", 4, false);
        queue.afterEnqueue = () -> { player.powers.clear(); b.powers.clear(); enemies.clear(); };
        PriestPotionService.mirrorHeart(player, enemies); assertEquals(4, queue.actions.size());
        assertSame(a, queue.actions.get(0).target); assertSame(b, queue.actions.get(1).target);
        assertEquals(2, applied(queue.actions.get(0)).amount); assertEquals(2, applied(queue.actions.get(1)).amount);
        assertEquals(3, applied(queue.actions.get(2)).amount); assertEquals(4, applied(queue.actions.get(3)).amount);
    }
    @Test public void copiesAreFreshRetainOriginalsAndUsePlayerSource() throws Exception {
        Cultist a = enemy(Cultist.class); Cultist b = enemy(Cultist.class);
        AbstractPower poison = power(player, "Poison", 5, true);
        AbstractPower strength = power(a, "Strength", 3, false); power(b, "Artifact", 2, false);
        PriestPotionService.mirrorHeart(player, enemies); assertEquals(4, queue.actions.size());
        assertSame(poison, player.powers.get(0)); assertSame(strength, a.powers.get(0));
        assertNotSame(poison, applied(queue.actions.get(0)));
        assertNotSame(applied(queue.actions.get(0)), applied(queue.actions.get(1)));
        for (AbstractGameAction action : queue.actions) assertSame(player, action.source);
        assertEquals(AbstractPower.PowerType.DEBUFF, applied(queue.actions.get(0)).type);
        assertEquals(AbstractPower.PowerType.BUFF, applied(queue.actions.get(2)).type);
        assertSame(player, applied(queue.actions.get(2)).owner);
        queue.actions.clear(); PriestPotionService.mirrorHeart(player, enemies);
        assertEquals(4, queue.actions.size()); assertEquals(5, poison.amount); assertEquals(3, strength.amount);
    }
    @Test public void livingMirrorsParticipateButDeadEscapedDyingAndHalfDeadDoNot() throws Exception {
        enemy(MirrorMonster.class); enemy(Cultist.class).isDead = true; enemy(Cultist.class).escaped = true;
        enemy(Cultist.class).isDying = true; enemy(Cultist.class).halfDead = true;
        enemies.add(null); power(player, "Frail", 2, true);
        PriestPotionService.mirrorHeart(player, enemies); assertEquals(1, queue.actions.size());
        assertTrue(queue.actions.get(0).target instanceof MirrorMonster);
        assertEquals("Frail", applied(queue.actions.get(0)).ID);
    }
    @Test public void bossMechanicsAndUnknownBleedingAreNotTransplanted() throws Exception {
        Cultist a = enemy(Cultist.class);
        for (String id : new String[]{"Invincible", "Split", "Rebirth", "Life Link", "Minion", "Time Warp", "BeatOfDeath", "Unawakened"}) power(a, id, 200, false);
        power(player, "othermod:Bleeding", 3, true); power(player, "Entangled", -1, true);
        PriestPotionService.mirrorHeart(player, enemies);
        assertTrue(queue.actions.isEmpty()); assertEquals(8, a.powers.size());
        assertEquals(2, PriestPotionService.cleanseIds(player).size());
    }
    @Test public void safeBuffsUsePriestAdaptersAndTransferableDebuffsUseNativePowers() throws Exception {
        Cultist a = enemy(Cultist.class);
        for (String id : new String[]{"Ritual", "Plated Armor", "Curl Up", "Regenerate", "Metallicize"}) power(a, id, 3, false);
        for (String id : new String[]{"Weakened", "Vulnerable", "Frail", "Poison"}) power(player, id, 2, true);
        power(player, "Strength", -2, false);
        PriestPotionService.mirrorHeart(player, enemies); assertEquals(10, queue.actions.size());
        for (int i = 0; i < 5; i++) assertEquals(AbstractPower.PowerType.DEBUFF, applied(queue.actions.get(i)).type);
        assertEquals(-2, queue.actions.get(4).amount);
        for (int i = 5; i < 10; i++) assertTrue(applied(queue.actions.get(i)) instanceof AdaptedBuffPower);
    }
    @Test public void actualPotionConstructorsPotencyCopiesAndSacredBark() throws Exception {
        HolyOil oil = new HolyOil(); MirrorHeartPotion mirror = new MirrorHeartPotion();
        assertEquals(12, oil.getPotency()); assertEquals(AbstractPotion.PotionRarity.COMMON, oil.rarity);
        assertEquals(AbstractPotion.PotionRarity.RARE, mirror.rarity);
        assertEquals(HolyOil.ID, oil.makeCopy().ID); assertEquals(MirrorHeartPotion.ID, mirror.makeCopy().ID);
        assertFalse(oil.targetRequired); assertFalse(mirror.targetRequired);
        SacredBark bark = headless(SacredBark.class);
        Field relicId = com.megacrit.cardcrawl.relics.AbstractRelic.class.getDeclaredField("relicId");
        relicId.setAccessible(true); relicId.set(bark, "SacredBark"); player.relics.add(bark);
        oil.initializeData(); assertEquals(24, oil.getPotency());
        power(player, "Dexterity", 3, false); power(player, PriestPower.id(PriestPower.Kind.BLESSING), 2, false);
        oil.use(null); assertEquals(29, queue.actions.get(0).amount);
        mirror.initializeData(); assertEquals(0, mirror.getPotency());
    }
    @Test public void absentPlayerOrEnemiesIsSafe() {
        PriestPotionService.holyOil(null, 12); PriestPotionService.mirrorHeart(null, enemies);
        PriestPotionService.mirrorHeart(player, null); PriestPotionService.mirrorHeart(player, enemies);
        assertTrue(queue.actions.isEmpty());
    }
}
