package priestprototype;

import basemod.BaseMod;
import basemod.interfaces.EditCardsSubscriber;
import basemod.interfaces.EditCharactersSubscriber;
import basemod.interfaces.EditRelicsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import basemod.interfaces.PostUpdateSubscriber;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import priestprototype.cards.*;
import priestprototype.character.PriestCharacter;
import priestprototype.core.RelicReplacementService;
import priestprototype.potions.HolyOil;
import priestprototype.potions.MirrorHeartPotion;
import priestprototype.relics.SacramentalChalice;
import priestprototype.relics.UniversalChalice;
import priestprototype.util.TextureLoader;

@SpireInitializer
public final class PriestPrototype implements EditStringsSubscriber, EditCharactersSubscriber,
        EditCardsSubscriber, EditRelicsSubscriber, PostInitializeSubscriber, PostUpdateSubscriber {

    public static final String MOD_ID = "priestprototype";
    public static final Logger logger = LogManager.getLogger(MOD_ID);
    public static final Color PRIEST_COLOR = new Color(229f / 255f, 169f / 255f, 46f / 255f, 1.0f);
    private static final String RESOURCES = MOD_ID;

    public PriestPrototype() {
        BaseMod.subscribe(this);
        BaseMod.addColor(PriestCharacter.Enums.PRIEST_COLOR,
                PRIEST_COLOR, PRIEST_COLOR, PRIEST_COLOR, PRIEST_COLOR,
                PRIEST_COLOR, PRIEST_COLOR, PRIEST_COLOR,
                imagePath("cardui/512/attack.png"),
                imagePath("cardui/512/skill.png"),
                imagePath("cardui/512/power.png"),
                imagePath("cardui/512/orb.png"),
                imagePath("cardui/1024/attack.png"),
                imagePath("cardui/1024/skill.png"),
                imagePath("cardui/1024/power.png"),
                imagePath("cardui/1024/orb.png"),
                imagePath("cardui/512/small_orb.png"));
        logger.info("Priest Prototype subscribed to BaseMod");
    }

    public static void initialize() { new PriestPrototype(); }
    public static String makeID(String localID) { return MOD_ID + ":" + localID; }
    public static String imagePath(String relative) { return RESOURCES + "/images/" + relative; }
    public static String characterPath(String relative) { return imagePath("character/" + relative); }
    public static String relicPath(String relative) { return imagePath("relics/" + relative); }
    public static String powerPath(String relative) { return imagePath("powers/" + relative); }
    public static String audioPath(String relative) { return RESOURCES + "/audio/" + relative; }
    public static String localizationPath(String language, String file) {
        return RESOURCES + "/localization/" + language + "/" + file;
    }

    @Override
    public void receiveEditStrings() {
        loadStrings("eng");
        String language = Settings.language.name().toLowerCase();
        if (!"eng".equals(language)) {
            try { loadStrings(language); }
            catch (RuntimeException ignored) { logger.info("No Priest localization for {}, using English", language); }
        }
    }

    private void loadStrings(String language) {
        BaseMod.loadCustomStringsFile(CardStrings.class, localizationPath(language, "CardStrings.json"));
        BaseMod.loadCustomStringsFile(CharacterStrings.class, localizationPath(language, "CharacterStrings.json"));
        BaseMod.loadCustomStringsFile(RelicStrings.class, localizationPath(language, "RelicStrings.json"));
        BaseMod.loadCustomStringsFile(PowerStrings.class, localizationPath(language, "PowerStrings.json"));
        BaseMod.loadCustomStringsFile(UIStrings.class, localizationPath(language, "UIStrings.json"));
        BaseMod.loadCustomStringsFile(PotionStrings.class, localizationPath(language, "PotionStrings.json"));
    }

    @Override
    public void receiveEditCharacters() {
        BaseMod.addCharacter(new PriestCharacter(CardCrawlGame.playerName),
                characterPath("button.png"), characterPath("portrait.png"), PriestCharacter.Enums.THE_PRIEST);
    }

    @Override
    public void receiveEditCards() {
        addCard(new PriestStrike());
        addCard(new PriestDefend());
        addCard(new Echo());
        addCard(new Brand());
        for (V02CardSpec spec : V02CardSpec.values()) {
            if (spec.inRewardPool) addCard(new V02Card(spec));
        }
    }

    private void addCard(AbstractCard card) { BaseMod.addCard(card); }

    @Override
    public void receiveEditRelics() {
        BaseMod.addRelicToCustomPool(new SacramentalChalice(), PriestCharacter.Enums.PRIEST_COLOR);
        BaseMod.addRelicToCustomPool(new UniversalChalice(), PriestCharacter.Enums.PRIEST_COLOR);
    }

    @Override
    public void receivePostInitialize() {
        BaseMod.addPotion(HolyOil.class, HolyOil.LIQUID, null, null, HolyOil.ID, PriestCharacter.Enums.THE_PRIEST);
        BaseMod.addPotion(MirrorHeartPotion.class, MirrorHeartPotion.LIQUID, null, null,
                MirrorHeartPotion.ID, PriestCharacter.Enums.THE_PRIEST);
        Texture badge = TextureLoader.getTexture(imagePath("badge.png"));
        BaseMod.registerModBadge(badge, "Priest Prototype", "Project Priest Prototype",
                "Priest v1.0.0 - 75 illustrated cards, temporary HP and enemy mirrors.", null);
    }

    @Override
    public void receivePostUpdate() {
        RelicReplacementService.processPendingReplacement();
    }
}
