package priestprototype.actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.powers.MetallicizePower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import priestprototype.core.TemporaryHpService;
import priestprototype.core.PowerCopyService;

public class CopySupportedPowerAction extends AbstractGameAction {
    private final AbstractMonster sourceMonster;
    private final int copiedAmount;
    private final int fallbackTempHp;

    public CopySupportedPowerAction(AbstractMonster sourceMonster, int copiedAmount, int fallbackTempHp) {
        this.sourceMonster = sourceMonster;
        this.copiedAmount = Math.max(1, copiedAmount);
        this.fallbackTempHp = Math.max(0, fallbackTempHp);
    }

    @Override public void update() {
        AbstractCreature player = AbstractDungeon.player;
        AbstractPower copy = findCopy(player, sourceMonster, copiedAmount);
        if (copy != null) {
            addToTop(new ApplyPowerAction(player, player, copy, copiedAmount));
        } else {
            TemporaryHpService.gain(player, player, fallbackTempHp);
        }
        isDone = true;
    }

    public static boolean hasSupportedPositivePower(AbstractMonster monster) {
        return !PowerCopyService.positives(monster).isEmpty();
    }

    private static AbstractPower findCopy(AbstractCreature recipient, AbstractMonster monster, int amount) {
        if (recipient == null || monster == null || monster.powers == null) return null;
        if (hasPositive(monster, StrengthPower.POWER_ID)) return new StrengthPower(recipient, amount);
        if (hasPositive(monster, MetallicizePower.POWER_ID)) return new MetallicizePower(recipient, amount);
        if (hasPositive(monster, ArtifactPower.POWER_ID)) return new ArtifactPower(recipient, amount);
        for (PowerCopyService.Snapshot snapshot : PowerCopyService.positives(monster)) {
            AbstractPower copy = PowerCopyService.create(recipient, recipient,
                    new PowerCopyService.Snapshot(snapshot.kind, amount));
            if (copy != null) return copy;
        }
        return null;
    }

    private static boolean hasPositive(AbstractMonster monster, String id) {
        AbstractPower power = monster.getPower(id);
        return power != null && power.amount > 0;
    }
}
