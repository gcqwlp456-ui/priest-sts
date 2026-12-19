package priestprototype.actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.SpawnMonsterAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import priestprototype.monsters.MirrorMonster;
import priestprototype.powers.PriestPower;

public class CreateMirrorAction extends AbstractGameAction {
    public static final int MAX_LIVING_ENEMIES = 5;
    private final AbstractMonster mother;
    private final boolean copyDebuffs;
    private final boolean allowMirrorSource;
    private final boolean copyPlayerDebuffs;

    public CreateMirrorAction(AbstractMonster mother) { this(mother, false, false, false); }

    public CreateMirrorAction(AbstractMonster mother, boolean copyDebuffs, boolean allowMirrorSource) {
        this(mother, copyDebuffs, allowMirrorSource, false);
    }

    public CreateMirrorAction(AbstractMonster mother, boolean copyDebuffs, boolean allowMirrorSource, boolean copyPlayerDebuffs) {
        this.mother = mother;
        this.copyDebuffs = copyDebuffs;
        this.allowMirrorSource = allowMirrorSource;
        this.copyPlayerDebuffs = copyPlayerDebuffs;
    }

    @Override public void update() {
        int mirrors = countLivingMirrors();
        if (mother != null && (allowMirrorSource || !(mother instanceof MirrorMonster))
                && !mother.isDeadOrEscaped() && countLivingEnemies() < MAX_LIVING_ENEMIES) {
            addToTop(new SpawnMonsterAction(new MirrorMonster(mother, mirrors, copyDebuffs, copyPlayerDebuffs), false));
            PriestPower.onMirrorCreated();
        }
        isDone = true;
    }

    public static int countLivingMirrors() {
        int count = 0;
        if (AbstractDungeon.getCurrRoom() == null || AbstractDungeon.getCurrRoom().monsters == null) return 0;
        for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (monster instanceof MirrorMonster && !monster.isDeadOrEscaped()) count++;
        }
        return count;
    }

    public static int countLivingEnemies() {
        int count = 0;
        if (AbstractDungeon.getCurrRoom() == null || AbstractDungeon.getCurrRoom().monsters == null) return 0;
        for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (monster != null && !monster.isDeadOrEscaped()) count++;
        }
        return count;
    }
}
