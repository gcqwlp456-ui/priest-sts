package priestprototype.actions;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.watcher.ChooseOneAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.UIStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import priestprototype.PriestPrototype;
import priestprototype.powers.PriestPower;
import priestprototype.character.PriestCharacter;

import java.util.ArrayList;

/** Offers every positive, counted player buff and doubles the selected amount. */
public class DoubleOneBuffAction extends AbstractGameAction {
    private final AbstractPlayer player;

    static boolean canDouble(AbstractPower power) {
        return power != null && power.ID != null && power.type == AbstractPower.PowerType.BUFF
                && power.amount > 0 && !PriestPower.id(PriestPower.Kind.SILENCE_VOW).equals(power.ID);
    }

    public DoubleOneBuffAction(AbstractPlayer player) {
        this.player = player;
    }

    @Override public void update() {
        ArrayList<AbstractCard> choices = new ArrayList<>();
        if (player != null && player.powers != null) {
            for (AbstractPower power : player.powers) {
                if (canDouble(power)) {
                    choices.add(new BuffChoiceCard(player, power));
                }
            }
        }
        if (choices.size() == 1) choices.get(0).onChoseThisOption();
        else if (!choices.isEmpty()) addToTop(new ChooseOneAction(choices));
        isDone = true;
    }

    private static final class DoubleSpecificBuffAction extends AbstractGameAction {
        private final AbstractPlayer player;
        private final String powerId;

        private DoubleSpecificBuffAction(AbstractPlayer player, String powerId) {
            this.player = player;
            this.powerId = powerId;
        }

        @Override public void update() {
            AbstractPower power = player == null ? null : player.getPower(powerId);
            if (canDouble(power)) {
                power.flash();
                if (power instanceof PriestPower) ((PriestPower) power).doubleStacks();
                else power.stackPower(power.amount);
                power.updateDescription();
            }
            isDone = true;
        }
    }

    private static final class BuffChoiceCard extends CustomCard {
        private final AbstractPlayer player;
        private final String powerId;
        private final String powerName;
        private final int capturedAmount;

        private BuffChoiceCard(AbstractPlayer player, AbstractPower power) {
            super(PriestPrototype.makeID("DoubleBuffOption_" + safe(power.ID)),
                    power.name == null ? power.ID : power.name,
                    PriestPrototype.imagePath("cards/skill/default.png"), -2,
                    description(power.amount), CardType.SKILL, PriestCharacter.Enums.PRIEST_COLOR,
                    CardRarity.SPECIAL, CardTarget.NONE);
            this.player = player;
            this.powerId = power.ID;
            this.powerName = power.name == null ? power.ID : power.name;
            this.capturedAmount = power.amount;
        }

        @Override public void onChoseThisOption() {
            if (AbstractDungeon.actionManager != null) {
                AbstractDungeon.actionManager.addToBottom(new DoubleSpecificBuffAction(player, powerId));
            }
        }

        @Override public void use(AbstractPlayer p, AbstractMonster m) { }
        @Override public void upgrade() { }
        @Override public AbstractCard makeCopy() {
            AbstractPower current = player == null ? null : player.getPower(powerId);
            return current == null ? new StaticBuffChoiceCard(powerName, capturedAmount) : new BuffChoiceCard(player, current);
        }
    }

    private static final class StaticBuffChoiceCard extends CustomCard {
        private StaticBuffChoiceCard(String name, int amount) {
            super(PriestPrototype.makeID("DoubleBuffOptionCopy_" + safe(name)), name,
                    PriestPrototype.imagePath("cards/skill/default.png"), -2, description(amount),
                    CardType.SKILL, PriestCharacter.Enums.PRIEST_COLOR, CardRarity.SPECIAL, CardTarget.NONE);
        }
        @Override public void use(AbstractPlayer p, AbstractMonster m) { }
        @Override public void upgrade() { }
        @Override public AbstractCard makeCopy() { return new StaticBuffChoiceCard(name, 1); }
    }

    private static String description(int amount) {
        String format = text(2, "Amount: %d -> %d.");
        return String.format(format, amount, amount * 2);
    }

    private static String safe(String value) {
        return value == null ? "Unknown" : value.replaceAll("[^A-Za-z0-9_]", "_");
    }

    private static String text(int index, String fallback) {
        UIStrings strings = CardCrawlGame.languagePack.getUIString(PriestPrototype.makeID("CardPool044"));
        return strings != null && strings.TEXT != null && strings.TEXT.length > index ? strings.TEXT[index] : fallback;
    }
}
