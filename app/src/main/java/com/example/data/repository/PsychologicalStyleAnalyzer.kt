package com.example.data.repository

import com.example.chess.ChessBoard
import com.example.chess.MoveClassification
import com.example.data.local.OpeningMasteryEntity
import com.example.data.local.PuzzleAttemptEntity
import com.example.data.local.SavedGameEntity

enum class ChessPersonalityType(
    val arabicTitle: String,
    val englishTitle: String,
    val frenchTitle: String,
    val summaryArabic: String
) {
    AGGRESSIVE_TACTICIAN(
        "هجومي حاد (Aggressive Tactician)",
        "Aggressive Tactician",
        "Tacticien Agressif",
        "تميل إلى فتح الخطوط والمبادرة السريعة وتقديم التضحيات لإرباك الخصم ومهاجمة الملك."
    ),
    SOLID_DEFENDER(
        "دفاعي صلب (Solid Defender)",
        "Solid Defender",
        "Défenseur Solide",
        "تفضّل أمان الملك، التبييت المبكر، وحماية القطع مع تجنّب المجازفات غير المحسوبة."
    ),
    POSITIONAL_STRATEGIST(
        "مناور استراتيجي (Positional Strategist)",
        "Positional Strategist",
        "Stratège Positionnel",
        "تبحث عن تحسين المربعات الضعيفة وتفوّق النهايات وتحويل المزايا الصغيرة بهدوء."
    ),
    BALANCED_ALL_ROUNDER(
        "متوازن مرن (Balanced All-Rounder)",
        "Balanced All-Rounder",
        "Joueur Polyvalent Équilibré",
        "تجمع بين الانضباط الدفاعي والانطلاق التكتيكي حسب متطلبات الموقف على الرقعة."
    );

    fun localizedTitle(langCode: String): String = when (langCode) {
        "en" -> englishTitle
        "fr" -> frenchTitle
        else -> arabicTitle
    }
}

data class PsychologicalStyleProfile(
    val primaryType: ChessPersonalityType,
    val aggressionScore: Int,      // 0..100
    val defenseScore: Int,         // 0..100
    val riskAppetiteScore: Int,    // 0..100
    val tacticalPrecisionScore: Int,// 0..100
    val positionalControlScore: Int,// 0..100
    val gamesAnalyzed: Int,
    val recommendationsArabic: List<String>
)

data class WeeklyReportDigest(
    val gamesAnalyzedCount: Int,
    val puzzlesSolvedThisWeek: Int,
    val averageAccuracy: Int,
    val styleTitleArabic: String,
    val topStrengthArabic: String,
    val mainFocusArabic: String,
    val formattedTextArabic: String,
    val formattedTextEnglish: String,
    val formattedTextFrench: String
)

object PsychologicalStyleAnalyzer {

    fun analyzeProfile(
        savedGames: List<SavedGameEntity>,
        openingMastery: List<OpeningMasteryEntity>,
        repository: ChessRepository
    ): PsychologicalStyleProfile {
        val analyzed = savedGames.filter { it.analyzed }
        if (analyzed.isEmpty()) {
            return PsychologicalStyleProfile(
                primaryType = ChessPersonalityType.BALANCED_ALL_ROUNDER,
                aggressionScore = 55,
                defenseScore = 60,
                riskAppetiteScore = 48,
                tacticalPrecisionScore = 58,
                positionalControlScore = 56,
                gamesAnalyzed = 0,
                recommendationsArabic = listOf(
                    "حلّل 3 إلى 5 مباريات لاستخراج ملفك النفسي الدقيق من نقلاتك الحقيقية.",
                    "درّب عينك يوميًا على 5 ألغاز تكتيكية لرفع دقة الوسط.",
                    "احرص على التبييت قبل النقلة العاشرة لحماية ملكك."
                )
            )
        }

        var capturesCount = 0
        var checksCount = 0
        var earlyCastleCount = 0
        var blundersCount = 0
        var bestOrBrilliantCount = 0
        var totalMoves = 0
        var longEndgames = 0

        for (game in analyzed) {
            val moves = repository.deserializeAnalysis(ChessBoard.initial(), game.analysisJson)
            totalMoves += moves.size
            if (moves.size >= 60) longEndgames++
            var castledEarly = false
            for (mv in moves) {
                if (mv.move.isCapture) capturesCount++
                if (mv.san.contains("+") || mv.san.contains("#")) checksCount++
                if ((mv.move.isCastleKingSide || mv.move.isCastleQueenSide) && mv.ply <= 20) {
                    castledEarly = true
                }
                if (mv.classification == MoveClassification.BLUNDER) blundersCount++
                if (mv.classification == MoveClassification.BEST || mv.classification == MoveClassification.BRILLIANT) {
                    bestOrBrilliantCount++
                }
            }
            if (castledEarly) earlyCastleCount++
        }

        val safeMoves = totalMoves.coerceAtLeast(1)
        val captureRatio = (capturesCount * 100f / safeMoves)
        val checkRatio = (checksCount * 100f / safeMoves)
        val blunderRatio = (blundersCount * 100f / safeMoves)
        val precisionRatio = (bestOrBrilliantCount * 100f / safeMoves)
        val avgAccuracy = analyzed.map { (it.whiteAccuracy + it.blackAccuracy) / 2 }.average().toInt()
        val castlePct = (earlyCastleCount * 100 / analyzed.size)

        val aggression = ((captureRatio * 2.1f) + (checkRatio * 4.5f) + 25f).toInt().coerceIn(20, 98)
        val defense = ((castlePct * 0.55f) + (avgAccuracy * 0.45f) - (blunderRatio * 1.4f)).toInt().coerceIn(20, 98)
        val riskAppetite = ((blunderRatio * 3.8f) + (checkRatio * 3.2f) + 28f).toInt().coerceIn(15, 95)
        val tacticalPrecision = ((avgAccuracy * 0.7f) + (precisionRatio * 0.5f)).toInt().coerceIn(20, 98)
        val positionalControl = ((longEndgames * 100f / analyzed.size) * 0.35f + (avgAccuracy * 0.65f)).toInt().coerceIn(25, 98)

        val primaryType = when {
            aggression >= 70 && riskAppetite >= 58 -> ChessPersonalityType.AGGRESSIVE_TACTICIAN
            defense >= 70 && riskAppetite < 52 -> ChessPersonalityType.SOLID_DEFENDER
            positionalControl >= 72 && aggression < 65 -> ChessPersonalityType.POSITIONAL_STRATEGIST
            else -> ChessPersonalityType.BALANCED_ALL_ROUNDER
        }

        val recs = when (primaryType) {
            ChessPersonalityType.AGGRESSIVE_TACTICIAN -> listOf(
                "قوّتُك في المبادرة! تحقّق من سلامة ملكك ومدى حماية قطعك المهاجمة قبل التضحية.",
                "تدرّب على حساب التفريعات ذات 3–4 نقلات في شاشة «تدريب الحساب».",
                "تعلّم متى تتحول من الهجوم إلى نهاية رابحة عند تصدّي الخصم."
            )
            ChessPersonalityType.SOLID_DEFENDER -> listOf(
                "صلابتك تحميك من الأخطاء الفادحة — أضف هجمات مضادة نشطة مثل c5 أو f5 في الأنظمة المغلقة.",
                "تدرّب على الغامبتات الهجومية لكسر الحذر الزائد وتنشيط القطع.",
                "استثمر نهاية المباراة عبر تنشيط الملك في الوسط."
            )
            ChessPersonalityType.POSITIONAL_STRATEGIST -> listOf(
                "تُجيد المناورة الهادئة — ارفع حدّتك التكتيكية بحل 5 دقائق يوميًا من Puzzle Rush.",
                "ركّز على ربط التخطيط الاستراتيجي بضربات تكتيكية حاسمة عندما تضعف مربعات الخصم.",
                "راجع نهايات الرخاخ والبيادق لتحويل التفوّق الطفيف إلى فوز مضمون."
            )
            ChessPersonalityType.BALANCED_ALL_ROUNDER -> listOf(
                "أسلوبك المرن ممتاز — اختر خط ريبيرتوار ثابت للأبيض والأسود لترسيخ الافتتاح.",
                "راجع المباريات ذات الدقة الأقل من 75% واستخرج منها ألغازًا مخصّصة.",
                "وازن بين الهجوم على الملك والضغط على جناح الوزير حسب بنية البيادق."
            )
        }

        return PsychologicalStyleProfile(
            primaryType = primaryType,
            aggressionScore = aggression,
            defenseScore = defense,
            riskAppetiteScore = riskAppetite,
            tacticalPrecisionScore = tacticalPrecision,
            positionalControlScore = positionalControl,
            gamesAnalyzed = analyzed.size,
            recommendationsArabic = recs
        )
    }

    fun buildWeeklyDigest(
        savedGames: List<SavedGameEntity>,
        puzzleAttempts: List<PuzzleAttemptEntity>,
        openingMastery: List<OpeningMasteryEntity>,
        streakDays: Int,
        repository: ChessRepository
    ): WeeklyReportDigest {
        val now = System.currentTimeMillis()
        val weekAgo = now - 7L * 24L * 60L * 60L * 1000L
        val analyzed = savedGames.filter { it.analyzed }
        val weeklyPuzzles = puzzleAttempts.count { it.solved && it.timestamp >= weekAgo }
        val avgAcc = if (analyzed.isNotEmpty()) {
            analyzed.map { (it.whiteAccuracy + it.blackAccuracy) / 2 }.average().toInt()
        } else 0
        val profile = analyzeProfile(savedGames, openingMastery, repository)
        val bestOpening = openingMastery.maxByOrNull { it.masteryPercent }?.arabicName ?: "الافتتاح الإيطالي"
        val topStrength = when {
            avgAcc >= 80 -> "دقة عالية جدًا في المباريات المحللة ($avgAcc%)"
            weeklyPuzzles >= 10 -> "التزام قوي بحل الألغاز التكتيكية ($weeklyPuzzles لغزًا)"
            else -> "تطوّر مستمر في $bestOpening"
        }
        val mainFocus = profile.recommendationsArabic.firstOrNull() ?: "حل 5 ألغاز يوميًا ومراجعة أخطاء الوسط."

        val arText = buildString {
            appendLine("📊 التقرير الأسبوعي — مدرسة الشطرنج")
            appendLine("• المباريات المحللة: ${analyzed.size}")
            appendLine("• الألغاز المحلولة هذا الأسبوع: $weeklyPuzzles")
            appendLine("• متوسط الدقة: ${if (avgAcc > 0) "$avgAcc%" else "لا يوجد بعد"}")
            appendLine("• السلسلة اليومية: $streakDays يوم")
            appendLine("• أسلوبك النفسي: ${profile.primaryType.arabicTitle}")
            appendLine("• أبرز نقطة قوة: $topStrength")
            appendLine("• التوصية الأسبوعية: $mainFocus")
        }.trim()

        val enText = """
            📊 Weekly Chess School Report
            • Analyzed Games: ${analyzed.size}
            • Puzzles Solved This Week: $weeklyPuzzles
            • Average Accuracy: $avgAcc%
            • Daily Streak: $streakDays days
            • Playing Style: ${profile.primaryType.englishTitle}
        """.trimIndent()

        val frText = """
            📊 Bilan Hebdomadaire — École d'Échecs
            • Parties analysées : ${analyzed.size}
            • Problèmes résolus cette semaine : $weeklyPuzzles
            • Précision moyenne : $avgAcc%
            • Série quotidienne : $streakDays jours
            • Style psychologique : ${profile.primaryType.frenchTitle}
        """.trimIndent()

        return WeeklyReportDigest(
            gamesAnalyzedCount = analyzed.size,
            puzzlesSolvedThisWeek = weeklyPuzzles,
            averageAccuracy = avgAcc,
            styleTitleArabic = profile.primaryType.arabicTitle,
            topStrengthArabic = topStrength,
            mainFocusArabic = mainFocus,
            formattedTextArabic = arText,
            formattedTextEnglish = enText,
            formattedTextFrench = frText
        )
    }
}
