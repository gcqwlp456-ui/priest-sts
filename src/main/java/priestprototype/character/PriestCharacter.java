package priestprototype.character;

import basemod.abstracts.CustomPlayer;
import basemod.animations.AbstractAnimation;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.evacipated.cardcrawl.modthespire.lib.SpireEnum;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.EnergyManager;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.screens.CharSelectInfo;
import com.megacrit.cardcrawl.rooms.CampfireUI;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import priestprototype.PriestPrototype;
import priestprototype.cards.*;
import priestprototype.relics.SacramentalChalice;

import java.util.ArrayList;

public class PriestCharacter extends CustomPlayer {
    private static final float ATTACK_LUNGE_DURATION = 0.46f;
    private static final float ATTACK_LUNGE_OUT_DURATION = 0.12f;
    private static final float ATTACK_LUNGE_DISTANCE = 80.0f;
    private static final float HIT_RECOIL_DURATION = 0.38f;
    private static final float HIT_RECOIL_OUT_DURATION = 0.09f;
    private static final float HIT_RECOIL_DISTANCE = 32.0f;
    private static final float HIT_RECOIL_DROP = 5.5f;
    private static final float IDLE_VERTICAL_AMPLITUDE = 1.5f;
    private static final float IDLE_HORIZONTAL_AMPLITUDE = 0.6f;
    private static final float IDLE_BREATH_CYCLE = 2.8f;
    private static final float IDLE_DRIFT_CYCLE = 4.6f;
    private static final float IDLE_BLEND_IN_DURATION = 0.22f;
    private static final float MOTION_CARRY_DURATION = 0.08f;
    private static final float DEATH_SETTLE_DURATION = 0.72f;
    private static final float DEATH_START_X = -18.0f;
    private static final float DEATH_START_Y = 30.0f;
    private static final float DEATH_IMPACT_DROP = 5.0f;

    private float idleTime;
    private float idleBlend;
    private float motionStartOffsetX;
    private float motionStartOffsetY;
    private float deathSettleTimer;
    private boolean deathSettling;

    public static class Enums {
        @SpireEnum public static AbstractPlayer.PlayerClass THE_PRIEST;
        @SpireEnum(name = "PRIEST_PROTOTYPE_COLOR") public static AbstractCard.CardColor PRIEST_COLOR;
        @SpireEnum(name = "PRIEST_PROTOTYPE_COLOR") @SuppressWarnings("unused")
        public static CardLibrary.LibraryType PRIEST_LIBRARY;
    }

    private static final String ID = PriestPrototype.makeID("PriestCharacter");
    private static final String[] ORB_TEXTURES = {
            PriestPrototype.imagePath("orb/layer1.png"), PriestPrototype.imagePath("orb/layer2.png"),
            PriestPrototype.imagePath("orb/layer3.png"), PriestPrototype.imagePath("orb/layer4.png"),
            PriestPrototype.imagePath("orb/layer5.png"), PriestPrototype.imagePath("orb/layer6.png"),
            PriestPrototype.imagePath("orb/layer1d.png"), PriestPrototype.imagePath("orb/layer2d.png"),
            PriestPrototype.imagePath("orb/layer3d.png"), PriestPrototype.imagePath("orb/layer4d.png"),
            PriestPrototype.imagePath("orb/layer5d.png")
    };

    private static final class NoAnimation extends AbstractAnimation {
        @Override public Type type() { return Type.NONE; }
    }

    public PriestCharacter(String name) {
        super(name, Enums.THE_PRIEST, ORB_TEXTURES, PriestPrototype.imagePath("orb/vfx.png"), new NoAnimation());
        initializeClass(PriestPrototype.characterPath("player.png"),
                PriestPrototype.characterPath("player.png"), PriestPrototype.characterPath("player.png"),
                PriestPrototype.characterPath("corpse.png"), getLoadout(), 20.0f, -10.0f, 220.0f, 290.0f,
                new EnergyManager(3));
        dialogX = drawX;
        dialogY = drawY + 220.0f * Settings.scale;
    }

    /**
     * Vanilla stretches shoulder textures to 1920x1136 and renders the player
     * again AFTER the campfire options. Our old opaque concept-art crops thus
     * covered the entire UI. Use the transparent silhouette in a bounded area
     * left of the options, in both the normal and hidden campfire phases.
     * Keep the caller's batch active and restore its color for subsequent UI.
     */
    @Override public void renderShoulderImg(SpriteBatch sb) {
        Texture portrait = CampfireUI.hidden ? shoulder2Img : shoulderImg;
        if (portrait == null) return;

        float width = 600.0f * Settings.scale;
        float height = width * portrait.getHeight() / portrait.getWidth();
        float previousColor = sb.getPackedColor();
        try {
            float shade = CampfireUI.hidden ? 0.65f : 1.0f;
            sb.setColor(shade, shade, shade, 1.0f);
            sb.draw(portrait, 0.0f, 0.0f, width, height);
        } finally {
            sb.setColor(previousColor);
        }
    }

    private CharacterStrings strings() { return CardCrawlGame.languagePack.getCharacterString(ID); }
    @Override public CharSelectInfo getLoadout() {
        CharacterStrings s = strings();
        return new CharSelectInfo(s.NAMES[0], s.TEXT[0], 70, 70, 0, 99, 5,
                this, getStartingRelics(), getStartingDeck(), false);
    }
    @Override public ArrayList<String> getStartingDeck() {
        ArrayList<String> deck = new ArrayList<>();
        for (int i = 0; i < 5; i++) deck.add(PriestStrike.ID);
        for (int i = 0; i < 3; i++) deck.add(PriestDefend.ID);
        deck.add(Echo.ID);
        deck.add(Brand.ID);
        return deck;
    }
    @Override public ArrayList<String> getStartingRelics() {
        ArrayList<String> relics = new ArrayList<>();
        relics.add(SacramentalChalice.ID);
        UnlockTracker.markRelicAsSeen(SacramentalChalice.ID);
        return relics;
    }
    @Override public void doCharSelectScreenSelectEffect() {
        CardCrawlGame.sound.playA("HEAL_1", 0.0f);
        CardCrawlGame.screenShake.shake(ScreenShake.ShakeIntensity.LOW, ScreenShake.ShakeDur.SHORT, false);
    }

    /**
     * AbstractPlayer automatically calls this for every ATTACK card.  The
     * Priest uses a slightly longer, more readable lunge than the base
     * animation so her static full-body sprite visibly steps into the hit.
     */
    @Override public void useFastAttackAnimation() {
        captureMotionStart();
        super.useFastAttackAnimation();
        animationTimer = ATTACK_LUNGE_DURATION;
    }

    @Override protected void updateFastAttackAnimation() {
        animationTimer -= Gdx.graphics.getDeltaTime();
        if (animationTimer <= 0.0f) {
            animationTimer = 0.0f;
            animX = 0.0f;
            animY = 0.0f;
            return;
        }

        float elapsed = ATTACK_LUNGE_DURATION - animationTimer;
        float distance = ATTACK_LUNGE_DISTANCE * Settings.scale;
        if (elapsed < ATTACK_LUNGE_OUT_DURATION) {
            float progress = elapsed / ATTACK_LUNGE_OUT_DURATION;
            animX = Interpolation.exp5Out.apply(0.0f, distance, progress);
        } else {
            float progress = (elapsed - ATTACK_LUNGE_OUT_DURATION)
                    / (ATTACK_LUNGE_DURATION - ATTACK_LUNGE_OUT_DURATION);
            animX = Interpolation.fade.apply(distance, 0.0f, progress);
        }
        animY = 0.0f;
        applyMotionCarry(elapsed);
    }

    /**
     * AbstractPlayer calls this after hostile damage survives block and the
     * other damage modifiers.  Active temporary-HP payments never enter this
     * path, so the recoil remains a visual response to a real incoming hit.
     */
    @Override public void useStaggerAnimation() {
        captureMotionStart();
        // The base implementation refuses to start while animY is non-zero.
        // Idle breathing intentionally uses animY, so clear it only for the
        // native state transition after preserving the visual offset above.
        animY = 0.0f;
        super.useStaggerAnimation();
        animationTimer = HIT_RECOIL_DURATION;
    }

    @Override protected void updateStaggerAnimation() {
        animationTimer -= Gdx.graphics.getDeltaTime();
        if (animationTimer <= 0.0f) {
            animationTimer = 0.0f;
            animX = 0.0f;
            animY = 0.0f;
            return;
        }

        float elapsed = HIT_RECOIL_DURATION - animationTimer;
        float distance = HIT_RECOIL_DISTANCE * Settings.scale;
        if (elapsed < HIT_RECOIL_OUT_DURATION) {
            float progress = elapsed / HIT_RECOIL_OUT_DURATION;
            animX = Interpolation.exp5Out.apply(0.0f, -distance, progress);
        } else {
            float progress = (elapsed - HIT_RECOIL_OUT_DURATION)
                    / (HIT_RECOIL_DURATION - HIT_RECOIL_OUT_DURATION);
            animX = Interpolation.fade.apply(-distance, 0.0f, progress);
        }

        float overallProgress = elapsed / HIT_RECOIL_DURATION;
        animY = -(float) Math.sin(Math.PI * overallProgress)
                * HIT_RECOIL_DROP * Settings.scale;
        applyMotionCarry(elapsed);
    }

    @Override public void updateAnimations() {
        super.updateAnimations();

        float deltaTime = Gdx.graphics.getDeltaTime();
        idleTime += deltaTime;
        if (deathSettling) {
            updateDeathSettle(deltaTime);
            return;
        }
        if (isDead || isDying || animationTimer > 0.0f) {
            return;
        }

        idleBlend = Math.min(1.0f, idleBlend + deltaTime / IDLE_BLEND_IN_DURATION);
        float verticalPhase = idleTime * (float) (Math.PI * 2.0d) / IDLE_BREATH_CYCLE;
        float horizontalPhase = idleTime * (float) (Math.PI * 2.0d) / IDLE_DRIFT_CYCLE;
        animX = (float) Math.sin(horizontalPhase) * IDLE_HORIZONTAL_AMPLITUDE
                * Settings.scale * idleBlend;
        animY = (float) Math.sin(verticalPhase) * IDLE_VERTICAL_AMPLITUDE
                * Settings.scale * idleBlend;
    }

    /**
     * Switch to the dedicated horizontal fallen pose, then let it descend and
     * settle instead of snapping instantly into place like the stock static
     * corpse texture.  All offsets are reset when the short sequence ends.
     */
    @Override public void playDeathAnimation() {
        super.playDeathAnimation();
        deathSettling = true;
        deathSettleTimer = DEATH_SETTLE_DURATION;
        idleBlend = 0.0f;
        animationTimer = 0.0f;
        animX = DEATH_START_X * Settings.scale;
        animY = DEATH_START_Y * Settings.scale;
    }

    private void updateDeathSettle(float deltaTime) {
        deathSettleTimer = Math.max(0.0f, deathSettleTimer - deltaTime);
        float progress = 1.0f - deathSettleTimer / DEATH_SETTLE_DURATION;
        animX = Interpolation.fade.apply(DEATH_START_X * Settings.scale, 0.0f, progress);

        float descend = Interpolation.pow2In.apply(DEATH_START_Y * Settings.scale, 0.0f, progress);
        float impactProgress = Math.max(0.0f, (progress - 0.58f) / 0.42f);
        float impact = (float) Math.sin(Math.PI * impactProgress)
                * DEATH_IMPACT_DROP * Settings.scale;
        animY = descend - impact;

        if (deathSettleTimer <= 0.0f) {
            deathSettling = false;
            animX = 0.0f;
            animY = 0.0f;
        }
    }

    private void captureMotionStart() {
        motionStartOffsetX = animX;
        motionStartOffsetY = animY;
        idleBlend = 0.0f;
    }

    private void applyMotionCarry(float elapsed) {
        float carry = 1.0f - Math.min(1.0f, elapsed / MOTION_CARRY_DURATION);
        animX += motionStartOffsetX * carry;
        animY += motionStartOffsetY * carry;
    }

    @Override public String getCustomModeCharacterButtonSoundKey() { return "HEAL_1"; }
    @Override public int getAscensionMaxHPLoss() { return 5; }
    @Override public AbstractCard.CardColor getCardColor() { return Enums.PRIEST_COLOR; }
    @Override public Color getCardTrailColor() { return PriestPrototype.PRIEST_COLOR; }
    @Override public BitmapFont getEnergyNumFont() { return FontHelper.energyNumFontRed; }
    @Override public String getLocalizedCharacterName() { return strings().NAMES[0]; }
    @Override public AbstractCard getStartCardForEvent() { return new PriestStrike(); }
    @Override public String getTitle(PlayerClass playerClass) { return strings().NAMES[1]; }
    @Override public AbstractPlayer newInstance() { return new PriestCharacter(name); }
    @Override public Color getCardRenderColor() { return PriestPrototype.PRIEST_COLOR; }
    @Override public Color getSlashAttackColor() { return PriestPrototype.PRIEST_COLOR; }
    @Override public AbstractGameAction.AttackEffect[] getSpireHeartSlashEffect() {
        return new AbstractGameAction.AttackEffect[]{AbstractGameAction.AttackEffect.BLUNT_LIGHT,
                AbstractGameAction.AttackEffect.SLASH_DIAGONAL, AbstractGameAction.AttackEffect.BLUNT_HEAVY};
    }
    @Override public String getSpireHeartText() { return strings().TEXT[1]; }
    @Override public String getVampireText() { return strings().TEXT[2]; }
}
