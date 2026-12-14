package com.example.data.repository

internal val mainOpeningsCatalog: List<TrainingOpening> = listOf(
    // ════════════════════════════════════════
    // افتتاحيات e4 المفتوحة (E4_OPEN)
    // ════════════════════════════════════════
    TrainingOpening(
        id = "italian_game",
        eco = "C50",
        arabicName = "الافتتاح الإيطالي (Giuoco Piano)",
        englishName = "Italian Game",
        userSideWhite = true,
        category = OpeningCategory.E4_OPEN,
        description = "افتتاح كلاسيكي يركز على السيطرة على المركز وتطوير الفيل لمهاجمة نقطة f7 الضعيفة.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "السيطرة على المركز وفتح الطريق للوزير والفيل."),
            OpeningStep("e7e5", "e5", "يرد الأسود بالمثل لاحتلال المركز."),
            OpeningStep("g1f3", "Nf3", "نشر الحصان والهجوم المباشر على بيدق e5."),
            OpeningStep("b8c6", "Nc6", "يدافع الأسود عن البيدق بنشر حصانه."),
            OpeningStep("f1c4", "Bc4", "نشر الفيل على الوتر النشط نحو مربع f7 الحساس."),
            OpeningStep("f8c5", "Bc5", "ينشر الأسود فيله المقابل تحضيرًا للتبييت."),
            OpeningStep("c2c3", "c3", "التمهيد لدفع d4 وبناء مركز قوي من البيادق.")
        )
    ),
    TrainingOpening(
        id = "italian_two_knights",
        eco = "C55",
        arabicName = "الدفاع ذو الحصانين",
        englishName = "Two Knights Defense",
        userSideWhite = false,
        category = OpeningCategory.E4_OPEN,
        description = "رد ديناميكي للأسود ضد الإيطالي يضغط مباشرة على بيدق e4 قبل تحضير التبييت.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك المركزي."),
            OpeningStep("e7e5", "e5", "مقابلة المركز."),
            OpeningStep("g1f3", "Nf3", "تهديد بيدق e5."),
            OpeningStep("b8c6", "Nc6", "حماية البيدق."),
            OpeningStep("f1c4", "Bc4", "توجيه الفيل نحو نقطة f7."),
            OpeningStep("g8f6", "Nf6", "نشر الحصان الثاني ومهاجمة بيدق e4 غير المحمي فورًا."),
            OpeningStep("d2d3", "d3", "حماية هادئة لبيدق e4 من الأبيض."),
            OpeningStep("f8c5", "Bc5", "انتشار نشط للفيل نحو المركز وجناح الملك.")
        )
    ),
    TrainingOpening(
        id = "fried_liver_attack",
        eco = "C57",
        arabicName = "هجوم الكبد المقلي (Fried Liver)",
        englishName = "Fried Liver Attack",
        userSideWhite = true,
        category = OpeningCategory.E4_OPEN,
        description = "هجوم شرس ضد الدفاع ذي الحصانين بالتضحية بحصان على مربع f7 لسحب الملك الأسود للوسط.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "السيطرة على المركز."),
            OpeningStep("e7e5", "e5", "رد الأسود الكلاسيكي."),
            OpeningStep("g1f3", "Nf3", "تطوير الحصان."),
            OpeningStep("b8c6", "Nc6", "حماية e5."),
            OpeningStep("f1c4", "Bc4", "تهديد نقطة f7."),
            OpeningStep("g8f6", "Nf6", "الدفاع ذو الحصانين."),
            OpeningStep("f3g5", "Ng5", "مهاجمة f7 بقطعتين وإجبار الأسود على الدفاع."),
            OpeningStep("d7d5", "d5", "محاولة الأسود إغلاق الوتر."),
            OpeningStep("e4d5", "exd5", "الأخذ في d5 لفتح خطوط الهجوم."),
            OpeningStep("f6d5", "Nxd5", "استعادة بالحصان وهو خطأ يتيح التضحية الشهيرة."),
            OpeningStep("g5f7", "Nxf7", "تضحية الكبد المقلي! شوكة للوزير والرخ وسحب الملك للخارج.")
        )
    ),
    TrainingOpening(
        id = "ruy_lopez",
        eco = "C60",
        arabicName = "الافتتاح الإسباني (روي لوبيز)",
        englishName = "Ruy Lopez",
        userSideWhite = true,
        category = OpeningCategory.E4_OPEN,
        description = "من أعرق افتتاحيات الأساتذة، يضغط على الحصان المدافع عن المركز منذ النقلة الثالثة.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "احتلال المركز وفتح مجال للقطع."),
            OpeningStep("e7e5", "e5", "مقابلة المركز بالبيدق."),
            OpeningStep("g1f3", "Nf3", "تهديد بيدق e5 ونشر الحصان نحو المركز."),
            OpeningStep("b8c6", "Nc6", "حماية البيدق المركزي."),
            OpeningStep("f1b5", "Bb5", "الضغط غير المباشر على e5 عبر تهديد الحصان المدافع عنه."),
            OpeningStep("a7a6", "a6", "سؤال الفيل وإبعاده عن الوتر."),
            OpeningStep("b5a4", "Ba4", "الحفاظ على الضغط على القطر دون التنازل عن الفيل.")
        )
    ),
    TrainingOpening(
        id = "ruy_lopez_berlin",
        eco = "C65",
        arabicName = "دفاع برلين في روي لوبيز",
        englishName = "Ruy Lopez: Berlin Defense",
        userSideWhite = false,
        category = OpeningCategory.E4_OPEN,
        description = "أصلب دفاع في البطولات العالمية، يؤدي إلى نهاية لعب متوازنة ومتينة للأسود.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "الافتتاح ببيدق الملك."),
            OpeningStep("e7e5", "e5", "الرد المتوازن."),
            OpeningStep("g1f3", "Nf3", "مهاجمة e5."),
            OpeningStep("b8c6", "Nc6", "حماية e5."),
            OpeningStep("f1b5", "Bb5", "الافتتاح الإسباني."),
            OpeningStep("g8f6", "Nf6", "دفاع برلين: مهاجمة بيدق e4 مباشرة دون لعب a6."),
            OpeningStep("e1g1", "O-O", "يبيت الأبيض سريعًا."),
            OpeningStep("f6e4", "Nxe4", "التقاط البيدق المركزي وفتح العمود e.")
        )
    ),
    TrainingOpening(
        id = "scotch_game",
        eco = "C45",
        arabicName = "الافتتاح الاسكتلندي",
        englishName = "Scotch Game",
        userSideWhite = true,
        category = OpeningCategory.E4_OPEN,
        description = "افتتاح مباشر يفتح المركز مبكرًا بنقلة d4 لمنح القطع البيضاء حرية حركة واسعة.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "السيطرة على المركز."),
            OpeningStep("e7e5", "e5", "المقابلة المركزية."),
            OpeningStep("g1f3", "Nf3", "نشر الحصان."),
            OpeningStep("b8c6", "Nc6", "حماية e5."),
            OpeningStep("d2d4", "d4", "الضرب المباشر في المركز دون إبطاء."),
            OpeningStep("e5d4", "exd4", "الأخذ شبه الإجباري."),
            OpeningStep("f3d4", "Nxd4", "استعادة المركز والسيطرة على مساحات واسعة.")
        )
    ),
    TrainingOpening(
        id = "vienna_game",
        eco = "C25",
        arabicName = "افتتاح فيينا",
        englishName = "Vienna Game",
        userSideWhite = true,
        category = OpeningCategory.E4_OPEN,
        description = "افتتاح مرن يحمي e4 بالحصان Nc3 مع إبقاء خيار دفع f4 للهجوم على جناح الملك.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "احتلال المركز."),
            OpeningStep("e7e5", "e5", "الرد الكلاسيكي."),
            OpeningStep("b1c3", "Nc3", "افتتاح فيينا: حماية e4 ومراقبة d5."),
            OpeningStep("g8f6", "Nf6", "أقوى ردود الأسود بالضغط على e4."),
            OpeningStep("f1c4", "Bc4", "انتشار نشط للفيل مع الاستعداد لدفع f4 أو d3.")
        )
    ),
    TrainingOpening(
        id = "petrov_defense",
        eco = "C42",
        arabicName = "دفاع بتروف (الدفاع الروسي)",
        englishName = "Petrov's Defense",
        userSideWhite = false,
        category = OpeningCategory.E4_OPEN,
        description = "دفاع متماثل وصلب يرد فيه الأسود بهجوم مضاد على بيدق e4 بدل الدفاع السلبي.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "افتتاح الأبيض."),
            OpeningStep("e7e5", "e5", "المقابلة."),
            OpeningStep("g1f3", "Nf3", "مهاجمة e5."),
            OpeningStep("g8f6", "Nf6", "دفاع بتروف: هجوم مضاد فوري على بيدق e4."),
            OpeningStep("f3e5", "Nxe5", "أخذ بيدق e5."),
            OpeningStep("d7d6", "d6", "إبعاد الحصان أولًا قبل استعادة البيدق."),
            OpeningStep("e5f3", "Nf3", "تراجع الحصان."),
            OpeningStep("f6e4", "Nxe4", "استعادة البيدق مع توازن ممتاز.")
        )
    ),
    TrainingOpening(
        id = "philidor_defense",
        eco = "C41",
        arabicName = "دفاع فيليدور",
        englishName = "Philidor Defense",
        userSideWhite = false,
        category = OpeningCategory.E4_OPEN,
        description = "دفاع عريق يدعم بيدق e5 ببيدق d6 لبناء هيكل متماسك خالٍ من الثغرات.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "افتتاح الأبيض."),
            OpeningStep("e7e5", "e5", "المقابلة."),
            OpeningStep("g1f3", "Nf3", "تهديد e5."),
            OpeningStep("d7d6", "d6", "تدعيم e5 ببيدق d6 وفتح طريق فيل الملكة."),
            OpeningStep("d2d4", "d4", "توسيع المركز الأبيض."),
            OpeningStep("g8f6", "Nf6", "الضغط على بيدق e4 وإكمال الانتشار.")
        )
    ),
    TrainingOpening(
        id = "four_knights_game",
        eco = "C47",
        arabicName = "افتتاح الفرسان الأربعة",
        englishName = "Four Knights Game",
        userSideWhite = true,
        category = OpeningCategory.E4_OPEN,
        description = "تطوير كلاسيكي متماثل للفرسان الأربعة نحو المركز بأسلوب آمن ومنظم.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "احتلال المركز."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("g1f3", "Nf3", "نشر حصان الملك."),
            OpeningStep("b8c6", "Nc6", "حماية e5."),
            OpeningStep("b1c3", "Nc3", "نشر حصان الوزير."),
            OpeningStep("g8f6", "Nf6", "إكمال انتشار الفرسان الأربعة."),
            OpeningStep("f1b5", "Bb5", "التفريع الإسباني للفرسان الأربعة.")
        )
    ),
    TrainingOpening(
        id = "bishops_opening",
        eco = "C23",
        arabicName = "افتتاح الفيل",
        englishName = "Bishop's Opening",
        userSideWhite = true,
        category = OpeningCategory.E4_OPEN,
        description = "إخراج الفيل في النقلة الثانية نحو f7 قبل الحصان للحفاظ على مرونة دفع f4 أو c3.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "السيطرة على المركز."),
            OpeningStep("e7e5", "e5", "الرد بالمثل."),
            OpeningStep("f1c4", "Bc4", "افتتاح الفيل والضغط المبكر على نقطة f7."),
            OpeningStep("g8f6", "Nf6", "الرد الأفضل بمهاجمة e4."),
            OpeningStep("d2d3", "d3", "تدعيم e4 بهدوء.")
        )
    ),
    TrainingOpening(
        id = "ponziani_opening",
        eco = "C44",
        arabicName = "افتتاح بونزياني",
        englishName = "Ponziani Opening",
        userSideWhite = true,
        category = OpeningCategory.E4_OPEN,
        description = "مباغتة تكتيكية باللعب c3 تمهيدًا لبناء مركز قوي ببيدقي d4 و e4.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "احتلال المركز."),
            OpeningStep("e7e5", "e5", "الرد الكلاسيكي."),
            OpeningStep("g1f3", "Nf3", "مهاجمة e5."),
            OpeningStep("b8c6", "Nc6", "حماية e5."),
            OpeningStep("c2c3", "c3", "افتتاح بونزياني للتحضير الفوري لنقلة d4."),
            OpeningStep("g8f6", "Nf6", "الهجوم المضاد على e4."),
            OpeningStep("d2d4", "d4", "فتح المركز والضغط القوي.")
        )
    ),

    // ════════════════════════════════════════
    // الدفاعات ضد e4 (SEMI_OPEN)
    // ════════════════════════════════════════
    TrainingOpening(
        id = "sicilian_defense",
        eco = "B20",
        arabicName = "الدفاع الصقلي (الرئيسي)",
        englishName = "Sicilian Defense",
        userSideWhite = false,
        category = OpeningCategory.SEMI_OPEN,
        description = "الدفاع الأكثر ديناميكية للأسود ضد e4، يخلق لعبًا غير متماثل وفرصًا هجومية على جناح الوزير.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "يبدأ الأبيض بالبيدق الملكي."),
            OpeningStep("c7c5", "c5", "قتال على مربع d4 ومنع الأبيض من السيطرة الهادئة على المركز."),
            OpeningStep("g1f3", "Nf3", "تحضير الأبيض للعب d4."),
            OpeningStep("d7d6", "d6", "حماية مربع e5 وتجهيز نشر الفيل واللعب المركزي."),
            OpeningStep("d2d4", "d4", "فتح المركز من قبل الأبيض."),
            OpeningStep("c5d4", "cxd4", "مبادلة بيدق الجناح ببيدق مركزي أبيض لكسب تفوق في الوسط."),
            OpeningStep("f3d4", "Nxd4", "استعادة الأبيض بالحصان."),
            OpeningStep("g8f6", "Nf6", "نشر الحصان ومهاجمة بيدق e4 غير المحمي.")
        )
    ),
    TrainingOpening(
        id = "sicilian_najdorf",
        eco = "B90",
        arabicName = "الصقلي: تفريع ناجدورف",
        englishName = "Sicilian Najdorf",
        userSideWhite = false,
        category = OpeningCategory.SEMI_OPEN,
        description = "ملك الدفاعات الحادة في الشطرنج، يمنع Rb5/Bb5 بالنقلة a6 ويحضر e5 و b5.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "الافتتاح ببيدق الملك."),
            OpeningStep("c7c5", "c5", "الدفاع الصقلي."),
            OpeningStep("g1f3", "Nf3", "تطوير حصان الملك."),
            OpeningStep("d7d6", "d6", "السيطرة على e5."),
            OpeningStep("d2d4", "d4", "فتح الصقلي."),
            OpeningStep("c5d4", "cxd4", "الأخذ في d4."),
            OpeningStep("f3d4", "Nxd4", "الاستعادة بالحصان."),
            OpeningStep("g8f6", "Nf6", "مهاجمة e4."),
            OpeningStep("b1c3", "Nc3", "حماية e4."),
            OpeningStep("a7a6", "a6", "نقلة ناجدورف الشهيرة لمنع Bb5 والتحضير للتمدد على جناح الوزير.")
        )
    ),
    TrainingOpening(
        id = "sicilian_dragon",
        eco = "B70",
        arabicName = "الصقلي: تفريع التنين",
        englishName = "Sicilian Dragon",
        userSideWhite = false,
        category = OpeningCategory.SEMI_OPEN,
        description = "نشر فيل الأسود على القطر الطويل g7 ليشن هجومًا ناريًا على جناح الوزير الأبيض.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("c7c5", "c5", "الدفاع الصقلي."),
            OpeningStep("g1f3", "Nf3", "تطوير الحصان."),
            OpeningStep("d7d6", "d6", "حماية e5."),
            OpeningStep("d2d4", "d4", "فتح المركز."),
            OpeningStep("c5d4", "cxd4", "مبادلة البيادق."),
            OpeningStep("f3d4", "Nxd4", "استعادة بالحصان."),
            OpeningStep("g8f6", "Nf6", "مهاجمة e4."),
            OpeningStep("b1c3", "Nc3", "حماية e4."),
            OpeningStep("g7g6", "g6", "تجهيز الفيل التنيني على الوتر الطويل h8-a1.")
        )
    ),
    TrainingOpening(
        id = "sicilian_alapin",
        eco = "B22",
        arabicName = "الصقلي: تفريع ألابين",
        englishName = "Sicilian Alapin",
        userSideWhite = true,
        category = OpeningCategory.SEMI_OPEN,
        description = "سلاح عملي للأبيض ضد الصقلي ببناء مركز مثالي ببيدقي d4 و e4 عبر نقلة c3.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("c7c5", "c5", "الدفاع الصقلي."),
            OpeningStep("c2c3", "c3", "ألابين: التحضير لدفع d4 والحفاظ على بيدق مركزي."),
            OpeningStep("g8f6", "Nf6", "مهاجمة e4 فورًا."),
            OpeningStep("e4e5", "e5", "دفع البيدق وطرد الحصان."),
            OpeningStep("f6d5", "Nd5", "تراجع الحصان إلى المركز."),
            OpeningStep("d2d4", "d4", "بسط السيطرة البيضاء على المركز.")
        )
    ),
    TrainingOpening(
        id = "sicilian_closed",
        eco = "B23",
        arabicName = "الصقلي المغلق",
        englishName = "Closed Sicilian",
        userSideWhite = true,
        category = OpeningCategory.SEMI_OPEN,
        description = "نهج استراتيجي هادئ يتفادى التعقيدات النظرية في الصقلي المفتوح ويجهز لهجوم على جناح الملك.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("c7c5", "c5", "الدفاع الصقلي."),
            OpeningStep("b1c3", "Nc3", "حماية e4 والتحكم بمربع d5."),
            OpeningStep("b8c6", "Nc6", "السيطرة على d4."),
            OpeningStep("g2g3", "g3", "تجهيز فيانكيتو الفيل على القطر الطويل.")
        )
    ),
    TrainingOpening(
        id = "sicilian_sveshnikov",
        eco = "B33",
        arabicName = "الصقلي: سفيشنيكوف",
        englishName = "Sicilian Sveshnikov",
        userSideWhite = false,
        category = OpeningCategory.SEMI_OPEN,
        description = "تفريع جريء يقبل بضعف مربع d5 مقابل نشاط هائل للقطع وهجوم على جناح الملك.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("c7c5", "c5", "الدفاع الصقلي."),
            OpeningStep("g1f3", "Nf3", "نشر الحصان."),
            OpeningStep("b8c6", "Nc6", "الضغط على d4."),
            OpeningStep("d2d4", "d4", "فتح المركز."),
            OpeningStep("c5d4", "cxd4", "التقاط البيدق."),
            OpeningStep("f3d4", "Nxd4", "الاستعادة."),
            OpeningStep("g8f6", "Nf6", "مهاجمة e4."),
            OpeningStep("b1c3", "Nc3", "حماية e4."),
            OpeningStep("e7e5", "e5", "دفعة سفيشنيكوف الجريئة لطرد الحصان من المركز.")
        )
    ),
    TrainingOpening(
        id = "french_defense",
        eco = "C00",
        arabicName = "الدفاع الفرنسي (الرئيسي)",
        englishName = "French Defense",
        userSideWhite = false,
        category = OpeningCategory.SEMI_OPEN,
        description = "دفاع صلب للأسود يهدف إلى تحدي مركز الأبيض فورًا بنقلة d5 ثم تقويضه بنقلة c5.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "افتتاح الأبيض المعتاد."),
            OpeningStep("e7e6", "e6", "التمهيد لدفع d5 في النقلة التالية مع حماية صلبة."),
            OpeningStep("d2d4", "d4", "يبني الأبيض مركزًا مزدوجًا بالبيادق."),
            OpeningStep("d7d5", "d5", "مهاجمة بيدق e4 مباشرة وإجبار الأبيض على اتخاذ قرار.")
        )
    ),
    TrainingOpening(
        id = "french_advance",
        eco = "C02",
        arabicName = "الفرنسي: تفريع التقدم",
        englishName = "French Defense: Advance Variation",
        userSideWhite = true,
        category = OpeningCategory.SEMI_OPEN,
        description = "إغلاق المركز بنقلة e5 لكسب مساحة في جناح الملك بينما يهاجم الأسود قاعدة السلسلة d4.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e6", "e6", "الدفاع الفرنسي."),
            OpeningStep("d2d4", "d4", "المشاركة في المركز."),
            OpeningStep("d7d5", "d5", "مهاجمة e4."),
            OpeningStep("e4e5", "e5", "تفريع التقدم: كسب مساحة وتقييد حصان f6."),
            OpeningStep("c7c5", "c5", "ضرب قاعدة سلسلة البيادق البيضاء فورًا."),
            OpeningStep("c2c3", "c3", "تدعيم d4 بالحفاظ على السلسلة.")
        )
    ),
    TrainingOpening(
        id = "french_winawer",
        eco = "C15",
        arabicName = "الفرنسي: تفريع فيناوير",
        englishName = "French Winawer",
        userSideWhite = false,
        category = OpeningCategory.SEMI_OPEN,
        description = "أكثر تفريعات الفرنسي تعقيدًا وإثارة، يربط الحصان في c3 بالفيل لتحطيم هيكل الأبيض.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e6", "e6", "الدفاع الفرنسي."),
            OpeningStep("d2d4", "d4", "المركز."),
            OpeningStep("d7d5", "d5", "ضرب المركز."),
            OpeningStep("b1c3", "Nc3", "حماية e4."),
            OpeningStep("f8b4", "Bb4", "ربط الحصان والضغط المباشر على بيدق e4."),
            OpeningStep("e4e5", "e5", "تقدم الأبيض."),
            OpeningStep("c7c5", "c5", "تقويض مركز الأبيض.")
        )
    ),
    TrainingOpening(
        id = "caro_kann_classical",
        eco = "B18",
        arabicName = "دفاع كارو-كان الكلاسيكي",
        englishName = "Caro-Kann Defense",
        userSideWhite = false,
        category = OpeningCategory.SEMI_OPEN,
        description = "دفاع متين للغاية يشبه الفرنسي لكنه يبقي طريق فيل c8 مفتوحًا منذ البداية.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("c7c6", "c6", "كارو-كان: التحضير لدفع d5 مع دعمه ببيدق."),
            OpeningStep("d2d4", "d4", "السيطرة البيضاء على المركز."),
            OpeningStep("d7d5", "d5", "مهاجمة e4."),
            OpeningStep("b1c3", "Nc3", "حماية البيدق."),
            OpeningStep("d5e4", "dxe4", "فتح المركز."),
            OpeningStep("c3e4", "Nxe4", "الاستعادة بالحصان."),
            OpeningStep("c8f5", "Bf5", "إخراج الفيل الفاتح بنشاط قبل إغلاق سلسلته ببيدق e6.")
        )
    ),
    TrainingOpening(
        id = "caro_kann_advance",
        eco = "B12",
        arabicName = "كارو-كان: تفريع التقدم",
        englishName = "Caro-Kann Advance",
        userSideWhite = true,
        category = OpeningCategory.SEMI_OPEN,
        description = "تفريع حديث يوسع فيه الأبيض مساحته عبر e5 بينما ينشط الأسود فيله إلى f5.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("c7c6", "c6", "كارو-كان."),
            OpeningStep("d2d4", "d4", "المركز."),
            OpeningStep("d7d5", "d5", "ضرب المركز."),
            OpeningStep("e4e5", "e5", "تقدم البيدق لكسب مساحة."),
            OpeningStep("c8f5", "Bf5", "نشر الفيل خارج سلسلة البيادق."),
            OpeningStep("g1f3", "Nf3", "تطوير حصان الملك وتجهيز c4 أو Be2.")
        )
    ),
    TrainingOpening(
        id = "scandinavian_defense",
        eco = "B01",
        arabicName = "الدفاع الاسكندنافي",
        englishName = "Scandinavian Defense",
        userSideWhite = false,
        category = OpeningCategory.SEMI_OPEN,
        description = "تحدٍ مباشر لبيدق e4 منذ النقلة الأولى يتيح للأسود إخراج قطعه بسلاسة.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("d7d5", "d5", "الاسكندنافي: مهاجمة e4 مباشرة في النقلة الأولى."),
            OpeningStep("e4d5", "exd5", "أخذ البيدق."),
            OpeningStep("d8d5", "Qxd5", "استعادة بالوزير مع ضغط على الوسط."),
            OpeningStep("b1c3", "Nc3", "تطوير الحصان مع كسب نقلة على الوزير."),
            OpeningStep("d5a5", "Qa5", "مربع الوزير الآمن مع تثبيت الحصان لاحقًا.")
        )
    ),
    TrainingOpening(
        id = "pirc_defense",
        eco = "B07",
        arabicName = "دفاع بيرك",
        englishName = "Pirc Defense",
        userSideWhite = false,
        category = OpeningCategory.SEMI_OPEN,
        description = "دفاع هايبرمودرن يسمح للأبيض ببناء مركز بيادق ثم ينقض عليه من الأطراف.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("d7d6", "d6", "دفاع بيرك والسيطرة على e5."),
            OpeningStep("d2d4", "d4", "بناء مركز واسع."),
            OpeningStep("g8f6", "Nf6", "نشر الحصان والضغط على e4."),
            OpeningStep("b1c3", "Nc3", "حماية e4."),
            OpeningStep("g7g6", "g6", "فيانكيتو الفيل الأسود لاستهداف المركز من القطر الطويل.")
        )
    ),
    TrainingOpening(
        id = "alekhine_defense",
        eco = "B02",
        arabicName = "دفاع أليخين",
        englishName = "Alekhine's Defense",
        userSideWhite = false,
        category = OpeningCategory.SEMI_OPEN,
        description = "استدراج بيادق الأبيض للتقدم المفرط ثم تفكيكها بهجمات مضادة سريعة.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("g8f6", "Nf6", "دفاع أليخين: مهاجمة e4 وإغراء الأبيض بالتقدم."),
            OpeningStep("e4e5", "e5", "دفع البيدق لطرد الحصان."),
            OpeningStep("f6d5", "Nd5", "إعادة تمركز الحصان في الوسط."),
            OpeningStep("d2d4", "d4", "توسيع المركز الأبيض."),
            OpeningStep("d7d6", "d6", "البدء الفوري بتقويض بيدق e5 المتقدم.")
        )
    ),

    // ════════════════════════════════════════
    // افتتاحيات d4 والمغلقة (D4_CLOSED)
    // ════════════════════════════════════════
    TrainingOpening(
        id = "queens_gambit",
        eco = "D06",
        arabicName = "مناورة الملكة المرفوضة",
        englishName = "Queen's Gambit Declined",
        userSideWhite = true,
        category = OpeningCategory.D4_CLOSED,
        description = "افتتاح استراتيجي رفيع يضغط على مركز الأسود باستخدام بيدق c4.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "السيطرة على المركز وحماية المربعات الداكنة."),
            OpeningStep("d7d5", "d5", "يمنع الأسود الأبيض من التقدم بحرية في المركز."),
            OpeningStep("c2c4", "c4", "مناورة الملكة: تهديد بيدق d5 لتقويض المركز الأسود."),
            OpeningStep("e7e6", "e6", "الدفاع المرفوض: تدعيم d5 ببيدق e6."),
            OpeningStep("b1c3", "Nc3", "زيادة الضغط على d5 والتحكم بمربع e4."),
            OpeningStep("g8f6", "Nf6", "تطوير الحصان وحماية d5.")
        )
    ),
    TrainingOpening(
        id = "queens_gambit_accepted",
        eco = "D20",
        arabicName = "مناورة الملكة المقبولة",
        englishName = "Queen's Gambit Accepted",
        userSideWhite = true,
        category = OpeningCategory.D4_CLOSED,
        description = "يقبل الأسود البيدق مؤقتًا ليحرر قطعه، ويستعيد الأبيض البيدق مع تفوق في الانتشار.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("d7d5", "d5", "مقابلة المركز."),
            OpeningStep("c2c4", "c4", "عرض البيدق الجناحي."),
            OpeningStep("d5c4", "dxc4", "قبول المناورة مؤقتًا."),
            OpeningStep("g1f3", "Nf3", "نشر الحصان ومنع e5 من الأسود."),
            OpeningStep("g8f6", "Nf6", "تطوير حصان الملك."),
            OpeningStep("e2e3", "e3", "تأمين استعادة البيدق بالفيل الأبيض فورًا.")
        )
    ),
    TrainingOpening(
        id = "slav_defense",
        eco = "D10",
        arabicName = "الدفاع السلافي",
        englishName = "Slav Defense",
        userSideWhite = false,
        category = OpeningCategory.D4_CLOSED,
        description = "من أمتن الردود ضد مناورة الملكة؛ يحمي d5 ببيدق c6 دون إغلاق طريق فيل c8.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("d7d5", "d5", "السيطرة على المركز."),
            OpeningStep("c2c4", "c4", "مناورة الملكة."),
            OpeningStep("c7c6", "c6", "الدفاع السلافي: دعم d5 مع بقاء طريق الفيل مفتوحًا."),
            OpeningStep("g1f3", "Nf3", "نشر الحصان."),
            OpeningStep("g8f6", "Nf6", "الانتشار المتزن."),
            OpeningStep("b1c3", "Nc3", "الضغط على المركز."),
            OpeningStep("d5c4", "dxc4", "الانتقال إلى السلافي الرئيسي مع الحماية ببيدق b5.")
        )
    ),
    TrainingOpening(
        id = "semi_slav_defense",
        eco = "D43",
        arabicName = "الدفاع نصف السلافي",
        englishName = "Semi-Slav Defense",
        userSideWhite = false,
        category = OpeningCategory.D4_CLOSED,
        description = "مزيج ديناميكي بين السلافي والمرفوضة يمنح الأسود مثلثًا حديديًا وهجمات مضادة.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("d7d5", "d5", "المقابلة."),
            OpeningStep("c2c4", "c4", "مناورة الملكة."),
            OpeningStep("c7c6", "c6", "التمهيد السلافي."),
            OpeningStep("g1f3", "Nf3", "تطوير الحصان."),
            OpeningStep("g8f6", "Nf6", "تطوير حصان الملك."),
            OpeningStep("b1c3", "Nc3", "زيادة الضغط."),
            OpeningStep("e7e6", "e6", "إكمال مثلث البيادق الصلب (c6-d5-e6).")
        )
    ),
    TrainingOpening(
        id = "london_system",
        eco = "D02",
        arabicName = "نظام لندن",
        englishName = "London System",
        userSideWhite = true,
        category = OpeningCategory.D4_CLOSED,
        description = "نظام عملي ومنظم يسهل تعلّمه ويمنح الأبيض هيكلًا متينًا ضد أغلب ردود الأسود.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "البدء ببيدق الوزير."),
            OpeningStep("d7d5", "d5", "مقابلة في المركز."),
            OpeningStep("c1f4", "Bf4", "إخراج الفيل قبل إغلاق سلسلته ببيدق e3."),
            OpeningStep("g8f6", "Nf6", "نشر الحصان الأسود."),
            OpeningStep("e2e3", "e3", "بناء مثلث البيادق المتين وحماية d4."),
            OpeningStep("e7e6", "e6", "تحضير نشر الفيل الأسود."),
            OpeningStep("g1f3", "Nf3", "إكمال الانتشار والتحكم بمربع e5.")
        )
    ),
    TrainingOpening(
        id = "colle_system",
        eco = "D05",
        arabicName = "نظام كولي",
        englishName = "Colle System",
        userSideWhite = true,
        category = OpeningCategory.D4_CLOSED,
        description = "نظام متماسك يضع الفيل في d3 والبيادق في c3 و e3 تمهيدًا لاختراق e4.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "الافتتاح ببيدق الوزير."),
            OpeningStep("d7d5", "d5", "الرد الكلاسيكي."),
            OpeningStep("g1f3", "Nf3", "السيطرة على e5."),
            OpeningStep("g8f6", "Nf6", "نشر الحصان."),
            OpeningStep("e2e3", "e3", "تحضير فيل الملك."),
            OpeningStep("e7e6", "e6", "تأمين المركز."),
            OpeningStep("f1d3", "Bd3", "توجيه الفيل نحو جناح الملك والتحضير لدفعة e4.")
        )
    ),
    TrainingOpening(
        id = "catalan_opening",
        eco = "E00",
        arabicName = "الافتتاح الكاتالاني",
        englishName = "Catalan Opening",
        userSideWhite = true,
        category = OpeningCategory.D4_CLOSED,
        description = "سلاح البطولات الاستراتيجي: يدمج مناورة الملكة مع فيانكيتو الفيل على g2 للضغط على جناح الوزير.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("g8f6", "Nf6", "منع e4."),
            OpeningStep("c2c4", "c4", "الضغط على المربعات الداكنة."),
            OpeningStep("e7e6", "e6", "تجهيز d5 أو Bb4."),
            OpeningStep("g2g3", "g3", "التحضير الكاتالاني لوضع الفيل على الوتر الطويل h1-a8."),
            OpeningStep("d7d5", "d5", "تثبيت المركز الأسود."),
            OpeningStep("f1g2", "Bg2", "الفيل الكاتالاني المهيمن.")
        )
    ),
    TrainingOpening(
        id = "trompowsky_attack",
        eco = "A45",
        arabicName = "هجوم ترومبوفسكي",
        englishName = "Trompowsky Attack",
        userSideWhite = true,
        category = OpeningCategory.D4_CLOSED,
        description = "مباغتة مبكرة بعد Nf6 بتهديد إضعاف هيكل بيادق الأسود عبر Bxf6.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("g8f6", "Nf6", "الدفاع الهندي."),
            OpeningStep("c1g5", "Bg5", "هجوم ترومبوفسكي: تثبيت الحصان والضغط الفوري."),
            OpeningStep("e7e6", "e6", "حماية الحصان بالوزير وفتح طريق الفيل."),
            OpeningStep("e2e4", "e4", "كسب مساحة مركزية كبيرة.")
        )
    ),

    // ════════════════════════════════════════
    // الدفاعات الهندية والجانبية (INDIAN_FLANK)
    // ════════════════════════════════════════
    TrainingOpening(
        id = "kings_indian_defense",
        eco = "E60",
        arabicName = "الدفاع الهندي الملكي",
        englishName = "King's Indian Defense",
        userSideWhite = false,
        category = OpeningCategory.INDIAN_FLANK,
        description = "دفاع هجومي ديناميكي يسمح للأبيض بمركز كبير ثم يهاجم جناح الملك بشراسة عبر f5.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("g8f6", "Nf6", "منع e4."),
            OpeningStep("c2c4", "c4", "كسب مساحة في جناح الوزير."),
            OpeningStep("g7g6", "g6", "فيانكيتو الفيل الأسود."),
            OpeningStep("b1c3", "Nc3", "تعزيز السيطرة على e4."),
            OpeningStep("f8g7", "Bg7", "الفيل الساحر على الوتر الطويل."),
            OpeningStep("e2e4", "e4", "مركز الأبيض الكبير."),
            OpeningStep("d7d6", "d6", "منع e5 والتحضير لدفع e5 أو c5 لاحقًا.")
        )
    ),
    TrainingOpening(
        id = "nimzo_indian_defense",
        eco = "E20",
        arabicName = "دفاع نيمزو-هندي",
        englishName = "Nimzo-Indian Defense",
        userSideWhite = false,
        category = OpeningCategory.INDIAN_FLANK,
        description = "من أقوى الدفاعات في التاريخ؛ يسيطر على مربع e4 بربط الحصان وإحداث بيادق مضاعفة.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("g8f6", "Nf6", "تطوير الحصان."),
            OpeningStep("c2c4", "c4", "الهجوم على المربعات الوسطى."),
            OpeningStep("e7e6", "e6", "فتح طريق فيل الملك."),
            OpeningStep("b1c3", "Nc3", "نشر الحصان."),
            OpeningStep("f8b4", "Bb4", "النيمزو-هندي: ربط الحصان وإيقاف سيطرة الأبيض على e4.")
        )
    ),
    TrainingOpening(
        id = "queens_indian_defense",
        eco = "E12",
        arabicName = "الدفاع الهندي الوزيري",
        englishName = "Queen's Indian Defense",
        userSideWhite = false,
        category = OpeningCategory.INDIAN_FLANK,
        description = "دفاع متين ضد 3. Nf3 يسيطر على مربع e4 بنشر الفيل على القطر b7.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("g8f6", "Nf6", "نشر الحصان."),
            OpeningStep("c2c4", "c4", "التوسع في الوسط."),
            OpeningStep("e7e6", "e6", "المرونة المركزية."),
            OpeningStep("g1f3", "Nf3", "تجنب النيمزو-هندي."),
            OpeningStep("b7b6", "b6", "تجهيز الفيل في b7 للسيطرة على المربعات الفاتحة في المركز.")
        )
    ),
    TrainingOpening(
        id = "grunfeld_defense",
        eco = "D80",
        arabicName = "دفاع غرونفيلد",
        englishName = "Grünfeld Defense",
        userSideWhite = false,
        category = OpeningCategory.INDIAN_FLANK,
        description = "أسلوب عدواني يهاجم مركز الأبيض بالقطع بعد السماح له ببيدقين وسطيين.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("g8f6", "Nf6", "تطوير الحصان."),
            OpeningStep("c2c4", "c4", "توسيع المركز."),
            OpeningStep("g7g6", "g6", "تحضير الفيل."),
            OpeningStep("b1c3", "Nc3", "تطوير الحصان."),
            OpeningStep("d7d5", "d5", "غرونفيلد: تفكيك المركز الأبيض فورًا."),
            OpeningStep("c4d5", "cxd5", "الأخذ."),
            OpeningStep("f6d5", "Nxd5", "تبادل نشط يكشف فيل g7.")
        )
    ),
    TrainingOpening(
        id = "modern_benoni",
        eco = "A60",
        arabicName = "دفاع بينوني الحديث",
        englishName = "Modern Benoni",
        userSideWhite = false,
        category = OpeningCategory.INDIAN_FLANK,
        description = "هيكل غير متماثل يمنح الأسود أغلبية في جناح الوزير وهجومًا مضادًا حادًا.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("g8f6", "Nf6", "نشر الحصان."),
            OpeningStep("c2c4", "c4", "توسيع جناح الوزير."),
            OpeningStep("c7c5", "c5", "مناوشة فورية لمركز الأبيض."),
            OpeningStep("d4d5", "d5", "كسب مساحة أمامية."),
            OpeningStep("e7e6", "e6", "تقويض بيدق d5 المتقدم."),
            OpeningStep("b1c3", "Nc3", "الانتشار."),
            OpeningStep("e6d5", "exd5", "فتح عمود e للقطع السوداء.")
        )
    ),
    TrainingOpening(
        id = "dutch_leningrad",
        eco = "A87",
        arabicName = "الدفاع الهولندي (لينينغراد)",
        englishName = "Dutch Defense: Leningrad",
        userSideWhite = false,
        category = OpeningCategory.INDIAN_FLANK,
        description = "دفاع قتالي للأسود ضد d4 يسيطر على مربع e4 بنقلة f5 وفيل على g7.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("f7f5", "f5", "الهولندي: تحدي مربع e4 ومنح هجومًا غير متماثل."),
            OpeningStep("g2g3", "g3", "فيانكيتو لمواجهة فيل الأسود."),
            OpeningStep("g8f6", "Nf6", "تطوير الحصان."),
            OpeningStep("f1g2", "Bg2", "انتشار الفيل الأبيض."),
            OpeningStep("g7g6", "g6", "إكمال نظام لينينغراد.")
        )
    ),
    TrainingOpening(
        id = "english_opening",
        eco = "A10",
        arabicName = "الافتتاح الإنجليزي",
        englishName = "English Opening",
        userSideWhite = true,
        category = OpeningCategory.INDIAN_FLANK,
        description = "افتتاح جانبي مرن يبدأ ببيدق c4 للسيطرة على d5 والتحول لأنظمة متنوعة.",
        steps = listOf(
            OpeningStep("c2c4", "c4", "الافتتاح الإنجليزي: الضغط غير المباشر على مربع d5."),
            OpeningStep("e7e5", "e5", "صقلي معكوس للأسود."),
            OpeningStep("b1c3", "Nc3", "مضاعفة السيطرة على المربع المحوري d5."),
            OpeningStep("g8f6", "Nf6", "نشر الحصان."),
            OpeningStep("g2g3", "g3", "تحضير فيل الملك على القطر الطويل.")
        )
    ),
    TrainingOpening(
        id = "reti_opening",
        eco = "A04",
        arabicName = "افتتاح ريتي",
        englishName = "Réti Opening",
        userSideWhite = true,
        category = OpeningCategory.INDIAN_FLANK,
        description = "أسلوب هايبرمودرن كلاسيكي يتحكم بالوسط من بعيد بالحصان والفيل على g2.",
        steps = listOf(
            OpeningStep("g1f3", "Nf3", "تطوير حصان الملك دون الالتزام بالبيادق."),
            OpeningStep("d7d5", "d5", "احتلال الأسود للمركز."),
            OpeningStep("c2c4", "c4", "ضرب بيدق d5 على الطريقة الإنجليزية."),
            OpeningStep("e7e6", "e6", "دعم المركز."),
            OpeningStep("g2g3", "g3", "تحضير فيل g2 للضغط على القطر الطويل.")
        )
    ),
    TrainingOpening(
        id = "birds_opening",
        eco = "A02",
        arabicName = "افتتاح بيرد",
        englishName = "Bird's Opening",
        userSideWhite = true,
        category = OpeningCategory.INDIAN_FLANK,
        description = "هجوم جانبي جريء بنقلة 1. f4 لاحتلال مربع e5 وإرباك تحضيرات الخصم.",
        steps = listOf(
            OpeningStep("f2f4", "f4", "افتتاح بيرد: السيطرة على e5 منذ النقلة الأولى."),
            OpeningStep("d7d5", "d5", "رد الأسود المركزي القوي."),
            OpeningStep("g1f3", "Nf3", "تعزيز السيطرة على e5."),
            OpeningStep("g8f6", "Nf6", "تطوير الحصان."),
            OpeningStep("e2e3", "e3", "فتح مجال لفيل الملك.")
        )
    ),
    TrainingOpening(
        id = "larsens_opening",
        eco = "A01",
        arabicName = "افتتاح نيمزو-لارسن",
        englishName = "Nimzo-Larsen Attack",
        userSideWhite = true,
        category = OpeningCategory.INDIAN_FLANK,
        description = "افتتاح إبداعي يبدأ بنقلة 1. b3 لوضع الفيل على القطر القاتل a1-h8.",
        steps = listOf(
            OpeningStep("b2b3", "b3", "افتتاح لارسن: إعداد فيل القطر الطويل نحو جناح الملك."),
            OpeningStep("e7e5", "e5", "سيطرة الأسود على المركز."),
            OpeningStep("c1b2", "Bb2", "ضغط مباشر على بيدق e5."),
            OpeningStep("b8c6", "Nc6", "حماية البيدق."),
            OpeningStep("e2e3", "e3", "فتح المجال لبقية القطع بأسلوب مرن.")
        )
    )
)
