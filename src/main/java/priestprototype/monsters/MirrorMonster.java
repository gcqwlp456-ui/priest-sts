package priestprototype.monsters;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import basemod.ReflectionHacks;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.UIStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.EnemyMoveInfo;
import com.megacrit.cardcrawl.powers.*;
import priestprototype.PriestPrototype;
import priestprototype.core.MirrorLayout;
import priestprototype.core.RuleMath;
import priestprototype.core.PowerCopyService;
import priestprototype.core.MirrorIntentProfile;
import priestprototype.powers.SharedPainPower;
import priestprototype.powers.PriestPower;
import priestprototype.relics.UniversalChalice;

import java.util.ArrayList;
import java.util.List;

public class MirrorMonster extends AbstractMonster {
    public static final String ID = PriestPrototype.makeID("EnemyMirror");
    private static final byte MIRRORED_MOVE = 1;
    private static final int SAFE_PROXY_AMOUNT = 1;
    private static final String NAME_UI_ID = PriestPrototype.makeID("MirrorMonsterName");
    private static final String SPRITE = PriestPrototype.imagePath("monsters/mirror_chalice.png");
    private static final float HITBOX_WIDTH = 132.0f;
    private static final float HITBOX_HEIGHT = 158.0f;
    private static final float SPRITE_SIZE = 184.0f;
    public final AbstractMonster mother;
    public final String motherId;

    private boolean retired;
    private boolean deathRewardSent;
    private MirrorIntentProfile currentIntent;
    private float visualTimer;

    public MirrorMonster(AbstractMonster mother, int existingMirrorCount, boolean copyDebuffs, boolean copyPlayerDebuffs) {
        super(mirrorName(originalMother(mother)), ID, initialHp(mother),
                0.0f, 0.0f, HITBOX_WIDTH, HITBOX_HEIGHT, SPRITE, 0.0f, 0.0f);
        this.mother = originalMother(mother);
        this.motherId = this.mother == null ? "unknown" : this.mother.id;
        damage.add(new DamageInfo(this, 0));
        if (mother != null) {
            placeUsingCurrentHitboxes(mother, existingMirrorCount);
            copySafePowers(mother, copyDebuffs);
            if (copyPlayerDebuffs && AbstractDungeon.player != null) {
                for (PowerCopyService.Snapshot snapshot : PowerCopyService.debuffs(AbstractDungeon.player)) {
                    AbstractPower copied = PowerCopyService.create(this, AbstractDungeon.player, snapshot);
                    if (copied != null) addPower(copied);
                }
            }
        }
        syncFromMotherIntent(false);
    }

    private static String safeName(AbstractMonster mother) {
        return mother == null || mother.name == null ? "Enemy" : mother.name;
    }

    private static int initialHp(AbstractMonster source) {
        AbstractMonster original = originalMother(source);
        return RuleMath.mirrorHp(original == null ? 1 : original.currentHealth);
    }

    private static AbstractMonster originalMother(AbstractMonster source) {
        return source instanceof MirrorMonster ? ((MirrorMonster) source).mother : source;
    }

    private static String mirrorName(AbstractMonster mother) {
        String sourceName = safeName(mother);
        try {
            UIStrings strings = CardCrawlGame.languagePack.getUIString(NAME_UI_ID);
            if (strings != null && strings.TEXT != null && strings.TEXT.length > 0) {
                return String.format(strings.TEXT[0], sourceName);
            }
        } catch (RuntimeException ignored) {
            // Localization must never make spawning fail.
        }
        return sourceName + "的镜像";
    }

    private void placeUsingCurrentHitboxes(AbstractMonster source, int ordinal) {
        List<MirrorLayout.Rect> obstacles = new ArrayList<>();
        if (AbstractDungeon.getCurrRoom() != null && AbstractDungeon.getCurrRoom().monsters != null) {
            for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
                if (monster == null || monster.isDeadOrEscaped() || monster.hb == null) continue;
                boolean mirror = monster instanceof MirrorMonster;
                float padX = (mirror ? 18.0f : 28.0f) * Settings.scale;
                float padBelow = (mirror ? 60.0f : 82.0f) * Settings.scale;
                float padAbove = (mirror ? 82.0f : 104.0f) * Settings.scale;
                obstacles.add(new MirrorLayout.Rect(monster.hb.x - padX, monster.hb.y - padBelow,
                        monster.hb.width + padX * 2.0f,
                        monster.hb.height + padBelow + padAbove));
            }
        }
        float preferredX = source.hb == null ? source.drawX : source.hb.cX;
        float preferredY = source.hb == null ? source.drawY : source.hb.y;
        MirrorLayout.Point position = MirrorLayout.choose(Settings.WIDTH, Settings.HEIGHT,
                AbstractDungeon.floorY, hb_w, hb_h, preferredX, preferredY, ordinal, obstacles);
        drawX = position.drawX;
        drawY = position.drawY;
        refreshHitboxLocation();
        refreshIntentHbLocation();
    }

    private void copySafePowers(AbstractMonster source, boolean copyDebuffs) {
        for (PowerCopyService.Snapshot snapshot : PowerCopyService.positives(source)) {
            AbstractPower copied = PowerCopyService.create(this, AbstractDungeon.player, snapshot);
            if (copied != null) addPower(copied);
        }
        if (copyDebuffs) for (PowerCopyService.Snapshot snapshot : PowerCopyService.debuffs(source)) {
            AbstractPower copied = PowerCopyService.create(this, AbstractDungeon.player, snapshot);
            if (copied != null) addPower(copied);
        }
    }

    @Override public void takeTurn() {
        if (mother == null || mother.isDeadOrEscaped()) {
            retireWithMother();
            return;
        }
        // Final-71 Vow of Silence suppresses the mirror's whole turn, including
        // defensive, buff and debuff proxy actions. It does not kill or detach it.
        if (AbstractDungeon.player != null
                && AbstractDungeon.player.hasPower(PriestPower.id(PriestPower.Kind.SILENCE_VOW))) {
            addToBot(new WaitAction(0.1f));
            return;
        }
        if (currentIntent == null) syncFromMotherIntent(false);
        executeMirroredAction(currentIntent);
    }

    @Override protected void getMove(int roll) {
        // Vanilla may force a roll through another mod. Do not use the roll and do not
        // call the mother's AI: copy only its already-finalized move snapshot.
        syncFromMotherIntent(false);
    }

    @Override public void init() {
        // AbstractMonster.init() calls rollMove(), consuming aiRng. Mirrors have no AI
        // roll of their own, so initialize directly and create the same-turn intent now.
        syncFromMotherIntent(false);
        healthBarUpdatedEvent();
        createIntent();
    }

    public void syncFromMotherIntent(boolean refreshDisplay) {
        EnemyMoveInfo move = null;
        if (mother != null) {
            try {
                move = ReflectionHacks.getPrivate(mother, AbstractMonster.class, "move");
            } catch (RuntimeException ignored) {
                // A changed game API must degrade to the public intent fields, not crash combat.
            }
        }
        Intent sourceIntent = move == null ? (mother == null ? Intent.UNKNOWN : mother.intent) : move.intent;
        int sourceDamage = move == null ? (mother == null ? -1 : mother.getIntentBaseDmg()) : move.baseDamage;
        int multiplier = move == null ? 1 : move.multiplier;
        boolean multi = move != null && move.isMultiDamage;
        currentIntent = MirrorIntentProfile.from(sourceIntent, sourceDamage, multiplier, multi);

        int displayDamage = -1;
        if (currentIntent.isAttack()) {
            boolean empowered = AbstractDungeon.player != null && AbstractDungeon.player.hasRelic(UniversalChalice.ID);
            int source = currentIntent.sourceBaseDamage > 0 ? currentIntent.sourceBaseDamage : 6;
            displayDamage = RuleMath.mirrorDamage(source, empowered);
        }
        damage.clear();
        damage.add(new DamageInfo(this, Math.max(0, displayDamage)));
        setMove(MIRRORED_MOVE, currentIntent.displayIntent, displayDamage,
                currentIntent.hitCount, currentIntent.multiDamage);
        if (refreshDisplay) {
            // Re-apply the mirror's independent powers after replacing DamageInfo so
            // the rendered number and the DamageAction output remain identical.
            applyPowers();
            createIntent();
        }
    }

    private void executeMirroredAction(MirrorIntentProfile profile) {
        if (profile == null) {
            addToBot(new WaitAction(0.1f));
            return;
        }
        playChaliceAnimation(profile);
        switch (profile.actionKind) {
            case ATTACK:
                queueAttacks(profile.hitCount);
                break;
            case ATTACK_BUFF:
                queueAttacks(profile.hitCount);
                queueStrength();
                break;
            case ATTACK_DEBUFF:
                queueAttacks(profile.hitCount);
                queueWeak();
                break;
            case ATTACK_DEFEND:
                queueAttacks(profile.hitCount);
                queueBlock();
                break;
            case DEFEND:
                queueBlock();
                break;
            case BUFF:
                queueStrength();
                break;
            case DEBUFF:
                queueWeak();
                break;
            case STRONG_DEBUFF:
                queueVulnerable();
                break;
            case DEFEND_DEBUFF:
                queueBlock();
                queueWeak();
                break;
            case DEFEND_BUFF:
                queueBlock();
                queueStrength();
                break;
            default:
                addToBot(new WaitAction(0.1f));
                break;
        }
    }

    private void queueAttacks(int hitCount) {
        if (AbstractDungeon.player == null) return;
        for (int i = 0; i < Math.max(1, hitCount); i++) {
            addToBot(new DamageAction(AbstractDungeon.player, damage.get(0), AbstractGameAction.AttackEffect.LIGHTNING));
        }
    }

    private void playChaliceAnimation(MirrorIntentProfile profile) {
        flashIntent();
        if (profile != null && profile.isAttack()) useFastAttackAnimation();
        else useHopAnimation();
    }

    private void queueBlock() {
        addToBot(new GainBlockAction(this, this, SAFE_PROXY_AMOUNT));
    }

    private void queueStrength() {
        addToBot(new ApplyPowerAction(this, this, new StrengthPower(this, SAFE_PROXY_AMOUNT), SAFE_PROXY_AMOUNT));
    }

    private void queueWeak() {
        if (AbstractDungeon.player != null) {
            addToBot(new ApplyPowerAction(AbstractDungeon.player, this,
                    new WeakPower(AbstractDungeon.player, SAFE_PROXY_AMOUNT, true), SAFE_PROXY_AMOUNT));
        }
    }

    private void queueVulnerable() {
        if (AbstractDungeon.player != null) {
            addToBot(new ApplyPowerAction(AbstractDungeon.player, this,
                    new VulnerablePower(AbstractDungeon.player, SAFE_PROXY_AMOUNT, true), SAFE_PROXY_AMOUNT));
        }
    }

    @Override public void update() {
        if (!retired && !isDeadOrEscaped() && (mother == null || mother.isDeadOrEscaped())) retireWithMother();
        visualTimer += Gdx.graphics.getDeltaTime();
        if (animationTimer <= 0.0f) {
            animX = 0.0f;
            animY = (float) Math.sin(visualTimer * 2.25f) * 3.0f * Settings.scale;
        }
        super.update();
    }

    /**
     * AbstractMonster renders raster images at their source pixel dimensions.
     * The generated chalice is deliberately high resolution, so draw it at a
     * fixed gameplay size and let the superclass render only health, powers,
     * name, reticle and intent UI.
     */
    @Override public void render(SpriteBatch sb) {
        Texture chalice = img;
        if (!isDead && !escaped && chalice != null) {
            float size = SPRITE_SIZE * Settings.scale;
            float pulse = 1.0f + 0.018f * (float) Math.sin(visualTimer * 3.1f);
            sb.setColor(tint.color);
            sb.draw(chalice, drawX + animX - size / 2.0f, drawY + animY - 5.0f * Settings.scale,
                    size / 2.0f, size / 2.0f, size, size, pulse, pulse, 0.0f,
                    0, 0, chalice.getWidth(), chalice.getHeight(), false, false);
        }
        img = null;
        try {
            super.render(sb);
        } finally {
            img = chalice;
            sb.setColor(Color.WHITE);
        }
    }

    public void retireWithMother() {
        if (retired || isDeadOrEscaped()) return;
        retired = true;
        escape();
    }

    @Override public void die() {
        if (!retired && !deathRewardSent) {
            deathRewardSent = true;
            PriestPower.onMirrorDied();
        }
        super.die();
    }

    @Override public void damage(DamageInfo info) {
        int before = currentHealth;
        super.damage(info);
        int actualHpLoss = Math.max(0, before - currentHealth);
        if (actualHpLoss > 0 && info != null && info.type == DamageInfo.DamageType.NORMAL
                && AbstractDungeon.player != null && AbstractDungeon.player.hasPower(SharedPainPower.POWER_ID)
                && mother != null && !mother.isDeadOrEscaped()) {
            int transfer = RuleMath.sharedPainDamage(actualHpLoss);
            if (transfer > 0) {
                AbstractDungeon.player.getPower(SharedPainPower.POWER_ID).flash();
                addToTop(new DamageAction(mother,
                        new DamageInfo(AbstractDungeon.player, transfer, DamageInfo.DamageType.HP_LOSS),
                        AbstractGameAction.AttackEffect.NONE));
            }
        }
    }
}
