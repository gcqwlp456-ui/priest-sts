package priestprototype.patches;

import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.FrailPower;
import priestprototype.core.EnemyFrailRules;

/** Applies native Frail semantics to newly gained enemy block only. */
@SpirePatch(clz = AbstractCreature.class, method = "addBlock", paramtypez = {int.class})
public final class EnemyFrailBlockPatch {
    private EnemyFrailBlockPatch() { }

    @SpirePrefixPatch
    public static void reduceNewEnemyBlock(AbstractCreature creature, @ByRef int[] amount) {
        if (creature == null || creature.isPlayer || amount == null || amount.length == 0 || amount[0] <= 0) return;
        AbstractPower frail = creature.getPower(FrailPower.POWER_ID);
        if (frail == null || frail.amount <= 0) return;
        int adjusted = EnemyFrailRules.adjustedBlock(amount[0], true);
        if (adjusted != amount[0]) frail.flash();
        amount[0] = adjusted;
    }
}
