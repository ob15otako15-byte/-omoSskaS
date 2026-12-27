package com.example.data.catalog

import com.example.data.model.AbilityType
import com.example.data.model.CardCategory
import com.example.data.model.CardDefinition
import com.example.data.model.CardRarity
import com.example.data.model.Element

object CardCatalog {
    private val partOne: List<CardDefinition> = listOf(
        // === المحاربون (16) ===
        CardDefinition("war_01", "ألدريك الطليعي", "حامل درع الفجر", CardCategory.WARRIOR, CardRarity.COMMON, Element.LIGHT, 2, 10, 26, AbilityType.SHIELD_WALL, 8, "أول من وقف فوق أسوار المملكة المنسية المحطمة.", 101),
        CardDefinition("war_02", "براك قدم الحديد", "كاسر الصخور", CardCategory.WARRIOR, CardRarity.COMMON, Element.FIRE, 2, 13, 21, AbilityType.STRIKE, 6, "ما زالت مطرقته المطروقة تتوهج بجمر المسبك الغارق.", 102),
        CardDefinition("war_03", "تاليا سريعة النصل", "حارسة الدروب", CardCategory.WARRIOR, CardRarity.COMMON, Element.NATURE, 1, 9, 15, AbilityType.COMBO_BLADE, 6, "تضرب مرتين قبل أن يستلّ اللصوص سيوفهم.", 103),
        CardDefinition("war_04", "دوران الرمّاح", "خفير السور", CardCategory.WARRIOR, CardRarity.COMMON, Element.ICE, 2, 8, 28, AbilityType.SHIELD_WALL, 7, "صمد على جسر الجليد وحيداً أمام أربعين مهاجماً.", 104),
        CardDefinition("war_05", "روريك خوذة الرماد", "هائج الجمر", CardCategory.WARRIOR, CardRarity.UNCOMMON, Element.FIRE, 3, 18, 28, AbilityType.BURN_AURA, 5, "يلوّح بسيوف ملتهبة تشعل دروع الأعداء.", 105),
        CardDefinition("war_06", "مايف خوذة العاصفة", "فارسة الفالكيري", CardCategory.WARRIOR, CardRarity.UNCOMMON, Element.LIGHT, 3, 16, 30, AbilityType.WAR_CRY, 4, "نفيرها يرفع عزيمة الحلفاء فوق حدود البشر.", 106),
        CardDefinition("war_07", "غاريك فأس الصقيع", "مغير الجليد", CardCategory.WARRIOR, CardRarity.UNCOMMON, Element.ICE, 2, 15, 24, AbilityType.CRIT_EDGE, 24, "نحت فأسيه التوأمين من قلب نهر جليدي متهاوٍ.", 107),
        CardDefinition("war_08", "سيرا نصل الشوك", "مبارزة الأيكة", CardCategory.WARRIOR, CardRarity.RARE, Element.NATURE, 2, 17, 26, AbilityType.POISON_FANG, 5, "كل حافة من سيفها تحمل عصارة مشلّة من الغابة.", 108),
        CardDefinition("war_09", "كايلين سيف الغسق", "قائد ناكثي العهد", CardCategory.WARRIOR, CardRarity.RARE, Element.SHADOW, 3, 22, 32, AbilityType.VOID_EXECUTE, 10, "لا يمنح رحمة لخصم أوشك على السقوط.", 109),
        CardDefinition("war_10", "أورين مسبك الشمس", "فارس الحصن", CardCategory.WARRIOR, CardRarity.RARE, Element.LIGHT, 3, 18, 40, AbilityType.WARD_BREAK, 10, "رمحه المذهّب يحطم الدروع الحديدية والتعاويذ الملعونة.", 110),
        CardDefinition("war_11", "فيرا تاج الجمر", "سيدة نصل العنقاء", CardCategory.WARRIOR, CardRarity.EPIC, Element.FIRE, 4, 28, 44, AbilityType.CLEAVE, 14, "تشق هلالاً من اللهب الذهبي عبر جميع الأعداء.", 111),
        CardDefinition("war_12", "ثاين ابن الجليد", "سيد حرب الشتاء", CardCategory.WARRIOR, CardRarity.EPIC, Element.ICE, 4, 24, 52, AbilityType.FROST_STUN, 12, "يجمد صفوف الدروع كاملة بضربة مطرقة واحدة.", 112),
        CardDefinition("war_13", "زين كاسر الرون", "مشير النصل السحري", CardCategory.WARRIOR, CardRarity.EPIC, Element.ARCANE, 3, 25, 38, AbilityType.ENERGY_SURGE, 1, "يمتص الرونات المكسورة لتحقيق ضربات متتالية.", 113),
        CardDefinition("war_14", "كاسيان لبدة الذهب", "أسد سولاريوس", CardCategory.WARRIOR, CardRarity.LEGENDARY, Element.LIGHT, 4, 34, 58, AbilityType.WAR_CRY, 9, "رايته الحربية قلبت الهزيمة نصراً عند الختم الثالث.", 114),
        CardDefinition("war_15", "فاليريوس الفولاذ المهيب", "بطل الكسوف", CardCategory.WARRIOR, CardRarity.MYTHIC, Element.SHADOW, 5, 44, 68, AbilityType.VOID_EXECUTE, 22, "طُرق داخل نجم يحتضر ليشطر الأبدية نفسها.", 115),
        CardDefinition("war_16", "أوريليون الأول", "أول نصل في الخلق", CardCategory.WARRIOR, CardRarity.ANCIENT, Element.ARCANE, 5, 52, 82, AbilityType.CATACLYSM, 28, "يحمل السيف الأصلي الذي نقش الأختام السبعة.", 116),

        // === التنانين (16) ===
        CardDefinition("drg_01", "فرخ الجمر", "وليد الشرر", CardCategory.DRAGON, CardRarity.COMMON, Element.FIRE, 2, 12, 18, AbilityType.BURN_AURA, 3, "أجنحة صغيرة وطباع شرسة ورئتان مليئتان بالشرر.", 201),
        CardDefinition("drg_02", "تنين حرشف الصقيع", "طائر رياح الجليد", CardCategory.DRAGON, CardRarity.COMMON, Element.ICE, 2, 11, 20, AbilityType.SHIELD_WALL, 6, "يحلق بصمت فوق الوديان المتجمدة باحثاً عن الدفء.", 202),
        CardDefinition("drg_03", "ثعبان الطحلب", "منزلق المظلة", CardCategory.DRAGON, CardRarity.UNCOMMON, Element.NATURE, 2, 13, 24, AbilityType.HEAL_PULSE, 7, "يمتص ندى الفجر وأشعة الشمس لشفاء الحلفاء.", 203),
        CardDefinition("drg_04", "وايفرن مخلب اللهب", "رعب قمم الرماد", CardCategory.DRAGON, CardRarity.UNCOMMON, Element.FIRE, 3, 19, 27, AbilityType.STRIKE, 9, "ينقض وسط سحب الدخان بمخالب تغلي ناراً.", 204),
        CardDefinition("drg_05", "تنين الحرشف اللامع", "جناح المرآة", CardCategory.DRAGON, CardRarity.RARE, Element.LIGHT, 3, 20, 32, AbilityType.WARD_BREAK, 10, "يعكس أشعة معمية تحطم الدفاعات السحرية.", 205),
        CardDefinition("drg_06", "تنين الأوبسيديان", "وكر الظلال", CardCategory.DRAGON, CardRarity.RARE, Element.SHADOW, 3, 23, 30, AbilityType.LIFESTEAL, 28, "يتغذى على الخوف أسفل كهوف الزجاج البركاني.", 206),
        CardDefinition("drg_07", "تنين العاصفة", "سيد أنياب السماء", CardCategory.DRAGON, CardRarity.RARE, Element.ARCANE, 3, 21, 31, AbilityType.COMBO_BLADE, 12, "يتراقص البرق المتسلسل على كل حرشف من جسده.", 207),
        CardDefinition("drg_08", "تنين ناب الآفة", "ثعبان المستنقع", CardCategory.DRAGON, CardRarity.EPIC, Element.NATURE, 4, 26, 46, AbilityType.POISON_FANG, 9, "ينفث ضباباً زمردياً يذيب الفولاذ في ثوانٍ.", 208),
        CardDefinition("drg_09", "فم الجمر", "آكل الحمم", CardCategory.DRAGON, CardRarity.EPIC, Element.FIRE, 4, 30, 44, AbilityType.BURN_AURA, 8, "كل زئير منه يشق الفوهة ويمطر شظايا مصهورة.", 209),
        CardDefinition("drg_10", "كريوفيكس", "ملك الأنهار الجليدية", CardCategory.DRAGON, CardRarity.EPIC, Element.ICE, 4, 25, 50, AbilityType.FROST_STUN, 14, "رفرفة واحدة من جناحيه تجمد الموانئ بأكملها.", 210),
        CardDefinition("drg_11", "سوليريون", "روح نار الفجر", CardCategory.DRAGON, CardRarity.LEGENDARY, Element.LIGHT, 4, 35, 56, AbilityType.CLEAVE, 18, "وُلد من أول شروق شمس بعد الكسوف الطويل.", 211),
        CardDefinition("drg_12", "فورثراكس", "تنين الصدع الأعظم", CardCategory.DRAGON, CardRarity.LEGENDARY, Element.ARCANE, 5, 38, 60, AbilityType.ENERGY_SURGE, 2, "يمزّق صدوع السحر أينما هبط.", 212),
        CardDefinition("drg_13", "نوكثيروس", "جناح الظلام المهيب", CardCategory.DRAGON, CardRarity.LEGENDARY, Element.SHADOW, 5, 40, 54, AbilityType.LIFESTEAL, 40, "لا يترك سوى رماد الشفق حيث كانت الممالك.", 213),
        CardDefinition("drg_14", "إغناروث الخالد", "إمبراطور الحمم", CardCategory.DRAGON, CardRarity.MYTHIC, Element.FIRE, 5, 48, 68, AbilityType.CLEAVE, 24, "رقد تحت السيادة البركانية أربعة آلاف عام.", 214),
        CardDefinition("drg_15", "أستراليكس", "تنين نسيج النجوم", CardCategory.DRAGON, CardRarity.MYTHIC, Element.ARCANE, 5, 45, 72, AbilityType.CATACLYSM, 25, "تدور الأبراج حول قرنيه عبر بحر النجوم.", 215),
        CardDefinition("drg_16", "باهامور الحرة", "أم التنانين الأولى", CardCategory.DRAGON, CardRarity.ANCIENT, Element.LIGHT, 5, 56, 86, AbilityType.CATACLYSM, 34, "أم جميع التنانين وحارسة الشعلة الأولى.", 216),

        // === الوحوش (16) ===
        CardDefinition("bst_01", "ذئب الغابات", "متعقب القطيع", CardCategory.BEAST, CardRarity.COMMON, Element.NATURE, 1, 8, 13, AbilityType.COMBO_BLADE, 5, "يصطاد بلا كلل مع رفاقه تحت الصنوبر الفضي.", 301),
        CardDefinition("bst_02", "كلب الجمر", "متعقب اللهب", CardCategory.BEAST, CardRarity.COMMON, Element.FIRE, 1, 9, 12, AbilityType.BURN_AURA, 3, "يترك آثار مخالب مشتعلة عبر السهول الجافة.", 302),
        CardDefinition("bst_03", "وشق الثلج", "الناب الأبيض", CardCategory.BEAST, CardRarity.COMMON, Element.ICE, 2, 11, 18, AbilityType.CRIT_EDGE, 20, "يختفي وسط الثلج العاصف قبل أن ينقض.", 303),
        CardDefinition("bst_04", "خنزير الحديد", "مدكّ الأنياب", CardCategory.BEAST, CardRarity.COMMON, Element.NATURE, 2, 10, 24, AbilityType.SHIELD_WALL, 6, "ينفض السهام عن جلده كقطرات مطر الصيف.", 304),
        CardDefinition("bst_05", "أفعى السم", "ملتفّة الأيكة", CardCategory.BEAST, CardRarity.UNCOMMON, Element.NATURE, 2, 14, 20, AbilityType.POISON_FANG, 5, "التفاف صامت ولدغة مفاجئة وحمّى طويلة.", 305),
        CardDefinition("bst_06", "فهد الغسق", "صياد القمر", CardCategory.BEAST, CardRarity.UNCOMMON, Element.SHADOW, 2, 16, 19, AbilityType.CRIT_EDGE, 28, "تتوهج عيناه بنفسجياً قبل القفزة القاتلة.", 306),
        CardDefinition("bst_07", "أيل قرون الشمس", "حارس المرج", CardCategory.BEAST, CardRarity.UNCOMMON, Element.LIGHT, 2, 11, 28, AbilityType.HEAL_PULSE, 9, "تشع قرونه الذهبية نوراً لطيفاً يداوي الجراح.", 307),
        CardDefinition("bst_08", "غريفين الرعد", "ملك العواصف", CardCategory.BEAST, CardRarity.RARE, Element.ARCANE, 3, 22, 32, AbilityType.STRIKE, 11, "يهبط من غيوم العاصفة بمخالب تصم الآذان.", 308),
        CardDefinition("bst_09", "دب عضة الصقيع", "عملاق التندرا", CardCategory.BEAST, CardRarity.RARE, Element.ICE, 3, 19, 40, AbilityType.FROST_STUN, 9, "ضربة واحدة من كفه تحطم الأعمدة الحجرية.", 309),
        CardDefinition("bst_10", "مانتيكور الحريق", "مخرّب الكثبان", CardCategory.BEAST, CardRarity.RARE, Element.FIRE, 3, 24, 30, AbilityType.POISON_FANG, 6, "يجمع بين أنفاس اللهب وذيل مشبع بالسموم.", 310),
        CardDefinition("bst_11", "فنرير الرهيب", "ناب الشتاء", CardCategory.BEAST, CardRarity.EPIC, Element.ICE, 4, 29, 45, AbilityType.VOID_EXECUTE, 14, "تقول الأساطير إنه سيبتلع آخر فانوس في العالم.", 311),
        CardDefinition("bst_12", "أسد الشمس النيمي", "المفترس المذهّب", CardCategory.BEAST, CardRarity.EPIC, Element.LIGHT, 4, 27, 48, AbilityType.WAR_CRY, 7, "زئير ساطع يكفي لتشتيت جيوش الظلال.", 312),
        CardDefinition("bst_13", "هيدرا الأعماق", "رعب الأنياب التسعة", CardCategory.BEAST, CardRarity.EPIC, Element.NATURE, 4, 25, 54, AbilityType.HEAL_PULSE, 16, "اقطع رأساً واحداً فينبت رأسان أشد جوعاً.", 313),
        CardDefinition("bst_14", "وحش الليفياثان", "محطم الخنادق", CardCategory.BEAST, CardRarity.LEGENDARY, Element.ICE, 5, 36, 66, AbilityType.CLEAVE, 19, "صعوده من الخنادق الغارقة يطلق جدراناً من الأمواج.", 314),
        CardDefinition("bst_15", "عنقاء سولاريس", "الريش الخالد", CardCategory.BEAST, CardRarity.MYTHIC, Element.FIRE, 4, 42, 58, AbilityType.HEAL_PULSE, 26, "تُبعث بذهب ساطع كلما برد الرماد.", 315),
        CardDefinition("bst_16", "أفعى إيغدراسيل", "التفاف العالم", CardCategory.BEAST, CardRarity.ANCIENT, Element.NATURE, 5, 50, 88, AbilityType.POISON_FANG, 16, "تلتف حول الجذور التي تربط جميع العوالم.", 316),

        // === السحرة (16) ===
        CardDefinition("mge_01", "بيب رامي الشرر", "متدرب النار", CardCategory.MAGE, CardRarity.COMMON, Element.FIRE, 1, 10, 11, AbilityType.BURN_AURA, 3, "لا يزال يتعلم السيطرة، ونادراً ما يخطئ رداءً جافاً.", 401),
        CardDefinition("mge_02", "لينا حكيمة الندى", "معالجة القرى", CardCategory.MAGE, CardRarity.COMMON, Element.NATURE, 2, 7, 19, AbilityType.HEAL_PULSE, 8, "تحضر جرعات الشفاء وسط وابل السهام.", 402),
        CardDefinition("mge_03", "تورين ناسخ الرون", "تلميذ الأختام", CardCategory.MAGE, CardRarity.COMMON, Element.ARCANE, 1, 9, 12, AbilityType.ENERGY_SURGE, 1, "يكتب رموز طاقة سريعة لتسريع التعاويذ.", 403),
        CardDefinition("mge_04", "ميري ناسجة الجليد", "عالمة الصقيع", CardCategory.MAGE, CardRarity.COMMON, Element.ICE, 2, 10, 17, AbilityType.FROST_STUN, 5, "تجعل خطوات الأعداء زجاجاً هشاً من البرد.", 404),
        CardDefinition("mge_05", "سايرا منادية النجوم", "ناسجة الفلك", CardCategory.MAGE, CardRarity.UNCOMMON, Element.ARCANE, 2, 15, 20, AbilityType.COMBO_BLADE, 9, "كل تعويذة متصلة تضاعف نور النجوم المتساقط.", 405),
        CardDefinition("mge_06", "داريوس لومينا", "كاهن الفجر", CardCategory.MAGE, CardRarity.UNCOMMON, Element.LIGHT, 2, 12, 26, AbilityType.SHIELD_WALL, 10, "يحيط الأبطال بهالات ذهبية مرنّمة.", 406),
        CardDefinition("mge_07", "هيكسا المستنقع", "ساحرة الغسق", CardCategory.MAGE, CardRarity.UNCOMMON, Element.SHADOW, 2, 14, 21, AbilityType.POISON_FANG, 6, "تحبس ضباب القمر وجذور اللعنات في قوارير.", 407),
        CardDefinition("mge_08", "إغنيس المؤرشف", "سيد مخطوطات الجمر", CardCategory.MAGE, CardRarity.RARE, Element.FIRE, 3, 22, 28, AbilityType.CLEAVE, 11, "يفتح لفائف تحتوي على شموس مصغّرة.", 408),
        CardDefinition("mge_09", "سيلين رائية القمر", "عرافة المد والجزر", CardCategory.MAGE, CardRarity.RARE, Element.ICE, 3, 19, 32, AbilityType.HEAL_PULSE, 13, "تتنبأ بالضربة قبل أن يهوي الفولاذ بثلاث نبضات.", 409),
        CardDefinition("mge_10", "مالريك ناسخ الفراغ", "مشعوذ الصدع", CardCategory.MAGE, CardRarity.RARE, Element.SHADOW, 3, 24, 27, AbilityType.LIFESTEAL, 32, "يخطّ التعاويذ بحبر من ضوء النجوم المنكسف.", 410),
        CardDefinition("mge_11", "فايليس تاج السحر", "كبير السحرة", CardCategory.MAGE, CardRarity.EPIC, Element.ARCANE, 4, 30, 40, AbilityType.ENERGY_SURGE, 2, "يثني خطوط الطاقة السحرية كشرائط الحرير.", 411),
        CardDefinition("mge_12", "إلوين الخضراء", "كبيرة الكاهنات", CardCategory.MAGE, CardRarity.EPIC, Element.NATURE, 4, 24, 48, AbilityType.HEAL_PULSE, 19, "تهمس فتزهر إمبراطوريات من الغابات العتيقة.", 412),
        CardDefinition("mge_13", "سوليس الكاهن الأعظم", "حكم الإشراق", CardCategory.MAGE, CardRarity.EPIC, Element.LIGHT, 4, 27, 44, AbilityType.WARD_BREAK, 16, "يمحو حواجز الظلام بعدالة الفجر النقية.", 413),
        CardDefinition("mge_14", "كبير السحرة زيفيروس", "حارس الرموز", CardCategory.MAGE, CardRarity.LEGENDARY, Element.ARCANE, 4, 36, 52, AbilityType.CATACLYSM, 20, "ألّف المخطوطة المحرّمة للأختام السبعة.", 414),
        CardDefinition("mge_15", "مورغانا برج الليل", "إمبراطورة اللعنات", CardCategory.MAGE, CardRarity.MYTHIC, Element.SHADOW, 5, 46, 62, AbilityType.LIFESTEAL, 45, "تحوّل قوة أعدائها إلى وقود قرمزي.", 415),
        CardDefinition("mge_16", "عراف الزمن كرونوس", "مهندس الوقت", CardCategory.MAGE, CardRarity.ANCIENT, Element.ARCANE, 5, 51, 78, AbilityType.CATACLYSM, 32, "يقرأ كل نهاية ممكنة قبل أن تبدأ المعركة.", 416),

        // === القتلة (16) ===
        CardDefinition("asn_01", "نيكس السكين", "شبح الأزقة", CardCategory.ASSASSIN, CardRarity.COMMON, Element.SHADOW, 1, 11, 10, AbilityType.CRIT_EDGE, 22, "أيدٍ سريعة وخطوات أهدأ وفولاذ أحدّ.", 501),
        CardDefinition("asn_02", "كيرا الشرارة", "محتالة الجمر", CardCategory.ASSASSIN, CardRarity.COMMON, Element.FIRE, 1, 10, 11, AbilityType.COMBO_BLADE, 6, "تختفي خلف قنابل الدخان المشبعة بالزيت.", 502),
        CardDefinition("asn_03", "ريكو السرخس", "صياد السهام", CardCategory.ASSASSIN, CardRarity.COMMON, Element.NATURE, 1, 9, 12, AbilityType.POISON_FANG, 4, "يطلق إبر شوك صامتة من أعلى الأشجار.", 503),
        CardDefinition("asn_04", "فيكس الشظية", "نصل الزجاج", CardCategory.ASSASSIN, CardRarity.COMMON, Element.ICE, 2, 14, 14, AbilityType.STRIKE, 6, "يترك شظايا جليد هشة فوق تيجان النبلاء.", 504),
        CardDefinition("asn_05", "سابيل الناب التوأم", "نصل الليل", CardCategory.ASSASSIN, CardRarity.UNCOMMON, Element.SHADOW, 2, 17, 17, AbilityType.COMBO_BLADE, 9, "لا تضرب مرة واحدة حين تضمن المرتين الصمت.", 505),
        CardDefinition("asn_06", "جيت السراب", "راقص الرمال", CardCategory.ASSASSIN, CardRarity.UNCOMMON, Element.LIGHT, 2, 16, 18, AbilityType.WARD_BREAK, 8, "يعشي الحراس بمرايا برونزية مصقولة.", 506),
        CardDefinition("asn_07", "حجاب الجمر", "لوتس الرماد", CardCategory.ASSASSIN, CardRarity.UNCOMMON, Element.FIRE, 2, 18, 16, AbilityType.BURN_AURA, 5, "تترك أختام حبر محترق على العقود المنتهية.", 507),
        CardDefinition("asn_08", "زارا الهمسة", "ساعية الأطياف", CardCategory.ASSASSIN, CardRarity.RARE, Element.ARCANE, 2, 20, 22, AbilityType.ENERGY_SURGE, 1, "ترممش بين الظلال قبل أن يتحرك الدرع.", 508),
        CardDefinition("asn_09", "كورفين الشوكران", "سيد السموم", CardCategory.ASSASSIN, CardRarity.RARE, Element.NATURE, 3, 21, 27, AbilityType.POISON_FANG, 8, "اخترع سبعة سموم بلا ترياق معروف.", 509),
        CardDefinition("asn_10", "شيفا حجاب الصقيع", "الرقاقة الصامتة", CardCategory.ASSASSIN, CardRarity.RARE, Element.ICE, 3, 23, 26, AbilityType.FROST_STUN, 10, "توقف النبض برقة تساقط الثلج.", 510),
        CardDefinition("asn_11", "أومبرا الكاتم", "منفذ الحجاب", CardCategory.ASSASSIN, CardRarity.EPIC, Element.SHADOW, 3, 30, 32, AbilityType.VOID_EXECUTE, 16, "متخصص في إنهاء العمالقة الجرحى.", 511),
        CardDefinition("asn_12", "ليرا خطوة الفجر", "النصل المشع", CardCategory.ASSASSIN, CardRarity.EPIC, Element.LIGHT, 3, 28, 35, AbilityType.CRIT_EDGE, 38, "تتحرك أسرع من عبور ضوء الشمس للقاعة.", 512),
        CardDefinition("asn_13", "كورو حد الفراغ", "نهاب الصدوع", CardCategory.ASSASSIN, CardRarity.EPIC, Element.ARCANE, 4, 33, 36, AbilityType.LIFESTEAL, 35, "يشق نسيج الواقع ليضرب من الخلف.", 513),
        CardDefinition("asn_14", "إيفلين وردة الدم", "سيدة القرمز", CardCategory.ASSASSIN, CardRarity.LEGENDARY, Element.SHADOW, 4, 41, 44, AbilityType.CRIT_EDGE, 48, "كل بتلة تسقطها تعلّم سقوط وريث إمبراطورية.", 514),
        CardDefinition("asn_15", "شينوبي الكسوف", "أفق الصفر", CardCategory.ASSASSIN, CardRarity.MYTHIC, Element.ARCANE, 4, 49, 52, AbilityType.COMBO_BLADE, 22, "يعيش حصراً بين نبضة قلب وأخرى.", 515),
        CardDefinition("asn_16", "عزرائيل خطوة الظل", "ملك المحو", CardCategory.ASSASSIN, CardRarity.ANCIENT, Element.SHADOW, 5, 58, 68, AbilityType.VOID_EXECUTE, 30, "حتى الآلهة تلتفت خلفها عند حلول الغسق.", 516),
    )

    val allCards: List<CardDefinition> by lazy { partOne + CardCatalogHighTier.partTwo }

    private val byId: Map<String, CardDefinition> by lazy { allCards.associateBy { it.id } }

    fun getById(id: String): CardDefinition? = byId[id]

    fun byRarity(rarity: CardRarity): List<CardDefinition> = allCards.filter { it.rarity == rarity }

    fun starterDeckIds(): List<String> = listOf(
        "war_01", "war_02", "war_05", "drg_01", "bst_01",
        "mge_02", "mge_03", "asn_01", "grd_01", "hro_01",
    )

    fun starterCollectionIds(): List<String> = starterDeckIds() + listOf(
        "war_03", "mge_01", "bst_02", "elm_01", "shd_01", "drg_02",
    )
}
