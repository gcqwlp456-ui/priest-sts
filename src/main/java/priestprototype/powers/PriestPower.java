package priestprototype.powers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import priestprototype.util.TextureLoader;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.FrailPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.localization.PowerStrings;
import priestprototype.PriestPrototype;
import priestprototype.actions.CreateMirrorAction;
import priestprototype.core.PowerCopyService;
import priestprototype.core.RuleMath;
import priestprototype.core.TemporaryHpService;
import priestprototype.monsters.MirrorMonster;

import java.util.ArrayList;
import java.util.List;

public class PriestPower extends AbstractPower implements OnTemporaryHpPaid {
    public enum Kind {
        PRAYER_STRING("PrayerString"), BLESSING("Blessing"), MORNING_BELL("MorningBell"),
        SANCTUARY("Sanctuary"), CONFESSION("Confession"), SCRIPTURE("Scripture"),
        PENDING_OFFERING("PendingOffering"), BLOOD_KIN("BloodKin"), SILENCE_VOW("SilenceVow"),
        CONGREGATION("Congregation"), COUNTER("Counter"), SHARED_MISERY("SharedMisery"),
        CLEVER_THEFT("CleverTheft"), ASCETIC("Ascetic"), THORN_CROWN("ThornCrown"),
        INCENSE("Incense"), DEVOTION("Devotion"), HOLY_ASH("HolyAsh"),
        THOUSAND_WORDS("ThousandWords");

        public final String localId;
        Kind(String localId) { this.localId = localId; }
    }

    public final Kind kind;
    private int cardsPlayed;
    private int secondaryAmount;
    private int triggerStacks = 1;

    public PriestPower(AbstractCreature owner, Kind kind, int amount) {
        this.kind = kind;
        this.ID = id(kind);
        this.name = com.megacrit.cardcrawl.core.CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        this.owner = owner;
        this.amount = amount;
        this.secondaryAmount = kind == Kind.BLOOD_KIN ? Math.max(0, amount - 1) : 0;
        this.type = PowerType.BUFF;
        loadIcon();
        updateDescription();
    }

    private void loadIcon() {
        if (Gdx.files != null && Gdx.gl != null) {
            String file = kind.localId + "Power.png";
            Texture small = TextureLoader.getTextureNull(PriestPrototype.powerPath(file));
            Texture large = TextureLoader.getTextureNull(PriestPrototype.powerPath("large/" + file));
            if (small != null && large != null) {
                region48 = new AtlasRegion(small, 0, 0, small.getWidth(), small.getHeight());
                region128 = new AtlasRegion(large, 0, 0, large.getWidth(), large.getHeight());
                return;
            }
        }
        loadRegion("brutality");
    }

    public static String id(Kind kind) { return PriestPrototype.makeID(kind.localId + "Power"); }

    @Override public void updateDescription() {
        PowerStrings strings = com.megacrit.cardcrawl.core.CardCrawlGame.languagePack.getPowerStrings(ID);
        String[] parts = strings.DESCRIPTIONS;
        switch (kind) {
            case PRAYER_STRING: case SANCTUARY: case HOLY_ASH:
                description = parts.length >= 2 ? parts[0] + amount + parts[1] : parts[0];
                break;
            case BLOOD_KIN:
                description = parts.length >= 3 ? parts[0] + amount + parts[1] + secondaryAmount + parts[2] : parts[0];
                break;
            case ASCETIC:
                description = parts.length >= 3 ? parts[0] + triggerStacks + parts[1] + amount + parts[2] : parts[0];
                break;
            default:
                description = parts[0];
                break;
        }
    }

    @Override public void stackPower(int stackAmount) {
        if (kind == Kind.BLOOD_KIN) secondaryAmount += Math.max(0, stackAmount - 1);
        if (kind == Kind.ASCETIC) triggerStacks++;
        super.stackPower(stackAmount);
    }

    public void doubleStacks() {
        if (kind == Kind.SILENCE_VOW) return;
        secondaryAmount *= 2;
        triggerStacks *= 2;
        super.stackPower(amount);
    }

    @Override public void onUseCard(AbstractCard card, com.megacrit.cardcrawl.actions.utility.UseCardAction action) {
        if (kind == Kind.PRAYER_STRING) {
            cardsPlayed++;
            if (cardsPlayed >= 3) {
                cardsPlayed = 0;
                flash();
                TemporaryHpService.gain(owner, owner, amount);
            }
        } else if (kind == Kind.MORNING_BELL && card.type == AbstractCard.CardType.SKILL) {
            flash();
            TemporaryHpService.gain(owner, owner, amount);
        } else if (kind == Kind.THOUSAND_WORDS && AbstractDungeon.actionManager != null
                && RuleMath.isFifthCardThisTurn(AbstractDungeon.actionManager.cardsPlayedThisTurn.size())) {
            flash();
            addToBot(new GainEnergyAction(amount));
            addToBot(new DrawCardAction(owner, amount));
        }
    }

    @Override public void onExhaust(AbstractCard card) {
        if (kind == Kind.HOLY_ASH && card != null) {
            flash();
            TemporaryHpService.gain(owner, owner, amount);
        }
    }

    @Override public void atStartOfTurn() {
        if (kind == Kind.SANCTUARY) {
            TemporaryHpService.gain(owner, owner, amount * CreateMirrorAction.countLivingEnemies());
        } else if (kind == Kind.PENDING_OFFERING) {
            TemporaryHpService.gain(owner, owner, amount);
            addToBot(new RemoveSpecificPowerAction(owner, owner, ID));
        } else if (kind == Kind.CONGREGATION) {
            for (int i = 0; i < amount; i++) {
                AbstractMonster target = randomNonMirrorEnemy();
                if (target != null) addToBot(new CreateMirrorAction(target));
            }
        } else if (kind == Kind.CLEVER_THEFT) {
            for (int i = 0; i < amount; i++) {
                AbstractMonster target = randomEnemyWithBuff();
                if (target != null) {
                    List<PowerCopyService.Snapshot> buffs = PowerCopyService.positives(target);
                    if (!buffs.isEmpty()) PowerCopyService.apply(owner, owner, buffs.get(0));
                }
            }
        } else if (kind == Kind.ASCETIC) {
            addToBot(new ApplyPowerAction(owner, owner, new VulnerablePower(owner, triggerStacks, false), triggerStacks));
            addToBot(new ApplyPowerAction(owner, owner, new FrailPower(owner, triggerStacks, false), triggerStacks));
            TemporaryHpService.gain(owner, owner, amount);
        } else if (kind == Kind.DEVOTION && TemporaryHpService.get(owner) >= 20) {
            addToBot(new GainEnergyAction(amount));
        }
    }

    @Override public void atEndOfTurn(boolean isPlayer) {
        if (kind == Kind.INCENSE && TemporaryHpService.get(owner) > 0) {
            addToBot(new ApplyPowerAction(owner, owner, new StrengthPower(owner, amount), amount));
        }
    }

    @Override public int onAttacked(DamageInfo info, int damageAmount) {
        if (kind == Kind.COUNTER && info != null && info.owner instanceof AbstractMonster
                && info.type == DamageInfo.DamageType.NORMAL) {
            addToTop(new ApplyPowerAction(info.owner, owner, new WeakPower(info.owner, amount, PowerCopyService.enemyTurn()), amount));
        }
        return damageAmount;
    }

    @Override public void onTemporaryHpPaid(int paid) {
        if (paid <= 0) return;
        if (kind == Kind.CONFESSION) {
            for (AbstractMonster monster : livingEnemies()) {
                addToBot(new ApplyPowerAction(monster, owner, new VulnerablePower(monster, amount, false), amount));
            }
        } else if (kind == Kind.SCRIPTURE) {
            addToBot(new DrawCardAction(owner, amount));
        }
    }

    public static void onMirrorCreated() {
        PriestPower power = playerPower(Kind.BLOOD_KIN);
        if (power != null) TemporaryHpService.gain(power.owner, power.owner, power.amount);
    }

    public static void onMirrorDied() {
        PriestPower power = playerPower(Kind.BLOOD_KIN);
        if (power != null) TemporaryHpService.gain(power.owner, power.owner, power.secondaryAmount);
    }

    public static void onPlayerDebuffActuallyGained(PowerCopyService.Kind kind, int gained, AbstractCreature source) {
        if (gained <= 0 || kind == null || AbstractDungeon.player == null) return;
        PriestPower thornCrown = playerPower(Kind.THORN_CROWN);
        if (thornCrown != null) {
            thornCrown.flash();
            TemporaryHpService.gain(thornCrown.owner, thornCrown.owner, 3 * thornCrown.amount);
        }
        PriestPower sharedMisery = playerPower(Kind.SHARED_MISERY);
        if (sharedMisery == null || !(source instanceof AbstractMonster)
                || !PowerCopyService.isCopyableDebuff(kind)) return;
        sharedMisery.flash();
        PowerCopyService.Snapshot delta = new PowerCopyService.Snapshot(kind, gained * sharedMisery.amount);
        for (AbstractMonster monster : livingEnemies()) PowerCopyService.apply(monster, sharedMisery.owner, delta);
    }

    private static PriestPower playerPower(Kind kind) {
        if (AbstractDungeon.player == null) return null;
        AbstractPower power = AbstractDungeon.player.getPower(id(kind));
        return power instanceof PriestPower ? (PriestPower) power : null;
    }

    private static ArrayList<AbstractMonster> livingEnemies() {
        ArrayList<AbstractMonster> result = new ArrayList<>();
        if (AbstractDungeon.getCurrRoom() == null || AbstractDungeon.getCurrRoom().monsters == null) return result;
        for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (monster != null && !monster.isDeadOrEscaped()) result.add(monster);
        }
        return result;
    }

    private static AbstractMonster randomNonMirrorEnemy() {
        ArrayList<AbstractMonster> candidates = new ArrayList<>();
        for (AbstractMonster monster : livingEnemies()) if (!(monster instanceof MirrorMonster)) candidates.add(monster);
        return candidates.isEmpty() ? null : candidates.get(AbstractDungeon.cardRandomRng.random(candidates.size() - 1));
    }

    private static AbstractMonster randomEnemyWithBuff() {
        ArrayList<AbstractMonster> candidates = new ArrayList<>();
        for (AbstractMonster monster : livingEnemies()) if (!PowerCopyService.positives(monster).isEmpty()) candidates.add(monster);
        return candidates.isEmpty() ? null : candidates.get(AbstractDungeon.cardRandomRng.random(candidates.size() - 1));
    }
}
