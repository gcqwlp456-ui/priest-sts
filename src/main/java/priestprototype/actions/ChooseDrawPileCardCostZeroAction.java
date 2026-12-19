package priestprototype.actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.UIStrings;
import priestprototype.PriestPrototype;

/** Select one of the top cards of the draw pile and make it free this turn. */
public class ChooseDrawPileCardCostZeroAction extends AbstractGameAction {
    private final AbstractPlayer player;
    private final int choiceCount;

    public ChooseDrawPileCardCostZeroAction(AbstractPlayer player, int choiceCount) {
        this.player = player;
        this.choiceCount = Math.max(1, choiceCount);
        this.duration = this.startDuration = Settings.ACTION_DUR_FAST;
    }

    @Override public void update() {
        if (player == null || player.drawPile == null || player.drawPile.isEmpty()) {
            isDone = true;
            return;
        }
        if (duration == startDuration) {
            CardGroup choices = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
            int size = player.drawPile.size();
            for (int i = size - 1; i >= Math.max(0, size - choiceCount); i--) {
                choices.addToTop(player.drawPile.group.get(i));
            }
            if (choices.size() == 1) {
                moveToHand(choices.getTopCard());
                isDone = true;
                return;
            }
            AbstractDungeon.gridSelectScreen.open(choices, 1, text(0, "Choose a card. It costs 0 this turn."), false);
            tickDuration();
            return;
        }
        if (!AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
            AbstractCard selected = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
            AbstractDungeon.gridSelectScreen.selectedCards.clear();
            moveToHand(selected);
            isDone = true;
            return;
        }
        tickDuration();
    }

    private void moveToHand(AbstractCard card) {
        if (card == null || !player.drawPile.contains(card)) return;
        card.setCostForTurn(0);
        card.unhover();
        card.lighten(true);
        if (player.hand.size() >= 10) {
            player.drawPile.moveToDiscardPile(card);
            player.createHandIsFullDialog();
        } else {
            player.drawPile.removeCard(card);
            player.hand.addToTop(card);
            player.hand.refreshHandLayout();
            player.hand.applyPowers();
        }
    }

    private static String text(int index, String fallback) {
        UIStrings strings = CardCrawlGame.languagePack.getUIString(PriestPrototype.makeID("CardPool044"));
        return strings != null && strings.TEXT != null && strings.TEXT.length > index ? strings.TEXT[index] : fallback;
    }
}
