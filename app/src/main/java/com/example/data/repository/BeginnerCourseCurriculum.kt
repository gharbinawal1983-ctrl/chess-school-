package com.example.data.repository

import com.example.chess.ChessBoard

data class BeginnerLesson(
    val id: String,
    val number: Int,
    val titleArabic: String,
    val stageArabic: String,
    val explanationArabic: String,
    val demoFen: String,
    val highlightArrowUci: String,
    val drillPromptArabic: String,
    val drillFen: String,
    val expectedMoveUci: String,
    val hintArabic: String
)

object BeginnerCourseCurriculum {
    val lessons: List<BeginnerLesson> = listOf(
        BeginnerLesson(
            id = "beg_01_board",
            number = 1,
            titleArabic = "الرقعة والهدف الأولي",
            stageArabic = "القواعد الأساسية",
            explanationArabic = "تتكون رقعة الشطرنج من 64 مربعًا (أعمدة a-h وصفوف 1-8). الهدف من اللعبة هو محاصرة ملك الخصم (كش مات). في البداية افتح الطريق لقطعتيك بالسيطرة على المركز.",
            demoFen = ChessBoard.STARTING_FEN,
            highlightArrowUci = "e2e4",
            drillPromptArabic = "ابدأ المباراة بأشهر نقلة افتتاحية للسيطرة على مركز الرقعة (e4).",
            drillFen = ChessBoard.STARTING_FEN,
            expectedMoveUci = "e2e4",
            hintArabic = "حرّك بيدق الملك خطوتين للأمام من e2 إلى e4."
        ),
        BeginnerLesson(
            id = "beg_02_pawn",
            number = 2,
            titleArabic = "حركة البيدق والترقية",
            stageArabic = "حركات القطع",
            explanationArabic = "يتقدم البيدق خطوة للأمام (أو خطوتين في أول نقلة له)، ويأكل قطريًا للأمام. عندما يصل البيدق إلى الصف الأخير (الصف الثامن للأبيض)، يترقى فورًا إلى وزير أو قطعة أخرى!",
            demoFen = "8/4P3/8/8/8/4K3/8/5k2 w - - 0 1",
            highlightArrowUci = "e7e8",
            drillPromptArabic = "وصل البيدق إلى الصف السابع — رقِّه إلى وزير على مربع e8!",
            drillFen = "8/4P3/8/8/8/4K3/8/5k2 w - - 0 1",
            expectedMoveUci = "e7e8q",
            hintArabic = "ادفع البيدق من e7 إلى e8 واختر الترقية إلى وزير."
        ),
        BeginnerLesson(
            id = "beg_03_rook",
            number = 3,
            titleArabic = "حركة الرخ (القلعة) والعمود المفتوح",
            stageArabic = "حركات القطع",
            explanationArabic = "يتحرك الرخ أفقيًا وعموديًا لأي عدد من المربعات الفارغة وتبلغ قيمته 5 نقاط. يبلغ الرخ قمة قوته عندما يحتل عمودًا مفتوحًا أو يصل للصف الثامن.",
            demoFen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
            highlightArrowUci = "d1d8",
            drillPromptArabic = "انطلق بالرخ على العمود المفتوح d لتنفيذ كش مات في الصف الثامن!",
            drillFen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
            expectedMoveUci = "d1d8",
            hintArabic = "حرّك الرخ من d1 مباشرة إلى d8."
        ),
        BeginnerLesson(
            id = "beg_04_bishop",
            number = 4,
            titleArabic = "حركة الفيل والأوتار الطويلة",
            stageArabic = "حركات القطع",
            explanationArabic = "يتحرك الفيل قطريًا فقط ولا يغادر لون مربعه أبدًا (لديك فيل مربعات فاتحة وفيل مربعات داكنة)، وقيمته 3 نقاط. يوجّه الفيل ضغطًا قويًا نحو نقطة f7 الضعيفة.",
            demoFen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
            highlightArrowUci = "f1c4",
            drillPromptArabic = "انشر فيل المربعات الفاتحة إلى مربع c4 النشط مهاجمًا نقطة f7.",
            drillFen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
            expectedMoveUci = "f1c4",
            hintArabic = "حرّك الفيل من f1 إلى c4 على الوتر الفاتح."
        ),
        BeginnerLesson(
            id = "beg_05_knight",
            number = 5,
            titleArabic = "حركة الحصان والقفز التكتيكي",
            stageArabic = "حركات القطع",
            explanationArabic = "يتحرك الحصان على شكل حرف L (مربعين ثم مربع عموديًا)، وهو القطعة الوحيدة القادرة على القفز فوق القطع الأخرى. الحصان ممتاز في صناعة الشوكة المزدوجة.",
            demoFen = "r3k3/pp3ppp/8/1N6/8/8/P4PPP/R5K1 w - - 0 1",
            highlightArrowUci = "b5c7",
            drillPromptArabic = "اقفز بالحصان لتنفيذ شوكة مزدوجة على الملك والرخ معًا!",
            drillFen = "r3k3/pp3ppp/8/1N6/8/8/P4PPP/R5K1 w - - 0 1",
            expectedMoveUci = "b5c7",
            hintArabic = "انقل الحصان من b5 إلى c7 ليهدد الملك e8 والرخ a8."
        ),
        BeginnerLesson(
            id = "beg_06_queen_king",
            number = 6,
            titleArabic = "الوزير والملك",
            stageArabic = "حركات القطع",
            explanationArabic = "الوزير أقوى قطعة (9 نقاط) ويجمع بين حركة الرخ والفيل. أما الملك فيتحرك مربعًا واحدًا في أي اتجاه، ولا يجوز تحريكه إلى مربع مهدد أبدًا.",
            demoFen = "6k1/5ppp/8/8/8/5Q2/5PPP/6K1 w - - 0 1",
            highlightArrowUci = "f3a8",
            drillPromptArabic = "استفد من قوة الوزير لتوجيه كش مات حاسمة على الصف الثامن.",
            drillFen = "6k1/5ppp/8/8/8/5Q2/5PPP/6K1 w - - 0 1",
            expectedMoveUci = "f3a8",
            hintArabic = "اقفز بالوزير قطريًا إلى a8 حيث يراقب الصف الثامن بالكامل."
        ),
        BeginnerLesson(
            id = "beg_07_castling",
            number = 7,
            titleArabic = "التبييت لحماية الملك",
            stageArabic = "القواعد الخاصة",
            explanationArabic = "التبييت هي النقلة الوحيدة التي تحرّك فيها قطعتين معًا (الملك خطوتين نحو الرخ، والرخ يقفز فوقه). يحمي التبييت ملكك ويدخل الرخ إلى المعركة.",
            demoFen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            highlightArrowUci = "e1g1",
            drillPromptArabic = "نفّذ التبييت القصير الآن لنقل الملك إلى أمان مربع g1.",
            drillFen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            expectedMoveUci = "e1g1",
            hintArabic = "حرّك الملك خطوتين من e1 إلى g1 ليتم التبييت القصير."
        ),
        BeginnerLesson(
            id = "beg_08_checkmate",
            number = 8,
            titleArabic = "التمييز بين الكش وكش مات",
            stageArabic = "الكش والمات",
            explanationArabic = "كش يعني تهديد الملك مع وجود مخرج؛ أما كش مات فتعني استحالة إنقاذ الملك بأي أكل أو تغطية أو هرب. احذر أيضًا من الخنق (Stalemate) عندما لا يملك الخصم أي نقلة قانونية دون كش!",
            demoFen = "4k3/4Q3/4K3/8/8/8/8/8 w - - 0 1",
            highlightArrowUci = "e7e8",
            drillPromptArabic = "ملكك يدعم الوزير في e6 — نفّذ كش مات مباشرة بالوزير.",
            drillFen = "4k3/4Q3/4K3/8/8/8/8/8 w - - 0 1",
            expectedMoveUci = "e7d7",
            hintArabic = "تحرّك بالوزير إلى d7 أو e8 مع حماية الملك من e6 لتنفيذ المات."
        ),
        BeginnerLesson(
            id = "beg_09_opening_principles",
            number = 9,
            titleArabic = "مبادئ الافتتاح الذهبية",
            stageArabic = "الاستراتيجية",
            explanationArabic = "في أول 10 نقلات التزم بثلاث قواعد: 1) احتل المركز بالبيادق والقطع، 2) انشر الفرسان والفيلة قبل الوزير، 3) بيّت ملكك مبكرًا ولا تحرّك نفس القطعة مرتين بلا سبب.",
            demoFen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
            highlightArrowUci = "b1c3",
            drillPromptArabic = "اتبع مبدأ الانتشار وانشر حصانك الثاني نحو المركز على مربع c3.",
            drillFen = "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 3 4",
            expectedMoveUci = "b1c3",
            hintArabic = "حرّك حصان جناح الوزير من b1 إلى c3."
        ),
        BeginnerLesson(
            id = "beg_10_first_game",
            number = 10,
            titleArabic = "مباراتك الأولى الكاملة",
            stageArabic = "التطبيق النهائي",
            explanationArabic = "أحسنت بالوصول للدرس العاشر! الآن طبّق كل ما تعلمته: التقط التهديد المجاني في هذا الموقف ثم واصل اللعب بمباراتك الكاملة الأولى ضد المحرك التعليمي.",
            demoFen = "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            highlightArrowUci = "f3g5",
            drillPromptArabic = "اقفز بالحصان نحو g5 لمهاجمة نقطة f7 الضعيفة بالتعاون مع الفيل!",
            drillFen = "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            expectedMoveUci = "f3g5",
            hintArabic = "حرّك الحصان من f3 إلى g5 لتهديد f7 بقطعتين."
        )
    )
}
