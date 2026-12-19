package priestprototype.core;

import com.megacrit.cardcrawl.monsters.AbstractMonster;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MonsterIntentServiceTest {
    @Test public void nonAttackIntentsYieldNothing() {
        assertEquals(0, MonsterIntentService.visibleAttackTotal(AbstractMonster.Intent.DEFEND, 20, 1));
        assertEquals(0, MonsterIntentService.visibleAttackTotal(AbstractMonster.Intent.BUFF, 20, 3));
    }

    @Test public void singleAndMultiHitUseTheVisibleCurrentMove() {
        assertEquals(18, MonsterIntentService.visibleAttackTotal(AbstractMonster.Intent.ATTACK, 18, 1));
        assertEquals(21, MonsterIntentService.visibleAttackTotal(AbstractMonster.Intent.ATTACK_DEBUFF, 7, 3));
    }

    @Test public void prePrayerUsesFlooringAtBothRatios() {
        int total = MonsterIntentService.visibleAttackTotal(AbstractMonster.Intent.ATTACK_BUFF, 7, 3);
        assertEquals(10, total / 2);
        assertEquals(21, total * 100 / 100);
    }
}
