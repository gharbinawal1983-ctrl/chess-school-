package com.example.data.repository

data class CalculationDrill(
    val id: String,
    val titleArabic: String,
    val fen: String,
    val expectedLineUci: List<String>,
    val expectedLineSanArabic: String,
    val ideaArabic: String
)

data class MiddlegamePractice(
    val titleArabic: String,
    val fen: String,
    val solutionUci: String,
    val hintArabic: String
)

data class MiddlegameLesson(
    val id: String,
    val titleArabic: String,
    val conceptArabic: String,
    val summaryArabic: String,
    val keyAdviceArabic: String,
    val demoFen: String,
    val highlightArrowUci: String,
    val practicePositions: List<MiddlegamePractice>
)

data class PatternRecognitionItem(
    val id: String,
    val fen: String,
    val patternArabic: String, // "شوكة" / "ربط" / "سيخ" / "كش مكشوف" / "مات في نقلتين"
    val hintArabic: String
)

data class AchievementDef(
    val id: String,
    val titleArabic: String,
    val descriptionArabic: String,
    val iconKey: String
)

data class TeachingScenario(
    val id: String,
    val titleArabic: String,
    val levelArabic: String,
    val fen: String,
    val goalArabic: String,
    val engineExpectedNoteArabic: String,
    val engineElo: Int = 850
)

object AdvancedCurriculum {

    val calculationDrills: List<CalculationDrill> = listOf(
        CalculationDrill(
            id = "calc_1",
            titleArabic = "حساب تضحية التشتيت في الصف الثامن",
            fen = "2qr2k1/5ppp/8/8/8/3Q4/5PPP/3R2K1 w - - 0 1",
            expectedLineUci = listOf("d3d8", "c8d8", "d1d8"),
            expectedLineSanArabic = "1. Qxd8+ Qxd8 2. Rxd8#",
            ideaArabic = "احسب التسلسل الإجباري: تشتيت الوزير ثم المات بالرخ."
        ),
        CalculationDrill(
            id = "calc_2",
            titleArabic = "ضربة مزدوجة من 3 نقلات",
            fen = "r3k3/pp3ppp/8/1N6/8/8/P4PPP/R5K1 w - - 0 1",
            expectedLineUci = listOf("b5c7", "e8d7", "c7a8"),
            expectedLineSanArabic = "1. Nc7+ Kd7 2. Nxa8",
            ideaArabic = "احسب أن الملك لن يتمكن من حماية الرخ بعد الكش."
        ),
        CalculationDrill(
            id = "calc_3",
            titleArabic = "تثبيت وتحصيل الوزير",
            fen = "6k1/pp4pp/4q3/8/8/1P6/P4PPP/5BK1 w - - 0 1",
            expectedLineUci = listOf("f1c4", "e6c4", "b3c4"),
            expectedLineSanArabic = "1. Bc4 Qxc4 2. bxc4",
            ideaArabic = "تحقق من أن البيدق b3 يغطي مربع c4 بعد التبادل."
        ),
        CalculationDrill(
            id = "calc_4",
            titleArabic = "الكش المزدوج والالتقاط",
            fen = "3q3k/7p/6p1/4N3/8/8/1B3PPP/6K1 w - - 0 1",
            expectedLineUci = listOf("e5f7", "h8g8", "f7d8"),
            expectedLineSanArabic = "1. Nf7+ Kg8 2. Nxd8",
            ideaArabic = "الكش المزدوج يمنع الأسود من أكل الحصان أو تغطية الكش."
        ),
        CalculationDrill(
            id = "calc_5",
            titleArabic = "تضحية f7 ثم كش مات",
            fen = "5rk1/5ppp/8/8/8/1Q6/4RPPP/4R1K1 w - - 0 1",
            expectedLineUci = listOf("b3f7", "f8f7", "e2e8"),
            expectedLineSanArabic = "1. Qxf7+ Rxf7 2. Re8+",
            ideaArabic = "إجبار الرخ على مغادرة الصف الثامن يعطي المات بالرخ."
        ),
        CalculationDrill(
            id = "calc_6",
            titleArabic = "إزالة المدافع الحاسم",
            fen = "3r2k1/5ppp/5b2/4B3/8/8/3Q1PPP/3R2K1 w - - 0 1",
            expectedLineUci = listOf("e5f6", "g7f6", "d2d8"),
            expectedLineSanArabic = "1. Bxf6 gxf6 2. Qxd8+",
            ideaArabic = "إزالة الفيل تفتح الطريق أمام الوزير والرخ على عمود d."
        )
    )

    val middlegameLessons: List<MiddlegameLesson> = listOf(
        MiddlegameLesson(
            id = "mg_pawn_structure",
            titleArabic = "هياكل البيادق والأقليات",
            conceptArabic = "هياكل البيادق",
            summaryArabic = "تحدّد البيادق طبيعة الخطة في وسط الدور: هل نهاجم على جناح الملك أم ننفّذ هجوم الأقلية على جناح الوزير؟",
            keyAdviceArabic = "تجنب إضعاف المربعات المجاورة لملكك بتحريك البيادق دون ضرورة، وحاول تفكيك جزر البيادق لدى الخصم.",
            demoFen = "r2q1rk1/pp2ppbp/2np1np1/8/3PP3/2N1BP2/PPPQ2PP/R3KB1R w KQ - 0 1",
            highlightArrowUci = "d4d5",
            practicePositions = listOf(
                MiddlegamePractice(
                    titleArabic = "استغلال البيدق المتقدم",
                    fen = "4k3/8/3n1r2/8/4P3/8/8/6K1 w - - 0 1",
                    solutionUci = "e4e5",
                    hintArabic = "ادفع البيدق المركزي لكسب مساحة وتهديد قطعتين معًا."
                ),
                MiddlegamePractice(
                    titleArabic = "ترقية بيدق متمرر",
                    fen = "8/4P3/8/8/8/4K3/8/5k2 w - - 0 1",
                    solutionUci = "e7e8q",
                    hintArabic = "تقدّم إلى مربع الترقية لحسم الموقف فورًا."
                )
            )
        ),
        MiddlegameLesson(
            id = "mg_weak_squares",
            titleArabic = "استغلال المربعات الضعيفة",
            conceptArabic = "المربعات الضعيفة",
            summaryArabic = "المربع الضعيف هو مربع لا يمكن لبيدق الخصم الدفاع عنه أبدًا، ويصبح هدفًا مثاليًا لاحتلاله بقطعك.",
            keyAdviceArabic = "ابحث عن الفجوات خلف بيادق الخصم المتقدمة، ثم وجّه حصانك أو فيلك للاستقرار فيها.",
            demoFen = "r1bq1rk1/pp3ppp/2n1p3/3pP3/3P4/2NB1N2/PPP2PPP/R1BQ1RK1 w - - 0 1",
            highlightArrowUci = "d3h7",
            practicePositions = listOf(
                MiddlegamePractice(
                    titleArabic = "استهداف نقطة h7 الضعيفة",
                    fen = "r1bq1rk1/pppn1ppp/4p3/3pP3/3P4/3B1N2/PPP2PPP/R1BQ1RK1 w - - 0 1",
                    solutionUci = "d3h7",
                    hintArabic = "نقطة h7 غير محمية بالحصان في f6؛ نفّذ التضحية الكلاسيكية."
                ),
                MiddlegamePractice(
                    titleArabic = "اختراق الصف الخلفي الضعيف",
                    fen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
                    solutionUci = "d1d8",
                    hintArabic = "مربع d8 مفتوح بالكامل أمام رخك."
                )
            )
        ),
        MiddlegameLesson(
            id = "mg_outposts",
            titleArabic = "النقاط المتقدمة للحصان (Outposts)",
            conceptArabic = "النقاط المتقدمة",
            summaryArabic = "الحصان في مربع مركزي متقدم (مثل d5 أو e5) محمي ببيدق ولا يطرده بيدق خصم يعادل تقريبًا قوة الرخ.",
            keyAdviceArabic = "ثبّت حصانك في نقطة متقدمة ولا تستعجل تبديله إلا مقابل مكسب تكتيكي واضح.",
            demoFen = "r2q1rk1/ppp2ppp/2n5/3Np3/4P3/3P1N2/PPP2PPP/R2Q1RK1 w - - 0 1",
            highlightArrowUci = "d5f6",
            practicePositions = listOf(
                MiddlegamePractice(
                    titleArabic = "قفزة الحصان من نقطة متقدمة",
                    fen = "r3k3/pp3ppp/8/1N6/8/8/P4PPP/R5K1 w - - 0 1",
                    solutionUci = "b5c7",
                    hintArabic = "استثمر تقدم الحصان على b5 للقفز نحو c7."
                ),
                MiddlegamePractice(
                    titleArabic = "اقتحام f7 بالحصان",
                    fen = "3q3k/7p/6p1/4N3/8/8/1B3PPP/6K1 w - - 0 1",
                    solutionUci = "e5f7",
                    hintArabic = "انطلق بالحصان من e5 نحو نقطة f7 المكشوفة."
                )
            )
        ),
        MiddlegameLesson(
            id = "mg_piece_activity",
            titleArabic = "نشاط القطع والأعمدة المفتوحة",
            conceptArabic = "نشاط القطع",
            summaryArabic = "القطعة النشطة التي تسيطر على مربعات واسعة تتفوق على قطعة خاملة حتى لو تساوت المادة.",
            keyAdviceArabic = "ضع الرخاخ على الأعمدة المفتوحة أو نصف المفتوحة، واضغط على الأوتار الطويلة بالفيلة.",
            demoFen = "4k2q/8/8/8/8/8/8/R5K1 w - - 0 1",
            highlightArrowUci = "a1a8",
            practicePositions = listOf(
                MiddlegamePractice(
                    titleArabic = "تنشيط الرخ على الصف الثامن",
                    fen = "4k2q/8/8/8/8/8/8/R5K1 w - - 0 1",
                    solutionUci = "a1a8",
                    hintArabic = "احتل الصف الثامن فورًا مع كش."
                ),
                MiddlegamePractice(
                    titleArabic = "التمركز على العمود المفتوح",
                    fen = "4k3/4n3/8/6B1/8/8/8/R4K2 w - - 0 1",
                    solutionUci = "a1e1",
                    hintArabic = "انقل الرخ إلى العمود e لتثبيت الحصان."
                )
            )
        ),
        MiddlegameLesson(
            id = "mg_exchanges",
            titleArabic = "قرارات التبادل الصحيحة",
            conceptArabic = "قرارات التبادل",
            summaryArabic = "لا تبدّل قطعة لمجرد إمكانية الأكل: بدّل عندما تخفف هجوم الخصم أو عندما تزيل المدافع الوحيد عن هدف مهم.",
            keyAdviceArabic = "إذا كنت متفوقًا بالمادة فبدّل القطع وتجنب تبديل كل البيادق؛ وإذا كنت تدافع فبدّل القطع المهاجمة.",
            demoFen = "6k1/3q1ppp/5n2/6B1/3Q4/7P/5PP1/3R2K1 w - - 0 1",
            highlightArrowUci = "g5f6",
            practicePositions = listOf(
                MiddlegamePractice(
                    titleArabic = "التبادل لإزالة المدافع",
                    fen = "6k1/3q1ppp/5n2/6B1/3Q4/7P/5PP1/3R2K1 w - - 0 1",
                    solutionUci = "g5f6",
                    hintArabic = "بدّل الفيل بالحصان لتسقط حماية الوزير."
                ),
                MiddlegamePractice(
                    titleArabic = "التضحية وتبادل القوة",
                    fen = "3r2k1/5ppp/5b2/4B3/8/8/3Q1PPP/3R2K1 w - - 0 1",
                    solutionUci = "e5f6",
                    hintArabic = "أزل الفيل المدافع عن d8 عبر التبادل."
                )
            )
        )
    )

    val patternDrills: List<PatternRecognitionItem> = listOf(
        PatternRecognitionItem("pat_1", "r3k3/pp3ppp/8/1N6/8/8/P4PPP/R5K1 w - - 0 1", "شوكة", "الحصان في b5 يقفز إلى c7."),
        PatternRecognitionItem("pat_2", "6k1/pp4pp/4q3/8/8/1P6/P4PPP/5BK1 w - - 0 1", "ربط", "الفيل يثبّت الوزير أمام الملك على القطر."),
        PatternRecognitionItem("pat_3", "4k2q/8/8/8/8/8/8/R5K1 w - - 0 1", "سيخ", "الرخ يهاجم الملك ثم يلتقط الوزير خلفه."),
        PatternRecognitionItem("pat_4", "3q3k/7p/6p1/4N3/8/8/1B3PPP/6K1 w - - 0 1", "كش مكشوف", "حركة الحصان تكشف فيل b2 مع كش مزدوج."),
        PatternRecognitionItem("pat_5", "5rk1/5ppp/8/8/8/1Q6/4RPPP/4R1K1 w - - 0 1", "مات في نقلتين", "تضحية الوزير في f7 تفتح المات على الصف الثامن."),
        PatternRecognitionItem("pat_6", "3bk3/4pppp/8/8/r7/8/4Q3/6K1 w - - 0 1", "شوكة", "الوزير يعطي كشًا في b5 ويهدد رخ a4."),
        PatternRecognitionItem("pat_7", "8/8/B1k5/8/8/5r2/8/6K1 w - - 0 1", "سيخ", "الفيل يعطي كشًا ويكسب الرخ على نفس الوتر."),
        PatternRecognitionItem("pat_8", "4k3/4n3/8/6B1/8/8/8/R4K2 w - - 0 1", "ربط", "ربط الحصان على عمود e أمام الملك.")
    )

    val teachingScenarios: List<TeachingScenario> = listOf(
        TeachingScenario(
            id = "teach_center",
            titleArabic = "معاقبة إهمال المركز",
            levelArabic = "مبتدئ",
            fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
            goalArabic = "انشر قطعك بسرعة، احتل المركز، وبيّت باكرًا لاستغلال النقلات الضعيفة للخصم.",
            engineExpectedNoteArabic = "متوقع أن يحقق الأبيض أفضلية انتشار واضحة (+1.2 أو أكثر) خلال 8 نقلات."
        ),
        TeachingScenario(
            id = "teach_open_file",
            titleArabic = "السيطرة على العمود المفتوح",
            levelArabic = "متوسط",
            fen = "2r2rk1/pp2ppbp/3p2p1/8/3P4/2N1BP2/PPPQ2PP/2KR3R w - - 0 14",
            goalArabic = "ضاعف الرخاخ على العمود المفتوح واخترق الصف السابع.",
            engineExpectedNoteArabic = "المحرك يتوقع ضغطًا مستمرًا على العمود ومبادرة هجومية للأبيض."
        ),
        TeachingScenario(
            id = "teach_mate_kq",
            titleArabic = "حصر الملك بملك ووزير",
            levelArabic = "أساسي",
            fen = "8/8/8/4k3/8/8/3Q4/4K3 w - - 0 1",
            goalArabic = "نفّذ كش مات خلال أقل من 10 نقلات دون الوقوع في خنق الملك.",
            engineExpectedNoteArabic = "النتيجة المثلى: كش مات في 8–10 نقلات."
        ),
        TeachingScenario(
            id = "teach_passed_pawn",
            titleArabic = "قيادة البيدق السالك",
            levelArabic = "متوسط",
            fen = "8/8/4k3/4P3/4K3/8/8/8 w - - 0 1",
            goalArabic = "استخدم المعارضة وتقدّم بملكك أمام البيدق حتى الترقية.",
            engineExpectedNoteArabic = "الفوز مضمون للأبيض بتطبيق قاعدة المعارضة."
        )
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("ach_first_game", "المحلل الناشئ", "حلّل أول مباراة كاملة لك.", "analytics"),
        AchievementDef("ach_5_games", "ناقد المباريات", "حلّل 5 مباريات عبر التطبيق.", "analytics"),
        AchievementDef("ach_first_puzzle", "الشرارة التكتيكية", "حل أول لغز تكتيكي بنجاح.", "puzzle"),
        AchievementDef("ach_10_puzzles", "صائد الألغاز", "أتمم 10 ألغاز تكتيكية.", "puzzle"),
        AchievementDef("ach_25_puzzles", "العقل الحاد", "أتمم 25 لغزًا تكتيكيًا.", "puzzle"),
        AchievementDef("ach_streak_3", "الانضباط الأول", "حافظ على سلسلة يومية من 3 أيام.", "streak"),
        AchievementDef("ach_streak_7", "أسبوع الشطرنج", "حافظ على سلسلة يومية من 7 أيام.", "streak"),
        AchievementDef("ach_streak_30", "الالتزام الذهبي", "حافظ على سلسلة يومية من 30 يومًا.", "streak"),
        AchievementDef("ach_first_endgame", "حارس النهايات", "أتمم أول تمرين نهاية بنجاح.", "school"),
        AchievementDef("ach_6_endgames", "نصف طريق النهايات", "أكمل 6 تدريبات نهايات.", "school"),
        AchievementDef("ach_all_endgames", "سيد النهايات", "أكمل جميع تدريبات النهايات الاثني عشر.", "school"),
        AchievementDef("ach_first_lesson", "طالب التكتيك", "أنهِ أول درس تكتيك بالكامل.", "lesson"),
        AchievementDef("ach_all_lessons", "أكاديمية التكتيك", "أكمل دروس التكتيك الخمسة كلها.", "lesson"),
        AchievementDef("ach_5_traps", "كاشف الفخاخ", "تعلّم 5 مصائد افتتاحية.", "trap"),
        AchievementDef("ach_15_traps", "محصّن الافتتاح", "تعلّم 15 مصيدة افتتاحية.", "trap"),
        AchievementDef("ach_vision", "العين الذهنية", "سجّل نتيجة في تدريب الرؤية والعمى.", "vision"),
        AchievementDef("ach_repertoire", "باني الريبيرتوار", "أنشئ أول خط افتتاحي خاص بك.", "book"),
        AchievementDef("ach_guess_game", "حدس الأساتذة", "أنهِ تحدي خمّن النقلة لمباراة أستاذ.", "guess"),
        AchievementDef("ach_pattern", "السرعة التكتيكية", "درّب عينك على التعرّف على الأنماط.", "flash"),
        AchievementDef("ach_clock", "إدارة الوقت", "أتمم مباراة بساعة شطرنج.", "clock")
    )
}
