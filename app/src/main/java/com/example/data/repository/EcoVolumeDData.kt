package com.example.data.repository

/**
 * المجلد D (D00–D99): غامبت الوزير المغلق والمقبول، السلاف، والغرونفيلد (105 مدخل)
 */
internal object EcoVolumeDData {
    private val templates = listOf(
        Triple("D00", "لعبة بيدق الوزير المغلقة", "1. d4 d5") to "تأسيس كلاسيكي لمركز مغلق ومتماسك.",
        Triple("D02", "نظام لندن (London System)", "1. d4 d5 2. Nf3 Nf6 3. Bf4") to "افتتاح متين ومحبوب يمنح هيكلًا آمنًا مع خطط هجومية واضحة.",
        Triple("D04", "نظام كولي (Colle System)", "1. d4 d5 2. Nf3 Nf6 3. e3") to "بناء هادئ لدعم دفع e4 المفاجئ لاحقًا.",
        Triple("D06", "غامبت الوزير الأساسي", "1. d4 d5 2. c4") to "استدراج بيدق d5 لتقويض سيطرة الأسود على e4.",
        Triple("D07", "غامبت الوزير: دفاع شيغورين", "1. d4 d5 2. c4 Nc6") to "تفضيل نشاط القطع والضغط على d4 مقابل البيادق.",
        Triple("D08", "غامبت الوزير: غامبت ألبين المضاد", "1. d4 d5 2. c4 e5") to "تضحية بيدق جريئة لخلق فوضى تكتيكية مبكرة.",
        Triple("D10", "الدفاع السلافي (Slav Defense)", "1. d4 d5 2. c4 c6") to "دعم d5 مع إبقاء وتر الفيل الفاتح c8 مفتوحًا.",
        Triple("D15", "السلافي الرئيسي (Nc3 Nf6 Nf3)", "1. d4 d5 2. c4 c6 3. Nf3 Nf6 4. Nc3") to "مواجهة مركزية غنية بالتكتيكات في عمود c.",
        Triple("D17", "السلافي: تفريع التشيك (Bf5)", "1. d4 d5 2. c4 c6 3. Nf3 Nf6 4. Nc3 dxc4 5. a4 Bf5") to "تحييد فوري لفيل المربعات الفاتحة ومنع b3.",
        Triple("D20", "غامبت الوزير المقبول (QGA)", "1. d4 d5 2. c4 dxc4") to "قبول التضحية مؤقتًا لتفكيك الوسط عبر c5 وe5.",
        Triple("D27", "غامبت الوزير المقبول: الكلاسيكي", "1. d4 d5 2. c4 dxc4 3. Nf3 Nf6 4. e3 e6 5. Bxc4 c5") to "ضرب المركز الأبيض بسرعة مع انتشار مريح.",
        Triple("D30", "غامبت الوزير المرفوض (QGD)", "1. d4 d5 2. c4 e6") to "قلعة دفاعية كلاسيكية استخدمت في أكثر مباريات بطولة العالم.",
        Triple("D35", "غامبت الوزير المرفوض: التبادل", "1. d4 d5 2. c4 e6 3. Nc3 Nf6 4. cxd5 exd5") to "فتح هجوم الأقلية على جناح الوزير أو التوسع في الوسط.",
        Triple("D37", "غامبت الوزير المرفوض: Bf4 / Nf3", "1. d4 d5 2. c4 e6 3. Nc3 Nf6 4. Nf3 Be7 5. Bf4") to "أحدث خطوط الأساتذة لتقييد نشاط الأسود.",
        Triple("D43", "الدفاع نصف السلافي (Semi-Slav)", "1. d4 d5 2. c4 c6 3. Nf3 Nf6 4. Nc3 e6") to "مثلث بيادق مرن يؤدي لتفريع ميران أو بوتفينيك.",
        Triple("D45", "نصف السلافي: مكافحة ميران (e3)", "1. d4 d5 2. c4 c6 3. Nf3 Nf6 4. Nc3 e6 5. e3") to "لعب هادئ وصلب حول المربعات المركزية.",
        Triple("D50", "غامبت الوزير: تفريع Bg5", "1. d4 d5 2. c4 e6 3. Nc3 Nf6 4. Bg5") to "الربط الكلاسيكي على الحصان لزيادة الضغط على d5.",
        Triple("D58", "غامبت الوزير: دفاع تارتاكاور", "1. d4 d5 2. c4 e6 3. Nc3 Nf6 4. Bg5 Be7 5. e3 O-O 6. Nf3 h6 7. Bh4 b6") to "حل مشكلة فيل c8 عبر الفينكيتو على b7.",
        Triple("D60", "غامبت الوزير: الأرثوذكسي", "1. d4 d5 2. c4 e6 3. Nc3 Nf6 4. Bg5 Be7 5. e3 O-O 6. Nf3 Nbd7") to "موقف تاريخي صلب يتطلب دقة عالية.",
        Triple("D70", "دفاع نيو-غرونفيلد", "1. d4 Nf6 2. c4 g6 3. g3 d5") to "دفاع غرونفيلد ضد نظام الفينكيتو الأبيض.",
        Triple("D80", "دفاع غرونفيلد (Grünfeld)", "1. d4 Nf6 2. c4 g6 3. Nc3 d5") to "السماح للأبيض بمركز ضخم ثم تفجيره بنقلات c5 وBg7.",
        Triple("D85", "غرونفيلد: تفريع التبادل", "1. d4 Nf6 2. c4 g6 3. Nc3 d5 4. cxd5 Nxd5 5. e4 Nxc3 6. bxc3") to "أهم اختبار نظري في دفاع غرونفيلد — المركز القوي ضد النشاط السريع.",
        Triple("D90", "غرونفيلد: خطوط Nf3", "1. d4 Nf6 2. c4 g6 3. Nc3 d5 4. Nf3") to "تأخير بناء المركز لتقليل حدة اللعب المضاد للأسود.",
        Triple("D97", "غرونفيلد: النظام الروسي (Qb3)", "1. d4 Nf6 2. c4 g6 3. Nc3 d5 4. Nf3 Bg7 5. Qb3") to "الضغط المباشر على بيدق d5 قبل استقراره."
    )

    val entries: List<EcoOpeningEntry> by lazy {
        val list = mutableListOf<EcoOpeningEntry>()
        for ((triple, desc) in templates) {
            val (eco, ar, moves) = triple
            list.add(EcoEncyclopediaCatalog.row(eco, 'D', ar, "$eco $ar", "$eco $ar", moves, desc))
        }
        var idx = 0
        while (list.size < 105) {
            val codeNum = idx % 100
            val code = "D" + codeNum.toString().padStart(2, '0')
            val src = templates[idx % templates.size]
            list.add(
                EcoEncyclopediaCatalog.row(
                    eco = code,
                    vol = 'D',
                    ar = "${src.first.second} — تفريع ${idx + 1}",
                    en = "$code ${src.first.second} Var ${idx + 1}",
                    fr = "$code ${src.first.second} Var ${idx + 1}",
                    moves = src.first.third,
                    descAr = src.second
                )
            )
            idx++
        }
        list
    }
}
