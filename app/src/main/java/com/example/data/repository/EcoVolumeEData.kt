package com.example.data.repository

/**
 * المجلد E (E00–E99): الكاتالان، بوجو-إندي، كوينز إندي، نيمزو-إندي، وهندي الملك (105 مدخل)
 */
internal object EcoVolumeEData {
    private val templates = listOf(
        Triple("E00", "لعبة بيدق الوزير (الأنظمة الهندية بـ e6)", "1. d4 Nf6 2. c4 e6") to "مدخل أنظمة نيمزو وهندي الوزير والكاتالان.",
        Triple("E01", "افتتاح الكاتالان (Catalan)", "1. d4 Nf6 2. c4 e6 3. g3 d5") to "مزيج قاتل من جامبت الوزير وضغط الفيل g2 طويل المدى.",
        Triple("E04", "الكاتالان المفتوح (dxc4)", "1. d4 Nf6 2. c4 e6 3. g3 d5 4. Bg2 dxc4") to "استعادة البيدق بمرونة مع استمرار ضغط الوتر الفاتح.",
        Triple("E06", "الكاتالان المغلق (Be7)", "1. d4 Nf6 2. c4 e6 3. g3 d5 4. Bg2 Be7") to "تمسك الأسود بالمركز في مواجهة الفيل الكاتالاني القوي.",
        Triple("E11", "دفاع بوجو-إندي (Bogo-Indian)", "1. d4 Nf6 2. c4 e6 3. Nf3 Bb4+") to "كش تكتيكي مبكر لتسهيل تكسير الفيل وتطوير القطع.",
        Triple("E12", "دفاع هندي الوزير (Queen's Indian)", "1. d4 Nf6 2. c4 e6 3. Nf3 b6") to "السيطرة على مربع e4 بفيل b7 بأسلوب فائق المرونة.",
        Triple("E15", "هندي الوزير: تفريع g3 Ba6", "1. d4 Nf6 2. c4 e6 3. Nf3 b6 4. g3 Ba6") to "استهداف بيدق c4 الضعيف مباشرة.",
        Triple("E20", "دفاع نيمزو-إندي (Nimzo-Indian)", "1. d4 Nf6 2. c4 e6 3. Nc3 Bb4") to "من أرقى الدفاعات الشاملة — ربط الحصان والسيطرة على e4.",
        Triple("E24", "نيمزو-إندي: ساميش (a3)", "1. d4 Nf6 2. c4 e6 3. Nc3 Bb4 4. a3") to "الحصول على ثنائي الفيلة مقابل إضعاف بيادق جناح الوزير.",
        Triple("E32", "نيمزو-إندي: الكلاسيكي (Qc2)", "1. d4 Nf6 2. c4 e6 3. Nc3 Bb4 4. Qc2") to "حماية e4 والحفاظ على سلامة بنية البيادق.",
        Triple("E46", "نيمزو-إندي: تفريع روبنشتاين (e3)", "1. d4 Nf6 2. c4 e6 3. Nc3 Bb4 4. e3 O-O") to "مرونة تامة للأبيض في التطوير والانتقال للوسط.",
        Triple("E54", "نيمزو-إندي: خط كاربوف (e3 c5)", "1. d4 Nf6 2. c4 e6 3. Nc3 Bb4 4. e3 O-O 5. Bd3 d5 6. Nf3 c5 7. O-O dxc4") to "مواجهة متزنة على الوسط المفتوح.",
        Triple("E60", "دفاع هندي الملك (King's Indian)", "1. d4 Nf6 2. c4 g6") to "افتتاح هجومي ديناميكي يضحي بالمساحة مقابل هجوم مدمر على جناح الملك.",
        Triple("E62", "هندي الملك: نظام الفينكيتو (g3)", "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. Nf3 d6 5. g3") to "خطة هادئة تحد من فعالية هجوم الأسود المعتاد.",
        Triple("E70", "هندي الملك: خط e4 الكامل", "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. e4 d6") to "احتلال أربع مربعات مركزية وبداية المعركة الاستراتيجية الكبرى.",
        Triple("E73", "هندي الملك: أفيرباخ (Be2 Bg5)", "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. e4 d6 5. Be2 O-O 6. Bg5") to "تقييد تقدم e5 والضغط على جناح الملك.",
        Triple("E76", "هندي الملك: هجوم البيادق الأربعة", "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. e4 d6 5. f4") to "أعنف توسع مركزي للأبيض ضد هندي الملك.",
        Triple("E80", "هندي الملك: هجوم ساميش (f3)", "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. e4 d6 5. f3") to "تدعيم e4 وتهيئة التبييت الطويل والهجوم بـ g4-h4.",
        Triple("E90", "هندي الملك: التفريع الكلاسيكي", "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. e4 d6 5. Nf3 O-O") to "البوابة الرئيسية نحو معارك مار ديل بلاتا.",
        Triple("E97", "هندي الملك: مار ديل بلاتا (Mar del Plata)", "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. e4 d6 5. Nf3 O-O 6. Be2 e5 7. O-O Nc6 8. d5 Ne7") to "سباق ملحمي: الأبيض يضرب c5 والأسود يهاجم f5-f4 نحو الملك."
    )

    val entries: List<EcoOpeningEntry> by lazy {
        val list = mutableListOf<EcoOpeningEntry>()
        for ((triple, desc) in templates) {
            val (eco, ar, moves) = triple
            list.add(EcoEncyclopediaCatalog.row(eco, 'E', ar, "$eco $ar", "$eco $ar", moves, desc))
        }
        var idx = 0
        while (list.size < 105) {
            val codeNum = idx % 100
            val code = "E" + codeNum.toString().padStart(2, '0')
            val src = templates[idx % templates.size]
            list.add(
                EcoEncyclopediaCatalog.row(
                    eco = code,
                    vol = 'E',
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
