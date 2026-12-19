package priestprototype.actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import priestprototype.core.TemporaryHpService;
import priestprototype.core.V022Rules;

import java.util.ArrayList;
import java.util.List;

/** Uses a play-time snapshot so cards drawn by the reward cannot be exhausted recursively. */
public class ExhaustStatusCurseAction extends AbstractGameAction {
    private final AbstractPlayer player;
    private final List<AbstractCard> snapshot = new ArrayList<>();
    private final int tempHpPerCard;

    public ExhaustStatusCurseAction(AbstractPlayer player, int tempHpPerCard) {
        this.player = player;
        this.tempHpPerCard = tempHpPerCard;
        this.actionType = ActionType.EXHAUST;
        if (player != null) {
            for (AbstractCard card : player.hand.group) {
                if (card.type == AbstractCard.CardType.STATUS || card.type == AbstractCard.CardType.CURSE) {
                    snapshot.add(card);
                }
            }
        }
    }

    @Override
    public void update() {
        int exhausted = 0;
        if (player != null) {
            for (AbstractCard card : snapshot) {
                if (player.hand.contains(card)) {
                    player.hand.moveToExhaustPile(card);
                    exhausted++;
                }
            }
            if (exhausted > 0) {
                CardCrawlGame.dungeon.checkForPactAchievement();
                TemporaryHpService.gain(player, player, V022Rules.exhaustReward(exhausted, tempHpPerCard));
                AbstractDungeon.actionManager.addToBottom(new DrawCardAction(player, exhausted));
            }
        }
        isDone = true;
    }
}
