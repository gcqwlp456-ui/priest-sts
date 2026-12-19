package priestprototype.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.powers.DexterityPower;
import priestprototype.character.PriestCharacter;

/** Keep native Dexterity behavior and add the Priest-specific THP scope to its tooltip. */
@SpirePatch(clz = DexterityPower.class, method = "updateDescription")
public class PriestDexterityDescriptionPatch {
    @SpirePostfixPatch
    public static void after(DexterityPower __instance) {
        if (!(__instance.owner instanceof PriestCharacter)) return;
        String[] parts = CardCrawlGame.languagePack
                .getPowerStrings("priestprototype:PriestDexterity").DESCRIPTIONS;
        __instance.description += parts[0] + __instance.amount + parts[1];
    }
}
