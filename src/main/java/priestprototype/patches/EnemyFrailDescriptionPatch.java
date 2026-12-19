package priestprototype.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.FrailPower;

@SpirePatch(clz = FrailPower.class, method = "updateDescription")
public class EnemyFrailDescriptionPatch {
    @SpirePostfixPatch
    public static void after(FrailPower __instance) {
        if (__instance.owner == null || __instance.owner.isPlayer) return;
        PowerStrings text = CardCrawlGame.languagePack.getPowerStrings("priestprototype:EnemyFrail");
        __instance.description = text.DESCRIPTIONS[0] + __instance.amount + text.DESCRIPTIONS[1];
    }
}
