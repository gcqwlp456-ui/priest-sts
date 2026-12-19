package priestprototype.actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import priestprototype.core.TemporaryHpService;

/** Exhausts one explicitly selected hand card and rewards only a successful exhaust. */
public class ExhaustChosenCardForTempHpAction extends AbstractGameAction {
    private final AbstractPlayer player;
    private final int tempHp;

    public ExhaustChosenCardForTempHpAction(AbstractPlayer player, int tempHp) {
        this.player = player;
        this.tempHp = tempHp;
        this.actionType = ActionType.EXHAUST;
        this.duration = this.startDuration = Settings.ACTION_DUR_FAST;
    }

    @Override
    public void update() {
        if (player == null) {
            isDone = true;
            return;
        }
        if (duration == startDuration) {
            if (player.hand.isEmpty()) {
                isDone = true;
                return;
            }
            AbstractDungeon.handCardSelectScreen.open("选择一张牌消耗。", 1, false, false);
            tickDuration();
            return;
        }
        if (!AbstractDungeon.handCardSelectScreen.wereCardsRetrieved) {
            int exhausted = ExhaustSelectionResolver.exhaustSelected(
                    AbstractDungeon.handCardSelectScreen.selectedCards.group,
                    new ExhaustSelectionResolver.Operation<AbstractCard>() {
                        @Override public void apply(AbstractCard card) {
                            player.hand.moveToExhaustPile(card);
                        }
                    });
            CardCrawlGame.dungeon.checkForPactAchievement();
            AbstractDungeon.handCardSelectScreen.wereCardsRetrieved = true;
            if (exhausted > 0) TemporaryHpService.gain(player, player, tempHp);
        }
        tickDuration();
    }

}
