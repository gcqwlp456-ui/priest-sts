package priestprototype.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class V02CardSpecTest {
    @Test public void openTestPoolHasSeventyOneUniqueCandidateCards() {
        int active = 0;
        Set<String> ids = new HashSet<>();
        for (V02CardSpec spec : V02CardSpec.values()) {
            assertTrue("duplicate local id: " + spec.localId, ids.add(spec.localId));
            if (spec.inRewardPool) active++;
        }
        assertEquals(71, active);
        assertFalse(ids.contains("MorningBell"));
        assertFalse(ids.contains("Devotion"));
        for (String removed : new String[]{"Meditation","Offering","CastImage","Assembly","Transpose","Seize","Rest"}) {
            assertFalse("retired card remained in reward pool: " + removed, ids.contains(removed));
        }
        assertTrue("missing Open Testing card: PrayerStrike", ids.contains("PrayerStrike"));
        assertTrue("missing final-design card: PrePrayer", ids.contains("PrePrayer"));
        for (String added : new String[]{"PrayerReading","Piety","HolyEnlightenment","BlessingAmplification",
                "ChainPrayer","SwiftPrayer","SeekCommandment","ThousandWords","Revisit"}) {
            assertTrue("missing updated card: " + added, activeIds().contains(added));
        }
        for (String retired : new String[]{"Drain","Confession","HolyHealing","TriplePrayer","Purge",
                "Crucifixion","SufferingShield","Litany","Incense"}) {
            assertFalse("retired card remained in reward pool: " + retired, activeIds().contains(retired));
        }
    }

    @Test public void rarityDistributionMatchesTheWorkbook() {
        int common=0, uncommon=0, rare=0;
        for (V02CardSpec spec : V02CardSpec.values()) {
            if (!spec.inRewardPool) continue;
            if (spec.rarity == AbstractCard.CardRarity.COMMON) common++;
            else if (spec.rarity == AbstractCard.CardRarity.UNCOMMON) uncommon++;
            else if (spec.rarity == AbstractCard.CardRarity.RARE) rare++;
        }
        assertEquals(19, common);
        assertEquals(33, uncommon);
        assertEquals(19, rare);
    }

    @Test public void typeDistributionMatchesTheWorkbook() {
        int attack=0, skill=0, power=0;
        for (V02CardSpec spec : V02CardSpec.values()) {
            if (!spec.inRewardPool) continue;
            if (spec.type == AbstractCard.CardType.ATTACK) attack++;
            else if (spec.type == AbstractCard.CardType.SKILL) skill++;
            else if (spec.type == AbstractCard.CardType.POWER) power++;
        }
        assertEquals(23, attack);
        assertEquals(33, skill);
        assertEquals(15, power);
    }

    @Test public void costDistributionMatchesTheWorkbook() {
        int zero=0, one=0, two=0, three=0;
        for (V02CardSpec spec : V02CardSpec.values()) {
            if (!spec.inRewardPool) continue;
            if (spec.cost == 0) zero++;
            else if (spec.cost == 1) one++;
            else if (spec.cost == 2) two++;
            else if (spec.cost == 3) three++;
        }
        assertEquals(9, zero);
        assertEquals(41, one);
        assertEquals(16, two);
        assertEquals(5, three);
    }

    @Test public void localizationContainsOnlyTheSeventyFiveRegisteredCards() throws IOException {
        Set<String> expected = activeIds();
        expected.add("PriestStrike");
        expected.add("PriestDefend");
        expected.add("Echo");
        expected.add("Brand");

        assertEquals(expected, localizedIds("zhs"));
        assertEquals(expected, localizedIds("eng"));
    }

    private static Set<String> activeIds() {
        Set<String> result = new HashSet<>();
        for (V02CardSpec spec : V02CardSpec.values()) if (spec.inRewardPool) result.add(spec.localId);
        return result;
    }

    private static Set<String> localizedIds(String language) throws IOException {
        String path = "/priestprototype/localization/" + language + "/CardStrings.json";
        InputStream stream = V02CardSpecTest.class.getResourceAsStream(path);
        assertNotNull("missing localization resource: " + path, stream);

        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) json.append(line).append('\n');
        }

        Set<String> result = new HashSet<>();
        Matcher matcher = Pattern.compile("\"(?:\\$\\{modID}|priestprototype):([A-Za-z0-9]+)\"").matcher(json);
        while (matcher.find()) assertTrue("duplicate localization id: " + matcher.group(1), result.add(matcher.group(1)));
        return result;
    }
}
