package priestprototype.core;

import com.evacipated.cardcrawl.mod.stslib.actions.tempHp.AddTemporaryHPAction;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.characters.Ironclad;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.exordium.Cultist;
import com.megacrit.cardcrawl.powers.AbstractPower;
import org.junit.*;
import priestprototype.cards.V02Card;
import priestprototype.cards.V02CardSpec;
import priestprototype.character.PriestCharacter;
import priestprototype.powers.AdaptedBuffPower;
import priestprototype.powers.PriestPower;
import priestprototype.relics.SacramentalChalice;
import sun.misc.Unsafe;
import java.lang.reflect.Field;
import java.util.ArrayList;
import static org.junit.Assert.*;

/** Real gain service/native action and source callbacks; graphics construction is bypassed. */
public class TemporaryHpServiceScenarios {
    private AbstractPlayer previousPlayer;
    private GameActionManager previousManager;
    private PriestCharacter player;
    private RecordingManager queue;
    private static class RecordingManager extends GameActionManager {
        @Override public void addToBottom(AbstractGameAction action) { actions.add(action); }
    }
    private static class QuietChalice extends SacramentalChalice {
        @Override public void flash() { }
    }
    private static class QuietPower extends PriestPower {
        QuietPower() { super(null, Kind.PRAYER_STRING, 1); }
        @Override public void flash() { }
    }
    private static class QuietAdapted extends AdaptedBuffPower {
        QuietAdapted() { super(null, Kind.METALLICIZE, 1); }
        @Override public void flash() { }
        @Override protected boolean active() { return amount > 0; }
        @Override protected boolean incomingAttack(com.megacrit.cardcrawl.cards.DamageInfo info) { return true; }
    }
    private static <T> T headless(Class<T> type) throws Exception {
        Field field = Unsafe.class.getDeclaredField("theUnsafe"); field.setAccessible(true);
        return type.cast(((Unsafe)field.get(null)).allocateInstance(type));
    }
    private static void setKind(Object power, Class<?> type, Object value) throws Exception {
        Field field = type.getDeclaredField("kind"); field.setAccessible(true); field.set(power,value);
    }
    private static void setSpec(V02Card card, V02CardSpec value) throws Exception {
        Field field = V02Card.class.getDeclaredField("spec"); field.setAccessible(true); field.set(card,value);
    }
    private static void power(AbstractCreature owner, String id, int amount) {
        AbstractPower p = new AbstractPower() { }; p.ID=id; p.amount=amount; p.owner=owner;
        owner.powers.add(p);
    }
    @Before public void setup() throws Exception {
        previousPlayer=AbstractDungeon.player; previousManager=AbstractDungeon.actionManager;
        player=headless(PriestCharacter.class); player.powers=new ArrayList<>();
        AbstractDungeon.player=player; queue=new RecordingManager(); AbstractDungeon.actionManager=queue;
    }
    @After public void restore() {
        AbstractDungeon.player=previousPlayer; AbstractDungeon.actionManager=previousManager;
    }
    private void modifiers(int dex, int blessing) {
        player.powers.clear(); power(player,"Dexterity",dex);
        power(player,PriestPower.id(PriestPower.Kind.BLESSING),blessing);
    }
    @Test public void combinesSignedDexterityAndBlessingThenClamps() {
        int[][] cases={{5,0,0,5},{5,3,0,8},{5,3,2,10},{5,-3,2,4},{2,-5,2,0},{2,-5,4,1}};
        for(int[] c:cases) { modifiers(c[1],c[2]); assertEquals(c[3],TemporaryHpService.previewGain(player,c[0])); }
    }
    @Test public void zeroNegativeAndNullRequestsNeverCreateBonusOnlyEvents() {
        modifiers(20,20);
        TemporaryHpService.gain(player,player,0); TemporaryHpService.gain(player,player,-1);
        TemporaryHpService.gain(null,player,5); assertTrue(queue.actions.isEmpty());
    }
    @Test public void gainQueuesOneNativeActionWithOneCombinedBonus() {
        modifiers(3,2); TemporaryHpService.gain(player,player,5);
        assertEquals(1,queue.actions.size()); AbstractGameAction a=queue.actions.get(0);
        assertTrue(a instanceof AddTemporaryHPAction); assertEquals(10,a.amount);
        assertSame(player,a.target); assertSame(player,a.source);
    }
    @Test public void directCardUsesRawMagicNumberAndAddsModifiersOnlyOnce() throws Exception {
        modifiers(3,2);
        V02Card card=headless(V02Card.class);
        setSpec(card,V02CardSpec.DYING_PRAYER);
        player.currentHealth=player.maxHealth=70;
        card.magicNumber=5; card.use(player,null);
        assertEquals(1,queue.actions.size()); assertEquals(10,queue.actions.get(0).amount);
        assertEquals(5,card.magicNumber);
    }
    @Test public void modifiersAreSnapshottedAtGainCallAndNotReapplied() {
        modifiers(3,2); TemporaryHpService.gain(player,player,5);
        modifiers(9,9); assertEquals(10,queue.actions.get(0).amount);
        TemporaryHpService.gain(player,player,5); assertEquals(23,queue.actions.get(1).amount);
    }
    @Test public void previewsDoNotEnqueueOrMutateAnything() {
        modifiers(3,2);
        for(int i=0;i<10;i++) assertEquals(10,TemporaryHpService.previewGain(player,5));
        assertTrue(queue.actions.isEmpty()); assertEquals(3,player.getPower("Dexterity").amount);
    }
    @Test public void readsRecipientNotSourceAndDoesNotModifyEnemyGains() throws Exception {
        modifiers(3,2); Cultist enemy=headless(Cultist.class); enemy.powers=new ArrayList<>();
        power(enemy,"Dexterity",99);
        TemporaryHpService.gain(player,enemy,5); assertEquals(10,queue.actions.get(0).amount);
        TemporaryHpService.gain(enemy,player,5); assertEquals(5,queue.actions.get(1).amount);
    }
    @Test public void otherCharactersKeepExistingBlessingButNoNewDexterityBonus() throws Exception {
        Ironclad other=headless(Ironclad.class); other.powers=new ArrayList<>(); AbstractDungeon.player=other;
        power(other,"Dexterity",3); power(other,PriestPower.id(PriestPower.Kind.BLESSING),2);
        assertEquals(7,TemporaryHpService.previewGain(other,5));
    }
    @Test public void negativeFinalAmountDoesNotQueueDamageOrPayment() {
        modifiers(-10,1); TemporaryHpService.gain(player,player,2); assertTrue(queue.actions.isEmpty());
    }
    @Test public void relicBaseTwoAndBattleSixEachGetOneBonus() throws Exception {
        modifiers(3,1); QuietChalice relic=headless(QuietChalice.class);
        relic.atTurnStart(); relic.atBattleStart();
        assertEquals(2,queue.actions.size()); assertEquals(6,queue.actions.get(0).amount);
        assertEquals(10,queue.actions.get(1).amount);
        assertEquals(2,SacramentalChalice.TURN_START_TEMP_HP); assertEquals(6,SacramentalChalice.BATTLE_START_TEMP_HP);
    }
    @Test public void separateAbilityTriggersEachGetOneBonus() throws Exception {
        modifiers(3,1); QuietPower p=headless(QuietPower.class);
        setKind(p,PriestPower.class,PriestPower.Kind.HOLY_ASH); p.owner=player; p.amount=2;
        com.megacrit.cardcrawl.cards.red.Strike_Red card=headless(com.megacrit.cardcrawl.cards.red.Strike_Red.class);
        p.onExhaust(card); p.onExhaust(card);
        assertEquals(2,queue.actions.size()); assertEquals(6,queue.actions.get(0).amount);
        assertEquals(6,queue.actions.get(1).amount);
    }
    @Test public void adaptedArmorAndCurlUseSameServiceWithoutDoubleBonus() throws Exception {
        modifiers(3,1);
        for(AdaptedBuffPower.Kind k:new AdaptedBuffPower.Kind[]{AdaptedBuffPower.Kind.METALLICIZE,AdaptedBuffPower.Kind.PLATED_ARMOR}) {
            QuietAdapted p=headless(QuietAdapted.class); setKind(p,AdaptedBuffPower.class,k);
            p.owner=player; p.amount=4; p.atEndOfTurnPreEndTurnCards(true);
        }
        QuietAdapted curl=headless(QuietAdapted.class); setKind(curl,AdaptedBuffPower.class,AdaptedBuffPower.Kind.CURL_UP);
        curl.owner=player; curl.amount=8; curl.onAttacked(null,5); curl.onAttacked(null,5);
        int gains=0, total=0;
        for(AbstractGameAction a:queue.actions) if(a instanceof AddTemporaryHPAction) { gains++; total+=a.amount; }
        assertEquals(3,gains); assertEquals(28,total);
    }
    @Test public void aggregateGainAddsOnceWhileSeparateEventsEachAddOnce() {
        modifiers(3,1); TemporaryHpService.gain(player,player,2*3);
        assertEquals(10,queue.actions.get(0).amount); queue.actions.clear();
        for(int i=0;i<3;i++) TemporaryHpService.gain(player,player,2);
        int total=0; for(AbstractGameAction a:queue.actions) total+=a.amount;
        assertEquals(18,total);
    }
    @Test public void frailDoesNotReduceDirectThpAndOverflowDoesNotTurnIntoLoss() {
        modifiers(3,1); power(player,"Frail",2);
        assertEquals(9,TemporaryHpService.previewGain(player,5));
        assertEquals(Integer.MAX_VALUE,TemporaryHpService.previewGain(player,Integer.MAX_VALUE));
    }
}
