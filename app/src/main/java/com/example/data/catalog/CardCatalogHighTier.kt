package com.example.data.catalog

import com.example.data.model.AbilityType
import com.example.data.model.CardCategory
import com.example.data.model.CardDefinition
import com.example.data.model.CardRarity
import com.example.data.model.Element

internal object CardCatalogHighTier {
    val partTwo: List<CardDefinition> = listOf(
        // === الحراس (16) ===
        CardDefinition("grd_01", "مجند السور الحجري", "حارس البوابة", CardCategory.GUARDIAN, CardRarity.COMMON, Element.LIGHT, 2, 7, 30, AbilityType.SHIELD_WALL, 10, "أقسم ألا يتنازل عن حجر واحد من الرصيف.", 601),
        CardDefinition("grd_02", "حارس لحاء البلوط", "درع الجذور", CardCategory.GUARDIAN, CardRarity.COMMON, Element.NATURE, 2, 8, 28, AbilityType.HEAL_PULSE, 6, "ينبت دروع لحاء حيّة فوق الدروع المتصدعة.", 602),
        CardDefinition("grd_03", "متراس الجليد", "حصن الصقيع", CardCategory.GUARDIAN, CardRarity.COMMON, Element.ICE, 2, 8, 29, AbilityType.SHIELD_WALL, 9, "يمتص وابلاً تلو الآخر خلف جليد مسنن.", 603),
        CardDefinition("grd_04", "حارس النحاس", "آلي الخزائن", CardCategory.GUARDIAN, CardRarity.UNCOMMON, Element.ARCANE, 3, 12, 38, AbilityType.WARD_BREAK, 8, "صنعه ملوك منسيون لحراسة الكنوز المقدسة.", 604),
        CardDefinition("grd_05", "درع الجمر", "حامي المسبك", CardCategory.GUARDIAN, CardRarity.UNCOMMON, Element.FIRE, 3, 14, 36, AbilityType.BURN_AURA, 5, "يحترق الأعداء لمجرد ضرب درعه المتوهج.", 605),
        CardDefinition("grd_06", "فارس الغسق", "خفير السرداب", CardCategory.GUARDIAN, CardRarity.UNCOMMON, Element.SHADOW, 3, 13, 37, AbilityType.LIFESTEAL, 24, "يحرس العتبة بين الذاكرة والصمت.", 606),
        CardDefinition("grd_07", "فارس برج الشمس", "الجدار الذهبي", CardCategory.GUARDIAN, CardRarity.RARE, Element.LIGHT, 3, 15, 44, AbilityType.SHIELD_WALL, 15, "يرفض السقوط ما دام حليف واحد يتنفس.", 607),
        CardDefinition("grd_08", "غولم البلور", "قلب المنشور", CardCategory.GUARDIAN, CardRarity.RARE, Element.ARCANE, 3, 16, 46, AbilityType.ENERGY_SURGE, 1, "يختزن نيران السحر داخل صدره الشفاف.", 608),
        CardDefinition("grd_09", "شيخ الأشجار", "عملاق الخشب", CardCategory.GUARDIAN, CardRarity.RARE, Element.NATURE, 4, 17, 54, AbilityType.HEAL_PULSE, 14, "شاهد عشر سلالات تصعد ثم تنهار.", 609),
        CardDefinition("grd_10", "عملاق الانهيار", "حامي القمة", CardCategory.GUARDIAN, CardRarity.EPIC, Element.ICE, 4, 21, 62, AbilityType.FROST_STUN, 12, "يقف ساكناً حتى تتجرأ الجيوش على العبور.", 610),
        CardDefinition("grd_11", "مدمّر الأوبسيديان", "القلعة الحديدية", CardCategory.GUARDIAN, CardRarity.EPIC, Element.SHADOW, 4, 23, 60, AbilityType.SHIELD_WALL, 20, "نُحت من مسلّات أقدم من القمر نفسه.", 611),
        CardDefinition("grd_12", "عملاق الجمر", "حارس البركان", CardCategory.GUARDIAN, CardRarity.EPIC, Element.FIRE, 4, 25, 58, AbilityType.CLEAVE, 14, "خطواته تترك أنهاراً من الحمم المتوهجة.", 612),
        CardDefinition("grd_13", "سيراف الدرع", "سور السماء", CardCategory.GUARDIAN, CardRarity.LEGENDARY, Element.LIGHT, 5, 29, 76, AbilityType.SHIELD_WALL, 26, "ستة أجنحة مضيئة تظلّل فيالق كاملة.", 613),
        CardDefinition("grd_14", "مونوليث المنشور", "سيد البلور", CardCategory.GUARDIAN, CardRarity.LEGENDARY, Element.ARCANE, 5, 31, 74, AbilityType.WARD_BREAK, 20, "يكسر الخراب القادم ويحوله إلى شفق غير ضار.", 614),
        CardDefinition("grd_15", "الحصن الخالد", "الحارس الأخير", CardCategory.GUARDIAN, CardRarity.MYTHIC, Element.LIGHT, 5, 38, 92, AbilityType.HEAL_PULSE, 28, "نذر غير قابل للكسر تجسّد في حجر خالد.", 615),
        CardDefinition("grd_16", "أطلس الأول", "حامل الأختام", CardCategory.GUARDIAN, CardRarity.ANCIENT, Element.NATURE, 5, 44, 112, AbilityType.SHIELD_WALL, 36, "يرفع قبة السماء على كتفين مثخنين بالندوب.", 616),

        // === العنصريون (15) ===
        CardDefinition("elm_01", "شرارة هائمة", "جمرة طافية", CardCategory.ELEMENTAL, CardRarity.COMMON, Element.FIRE, 1, 9, 12, AbilityType.STRIKE, 5, "تتشقق بمرح ناري مدمر.", 701),
        CardDefinition("elm_02", "جنيّة الصقيع", "نسيم بارد", CardCategory.ELEMENTAL, CardRarity.COMMON, Element.ICE, 1, 8, 13, AbilityType.FROST_STUN, 4, "تجمّد أوتار الأقواس في منتصف السحب.", 702),
        CardDefinition("elm_03", "روح الورق", "برعم هامس", CardCategory.ELEMENTAL, CardRarity.COMMON, Element.NATURE, 1, 7, 15, AbilityType.HEAL_PULSE, 6, "تجلب دفئاً هادئاً للرحّالة المنهكين.", 703),
        CardDefinition("elm_04", "ذرة السحر", "صدى الطاقة", CardCategory.ELEMENTAL, CardRarity.UNCOMMON, Element.ARCANE, 1, 10, 14, AbilityType.ENERGY_SURGE, 1, "سحر نقي متبلور ينساب بحرية.", 704),
        CardDefinition("elm_05", "توهج الشمس", "كرة مبهرة", CardCategory.ELEMENTAL, CardRarity.UNCOMMON, Element.LIGHT, 2, 16, 20, AbilityType.WARD_BREAK, 8, "تحرق الظلال والأوهام معاً.", 705),
        CardDefinition("elm_06", "شرارة الكآبة", "بريق الغسق", CardCategory.ELEMENTAL, CardRarity.UNCOMMON, Element.SHADOW, 2, 15, 21, AbilityType.POISON_FANG, 5, "تستدرج الدوريات إلى ضباب لا قاع له.", 706),
        CardDefinition("elm_07", "عنصري الحمم", "وحش النواة", CardCategory.ELEMENTAL, CardRarity.RARE, Element.FIRE, 3, 21, 34, AbilityType.BURN_AURA, 7, "يحترق قلبه ببياض ساطع تحت البازلت المتصدع.", 707),
        CardDefinition("elm_08", "عنصري الجليد", "روح الصقيع الأبدي", CardCategory.ELEMENTAL, CardRarity.RARE, Element.ICE, 3, 18, 38, AbilityType.SHIELD_WALL, 13, "لا يذوب حتى تحت شمس الظهيرة الصحراوية.", 708),
        CardDefinition("elm_09", "سيد الإزهار", "تجسد الأيكة", CardCategory.ELEMENTAL, CardRarity.RARE, Element.NATURE, 3, 19, 36, AbilityType.HEAL_PULSE, 13, "كل خطوة منه تنبت بساتين مضيئة.", 709),
        CardDefinition("elm_10", "جني العاصفة", "سيد الإعصار", CardCategory.ELEMENTAL, CardRarity.EPIC, Element.ARCANE, 4, 28, 42, AbilityType.CLEAVE, 15, "يقود سحب الرعد بحركة واحدة من معصمه.", 710),
        CardDefinition("elm_11", "المستعر المشرق", "مدّ الفجر", CardCategory.ELEMENTAL, CardRarity.EPIC, Element.LIGHT, 4, 29, 41, AbilityType.WAR_CRY, 8, "نجم مصغر مقيّد داخل حلقات ذهبية.", 711),
        CardDefinition("elm_12", "مدّ الهاوية", "التيار السحيق", CardCategory.ELEMENTAL, CardRarity.EPIC, Element.ICE, 4, 26, 48, AbilityType.FROST_STUN, 13, "يغرق المشاعل ويجمد الأشرعة معاً.", 712),
        CardDefinition("elm_13", "تجسد الانقلاب", "الموسمان التوأمان", CardCategory.ELEMENTAL, CardRarity.LEGENDARY, Element.FIRE, 4, 37, 54, AbilityType.BURN_AURA, 12, "يوازن بين لهيب الصيف وغضب الشتاء.", 713),
        CardDefinition("elm_14", "مفردة الأثير", "الفراغ الحي", CardCategory.ELEMENTAL, CardRarity.MYTHIC, Element.ARCANE, 5, 47, 66, AbilityType.ENERGY_SURGE, 2, "تحني الجاذبية والطاقة في هالة دوّارة.", 714),
        CardDefinition("elm_15", "العاصفة البدائية", "إعصار العصور", CardCategory.ELEMENTAL, CardRarity.ANCIENT, Element.ARCANE, 5, 54, 80, AbilityType.CATACLYSM, 32, "أول إعصار وُلد حين التقت السماء بالمحيط.", 715),

        // === كائنات الظل (15) ===
        CardDefinition("shd_01", "متعقب الظل", "كلب الفراغ", CardCategory.SHADOW_CREATURE, CardRarity.COMMON, Element.SHADOW, 1, 10, 12, AbilityType.LIFESTEAL, 20, "يتسلل بصمت تحت البوابات الموصدة.", 801),
        CardDefinition("shd_02", "طيف الرماد", "شبح الجمر", CardCategory.SHADOW_CREATURE, CardRarity.COMMON, Element.FIRE, 2, 12, 17, AbilityType.BURN_AURA, 4, "بقايا قلعة محترقة ما زالت تطوف.", 802),
        CardDefinition("shd_03", "غول السرداب", "زاحف المقابر", CardCategory.SHADOW_CREATURE, CardRarity.COMMON, Element.SHADOW, 2, 11, 20, AbilityType.POISON_FANG, 4, "مخالبه مغطاة بغبار القبور القديمة.", 803),
        CardDefinition("shd_04", "عفريت الكابوس", "لص الأحلام", CardCategory.SHADOW_CREATURE, CardRarity.UNCOMMON, Element.SHADOW, 1, 13, 13, AbilityType.COMBO_BLADE, 8, "يتغذى على الشكوك الهامسة قبل المعركة.", 804),
        CardDefinition("shd_05", "شبح الآفة", "ضباب الوباء", CardCategory.SHADOW_CREATURE, CardRarity.UNCOMMON, Element.NATURE, 2, 14, 23, AbilityType.POISON_FANG, 6, "يعبر الخوذات الحديدية كالهواء.", 805),
        CardDefinition("shd_06", "غارغول الغسق", "حارس البرج", CardCategory.SHADOW_CREATURE, CardRarity.UNCOMMON, Element.ICE, 3, 15, 31, AbilityType.SHIELD_WALL, 10, "حجر عند الشروق وصياد لا يرحم عند القمر.", 806),
        CardDefinition("shd_07", "شيطان الفراغ", "جوع الصدع", CardCategory.SHADOW_CREATURE, CardRarity.RARE, Element.ARCANE, 3, 22, 30, AbilityType.WARD_BREAK, 11, "يمزق التعاويذ كما يُمزق الورق.", 807),
        CardDefinition("shd_08", "فارس الرعب", "الراية السوداء", CardCategory.SHADOW_CREATURE, CardRarity.RARE, Element.SHADOW, 3, 21, 34, AbilityType.VOID_EXECUTE, 12, "أقسم يوماً أن يحرس الملك الذي قتله لاحقاً.", 808),
        CardDefinition("shd_09", "حاصد الأطياف", "حصاد الأرواح", CardCategory.SHADOW_CREATURE, CardRarity.EPIC, Element.SHADOW, 4, 30, 40, AbilityType.LIFESTEAL, 36, "يخفت كل فانوس حين يلوّح بمنجله.", 809),
        CardDefinition("shd_10", "بانشي الهاوية", "التاج النّائح", CardCategory.SHADOW_CREATURE, CardRarity.EPIC, Element.ICE, 4, 27, 42, AbilityType.CLEAVE, 15, "صرختها تحطم الشجاعة والدروع معاً.", 810),
        CardDefinition("shd_11", "وحش الظلام", "كلب الكسوف", CardCategory.SHADOW_CREATURE, CardRarity.EPIC, Element.FIRE, 4, 31, 41, AbilityType.BURN_AURA, 9, "يركض بنار بنفسجية فوق حقول الرماد.", 811),
        CardDefinition("shd_12", "اللورد مالاكور", "كونت الفراغات", CardCategory.SHADOW_CREATURE, CardRarity.LEGENDARY, Element.SHADOW, 4, 38, 52, AbilityType.LIFESTEAL, 44, "حكم أراضي الظلال قبل أن يُعرف للظلام اسم.", 812),
        CardDefinition("shd_13", "ملك العدم", "عاهل الصدع", CardCategory.SHADOW_CREATURE, CardRarity.LEGENDARY, Element.ARCANE, 5, 39, 58, AbilityType.VOID_EXECUTE, 20, "يقود جحافل تزحف من الأختام المحطمة.", 813),
        CardDefinition("shd_14", "طيف النسيان", "النهاية الصامتة", CardCategory.SHADOW_CREATURE, CardRarity.MYTHIC, Element.SHADOW, 5, 48, 64, AbilityType.VOID_EXECUTE, 26, "يمحو الذكرى أينما لمس رداؤه.", 814),
        CardDefinition("shd_15", "إيريبوس الأول", "قلب منتصف الليل", CardCategory.SHADOW_CREATURE, CardRarity.ANCIENT, Element.SHADOW, 5, 57, 79, AbilityType.CATACLYSM, 34, "أقدم من النور وصبور بما يكفي ليبقى بعده.", 815),

        // === الأبطال الأسطوريون (15) ===
        CardDefinition("hro_01", "ليرا كاسرة الفجر", "وريثة الأختام", CardCategory.LEGENDARY_HERO, CardRarity.RARE, Element.LIGHT, 2, 18, 28, AbilityType.WAR_CRY, 6, "اكتشفت المجموعة القديمة تحت المذبح المهدّم.", 901),
        CardDefinition("hro_02", "كايل ابن الرماد", "جوال الجمر", CardCategory.LEGENDARY_HERO, CardRarity.RARE, Element.FIRE, 3, 22, 32, AbilityType.STRIKE, 12, "يحمل وسم العنقاء على ذراع سيفه.", 902),
        CardDefinition("hro_03", "سيلفا عدّاءة الريح", "الحارسة الزمردية", CardCategory.LEGENDARY_HERO, CardRarity.RARE, Element.NATURE, 2, 19, 26, AbilityType.COMBO_BLADE, 10, "سهامها تتبع الريح لتلتف حول الدروع.", 903),
        CardDefinition("hro_04", "ثورن حجاب الصقيع", "فارس الشتاء", CardCategory.LEGENDARY_HERO, CardRarity.EPIC, Element.ICE, 3, 24, 42, AbilityType.FROST_STUN, 11, "أقسم أن يستعيد القلعة المتجمدة.", 904),
        CardDefinition("hro_05", "نادية ناسجة النجوم", "الحكيمة السماوية", CardCategory.LEGENDARY_HERO, CardRarity.EPIC, Element.ARCANE, 3, 26, 38, AbilityType.ENERGY_SURGE, 1, "تترجم رموز النجوم التي أسقطتها الأختام.", 905),
        CardDefinition("hro_06", "دانتي قمة الحديد", "قاتل الملوك", CardCategory.LEGENDARY_HERO, CardRarity.EPIC, Element.SHADOW, 4, 30, 44, AbilityType.CRIT_EDGE, 34, "يسير منفياً حاملاً سيفاً عظيماً بلا تاج.", 906),
        CardDefinition("hro_07", "سيرافينا سول", "إمبراطورة نصل الشمس", CardCategory.LEGENDARY_HERO, CardRarity.LEGENDARY, Element.LIGHT, 4, 36, 56, AbilityType.HEAL_PULSE, 18, "أعادت الأمل لثلاث ممالك ساقطة.", 907),
        CardDefinition("hro_08", "درافين قلب التنين", "مروض التنانين", CardCategory.LEGENDARY_HERO, CardRarity.LEGENDARY, Element.FIRE, 4, 38, 54, AbilityType.CLEAVE, 18, "الفاني الوحيد الذي امتطى إغناروث سالماً.", 908),
        CardDefinition("hro_09", "فريا غلاسياليس", "ملكة نجم الشمال", CardCategory.LEGENDARY_HERO, CardRarity.LEGENDARY, Element.ICE, 4, 34, 60, AbilityType.SHIELD_WALL, 22, "تأمر الشتاء دون أن تفقد رحمة البشر.", 909),
        CardDefinition("hro_10", "أوريون ماشي الصدع", "بطل النجوم", CardCategory.LEGENDARY_HERO, CardRarity.LEGENDARY, Element.ARCANE, 4, 37, 52, AbilityType.CATACLYSM, 22, "يمشي بسهولة عبر العوالم المحتضرة.", 910),
        CardDefinition("hro_11", "فالكيري أسترا", "سيدة السماء", CardCategory.LEGENDARY_HERO, CardRarity.MYTHIC, Element.LIGHT, 5, 46, 68, AbilityType.WAR_CRY, 14, "رمحها الهابط يوقف غزو الآلهة.", 911),
        CardDefinition("hro_12", "راغنار ابن العاصفة", "محطم العوالم", CardCategory.LEGENDARY_HERO, CardRarity.MYTHIC, Element.FIRE, 5, 50, 64, AbilityType.CLEAVE, 26, "شق سلسلة جبال ليغلق صدعاً عظيماً.", 912),
        CardDefinition("hro_13", "سيلينا أومبرا", "ملكة الشفق", CardCategory.LEGENDARY_HERO, CardRarity.MYTHIC, Element.SHADOW, 4, 44, 62, AbilityType.LIFESTEAL, 46, "تمسك النور والظل في انسجام قاتل.", 913),
        CardDefinition("hro_14", "أرثوروس الخالد", "ملك الأساطير", CardCategory.LEGENDARY_HERO, CardRarity.ANCIENT, Element.LIGHT, 5, 56, 86, AbilityType.WAR_CRY, 18, "وحّد كل الفصائل تحت راية ذهبية واحدة.", 914),
        CardDefinition("hro_15", "إيلارا التكوين", "حارسة الفجر", CardCategory.LEGENDARY_HERO, CardRarity.ANCIENT, Element.ARCANE, 5, 54, 88, AbilityType.CATACLYSM, 36, "أيقظت الختم الثامن المخفي داخل البطاقات.", 915),

        // === الآلهة القديمة (15) ===
        CardDefinition("god_01", "سولاريوس الأصغر", "تجلي المنارة", CardCategory.ANCIENT_GOD, CardRarity.EPIC, Element.LIGHT, 4, 28, 46, AbilityType.HEAL_PULSE, 16, "شظية متصدعة من إله الشمس الأصلي.", 1001),
        CardDefinition("god_02", "فالكور الجمر", "صنم الرماد", CardCategory.ANCIENT_GOD, CardRarity.EPIC, Element.FIRE, 4, 31, 43, AbilityType.BURN_AURA, 10, "كان يُعبد تحت القمم المدخنة قديماً.", 1002),
        CardDefinition("god_03", "سيلفارا", "صوت الصنوبر", CardCategory.ANCIENT_GOD, CardRarity.EPIC, Element.NATURE, 4, 26, 50, AbilityType.SHIELD_WALL, 18, "ترقد داخل أقدم بذرة على وجه الأرض.", 1003),
        CardDefinition("god_04", "بورياليس ريكس", "إله الصقيع", CardCategory.ANCIENT_GOD, CardRarity.LEGENDARY, Element.ICE, 5, 36, 62, AbilityType.FROST_STUN, 16, "ينفث الشفق عبر سهول بيضاء لا تنتهي.", 1004),
        CardDefinition("god_05", "نيكسارا", "آلهة الغسق", CardCategory.ANCIENT_GOD, CardRarity.LEGENDARY, Element.SHADOW, 5, 39, 58, AbilityType.VOID_EXECUTE, 22, "تنسج الأحلام والنذر من حرير الأوبسيديان.", 1005),
        CardDefinition("god_06", "إثيرون", "مهندس النجوم", CardCategory.ANCIENT_GOD, CardRarity.LEGENDARY, Element.ARCANE, 5, 38, 60, AbilityType.ENERGY_SURGE, 2, "يرسم الأبراج بنار مرتعشة.", 1006),
        CardDefinition("god_07", "هيليوس السيد", "تاج الظهيرة", CardCategory.ANCIENT_GOD, CardRarity.MYTHIC, Element.LIGHT, 5, 48, 70, AbilityType.CLEAVE, 24, "يحاكم الملوك بنظرة مبهرة حارقة.", 1007),
        CardDefinition("god_08", "فولكانيس الأول", "قلب المطارق", CardCategory.ANCIENT_GOD, CardRarity.MYTHIC, Element.FIRE, 5, 50, 68, AbilityType.BURN_AURA, 15, "طرق الجبال لتصبح دروعاً للعالم.", 1008),
        CardDefinition("god_09", "غايا الخضراء", "أم العوالم", CardCategory.ANCIENT_GOD, CardRarity.MYTHIC, Element.NATURE, 5, 44, 82, AbilityType.HEAL_PULSE, 32, "كل نبضة منها تشفي الغابات المدمّرة.", 1009),
        CardDefinition("god_10", "ثالاسا الهاوية", "ملكة المد", CardCategory.ANCIENT_GOD, CardRarity.MYTHIC, Element.ICE, 5, 46, 76, AbilityType.WARD_BREAK, 26, "تحفظ الإمبراطوريات الغارقة في سبات بلوري.", 1010),
        CardDefinition("god_11", "أومبراكس", "آكل الأقمار", CardCategory.ANCIENT_GOD, CardRarity.ANCIENT, Element.SHADOW, 5, 60, 84, AbilityType.LIFESTEAL, 50, "التهم ثلاثة أقمار منسية قبل أن يُختم.", 1011),
        CardDefinition("god_12", "النور الأول", "الشعاع البدئي", CardCategory.ANCIENT_GOD, CardRarity.ANCIENT, Element.LIGHT, 5, 58, 90, AbilityType.HEAL_PULSE, 38, "نطق الكلمة التي نفت الفراغ البدائي.", 1012),
        CardDefinition("god_13", "إيون اللانهائي", "ملك اللازمن", CardCategory.ANCIENT_GOD, CardRarity.ANCIENT, Element.ARCANE, 5, 59, 88, AbilityType.CATACLYSM, 38, "يقف خارج دوامة الفناء والبعث.", 1013),
        CardDefinition("god_14", "بيروث الأول", "إله صهر النجوم", CardCategory.ANCIENT_GOD, CardRarity.ANCIENT, Element.FIRE, 5, 62, 82, AbilityType.CLEAVE, 32, "يشعل المجرات ليختبر عزيمة الفانين.", 1014),
        CardDefinition("god_15", "الإله المنسي", "الختم صفر", CardCategory.ANCIENT_GOD, CardRarity.ANCIENT, Element.ARCANE, 5, 64, 96, AbilityType.CATACLYSM, 42, "الخالق المجهول الذي كسرت خيانته الأختام السبعة.", 1015),
    )
}
