package com.example.data.repository

import com.example.chess.AnalyzedMove
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.MoveClassification
import com.example.chess.PieceColor
import com.example.data.local.AppDatabase
import com.example.data.local.ClockGameStatEntity
import com.example.data.local.CustomPositionEntity
import com.example.data.local.EndgameProgressEntity
import com.example.data.local.GameReviewEntity
import com.example.data.local.GuessGameScoreEntity
import com.example.data.local.OpeningMasteryEntity
import com.example.data.local.PatternDrillStatEntity
import com.example.data.local.PuzzleAttemptEntity
import com.example.data.local.RepertoireEntity
import com.example.data.local.SavedGameEntity
import com.example.data.local.SettingsRepository
import com.example.data.local.SpacedRepetitionItemEntity
import com.example.data.local.TacticsLessonProgressEntity
import com.example.data.local.VisionProgressEntity
import com.example.data.remote.AdvancedRemoteServices
import com.example.data.remote.AiExplanationResult
import com.example.data.remote.AiExplanationService
import com.example.data.remote.ApiResult
import com.example.data.remote.ChessApiService
import com.example.data.remote.ImportedGameItem
import com.example.data.remote.MasterBroadcastGame
import com.example.data.remote.OpeningExplorerResult
import com.example.data.remote.RemotePuzzleData
import com.example.data.remote.TablebaseResult
import com.example.data.remote.TablebaseService
import com.example.ui.theme.ArabicFormatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONArray
import org.json.JSONObject

class ChessRepository(
    val database: AppDatabase,
    private val apiService: ChessApiService,
    val settingsRepository: SettingsRepository,
    val aiExplanationService: AiExplanationService = AiExplanationService(),
    val tablebaseService: TablebaseService = TablebaseService(),
    val advancedRemote: AdvancedRemoteServices = AdvancedRemoteServices()
) {
    private val gameDao = database.savedGameDao()
    private val openingDao = database.openingMasteryDao()
    private val puzzleDao = database.puzzleAttemptDao()
    private val reviewDao = database.gameReviewDao()
    private val endgameDao = database.endgameProgressDao()
    private val lessonDao = database.tacticsLessonProgressDao()
    private val visionDao = database.visionProgressDao()
    private val repertoireDao = database.repertoireDao()
    private val srDao = database.spacedRepetitionDao()
    private val customPosDao = database.customPositionDao()
    private val guessScoreDao = database.guessGameScoreDao()
    private val patternStatDao = database.patternDrillStatDao()
    private val clockStatDao = database.clockGameStatDao()
    val backupService = BackupService(database)

    fun observeSavedGames(): Flow<List<SavedGameEntity>> = gameDao.observeAllGames()
    fun observeLastAnalyzedGame(): Flow<SavedGameEntity?> = gameDao.observeLastAnalyzedGame()
    fun observeOpeningMastery(): Flow<List<OpeningMasteryEntity>> = openingDao.observeAllMastery()
    fun observePuzzleAttempts(): Flow<List<PuzzleAttemptEntity>> = puzzleDao.observeAllAttempts()
    fun observeSolvedPuzzleCount(): Flow<Int> = puzzleDao.observeSolvedCount()
    fun observeAllReviews(): Flow<List<GameReviewEntity>> = reviewDao.observeAllReviews()
    fun observeRecentFiveReviews(): Flow<List<GameReviewEntity>> = reviewDao.observeRecentFiveReviews()
    fun observeEndgameProgress(): Flow<List<EndgameProgressEntity>> = endgameDao.observeAllProgress()
    fun observeTacticsLessonProgress(): Flow<List<TacticsLessonProgressEntity>> = lessonDao.observeAllProgress()
    fun observeVisionProgress(): Flow<List<VisionProgressEntity>> = visionDao.observeAllProgress()

    // Phase 3+4 Observers
    fun observeRepertoires(): Flow<List<RepertoireEntity>> = repertoireDao.observeAll()
    fun observeSpacedRepetitionItems(): Flow<List<SpacedRepetitionItemEntity>> = srDao.observeAll()
    fun observeCustomPositions(): Flow<List<CustomPositionEntity>> = customPosDao.observeAll()
    fun observeGuessGameScores(): Flow<List<GuessGameScoreEntity>> = guessScoreDao.observeAll()
    fun observePatternDrillStats(): Flow<List<PatternDrillStatEntity>> = patternStatDao.observeAll()
    fun observeClockGameStats(): Flow<List<ClockGameStatEntity>> = clockStatDao.observeAll()

    fun observeWeeklySolvedCount(): Flow<Int> {
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        return puzzleDao.observeWeeklySolvedCount(sevenDaysAgo)
    }

    suspend fun importChessComGames(username: String): ApiResult<List<ImportedGameItem>> {
        val result = apiService.fetchChessComGames(username)
        if (result is ApiResult.Success) {
            settingsRepository.setLastUsername(isChessCom = true, username = username.trim())
        }
        return result
    }

    suspend fun importLichessGames(username: String): ApiResult<List<ImportedGameItem>> {
        val result = apiService.fetchLichessGames(username)
        if (result is ApiResult.Success) {
            settingsRepository.setLastUsername(isChessCom = false, username = username.trim())
        }
        return result
    }

    suspend fun fetchExplorer(fen: String, mastersMode: Boolean): ApiResult<OpeningExplorerResult> =
        apiService.fetchOpeningExplorer(fen, mastersMode)

    suspend fun fetchDailyPuzzle(): ApiResult<RemotePuzzleData> =
        apiService.fetchLichessDailyPuzzle()

    suspend fun probeTablebase(fen: String): ApiResult<TablebaseResult> =
        tablebaseService.probe(fen)

    suspend fun fetchMasterBroadcasts(): ApiResult<List<MasterBroadcastGame>> =
        advancedRemote.fetchMasterBroadcasts()

    suspend fun saveAnalyzedGame(
        item: ImportedGameItem,
        analyzedMoves: List<AnalyzedMove>
    ): Long {
        val whiteAcc = ChessEngine.calculateAccuracy(analyzedMoves, PieceColor.WHITE)
        val blackAcc = ChessEngine.calculateAccuracy(analyzedMoves, PieceColor.BLACK)
        val arr = JSONArray()
        for (m in analyzedMoves) {
            arr.put(JSONObject().apply {
                put("ply", m.ply)
                put("uci", m.move.toUci())
                put("san", m.san)
                put("evalBefore", m.evalBeforeCp)
                put("evalAfter", m.evalAfterCp)
                put("cpl", m.centipawnLoss)
                put("bestUci", m.bestMoveUci ?: "")
                put("bestSan", m.bestMoveSan ?: "")
                put("cls", m.classification.name)
                put("isMate", m.isMateScore)
                put("mateIn", m.mateIn ?: 0)
                if (m.secondBestEvalCp != null) put("secondBestEval", m.secondBestEvalCp)
                put("isSacrifice", m.isSacrifice)
                put("isOnlyMove", m.isOnlyMove)
            })
        }
        // Automatically enqueue severe blunders/mistakes/missed wins for spaced repetition review
        analyzedMoves
            .filter {
                (it.classification == MoveClassification.BLUNDER ||
                    it.classification == MoveClassification.MISTAKE ||
                    it.classification == MoveClassification.MISSED_WIN) &&
                    !it.bestMoveUci.isNullOrBlank()
            }
            .take(3)
            .forEach { bad ->
                val key = "mistake_${bad.fenBefore.hashCode()}_${bad.bestMoveUci}"
                if (srDao.getByKey(key) == null) {
                    srDao.upsert(
                        SpacedRepetitionItemEntity(
                            itemKey = key,
                            itemType = "MISTAKE",
                            titleArabic = "خطأ في نقلة ${bad.san} (البديل ${bad.bestMoveSan ?: ""})",
                            fen = bad.fenBefore,
                            solutionUciCsv = bad.bestMoveUci.orEmpty(),
                            hintArabic = "اخترت ${bad.san} في المباراة، جد البديل الأقوى: ${bad.bestMoveSan ?: ""}"
                        )
                    )
                }
            }

        val entity = SavedGameEntity(
            source = item.source,
            whiteName = item.whiteName,
            blackName = item.blackName,
            whiteElo = item.whiteElo,
            blackElo = item.blackElo,
            result = item.result,
            eco = item.eco,
            openingName = item.openingName,
            pgn = item.pgn,
            dateLabel = item.dateLabel,
            analyzed = analyzedMoves.isNotEmpty(),
            whiteAccuracy = whiteAcc,
            blackAccuracy = blackAcc,
            analysisJson = arr.toString()
        )
        val insertedId = gameDao.insertGame(entity)
        settingsRepository.incrementDailyStreakToday()
        return insertedId
    }

    suspend fun getSavedGameById(id: Long): SavedGameEntity? = gameDao.getById(id)

    suspend fun deleteSavedGame(id: Long) = gameDao.deleteGame(id)

    fun deserializeAnalysis(
        initialBoard: ChessBoard,
        json: String
    ): List<AnalyzedMove> {
        if (json.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            var board = initialBoard
            val out = mutableListOf<AnalyzedMove>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val uci = obj.getString("uci")
                val fenBefore = board.toFen()
                val applied = board.applyUciMove(uci) ?: break
                val nextBoard = applied.first
                val move = applied.second
                val cls = runCatching { MoveClassification.valueOf(obj.getString("cls")) }
                    .getOrDefault(MoveClassification.GOOD)
                val isMate = obj.optBoolean("isMate", false)
                val mateInVal = obj.optInt("mateIn", 0)
                val secondBestEvalCp = if (obj.has("secondBestEval") && !obj.isNull("secondBestEval")) {
                    obj.optInt("secondBestEval")
                } else null
                out.add(
                    AnalyzedMove(
                        ply = obj.optInt("ply", i + 1),
                        move = move,
                        san = obj.optString("san", board.moveToSan(move)),
                        fenBefore = fenBefore,
                        fenAfter = nextBoard.toFen(),
                        evalBeforeCp = obj.optInt("evalBefore", 0),
                        evalAfterCp = obj.optInt("evalAfter", 0),
                        centipawnLoss = obj.optInt("cpl", 0),
                        bestMoveUci = obj.optString("bestUci").takeIf { it.isNotBlank() },
                        bestMoveSan = obj.optString("bestSan").takeIf { it.isNotBlank() },
                        classification = cls,
                        isMateScore = isMate,
                        mateIn = if (isMate) mateInVal else null,
                        secondBestEvalCp = secondBestEvalCp,
                        isSacrifice = obj.optBoolean("isSacrifice", false),
                        isOnlyMove = obj.optBoolean("isOnlyMove", false)
                    )
                )
                board = nextBoard
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun buildAnnotatedArabicPgn(
        white: String,
        black: String,
        result: String,
        analyzedMoves: List<AnalyzedMove>,
        initialFen: String = ChessBoard.STARTING_FEN,
        aiNoteByPly: Map<Int, String> = emptyMap()
    ): String {
        val sb = StringBuilder()
        sb.appendLine("""[Event "تحليل مدرسة الشطرنج"]""")
        sb.appendLine("""[White "$white"]""")
        sb.appendLine("""[Black "$black"]""")
        sb.appendLine("""[Result "$result"]""")
        if (initialFen != ChessBoard.STARTING_FEN) {
            sb.appendLine("""[FEN "$initialFen"]""")
        }
        sb.appendLine()
        for (i in analyzedMoves.indices) {
            val m = analyzedMoves[i]
            if (i % 2 == 0) sb.append("${i / 2 + 1}. ")
            val bestNote = if (!m.bestMoveSan.isNullOrBlank() && m.bestMoveSan != m.san) {
                " | الأفضل: ${m.bestMoveSan}"
            } else ""
            val aiNote = aiNoteByPly[m.ply]?.let { " | $it" }.orEmpty()
            sb.append("${m.san} {${m.classification.arabicLabel}$bestNote$aiNote} ")
        }
        sb.append(result)
        return sb.toString()
    }

    suspend fun recordOpeningPractice(opening: TrainingOpening, perfect: Boolean) {
        val current = openingDao.getById(opening.id)
        val attempts = (current?.attempts ?: 0) + 1
        val perfectRuns = (current?.perfectRuns ?: 0) + if (perfect) 1 else 0
        val baseScore = if (perfect) 25 else 5
        val prevPercent = current?.masteryPercent ?: 0
        val newPercent = (prevPercent + baseScore).coerceIn(0, 100)
        openingDao.upsertMastery(
            OpeningMasteryEntity(
                openingId = opening.id,
                eco = opening.eco,
                arabicName = opening.arabicName,
                attempts = attempts,
                perfectRuns = perfectRuns,
                masteryPercent = newPercent,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordPuzzleAttempt(puzzleId: String, theme: String, rating: Int, solved: Boolean, hintsUsed: Int) {
        puzzleDao.insertAttempt(
            PuzzleAttemptEntity(
                puzzleId = puzzleId,
                theme = theme,
                rating = rating,
                solved = solved,
                hintsUsed = hintsUsed
            )
        )
        if (solved) {
            settingsRepository.incrementDailyStreakToday()
        } else {
            // Queue failed built-in puzzle for SM-2 spaced repetition review
            BuiltInCurriculum.puzzles.firstOrNull { it.id == puzzleId }?.let { p ->
                enqueueSpacedRepetitionPuzzle(p)
            }
        }
    }

    suspend fun enqueueSpacedRepetitionPuzzle(puzzle: TacticalPuzzle) {
        val key = "puzzle_${puzzle.id}"
        if (srDao.getByKey(key) == null) {
            srDao.upsert(
                SpacedRepetitionItemEntity(
                    itemKey = key,
                    itemType = "PUZZLE",
                    titleArabic = puzzle.titleArabic,
                    fen = puzzle.fen,
                    solutionUciCsv = puzzle.solutionUci.joinToString(","),
                    hintArabic = puzzle.hintArabic
                )
            )
        }
    }

    suspend fun recordSpacedRepetitionReview(item: SpacedRepetitionItemEntity, quality: Int) {
        val updated = Sm2Scheduler.nextReview(item, quality)
        srDao.upsert(updated)
        if (quality >= 3) {
            settingsRepository.incrementDailyStreakToday()
        }
    }

    suspend fun explainMoveWithAi(
        fenBefore: String,
        playedSan: String,
        bestSan: String,
        evalLabel: String
    ): AiExplanationResult {
        val settings = settingsRepository.settingsFlow.firstOrNull()
        if (settings?.aiExplanationEnabled != true) {
            return AiExplanationResult.MissingKeyOrDisabled
        }
        val key = settingsRepository.readApiKey()
        if (key.isBlank()) {
            return AiExplanationResult.MissingKeyOrDisabled
        }
        return aiExplanationService.explainMove(
            provider = settings.aiProvider,
            apiKey = key,
            fenBefore = fenBefore,
            evalLabel = evalLabel,
            playedSan = playedSan,
            bestLineOrMove = bestSan
        )
    }

    suspend fun askAiCoach(
        fen: String,
        recentMovesSan: List<String>,
        engineBestSan: String,
        evalText: String,
        questionArabic: String
    ): AiExplanationResult {
        val settings = settingsRepository.settingsFlow.firstOrNull()
        if (settings?.aiExplanationEnabled != true) {
            return AiExplanationResult.MissingKeyOrDisabled
        }
        val key = settingsRepository.readApiKey()
        if (key.isBlank()) {
            return AiExplanationResult.MissingKeyOrDisabled
        }
        return advancedRemote.askChessCoach(
            provider = settings.aiProvider,
            apiKey = key,
            fen = fen,
            recentMovesSan = recentMovesSan,
            engineBestSan = engineBestSan,
            evalText = evalText,
            userQuestionArabic = questionArabic
        )
    }

    fun buildCoachReviewReport(
        matchTitle: String,
        pgn: String,
        analyzedMoves: List<AnalyzedMove>
    ): GameReviewEntity {
        val whiteAcc = ChessEngine.calculateAccuracy(analyzedMoves, PieceColor.WHITE)
        val blackAcc = ChessEngine.calculateAccuracy(analyzedMoves, PieceColor.BLACK)

        val badMoves = analyzedMoves.filter {
            it.classification == MoveClassification.INACCURACY ||
                it.classification == MoveClassification.MISTAKE ||
                it.classification == MoveClassification.MISSED_WIN ||
                it.classification == MoveClassification.BLUNDER
        }
        val openingErrors = badMoves.count { it.ply <= 16 }
        val middlegameErrors = badMoves.count { it.ply in 17..50 }
        val endgameErrors = badMoves.count { it.ply > 50 }

        val blunders = analyzedMoves.count { it.classification == MoveClassification.BLUNDER }
        val mistakes = analyzedMoves.count {
            it.classification == MoveClassification.MISTAKE || it.classification == MoveClassification.MISSED_WIN
        }
        val inaccuracies = analyzedMoves.count { it.classification == MoveClassification.INACCURACY }

        val pattern = when {
            blunders >= 2 && middlegameErrors >= openingErrors ->
                "تترك قطعك معرضة للتهديد أو تغفل عن التكتيكات المضادة في وسط الدور."
            openingErrors >= 2 ->
                "تتسرع في مرحلة الافتتاح قبل إكمال نشر القطع وحماية الملك بالتبييت."
            endgameErrors >= 2 ->
                "تفقد الدقة في النهايات عندما تقل القطع وتصبح حسابات البيادق والملك حاسمة."
            mistakes + blunders == 0 ->
                "لعب منضبط للغاية دون أخطاء جسيمة؛ حافظ على نفس مستوى التحقق التكتيكي."
            else ->
                "تظهر أخطاء متفرقة أثناء التحول من الدفاع إلى الهجوم."
        }

        val strengths = buildList {
            if (openingErrors == 0) add("افتتاح متماسك وبداية قوية للانتشار")
            if (whiteAcc >= 80 || blackAcc >= 80) add("دقة عامة مرتفعة في اختيار النقلات المنطقية")
            if (analyzedMoves.any {
                    it.classification == MoveClassification.BRILLIANT ||
                        it.classification == MoveClassification.GREAT ||
                        it.classification == MoveClassification.BEST
                }
            ) {
                add("التقاط نقلات محرك دقيقة في اللحظات الحرجة")
            }
            if (isEmpty()) add("إصرار جيد في استكمال الدور ومحاولة إيجاد فرص مضادة")
        }.joinToString(" • ")

        val weaknesses = buildList {
            if (blunders > 0) add("الوقوع في ${ArabicFormatters.blundersCountPhrase(blunders)} كلّف أفضلية واضحة")
            if (middlegameErrors > openingErrors && middlegameErrors > 0) add("الحاجة لفحص تهديدات الخصم قبل كل هجوم في وسط اللعب")
            if (endgameErrors > 0) add("تحسين حسابات النهايات وسباقات البيادق")
            if (isEmpty()) add("لا توجد نقاط ضعف بارزة، يمكن رفع عمق الحساب التكتيكي أكثر")
        }.joinToString(" • ")

        return GameReviewEntity(
            matchTitle = matchTitle,
            whiteAccuracy = whiteAcc,
            blackAccuracy = blackAcc,
            openingErrors = openingErrors,
            middlegameErrors = middlegameErrors,
            endgameErrors = endgameErrors,
            blundersCount = blunders,
            mistakesCount = mistakes,
            inaccuraciesCount = inaccuracies,
            recurringPatternArabic = pattern,
            strengthsArabic = strengths,
            weaknessesArabic = weaknesses,
            pgn = pgn
        )
    }

    suspend fun saveCoachReview(review: GameReviewEntity): Long = reviewDao.insertReview(review)
    suspend fun deleteCoachReview(id: Long) = reviewDao.deleteReview(id)

    suspend fun recordEndgameResult(endgameId: String, titleArabic: String, won: Boolean, movesCount: Int) {
        val prev = endgameDao.getById(endgameId)
        val completed = (prev?.completed == true) || won
        val bestMoves = when {
            !won -> prev?.bestMovesCount ?: 0
            prev == null || prev.bestMovesCount == 0 -> movesCount
            else -> minOf(prev.bestMovesCount, movesCount)
        }
        endgameDao.upsert(
            EndgameProgressEntity(
                endgameId = endgameId,
                titleArabic = titleArabic,
                completed = completed,
                attempts = (prev?.attempts ?: 0) + 1,
                bestMovesCount = bestMoves,
                lastPlayedAt = System.currentTimeMillis()
            )
        )
        if (won) settingsRepository.incrementDailyStreakToday()
    }

    suspend fun recordLessonPuzzleSolved(lesson: TacticsLesson, puzzleId: String) {
        val prev = lessonDao.getById(lesson.id)
        val solvedSet = prev?.solvedPuzzleIdsCsv
            ?.split(',')
            ?.filter { it.isNotBlank() }
            ?.toMutableSet() ?: mutableSetOf()
        solvedSet.add(puzzleId)
        val allSolved = lesson.practicePuzzleIds.all { it in solvedSet }
        lessonDao.upsert(
            TacticsLessonProgressEntity(
                lessonId = lesson.id,
                titleArabic = lesson.titleArabic,
                solvedPuzzleIdsCsv = solvedSet.joinToString(","),
                completed = (prev?.completed == true) || allSolved,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
        settingsRepository.incrementDailyStreakToday()
    }

    suspend fun recordVisionSession(modeId: String, score: Int) {
        val prev = visionDao.getById(modeId)
        visionDao.upsert(
            VisionProgressEntity(
                modeId = modeId,
                highScore = maxOf(prev?.highScore ?: 0, score),
                totalSessions = (prev?.totalSessions ?: 0) + 1,
                lastScore = score,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun upsertRepertoire(entity: RepertoireEntity): Long = repertoireDao.upsert(entity)
    suspend fun deleteRepertoire(id: Long) = repertoireDao.deleteById(id)

    suspend fun enqueueRepertoireLineForSm2(
        repertoireName: String,
        lineUci: List<String>,
        sideWhite: Boolean
    ) {
        if (lineUci.isEmpty()) return
        val userMoveIdx = if (sideWhite) 0 else 1
        val expectedMove = lineUci.getOrNull(userMoveIdx) ?: lineUci.first()
        var board = ChessBoard.initial()
        for (i in 0 until userMoveIdx.coerceAtMost(lineUci.size)) {
            board = board.applyUciMove(lineUci[i])?.first ?: break
        }
        val key = "rep_${repertoireName.hashCode()}_${lineUci.joinToString("_").hashCode()}"
        if (srDao.getByKey(key) == null) {
            srDao.upsert(
                SpacedRepetitionItemEntity(
                    itemKey = key,
                    itemType = "REPERTOIRE",
                    titleArabic = "ريبيرتوار: $repertoireName (${if (sideWhite) "الأبيض" else "الأسود"})",
                    fen = board.toFen(),
                    solutionUciCsv = expectedMove,
                    hintArabic = "تذكّر نقلة خطك المحفوظ: $expectedMove (${lineUci.take(4).joinToString(" ")})"
                )
            )
        }
    }

    suspend fun saveCustomPosition(titleArabic: String, fen: String, notesArabic: String): Long =
        customPosDao.insert(CustomPositionEntity(titleArabic = titleArabic, fen = fen, notesArabic = notesArabic))

    suspend fun deleteCustomPosition(id: Long) = customPosDao.deleteById(id)

    suspend fun saveGuessGameScore(gameId: String, titleArabic: String, correct: Int, total: Int) {
        val pct = if (total > 0) (correct * 100 / total) else 0
        guessScoreDao.upsert(
            GuessGameScoreEntity(
                gameId = gameId,
                titleArabic = titleArabic,
                accuracyPercent = pct,
                movesCorrect = correct,
                movesTotal = total
            )
        )
    }

    suspend fun recordPatternDrill(patternTypeArabic: String, correct: Boolean, reactionTimeMs: Long) {
        patternStatDao.insert(
            PatternDrillStatEntity(
                patternTypeArabic = patternTypeArabic,
                correct = correct,
                reactionTimeMs = reactionTimeMs
            )
        )
    }

    suspend fun recordClockGameStat(
        timeControlLabel: String,
        avgMoveSeconds: Double,
        longestThinkSeconds: Double,
        resultArabic: String
    ) {
        clockStatDao.insert(
            ClockGameStatEntity(
                timeControlLabel = timeControlLabel,
                avgMoveSeconds = avgMoveSeconds,
                longestThinkSeconds = longestThinkSeconds,
                resultArabic = resultArabic
            )
        )
    }
}
