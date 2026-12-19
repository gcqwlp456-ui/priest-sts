package priestprototype.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import priestprototype.monsters.MirrorMonster;

/** Refresh linked mirrors only after vanilla has finalized the mother's visible intent. */
@SpirePatch(clz = AbstractMonster.class, method = "createIntent")
public class MirrorIntentSyncPatch {
    @SpirePostfixPatch
    public static void afterCreateIntent(AbstractMonster mother) {
        if (mother == null || mother instanceof MirrorMonster || AbstractDungeon.getCurrRoom() == null
                || AbstractDungeon.getCurrRoom().monsters == null) return;
        for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (monster instanceof MirrorMonster) {
                MirrorMonster mirror = (MirrorMonster) monster;
                if (mirror.mother == mother && !mirror.isDeadOrEscaped()) {
                    mirror.syncFromMotherIntent(true);
                }
            }
        }
    }
}
