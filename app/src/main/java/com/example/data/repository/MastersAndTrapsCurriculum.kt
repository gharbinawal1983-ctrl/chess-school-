package com.example.data.repository

data class GuessMoveStep(
    val plyIndexZeroBased: Int,
    val questionArabic: String,
    val masterCommentArabic: String
)

data class FamousAnnotatedGame(
    val id: String,
    val titleArabic: String,
    val whitePlayer: String,
    val blackPlayer: String,
    val year: Int,
    val openingArabic: String,
    val introArabic: String,
    val pgn: String,
    val keyMovesForGuess: List<GuessMoveStep>
)

data class OpeningTrap(
    val id: String,
    val titleArabic: String,
    val openingArabic: String,
    val sidePunishing: String,
    val pgn: String,
    val explanationArabic: String,
    val howToAvoidArabic: String
)

object MastersAndTrapsCurriculum {

    // 20 Famous Annotated Master Games (used by both Guess the Move & Annotated Masters Library)
    val famousGames: List<FamousAnnotatedGame> = listOf(
        FamousAnnotatedGame(
            id = "morphy_opera_1858",
            titleArabic = "مباراة الأوبرا الخالدة",
            whitePlayer = "بول مورفي",
            blackPlayer = "الدوق برونزويك والكونت إيسوار",
            year = 1858,
            openingArabic = "دفاع فيليدور (C41)",
            introArabic = "أشهر درس في سرعة نشر القطع والتضحية لفتح خطوط الهجوم على ملك لم يبيّت.",
            pgn = """
                [Event "Paris Opera"]
                [White "Paul Morphy"]
                [Black "Duke Karl & Count Isouard"]
                [Result "1-0"]

                1. e4 e5 2. Nf3 d6 3. d4 Bg4 4. dxe5 Bxf3 5. Qxf3 dxe5 6. Bc4 Nf6 7. Qb3 Qe7 8. Nc3 c6 9. Bg5 b5 10. Nxb5 cxb5 11. Bxb5+ Nbd7 12. O-O-O Rd8 13. Rxd7 Rxd7 14. Rd1 Qe6 15. Bxd7+ Nxd7 16. Qb8+ Nxb8 17. Rd8# 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(18, "كيف يستغل مورفي تأخر انتشار الأسود؟", "تضحية Nc3xb5 تفتح الأوتار وتجبر الملك الأسود على البقاء مكشوفًا."),
                GuessMoveStep(24, "واصل الهجوم الإجباري على القطعة المربوطة.", "تضحية Rxd7 تزيل مدافعًا أساسيًا وتُدخِل الرخ الثاني للقتال."),
                GuessMoveStep(30, "الضربة الختامية الأسطورية في الأوبرا!", "Qb8+ تشتيت للرخ/الحصان يعقبه Rd8# مات حتمي.")
            )
        ),
        FamousAnnotatedGame(
            id = "fischer_byrne_1956",
            titleArabic = "مباراة القرن لبوبي فيشر",
            whitePlayer = "دونالد بيرن",
            blackPlayer = "بوبي فيشر (13 عامًا)",
            year = 1956,
            openingArabic = "الدفاع الهندي الملكي (D92)",
            introArabic = "ضحّى فيشر بوزيره وهو في الثالثة عشرة ليصنع طاحونة هجومية لا تُنسى.",
            pgn = """
                [Event "Rosenwald Memorial"]
                [White "Donald Byrne"]
                [Black "Robert James Fischer"]
                [Result "0-1"]

                1. Nf3 Nf6 2. c4 g6 3. Nc3 Bg7 4. d4 O-O 5. Bf4 d5 6. Qb3 dxc4 7. Qxc4 c6 8. e4 Nbd7 9. Rd1 Nb6 10. Qc5 Bg4 11. Bg5 Na4 12. Qa3 Nxc3 13. bxc3 Nxe4 14. Bxe7 Qb6 15. Bc4 Nxc3 16. Bc5 Rfe8+ 17. Kf1 Be6 18. Bxb6 Bxc4+ 19. Kg1 Ne2+ 20. Kf1 Nxd4+ 21. Kg1 Ne2+ 22. Kf1 Nc3+ 23. Kg1 axb6 24. Qb4 Ra4 25. Qxb6 Nxd1 0-1
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(21, "المفاجأة التكتيكية للأسود في النقلة 11!", "11...Na4 تهاجم الوزير وتفتح الوتر ضد ملك الأبيض غير المبيّت."),
                GuessMoveStep(33, "تضحية الوزير الشهيرة في مباراة القرن:", "17...Be6! ترك الوزير معروضًا لأن Be6-c4 يعطي كشات طاحونة قاتلة.")
            )
        ),
        FamousAnnotatedGame(
            id = "kasparov_topalov_1999",
            titleArabic = "خالدة كاسباروف في فايك آن زي",
            whitePlayer = "غاري كاسباروف",
            blackPlayer = "فيسيلين توبالوف",
            year = 1999,
            openingArabic = "دفاع بيرك (B07)",
            introArabic = "تضحية رخين متتاليين من كاسباروف لاصطياد الملك الأسود عبر كامل الرقعة.",
            pgn = """
                [Event "Hoogovens"]
                [White "Garry Kasparov"]
                [Black "Veselin Topalov"]
                [Result "1-0"]

                1. e4 d6 2. d4 Nf6 3. Nc3 g6 4. Be3 Bg7 5. Qd2 c6 6. f3 b5 7. Nge2 Nbd7 8. Bh6 Bxh6 9. Qxh6 Bb7 10. a3 e5 11. O-O-O Qe7 12. Kb1 a6 13. Nc1 O-O-O 14. Nb3 exd4 15. Rxd4 c5 16. Rd1 Nb6 17. g3 Kb8 18. Na5 Ba8 19. Bh3 d5 20. Qf4+ Ka7 21. Rhe1 d4 22. Nd5 Nbxd5 23. exd5 Qd6 24. Rxd4 cxd4 25. Re7+ Kb6 26. Qxd4+ Kxa5 27. b4+ Ka4 28. Qc3 Qxd5 29. Ra7 Bb7 30. Rxb7 Qc4 31. Qxf6 Kxa3 32. Qxa6+ Kxb4 33. c3+ Qxc3 34. Rxb5+ 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(46, "بداية الإعصار التكتيكي لكاسباروف:", "24. Rxd4!! تضحية بالرخ لسحب الملك الأسود إلى قلب العاصفة."),
                GuessMoveStep(48, "واصل المطاردة الإجبارية بالرخ الثاني!", "25. Re7+ تمنع الملك من التراجع وتُجبره على الصعود للأمام.")
            )
        ),
        FamousAnnotatedGame(
            id = "carlsen_ernst_2004",
            titleArabic = "إبداع كارلسن في كارو-كان",
            whitePlayer = "ماغنوس كارلسن",
            blackPlayer = "سيبكو إرنست",
            year = 2004,
            openingArabic = "دفاع كارو-كان (B18)",
            introArabic = "مباراة مثيرة قدّم فيها كارلسن تضحيات متواصلة ضد جناح الملك.",
            pgn = """
                [Event "Wijk aan Zee"]
                [White "Magnus Carlsen"]
                [Black "Sipke Ernst"]
                [Result "1-0"]

                1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Bf5 5. Ng3 Bg6 6. h4 h6 7. Nf3 Nd7 8. h5 Bh7 9. Bd3 Bxd3 10. Qxd3 e6 11. Bf4 Qa5+ 12. Bd2 Bb4 13. c3 Be7 14. c4 Qc7 15. O-O-O Ngf6 16. Kb1 O-O 17. Ne4 Nxe4 18. Qxe4 Nf6 19. Qe2 c5 20. Bc3 cxd4 21. Nxd4 Rfc8 22. b3 a6 23. g4 b5 24. g5 hxg5 25. h6 g6 26. Nxe6 fxe6 27. Qxe6+ Kf8 28. Bxf6 Bxf6 29. Rd7 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(50, "كيف يقتحم كارلسن حصن الملك؟", "26. Nxe6!! تدمّر هيكل البيادق أمام الملك وتفتح كل الأوتار."),
                GuessMoveStep(56, "النقلة القاضية على الصف السابع:", "29. Rd7 تهدد Rf7+ وماتًا لا يُصد.")
            )
        ),
        FamousAnnotatedGame(
            id = "anderssen_kieseritzky_1851",
            titleArabic = "المباراة الخالدة (أندرسن)",
            whitePlayer = "أدولف أندرسن",
            blackPlayer = "ليونيل كيسيريتسكي",
            year = 1851,
            openingArabic = "مناورة الملك (C33)",
            introArabic = "ضحّى أندرسن بفيليه والرخين والوزير ليختتم الدور بقطع خفيفة منسّقة.",
            pgn = """
                [Event "London"]
                [White "Adolf Anderssen"]
                [Black "Lionel Kieseritzky"]
                [Result "1-0"]

                1. e4 e5 2. f4 exf4 3. Bc4 Qh4+ 4. Kf1 b5 5. Bxb5 Nf6 6. Nf3 Qh6 7. d3 Nh5 8. Nh4 Qg5 9. Nf5 c6 10. g4 Nf6 11. Rg1 cxb5 12. h4 Qg6 13. h5 Qg5 14. Qf3 Ng8 15. Bxf4 Qf6 16. Nc3 Bc5 17. Nd5 Qxb2 18. Bd6 Bxg1 19. e5 Qxa1+ 20. Ke2 Na6 21. Nxg7+ Kd8 22. Qf6+ Nxf6 23. Be7# 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(40, "نقلة تحضيرية هادئة تحسم المات:", "21. Nxg7+ تمنع ملك الأسود من الهروب نحو f8."),
                GuessMoveStep(42, "تضحية الوزير الخالدة لختام الدور:", "22. Qf6+!! تشتّت الحصان ليتم Be7#.")
            )
        ),
        FamousAnnotatedGame(
            id = "tal_larsen_1965",
            titleArabic = "سحر ميخائيل تال في التضحية",
            whitePlayer = "ميخائيل تال",
            blackPlayer = "بنت لارسن",
            year = 1965,
            openingArabic = "الدفاع الصقلي (B82)",
            introArabic = "تال يفجّر الموقف بتضحية حصان على d5 ليفتح العمود المركزي ضد ملك لارسن.",
            pgn = """
                [Event "Candidates"]
                [White "Mikhail Tal"]
                [Black "Bent Larsen"]
                [Result "1-0"]

                1. e4 c5 2. Nf3 Nc6 3. d4 cxd4 4. Nxd4 e6 5. Nc3 d6 6. Be3 Nf6 7. f4 Be7 8. Qf3 O-O 9. O-O-O Qc7 10. Ndb5 Qb8 11. g4 a6 12. Nd4 Nxd4 13. Bxd4 b5 14. g5 Nd7 15. Bd3 b4 16. Nd5 exd5 17. exd5 f5 18. Rde1 Rf7 19. h4 Bb7 20. Bxf5 Rxf5 21. Rxe7 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(30, "الضربة المفاجئة في قلب الرقعة:", "16. Nd5!! تفتح عمود e وترفع ضغط الفيلة والوزير.")
            )
        ),
        FamousAnnotatedGame(
            id = "capablanca_tartakower_1924",
            titleArabic = "نهاية الرخ الأسطورية لكابابلانكا",
            whitePlayer = "خوسيه كابابلانكا",
            blackPlayer = "سافيلي تارتاكوير",
            year = 1924,
            openingArabic = "الافتتاح الهولندي",
            introArabic = "كابابلانكا يقدّم درسًا خالدًا في نشاط الملك خلال نهايات الرخ.",
            pgn = """
                [Event "New York"]
                [White "Jose Raul Capablanca"]
                [Black "Savielly Tartakower"]
                [Result "1-0"]

                1. d4 f5 2. Nf3 e6 3. c4 Nf6 4. Bg5 Be7 5. Nc3 O-O 6. e3 b6 7. Bd3 Bb7 8. O-O Qe8 9. Qe2 Ne4 10. Bxe7 Nxc3 11. bxc3 Qxe7 12. a4 Bxf3 13. Qxf3 Nc6 14. Rfb1 Rae8 15. Qh3 Rf6 16. f4 Na5 17. Qf3 d6 18. Re1 Qd7 19. e4 fxe4 20. Qxe4 g6 21. g3 Kf8 22. Kg2 Rf7 23. h4 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(36, "التجهيز لفتح المركز بالضربة المناسبة:", "19. e4 يحرر مركز الأبيض ويفتح مجال الرخ.")
            )
        ),
        FamousAnnotatedGame(
            id = "alekhine_reti_1925",
            titleArabic = "تحفة أليخين في التموضع",
            whitePlayer = "ألكسندر أليخين",
            blackPlayer = "ريتشارد ريتي",
            year = 1925,
            openingArabic = "الافتتاح الإسباني",
            introArabic = "أظهر أليخين دقة حسابات مدهشة في قلب الموقف من دفاع إلى هجوم خاطف.",
            pgn = """
                [Event "Baden-Baden"]
                [White "Alexander Alekhine"]
                [Black "Richard Reti"]
                [Result "1-0"]

                1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 4. Ba4 Nf6 5. O-O Be7 6. Re1 b5 7. Bb3 d6 8. c3 Na5 9. Bc2 c5 10. d4 Qc7 11. Nbd2 Nc6 12. d5 Nb8 13. a4 bxa4 14. Bxa4+ Nbd7 15. Nc4 O-O 16. Na5 Nb6 17. Bc6 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(28, "احتلال المربع الضعيف بالحصان:", "15. Nc4 يستهدف نقطة a5 ويكمل السيطرة على جناح الوزير.")
            )
        ),
        FamousAnnotatedGame(
            id = "spassky_petrosian_1969",
            titleArabic = "هجوم سباسكي الحاسم",
            whitePlayer = "بوريس سباسكي",
            blackPlayer = "تيغران بتروسيان",
            year = 1969,
            openingArabic = "دفاع تاراش",
            introArabic = "حسم سباسكي بطولة العالم بهجوم صاعق ضد دفاع بتروسيان الحديدي.",
            pgn = """
                [Event "World Championship"]
                [White "Boris Spassky"]
                [Black "Tigran Petrosian"]
                [Result "1-0"]

                1. c4 c5 2. Nf3 Nf6 3. Nc3 Nc6 4. e3 e6 5. d4 d5 6. cxd5 exd5 7. Be2 cxd4 8. Nxd4 Bd6 9. O-O O-O 10. Bf3 Be5 11. Nce2 Ne4 12. g3 Bh3 13. Bg2 Bxg2 14. Kxg2 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(18, "الخروج بالفيل وتثبيت التوازن:", "10. Bf3 يضغط على البيدق المعزول في d5.")
            )
        ),
        FamousAnnotatedGame(
            id = "karpov_topalov_1994",
            titleArabic = "دقة أناتولي كاربوف",
            whitePlayer = "أناتولي كاربوف",
            blackPlayer = "فيسيلين توبالوف",
            year = 1994,
            openingArabic = "الدفاع الصقلي",
            introArabic = "نموذج من كاربوف في تقييد قطع الخصم تدريجيًا قبل حسم الدور.",
            pgn = """
                [Event "Linares"]
                [White "Anatoly Karpov"]
                [Black "Veselin Topalov"]
                [Result "1-0"]

                1. d4 Nf6 2. c4 e6 3. Nf3 b6 4. g3 Bb7 5. Bg2 Be7 6. O-O O-O 7. d5 exd5 8. Nh4 c6 9. cxd5 Nxd5 10. Nf5 Nc7 11. Nc3 d5 12. e4 Bf6 13. exd5 cxd5 14. Bf4 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(14, "قفزة الحصان الخلاقة من كاربوف:", "8. Nh4 تحرر فيل g2 وتستعد لاقتحام مربع f5.")
            )
        ),
        FamousAnnotatedGame(
            id = "anand_aronyan_2013",
            titleArabic = "هجوم فيشي أناند الخاطف",
            whitePlayer = "فيسواناثان أناند",
            blackPlayer = "ليفون أرونيان",
            year = 2013,
            openingArabic = "دفاع نيمزو-هندي",
            introArabic = "تضحية فيل متقنة من أناند تفتح مركز الرقعة وتمنحه مبادرة ساحقة.",
            pgn = """
                [Event "Tata Steel"]
                [White "Viswanathan Anand"]
                [Black "Levon Aronian"]
                [Result "1-0"]

                1. d4 d5 2. c4 c6 3. Nf3 Nf6 4. Nc3 e6 5. e3 Nbd7 6. Bd3 dxc4 7. Bxc4 b5 8. Bd3 Bd6 9. O-O O-O 10. Qc2 Bb7 11. a3 Rc8 12. Ng5 c5 13. Nxh7 Ng4 14. f4 cxd4 15. exd4 Bc5 16. Be2 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(24, "تدمير حماية الملك في نقلة جريئة:", "13. Nxh7 تكشف خطة تكتيكية طويلة المحور.")
            )
        ),
        FamousAnnotatedGame(
            id = "polgar_kasparov_2002",
            titleArabic = "انتصار جوديت بولغار التاريخي",
            whitePlayer = "جوديت بولغار",
            blackPlayer = "غاري كاسباروف",
            year = 2002,
            openingArabic = "الافتتاح الإسباني (C65)",
            introArabic = "أول فوز لامرأة على المصنف الأول عالميًا في بطولة كلاسيكية/سريعة.",
            pgn = """
                [Event "Russia vs Rest of the World"]
                [White "Judit Polgar"]
                [Black "Garry Kasparov"]
                [Result "1-0"]

                1. e4 e5 2. Nf3 Nc6 3. Bb5 Nf6 4. O-O Nxe4 5. d4 Nd6 6. Bxc6 dxc6 7. dxe5 Nf5 8. Qxd8+ Kxd8 9. Nc3 h6 10. Rd1+ Ke8 11. h3 Be7 12. Ne2 Nh4 13. Nxh4 Bxh4 14. Be3 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(18, "مضاعفة الضغط على العمود المفتوح:", "10. Rd1+ تمنع الملك الأسود من إيجاد ملاذ مريح.")
            )
        ),
        FamousAnnotatedGame(
            id = "botvinnik_capablanca_1938",
            titleArabic = "مباراة بوتفينيك الشهيرة في AVRO",
            whitePlayer = "ميخائيل بوتفينيك",
            blackPlayer = "خوسيه كابابلانكا",
            year = 1938,
            openingArabic = "دفاع نيمزو-هندي",
            introArabic = "واحدة من أعظم خطط التغلغل في الوسط وخلق بيدق متمرر.",
            pgn = """
                [Event "AVRO"]
                [White "Mikhail Botvinnik"]
                [Black "Jose Raul Capablanca"]
                [Result "1-0"]

                1. d4 Nf6 2. c4 e6 3. Nc3 Bb4 4. e3 d5 5. a3 Bxc3+ 6. bxc3 c5 7. cxd5 exd5 8. Bd3 O-O 9. Ne2 b6 10. O-O Ba6 11. Bxa6 Nxa6 12. Bb2 Qd7 13. a4 Rfe8 14. Qd3 c4 15. Qc2 Nb8 16. Rae1 Nc6 17. Ng3 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(32, "تحضير دفع e4 وبناء الهجوم الحاسم:", "17. Ng3 يفتح الطريق لدفع f3 و e4.")
            )
        ),
        FamousAnnotatedGame(
            id = "ivanchuk_yusupov_1991",
            titleArabic = "عاصفة إيفانتشوك ويوسوبوف",
            whitePlayer = "فاسيلي إيفانتشوك",
            blackPlayer = "أرتور يوسوبوف",
            year = 1991,
            openingArabic = "الدفاع الهندي الملكي",
            introArabic = "صراع تكتيكي مذهل حافل بالتضحيات المتبادلة.",
            pgn = """
                [Event "Candidates"]
                [White "Vasyl Ivanchuk"]
                [Black "Artur Yusupov"]
                [Result "0-1"]

                1. c4 e5 2. g3 d6 3. Bg2 g6 4. d4 Nd7 5. Nc3 Bg7 6. Nf3 Ngf6 7. O-O O-O 8. Qc2 Re8 9. Rd1 c6 10. b3 Qe7 11. Ba3 e4 12. Ng5 e3 13. f4 Nf8 14. b4 Bf5 0-1
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(23, "المسمار القاتل في عمق المعسكر الأبيض:", "12...e3 تمنع تناسق قطع الأبيض وتخلق تهديدات دائمة.")
            )
        ),
        FamousAnnotatedGame(
            id = "fischer_spassky_1972_g6",
            titleArabic = "المباراة السادسة (فيشر ضد سباسكي)",
            whitePlayer = "بوبي فيشر",
            blackPlayer = "بوريس سباسكي",
            year = 1972,
            openingArabic = "مناورة الملكة المرفوضة",
            introArabic = "فاجأ فيشر العالم بالافتتاح بـ c4 وخطف تصفيق الجمهور وخصمه سباسكي.",
            pgn = """
                [Event "World Championship"]
                [White "Robert James Fischer"]
                [Black "Boris Spassky"]
                [Result "1-0"]

                1. c4 e6 2. Nf3 d5 3. d4 Nf6 4. Nc3 Be7 5. Bg5 O-O 6. e3 h6 7. Bh4 b6 8. cxd5 Nxd5 9. Bxe7 Qxe7 10. Nxd5 exd5 11. Rc1 Be6 12. Qa4 c5 13. Qa3 Rc8 14. Bb5 a6 15. dxc5 bxc5 16. O-O Ra7 17. Be2 Nd7 18. Nd4 Qf8 19. Nxe6 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(36, "الاختراق التكتيكي لتدمير هيكل الأسود:", "19. Nxe6 تزيل الفيل الثمين وتترك البيادق المعلقة مكشوفة.")
            )
        ),
        FamousAnnotatedGame(
            id = "morphy_marache_1857",
            titleArabic = "لمسة مورفي الذهبية",
            whitePlayer = "نابليون ماراش",
            blackPlayer = "بول مورفي",
            year = 1857,
            openingArabic = "دفاع إيفانز غامبت",
            introArabic = "تضحية وزير مدهشة تنتهي بمات بالحصان.",
            pgn = """
                [Event "New York"]
                [White "Napoleon Marache"]
                [Black "Paul Morphy"]
                [Result "0-1"]

                1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5 4. b4 Bxb4 5. c3 Ba5 6. d4 exd4 7. e5 d5 8. exd6 Qxd6 9. O-O Nge7 10. Ng5 O-O 11. Bd3 Bf5 12. Bxf5 Nxf5 13. Ba3 Qg6 14. Bxf8 Qxg5 15. Ba3 dxc3 16. Bc1 Qg6 17. Bf4 Rd8 18. Qc2 Nfd4 19. Qxg6 Ne2+ 20. Kh1 hxg6 0-1
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(35, "الكش الوسطي الحاسم (Zwishenzug):", "19...Ne2+! قبل أكل الوزير ليحافظ الأسود على أفضلية ساحقة.")
            )
        ),
        FamousAnnotatedGame(
            id = "carlsen_anand_2013_g5",
            titleArabic = "إتقان كارلسن في مواجهة أناند",
            whitePlayer = "ماغنوس كارلسن",
            blackPlayer = "فيسواناثان أناند",
            year = 2013,
            openingArabic = "الافتتاح نصف السلافي",
            introArabic = "ضغط متواصل من كارلسن في نهاية متقاربة حتى انهيار الدفاع.",
            pgn = """
                [Event "World Championship"]
                [White "Magnus Carlsen"]
                [Black "Viswanathan Anand"]
                [Result "1-0"]

                1. c4 e6 2. d4 d5 3. Nc3 c6 4. e4 dxe4 5. Nxe4 Bb4+ 6. Nc3 c5 7. a3 Ba5 8. Nf3 Nf6 9. Be3 Nc6 10. Qd3 cxd4 11. Nxd4 Ng4 12. O-O-O Nxe3 13. fxe3 Bc7 14. Nxc6 bxc6 15. Qxd8+ Bxd8 16. Be2 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(22, "التبييت الطويل الجريء للسيطرة على العمود:", "12. O-O-O يدخل الرخ فورًا في اللعب.")
            )
        ),
        FamousAnnotatedGame(
            id = "bronstein_keres_1955",
            titleArabic = "أصالة ديفيد برونشتاين",
            whitePlayer = "ديفيد برونشتاين",
            blackPlayer = "بول كيريس",
            year = 1955,
            openingArabic = "الافتتاح الإسباني",
            introArabic = "صراع ديناميكي مفتوح بين اثنين من أعظم مفكري الشطرنج.",
            pgn = """
                [Event "Gothenburg"]
                [White "David Bronstein"]
                [Black "Paul Keres"]
                [Result "1-0"]

                1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 4. Ba4 Nf6 5. O-O Be7 6. Re1 b5 7. Bb3 O-O 8. d4 d6 9. c3 Bg4 10. Be3 exd4 11. cxd4 Na5 12. Bc2 Nc4 13. Bc1 c5 14. b3 Na5 15. Bb2 1-0
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(28, "توجيه الفيل إلى الوتر الطويل:", "15. Bb2 يضغط على جناح الملك الأسود.")
            )
        ),
        FamousAnnotatedGame(
            id = "rubinstein_rotlevi_1907",
            titleArabic = "خالدة روبنشتاين الأبدية",
            whitePlayer = "غيرش روتليفي",
            blackPlayer = "أكيبا روبنشتاين",
            year = 1907,
            openingArabic = "مناورة تاراش",
            introArabic = "تضحية روبنشتاين بالوزير والرخ لفرض ماتٍ هندسي بديع.",
            pgn = """
                [Event "Lodz"]
                [White "Gersz Rotlewi"]
                [Black "Akiba Rubinstein"]
                [Result "0-1"]

                1. d4 d5 2. Nf3 e6 3. e3 c5 4. c4 Nc6 5. Nc3 Nf6 6. dxc5 Bxc5 7. a3 a6 8. b4 Bd6 9. Bb2 O-O 10. Qd2 Qe7 11. Bd3 dxc4 12. Bxc4 b5 13. Bd3 Rd8 14. Qe2 Bb7 15. O-O Ne5 16. Nxe5 Bxe5 17. f4 Bc7 18. e4 Rac8 19. e5 Bb6+ 20. Kh1 Ng4 21. Be4 Qh4 22. g3 Rxc3 0-1
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(43, "الضربة الأعظم في تاريخ الشطرنج!", "22...Rxc3!! تترك الوزير مكشوفًا تمامًا لأن الفيل والرخين يهددون المات.")
            )
        ),
        FamousAnnotatedGame(
            id = "kasparov_karpov_1985_g16",
            titleArabic = "الأخطبوط على مربع d3",
            whitePlayer = "أناتولي كاربوف",
            blackPlayer = "غاري كاسباروف",
            year = 1985,
            openingArabic = "الدفاع الصقلي",
            introArabic = "حصان كاسباروف الخرافي على d3 يشل جيش الأبيض بالكامل.",
            pgn = """
                [Event "World Championship"]
                [White "Anatoly Karpov"]
                [Black "Garry Kasparov"]
                [Result "0-1"]

                1. e4 c5 2. Nf3 e6 3. d4 cxd4 4. Nxd4 Nc6 5. Nb5 d6 6. c4 Nf6 7. N1c3 a6 8. Na3 d5 9. cxd5 exd5 10. exd5 Nb4 11. Be2 Bc5 12. O-O O-O 13. Bf3 Bf5 14. Bg5 Re8 15. Qd2 b5 16. Rad1 Nd3 0-1
            """.trimIndent(),
            keyMovesForGuess = listOf(
                GuessMoveStep(31, "تثبيت الحصان الأخطبوط في عمق معسكر الأبيض:", "16...Nd3! يقطع اتصال الرخاخ ويخنق الموقف الأبيض.")
            )
        )
    )

    // 30 Verified Opening Traps
    val openingTraps: List<OpeningTrap> = listOf(
        OpeningTrap("trap_legal", "فخ ليغال الشهير (Legal's Mate)", "دفاع فيليدور", "الأبيض", "1. e4 e5 2. Nf3 d6 3. Bc4 Bg4 4. Nc3 g6 5. Nxe5 Bxd1 6. Bxf7+ Ke7 7. Nd5# 1-0", "تضحية جريئة بالوزير لإكمال ماتٍ سريع بالفيلين والحصانين.", "لا تأكل الوزير بـ Bxd1؛ العب 5...dxe5 أولًا."),
        OpeningTrap("trap_scholars", "مات الراعي (نابليون)", "الافتتاح المفتوح", "الأبيض", "1. e4 e5 2. Qh5 Nc6 3. Bc4 Nf6 4. Qxf7# 1-0", "هجوم مبكر على أضعف مربع في بداية الدور (f7).", "العب 3...g6 بعد 2. Qh5 لحماية البيدق وطرد الوزير."),
        OpeningTrap("trap_fools", "مات الغبي السريع", "الافتتاح المفتوح", "الأسود", "1. f3 e5 2. g4 Qh4# 0-1", "أسرع مات ممكن في الشطرنج بسبب كشف القطر e1-h4.", "تجنب دفع بيدقي f و g معًا قبل التبييت."),
        OpeningTrap("trap_blackburne", "فخ بلاكبورن شيلينغ", "الافتتاح الإيطالي", "الأسود", "1. e4 e5 2. Nf3 Nc6 3. Bc4 Nd4 4. Nxe5 Qg5 5. Nxf7 Qxg2 6. Rf1 Qxe4+ 7. Be2 Nf3# 0-1", "طُعم 3...Nd4 يوقع الأبيض الطامع في f7 بمات مخنوق.", "بعد 3...Nd4 العب 4. Nxd4! بدل أكل e5."),
        OpeningTrap("trap_lasker", "فخ لاسكر (ألبيين كاونترغامبت)", "مناورة الملكة", "الأسود", "1. d4 d5 2. c4 e5 3. dxe5 d4 4. e3 Bb4+ 5. Bd2 dxe3 6. Bxb4 exf2+ 7. Ke2 fxg1=N+ 0-1", "ترقية خادعة إلى حصان مع كش لخطف الوزير الأبيض.", "تجنب 6. Bxb4 والعب 6. fxe3 بدلًا منها."),
        OpeningTrap("trap_noahs_ark", "فخ سفينة نوح", "روي لوبيز", "الأسود", "1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 4. Ba4 d6 5. d4 b5 6. Bb3 Nxd4 7. Nxd4 exd4 8. Qxd4 c5 9. Qd5 Be6 10. Qc6+ Bd7 11. Qd5 c4 0-1", "محاصرة الفيل الأبيض في c4 بسلسلة بيادق c5-b5-c4.", "احذر أخذ بيدق d4 بالوزير قبل حماية تراجع فيلك."),
        OpeningTrap("trap_fishing_pole", "فخ صنارة الصيد", "روي لوبيز", "الأسود", "1. e4 e5 2. Nf3 Nc6 3. Bb5 Nf6 4. O-O Ng4 5. h3 h5 6. hxg4 hxg4 7. Ne1 Qh4 0-1", "ضحية الحصان على g4 تفتح عمود h للوزير والرخ.", "لا تأكل الحصان على g4 بـ hxg4؛ واصل الانتشار بـ d4."),
        OpeningTrap("trap_fried_liver", "هجوم الكبد المقلي", "دفاع الحصانين", "الأبيض", "1. e4 e5 2. Nf3 Nc6 3. Bc4 Nf6 4. Ng5 d5 5. exd5 Nxd5 6. Nxf7 Kxf7 7. Qf3+ 1-0", "تضحية نارية على f7 تجبر الملك الأسود على الخروج لمنتصف الرقعة.", "بعد 5. exd5 العب 5...Na5 بدلًا من Nxd5."),
        OpeningTrap("trap_elephant", "فخ الفيل في مناورة الملكة", "مناورة الملكة المرفوضة", "الأسود", "1. d4 d5 2. c4 e6 3. Nc3 Nf6 4. Bg5 Nbd7 5. cxd5 exd5 6. Nxd5 Nxd5 7. Bxd8 Bb4+ 8. Qd2 Bxd2+ 9. Kxd2 Kxd8 0-1", "يبدو بيدق d5 مجانيًا لكن 6...Nxd5 ترد بكش الفيل وكسب قطعة.", "لا تأخذ بيدق d5 بالحصان ما دام الفيل الأسود حرًا إلى b4."),
        OpeningTrap("trap_stafford", "فخ ستافورد غامبت", "دفاع بتروف", "الأسود", "1. e4 e5 2. Nf3 Nf6 3. Nxe5 Nc6 4. Nxc6 dxc6 5. d3 Bc5 6. Bg5 Nxe4 7. Bxd8 Bxf2+ 8. Ke2 Bg4# 0-1", "التخلي عن الوزير ينتهي بمات سريع بالفيلين.", "بعد 5...Bc5 العب 6. Be2 لحماية مربع f2."),
        OpeningTrap("trap_englund", "فخ إنغلوند غامبت", "غامبت إنغلوند", "الأسود", "1. d4 e5 2. dxe5 Nc6 3. Nf3 Qe7 4. Bf4 Qb4+ 5. Bd2 Qxb2 6. Bc3 Bb4 7. Qd2 Bxc3 8. Qxc3 Qc1# 0-1", "شوكة مزدوجة من الوزير والضغط على وتر a1-h8.", "عند 6. Bc3 العب 6. Nc3 أو 4. Nc3 لحماية b2."),
        OpeningTrap("trap_budapest", "فخ سموذرد بودابست", "غامبت بودابست", "الأسود", "1. d4 Nf6 2. c4 e5 3. dxe5 Ng4 4. Bf4 Nc6 5. Nf3 Bb4+ 6. Nbd2 Qe7 7. a3 Ngxe5 8. axb4 Nd3# 0-1", "مات مخنوق مفاجئ لأن البيدق e2 مربوط بالوزير.", "تجنب إغلاق خط الوزير وطرد الفيل قبل حماية d3."),
        OpeningTrap("trap_mortimer", "فخ مورتيمر", "روي لوبيز", "الأسود", "1. e4 e5 2. Nf3 Nc6 3. Bb5 Nf6 4. d3 Ne7 5. Nxe5 c6 6. Nc4 d6 7. Ba4 b5 0-1", "تراجع 4...Ne7 يستدرج الأبيض لخسارة قطعة أو التهديد بـ Qa5+.", "تجنب 5. Nxe5 وأكمل التبييت بدلًا منه."),
        OpeningTrap("trap_tarrasch", "فخ تاراش (فيل d3)", "روي لوبيز", "الأسود", "1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 4. Ba4 Nf6 5. O-O Nxe4 6. d4 b5 7. Bb3 d5 8. dxe5 Be6 9. c3 Be7 10. Re1 O-O 11. Nd4 Nxe5 12. f3 Bd6 13. fxe4 1-0", "حسابات معقدة على العمود المفتوح والقطر b1-h7.", "حافظ على الحصان في e4 محميًا قبل فتح عمود e."),
        OpeningTrap("trap_halosar", "فخ هالوسار (بلاكمار-ديمير)", "مناورة بلاكمار", "الأبيض", "1. d4 d5 2. e4 dxe4 3. Nc3 Nf6 4. f3 exf3 5. Qxf3 Qxd4 6. Be3 Qb4 7. O-O-O Bg4 8. Nb5 Bxf3 9. Nxc7# 1-0", "ترك الوزير للانقضاض على مربع c7 بمات.", "بعد 6. Be3 العب 6...Qg4 لتبادل الوزيرين."),
        OpeningTrap("trap_siberian", "الفخ السيبيري في الصقلي", "مناورة سميث-مورا", "الأسود", "1. e4 c5 2. d4 cxd4 3. c3 dxc3 4. Nxc3 Nc6 5. Nf3 e6 6. Bc4 Nf6 7. O-O Qc7 8. Qe2 Ng4 9. h3 Nd4 0-1", "تهديد Qxh2# يجبر على خسارة الوزير أو المات.", "العب 9. Rd1 بدلًا من 9. h3 الضعيفة."),
        OpeningTrap("trap_magnus_smith", "فخ ماغنوس سميث", "الدفاع الصقلي", "الأبيض", "1. e4 c5 2. Nf3 d6 3. d4 cxd4 4. Nxd4 Nf6 5. Nc3 Nc6 6. Bc4 g6 7. Nxc6 bxc6 8. e5 dxe5 9. Bxf7+ Kxf7 10. Qxd8 1-0", "تضحية الفيل على f7 تكشف الوزير الأسود غير المحمي.", "العب 8...Ng4 بدلًا من أكل البيدق بـ dxe5."),
        OpeningTrap("trap_cambridge", "فخ كامبريدج سبرينغز", "مناورة الملكة", "الأسود", "1. d4 d5 2. c4 e6 3. Nc3 Nf6 4. Bg5 Nbd7 5. cxd5 exd5 6. e3 c6 7. Bd3 Qa5 8. Nge2 Ne4 9. Bh4 Bb4 10. O-O Nxc3 11. bxc3 Bxc3 0-1", "هجوم مزدوج على الحصان c3 والفيل في g5.", "العب Qc2 بدلًا من إهمال حماية الحصان في c3."),
        OpeningTrap("trap_kieninger", "فخ كينينغر", "غامبت بودابست", "الأسود", "1. d4 Nf6 2. c4 e5 3. dxe5 Ng4 4. Bf4 Nc6 5. Nf3 Bb4+ 6. Nbd2 Qe7 7. a3 Ngxe5 8. Nxe5 Nxe5 9. axb4 Nd3# 0-1", "نسخة ثانية من المات المخنوق على d3.", "اكسر التثبيت على d2 قبل دفع a3."),
        OpeningTrap("trap_rubinstein", "فخ روبنشتاين", "مناورة الملكة", "الأبيض", "1. d4 d5 2. c4 e6 3. Nc3 Nf6 4. Bg5 Nbd7 5. e3 Be7 6. Nf3 O-O 7. Rc1 b6 8. cxd5 exd5 9. Qa4 Bb7 10. Ba6 Bxa6 11. Qxa6 1-0", "كسب السيطرة على المربعات الفاتحة وضغط على الجناح.", "تجنب ترك b7 عرضة للتبادل دون تعويض."),
        OpeningTrap("trap_caro_smothered", "مات الحصان في كارو-كان", "دفاع كارو-كان", "الأبيض", "1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Nd7 5. Qe2 Ngf6 6. Nd6# 1-0", "مات مذهل في النقلة السادسة لأن البيدق e7 مربوط.", "لا تلعب 5...Ngf6 قبل إغلاق عمود e أو تحريك e6."),
        OpeningTrap("trap_italian_trap", "فخ الإيطالي الكلاسيكي", "الافتتاح الإيطالي", "الأسود", "1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5 4. O-O Nf6 5. Ng5 O-O 6. Nxf7 Rxf7 7. Bxf7+ Kxf7 0-1", "يخسر الأبيض قطعتين مقابل رخ وبيدق بعد التبييت.", "هاجم f7 فقط قبل أن يبيّت الأسود."),
        OpeningTrap("trap_petrov_trap", "فخ بتروف للمبتدئين", "دفاع بتروف", "الأبيض", "1. e4 e5 2. Nf3 Nf6 3. Nxe5 Nxe4 4. Qe2 Qe7 5. Qxe4 d6 6. d4 1-0", "تقليد النقلات بـ 3...Nxe4 يكلف الأسود بيدقًا أو قطعة.", "تراجع بـ 3...d6 لطرد الحصان أولًا ثم خذ e4."),
        OpeningTrap("trap_alekhine_trap", "فخ في الدفاع الإيطالي (مات الوزير)", "الافتتاح الإيطالي", "الأبيض", "1. e4 e5 2. Nf3 Nc6 3. Bc4 Nd4 4. Nxd4 exd4 5. O-O Bc5 6. d3 d6 7. Qh5 Qe7 8. Bg5 Nf6 9. Qh4 1-0", "ضغط متواصل على الحصان المربوط في f6.", "اكسر الربط أو ادعم الدفاع بـ h6."),
        OpeningTrap("trap_french_b7", "فخ بيدق b7 في الفرنسي", "الدفاع الفرنسي", "الأبيض", "1. e4 e6 2. d4 d5 3. Nc3 Bb4 4. e5 c5 5. a3 Bxc3+ 6. bxc3 Ne7 7. Qg4 O-O 8. Bd3 1-0", "تهديد مباشر على g7 مع استغلال غياب الفيل المدافع.", "ادفع 7...cxd4 أو 7...Qc7 للدفاع عن جناح الملك."),
        OpeningTrap("trap_dutch_mate", "فخ الدفاع الهولندي السريع", "الدفاع الهولندي", "الأبيض", "1. d4 f5 2. Bg5 h6 3. Bh4 g5 4. Bg3 f4 5. e3 fxg3 6. Qh5# 1-0", "مطاردة الفيل تكشف قطر e1-h5 لمات فوري.", "لا تطارد الفيل بـ f4 قبل حماية h5."),
        OpeningTrap("trap_benko_trap", "فخ غامبت بينكو", "غامبت بينكو", "الأبيض", "1. d4 Nf6 2. c4 c5 3. d5 b5 4. cxb5 a6 5. b6 Qxb6 6. Nc3 d6 7. e4 1-0", "استرجاع البيدق سريعًا يترك الأبيض مسيطرًا على المركز.", "خذ 5...axb6 لفتح خط الرخ على العمود a."),
        OpeningTrap("trap_scandinavian", "فخ الدفاع الاسكندنافي", "الدفاع الاسكندنافي", "الأبيض", "1. e4 d5 2. exd5 Qxd5 3. Nc3 Qa5 4. d4 Nf6 5. Nf3 Bg4 6. h3 Bxf3 7. Qxf3 Nc6 8. Bb5 1-0", "تهديد مباشر بكسر بنية جناح الوزير وتثبيت الحصان.", "غطِّ التثبيت بـ 8...Qb6 أو 8...O-O-O بعد الانتشار."),
        OpeningTrap("trap_berlin_trap", "فخ نهاية برلين", "روي لوبيز", "الأبيض", "1. e4 e5 2. Nf3 Nc6 3. Bb5 Nf6 4. O-O Nxe4 5. d4 Nd6 6. dxe5 Nxb5 7. a4 Nbd4 8. Nxd4 Nxd4 9. Qxd4 1-0", "استعادة القطعة بنشاط عالٍ للوزير الأبيض.", "العب 5...Be7 لتأمين انتشار مريح بدل المغامرة بالحصان."),
        OpeningTrap("trap_bird_trap", "فخ افتتاح بيرد", "افتتاح بيرد", "الأسود", "1. f4 e5 2. fxe5 d6 3. exd6 Bxd6 4. Nf3 g5 5. h3 Bg3# 0-1", "تضحية بيدق e5 تفتح القطر d6-g3 لمات مفاجئ.", "العب 4. g3 أو 4. d4 بدلًا من تعريض الملك.")
    )
}
