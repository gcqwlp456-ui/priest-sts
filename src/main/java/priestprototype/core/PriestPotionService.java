package priestprototype.core;

import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.DexterityPower;
import com.megacrit.cardcrawl.powers.StrengthPower;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Potion semantics are deliberately separate from the cards' debuff counting rules. */
public final class PriestPotionService {
    private PriestPotionService() { }

    public static List<String> cleanseIds(AbstractCreature player) {
        Set<String> ids = new LinkedHashSet<>();
        if (player != null && player.powers != null) {
            for (AbstractPower power : new ArrayList<>(player.powers)) {
                if (power == null || power.ID == null) continue;
                // Non-stacking DEBUFFs may use 0 or -1; they still need removal.
                boolean negativeStat = power.amount < 0 &&
                        (StrengthPower.POWER_ID.equals(power.ID) || DexterityPower.POWER_ID.equals(power.ID));
                if (power.type == AbstractPower.PowerType.DEBUFF || negativeStat) ids.add(power.ID);
            }
        }
        return new ArrayList<>(ids);
    }

    public static void holyOil(AbstractCreature player, int baseAmount) {
        if (player == null || AbstractDungeon.actionManager == null) return;
        List<String> ids = cleanseIds(player);
        // Snapshot signed Dexterity/ Blessing BEFORE removal; gain queues the native THP action first.
        TemporaryHpService.gain(player, player, baseAmount);
        for (String id : ids) {
            AbstractDungeon.actionManager.addToBottom(new RemoveSpecificPowerAction(player, player, id));
        }
    }

    public static boolean isLivingEnemy(AbstractMonster enemy) {
        return enemy != null && !enemy.isDeadOrEscaped() && !enemy.isDead && !enemy.escaped;
    }

    public static void mirrorHeart(AbstractCreature player, List<AbstractMonster> monsters) {
        if (player == null || monsters == null || AbstractDungeon.actionManager == null) return;
        List<PowerCopyService.Snapshot> debuffs = PowerCopyService.debuffs(player);
        List<AbstractMonster> targets = new ArrayList<>();
        List<List<PowerCopyService.Snapshot>> buffs = new ArrayList<>();
        // Freeze BOTH directions before enqueueing anything. Never copy a live Power instance.
        // Mirror entities are independent enemies, as in the existing all-enemy card rules.
        for (AbstractMonster monster : new ArrayList<>(monsters)) {
            if (!isLivingEnemy(monster)) continue;
            targets.add(monster);
            buffs.add(PowerCopyService.positives(monster));
        }
        for (AbstractMonster target : targets) PowerCopyService.applyAll(target, player, debuffs);
        // Each source contributes once, in room order. Native/adapted Power IDs handle stacking.
        // Self source prevents enemy-only onApplyPower callbacks from firing for copied buffs.
        for (List<PowerCopyService.Snapshot> sourceBuffs : buffs) {
            PowerCopyService.applyAll(player, player, sourceBuffs);
        }
    }
}
