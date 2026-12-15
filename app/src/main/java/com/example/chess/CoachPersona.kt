package com.example.chess

import com.example.ui.theme.AppI18n
import com.example.ui.theme.AppLanguage

enum class CoachPersona(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val nameFr: String,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val badgeEmoji: String,
    val accentHex: Long,
    val toneInstructionAr: String,
    val toneInstructionEn: String,
    val toneInstructionFr: String
) {
    MAGNUS(
        id = "magnus",
        nameAr = "ماغنوس",
        nameEn = "Magnus",
        nameFr = "Magnus",
        titleAr = "سيد الموقف والنهايات",
        titleEn = "Positional Strategist",
        titleFr = "Stratège positionnel",
        badgeEmoji = "♛",
        accentHex = 0xFF14533C,
        toneInstructionAr = "تحدث بهدوء وثقة بطل عالم يركز على الضغط العملي، تحسين القطع، واستغلال أدق المزايا الموقفية والنهايات دون مبالغة.",
        toneInstructionEn = "Speak calmly like a world champion focused on practical pressure, piece improvement, and squeezing tiny positional edges.",
        toneInstructionFr = "Parle avec le calme d'un champion du monde axé sur la pression pratique, l'amélioration des pièces et la précision en finale."
    ),
    HIKARU(
        id = "hikaru",
        nameAr = "هيكارو",
        nameEn = "Hikaru",
        nameFr = "Hikaru",
        titleAr = "حساب سريع وحدس تكتيكي",
        titleEn = "Speed Tactician",
        titleFr = "Tacticien éclair",
        badgeEmoji = "⚡",
        accentHex = 0xFF1E5AA8,
        toneInstructionAr = "تحدث بحيوية وسرعة بديهة كأستاذ بليتز، اذكر التهديدات الفورية وخطوط الحساب الملموسة مثل «انظر إلى النقلة التالية…».",
        toneInstructionEn = "Speak energetically like a blitz grandmaster—highlight immediate tactical threats, forcing lines, and crisp candidate moves.",
        toneInstructionFr = "Parle avec l'énergie d'un grand maître de blitz : menaces immédiates, variantes forcées et coups candidats précis."
    ),
    WITTY_ALIEN(
        id = "witty_alien",
        nameAr = "الفضائي الظريف",
        nameEn = "Witty Alien",
        nameFr = "Alien Malicieux",
        titleAr = "تعليق مرح وتشبيهات ذكية",
        titleEn = "Playful Cosmic Coach",
        titleFr = "Coach cosmique espiègle",
        badgeEmoji = "👽",
        accentHex = 0xFF7B2CBF,
        toneInstructionAr = "علّق بأسلوب مرح وخفيف الظل مع تشبيهات فضائية لطيفة واحتفاء بالنقلات المذهلة أو دعابة ذكية عند الأخطاء دون جرح اللاعب، مع نصيحة شطرنجية دقيقة.",
        toneInstructionEn = "Comment with playful cosmic humor and vivid metaphors, celebrating brilliancies and teasing blunders kindly while keeping chess advice sharp.",
        toneInstructionFr = "Commente avec un humour cosmique espiègle et des métaphores amusantes, tout en donnant un conseil échiquéen juste et précis."
    ),
    OLD_MASTER(
        id = "old_master",
        nameAr = "الأستاذ العريق",
        nameEn = "Old Master",
        nameFr = "Vieux Maître",
        titleAr = "حكمة المدرسة الكلاسيكية",
        titleEn = "Classical Sage",
        titleFr = "Maître classique",
        badgeEmoji = "🎩",
        accentHex = 0xFF9C6615,
        toneInstructionAr = "تحدث بوقار وحكمة أستاذ شطرنج كلاسيكي عريق يربط كل نقلة بمبادئ المركز وتناغم القطع وأمان الملك والصبر الاستراتيجي.",
        toneInstructionEn = "Speak with the wise, dignified tone of a classical chess master linking moves to center control, piece harmony, and king safety.",
        toneInstructionFr = "Parle avec la sagesse d'un maître classique en reliant chaque coup au contrôle du centre, à l'harmonie des pièces et à la sécurité du roi."
    );

    fun localizedName(lang: AppLanguage): String = when (AppI18n.resolveEffectiveLanguage(lang)) {
        AppLanguage.EN -> nameEn
        AppLanguage.FR -> nameFr
        AppLanguage.AR, AppLanguage.AUTO -> nameAr
    }

    fun localizedTitle(lang: AppLanguage): String = when (AppI18n.resolveEffectiveLanguage(lang)) {
        AppLanguage.EN -> titleEn
        AppLanguage.FR -> titleFr
        AppLanguage.AR, AppLanguage.AUTO -> titleAr
    }
}

data class CornerCoachState(
    val selectedPersona: CoachPersona = CoachPersona.MAGNUS,
    val isExpanded: Boolean = true,
    val isVisible: Boolean = true,
    val localComment: String = "",
    val geminiComment: String? = null,
    val geminiCacheKey: String? = null,
    val isGeminiLoading: Boolean = false,
    val geminiError: String? = null,
    val autoAskGemini: Boolean = false
)

object CoachCommentGenerator {
    fun buildInstantComment(
        persona: CoachPersona,
        analyzed: AnalyzedMove?,
        eval: EngineEvaluation,
        fen: String,
        san: String?,
        ply: Int,
        lang: AppLanguage
    ): String {
        val resolved = AppI18n.resolveEffectiveLanguage(lang)
        val bestAlt = analyzed?.bestMoveSan ?: eval.bestMoveSan
        val evalStr = eval.formatScore()
        val isWhiteToMove = fen.split(' ').getOrNull(1) != "b"

        if (ply <= 0 || san.isNullOrBlank()) {
            return buildOpeningOrPositionComment(persona, evalStr, bestAlt, isWhiteToMove, resolved)
        }

        val cls = analyzed?.classification
        if (cls == null) {
            return buildPreAnalysisComment(persona, san, evalStr, bestAlt, resolved)
        }

        return when (resolved) {
            AppLanguage.EN -> buildEnglishMoveComment(persona, san, cls, analyzed.isSacrifice, analyzed.isOnlyMove, evalStr, bestAlt)
            AppLanguage.FR -> buildFrenchMoveComment(persona, san, cls, analyzed.isSacrifice, analyzed.isOnlyMove, evalStr, bestAlt)
            AppLanguage.AR, AppLanguage.AUTO -> buildArabicMoveComment(persona, san, cls, analyzed.isSacrifice, analyzed.isOnlyMove, evalStr, bestAlt)
        }
    }

    private fun buildOpeningOrPositionComment(
        persona: CoachPersona,
        evalStr: String,
        bestAlt: String?,
        isWhiteToMove: Boolean,
        lang: AppLanguage
    ): String {
        val turnAr = if (isWhiteToMove) "الأبيض" else "الأسود"
        val turnEn = if (isWhiteToMove) "White" else "Black"
        val turnFr = if (isWhiteToMove) "les Blancs" else "les Noirs"
        val hintAr = bestAlt?.let { " أبرز خيار الآن: $it." } ?: ""
        val hintEn = bestAlt?.let { " Top candidate here: $it." } ?: ""
        val hintFr = bestAlt?.let { " Meilleur coup candidat : $it." } ?: ""

        return when (lang) {
            AppLanguage.EN -> when (persona) {
                CoachPersona.MAGNUS -> "We're at the starting point ($evalStr). $turnEn to move—play solid, keep tension, and claim space smoothly.$hintEn"
                CoachPersona.HIKARU -> "Board is fresh ($evalStr) with $turnEn to act! Look for fast development and initiative right away.$hintEn"
                CoachPersona.WITTY_ALIEN -> "Scanner calibrated ($evalStr)! Over to $turnEn—don't launch pieces into hyperspace without king safety first.$hintEn"
                CoachPersona.OLD_MASTER -> "The classical battle begins ($evalStr). $turnEn should respect the center, develop knights before bishops, and castle early.$hintEn"
            }
            AppLanguage.FR -> when (persona) {
                CoachPersona.MAGNUS -> "Position de départ ($evalStr). Trait aux $turnFr : jouez juste, gardez la flexibilité et contrôlez l'espace.$hintFr"
                CoachPersona.HIKARU -> "C'est parti ($evalStr) ! Aux $turnFr de prendre l'initiative rapidement.$hintFr"
                CoachPersona.WITTY_ALIEN -> "Radars en ligne ($evalStr) ! Aux $turnFr de jouer sans laisser de pièce en orbite.$hintFr"
                CoachPersona.OLD_MASTER -> "La partie commence ($evalStr). Les $turnFr doivent viser le centre, développer leurs pièces et roquer à temps.$hintFr"
            }
            AppLanguage.AR, AppLanguage.AUTO -> when (persona) {
                CoachPersona.MAGNUS -> "نقطة الانطلاق متوازنة ($evalStr). الدور على $turnAr؛ اختر نقلة مرنة تبقي الضغط دون استعجال.$hintAr"
                CoachPersona.HIKARU -> "الرقعة جاهزة ($evalStr) والدور على $turnAr! فكّر في انتشار سريع ومبادرة واضحة على الوسط.$hintAr"
                CoachPersona.WITTY_ALIEN -> "أجهزتي الفضائية تقرأ التقييم ($evalStr)! الدور على $turnAr — لا ترسل أي قطعة إلى الفضاء دون حماية ملكك.$hintAr"
                CoachPersona.OLD_MASTER -> "حكمة البداية ($evalStr): على $turnAr احترام المركز، إخراج الخيول والفيلة بانسجام، وتأمين الملك مبكرًا.$hintAr"
            }
        }
    }

    private fun buildPreAnalysisComment(
        persona: CoachPersona,
        san: String,
        evalStr: String,
        bestAlt: String?,
        lang: AppLanguage
    ): String {
        val altAr = bestAlt?.let { " أرى أيضًا فكرة $it." } ?: ""
        val altEn = bestAlt?.let { " Worth checking $it next." } ?: ""
        val altFr = bestAlt?.let { " À surveiller ensuite : $it." } ?: ""
        return when (lang) {
            AppLanguage.EN -> when (persona) {
                CoachPersona.MAGNUS -> "After $san ($evalStr), focus on piece coordination and quiet positional pressure.$altEn"
                CoachPersona.HIKARU -> "Interesting choice $san ($evalStr)! Let's watch the tactical replies right away.$altEn"
                CoachPersona.WITTY_ALIEN -> "Ooh, $san! Sensors read $evalStr—run Full Analysis for the full cosmic verdict.$altEn"
                CoachPersona.OLD_MASTER -> "Move $san brings us to $evalStr. Judge whether each piece stands harmoniously.$altEn"
            }
            AppLanguage.FR -> when (persona) {
                CoachPersona.MAGNUS -> "Après $san ($evalStr), privilégiez l'harmonie des pièces et la pression calme.$altFr"
                CoachPersona.HIKARU -> "Coup $san ($evalStr) ! Regardons tout de suite les répliques tactiques.$altFr"
                CoachPersona.WITTY_ALIEN -> "Intéressant $san ($evalStr) ! Lancez l'analyse complète pour le verdict complet.$altFr"
                CoachPersona.OLD_MASTER -> "Après $san ($evalStr), veillez à la coordination et à la sécurité du roi.$altFr"
            }
            AppLanguage.AR, AppLanguage.AUTO -> when (persona) {
                CoachPersona.MAGNUS -> "بعد $san التقييم الآن ($evalStr). راقب تنسيق القطع واضغط بهدوء على نقاط ضعف الخصم.$altAr"
                CoachPersona.HIKARU -> "لُعبت $san والتقييم ($evalStr)! أراقب الآن الردود السريعة والتهديدات المباشرة.$altAr"
                CoachPersona.WITTY_ALIEN -> "نقلة $san وتقييم ($evalStr)! شغّل «تحليل كامل» لنكشف إن كانت عبقرية أم مغامرة فضائية.$altAr"
                CoachPersona.OLD_MASTER -> "النقلة $san تعطي ($evalStr). تأمل دائمًا أين تتحسن أضعف قطعة لديك.$altAr"
            }
        }
    }

    private fun buildArabicMoveComment(
        persona: CoachPersona,
        san: String,
        cls: MoveClassification,
        isSacrifice: Boolean,
        isOnlyMove: Boolean,
        evalStr: String,
        bestAlt: String?
    ): String {
        val altText = bestAlt?.takeIf { it != san }?.let { " الأفضل كان $it." } ?: ""
        val sacTag = if (isSacrifice) " تضحية جريئة!" else ""
        val onlyTag = if (isOnlyMove) " نقلة وحيدة منقذة!" else ""

        return when (cls) {
            MoveClassification.BOOK -> when (persona) {
                CoachPersona.MAGNUS -> "نقلة نظرية صلبة $san ($evalStr). لا داعي للاجتهاد هنا، ادّخر طاقتك لوسط الدور."
                CoachPersona.HIKARU -> "$san كتاب افتتاحي معروف ($evalStr) — إلعبها بسرعة وثقة وأبقِ الساعة لصالحك!"
                CoachPersona.WITTY_ALIEN -> "$san من مكتبة الافتتاحيات العتيقة! ($evalStr) حتى الكواكب البعيدة تعرف هذا التفرع."
                CoachPersona.OLD_MASTER -> "اتباع المنهج الكلاسيكي بنقلة $san ($evalStr) يضمن تطورًا سليمًا ومتوازنًا للقطع."
            }
            MoveClassification.BRILLIANT -> when (persona) {
                CoachPersona.MAGNUS -> "نقلة مذهلة $san!!$sacTag ($evalStr) رؤية عميقة تقلب حسابات الخصم تمامًا."
                CoachPersona.HIKARU -> "واو!! $san نقلة عبقرية حقًا! ($evalStr) رأيت التضحية في الوقت المثالي، ضغط هائل!"
                CoachPersona.WITTY_ALIEN -> "إنذار عبقرية فضائية!! $san!! ($evalStr)$sacTag هذا المستوى من الإبداع يُدرّس في المجرة!"
                CoachPersona.OLD_MASTER -> "لله درّك على $san!! ($evalStr) تضحية كلاسيكية راقية تقدّم النشاط والروح على المادة."
            }
            MoveClassification.GREAT -> when (persona) {
                CoachPersona.MAGNUS -> "نقلة عظيمة $san!$onlyTag ($evalStr) إيجاد هذا الخيار الدقيق وسط الضغط يصنع الفارق."
                CoachPersona.HIKARU -> "دقيق جدًا $san! ($evalStr)$onlyTag أي خيار آخر كان سيعطي الخصم متنفسًا."
                CoachPersona.WITTY_ALIEN -> "$san! قناص من الدرجة الأولى ($evalStr) — أصبت المربع المثالي من الطلقة الوحيدة!"
                CoachPersona.OLD_MASTER -> "نقلة رصينة وعظيمة $san! ($evalStr) الانضباط في اللحظات الحرجة سمة الأساتذة."
            }
            MoveClassification.BEST -> when (persona) {
                CoachPersona.MAGNUS -> "$san★ هي النقلة الأنظف والأقوى هنا ($evalStr). استمر بالتحكم الهادئ في زمام الدور."
                CoachPersona.HIKARU -> "ممتاز، $san★ فوريًا! ($evalStr) هذه أدق نقلة للحفاظ على المبادرة."
                CoachPersona.WITTY_ALIEN -> "نجمة لامعة $san★! ($evalStr) رادارك يعمل بدقة 100% في هذه اللحظة."
                CoachPersona.OLD_MASTER -> "أحسنت اختيار $san★ ($evalStr)؛ إنها تنسجم تمامًا مع منطق الموقف ومركز الرقعة."
            }
            MoveClassification.EXCELLENT, MoveClassification.GOOD -> when (persona) {
                CoachPersona.MAGNUS -> "$san نقلة عملية وجيدة ($evalStr)، تحافظ على تماسك وضعك.$altText"
                CoachPersona.HIKARU -> "$san✓ مقبولة وسريعة ($evalStr)، وإن كانت $bestAlt أسرع في إثارة المتاعب للخصم."
                CoachPersona.WITTY_ALIEN -> "$san✓ نقلة محترمة آمنة ($evalStr) — لا بأس ببعض الهدوء قبل العاصفة!"
                CoachPersona.OLD_MASTER -> "$san نقلة سليمة ($evalStr) تحترم التوازن؛ تأمل هل كان في $bestAlt نشاط أكبر."
            }
            MoveClassification.INACCURACY -> when (persona) {
                CoachPersona.MAGNUS -> "$san?! تفقد جزءًا صغيرًا من الدقة ($evalStr). كان من الأفضل الحفاظ على التوتر عبر $bestAlt."
                CoachPersona.HIKARU -> "آه، $san?! فيها تهاون بسيط ($evalStr).$altText تذكّر أن تحسب رد الخصم أولًا."
                CoachPersona.WITTY_ALIEN -> "أوبس صغير مع $san?! ($evalStr) ليس ثقبًا أسود، لكن $bestAlt كانت ألمع!"
                CoachPersona.OLD_MASTER -> "تسرّع خفيف في $san?! ($evalStr). الصبر مع $bestAlt كان سيخدم قطعك بشكل أتم."
            }
            MoveClassification.MISTAKE -> when (persona) {
                CoachPersona.MAGNUS -> "$san? خطأ ملموس يعيد الخصم إلى المباراة ($evalStr).$altText راجع السلامة التكتيكية."
                CoachPersona.HIKARU -> "لحظة خطرة مع $san? ($evalStr)! الخصم يملك الآن ردًا مزعجًا، كان يجب لعب $bestAlt."
                CoachPersona.WITTY_ALIEN -> "إشارة إنذار برتقالية على $san? ($evalStr)! أعد توجيه المركبة نحو $bestAlt."
                CoachPersona.OLD_MASTER -> "النقلة $san? تخلّ بتناغم موقفك ($evalStr). كان المبدأ الأصح هنا هو $bestAlt."
            }
            MoveClassification.MISSED_WIN -> when (persona) {
                CoachPersona.MAGNUS -> "فرصة حسم ضائعة بـ $san× ($evalStr)! كانت $bestAlt تنهي المقاومة وتفرض الفوز."
                CoachPersona.HIKARU -> "يا للخسارة! $san× أضاعت ضربة قاضية ($evalStr) — كانت $bestAlt تحسم الدور فورًا!"
                CoachPersona.WITTY_ALIEN -> "أفلت النيزك الذهبي مع $san× ($evalStr)! كانت $bestAlt تفتح بوابة الانتصار."
                CoachPersona.OLD_MASTER -> "آه، فاتتك ضربة الحسم في $san× ($evalStr). تمهّل عند وجود أفضلية حاسمة وابحث عن $bestAlt."
            }
            MoveClassification.BLUNDER -> when (persona) {
                CoachPersona.MAGNUS -> "خطأ فادح $san?? ($evalStr). تغيّر مسار الدور جذريًا؛ لا بد من فحص الأخطار قبل النقل.$altText"
                CoachPersona.HIKARU -> "كارثة تكتيكية $san?? ($evalStr)!! تفقّد الكش والالتقاطات قبل ترك القطعة — $bestAlt كانت ضرورية!"
                CoachPersona.WITTY_ALIEN -> "ارتطام بكويكب مع $san?? ($evalStr)!! أرسلنا قطعة في رحلة ذهاب بلا عودة — أنقذها بـ $bestAlt!"
                CoachPersona.OLD_MASTER -> "سهو كبير في $san?? ($evalStr). أمان الملك وحماية القطع مقدّمان دائمًا على كل خطة.$altText"
            }
        }
    }

    private fun buildEnglishMoveComment(
        persona: CoachPersona,
        san: String,
        cls: MoveClassification,
        isSacrifice: Boolean,
        isOnlyMove: Boolean,
        evalStr: String,
        bestAlt: String?
    ): String {
        val alt = bestAlt?.takeIf { it != san }?.let { " Stronger was $it." } ?: ""
        return when (cls) {
            MoveClassification.BOOK -> when (persona) {
                CoachPersona.MAGNUS -> "Solid theory with $san ($evalStr). Save your energy for the middlegame."
                CoachPersona.HIKARU -> "Standard book $san ($evalStr)—play fast and keep clock pressure!"
                CoachPersona.WITTY_ALIEN -> "$san straight from the ancient opening scrolls ($evalStr)!"
                CoachPersona.OLD_MASTER -> "$san follows classical opening principles ($evalStr) with clean harmony."
            }
            MoveClassification.BRILLIANT -> when (persona) {
                CoachPersona.MAGNUS -> "Brilliant $san!! ($evalStr)${if (isSacrifice) " Sharp sacrifice" else ""} seizing total control."
                CoachPersona.HIKARU -> "Whoa, $san!! ($evalStr) Tactical fireworks—devastating calculation!"
                CoachPersona.WITTY_ALIEN -> "Cosmic genius alert!! $san!! ($evalStr) That move bends chess spacetime!"
                CoachPersona.OLD_MASTER -> "Magnificent $san!! ($evalStr) Spirit and initiative triumph over mere material."
            }
            MoveClassification.GREAT -> when (persona) {
                CoachPersona.MAGNUS -> "Great find $san! ($evalStr)${if (isOnlyMove) " Only winning continuation." else ""}"
                CoachPersona.HIKARU -> "Super accurate $san! ($evalStr) Anything else lets the opponent off the hook."
                CoachPersona.WITTY_ALIEN -> "Bullseye $san! ($evalStr) Laser precision on the lone winning path!"
                CoachPersona.OLD_MASTER -> "Steadfast and great $san! ($evalStr) True mastery shines in critical moments."
            }
            MoveClassification.BEST -> when (persona) {
                CoachPersona.MAGNUS -> "$san★ is the cleanest positional choice here ($evalStr)."
                CoachPersona.HIKARU -> "Snap $san★ ($evalStr)—keeps maximum momentum!"
                CoachPersona.WITTY_ALIEN -> "Gold star $san★ ($evalStr)! Your chess radar is locked on target."
                CoachPersona.OLD_MASTER -> "$san★ ($evalStr) aligns with both center control and piece activity."
            }
            MoveClassification.EXCELLENT, MoveClassification.GOOD -> when (persona) {
                CoachPersona.MAGNUS -> "Reasonable $san ($evalStr), keeping the position playable.$alt"
                CoachPersona.HIKARU -> "Decent $san ($evalStr), though $bestAlt puts more immediate pressure."
                CoachPersona.WITTY_ALIEN -> "Safe landing with $san ($evalStr)—nothing wrong with steady cruising!"
                CoachPersona.OLD_MASTER -> "Sound move $san ($evalStr), though $bestAlt offered slightly finer coordination."
            }
            MoveClassification.INACCURACY -> "Inaccuracy $san?! ($evalStr).$alt"
            MoveClassification.MISTAKE -> when (persona) {
                CoachPersona.MAGNUS -> "Mistake $san? ($evalStr) lets the opponent back in.$alt"
                CoachPersona.HIKARU -> "Ouch, $san? ($evalStr) overlooks sharp counterplay.$alt"
                CoachPersona.WITTY_ALIEN -> "Yellow alert on $san? ($evalStr)! Better steering was $bestAlt."
                CoachPersona.OLD_MASTER -> "$san? disturbs piece harmony ($evalStr). Classical discipline pointed to $bestAlt."
            }
            MoveClassification.MISSED_WIN -> when (persona) {
                CoachPersona.MAGNUS -> "Missed win $san× ($evalStr).$alt"
                CoachPersona.HIKARU -> "Missed knockout with $san× ($evalStr)! $bestAlt sealed the game!"
                CoachPersona.WITTY_ALIEN -> "The winning comet slipped past on $san× ($evalStr)! $bestAlt was right there!"
                CoachPersona.OLD_MASTER -> "A decisive opportunity slipped on $san× ($evalStr). Pause and inspect $bestAlt."
            }
            MoveClassification.BLUNDER -> when (persona) {
                CoachPersona.MAGNUS -> "Blunder $san?? ($evalStr) swings the evaluation sharply.$alt"
                CoachPersona.HIKARU -> "Blunder $san?? ($evalStr)! Always scan checks and captures first.$alt"
                CoachPersona.WITTY_ALIEN -> "Meteor impact on $san?? ($evalStr)! Check safety next time.$alt"
                CoachPersona.OLD_MASTER -> "Grave oversight $san?? ($evalStr). Safeguard king and loose pieces before advancing.$alt"
            }
        }
    }

    private fun buildFrenchMoveComment(
        persona: CoachPersona,
        san: String,
        cls: MoveClassification,
        isSacrifice: Boolean,
        isOnlyMove: Boolean,
        evalStr: String,
        bestAlt: String?
    ): String {
        val alt = bestAlt?.takeIf { it != san }?.let { " Mieux valait $it." } ?: ""
        return when (cls) {
            MoveClassification.BOOK -> "${persona.nameFr} : coup théorique solide $san ($evalStr)."
            MoveClassification.BRILLIANT -> "${persona.nameFr} : coup brillant $san!! ($evalStr)${if (isSacrifice) " Superbe sacrifice !" else ""}"
            MoveClassification.GREAT -> "${persona.nameFr} : très grand coup $san! ($evalStr)${if (isOnlyMove) " Seul coup précis." else ""}"
            MoveClassification.BEST -> "${persona.nameFr} : meilleur coup $san★ ($evalStr)."
            MoveClassification.EXCELLENT, MoveClassification.GOOD -> "${persona.nameFr} : coup correct $san ($evalStr).$alt"
            MoveClassification.INACCURACY -> "${persona.nameFr} : imprécision $san?! ($evalStr).$alt"
            MoveClassification.MISTAKE -> "${persona.nameFr} : erreur $san? ($evalStr).$alt"
            MoveClassification.MISSED_WIN -> "${persona.nameFr} : gain manqué $san× ($evalStr).$alt"
            MoveClassification.BLUNDER -> "${persona.nameFr} : gaffe majeure $san?? ($evalStr).$alt"
        }
    }
}
