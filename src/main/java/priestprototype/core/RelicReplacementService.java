package priestprototype.core;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import priestprototype.PriestPrototype;
import priestprototype.relics.SacramentalChalice;
import priestprototype.relics.UniversalChalice;

/**
 * Defers starter-relic replacement until BaseMod's post-update hook.
 * Relic onEquip callbacks can run while OverlayMenu is iterating the player's
 * relic list, so mutating that list directly from onEquip is unsafe.
 */
public final class RelicReplacementService {
    private static boolean starterReplacementPending;

    private RelicReplacementService() {}

    public static void scheduleStarterReplacement() {
        starterReplacementPending = true;
    }

    public static boolean shouldReplaceStarter(boolean hasUniversalChalice, boolean hasSacramentalChalice) {
        return hasUniversalChalice && hasSacramentalChalice;
    }

    public static void processPendingReplacement() {
        AbstractPlayer player = AbstractDungeon.player;
        if (player == null) return;

        boolean hasUniversal = player.hasRelic(UniversalChalice.ID);
        boolean hasStarter = player.hasRelic(SacramentalChalice.ID);
        boolean shouldReplace = shouldReplaceStarter(hasUniversal, hasStarter);

        // The second condition repairs a save made between obtaining the boss
        // relic and processing the deferred replacement.
        if (!starterReplacementPending && !shouldReplace) return;

        if (shouldReplace) {
            player.loseRelic(SacramentalChalice.ID);
            PriestPrototype.logger.info("Safely replaced {} with {} after relic-bar update",
                    SacramentalChalice.ID, UniversalChalice.ID);
        }
        starterReplacementPending = false;
    }
}
