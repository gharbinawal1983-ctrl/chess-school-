package com.example.data.repository

import com.example.chess.AnalyzedMove
import com.example.chess.ChessBoard
import com.example.chess.MoveClassification
import com.example.data.local.OpeningMasteryEntity
import com.example.data.local.SavedGameEntity

data class DetectedMistakePattern(
    val id: String,
    val titleArabic: String,
    val detailArabic: String,
    val severityArabic: String,
    val count: Int
)

data class OpeningPerformanceStat(
    val openingArabic: String,
    val gamesCount: Int,
    val winRatePercent: Int,
    val avgAccuracy: Int
)

data class CrossGameDiagnostic(
    val analyzedGamesCount: Int,
    val patternUnlockThreshold: Int,
    val isPatternDetectionUnlocked: Boolean,
    val overallAvgAccuracy: Int,
    val openingErrorsTotal: Int,
    val middlegameErrorsTotal: Int,
    val endgameErrorsTotal: Int,
    val accuracyTrend: List<Pair<String, Int>>,
    val openingStats: List<OpeningPerformanceStat>,
    val detectedPatterns: List<DetectedMistakePattern>,
    val levelBenchmarkArabic: String
)

object CrossGameAnalyticsEngine {
    const val PATTERN_THRESHOLD_GAMES = 5

    fun analyzeAcrossGames(
        savedGames: List<SavedGameEntity>,
        openingMastery: List<OpeningMasteryEntity>,
        repository: ChessRepository
    ): CrossGameDiagnostic {
        val analyzed = savedGames.filter { it.analyzed }
        val avgAccuracy = if (analyzed.isNotEmpty()) {
            analyzed.map { (it.whiteAccuracy + it.blackAccuracy) / 2 }.average().toInt()
        } else 0

        var openingErr = 0
        var middleErr = 0
        var endErr = 0
        var severeHangingBlunders = 0
        var missedTactics = 0
        val squareErrorCounts = mutableMapOf<String, Int>()

        val decodedByGame = analyzed.map { game ->
            val moves = repository.deserializeAnalysis(ChessBoard.initial(), game.analysisJson)
            val bad = moves.filter {
                it.classification == MoveClassification.INACCURACY ||
                    it.classification == MoveClassification.MISTAKE ||
                    it.classification == MoveClassification.BLUNDER
            }
            openingErr += bad.count { it.ply <= 16 }
            middleErr += bad.count { it.ply in 17..50 }
            endErr += bad.count { it.ply > 50 }
            severeHangingBlunders += bad.count { it.centipawnLoss >= 250 }
            missedTactics += bad.count {
                it.classification == MoveClassification.BLUNDER && !it.bestMoveSan.isNullOrBlank()
            }
            bad.forEach { m ->
                val sq = m.move.to.toAlgebraic()
                squareErrorCounts[sq] = (squareErrorCounts[sq] ?: 0) + 1
            }
            game to moves
        }

        val accuracyTrend = analyzed.take(10).reversed().mapIndexed { idx, g ->
            "م${idx + 1}" to ((g.whiteAccuracy + g.blackAccuracy) / 2)
        }

        // Win rate by opening from saved games + opening mastery
        val byOpeningGroup = analyzed
            .groupBy { it.openingName.ifBlank { "افتتاح عام" } }
            .entries
            .map { (opening, list) ->
                val wins = list.count { it.result == "1-0" || it.result == "0-1" }
                val winPct = if (list.isNotEmpty()) (wins * 100 / list.size) else 0
                val acc = list.map { (it.whiteAccuracy + it.blackAccuracy) / 2 }.average().toInt()
                OpeningPerformanceStat(
                    openingArabic = opening,
                    gamesCount = list.size,
                    winRatePercent = winPct,
                    avgAccuracy = acc
                )
            }
            .ifEmpty {
                openingMastery.take(5).map { op ->
                    OpeningPerformanceStat(
                        openingArabic = op.arabicName,
                        gamesCount = op.attempts,
                        winRatePercent = op.masteryPercent,
                        avgAccuracy = op.masteryPercent
                    )
                }
            }
            .sortedByDescending { it.gamesCount }
            .take(5)

        val patterns = mutableListOf<DetectedMistakePattern>()
        if (analyzed.size >= PATTERN_THRESHOLD_GAMES) {
            if (openingErr >= analyzed.size) {
                patterns.add(
                    DetectedMistakePattern(
                        id = "pat_opening_rush",
                        titleArabic = "تسرّع متكرر في الافتتاح",
                        detailArabic = "رُصد $openingErr خطأً خلال أول 8 نقلات عبر ${analyzed.size} مباريات. ركّز على إكمال الانتشار والتبييت قبل الهجوم.",
                        severityArabic = "مرتفع",
                        count = openingErr
                    )
                )
            }
            if (severeHangingBlunders >= 3 || middleErr >= openingErr + endErr) {
                patterns.add(
                    DetectedMistakePattern(
                        id = "pat_hanging_pieces",
                        titleArabic = "ترك قطع غير محمية في وسط الدور",
                        detailArabic = "تكررت أخطاء جسيمة بفقدان ≥250 سنتيبون ($severeHangingBlunders مرة)، وغالبًا في مرحلة وسط المباراة ($middleErr خطأً).",
                        severityArabic = "حرج",
                        count = severeHangingBlunders
                    )
                )
            }
            if (endErr >= 2) {
                patterns.add(
                    DetectedMistakePattern(
                        id = "pat_endgame_precision",
                        titleArabic = "تراجع الدقة في النهايات",
                        detailArabic = "ظهر $endErr أخطاء بعد النقلة 25؛ يوصى بتدريب نهايات الملك والبيادق والرخاخ لرفع حسم المباريات.",
                        severityArabic = "متوسط",
                        count = endErr
                    )
                )
            }
            val hotSquare = squareErrorCounts.maxByOrNull { it.value }
            if (hotSquare != null && hotSquare.value >= 2) {
                patterns.add(
                    DetectedMistakePattern(
                        id = "pat_hotspot_square",
                        titleArabic = "بؤرة أخطاء متكررة عند المربع ${hotSquare.key}",
                        detailArabic = "تكرر الخطأ ${hotSquare.value} مرات عند التحرك نحو المربع ${hotSquare.key}. تحقق من حماية هذا المربع قبل التنفيذ.",
                        severityArabic = "ملاحظة",
                        count = hotSquare.value
                    )
                )
            }
            if (patterns.isEmpty()) {
                patterns.add(
                    DetectedMistakePattern(
                        id = "pat_consistent",
                        titleArabic = "أداء متوازن عبر المراحل الثلاث",
                        detailArabic = "لم تظهر أخطاء نمطية حادة في آخر ${analyzed.size} مباريات؛ استمر في رفع عمق الحساب التكتيكي.",
                        severityArabic = "ممتاز",
                        count = analyzed.size
                    )
                )
            }
        }

        val benchmark = when {
            analyzed.isEmpty() -> "حلّل أول مباراة لعرض مقارنة مستواك بمقياس التدريب (متوسط المبتدئ 62% • المتوسط 76% • المتقدم 86%)."
            avgAccuracy >= 85 -> "مستواك ($avgAccuracy%) يوازي تصنيف اللاعب المتقدم (أعلى من معيار 80%)."
            avgAccuracy >= 72 -> "مستواك ($avgAccuracy%) في النطاق المتوسط المتصاعد — معيار المستوى التالي هو 85%."
            else -> "مستواك الحالي ($avgAccuracy%) — تقليل الأخطاء الفادحة سيرفعك مباشرة فوق معيار 72%."
        }

        return CrossGameDiagnostic(
            analyzedGamesCount = analyzed.size,
            patternUnlockThreshold = PATTERN_THRESHOLD_GAMES,
            isPatternDetectionUnlocked = analyzed.size >= PATTERN_THRESHOLD_GAMES,
            overallAvgAccuracy = avgAccuracy,
            openingErrorsTotal = openingErr,
            middlegameErrorsTotal = middleErr,
            endgameErrorsTotal = endErr,
            accuracyTrend = accuracyTrend,
            openingStats = byOpeningGroup,
            detectedPatterns = patterns,
            levelBenchmarkArabic = benchmark
        )
    }

    fun extractPuzzlesFromUserGames(
        savedGames: List<SavedGameEntity>,
        repository: ChessRepository,
        maxPuzzles: Int = 20
    ): List<TacticalPuzzle> {
        val analyzed = savedGames.filter { it.analyzed }
        val result = mutableListOf<TacticalPuzzle>()
        val seenFens = mutableSetOf<String>()

        for (game in analyzed) {
            val moves: List<AnalyzedMove> = repository.deserializeAnalysis(ChessBoard.initial(), game.analysisJson)
            val mistakeMoves = moves.filter { m ->
                (m.classification == MoveClassification.BLUNDER ||
                    m.classification == MoveClassification.MISTAKE ||
                    m.centipawnLoss >= 150) &&
                    !m.bestMoveUci.isNullOrBlank() &&
                    m.bestMoveUci != m.move.toUci()
            }.sortedByDescending { it.centipawnLoss }

            for (bad in mistakeMoves) {
                val bestUci = bad.bestMoveUci ?: continue
                if (!seenFens.add(bad.fenBefore)) continue
                val boardBefore = ChessBoard.fromFen(bad.fenBefore) ?: continue
                if (boardBefore.applyUciMove(bestUci) == null) continue

                val bestSan = bad.bestMoveSan ?: bestUci
                val moveNumber = (bad.ply + 1) / 2
                val rating = (1100 + (bad.centipawnLoss.coerceAtMost(500) / 2)).coerceIn(1100, 1750)
                result.add(
                    TacticalPuzzle(
                        id = "user_game_${game.id}_ply_${bad.ply}",
                        titleArabic = "خطأك في النقلة $moveNumber (${game.whiteName} ضد ${game.blackName})",
                        themeArabic = "من مبارياتك",
                        difficultyArabic = if (bad.centipawnLoss >= 300) "حرج" else "متوسط",
                        rating = rating,
                        fen = bad.fenBefore,
                        solutionUci = listOf(bestUci),
                        hintArabic = "لعبت ${bad.san} (خسارة ${bad.centipawnLoss} سنتيبون) — النقلة الأفضل هي $bestSan لاستعادة المبادرة وحماية القطع."
                    )
                )
                if (result.size >= maxPuzzles) return result
            }
        }
        return result
    }
}
