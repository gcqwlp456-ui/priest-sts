package priestprototype.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

public enum V02CardSpec {
    SERMON("Sermon",1,T.SKILL,R.COMMON,G.SELF),
    DRAIN("Drain",1,T.SKILL,R.COMMON,G.ENEMY,false),
    PRAYER_READING("PrayerReading",0,T.SKILL,R.COMMON,G.SELF),
    STIGMATA("Stigmata",1,T.ATTACK,R.COMMON,G.ENEMY),
    SILENT_PRAYER("SilentPrayer",0,T.SKILL,R.COMMON,G.SELF), DYING_PRAYER("DyingPrayer",1,T.SKILL,R.UNCOMMON,G.SELF),
    REQUIEM("Requiem",1,T.ATTACK,R.UNCOMMON,G.ALL_ENEMY), HYMN("Hymn",2,T.SKILL,R.UNCOMMON,G.SELF),
    PRAYER_STRING("PrayerString",1,T.POWER,R.UNCOMMON,G.SELF), PRE_PRAYER("PrePrayer",1,T.SKILL,R.UNCOMMON,G.ENEMY),
    BLESSING("Blessing",1,T.POWER,R.RARE,G.SELF),
    SANCTUARY("Sanctuary",2,T.POWER,R.RARE,G.SELF), DOUBLE_CONSECRATION("DoubleConsecration",1,T.SKILL,R.RARE,G.SELF),
    PRAYER_STRIKE("PrayerStrike",1,T.ATTACK,R.COMMON,G.ENEMY),
    RECKONING("Reckoning",2,T.ATTACK,R.COMMON,G.ALL_ENEMY), COMMUNION("Communion",1,T.SKILL,R.COMMON,G.SELF),
    SACRIFICE("Sacrifice",0,T.SKILL,R.UNCOMMON,G.SELF),
    HOLY_WRATH("HolyWrath",1,T.ATTACK,R.UNCOMMON,G.ENEMY),
    CONFESSION("Confession",1,T.POWER,R.UNCOMMON,G.SELF,false),
    PIETY("Piety",1,T.POWER,R.UNCOMMON,G.SELF),
    HOLY_HEALING("HolyHealing",1,T.SKILL,R.UNCOMMON,G.SELF,false),
    HOLY_ENLIGHTENMENT("HolyEnlightenment",1,T.SKILL,R.UNCOMMON,G.SELF),
    HOLY_JUDGMENT("HolyJudgment",2,T.ATTACK,R.RARE,G.ENEMY),
    JUDGMENT("Judgment",3,T.ATTACK,R.RARE,G.ALL_ENEMY), SCRIPTURE("Scripture",3,T.POWER,R.RARE,G.SELF),
    REPLICA("Replica",1,T.SKILL,R.UNCOMMON,G.ENEMY), FERRY("Ferry",1,T.SKILL,R.UNCOMMON,G.ENEMY),
    MARTYR_EXPLOSION("MartyrExplosion",1,T.SKILL,R.UNCOMMON,G.ALL_ENEMY),
    SCAPEGOAT("Scapegoat",2,T.SKILL,R.UNCOMMON,G.ENEMY), PATRICIDE("Patricide",0,T.SKILL,R.UNCOMMON,G.ENEMY),
    HUNT("Hunt",1,T.ATTACK,R.UNCOMMON,G.ENEMY),
    BLOOD_KIN("BloodKin",1,T.POWER,R.UNCOMMON,G.SELF), ECHOES_RISING("EchoesRising",2,T.ATTACK,R.RARE,G.ALL_ENEMY),
    SILENCE_VOW("SilenceVow",3,T.POWER,R.RARE,G.SELF), CONGREGATION("Congregation",3,T.POWER,R.RARE,G.SELF),
    PROLIFERATION("Proliferation",2,T.SKILL,R.RARE,G.SELF),
    TRIPLE_PRAYER("TriplePrayer",2,T.SKILL,R.RARE,G.ENEMY,false),
    BLESSING_AMPLIFICATION("BlessingAmplification",1,T.SKILL,R.RARE,G.SELF),
    STEAL_PRAYER("StealPrayer",1,T.SKILL,R.COMMON,G.ENEMY), CONTAGION("Contagion",1,T.SKILL,R.COMMON,G.ENEMY),
    RETORT("Retort",1,T.SKILL,R.COMMON,G.ENEMY), INTERROGATION("Interrogation",1,T.ATTACK,R.UNCOMMON,G.ENEMY),
    ACCEPT_VOW("AcceptVow",0,T.SKILL,R.UNCOMMON,G.ENEMY), MIRROR_PRAYER("MirrorPrayer",2,T.SKILL,R.UNCOMMON,G.ALL_ENEMY),
    HOLY_PUNISHMENT("HolyPunishment",1,T.ATTACK,R.UNCOMMON,G.ENEMY),
    PURGE("Purge",2,T.ATTACK,R.UNCOMMON,G.ALL_ENEMY,false),
    CHAIN_PRAYER("ChainPrayer",1,T.ATTACK,R.UNCOMMON,G.ENEMY),
    COUNTER("Counter",1,T.POWER,R.UNCOMMON,G.SELF),
    EXORCISM("Exorcism",1,T.ATTACK,R.UNCOMMON,G.ENEMY),
    SOUL_SEIZE("SoulSeize",2,T.ATTACK,R.RARE,G.ENEMY), SHARED_MISERY("SharedMisery",2,T.POWER,R.RARE,G.SELF),
    EMPATHY("Empathy",2,T.SKILL,R.RARE,G.ENEMY), CLEVER_THEFT("CleverTheft",2,T.POWER,R.RARE,G.SELF),
    SHARED_SIN("SharedSin",3,T.ATTACK,R.RARE,G.ENEMY),
    DISCIPLINE("Discipline",1,T.SKILL,R.COMMON,G.SELF), BURDEN("Burden",1,T.ATTACK,R.COMMON,G.ENEMY),
    CRUCIFIXION("Crucifixion",1,T.ATTACK,R.COMMON,G.ENEMY,false),
    SWIFT_PRAYER("SwiftPrayer",0,T.ATTACK,R.COMMON,G.ENEMY),
    PENANCE_V02("PenanceV02",0,T.SKILL,R.UNCOMMON,G.SELF),
    THORN_CROWN("ThornCrown",2,T.POWER,R.UNCOMMON,G.SELF),
    SUFFERING_SHIELD("SufferingShield",1,T.SKILL,R.UNCOMMON,G.SELF,false),
    SEEK_COMMANDMENT("SeekCommandment",1,T.SKILL,R.UNCOMMON,G.SELF),
    ATONEMENT("Atonement",1,T.SKILL,R.UNCOMMON,G.SELF), MARTYRDOM("Martyrdom",1,T.ATTACK,R.UNCOMMON,G.ENEMY),
    CONSECRATION("Consecration",0,T.SKILL,R.UNCOMMON,G.SELF), TEMPERING("Tempering",1,T.SKILL,R.UNCOMMON,G.SELF),
    ASCETIC("Ascetic",1,T.POWER,R.RARE,G.SELF),
    EXTREME_VOW("ExtremeVow",1,T.SKILL,R.RARE,G.SELF),
    LITANY("Litany",1,T.ATTACK,R.COMMON,G.ENEMY,false),
    INCENSE("Incense",2,T.POWER,R.RARE,G.SELF,false),
    KOWTOW("Kowtow",1,T.ATTACK,R.COMMON,G.ENEMY), HOLY_HAMMER("HolyHammer",2,T.ATTACK,R.COMMON,G.ENEMY),
    ADMONITION("Admonition",2,T.ATTACK,R.COMMON,G.ENEMY),
    HOLY_LIGHT_V02("HolyLightV02",1,T.ATTACK,R.COMMON,G.ALL_ENEMY),
    PURIFICATION("Purification",0,T.SKILL,R.COMMON,G.SELF), CHANT("Chant",1,T.SKILL,R.UNCOMMON,G.SELF),
    ABSOLUTION("Absolution",1,T.SKILL,R.UNCOMMON,G.SELF), HOLY_ASH("HolyAsh",1,T.POWER,R.UNCOMMON,G.SELF),
    THOUSAND_WORDS("ThousandWords",2,T.POWER,R.RARE,G.SELF),
    REVISIT("Revisit",1,T.ATTACK,R.COMMON,G.ENEMY);

    public final String localId;
    public final int cost;
    public final AbstractCard.CardType type;
    public final AbstractCard.CardRarity rarity;
    public final AbstractCard.CardTarget target;
    public final boolean inRewardPool;

    V02CardSpec(String localId, int cost, AbstractCard.CardType type, AbstractCard.CardRarity rarity, AbstractCard.CardTarget target) {
        this(localId, cost, type, rarity, target, true);
    }

    V02CardSpec(String localId, int cost, AbstractCard.CardType type, AbstractCard.CardRarity rarity,
                AbstractCard.CardTarget target, boolean inRewardPool) {
        this.localId = localId;
        this.cost = cost;
        this.type = type;
        this.rarity = rarity;
        this.target = target;
        this.inRewardPool = inRewardPool;
    }

    private static final class T {
        static final AbstractCard.CardType ATTACK=AbstractCard.CardType.ATTACK, SKILL=AbstractCard.CardType.SKILL, POWER=AbstractCard.CardType.POWER;
    }
    private static final class R {
        static final AbstractCard.CardRarity COMMON=AbstractCard.CardRarity.COMMON, UNCOMMON=AbstractCard.CardRarity.UNCOMMON, RARE=AbstractCard.CardRarity.RARE;
    }
    private static final class G {
        static final AbstractCard.CardTarget SELF=AbstractCard.CardTarget.SELF, ENEMY=AbstractCard.CardTarget.ENEMY, ALL_ENEMY=AbstractCard.CardTarget.ALL_ENEMY;
    }
}
