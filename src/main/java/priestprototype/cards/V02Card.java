package priestprototype.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.unique.AttackFromDeckToHandAction;
import com.megacrit.cardcrawl.actions.unique.DiscardPileToTopOfDeckAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.*;
import priestprototype.PriestPrototype;
import priestprototype.actions.ChooseDrawPileCardCostZeroAction;
import priestprototype.actions.CreateMirrorAction;
import priestprototype.actions.DoubleOneBuffAction;
import priestprototype.actions.ExhaustChosenCardForTempHpAction;
import priestprototype.actions.ExhaustStatusCurseAction;
import priestprototype.actions.InstantAction;
import priestprototype.core.DebuffCountService;
import priestprototype.core.MonsterIntentService;
import priestprototype.core.PowerCopyService;
import priestprototype.core.RuleMath;
import priestprototype.core.TemporaryHpService;
import priestprototype.core.V022Rules;
import priestprototype.monsters.MirrorMonster;
import priestprototype.powers.PriestPower;

import java.util.ArrayList;
import java.util.List;

public class V02Card extends PriestCard {
    public final V02CardSpec spec;
    private int secondaryNumber;
    private int lastHandBase = Integer.MIN_VALUE;

    public V02Card(V02CardSpec spec) {
        super(PriestPrototype.makeID(spec.localId), spec.cost, spec.type,
                spec.inRewardPool ? spec.rarity : CardRarity.SPECIAL, spec.target, !spec.inRewardPool);
        this.spec = spec;
        configure();
        if (type == CardType.ATTACK && baseDamage < 0) baseDamage = damage = 0;
        if (spec == V02CardSpec.RECKONING || spec == V02CardSpec.JUDGMENT) isMultiDamage = true;
        if (spec == V02CardSpec.PATRICIDE || spec == V02CardSpec.MARTYR_EXPLOSION)
            damageTypeForTurn = damageType = DamageInfo.DamageType.THORNS;
    }

    private void configure() {
        switch (spec) {
            case STIGMATA: baseDamage = 5; baseMagicNumber = magicNumber = 2; secondaryNumber = 2; break;
            case SERMON: baseMagicNumber = magicNumber = 3; secondaryNumber = 2; break;
            case DRAIN: baseMagicNumber = magicNumber = 3; secondaryNumber = 3; break;
            case PRAYER_READING: baseMagicNumber = magicNumber = 2; secondaryNumber = 1; break;
            case STEAL_PRAYER: secondaryNumber = 1; break;
            case CONTAGION: baseMagicNumber = magicNumber = 3; break;
            case RETORT: baseMagicNumber = magicNumber = 3; secondaryNumber = 1; break;
            case SILENT_PRAYER: baseMagicNumber = magicNumber = 2; break;
            case DYING_PRAYER: baseMagicNumber = magicNumber = 6; secondaryNumber = 14; break;
            case REQUIEM: baseDamage = 4; baseMagicNumber = magicNumber = 3; secondaryNumber = 1; isMultiDamage = true; break;
            case INTERROGATION: baseDamage = 5; baseMagicNumber = magicNumber = 1; break;
            case HYMN: baseMagicNumber = magicNumber = 3; secondaryNumber = 1; break;
            case PRAYER_STRING: baseMagicNumber = magicNumber = 3; break;
            case PRE_PRAYER: baseMagicNumber = magicNumber = 50; break;
            case SANCTUARY: baseMagicNumber = magicNumber = 2; break;
            case DOUBLE_CONSECRATION: exhaust = true; break;
            case RECKONING: baseMagicNumber = magicNumber = 5; break;
            case COMMUNION: baseMagicNumber = magicNumber = 4; secondaryNumber = 2; break;
            case PRAYER_STRIKE: tags.add(CardTags.STRIKE); baseDamage = 5; secondaryNumber = 2; break;
            case SACRIFICE: baseMagicNumber = magicNumber = 6; secondaryNumber = 1; break;
            case HOLY_WRATH: secondaryNumber = 0; break;
            case PIETY: baseMagicNumber = magicNumber = 1; break;
            case HOLY_ENLIGHTENMENT: exhaust = true; break;
            case HOLY_HEALING: baseMagicNumber = magicNumber = 12; secondaryNumber = 6; exhaust = true; break;
            case JUDGMENT: selfRetain = true; break;
            case REPLICA: baseMagicNumber = magicNumber = 0; break;
            case FERRY: baseMagicNumber = magicNumber = 4; break;
            case MARTYR_EXPLOSION: baseMagicNumber = magicNumber = 6; break;
            case PATRICIDE: baseMagicNumber = magicNumber = 6; break;
            case HUNT: baseDamage = 6; baseMagicNumber = magicNumber = 5; break;
            case BLOOD_KIN: baseMagicNumber = magicNumber = 3; secondaryNumber = 2; break;
            case ECHOES_RISING: isMultiDamage = true; baseDamage = 6; break;
            case PROLIFERATION: exhaust = true; break;
            case TRIPLE_PRAYER: baseMagicNumber = magicNumber = 3; break;
            case BLESSING_AMPLIFICATION: exhaust = true; break;
            case ACCEPT_VOW: baseMagicNumber = magicNumber = 6; exhaust = true; break;
            case HOLY_PUNISHMENT: baseDamage = 8; baseMagicNumber = magicNumber = 3; break;
            case PURGE: baseDamage = 12; break;
            case CHAIN_PRAYER: baseDamage = 4; baseMagicNumber = magicNumber = 2; break;
            case SOUL_SEIZE: baseDamage = 4; baseMagicNumber = magicNumber = 3; break;
            case SHARED_SIN: baseMagicNumber = magicNumber = 5; break;
            case PENANCE_V02: baseMagicNumber = magicNumber = 8; break;
            case DISCIPLINE: baseMagicNumber = magicNumber = 2; break;
            case BURDEN: baseDamage = 10; break;
            case CRUCIFIXION: baseDamage = 8; baseMagicNumber = magicNumber = 4; break;
            case SWIFT_PRAYER: baseDamage = 3; baseMagicNumber = magicNumber = 1; break;
            case SUFFERING_SHIELD: baseMagicNumber = magicNumber = 4; break;
            case SEEK_COMMANDMENT: exhaust = true; break;
            case ATONEMENT: baseMagicNumber = magicNumber = 5; break;
            case MARTYRDOM: baseDamage = 6; baseMagicNumber = magicNumber = 4; break;
            case CONSECRATION: baseMagicNumber = magicNumber = 1; secondaryNumber = 1; exhaust = true; break;
            case TEMPERING: baseMagicNumber = magicNumber = 2; secondaryNumber = 2; exhaust = true; break;
            case ASCETIC: baseMagicNumber = magicNumber = 4; break;
            case EXTREME_VOW: exhaust = true; break;
            case HOLY_LIGHT_V02: baseDamage = 5; isMultiDamage = true; break;
            case LITANY: baseDamage = 3; baseMagicNumber = magicNumber = 3; break;
            case KOWTOW: baseDamage = 7; break;
            case HOLY_HAMMER: baseDamage = 14; break;
            case ADMONITION: baseDamage = 12; baseMagicNumber = magicNumber = 2; break;
            case EXORCISM: baseDamage = 9; break;
            case PURIFICATION: case ABSOLUTION: baseMagicNumber = magicNumber = 4; break;
            case HOLY_ASH: baseMagicNumber = magicNumber = 3; break;
            case REVISIT: baseDamage = 6; break;
            default: break;
        }
    }

    private int dynamicBase(AbstractMonster target) {
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null || spec == null) return baseDamage;
        switch (spec) {
            case RECKONING: case JUDGMENT: return TemporaryHpService.get(p);
            case HOLY_JUDGMENT: return RuleMath.oneAndHalfFloor(TemporaryHpService.get(p));
            case HOLY_WRATH: return TemporaryHpService.get(p) / 2;
            case PRAYER_STRIKE: return RuleMath.prayerStrikeDamage(TemporaryHpService.get(p), baseDamage, secondaryNumber);
            case HUNT: return baseDamage + CreateMirrorAction.countLivingMirrors() * magicNumber;
            case HOLY_PUNISHMENT: return baseDamage + magicNumber * PowerCopyService.debuffKinds(target);
            case MARTYRDOM: return baseDamage + magicNumber * PowerCopyService.debuffKinds(p);
            case CRUCIFIXION: return baseDamage + (PowerCopyService.debuffKinds(p) > 0 ? magicNumber : 0);
            case SHARED_SIN: return magicNumber * (PowerCopyService.debuffLayers(p) + PowerCopyService.debuffLayers(target));
            case CHAIN_PRAYER:
                List<AbstractCard> played = AbstractDungeon.actionManager == null ? null
                        : AbstractDungeon.actionManager.cardsPlayedThisTurn;
                int count = played == null ? 0 : played.size();
                // During useCard the current card is already logged. Hand previews count every previous play.
                if (count > 0 && played.get(count - 1) == this && !AbstractDungeon.actionManager.cardQueue.isEmpty()
                        && AbstractDungeon.actionManager.cardQueue.get(0).card == this) count--;
                return RuleMath.chainPrayerDamage(count, baseDamage, magicNumber);
            default: return baseDamage;
        }
    }

    @Override public void update() {
        super.update();
        // Temporary HP, mirror count and play history can change without a power event.
        if (spec == null) return;
        switch (spec) {
            case RECKONING: case JUDGMENT: case HOLY_JUDGMENT: case HOLY_WRATH:
            case PRAYER_STRIKE: case HUNT: case CHAIN_PRAYER:
                AbstractPlayer player = AbstractDungeon.player;
                if (player != null && player.hand != null && player.hand.contains(this)
                        && lastHandBase != dynamicBase(null)) applyPowers();
                break;
            default: break;
        }
    }

    @Override public void applyPowers() {
        lastHandBase = dynamicBase(null);
        calculateWithBase(null, lastHandBase, true);
    }

    @Override public void calculateCardDamage(AbstractMonster target) {
        calculateWithBase(target, dynamicBase(target), false);
    }

    private void calculateWithBase(AbstractMonster target, int value, boolean preview) {
        int original = baseDamage;
        try {
            baseDamage = value;
            if (preview) super.applyPowers();
            else super.calculateCardDamage(target);
            if (value != original) isDamageModified = damage != original;
        } finally {
            baseDamage = original;
        }
    }

    @Override public boolean canUse(AbstractPlayer p, AbstractMonster m) {
        if (!super.canUse(p, m)) return false;
        int required = requiredTempHp();
        if (required > 0 && !TemporaryHpService.canPay(p, required)) {
            cantUseMessage = "临时生命不足 " + required + " 点。";
            return false;
        }
        if (spec == V02CardSpec.ACCEPT_VOW && (!living(m) || PowerCopyService.debuffs(m).isEmpty())) {
            cantUseMessage = "目标没有可复制的减益。";
            return false;
        }
        if (requiresMirrorTarget() && !validMirror(m)) {
            cantUseMessage = "必须选择一个分身。";
            return false;
        }
        if (createsMirror() && (m == null || m instanceof MirrorMonster)) {
            cantUseMessage = "不能选择分身作为母体。";
            return false;
        }
        if (createsMirror() && CreateMirrorAction.countLivingEnemies() >= CreateMirrorAction.MAX_LIVING_ENEMIES) {
            cantUseMessage = "场上敌人数量已达上限。";
            return false;
        }
        if (spec == V02CardSpec.PURIFICATION && (p == null || p.hand.size() <= 1)) {
            cantUseMessage = "手牌中没有其他可消耗的牌。";
            return false;
        }
        return true;
    }

    private int requiredTempHp() {
        switch (spec) {
            case COMMUNION: case SACRIFICE: case HOLY_HEALING: return magicNumber;
            default: return 0;
        }
    }

    private static boolean living(AbstractMonster target) {
        return target != null && !target.isDead && !target.escaped && !target.isDeadOrEscaped();
    }

    private static boolean validMirror(AbstractMonster target) {
        if (!(target instanceof MirrorMonster) || !living(target)) return false;
        AbstractMonster mother = ((MirrorMonster) target).mother;
        return living(mother);
    }

    private boolean requiresMirrorTarget() { return spec == V02CardSpec.FERRY || spec == V02CardSpec.PATRICIDE; }
    private boolean createsMirror() {
        return spec == V02CardSpec.REPLICA || spec == V02CardSpec.SCAPEGOAT
                || spec == V02CardSpec.TRIPLE_PRAYER;
    }

    @Override public void use(final AbstractPlayer p, final AbstractMonster m) {
        if (requiresMirrorTarget() && !validMirror(m)) return;
        int price = requiredTempHp();
        if (price > 0 && !TemporaryHpService.payExact(p, price)) return;
        switch (spec) {
            case SERMON:
                TemporaryHpService.gain(p, p, V022Rules.sermonGain(magicNumber, secondaryNumber,
                        CreateMirrorAction.countLivingEnemies())); break;
            case DRAIN:
                TemporaryHpService.gain(p, p, V022Rules.drainGain(magicNumber, secondaryNumber,
                        PowerCopyService.debuffKinds(m))); break;
            case PRAYER_READING:
                addToBot(new DrawCardAction(p, magicNumber));
                addToBot(new DiscardAction(p, p, secondaryNumber, false));
                break;
            case STIGMATA:
                hit(p, m, damage, AbstractGameAction.AttackEffect.SLASH_HORIZONTAL);
                TemporaryHpService.gain(p, p, V022Rules.stigmataGain(magicNumber, secondaryNumber,
                        PowerCopyService.debuffKinds(m) > 0));
                break;
            case SILENT_PRAYER: addToBot(new DrawCardAction(p, 1)); TemporaryHpService.gain(p, p, magicNumber); break;
            case DYING_PRAYER: TemporaryHpService.gain(p, p, p.currentHealth * 2 < p.maxHealth ? secondaryNumber : magicNumber); break;
            case REQUIEM:
                attackAll(p);
                for (AbstractMonster enemy : livingEnemies()) addToBot(new ApplyPowerAction(enemy, p,
                        new WeakPower(enemy, secondaryNumber, false), secondaryNumber));
                TemporaryHpService.gain(p, p, magicNumber); break;
            case HYMN:
                int gain = CreateMirrorAction.countLivingEnemies() * magicNumber;
                for (AbstractMonster enemy : livingEnemies()) gain += PowerCopyService.debuffKinds(enemy);
                TemporaryHpService.gain(p, p, gain); break;
            case PRAYER_STRING: applyPriestPower(p, PriestPower.Kind.PRAYER_STRING, magicNumber); break;
            case PRE_PRAYER:
                int planned = MonsterIntentService.visibleAttackTotal(m);
                TemporaryHpService.gain(p, p, planned * magicNumber / 100);
                break;
            case BLESSING: applyPriestPower(p, PriestPower.Kind.BLESSING, 1); break;
            case SANCTUARY: applyPriestPower(p, PriestPower.Kind.SANCTUARY, magicNumber); break;
            case DOUBLE_CONSECRATION: TemporaryHpService.gain(p, p, TemporaryHpService.get(p)); break;
            case RECKONING: {
                int paid = TemporaryHpService.payAll(p);
                attackAll(p);
                addToBot(new DrawCardAction(p, paid / magicNumber));
                break;
            }
            case COMMUNION: addToBot(new DrawCardAction(p, secondaryNumber)); break;
            case HOLY_JUDGMENT: { TemporaryHpService.payAll(p); attack(p, m); break; }
            case SACRIFICE: addToBot(new GainEnergyAction(secondaryNumber)); break;
            case HOLY_WRATH:
                attack(p, m);
                if (secondaryNumber > 0) applyRandomDebuff(p, m);
                break;
            case CONFESSION: applyPriestPower(p, PriestPower.Kind.CONFESSION, 1); break;
            case PIETY: addToBot(new ApplyPowerAction(p, p, new DexterityPower(p, magicNumber), magicNumber)); break;
            case HOLY_ENLIGHTENMENT: addToBot(new ChooseDrawPileCardCostZeroAction(p, 3)); break;
            case HOLY_HEALING: addToBot(new HealAction(p, p, secondaryNumber)); break;
            case JUDGMENT: { TemporaryHpService.payAll(p); attackAll(p); break; }
            case SCRIPTURE: applyPriestPower(p, PriestPower.Kind.SCRIPTURE, 1); break;
            case REPLICA:
                addToBot(new CreateMirrorAction(m, true, false));
                if (magicNumber > 0) TemporaryHpService.gain(p, p, magicNumber);
                break;
            case FERRY: ferry(p, (MirrorMonster)m, magicNumber); break;
            case MARTYR_EXPLOSION: martyrExplosion(p, magicNumber); break;
            case SCAPEGOAT: addToBot(new CreateMirrorAction(m, false, false, true)); break;
            case PATRICIDE: patricide(p, (MirrorMonster)m, magicNumber); break;
            case HUNT: attack(p, m); break;
            case BLOOD_KIN: applyPriestPower(p, PriestPower.Kind.BLOOD_KIN, magicNumber); break;
            case ECHOES_RISING:
                int waves=CreateMirrorAction.countLivingEnemies(); for(int i=0;i<waves;i++) attackAll(p); break;
            case SILENCE_VOW: applyPriestPower(p, PriestPower.Kind.SILENCE_VOW, 1); break;
            case CONGREGATION: applyPriestPower(p, PriestPower.Kind.CONGREGATION, 1); break;
            case PROLIFERATION:
                for (AbstractMonster enemy : new ArrayList<AbstractMonster>(livingEnemies())) if (enemy instanceof MirrorMonster) addToBot(new CreateMirrorAction(enemy, true, true));
                break;
            case TRIPLE_PRAYER:
                addToBot(new CreateMirrorAction(m));
                PowerCopyService.applyAll(p, p, PowerCopyService.positives(m));
                addToBot(new InstantAction(new Runnable(){ public void run(){ TemporaryHpService.gain(p,p,CreateMirrorAction.countLivingEnemies()*magicNumber); }}));
                break;
            case BLESSING_AMPLIFICATION: addToBot(new DoubleOneBuffAction(p)); break;
            case STEAL_PRAYER:
                List<PowerCopyService.Snapshot> stolen=PowerCopyService.removableBuffs(m);
                for (int i = 0; i < secondaryNumber && i < stolen.size(); i++) {
                    PowerCopyService.Snapshot selected=stolen.get(i);
                    PowerCopyService.remove(m,p,selected);
                    PowerCopyService.apply(p,p,selected);
                }
                break;
            case CONTAGION:
                TemporaryHpService.gain(p,p,magicNumber);
                final List<PowerCopyService.Snapshot> infection=PowerCopyService.debuffs(m);
                for (AbstractMonster enemy : livingEnemies()) if (enemy != m) PowerCopyService.applyAll(enemy,p,infection);
                break;
            case RETORT:
                TemporaryHpService.gain(p,p,magicNumber);
                List<PowerCopyService.Snapshot> own=PowerCopyService.debuffs(p);
                for(int i=0;i<secondaryNumber && i<own.size();i++) PowerCopyService.apply(m,p,own.get(i));
                break;
            case INTERROGATION:
                hit(p,m,damage,AbstractGameAction.AttackEffect.BLUNT_LIGHT);
                addToBot(new ApplyPowerAction(m,p,new WeakPower(m,magicNumber,false),magicNumber));
                addToBot(new ApplyPowerAction(m,p,new VulnerablePower(m,magicNumber,false),magicNumber)); break;
            case ACCEPT_VOW:
                List<PowerCopyService.Snapshot> choices = PowerCopyService.debuffs(m);
                if (!living(m) || choices.isEmpty()) return;
                PowerCopyService.apply(p, p, choices.get(0));
                TemporaryHpService.gain(p, p, magicNumber);
                break;
            case MIRROR_PRAYER:
                List<PowerCopyService.Snapshot> playerDebuffs=PowerCopyService.debuffs(p);
                for(AbstractMonster enemy:livingEnemies()) PowerCopyService.applyAll(enemy,p,playerDebuffs); break;
            case HOLY_PUNISHMENT: attack(p, m); break;
            case PURGE: for(AbstractMonster enemy:livingEnemies()) if(PowerCopyService.debuffKinds(enemy)>0) { calculateCardDamage(enemy); attack(p, enemy); } break;
            case CHAIN_PRAYER: attack(p, m); break;
            case COUNTER: applyPriestPower(p,PriestPower.Kind.COUNTER,1); break;
            case SOUL_SEIZE:
                PowerCopyService.applyAll(p,p,PowerCopyService.positives(m));
                final int hits = magicNumber;
                addToBot(new InstantAction(() -> {
                    if (!living(m)) return;
                    calculateCardDamage(m);
                    for (int i = 0; i < hits; i++) {
                        addToTop(new DamageAction(m, new DamageInfo(p, damage, damageTypeForTurn),
                                AbstractGameAction.AttackEffect.BLUNT_HEAVY));
                    }
                }));
                break;
            case SHARED_MISERY: applyPriestPower(p,PriestPower.Kind.SHARED_MISERY,1); break;
            case EMPATHY:
                PowerCopyService.applyAll(m,p,PowerCopyService.debuffs(p));
                PowerCopyService.applyAll(p,p,PowerCopyService.positives(m)); break;
            case CLEVER_THEFT: applyPriestPower(p,PriestPower.Kind.CLEVER_THEFT,1); break;
            case SHARED_SIN: attack(p, m); break;
            case PENANCE_V02:
                addToBot(new ApplyPowerAction(p,p,new VulnerablePower(p,1,false),1)); TemporaryHpService.gain(p,p,magicNumber); break;
            case DISCIPLINE:
                addToBot(new ApplyPowerAction(p,p,new FrailPower(p,1,false),1)); addToBot(new DrawCardAction(p,magicNumber)); break;
            case BURDEN: hit(p,m,damage,AbstractGameAction.AttackEffect.BLUNT_LIGHT); addToBot(new ApplyPowerAction(p,p,new FrailPower(p,1,false),1)); break;
            case CRUCIFIXION: attack(p, m); break;
            case SWIFT_PRAYER:
                hit(p,m,damage,AbstractGameAction.AttackEffect.LIGHTNING);
                TemporaryHpService.gain(p,p,magicNumber);
                break;
            case ASCETIC: applyPriestPower(p,PriestPower.Kind.ASCETIC,magicNumber); break;
            case THORN_CROWN: applyPriestPower(p,PriestPower.Kind.THORN_CROWN,1); break;
            case SUFFERING_SHIELD: TemporaryHpService.gain(p,p,magicNumber*PowerCopyService.debuffKinds(p)); break;
            case ATONEMENT:
                List<String> cleanse=DebuffCountService.activePowerIds(p);
                for(String powerId:cleanse) addToBot(new RemoveSpecificPowerAction(p,p,powerId));
                TemporaryHpService.gain(p,p,magicNumber*cleanse.size()); break;
            case MARTYRDOM: attack(p, m); break;
            case CONSECRATION:
                if (magicNumber > 0) addToBot(new ApplyPowerAction(p,p,new VulnerablePower(p,magicNumber,false),magicNumber));
                addToBot(new ApplyPowerAction(p,p,new FrailPower(p,secondaryNumber,false),secondaryNumber));
                addToBot(new GainEnergyAction(2)); break;
            case TEMPERING:
                addToBot(new ApplyPowerAction(p,p,new VulnerablePower(p,magicNumber,false),magicNumber));
                addToBot(new ApplyPowerAction(p,p,new StrengthPower(p,secondaryNumber),secondaryNumber)); break;
            case EXTREME_VOW: PowerCopyService.applyAll(p,p,PowerCopyService.selfDebuffs(p)); break;
            case HOLY_LIGHT_V02: attackAll(p); break;
            case LITANY: for(int i=0;i<magicNumber;i++) hit(p,m,damage,AbstractGameAction.AttackEffect.LIGHTNING); break;
            case INCENSE: applyPriestPower(p,PriestPower.Kind.INCENSE,1); break;
            case CHANT: addToBot(new ApplyPowerAction(p,p,new BurstPower(p,1),1)); break;
            case KOWTOW:
                hit(p,m,damage,AbstractGameAction.AttackEffect.BLUNT_LIGHT);
                addToBot(new DrawCardAction(p,1)); break;
            case HOLY_HAMMER: hit(p,m,damage,AbstractGameAction.AttackEffect.BLUNT_HEAVY); break;
            case ADMONITION:
                hit(p,m,damage,AbstractGameAction.AttackEffect.SLASH_HEAVY);
                addToBot(new ApplyPowerAction(m,p,new WeakPower(m,magicNumber,false),magicNumber)); break;
            case PURIFICATION: addToBot(new ExhaustChosenCardForTempHpAction(p,magicNumber)); break;
            case SEEK_COMMANDMENT: addToBot(new AttackFromDeckToHandAction(1)); break;
            case EXORCISM:
                List<PowerCopyService.Snapshot> removable=PowerCopyService.removableBuffs(m);
                hit(p,m,damage,AbstractGameAction.AttackEffect.FIRE);
                for(PowerCopyService.Snapshot snapshot:removable) PowerCopyService.remove(m,p,snapshot);
                break;
            case ABSOLUTION: addToBot(new ExhaustStatusCurseAction(p,magicNumber)); break;
            case HOLY_ASH: applyPriestPower(p,PriestPower.Kind.HOLY_ASH,magicNumber); break;
            case THOUSAND_WORDS: applyPriestPower(p,PriestPower.Kind.THOUSAND_WORDS,1); break;
            case REVISIT:
                hit(p,m,damage,AbstractGameAction.AttackEffect.SLASH_HORIZONTAL);
                addToBot(new DiscardPileToTopOfDeckAction(p));
                break;
            case PRAYER_STRIKE:
                attack(p, m);
                break;
            default: break;
        }
    }

    private void applyPriestPower(AbstractPlayer p, PriestPower.Kind kind, int amount) {
        addToBot(new ApplyPowerAction(p,p,new PriestPower(p,kind,amount),amount));
    }

    private void ferry(AbstractPlayer p, MirrorMonster mirror, int gainPerKind) {
        int kinds = PowerCopyService.debuffKinds(mirror);
        PowerCopyService.applyAll(mirror.mother,p,PowerCopyService.debuffs(mirror));
        mirror.die();
        TemporaryHpService.gain(p,p,kinds * gainPerKind);
    }

    private void martyrExplosion(AbstractPlayer p, int damagePerMirror) {
        for(AbstractMonster enemy:new ArrayList<AbstractMonster>(livingEnemies())) {
            if(enemy instanceof MirrorMonster && !enemy.isDeadOrEscaped()) {
                enemy.die();
                for (AbstractMonster target : livingEnemies()) hit(p, target, damagePerMirror, AbstractGameAction.AttackEffect.FIRE);
            }
        }
    }

    private void patricide(AbstractPlayer p, MirrorMonster mirror, int damageToOthers) {
        mirror.die();
        for(AbstractMonster enemy:livingEnemies()) if(enemy!=mirror) hit(p, enemy, damageToOthers, AbstractGameAction.AttackEffect.FIRE);
    }

    private void applyRandomDebuff(AbstractPlayer p, AbstractMonster m) {
        if (m == null || AbstractDungeon.cardRandomRng == null) return;
        int roll = AbstractDungeon.cardRandomRng.random(2);
        AbstractPower debuff = roll == 0 ? new WeakPower(m, 1, false)
                : roll == 1 ? new VulnerablePower(m, 1, false)
                : new FrailPower(m, 1, false);
        addToBot(new ApplyPowerAction(m, p, debuff, 1));
    }

    private ArrayList<AbstractMonster> livingEnemies() {
        ArrayList<AbstractMonster> result=new ArrayList<>();
        if(AbstractDungeon.getCurrRoom()==null||AbstractDungeon.getCurrRoom().monsters==null)return result;
        for(AbstractMonster enemy:AbstractDungeon.getCurrRoom().monsters.monsters) if (living(enemy)) result.add(enemy);
        return result;
    }

    private void hit(AbstractPlayer p, AbstractMonster m, int amount, AbstractGameAction.AttackEffect effect) {
        if(m!=null)addToBot(new DamageAction(m,new DamageInfo(p,Math.max(0,amount),damageTypeForTurn),effect));
    }

    private void attack(AbstractPlayer p, AbstractMonster target) {
        hit(p, target, damage, AbstractGameAction.AttackEffect.BLUNT_HEAVY);
    }

    // AbstractPlayer.useCard snapshots the complete per-target array before temporary HP is paid.
    private void attackAll(AbstractPlayer p) {
        List<AbstractMonster> enemies = AbstractDungeon.getMonsters().monsters;
        for (int i = 0; i < enemies.size(); i++) {
            AbstractMonster enemy = enemies.get(i);
            if (living(enemy)) hit(p, enemy, multiDamage[i], AbstractGameAction.AttackEffect.FIRE);
        }
    }

    @Override public void upgrade() {
        if(upgraded)return; upgradeName();
        switch(spec){
            case SERMON: case DRAIN: upgradeMagicNumber(1); secondaryNumber++; break;
            case STIGMATA: upgradeMagicNumber(1); secondaryNumber++; break;
            case PRAYER_READING: upgradeMagicNumber(1); break;
            case SILENT_PRAYER: upgradeMagicNumber(2); break;
            case DYING_PRAYER: upgradeMagicNumber(2); secondaryNumber += 4; break;
            case REQUIEM: upgradeDamage(2); upgradeMagicNumber(1); break;
            case HYMN: case PRAYER_STRING: case SANCTUARY: upgradeMagicNumber(1); break;
            case PRE_PRAYER: upgradeMagicNumber(50); break;
            case BLESSING: case DOUBLE_CONSECRATION: case CONFESSION: case COUNTER:
            case EXTREME_VOW: case CHANT: upgradeBaseCost(0); break;
            case PRAYER_STRIKE: secondaryNumber = 3; break;
            case RECKONING: case COMMUNION: case TEMPERING: upgradeMagicNumber(-1); break;
            case SACRIFICE: upgradeMagicNumber(-2); break;
            case HOLY_WRATH: secondaryNumber = 1; break;
            case PIETY: upgradeMagicNumber(1); break;
            case HOLY_ENLIGHTENMENT: exhaust = false; break;
            case HOLY_HEALING: upgradeMagicNumber(-2); secondaryNumber += 2; break;
            case HOLY_JUDGMENT: case SCAPEGOAT: case PROLIFERATION: case MIRROR_PRAYER:
            case SHARED_MISERY: case EMPATHY: case CLEVER_THEFT: case THORN_CROWN:
            case INCENSE: upgradeBaseCost(1); break;
            case JUDGMENT: case SCRIPTURE: case SILENCE_VOW: case CONGREGATION: upgradeBaseCost(2); break;
            case REPLICA: upgradeMagicNumber(4); break;
            case FERRY: case MARTYR_EXPLOSION: case PATRICIDE: case CONTAGION:
            case CRUCIFIXION: case SUFFERING_SHIELD: case ATONEMENT: case ASCETIC:
            case PURIFICATION: case ABSOLUTION: upgradeMagicNumber(2); break;
            case HUNT: upgradeDamage(2); upgradeMagicNumber(1); break;
            case BLOOD_KIN: upgradeMagicNumber(1); secondaryNumber++; break;
            case ECHOES_RISING: upgradeDamage(2); break;
            case TRIPLE_PRAYER: case SHARED_SIN: case HOLY_ASH: upgradeMagicNumber(1); break;
            case STEAL_PRAYER: case RETORT: secondaryNumber = 2; break;
            case INTERROGATION: upgradeMagicNumber(1); break;
            case BLESSING_AMPLIFICATION: upgradeBaseCost(0); break;
            case CHAIN_PRAYER: upgradeMagicNumber(1); break;
            case ACCEPT_VOW: upgradeMagicNumber(3); break;
            case HOLY_PUNISHMENT: case MARTYRDOM: case ADMONITION:
                upgradeDamage(2); upgradeMagicNumber(1); break;
            case PURGE: case HOLY_HAMMER: upgradeDamage(4); break;
            case EXORCISM: case BURDEN: case PENANCE_V02: case HOLY_LIGHT_V02:
                if (spec == V02CardSpec.EXORCISM || spec == V02CardSpec.BURDEN || spec == V02CardSpec.HOLY_LIGHT_V02) upgradeDamage(3);
                else upgradeMagicNumber(3);
                break;
            case SOUL_SEIZE: case DISCIPLINE: upgradeMagicNumber(1); break;
            case SWIFT_PRAYER: upgradeDamage(2); upgradeMagicNumber(1); break;
            case LITANY: upgradeDamage(1); break;
            case CONSECRATION: upgradeMagicNumber(-1); break;
            case KOWTOW: upgradeDamage(2); break;
            case SEEK_COMMANDMENT: exhaust = false; break;
            case THOUSAND_WORDS: upgradeBaseCost(1); break;
            case REVISIT: upgradeDamage(2); break;
            default: break;
        }
        String upgradedDescription = com.megacrit.cardcrawl.core.CardCrawlGame.languagePack
                .getCardStrings(cardID).UPGRADE_DESCRIPTION;
        if (upgradedDescription != null) rawDescription = upgradedDescription;
        initializeDescription();
    }

    @Override public AbstractCard makeCopy(){ return new V02Card(spec); }
}
