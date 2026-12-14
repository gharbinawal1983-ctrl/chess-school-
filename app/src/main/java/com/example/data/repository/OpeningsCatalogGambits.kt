package com.example.data.repository

internal val gambitsCatalog: List<TrainingOpening> = listOf(
    TrainingOpening(
        id = "kings_gambit",
        eco = "C33",
        arabicName = "مناورة الملك (King's Gambit)",
        englishName = "King's Gambit",
        userSideWhite = true,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "أم المناورات الرومانسية: تضحية ببيدق f4 في النقلة الثانية لإزالة بيدق e5 وفتح عمود f للهجوم.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "السيطرة على المركز."),
            OpeningStep("e7e5", "e5", "رد الأسود الكلاسيكي."),
            OpeningStep("f2f4", "f4", "مناورة الملك: عرض البيدق مقابل عمود f مفتوح وتفوق مركزي."),
            OpeningStep("e5f4", "exf4", "قبول المناورة."),
            OpeningStep("g1f3", "Nf3", "منع كش الوزير Qh4+ وتطوير الحصان."),
            OpeningStep("g7g5", "g5", "محاولة الأسود التشبث بالبيدق الإضافي."),
            OpeningStep("f1c4", "Bc4", "الضغط القوي على نقطة f7.")
        )
    ),
    TrainingOpening(
        id = "muzio_gambit",
        eco = "C37",
        arabicName = "غامبت موسيو (Muzio Gambit)",
        englishName = "Muzio Gambit",
        userSideWhite = true,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "من أجرأ المناورات في التاريخ: تضحية بحصان كامل على f3 مقابل فتح عمود f ومهاجمة نقطة f7 بوحشية.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "الافتتاح ببيدق الملك."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("f2f4", "f4", "مناورة الملك."),
            OpeningStep("e5f4", "exf4", "قبول المناورة."),
            OpeningStep("g1f3", "Nf3", "تطوير الحصان."),
            OpeningStep("g7g5", "g5", "تثبيت البيدق."),
            OpeningStep("f1c4", "Bc4", "توجيه الفيل نحو f7."),
            OpeningStep("g5g4", "g4", "تهديد الحصان."),
            OpeningStep("e1g1", "O-O", "تجاهل تهديد الحصان والتضحية به لتنشيط الرخ والوزير على عمود f.")
        )
    ),
    TrainingOpening(
        id = "evans_gambit",
        eco = "C51",
        arabicName = "غامبت إيفانز (Evans Gambit)",
        englishName = "Evans Gambit",
        userSideWhite = true,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "مناورة كاسباروف المفضلة: التضحية ببيدق b4 لكسب الوقت وبناء مركز ساحق مع فتح وتر الفيل c1.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e5", "e5", "المقابلة."),
            OpeningStep("g1f3", "Nf3", "نشر الحصان."),
            OpeningStep("b8c6", "Nc6", "حماية e5."),
            OpeningStep("f1c4", "Bc4", "الافتتاح الإيطالي."),
            OpeningStep("f8c5", "Bc5", "انتشار فيل الأسود."),
            OpeningStep("b2b4", "b4", "غامبت إيفانز! إغراء الفيل بالأكل لكسب نقلتي c3 و d4.")
        )
    ),
    TrainingOpening(
        id = "smith_morra_gambit",
        eco = "B21",
        arabicName = "غامبت سميث-مورا",
        englishName = "Smith-Morra Gambit",
        userSideWhite = true,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "سلاح فتاك ضد الدفاع الصقلي بالتضحية ببيدق لفتح عمودَي c و d وتفوق هائل في الانتشار.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("c7c5", "c5", "الدفاع الصقلي."),
            OpeningStep("d2d4", "d4", "تحدي بيدق c5."),
            OpeningStep("c5d4", "cxd4", "أكل البيدق."),
            OpeningStep("c2c3", "c3", "عرض البيدق الثاني في سميث-مورا."),
            OpeningStep("d4c3", "dxc3", "قبول الغامبت."),
            OpeningStep("b1c3", "Nxc3", "استعادة بالحصان مع سرعة انتشار كبيرة للأبيض.")
        )
    ),
    TrainingOpening(
        id = "danish_gambit",
        eco = "C21",
        arabicName = "الغامبت الدنماركي",
        englishName = "Danish Gambit",
        userSideWhite = true,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "التضحية ببيدقين متتاليين c3 و b4 لتوجيه فيلي الأبيض كالسيفين نحو جناح الملك الأسود.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("d2d4", "d4", "ضرب المركز فورًا."),
            OpeningStep("e5d4", "exd4", "الأخذ."),
            OpeningStep("c2c3", "c3", "عرض البيدق الأول."),
            OpeningStep("d4c3", "dxc3", "الأخذ الأول."),
            OpeningStep("f1c4", "Bc4", "فتح طريق التضحية الثانية."),
            OpeningStep("c3b2", "cxb2", "أخذ البيدق الثاني."),
            OpeningStep("c1b2", "Bxb2", "فيلان متقاطعان في أقصى خطورة.")
        )
    ),
    TrainingOpening(
        id = "stafford_gambit",
        eco = "C42",
        arabicName = "غامبت ستافورد",
        englishName = "Stafford Gambit",
        userSideWhite = false,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "مناورة عدوانية شهيرة ضد دفاع بتروف مليئة بالفخاخ السريعة والهجمات المميتة على f2 و h2.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("g1f3", "Nf3", "تهديد e5."),
            OpeningStep("g8f6", "Nf6", "دفاع بتروف."),
            OpeningStep("f3e5", "Nxe5", "أكل البيدق."),
            OpeningStep("b8c6", "Nc6", "غامبت ستافورد: التضحية بالبيدق مقابل انتشار سريع وفخاخ."),
            OpeningStep("e5c6", "Nxc6", "تبديل الفرسان."),
            OpeningStep("d7c6", "dxc6", "فتح طريق الوزير والفيل على الأقطار المفتوحة فورًا.")
        )
    ),
    TrainingOpening(
        id = "englund_gambit",
        eco = "A40",
        arabicName = "غامبت إنغلوند",
        englishName = "Englund Gambit",
        userSideWhite = false,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "مباغتة جريئة ضد 1. d4 بالتضحية ببيدق e5 لجرّ الأبيض إلى معارك تكتيكية معقدة.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("e7e5", "e5", "غامبت إنغلوند: تضحية فورية لزعزعة استقرار الأبيض."),
            OpeningStep("d4e5", "dxe5", "قبول الغامبت."),
            OpeningStep("b8c6", "Nc6", "تطوير الحصان ومهاجمة e5."),
            OpeningStep("g1f3", "Nf3", "حماية البيدق."),
            OpeningStep("d8e7", "Qe7", "زيادة الضغط على e5 والتحضير للتبييت الطويل.")
        )
    ),
    TrainingOpening(
        id = "budapest_gambit",
        eco = "A52",
        arabicName = "غامبت بودابست",
        englishName = "Budapest Gambit",
        userSideWhite = false,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "مناورة متوازنة ضد d4 + c4 تمنح الأسود نشاطًا رائعًا للقطع وفرصًا لتعويض البيدق سريعًا.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("g8f6", "Nf6", "الدفاع الهندي."),
            OpeningStep("c2c4", "c4", "الانتشار في جناح الوزير."),
            OpeningStep("e7e5", "e5", "غامبت بودابست: هجوم مضاد فوري في الوسط."),
            OpeningStep("d4e5", "dxe5", "قبول البيدق."),
            OpeningStep("f6g4", "Ng4", "تهديد استعادة البيدق مع ضغط على f2.")
        )
    ),
    TrainingOpening(
        id = "benko_gambit",
        eco = "A57",
        arabicName = "غامبت بينكو (فولغا)",
        englishName = "Benko Gambit",
        userSideWhite = false,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "تضحية استراتيجية طويلة الأمد ببيدق b5 لفتح عمودَي a و b للرخاخ والضغط المستمر.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("g8f6", "Nf6", "تطوير الحصان."),
            OpeningStep("c2c4", "c4", "التوسع."),
            OpeningStep("c7c5", "c5", "تحدي d4."),
            OpeningStep("d4d5", "d5", "تقدم الأبيض."),
            OpeningStep("b7b5", "b5", "غامبت بينكو! التضحية ببيدق لفتح أوتار وأعمدة جناح الوزير.")
        )
    ),
    TrainingOpening(
        id = "albin_countergambit",
        eco = "D08",
        arabicName = "غامبت ألبين المضاد",
        englishName = "Albin Countergambit",
        userSideWhite = false,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "رد شرس على مناورة الملكة بدفع e5 وتثبيت مسمار d4 المزعج في قلب معسكر الأبيض.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("d7d5", "d5", "مقابلة."),
            OpeningStep("c2c4", "c4", "مناورة الملكة."),
            OpeningStep("e7e5", "e5", "غامبت ألبين المضاد."),
            OpeningStep("d4e5", "dxe5", "الأخذ."),
            OpeningStep("d5d4", "d4", "دفع البيدق لتقييد انتشار الأبيض.")
        )
    ),
    TrainingOpening(
        id = "vienna_gambit",
        eco = "C29",
        arabicName = "غامبت فيينا",
        englishName = "Vienna Gambit",
        userSideWhite = true,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "النسخة المحسنة من مناورة الملك؛ بعد 2. Nc3 يدفع الأبيض f4 في النقلة الثالثة بأمان أكبر.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("b1c3", "Nc3", "افتتاح فيينا."),
            OpeningStep("g8f6", "Nf6", "تطوير الحصان."),
            OpeningStep("f2f4", "f4", "غامبت فيينا: ضرب المركز وفتح عمود f."),
            OpeningStep("d7d5", "d5", "أفضل رد للأسود بالضرب في الوسط."),
            OpeningStep("f4e5", "fxe5", "الأخذ وتهديد الحصان.")
        )
    ),
    TrainingOpening(
        id = "blackmar_diemer_gambit",
        eco = "D00",
        arabicName = "غامبت بلاكمار-ديمير",
        englishName = "Blackmar-Diemer Gambit",
        userSideWhite = true,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "مناورة هجومية للأبيض ضد d5 ببيدق e4 ثم f3 للحصول على تطور سريع وعمود f مفتوح.",
        steps = listOf(
            OpeningStep("d2d4", "d4", "بيدق الوزير."),
            OpeningStep("d7d5", "d5", "مقابلة."),
            OpeningStep("e2e4", "e4", "عرض البيدق في الوسط."),
            OpeningStep("d5e4", "dxe4", "قبول البيدق."),
            OpeningStep("b1c3", "Nc3", "مهاجمة e4."),
            OpeningStep("g8f6", "Nf6", "حماية البيدق."),
            OpeningStep("f2f3", "f3", "غامبت بلاكمار-ديمير لفتح الأعمدة والهجوم السريع.")
        )
    ),
    TrainingOpening(
        id = "halloween_gambit",
        eco = "C47",
        arabicName = "غامبت الهالوين",
        englishName = "Halloween Gambit",
        userSideWhite = true,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "مناورة مرعبة في الفرسان الأربعة: التضحية بالحصان في e5 لاكتساح المركز بالبيادق.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("g1f3", "Nf3", "حصان الملك."),
            OpeningStep("b8c6", "Nc6", "حماية e5."),
            OpeningStep("b1c3", "Nc3", "حصان الوزير."),
            OpeningStep("g8f6", "Nf6", "الفرسان الأربعة."),
            OpeningStep("f3e5", "Nxe5", "تضحية الهالوين! فتح المجال لـ d4 وإرباك الفرسان."),
            OpeningStep("c6e5", "Nxe5", "الأخذ الإجباري."),
            OpeningStep("d2d4", "d4", "اجتياح المركز وطرد الحصان.")
        )
    ),
    TrainingOpening(
        id = "elephant_gambit",
        eco = "C40",
        arabicName = "غامبت الفيل (Elephant Gambit)",
        englishName = "Elephant Gambit",
        userSideWhite = false,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "دفع d5 في النقلة الثانية ضد Nf3 لانتزاع المبادرة وإشعال اللعب المفتوح.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("g1f3", "Nf3", "تهديد e5."),
            OpeningStep("d7d5", "d5", "غامبت الفيل: ضربة مفاجئة في المركز.")
        )
    ),
    TrainingOpening(
        id = "latvian_gambit",
        eco = "C40",
        arabicName = "الغامبت اللاتفي",
        englishName = "Latvian Gambit",
        userSideWhite = false,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "مناورة الملك معكوسة بالأسود! تضحية ببيدق f5 لجر الأبيض إلى فوضى تكتيكية مبكرة.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("g1f3", "Nf3", "تهديد e5."),
            OpeningStep("f7f5", "f5", "الغامبت اللاتفي: مهاجمة e4 بعنف منذ النقلة الثانية.")
        )
    ),
    TrainingOpening(
        id = "urusov_gambit",
        eco = "C24",
        arabicName = "غامبت أروسوف",
        englishName = "Urusov Gambit",
        userSideWhite = true,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "مناورة ذكية في افتتاح الفيل تمنح الأبيض ضغطًا فوريًا على f7 ونشاطًا كبيرًا للقطع.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("f1c4", "Bc4", "افتتاح الفيل."),
            OpeningStep("g8f6", "Nf6", "الهجوم المضاد على e4."),
            OpeningStep("d2d4", "d4", "غامبت أروسوف: التضحية ببيدق e4 لفتح الأقطار بسرعة."),
            OpeningStep("e5d4", "exd4", "الأخذ."),
            OpeningStep("g1f3", "Nf3", "التجهيز لاستغلال المربع الحساس f7.")
        )
    ),
    TrainingOpening(
        id = "rousseau_gambit",
        eco = "C50",
        arabicName = "غامبت روسو",
        englishName = "Rousseau Gambit",
        userSideWhite = false,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "هجوم مضاد مفاجئ من الأسود بدفع f5 في الافتتاح الإيطالي لقلب موازين الهجوم.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("g1f3", "Nf3", "تهديد e5."),
            OpeningStep("b8c6", "Nc6", "حماية البيدق."),
            OpeningStep("f1c4", "Bc4", "الافتتاح الإيطالي."),
            OpeningStep("f7f5", "f5", "غامبت روسو: انتزاع المبادرة على جناح الملك.")
        )
    ),
    TrainingOpening(
        id = "scotch_gambit",
        eco = "C44",
        arabicName = "الغامبت الاسكتلندي",
        englishName = "Scotch Gambit",
        userSideWhite = true,
        category = OpeningCategory.GAMBITS,
        isGambit = true,
        description = "دمج خطورة الافتتاح الاسكتلندي مع فيل الإيطالي 4. Bc4 للضغط على f7 فورًا.",
        steps = listOf(
            OpeningStep("e2e4", "e4", "بيدق الملك."),
            OpeningStep("e7e5", "e5", "مقابلة."),
            OpeningStep("g1f3", "Nf3", "نشر الحصان."),
            OpeningStep("b8c6", "Nc6", "حماية e5."),
            OpeningStep("d2d4", "d4", "فتح المركز."),
            OpeningStep("e5d4", "exd4", "الأخذ."),
            OpeningStep("f1c4", "Bc4", "الغامبت الاسكتلندي: ترك البيدق مؤقتًا لتسريع الهجوم على f7.")
        )
    )
)
