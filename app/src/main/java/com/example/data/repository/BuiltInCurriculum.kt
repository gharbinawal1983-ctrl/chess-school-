package com.example.data.repository

enum class OpeningCategory(val arabicLabel: String) {
    ALL("الكل"),
    GAMBITS("المناورات والغامبتات"),
    E4_OPEN("افتتاحيات e4 المفتوحة"),
    SEMI_OPEN("الدفاعات ضد e4"),
    D4_CLOSED("افتتاحيات d4 والمغلقة"),
    INDIAN_FLANK("الهندية والجانبية")
}

data class OpeningStep(
    val expectedUci: String,
    val san: String,
    val arabicExplanation: String
)

data class TrainingOpening(
    val id: String,
    val eco: String,
    val arabicName: String,
    val englishName: String,
    val userSideWhite: Boolean,
    val description: String,
    val steps: List<OpeningStep>,
    val category: OpeningCategory = OpeningCategory.E4_OPEN,
    val isGambit: Boolean = false
)

data class TacticalPuzzle(
    val id: String,
    val titleArabic: String,
    val themeArabic: String,
    val difficultyArabic: String, // "سهل" / "متوسط" / "صعب"
    val rating: Int,
    val fen: String,
    val solutionUci: List<String>,
    val hintArabic: String,
    val isDaily: Boolean = false
)

enum class EndgameGoal {
    CHECKMATE_OR_WIN_MATERIAL,
    HOLD_DRAW_OR_WIN
}

data class EndgameDrill(
    val id: String,
    val titleArabic: String,
    val categoryArabic: String,
    val ruleArabic: String,
    val fen: String,
    val targetDescription: String,
    val goalType: EndgameGoal = EndgameGoal.CHECKMATE_OR_WIN_MATERIAL,
    val recommendedElo: Int = 1150
)

data class TacticsLesson(
    val id: String,
    val titleArabic: String,
    val themeArabic: String,
    val summaryArabic: String,
    val keyRuleArabic: String,
    val demoFen: String,
    val highlightArrowUci: String,
    val practicePuzzleIds: List<String>
)

object BuiltInCurriculum {

    val openings: List<TrainingOpening> = mainOpeningsCatalog + gambitsCatalog

    val puzzles: List<TacticalPuzzle> = listOf(
        // --- شوكة (3) ---
        TacticalPuzzle(
            id = "p_fork_1",
            titleArabic = "الشوكة الملكية على الرخ",
            themeArabic = "شوكة",
            difficultyArabic = "سهل",
            rating = 1100,
            fen = "r3k3/pp3ppp/8/1N6/8/8/P4PPP/R5K1 w - - 0 1",
            solutionUci = listOf("b5c7", "e8d7", "c7a8"),
            hintArabic = "ابحث عن قفزة للحصان تعطي كشًا للملك وتهدد الرخ في آن واحد."
        ),
        TacticalPuzzle(
            id = "p_fork_queen",
            titleArabic = "شوكة الوزير المزدوجة",
            themeArabic = "شوكة",
            difficultyArabic = "سهل",
            rating = 1120,
            fen = "3bk3/4pppp/8/8/r7/8/4Q3/6K1 w - - 0 1",
            solutionUci = listOf("e2b5", "e8f8", "b5a4"),
            hintArabic = "هاجم الملك الأسود والرخ المعلق في a4 بنقلة واحدة للوزير."
        ),
        TacticalPuzzle(
            id = "p_fork_pawn",
            titleArabic = "شوكة البيدق الحاسمة",
            themeArabic = "شوكة",
            difficultyArabic = "سهل",
            rating = 1040,
            fen = "4k3/8/3n1r2/8/4P3/8/8/6K1 w - - 0 1",
            solutionUci = listOf("e4e5", "f6f7", "e5d6"),
            hintArabic = "تقدّم بالبيدق لتهديد قطعتين ثقيلتين في وقت واحد."
        ),
        // --- ربط / تثبيت (3) ---
        TacticalPuzzle(
            id = "p_pin_1",
            titleArabic = "الربط القاتل بالقطر",
            themeArabic = "ربط",
            difficultyArabic = "متوسط",
            rating = 1350,
            fen = "6k1/pp4pp/4q3/8/8/1P6/P4PPP/5BK1 w - - 0 1",
            solutionUci = listOf("f1c4", "e6c4", "b3c4"),
            hintArabic = "يمكن للفيل تثبيت الوزير الأسود أمام ملكه على القطر a2-g8."
        ),
        TacticalPuzzle(
            id = "p_pin_2",
            titleArabic = "تثبيت الوزير أمام الملك",
            themeArabic = "ربط",
            difficultyArabic = "متوسط",
            rating = 1380,
            fen = "4k3/3q4/8/1P6/8/5B2/8/4K3 w - - 0 1",
            solutionUci = listOf("f3c6", "d7c6", "b5c6"),
            hintArabic = "ضع الفيل على مربع محمي بالبيدق لتثبيت الوزير ضد ملكه."
        ),
        TacticalPuzzle(
            id = "p_pin_3",
            titleArabic = "ربط العمود المفتوح",
            themeArabic = "ربط",
            difficultyArabic = "متوسط",
            rating = 1320,
            fen = "4k3/4n3/8/6B1/8/8/8/R4K2 w - - 0 1",
            solutionUci = listOf("a1e1", "e8f8", "e1e7"),
            hintArabic = "اربط الحصان على عمود الملك ثم اضغط عليه بمهاجم ثانٍ."
        ),
        // --- تنوير / سيخ (3) ---
        TacticalPuzzle(
            id = "p_skewer_1",
            titleArabic = "التنوير على طول الصف الثامن",
            themeArabic = "سيخ",
            difficultyArabic = "سهل",
            rating = 1180,
            fen = "4k2q/8/8/8/8/8/8/R5K1 w - - 0 1",
            solutionUci = listOf("a1a8", "e8f7", "a8h8"),
            hintArabic = "أعطِ كشًا بالرخ في الصف الثامن لإجبار الملك على الابتعاد وكشف الوزير."
        ),
        TacticalPuzzle(
            id = "p_skewer_2",
            titleArabic = "التنوير القُطري بالفيل",
            themeArabic = "سيخ",
            difficultyArabic = "متوسط",
            rating = 1390,
            fen = "8/8/B1k5/8/8/5r2/8/6K1 w - - 0 1",
            solutionUci = listOf("a6b7", "c6c5", "b7f3"),
            hintArabic = "هاجم الملك بالفيل على الوتر الطويل لكسب الرخ خلفه."
        ),
        TacticalPuzzle(
            id = "p_skewer_3",
            titleArabic = "تنوير الوزير الحاسم",
            themeArabic = "سيخ",
            difficultyArabic = "متوسط",
            rating = 1410,
            fen = "6q1/8/8/3k4/8/8/8/1Q5K w - - 0 1",
            solutionUci = listOf("b1b3", "d5c6", "b3g8"),
            hintArabic = "ابحث عن كش بالوزير يضع الملك والوزير الخصم على نفس القطر."
        ),
        // --- تضحية (3) ---
        TacticalPuzzle(
            id = "p_deflect_1",
            titleArabic = "تضحية تشتيت المدافع",
            themeArabic = "تضحية",
            difficultyArabic = "متوسط",
            rating = 1480,
            fen = "2qr2k1/5ppp/8/8/8/3Q4/5PPP/3R2K1 w - - 0 1",
            solutionUci = listOf("d3d8", "c8d8", "d1d8"),
            hintArabic = "الوزير الأسود هو الحارس الوحيد لمربع d8؛ أجبِره على ترك حماية الصف الخلفي."
        ),
        TacticalPuzzle(
            id = "p_sac_mate_2",
            titleArabic = "تضحية الوزير وكش مات",
            themeArabic = "تضحية",
            difficultyArabic = "صعب",
            rating = 1720,
            fen = "5rk1/5ppp/8/8/8/1Q6/4RPPP/4R1K1 w - - 0 1",
            solutionUci = listOf("b3f7", "f8f7", "e2e8"),
            hintArabic = "اضرب نقطة f7 بالوزير لتجبر الرخ على ترك الصف الخلفي، ثم كش مات بالرخ."
        ),
        TacticalPuzzle(
            id = "p_sac_greek",
            titleArabic = "تضحية الهدية اليونانية",
            themeArabic = "تضحية",
            difficultyArabic = "صعب",
            rating = 1640,
            fen = "r1bq1rk1/pppn1ppp/4p3/3pP3/3P4/3B1N2/PPP2PPP/R1BQ1RK1 w - - 0 1",
            solutionUci = listOf("d3h7", "g8h7", "f3g5"),
            hintArabic = "ضحِّ بالفيل على h7 لكشف غطاء الملك ثم اقفز بالحصان مع كش."
        ),
        // --- إزالة المدافع (3) ---
        TacticalPuzzle(
            id = "p_remdef_1",
            titleArabic = "إزالة حارس الوزير",
            themeArabic = "إزالة المدافع",
            difficultyArabic = "متوسط",
            rating = 1440,
            fen = "6k1/3q1ppp/5n2/6B1/3Q4/7P/5PP1/3R2K1 w - - 0 1",
            solutionUci = listOf("g5f6", "g7f6", "d4d7"),
            hintArabic = "الحصان في f6 يحمي الوزير الأسود؛ تخلص منه أولًا."
        ),
        TacticalPuzzle(
            id = "p_remdef_2",
            titleArabic = "اقتناص حارس الصف الخلفي",
            themeArabic = "إزالة المدافع",
            difficultyArabic = "متوسط",
            rating = 1460,
            fen = "3r2k1/8/8/b7/2N5/8/8/3RK3 w - - 0 1",
            solutionUci = listOf("c4a5", "g8f8", "d1d8"),
            hintArabic = "الفيل في a5 يحرس الرخ d8؛ أزله بالحصان."
        ),
        TacticalPuzzle(
            id = "p_remdef_3",
            titleArabic = "تفكيك الحماية المتبادلة",
            themeArabic = "إزالة المدافع",
            difficultyArabic = "صعب",
            rating = 1590,
            fen = "3r2k1/5ppp/5b2/4B3/8/8/3Q1PPP/3R2K1 w - - 0 1",
            solutionUci = listOf("e5f6", "g7f6", "d2d8"),
            hintArabic = "الفيل في f6 يحمي مربع d8 الحرج؛ استبدله واقتحم الصف الثامن."
        ),
        // --- كش مزدوج ونهايات ---
        TacticalPuzzle(
            id = "p_double_check_1",
            titleArabic = "الكش المزدوج الحاسم",
            themeArabic = "كش مزدوج",
            difficultyArabic = "صعب",
            rating = 1650,
            fen = "3q3k/7p/6p1/4N3/8/8/1B3PPP/6K1 w - - 0 1",
            solutionUci = listOf("e5f7", "h8g8", "f7d8"),
            hintArabic = "حرك الحصان لفتح خط الفيل في b2 وإعطاء كش مزدوج ومهاجمة الوزير."
        ),
        TacticalPuzzle(
            id = "p_mate_1",
            titleArabic = "مات الصف الخلفي",
            themeArabic = "نهاية",
            difficultyArabic = "سهل",
            rating = 950,
            fen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
            solutionUci = listOf("d1d8"),
            hintArabic = "الملك الأسود محصور خلف بيادقه في الصف الثامن؛ استغل الصف الخلفي."
        ),
        TacticalPuzzle(
            id = "p_endgame_promo",
            titleArabic = "سباق الترقية الحاسم",
            themeArabic = "نهاية",
            difficultyArabic = "صعب",
            rating = 1600,
            fen = "8/4P3/8/8/8/4K3/8/5k2 w - - 0 1",
            solutionUci = listOf("e7e8q"),
            hintArabic = "رقِّ البيدق مباشرة إلى وزير لحسم النهاية."
        )
    ) + extraPuzzlesCatalog

    val endgameDrills: List<EndgameDrill> = listOf(
        EndgameDrill(
            id = "eg_kq_k",
            titleArabic = "ملك ووزير ضد ملك",
            categoryArabic = "نهايات الكش مات",
            ruleArabic = "ادفع ملك الخصم نحو حافة الرقعة باستخدام الوزير على بُعد قفزة حصان من الملك الخصم، ثم قرّب ملكك لإتمام كش مات دون الوقوع في خنق الملك.",
            fen = "8/8/8/4k3/8/8/3Q4/4K3 w - - 0 1",
            targetDescription = "نفّذ كش مات للملك الأسود.",
            recommendedElo = 1100
        ),
        EndgameDrill(
            id = "eg_kr_k",
            titleArabic = "ملك ورخ ضد ملك",
            categoryArabic = "نهايات الكش مات",
            ruleArabic = "استخدم الرخ لقطع الصفوف والأعمدة وتقليص المربع المتاح لملك الخصم تدريجيًا بالتعاون مع ملكك.",
            fen = "8/8/4k3/8/8/8/2R5/4K3 w - - 0 1",
            targetDescription = "احصر الملك الأسود على الحافة وحقق كش مات.",
            recommendedElo = 1150
        ),
        EndgameDrill(
            id = "eg_kp_k",
            titleArabic = "ملك وبيدق ضد ملك (مربع الترقية)",
            categoryArabic = "نهايات البيادق",
            ruleArabic = "قاعدة المربع: يجب أن يتقدم ملكك أمام البيدق للسيطرة على مربعات التقدم ومربع الترقية e8.",
            fen = "8/8/8/8/4k3/8/4P3/4K3 w - - 0 1",
            targetDescription = "تقدّم بالملك واربح عبر ترقية البيدق.",
            recommendedElo = 1150
        ),
        EndgameDrill(
            id = "eg_opposition",
            titleArabic = "قاعدة المعارضة (Opposition)",
            categoryArabic = "نهايات البيادق",
            ruleArabic = "المعارضة تعني وقوف ملكك أمام ملك الخصم بفاصل مربع واحد عندما يكون الدور للخصم، ما يجبره على فتح الطريق.",
            fen = "4k3/8/4K3/4P3/8/8/8/8 w - - 0 1",
            targetDescription = "استثمر تفوق الملك لترقية البيدق.",
            recommendedElo = 1200
        ),
        EndgameDrill(
            id = "eg_bn_k",
            titleArabic = "الفيل والحصان ضد ملك",
            categoryArabic = "نهايات القطع الخفيفة",
            ruleArabic = "ادفع ملك الخصم نحو الزاوية المطابقة للون مربعات فيلك (هنا زاوية a1 أو h8 الفاتحة).",
            fen = "8/8/8/4k3/8/8/2BN4/4K3 w - - 0 1",
            targetDescription = "تدرّب على تنسيق الفيل والحصان لحصر الملك.",
            recommendedElo = 1200
        ),
        EndgameDrill(
            id = "eg_bb_k",
            titleArabic = "فيلان ضد ملك",
            categoryArabic = "نهايات القطع الخفيفة",
            ruleArabic = "الفيلان المتجاوران يسيطران على أقطار متقاطعة تشكل حاجزًا منيعًا يدفع الملك نحو الزاوية.",
            fen = "8/8/8/4k3/8/8/2BB4/4K3 w - - 0 1",
            targetDescription = "اضغط على الملك الأسود حتى الزاوية وحقق كش مات.",
            recommendedElo = 1150
        ),
        EndgameDrill(
            id = "eg_b_vs_n",
            titleArabic = "الفيل ضد الحصان في النهايات المفتوحة",
            categoryArabic = "نهايات متكافئة",
            ruleArabic = "في الأوضاع ذات البيادق على جناحين، يتفوق الفيل بعيد المدى على الحصان لقدرته على العمل في الجهتين معًا.",
            fen = "8/5pp1/6k1/8/3B4/4K3/5PP1/6n1 w - - 0 1",
            targetDescription = "استثمر نشاط الفيل ومركز الملك للسيطرة على النهاية.",
            goalType = EndgameGoal.HOLD_DRAW_OR_WIN,
            recommendedElo = 1200
        ),
        EndgameDrill(
            id = "eg_r_vs_pawns",
            titleArabic = "الرخ ضد البيادق المتقدمة",
            categoryArabic = "نهايات الرخ",
            ruleArabic = "اقطع ملك الخصم عن بيادقه باستخدام الرخ ثم التهم البيادق من الخلف أو الجانب.",
            fen = "4k3/8/8/8/3pp3/8/4R3/4K3 w - - 0 1",
            targetDescription = "أوقف تقدم البيادق واصطدها بالرخ والملك.",
            recommendedElo = 1200
        ),
        EndgameDrill(
            id = "eg_2p_vs_r",
            titleArabic = "بيدقان متصلان ضد رخ",
            categoryArabic = "نهايات الرخ",
            ruleArabic = "البيدقان المتصلان على الصف السادس مع مساندة الملك يعادلان قوة الرخ وقد ينتصران إذا لم يثبتهما الرخ.",
            fen = "4k3/8/8/8/8/4PP2/4K3/3r4 w - - 0 1",
            targetDescription = "دافع وحاول دفع البيدقين نحو الترقية أو التعادل.",
            goalType = EndgameGoal.HOLD_DRAW_OR_WIN,
            recommendedElo = 1200
        ),
        EndgameDrill(
            id = "eg_q_vs_p7",
            titleArabic = "الوزير ضد بيدق على الصف السابع",
            categoryArabic = "نهايات الوزير",
            ruleArabic = "اجبر ملك الخصم عبر الكشات المتتالية على الوقوف أمام بيدقه في مربع الترقية لتكسب نقلة لتقريب ملكك.",
            fen = "4k3/8/8/8/8/4Q3/3p4/2K5 w - - 0 1",
            targetDescription = "امنع ترقية البيدق واقترب بملكك لحسم الدور.",
            recommendedElo = 1200
        ),
        EndgameDrill(
            id = "eg_lucena",
            titleArabic = "وضعية لوسينا (بناء الجسر)",
            categoryArabic = "نهايات الرخ الكلاسيكية",
            ruleArabic = "عندما يكون بيدقك على الصف السابع وملكك أمامه، أخرج الملك ثم ابنِ جسرًا بالرخ على الصف الرابع لصد كشات الخصم.",
            fen = "1K1k4/1P6/8/8/8/8/r7/2R5 w - - 0 1",
            targetDescription = "حقق الفوز بترقية البيدق عبر بناء الجسر.",
            recommendedElo = 1250
        ),
        EndgameDrill(
            id = "eg_philidor",
            titleArabic = "وضعية فيليدور (الدفاع بالصف الثالث)",
            categoryArabic = "نهايات الرخ الكلاسيكية",
            ruleArabic = "للدفاع ببيدق ناقص، أبقِ الرخ على الصف الثالث لمنع ملك الخصم من التقدم، وعندما يدفع البيدق هاجمه من الخلف.",
            fen = "8/8/8/8/3pk3/R7/8/3K4 w - - 0 1",
            targetDescription = "اقطع ملك الخصم وحافظ على التعادل.",
            goalType = EndgameGoal.HOLD_DRAW_OR_WIN,
            recommendedElo = 1250
        )
    )

    val tacticsLessons: List<TacticsLesson> = listOf(
        TacticsLesson(
            id = "lesson_fork",
            titleArabic = "الشوكة (Fork)",
            themeArabic = "شوكة",
            summaryArabic = "هجوم قطعة واحدة على قطعتين أو أكثر للخصم في نفس اللحظة، ويعد الحصان والوزير والبيدق أخطر أدوات الشوكة.",
            keyRuleArabic = "ابحث دائمًا عن المربعات التي تهاجم الملك مع قطعة غير محمية (رخ أو وزير).",
            demoFen = "r3k3/pp3ppp/8/1N6/8/8/P4PPP/R5K1 w - - 0 1",
            highlightArrowUci = "b5c7",
            practicePuzzleIds = listOf("p_fork_1", "p_fork_queen", "p_fork_pawn")
        ),
        TacticsLesson(
            id = "lesson_pin",
            titleArabic = "التثبيت / الربط (Pin)",
            themeArabic = "ربط",
            summaryArabic = "تقييد حركة قطعة خصم لأن تحريكها يكشف قطعة أثمن أو الملك خلفها على نفس الخط أو القطر.",
            keyRuleArabic = "هاجم القطعة المربوطة بقطعة صغيرة القيمة (مثل بيدق) لمضاعفة الضغط عليها.",
            demoFen = "6k1/pp4pp/4q3/8/8/1P6/P4PPP/5BK1 w - - 0 1",
            highlightArrowUci = "f1c4",
            practicePuzzleIds = listOf("p_pin_1", "p_pin_2", "p_pin_3")
        ),
        TacticsLesson(
            id = "lesson_skewer",
            titleArabic = "التنوير / السيخ (Skewer)",
            themeArabic = "سيخ",
            summaryArabic = "هجوم على قطعة عالية القيمة (غالبًا الملك أو الوزير) لإجبارها على الابتعاد وكشف قطعة ثمينة خلفها.",
            keyRuleArabic = "استخدم الرخ والفيل والوزير على الخطوط والأقطار المفتوحة عندما يصطف خصمان على نفس الخط.",
            demoFen = "4k2q/8/8/8/8/8/8/R5K1 w - - 0 1",
            highlightArrowUci = "a1a8",
            practicePuzzleIds = listOf("p_skewer_1", "p_skewer_2", "p_skewer_3")
        ),
        TacticsLesson(
            id = "lesson_sacrifice",
            titleArabic = "التضحية التكتيكية",
            themeArabic = "تضحية",
            summaryArabic = "التنازل عن قطعة أو أكثر مؤقتًا مقابل تحقيق كش مات حتمي أو استعادة مادة أكبر خلال نقلتين أو ثلاث.",
            keyRuleArabic = "احسب النقلات الإجبارية (كش، أكل، تهديد مات) قبل تنفيذ أي تضحية.",
            demoFen = "2qr2k1/5ppp/8/8/8/3Q4/5PPP/3R2K1 w - - 0 1",
            highlightArrowUci = "d3d8",
            practicePuzzleIds = listOf("p_deflect_1", "p_sac_mate_2", "p_sac_greek")
        ),
        TacticsLesson(
            id = "lesson_remove_defender",
            titleArabic = "إزالة المدافع",
            themeArabic = "إزالة المدافع",
            summaryArabic = "تحييد القطعة التي تحمي قطعة أخرى أو تحرس مربعًا حاسمًا عبر أكلها أو تشتيتها لتنهار الدفاعات.",
            keyRuleArabic = "حدّد المدافع الوحيد عن هدفك، ثم اختبر إمكانية أسره أو إبعاده فورًا.",
            demoFen = "6k1/3q1ppp/5n2/6B1/3Q4/7P/5PP1/3R2K1 w - - 0 1",
            highlightArrowUci = "g5f6",
            practicePuzzleIds = listOf("p_remdef_1", "p_remdef_2", "p_remdef_3")
        )
    )
}
