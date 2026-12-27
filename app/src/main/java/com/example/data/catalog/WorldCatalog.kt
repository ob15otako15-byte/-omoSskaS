package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import com.example.data.model.AbilityType
import com.example.data.model.AchievementDefinition
import com.example.data.model.AiDifficulty
import com.example.data.model.BossDefinition
import com.example.data.model.ChestType
import com.example.data.model.DailyChallenge
import com.example.data.model.DungeonBuff
import com.example.data.model.Element
import com.example.data.model.LoreEntry
import com.example.data.model.RegionDefinition
import com.example.data.model.StageDefinition
import com.example.data.model.StageType
import java.time.LocalDate
import kotlin.math.roundToInt
import kotlin.random.Random

object WorldCatalog {
    val bosses: List<BossDefinition> = listOf(
        BossDefinition("boss_last_guardian", "الحارس الأخير", "عملاق العهد", Element.LIGHT, 150, 12, AbilityType.SHIELD_WALL, "تجاوز الدرع", "يرفع درعاً هائلاً ويضاعف قوة ضرباته.", 1, 9001, ChestType.SILVER, "وحدهم الجديرون يحملون المجموعة خلف هذه البوابات."),
        BossDefinition("boss_verdant", "سيد الخضرة", "طاغية الخشب الحي", Element.NATURE, 200, 15, AbilityType.POISON_FANG, "صحوة الأشواك", "يطلق أبواغاً سامة ويتجدد بسرعة.", 2, 9002, ChestType.GOLDEN, "كل جذر يتذكر الأيدي التي قطعت الغابة."),
        BossDefinition("boss_frozen_queen", "ملكة الصقيع", "عاهلة الجليد", Element.ICE, 260, 18, AbilityType.FROST_STUN, "العاصفة الأبدية", "تجمد المسارات وتستنزف طاقتك بغضب الشتاء.", 3, 9003, ChestType.GOLDEN, "الدفء وهمٌ عابر داخل قصري."),
        BossDefinition("boss_dragon_king", "ملك التنانين القديم", "إغناروث السيد", Element.FIRE, 330, 22, AbilityType.BURN_AURA, "نَفَس الكارثة", "يشعل الساحة بعواصف نارية قرمزية.", 4, 9004, ChestType.CRYSTAL, "اركع أمام اللهب الذي شكّل الجبال!"),
        BossDefinition("boss_abyssal_titan", "عملاق الهاوية", "ليفياثان الخنادق", Element.ICE, 410, 25, AbilityType.CLEAVE, "طوفان الدوامة", "يستدعي أمواجاً ساحقة تضرب كل وحداتك.", 5, 9005, ChestType.EPIC, "حتى الممالك المحرومة من الشمس تنحني للأعماق."),
        BossDefinition("boss_shadow_emperor", "إمبراطور الظل", "فيل الكسوف", Element.SHADOW, 500, 28, AbilityType.LIFESTEAL, "صعود الكسوف", "يمتص الحياة ويقضي على الأبطال الضعفاء.", 6, 9006, ChestType.EPIC, "الأمل يُلقي أشد الظلال سواداً."),
        BossDefinition("boss_crystal_colossus", "عملاق البلور", "حارس المنشور", Element.ARCANE, 600, 32, AbilityType.WARD_BREAK, "مصفوفة الانكسار", "يحطم الدروع ويعكس طاقة سحرية مضاعفة.", 7, 9007, ChestType.LEGENDARY, "كل تعويذة تلقيها تغذي قلبي الماسي."),
        BossDefinition("boss_eternal_phoenix", "العنقاء الأبدية", "إمبراطورة الرماد", Element.FIRE, 720, 36, AbilityType.HEAL_PULSE, "البعث الذهبي", "تستعيد صحة هائلة وتطلق انفجارات شمسية.", 8, 9008, ChestType.LEGENDARY, "رمادي يتذكر كل نصل طعنني."),
        BossDefinition("boss_fallen_archangel", "الملاك الساقط", "عزرائيل الحر", Element.LIGHT, 860, 40, AbilityType.VOID_EXECUTE, "هبوط القضاء", "يضرب بأنصال سماوية ثاقبة وصرخات حرب.", 9, 9009, ChestType.MYTHIC, "أغلقت السماء أبوابها، فحطمت أقفالها."),
        BossDefinition("boss_devourer", "آكل العوالم", "الختم صفر والإله المنسي", Element.ARCANE, 1080, 46, AbilityType.CATACLYSM, "نهاية الأبدية", "يلوي الواقع بوابل مدمر من الانفجارات.", 10, 9010, ChestType.ANCIENT_DRAGON, "لم تكن سبعة أختام كافية لإبقائي للأبد."),
    )

    val regions: List<RegionDefinition> = listOf(
        RegionDefinition(1, "المملكة المنسية", "أنقاض الختم الأول", Color(0xFFD4A054), Color(0xFFFDE68A), Element.LIGHT, 0.22f, 0.34f, 1, "boss_last_guardian", "كانت يوماً عاصمة البشر المشرقة، والآن تحرسها كيانات العهد دفاعاً عن الختم الأول المتصدع.", 200),
        RegionDefinition(2, "الغابة الزمردية", "مظلة الأبواغ القديمة", Color(0xFF22C55E), Color(0xFF86EFAC), Element.NATURE, 0.64f, 0.30f, 2, "boss_verdant", "متاهة حية شاسعة تخفي جذورها أضرحة منسية ومخابئ سرية.", 320),
        RegionDefinition(3, "الأراضي المتجمدة", "مملكة الصقيع", Color(0xFF38BDF8), Color(0xFFBAE6FD), Element.ICE, 0.36f, 0.19f, 3, "boss_frozen_queen", "تندرا عاصفة حبست فيها ملكة الصقيع جيشاً غازياً كاملاً داخل البلور الجليدي.", 480),
        RegionDefinition(4, "السيادة البركانية", "فوهة الملوك", Color(0xFFEF4444), Color(0xFFFCA5A5), Element.FIRE, 0.26f, 0.68f, 4, "boss_dragon_king", "تمتد جسور مصهورة فوق أنهار الحمم تحت عرش ملك التنانين الهادر.", 680),
        RegionDefinition(5, "الإمبراطورية الغارقة", "القصور المغمورة", Color(0xFF0EA5E9), Color(0xFF67E8F9), Element.ICE, 0.72f, 0.76f, 5, "boss_abyssal_titan", "أبراج رخامية غارقة تتوهج برونات مضيئة ويحرسها عمالقة الأعماق.", 900),
        RegionDefinition(6, "أراضي الظلال", "حجاب منتصف الليل", Color(0xFF8B5CF6), Color(0xFFDDD6FE), Element.SHADOW, 0.49f, 0.56f, 6, "boss_shadow_emperor", "عالم شفق تمشي فيه العهود المكسورة كأطياف تحت أنظار إمبراطور الظل.", 1150),
        RegionDefinition(7, "جبال البلور", "قمم المنشور", Color(0xFF2DD4BF), Color(0xFF99F6E4), Element.ARCANE, 0.80f, 0.42f, null, "boss_crystal_colossus", "سلاسل كوارتز مرنّمة تضخم العواصف السحرية وتأوي عملاق البلور.", 1420),
        RegionDefinition(8, "الصحراء القديمة", "كثبان الشمس الأبدية", Color(0xFFF59E0B), Color(0xFFFEF08A), Element.FIRE, 0.50f, 0.46f, 7, "boss_eternal_phoenix", "رمال ذهبية تخفي مسلّات زجاجية ومقابر شمسية وعشّ عنقاء الختم السابع.", 1720),
        RegionDefinition(9, "المملكة السماوية", "الحرم الساقط", Color(0xFFEAB308), Color(0xFFFEF9C3), Element.LIGHT, 0.56f, 0.17f, null, "boss_fallen_archangel", "قلاع رخامية عائمة فوق الغيوم مزّقتها الحرب بين النور والمنفى.", 2080),
        RegionDefinition(10, "نهاية الأبدية", "صدع الختم صفر", Color(0xFF00E5FF), Color(0xFFFF4D8D), Element.ARCANE, 0.88f, 0.22f, null, "boss_devourer", "حيث ينحلّ الزمن وينتظر الإله المنسي خلف آخر أفق متصدع.", 2500),
    )

    private val stagePrefixNames = listOf(
        "المخفر الخارجي", "الطريق المحطّم", "اختبار الحارس", "ممر الكمين", "ضريح الآثار",
        "القاعة الصادية", "طليعة النخبة", "شذوذ الصدع", "الخزنة المذهّبة", "بوابة الحارس",
        "الحرم السري", "مرصد العاصفة", "الحصن الداخلي", "صمود المنادي", "عرش الحساب",
    )

    private val enemyNamesByRegion: Map<Int, List<String>> = mapOf(
        1 to listOf("حارس الصدأ", "حرس البوابة", "فارس الأطلال", "تابع أجوف", "خفير الخزنة", "طيف الشمس", "غولم متصدع"),
        2 to listOf("متعقب الشوك", "ساحرة العليق", "أفعى الأيكة", "شجرة الطحلب", "صياد السموم", "تنين المظلة", "حارس الأبواغ"),
        3 to listOf("مغير الصقيع", "ناسج الجليد", "متعقب الثلج", "عملاق البرد", "تنين الجليد", "فارس العاصفة", "بانشي الصقيع"),
        4 to listOf("شيطان الجمر", "وحش الحمم", "وايفرن الرماد", "حارس الفوهة", "مشعوذ اللهب", "عملاق الجمر", "كلب اللافا"),
        5 to listOf("قرصان المد", "غولم المرجان", "ساحر الغرقى", "ثعبان الأعماق", "حارس الهاوية", "صفارة العاصفة", "فارس الأعماق"),
        6 to listOf("متعقب الظل", "غول السرداب", "فارس الرعب", "عفريت الكابوس", "ناسج اللعنات", "حاصد الأرواح", "حارس الكسوف"),
        7 to listOf("غولم المنشور", "ذرة السحر", "فارس الكوارتز", "ناسخ الرون", "تنين البلور", "جني العاصفة", "حارس الصدع"),
        8 to listOf("مغير الكثبان", "قاتل السراب", "توهج الشمس", "مانتيكور الرمال", "كاهن الشمس", "عملاق الزجاج", "طيف الرماد"),
        9 to listOf("رماح الفجر", "حكم الإشراق", "غريفين السماء", "حارس السيراف", "فارس الشمس", "ساحر الفلك", "خفير الهالة"),
        10 to listOf("شيطان الفراغ", "حارس إيون", "نهاب الصدع", "ناسج النجوم", "بطل الكسوف", "طيف النسيان", "رعب الختم"),
    )

    // 10 أقاليم × 15 مرحلة = 150 مواجهة كاملة!
    val stages: List<StageDefinition> by lazy {
        val list = mutableListOf<StageDefinition>()
        regions.forEach { region ->
            val r = region.id
            val boss = bosses.first { it.id == region.bossId }
            val names = enemyNamesByRegion[r].orEmpty()
            for (idx in 1..15) {
                val type = when (idx) {
                    5, 9 -> StageType.TREASURE
                    7 -> StageType.ELITE
                    10 -> StageType.MINI_BOSS
                    11 -> StageType.SECRET
                    12 -> StageType.CHALLENGE
                    14 -> StageType.ELITE
                    15 -> StageType.BOSS
                    else -> StageType.NORMAL
                }
                val baseHp = (52 + r * 36 + idx * (9 + r * 2))
                val baseAtk = (7 + r * 3 + (idx / 2))
                val hpMult = when (type) {
                    StageType.NORMAL -> 1.0f
                    StageType.TREASURE -> 0.9f
                    StageType.CHALLENGE -> 1.25f
                    StageType.ELITE -> 1.35f
                    StageType.SECRET -> 1.45f
                    StageType.MINI_BOSS -> 1.65f
                    StageType.BOSS -> 1.0f
                }
                val diff = when {
                    type == StageType.BOSS -> if (r >= 7) AiDifficulty.MYTHIC_MIND else if (r >= 4) AiDifficulty.WARLORD else AiDifficulty.TACTICIAN
                    type == StageType.MINI_BOSS || type == StageType.SECRET -> if (r >= 5) AiDifficulty.WARLORD else AiDifficulty.TACTICIAN
                    r <= 2 && idx <= 6 -> AiDifficulty.NOVICE
                    r <= 5 -> AiDifficulty.TACTICIAN
                    else -> AiDifficulty.WARLORD
                }
                val chest = when (type) {
                    StageType.BOSS -> boss.rewardChest
                    StageType.SECRET -> if (r >= 6) ChestType.LEGENDARY else if (r >= 3) ChestType.CRYSTAL else ChestType.GOLDEN
                    StageType.TREASURE -> if (r >= 7) ChestType.EPIC else if (r >= 4) ChestType.GOLDEN else ChestType.SILVER
                    StageType.MINI_BOSS -> if (r >= 5) ChestType.GOLDEN else ChestType.SILVER
                    StageType.ELITE -> if (idx >= 14 && r >= 4) ChestType.SILVER else ChestType.WOODEN
                    else -> if (idx % 3 == 0) ChestType.WOODEN else null
                }
                val enemyName = if (type == StageType.BOSS) {
                    boss.name
                } else {
                    names[(idx + r) % names.size] + if (type == StageType.MINI_BOSS) " (قائد)" else if (type == StageType.SECRET) " (أثري)" else ""
                }
                val stageRule = when (type) {
                    StageType.CHALLENGE -> "تحدٍ: يضرب العدو بقوة أكبر (+18% هجوم)."
                    StageType.SECRET -> "مواجهة سرية: صندوق نادر وشظية قصة!"
                    StageType.TREASURE -> "مرحلة كنز: صندوق مكافأة مضمون!"
                    StageType.MINI_BOSS -> "زعيم مصغر: درع صلب وضربات ثقيلة."
                    StageType.BOSS -> "معركة زعيم: تبدأ المرحلة الثانية عند 50% صحة!"
                    else -> ""
                }
                val stageElement = if (idx % 4 == 0) {
                    Element.entries[(r + idx) % Element.entries.size]
                } else {
                    region.dominantElement
                }
                list.add(
                    StageDefinition(
                        id = "r${r}_s${idx}",
                        regionId = r,
                        indexInRegion = idx,
                        title = if (type == StageType.BOSS) boss.name else "${stagePrefixNames[idx - 1]} ($r-$idx)",
                        type = type,
                        enemyName = enemyName,
                        enemyElement = if (type == StageType.BOSS) boss.element else stageElement,
                        enemyHp = if (type == StageType.BOSS) boss.baseHp else (baseHp * hpMult).roundToInt(),
                        enemyAtk = if (type == StageType.BOSS) boss.baseAtk else (baseAtk * (if (type == StageType.CHALLENGE) 1.18f else 1f)).roundToInt(),
                        difficulty = diff,
                        coinReward = (45 + r * 28 + idx * 8 + if (type == StageType.BOSS) 220 else if (type == StageType.TREASURE) 140 else 0),
                        xpReward = (30 + r * 18 + idx * 6 + if (type == StageType.BOSS) 160 else 0),
                        gemReward = when (type) {
                            StageType.BOSS -> 25 + r * 5
                            StageType.SECRET -> 18 + r * 2
                            StageType.MINI_BOSS -> 10 + r
                            StageType.TREASURE -> 8
                            else -> if (idx % 5 == 0) 5 else 2
                        },
                        chestReward = chest,
                        bossId = if (type == StageType.BOSS) boss.id else null,
                        isSecret = type == StageType.SECRET,
                        stageRule = stageRule,
                    ),
                )
            }
        }
        list
    }

    fun stagesForRegion(regionId: Int): List<StageDefinition> = stages.filter { it.regionId == regionId }
    fun stageById(stageId: String): StageDefinition? = stages.firstOrNull { it.id == stageId }
    fun regionById(regionId: Int): RegionDefinition = regions.firstOrNull { it.id == regionId } ?: regions.first()
    fun bossById(bossId: String): BossDefinition? = bosses.firstOrNull { it.id == bossId }

    val loreEntries: List<LoreEntry> = listOf(
        LoreEntry("lore_01", "المقدمة", "الأختام السبعة القديمة", "قبل أن ترسم الممالك حدودها في الحجر، كانت سبعة أختام مشعة تبقي آكل العوالم مقيداً خلف الحجاب. حمل كل ختم قوة بدئية: الفجر والأيكة والصقيع واللهب والمد والغسق والأبدية."),
        LoreEntry("lore_02", "الفصل الأول", "المذبح المتصدع", "حين تصدع الختم الأول تحت المملكة المنسية، استيقظت مجموعة بطاقات مذهبة فوق المذبح العالي. كل بطاقة تحمل صدى روح حارس أقسم على ترميم السماء.", requiredRegionId = 1),
        LoreEntry("lore_03", "الفصل الثاني", "همسات الزمرد", "تحت جذور الغابة الزمردية يرقد عهد لم ينكسر: لم يستوحش سيد الخضرة إلا لأن الختم الثاني ينزف شراً قديماً في التربة.", requiredBossId = "boss_last_guardian"),
        LoreEntry("lore_04", "الفصل الثالث", "شتاء بلا رحمة", "لم تجمد ملكة الصقيع قلعتها بدافع القسوة، بل حبست الصدع المتمدد داخل جليد أبدي حتى يأتي بطل جدير.", requiredBossId = "boss_frozen_queen"),
        LoreEntry("lore_05", "الفصل الرابع", "رماد ملك التنانين", "قاتل إغناروث يوماً جنباً إلى جنب مع الأبطال الأوائل، ولم ينقلب كبرياؤه إلى جحيم إلا بعد قرون من العزلة عند الختم الرابع.", requiredBossId = "boss_dragon_king"),
        LoreEntry("lore_06", "الفصل الخامس", "ذكريات غارقة", "لا تزال أجراس الأبراج الرخامية ترنّ تحت أعماق البحر السحيق. يقف عملاق الهاوية حارساً على خزنة الختم الخامس الغارقة.", requiredBossId = "boss_abyssal_titan"),
        LoreEntry("lore_07", "الفصل السادس", "عبء الإمبراطور", "ليس الظل شراً خالصاً — إنه مجرد نور أنهكته قرون الحراسة. تقبّل فيل لعنة الختم السادس ليواصل البشر نومهم تحت النجوم.", requiredBossId = "boss_shadow_emperor"),
        LoreEntry("lore_08", "سر 1", "الختم الثامن المخفي", "بين قمم البلور نقش أقدم من الآلهة: ختم ثامن مخفي نُسج داخل بطاقات مجموعتك نفسها.", isSecret = true, unlockCondition = "اهزم عملاق البلور", requiredBossId = "boss_crystal_colossus"),
        LoreEntry("lore_09", "الفصل السابع", "عنقاء الشمس السابعة", "عندما سقط الختم السابع في الصحراء القديمة، ابتلعت العنقاء الأبدية الجمر لتمنع العالم من التحول إلى رماد.", requiredBossId = "boss_eternal_phoenix"),
        LoreEntry("lore_10", "الخاتمة", "الختم صفر والإله المنسي", "قاد كل ختم مكسور إلى المهندس المجهول الذي خان خليقته. ومع استيقاظ المجموعة كاملة، شجاعتك وحدها تقرر الفجر الأخير.", isSecret = true, unlockCondition = "اهزم آكل العوالم", requiredBossId = "boss_devourer"),
    )

    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition("ach_first_win", "الشرارة الأولى", "فُز بأول معركة لك.", 1, 120, 10, ChestType.WOODEN, "مبتدئ"),
        AchievementDefinition("ach_wins_10", "مختبر المعارك", "فُز في 10 معارك.", 10, 260, 20, ChestType.SILVER, "مبارز"),
        AchievementDefinition("ach_wins_50", "مسيرة سيد الحرب", "فُز في 50 معركة.", 50, 700, 50, ChestType.GOLDEN, "سيد حرب"),
        AchievementDefinition("ach_boss_1", "قاتل العمالقة", "اهزم أول زعيم رئيسي.", 1, 300, 25, ChestType.GOLDEN, "صائد الزعماء"),
        AchievementDefinition("ach_boss_5", "كاسر التيجان", "اهزم 5 زعماء رئيسيين.", 5, 800, 60, ChestType.EPIC, "قاتل الملوك"),
        AchievementDefinition("ach_boss_10", "مرمم الأختام", "اهزم جميع الزعماء الـ 10.", 10, 2000, 150, ChestType.ANCIENT_DRAGON, "أسطورة مطلقة"),
        AchievementDefinition("ach_chest_5", "باحث الخزائن", "افتح 5 صناديق كنوز.", 5, 180, 15, ChestType.SILVER),
        AchievementDefinition("ach_chest_25", "جامع الكنوز", "افتح 25 صندوق كنوز.", 25, 650, 45, ChestType.CRYSTAL, "أمين الخزنة"),
        AchievementDefinition("ach_cards_30", "أرشيفي صاعد", "اجمع 30 بطاقة فريدة.", 30, 300, 25, ChestType.GOLDEN),
        AchievementDefinition("ach_cards_75", "أمين المخطوطات", "اجمع 75 بطاقة فريدة.", 75, 900, 65, ChestType.EPIC, "أرشيفي"),
        AchievementDefinition("ach_cards_120", "سيد الأساطير", "اجمع 120 بطاقة فريدة.", 120, 1800, 120, ChestType.MYTHIC, "حافظ الأساطير"),
        AchievementDefinition("ach_upgrades_5", "حداد بارع", "طوّر البطاقات 5 مرات.", 5, 220, 15, ChestType.WOODEN),
        AchievementDefinition("ach_evolve_1", "أول صعود", "ارْتَقِ بأي بطاقة مرة واحدة.", 1, 400, 30, ChestType.CRYSTAL, "صاعد"),
        AchievementDefinition("ach_combos_10", "انسياب الفولاذ", "نفّذ 10 هجمات كومبو.", 10, 250, 20, null),
        AchievementDefinition("ach_crits_25", "حافة الدقة", "سدّد 25 ضربة حرجة.", 25, 320, 25, null),
        AchievementDefinition("ach_tower_10", "متسلق السماء", "صل إلى الطابق 10 في برج الخلود.", 10, 600, 50, ChestType.EPIC, "سيد البرج"),
        AchievementDefinition("ach_survival_5", "إرادة لا تنكسر", "حقق سلسلة 5 انتصارات في البقاء.", 5, 500, 40, ChestType.CRYSTAL, "ناجٍ"),
        AchievementDefinition("ach_secret_ancient", "لمسة الأبدية", "احصل على بطاقة من ندرة قديمة.", 1, 1000, 100, ChestType.LEGENDARY, "مختار الصفر", isSecret = true),
    )

    val dungeonBuffPool: List<DungeonBuff> = listOf(
        DungeonBuff("buf_atk", "تقسية النصال", "+6 هجوم لجميع الوحدات المنتشرة.", atkBonus = 6),
        DungeonBuff("buf_hp", "حيوية العمالقة", "+25 أقصى صحة وعلاج 35%.", hpBonus = 25, healPct = 0.35f),
        DungeonBuff("buf_shield", "متراس الرون", "ابدأ المعارك بدرع بطل +20.", startShield = 20),
        DungeonBuff("buf_heal", "نبع الفجر", "استعد 55% من صحة البطل فوراً.", healPct = 0.55f),
        DungeonBuff("buf_fury", "غضب التنانين", "+10 هجوم و+12 أقصى صحة.", atkBonus = 10, hpBonus = 12),
        DungeonBuff("buf_aegis", "حماية الحرم", "+18 درع وعلاج 30%.", startShield = 18, healPct = 0.30f),
    )

    fun generateDailyChallenges(date: LocalDate = LocalDate.now()): List<DailyChallenge> {
        val dateKey = date.toString()
        val rng = Random(date.toEpochDay())
        val mods = listOf(
            "طاقة فائضة" to "+15% مكافآت · ذكاء سريع",
            "حجاب الحديد" to "خصم مدرّع · جواهر إضافية",
            "قمر الدم" to "زعيم شرس · صندوق نادر",
            "عضة الصقيع" to "طليعة جليدية · فرص بلورية",
            "مدّ الشمس" to "ضربات حرجة عالية · عملات مضاعفة",
        )
        return (1..3).map { idx ->
            val elem = Element.entries[rng.nextInt(Element.entries.size)]
            val mod = mods[rng.nextInt(mods.size)]
            val diff = when (idx) {
                1 -> AiDifficulty.NOVICE
                2 -> AiDifficulty.TACTICIAN
                else -> AiDifficulty.WARLORD
            }
            val chest = when (idx) {
                1 -> ChestType.SILVER
                2 -> ChestType.GOLDEN
                else -> ChestType.CRYSTAL
            }
            DailyChallenge(
                id = "daily_${dateKey}_$idx",
                title = listOf("مناوشة الفجر", "اختبار الآثار", "مواجهة القمة")[idx - 1],
                description = "تحدي ${mod.first} يحرسه أبطال عنصر ${elem.displayName}.",
                modifierLabel = mod.second,
                enemyName = "حكم ${elem.displayName}",
                enemyElement = elem,
                enemyHp = 95 + idx * 65 + rng.nextInt(25),
                enemyAtk = 10 + idx * 5 + rng.nextInt(4),
                difficulty = diff,
                rewardCoins = 120 * idx + 40,
                rewardGems = 12 * idx,
                rewardChest = chest,
                dateKey = dateKey,
            )
        }
    }

    val allTitles: List<String> = listOf(
        "حامل المجموعة", "مبتدئ", "مبارز", "سيد حرب", "صائد الزعماء",
        "قاتل الملوك", "أسطورة مطلقة", "أمين الخزنة", "أرشيفي", "حافظ الأساطير",
        "صاعد", "سيد البرج", "ناجٍ", "مختار الصفر",
    )
}
