package com.example.data.repository

internal val extraPuzzlesCatalog: List<TacticalPuzzle> = listOf(
    TacticalPuzzle(
        id = "p_fork_4",
        titleArabic = "شوكة الحصان على الملك والوزير",
        themeArabic = "شوكة",
        difficultyArabic = "سهل",
        rating = 910,
        fen = "4k3/pp3ppp/q7/3N4/8/8/PP3PPP/6K1 w - - 0 1",
        solutionUci = listOf("d5c7", "e8d7", "c7a6"),
        hintArabic = "اقفز بالحصان إلى c7 لتهديد الملك والوزير في وقت واحد."
    ),
    TacticalPuzzle(
        id = "p_fork_5",
        titleArabic = "شوكة الوزير على القطر والصف",
        themeArabic = "شوكة",
        difficultyArabic = "متوسط",
        rating = 1280,
        fen = "r7/5ppp/5k2/8/8/8/5PPP/2Q3K1 w - - 0 1",
        solutionUci = listOf("c1c6", "f6g5", "c6a8"),
        hintArabic = "ضع الوزير في c6 لإعطاء كش على الصف السادس وتهديد الرخ في a8."
    ),
    TacticalPuzzle(
        id = "p_fork_6",
        titleArabic = "شوكة الحصان بين الوزير والرخ",
        themeArabic = "شوكة",
        difficultyArabic = "متوسط",
        rating = 1420,
        fen = "r5k1/5ppp/8/3q4/2N5/7P/5PP1/6K1 w - - 0 1",
        solutionUci = listOf("c4b6", "d5e5", "b6a8"),
        hintArabic = "اقفز بالحصان إلى b6 لمهاجمة الوزير والرخ معًا."
    ),
    TacticalPuzzle(
        id = "p_pin_4",
        titleArabic = "تثبيت الوزير أمام الملك المحاصر",
        themeArabic = "ربط",
        difficultyArabic = "سهل",
        rating = 1150,
        fen = "4k3/3q1ppp/8/8/P7/8/4B3/6K1 w - - 0 1",
        solutionUci = listOf("e2b5", "d7b5", "a4b5"),
        hintArabic = "استخدم الفيل لتثبيت الوزير الأسود على القطر المحمي بالبيدق a4."
    ),
    TacticalPuzzle(
        id = "p_pin_5",
        titleArabic = "الربط المحكم بالبيدق المساند",
        themeArabic = "ربط",
        difficultyArabic = "صعب",
        rating = 1580,
        fen = "4k3/3q1ppp/8/1P6/8/8/6BK/3R4 w - - 0 1",
        solutionUci = listOf("g2c6", "d7c6", "b5c6"),
        hintArabic = "اضغط على الوزير المربوط من مربع c6 المحمي ببيدق b5."
    ),
    TacticalPuzzle(
        id = "p_skewer_4",
        titleArabic = "سيخ الفيل القُطري",
        themeArabic = "سيخ",
        difficultyArabic = "متوسط",
        rating = 1220,
        fen = "8/4q3/3k4/8/8/8/3B4/6K1 w - - 0 1",
        solutionUci = listOf("d2b4", "d6d7", "b4e7"),
        hintArabic = "هاجم الملك بالفيل على القطر b4-e7 لاقتناص الوزير خلفه."
    ),
    TacticalPuzzle(
        id = "p_remdef_4",
        titleArabic = "تحطيم حارس الرخ",
        themeArabic = "إزالة المدافع",
        difficultyArabic = "متوسط",
        rating = 1340,
        fen = "4r1k1/5ppp/5n2/6B1/8/8/5PPP/4R1K1 w - - 0 1",
        solutionUci = listOf("g5f6", "g7f6", "e1e8"),
        hintArabic = "الحصان في f6 يحرس الرخ في e8؛ أزله أولًا لتفتح الصف الخلفي."
    ),
    TacticalPuzzle(
        id = "p_deflect_2",
        titleArabic = "تشتيت الرخ عن الصف الخلفي",
        themeArabic = "تشتيت",
        difficultyArabic = "صعب",
        rating = 1520,
        fen = "3r2k1/3q1ppp/8/8/8/3Q4/5PPP/4R1K1 w - - 0 1",
        solutionUci = listOf("d3d7", "d8d7", "e1e8"),
        hintArabic = "تخلص من الوزير الأسود لإجبار الرخ على مغادرة حماية e8."
    ),
    TacticalPuzzle(
        id = "p_deflect_3",
        titleArabic = "تشتيت الملك عن حماية الرخ",
        themeArabic = "تشتيت",
        difficultyArabic = "متوسط",
        rating = 1260,
        fen = "4r3/5k2/8/8/8/5B2/8/4R1K1 w - - 0 1",
        solutionUci = listOf("f3h5", "f7g7", "e1e8"),
        hintArabic = "أبعد الملك بكش من الفيل في h5 حتى يسقط الرخ في e8."
    ),
    TacticalPuzzle(
        id = "p_double_check_2",
        titleArabic = "مات الكش المزدوج الخاطف",
        themeArabic = "كش مزدوج",
        difficultyArabic = "صعب",
        rating = 1540,
        fen = "3rkbr1/3p1ppp/4N3/8/8/8/8/4R1K1 w - - 0 1",
        solutionUci = listOf("e6c7"),
        hintArabic = "حرّك الحصان لكشف عمود الرخ e1 وإعطاء كش مزدوج قاتل."
    ),
    TacticalPuzzle(
        id = "p_sac_4",
        titleArabic = "تضحية أناستازيا الخالدة",
        themeArabic = "تضحية",
        difficultyArabic = "صعب",
        rating = 1690,
        fen = "5r1k/4Nppp/8/8/8/3QR3/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("d3h7", "h8h7", "e3h3"),
        hintArabic = "ضحِّ بالوزير على h7 لتجبر الملك على الدخول في شبكة الحصان والرخ."
    ),
    TacticalPuzzle(
        id = "p_endgame_2",
        titleArabic = "مات الوزير والملك الحاسم",
        themeArabic = "نهاية",
        difficultyArabic = "سهل",
        rating = 890,
        fen = "7k/8/6K1/8/8/8/4Q3/8 w - - 0 1",
        solutionUci = listOf("e2e8"),
        hintArabic = "الملك الأبيض يراقب مربعات الهروب؛ وجّه ضربة المات في الصف الثامن."
    ),
    TacticalPuzzle(
        id = "p_endgame_3",
        titleArabic = "مات الرخ على الحافة",
        themeArabic = "نهاية",
        difficultyArabic = "سهل",
        rating = 940,
        fen = "6k1/8/6K1/8/8/8/8/R7 w - - 0 1",
        solutionUci = listOf("a1a8"),
        hintArabic = "الملكان متقابلان؛ انزل بالرخ إلى الصف الثامن لإتمام المات."
    )
)
