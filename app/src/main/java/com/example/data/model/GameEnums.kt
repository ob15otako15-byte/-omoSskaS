package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ElementArcane
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementIce
import com.example.ui.theme.ElementLight
import com.example.ui.theme.ElementNature
import com.example.ui.theme.ElementShadow
import com.example.ui.theme.RarityAncient
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityMythic
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon

enum class CardRarity(
    val displayName: String,
    val color: Color,
    val borderGlow: Color,
    val tier: Int,
    val powerMultiplier: Float,
    val craftDustCost: Int,
    val dupeFragments: Int,
    val maxLevel: Int,
    val maxEvolution: Int,
) {
    COMMON("شائعة", RarityCommon, Color(0xFF64748B), 1, 1.00f, 40, 10, 10, 2),
    UNCOMMON("غير شائعة", RarityUncommon, Color(0xFF10B981), 2, 1.12f, 80, 15, 12, 3),
    RARE("نادرة", RarityRare, Color(0xFF0EA5E9), 3, 1.26f, 160, 20, 15, 3),
    EPIC("ملحمية", RarityEpic, Color(0xFF9333EA), 4, 1.44f, 360, 25, 18, 4),
    LEGENDARY("أسطورية", RarityLegendary, Color(0xFFFBBF24), 5, 1.65f, 800, 30, 20, 5),
    MYTHIC("خرافية", RarityMythic, Color(0xFFFF2E7A), 6, 1.88f, 1600, 35, 25, 5),
    ANCIENT("قديمة", RarityAncient, Color(0xFF00E5FF), 7, 2.15f, 3000, 40, 30, 5),
}

enum class CardCategory(val displayName: String, val shortCode: String) {
    WARRIOR("المحاربون", "محارب"),
    DRAGON("التنانين", "تنين"),
    BEAST("الوحوش", "وحش"),
    MAGE("السحرة", "ساحر"),
    ASSASSIN("القتلة", "قاتل"),
    GUARDIAN("الحراس", "حارس"),
    ANCIENT_GOD("الآلهة القديمة", "إله"),
    ELEMENTAL("العنصريون", "عنصري"),
    LEGENDARY_HERO("الأبطال الأسطوريون", "بطل"),
    SHADOW_CREATURE("كائنات الظل", "ظل"),
}

enum class Element(val displayName: String, val color: Color, val accent: Color) {
    FIRE("النار", ElementFire, Color(0xFFFFB142)),
    ICE("الجليد", ElementIce, Color(0xFFB8E9FF)),
    NATURE("الطبيعة", ElementNature, Color(0xFF7BED9F)),
    LIGHT("النور", ElementLight, Color(0xFFFFF2B2)),
    SHADOW("الظل", ElementShadow, Color(0xFFD6A2E8)),
    ARCANE("السحر", ElementArcane, Color(0xFF99F6E4));

    fun strongAgainst(other: Element): Boolean = when (this) {
        FIRE -> other == NATURE || other == ICE
        ICE -> other == FIRE
        NATURE -> other == ICE || other == ARCANE
        LIGHT -> other == SHADOW
        SHADOW -> other == LIGHT
        ARCANE -> other == FIRE || other == SHADOW
    }

    fun multiplierAgainst(other: Element): Float = when {
        this == other -> 1.0f
        strongAgainst(other) -> 1.25f
        other.strongAgainst(this) -> 0.85f
        else -> 1.0f
    }

    fun beatsLabel(): String = when (this) {
        FIRE -> "الطبيعة، الجليد"
        ICE -> "النار"
        NATURE -> "الجليد، السحر"
        LIGHT -> "الظل"
        SHADOW -> "النور"
        ARCANE -> "النار، الظل"
    }
}

enum class AbilityType(val title: String, val shortDesc: String) {
    STRIKE("ضربة ساحقة", "تُلحق ضرراً إضافياً فور الدخول."),
    SHIELD_WALL("درع الحماية", "تمنح درعاً للبطل وللوحدة."),
    HEAL_PULSE("نبضة الحياة", "تعالج البطل والحلفاء."),
    BURN_AURA("هالة الحرق", "تفرض حرقاً يضر العدو كل دور."),
    POISON_FANG("ناب السم", "تحقن سماً متراكماً بالعدو."),
    FROST_STUN("تجميد صاعق", "تُشلّ الوحدة المقابلة لدور واحد."),
    CRIT_EDGE("نصل الحسم", "فرصة عالية لضربة حرجة."),
    LIFESTEAL("امتصاص الروح", "تعالج البطل بنسبة 45% من الضرر."),
    CLEAVE("قطع شامل", "تُصيب جميع الأعداء دفعة واحدة."),
    ENERGY_SURGE("تدفق الطاقة", "تستعيد طاقة قتالية فوراً."),
    COMBO_BLADE("ضربة الثنائي", "تضاعف الضرر عند لعبها بعد بطاقة أخرى."),
    WAR_CRY("صرخة الحرب", "ترفع هجوم جميع الحلفاء."),
    VOID_EXECUTE("إعدام الفراغ", "ضرر مضاعف ضد من هم تحت 40% صحة."),
    WARD_BREAK("تحطيم الدروع", "تُزيل دروع العدو قبل الضرب."),
    CATACLYSM("انفجار الصعود", "ضربة هائلة + شحن القدرة الخارقة +22%."),
}

enum class StatusEffectType(val label: String, val color: Color) {
    BURN("حرق", Color(0xFFFF6B35)),
    POISON("سم", Color(0xFF4ADE80)),
    STUN("شلل", Color(0xFF7DD3FC)),
    RAGE("غضب", Color(0xFFEF4444)),
}

enum class StageType(val label: String) {
    NORMAL("معركة"),
    ELITE("نخبة"),
    TREASURE("كنز"),
    CHALLENGE("تحدٍ"),
    MINI_BOSS("زعيم مصغر"),
    BOSS("زعيم"),
    SECRET("سرية"),
}

enum class AiDifficulty(val label: String, val statScale: Float) {
    NOVICE("مبتدئ", 0.85f),
    TACTICIAN("تكتيكي", 1.0f),
    WARLORD("سيد حرب", 1.18f),
    MYTHIC_MIND("خرافي", 1.38f),
}

enum class GameMode(val title: String, val subtitle: String) {
    CAMPAIGN("الحملة القصصية", "10 أقاليم · 150 مواجهة"),
    ENDLESS_DUNGEON("الزنزانة اللانهائية", "اختر ميزة كل 3 انتصارات"),
    SURVIVAL_ARENA("ساحة البقاء", "حياة واحدة · موجات متواصلة"),
    DAILY_CHALLENGE("التحديات اليومية", "تحديات حسب تاريخ جهازك"),
    BOSS_RUSH("هجوم الزعماء", "اهزم الزعماء الـ 10 متتالياً"),
    TOWER_OF_ETERNITY("برج الخلود", "اصعد الطوابق لجوائز خرافية"),
    TREASURE_HUNT("صيد الكنوز", "اجمع الصناديق النادرة والأحجار"),
    TRAINING_ARENA("ساحة التدريب", "جرّب مجموعتك ضد ذكاء مخصص"),
}

enum class ChestType(
    val displayName: String,
    val primaryColor: Color,
    val accentColor: Color,
    val cardPulls: Int,
    val coinsMin: Int,
    val coinsMax: Int,
    val gemsMin: Int,
    val gemsMax: Int,
    val dustMin: Int,
    val dustMax: Int,
    val stoneChance: Float,
    val pityTargetRarity: CardRarity,
    val pityThreshold: Int,
    val rarityWeights: Map<CardRarity, Float>,
) {
    WOODEN(
        displayName = "صندوق خشبي",
        primaryColor = Color(0xFF8B5A2B),
        accentColor = Color(0xFFC8A165),
        cardPulls = 2,
        coinsMin = 80, coinsMax = 140,
        gemsMin = 2, gemsMax = 6,
        dustMin = 15, dustMax = 35,
        stoneChance = 0.08f,
        pityTargetRarity = CardRarity.RARE,
        pityThreshold = 8,
        rarityWeights = mapOf(
            CardRarity.COMMON to 58f,
            CardRarity.UNCOMMON to 28f,
            CardRarity.RARE to 10f,
            CardRarity.EPIC to 3f,
            CardRarity.LEGENDARY to 0.8f,
            CardRarity.MYTHIC to 0.15f,
            CardRarity.ANCIENT to 0.05f,
        ),
    ),
    SILVER(
        displayName = "صندوق فضي",
        primaryColor = Color(0xFF64748B),
        accentColor = Color(0xFFE2E8F0),
        cardPulls = 3,
        coinsMin = 160, coinsMax = 260,
        gemsMin = 6, gemsMax = 14,
        dustMin = 35, dustMax = 70,
        stoneChance = 0.22f,
        pityTargetRarity = CardRarity.EPIC,
        pityThreshold = 8,
        rarityWeights = mapOf(
            CardRarity.COMMON to 36f,
            CardRarity.UNCOMMON to 34f,
            CardRarity.RARE to 19f,
            CardRarity.EPIC to 8f,
            CardRarity.LEGENDARY to 2.2f,
            CardRarity.MYTHIC to 0.6f,
            CardRarity.ANCIENT to 0.2f,
        ),
    ),
    GOLDEN(
        displayName = "صندوق ذهبي",
        primaryColor = Color(0xFFD97706),
        accentColor = Color(0xFFFDE047),
        cardPulls = 4,
        coinsMin = 300, coinsMax = 480,
        gemsMin = 15, gemsMax = 28,
        dustMin = 65, dustMax = 120,
        stoneChance = 0.45f,
        pityTargetRarity = CardRarity.LEGENDARY,
        pityThreshold = 7,
        rarityWeights = mapOf(
            CardRarity.COMMON to 18f,
            CardRarity.UNCOMMON to 28f,
            CardRarity.RARE to 28f,
            CardRarity.EPIC to 17f,
            CardRarity.LEGENDARY to 6.5f,
            CardRarity.MYTHIC to 2.0f,
            CardRarity.ANCIENT to 0.5f,
        ),
    ),
    CRYSTAL(
        displayName = "صندوق بلوري",
        primaryColor = Color(0xFF0284C7),
        accentColor = Color(0xFF67E8F9),
        cardPulls = 4,
        coinsMin = 420, coinsMax = 650,
        gemsMin = 24, gemsMax = 45,
        dustMin = 95, dustMax = 170,
        stoneChance = 0.65f,
        pityTargetRarity = CardRarity.LEGENDARY,
        pityThreshold = 5,
        rarityWeights = mapOf(
            CardRarity.COMMON to 8f,
            CardRarity.UNCOMMON to 20f,
            CardRarity.RARE to 32f,
            CardRarity.EPIC to 25f,
            CardRarity.LEGENDARY to 10f,
            CardRarity.MYTHIC to 3.8f,
            CardRarity.ANCIENT to 1.2f,
        ),
    ),
    EPIC(
        displayName = "صندوق ملحمي",
        primaryColor = Color(0xFF7E22CE),
        accentColor = Color(0xFFE879F9),
        cardPulls = 5,
        coinsMin = 600, coinsMax = 920,
        gemsMin = 35, gemsMax = 65,
        dustMin = 150, dustMax = 260,
        stoneChance = 0.85f,
        pityTargetRarity = CardRarity.MYTHIC,
        pityThreshold = 6,
        rarityWeights = mapOf(
            CardRarity.COMMON to 0f,
            CardRarity.UNCOMMON to 10f,
            CardRarity.RARE to 25f,
            CardRarity.EPIC to 38f,
            CardRarity.LEGENDARY to 18f,
            CardRarity.MYTHIC to 6.5f,
            CardRarity.ANCIENT to 2.5f,
        ),
    ),
    LEGENDARY(
        displayName = "صندوق أسطوري",
        primaryColor = Color(0xFFB45309),
        accentColor = Color(0xFFFFD84D),
        cardPulls = 5,
        coinsMin = 950, coinsMax = 1450,
        gemsMin = 60, gemsMax = 110,
        dustMin = 240, dustMax = 420,
        stoneChance = 1.0f,
        pityTargetRarity = CardRarity.MYTHIC,
        pityThreshold = 4,
        rarityWeights = mapOf(
            CardRarity.COMMON to 0f,
            CardRarity.UNCOMMON to 0f,
            CardRarity.RARE to 14f,
            CardRarity.EPIC to 30f,
            CardRarity.LEGENDARY to 36f,
            CardRarity.MYTHIC to 14f,
            CardRarity.ANCIENT to 6f,
        ),
    ),
    MYTHIC(
        displayName = "صندوق خرافي",
        primaryColor = Color(0xFFBE123C),
        accentColor = Color(0xFFFF75A0),
        cardPulls = 6,
        coinsMin = 1400, coinsMax = 2100,
        gemsMin = 95, gemsMax = 160,
        dustMin = 400, dustMax = 650,
        stoneChance = 1.0f,
        pityTargetRarity = CardRarity.ANCIENT,
        pityThreshold = 4,
        rarityWeights = mapOf(
            CardRarity.COMMON to 0f,
            CardRarity.UNCOMMON to 0f,
            CardRarity.RARE to 0f,
            CardRarity.EPIC to 22f,
            CardRarity.LEGENDARY to 38f,
            CardRarity.MYTHIC to 28f,
            CardRarity.ANCIENT to 12f,
        ),
    ),
    ANCIENT_DRAGON(
        displayName = "صندوق التنين القديم",
        primaryColor = Color(0xFF0E7490),
        accentColor = Color(0xFF00F0FF),
        cardPulls = 6,
        coinsMin = 2200, coinsMax = 3500,
        gemsMin = 140, gemsMax = 240,
        dustMin = 650, dustMax = 1100,
        stoneChance = 1.0f,
        pityTargetRarity = CardRarity.ANCIENT,
        pityThreshold = 2,
        rarityWeights = mapOf(
            CardRarity.COMMON to 0f,
            CardRarity.UNCOMMON to 0f,
            CardRarity.RARE to 0f,
            CardRarity.EPIC to 10f,
            CardRarity.LEGENDARY to 26f,
            CardRarity.MYTHIC to 34f,
            CardRarity.ANCIENT to 30f,
        ),
    ),
}
