package priestprototype.actions;

import com.megacrit.cardcrawl.actions.AbstractGameAction;

public class InstantAction extends AbstractGameAction {
    private final Runnable task;

    public InstantAction(Runnable task) { this.task = task; }

    @Override public void update() {
        if (task != null) task.run();
        isDone = true;
    }
}
