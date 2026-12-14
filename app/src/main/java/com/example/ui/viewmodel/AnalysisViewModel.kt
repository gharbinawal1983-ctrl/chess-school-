package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.AnalyzedMove
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.EngineEvaluation
import com.example.chess.ParsedPgnGame
import com.example.chess.PgnParser
import com.example.data.local.GameReviewEntity
import com.example.data.local.SavedGameEntity
import com.example.data.remote.AiExplanationResult
import com.example.data.remote.ApiResult
import com.example.data.remote.ImportedGameItem
import com.example.data.remote.TablebaseResult
import com.example.data.repository.ChessRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ImportPlatform(val arabicLabel: String) {
    CHESS_COM("Chess.com"),
    LICHESS("Lichess")
}

data class AnalysisUiState(
    val selectedPlatform: ImportPlatform = ImportPlatform.LICHESS,
    val usernameInput: String = "",
    val isFetchingGames: Boolean = false,
    val importedGames: List<ImportedGameItem> = emptyList(),
    val activeGameItem: ImportedGameItem? = null,
    val boardsTimeline: List<ChessBoard> = listOf(ChessBoard.initial()),
    val sanMoves: List<String> = emptyList(),
    val rawMoves: List<Pair<ChessMove, String>> = emptyList(),
    val currentPly: Int = 0,
    val boardFlipped: Boolean = false,
    val isAnalyzing: Boolean = false,
    val analysisProgress: Float = 0f,
    val analyzedMoves: List<AnalyzedMove> = emptyList(),
    val currentEval: EngineEvaluation = EngineEvaluation(scoreCpWhite = 20),
    val isCloudEval: Boolean = false,
    val tablebaseQualifies: Boolean = false,
    val tablebaseResult: TablebaseResult? = null,
    val tablebaseMessage: String? = null,
    val aiExplanation: String? = null,
    val aiNeedsSettingsPrompt: Boolean = false,
    val isLoadingAiExplanation: Boolean = false,
    val activeCoachReview: GameReviewEntity? = null,
    val isAutoPlaying: Boolean = false,
    val lastShareLink: String? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class AnalysisViewModel(
    private val repository: ChessRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalysisUiState())
    val uiState: StateFlow<AnalysisUiState> = _uiState.asStateFlow()

    val recentFiveReviews: StateFlow<List<GameReviewEntity>> = repository.observeRecentFiveReviews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReviews: StateFlow<List<GameReviewEntity>> = repository.observeAllReviews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var analysisJob: Job? = null
    private var liveEvalJob: Job? = null
    private var autoPlayJob: Job? = null

    init {
        viewModelScope.launch {
            val s = repository.settingsRepository.settingsFlow.firstOrNull()
            if (s != null) {
                val user = if (_uiState.value.selectedPlatform == ImportPlatform.CHESS_COM) {
                    s.lastChessComUser
                } else {
                    s.lastLichessUser
                }
                if (user.isNotBlank()) {
                    _uiState.update { it.copy(usernameInput = user) }
                }
            }
        }
    }

    fun selectPlatform(platform: ImportPlatform) {
        viewModelScope.launch {
            val s = repository.settingsRepository.settingsFlow.firstOrNull()
            val savedUser = if (platform == ImportPlatform.CHESS_COM) s?.lastChessComUser.orEmpty() else s?.lastLichessUser.orEmpty()
            _uiState.update {
                it.copy(
                    selectedPlatform = platform,
                    usernameInput = if (savedUser.isNotBlank()) savedUser else it.usernameInput,
                    errorMessage = null
                )
            }
        }
    }

    fun updateUsername(value: String) {
        _uiState.update { it.copy(usernameInput = value, errorMessage = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, statusMessage = null) }
    }

    fun importGames() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingGames = true, errorMessage = null, statusMessage = null) }
            val result = when (state.selectedPlatform) {
                ImportPlatform.CHESS_COM -> repository.importChessComGames(state.usernameInput)
                ImportPlatform.LICHESS -> repository.importLichessGames(state.usernameInput)
            }
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isFetchingGames = false,
                            importedGames = result.data,
                            statusMessage = "تم استيراد ${result.data.size} مباراة بنجاح."
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isFetchingGames = false, errorMessage = result.arabicMessage)
                    }
                }
            }
        }
    }

    fun loadPgnText(pgn: String) {
        val parsed = PgnParser.parse(pgn)
        if (parsed == null || parsed.moves.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "نص PGN غير صالح أو لا يحتوي على نقلات.") }
            return
        }
        val item = ImportedGameItem(
            source = "PGN",
            whiteName = parsed.white,
            blackName = parsed.black,
            whiteElo = parsed.whiteElo,
            blackElo = parsed.blackElo,
            result = parsed.result,
            timeControl = "مخصص",
            eco = parsed.eco,
            openingName = parsed.opening,
            pgn = pgn,
            dateLabel = parsed.date
        )
        openGameForAnalysis(item, parsed)
    }

    fun loadCustomFen(fen: String, titleArabic: String = "موقف مخصص") {
        val board = ChessBoard.fromFen(fen)
        if (board == null) {
            _uiState.update { it.copy(errorMessage = "نص FEN غير صالح.") }
            return
        }
        analysisJob?.cancel()
        val item = ImportedGameItem(
            source = "محرر المواقف",
            whiteName = titleArabic,
            blackName = "تحليل حر",
            whiteElo = "—",
            blackElo = "—",
            result = "*",
            timeControl = "موقف",
            eco = "",
            openingName = "",
            pgn = PgnParser.exportPgn(titleArabic, "تحليل حر", "*", emptyList(), fen),
            dateLabel = "اليوم"
        )
        _uiState.update {
            it.copy(
                activeGameItem = item,
                boardsTimeline = listOf(board),
                sanMoves = emptyList(),
                rawMoves = emptyList(),
                currentPly = 0,
                analyzedMoves = emptyList(),
                isAnalyzing = false,
                analysisProgress = 0f,
                aiExplanation = null,
                errorMessage = null,
                statusMessage = "تم تحميل الموقف المخصص للتحليل."
            )
        }
        evaluateCurrentPosition()
    }

    fun loadSavedGame(entity: SavedGameEntity) {
        val parsed = PgnParser.parse(entity.pgn) ?: return
        val item = ImportedGameItem(
            source = entity.source,
            whiteName = entity.whiteName,
            blackName = entity.blackName,
            whiteElo = entity.whiteElo,
            blackElo = entity.blackElo,
            result = entity.result,
            timeControl = "",
            eco = entity.eco,
            openingName = entity.openingName,
            pgn = entity.pgn,
            dateLabel = entity.dateLabel
        )
        val initialBoard = ChessBoard.fromFen(parsed.initialFen) ?: ChessBoard.initial()
        val preAnalyzed = if (entity.analysisJson.isNotBlank()) {
            repository.deserializeAnalysis(initialBoard, entity.analysisJson)
        } else emptyList()

        openGameForAnalysis(item, parsed, preAnalyzed)
    }

    fun openGameForAnalysis(
        item: ImportedGameItem,
        preParsed: ParsedPgnGame? = null,
        preAnalyzed: List<AnalyzedMove> = emptyList()
    ) {
        val parsed = preParsed ?: PgnParser.parse(item.pgn)
        if (parsed == null) {
            _uiState.update { it.copy(errorMessage = "تعذر قراءة نقلات هذه المباراة.") }
            return
        }
        analysisJob?.cancel()
        val initial = ChessBoard.fromFen(parsed.initialFen) ?: ChessBoard.initial()
        val timeline = mutableListOf(initial)
        var b = initial
        for ((m, _) in parsed.moves) {
            b = b.applyMove(m)
            timeline.add(b)
        }
        _uiState.update {
            it.copy(
                activeGameItem = item,
                boardsTimeline = timeline,
                sanMoves = parsed.moves.map { p -> p.second },
                rawMoves = parsed.moves,
                currentPly = 0,
                analyzedMoves = preAnalyzed,
                isAnalyzing = false,
                analysisProgress = if (preAnalyzed.isNotEmpty()) 1f else 0f,
                aiExplanation = null,
                errorMessage = null
            )
        }
        evaluateCurrentPosition()
    }

    fun runFullAnalysis() {
        val state = _uiState.value
        val moves = state.rawMoves
        if (moves.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "اختر أو استورد مباراة أولًا للتحليل.") }
            return
        }
        analysisJob?.cancel()
        analysisJob = viewModelScope.launch {
            val depth = repository.settingsRepository.settingsFlow.firstOrNull()?.engineDepth ?: 14
            _uiState.update { it.copy(isAnalyzing = true, analysisProgress = 0f, analyzedMoves = emptyList(), errorMessage = null) }
            val startBoard = state.boardsTimeline.firstOrNull() ?: ChessBoard.initial()
            ChessEngine.analyzeGame(startBoard, moves, depth).collect { progress ->
                val frac = if (progress.totalPlies > 0) {
                    progress.completedPlies.toFloat() / progress.totalPlies
                } else 1f
                _uiState.update { curr ->
                    val evalForCurrentPly = if (curr.currentPly > 0 && curr.currentPly <= progress.analyzedMoves.size) {
                        val m = progress.analyzedMoves[curr.currentPly - 1]
                        EngineEvaluation(
                            scoreCpWhite = m.evalAfterCp,
                            isMate = m.isMateScore,
                            mateInMoves = m.mateIn,
                            bestMoveSan = m.bestMoveSan
                        )
                    } else curr.currentEval
                    curr.copy(
                        analyzedMoves = progress.analyzedMoves,
                        analysisProgress = frac,
                        isAnalyzing = !progress.isFinished,
                        currentEval = evalForCurrentPly,
                        statusMessage = if (progress.isFinished) "اكتمل تحليل المباراة!" else null
                    )
                }
            }
        }
    }

    fun saveAnalysisLocally() {
        val state = _uiState.value
        val item = state.activeGameItem ?: return
        viewModelScope.launch {
            val savedId = repository.saveAnalyzedGame(item, state.analyzedMoves)
            _uiState.update {
                it.copy(
                    lastShareLink = "https://chess-school.app/analysis/$savedId",
                    statusMessage = "تم حفظ التحليل محليًا بنجاح (الرابط: /analysis/$savedId)."
                )
            }
        }
    }

    suspend fun saveAndBuildShareText(): String {
        val state = _uiState.value
        val item = state.activeGameItem ?: ImportedGameItem(
            source = "محلي",
            whiteName = "الأبيض",
            blackName = "الأسود",
            whiteElo = "—",
            blackElo = "—",
            result = "*",
            timeControl = "تحليل",
            eco = "",
            openingName = "",
            pgn = buildAnnotatedExportText(),
            dateLabel = "اليوم"
        )
        val savedId = repository.saveAnalyzedGame(item, state.analyzedMoves)
        val webLink = "https://chess-school.app/analysis/$savedId"
        val appLink = "chessschool://analysis/$savedId"
        _uiState.update {
            it.copy(
                lastShareLink = webLink,
                statusMessage = "تم تجهيز رابط التحليل: /analysis/$savedId"
            )
        }
        val whiteAcc = if (state.analyzedMoves.isNotEmpty()) {
            ChessEngine.calculateAccuracy(state.analyzedMoves, com.example.chess.PieceColor.WHITE)
        } else null
        val blackAcc = if (state.analyzedMoves.isNotEmpty()) {
            ChessEngine.calculateAccuracy(state.analyzedMoves, com.example.chess.PieceColor.BLACK)
        } else null
        val accLine = if (whiteAcc != null && blackAcc != null) {
            "\nدقة الأبيض: $whiteAcc% | دقة الأسود: $blackAcc%"
        } else ""
        return "تحليل مباراة في مدرسة الشطرنج:\n${item.whiteName} ضد ${item.blackName} (${item.result})$accLine\nرابط التحليل: $webLink\nفتح مباشر في التطبيق: $appLink\n\n${buildAnnotatedExportText()}"
    }

    fun loadGameById(id: Long) {
        viewModelScope.launch {
            val entity = repository.getSavedGameById(id)
            if (entity != null) {
                loadSavedGame(entity)
                _uiState.update {
                    it.copy(statusMessage = "تم فتح التحليل المشترك #${entity.id}.")
                }
            } else {
                _uiState.update {
                    it.copy(errorMessage = "التحليل المطلوب (#$id) غير محفوظ على هذا الجهاز.")
                }
            }
        }
    }

    fun toggleAutoPlay() {
        if (_uiState.value.isAutoPlaying) {
            stopAutoPlay()
            return
        }
        val maxPly = _uiState.value.boardsTimeline.lastIndex
        if (maxPly <= 0) return
        if (_uiState.value.currentPly >= maxPly) {
            jumpToPly(0)
        }
        _uiState.update { it.copy(isAutoPlaying = true) }
        autoPlayJob?.cancel()
        autoPlayJob = viewModelScope.launch {
            while (isActive) {
                delay(950L)
                val curr = _uiState.value
                if (!curr.isAutoPlaying) break
                val next = curr.currentPly + 1
                if (next > curr.boardsTimeline.lastIndex) {
                    _uiState.update { it.copy(isAutoPlaying = false) }
                    break
                }
                jumpToPly(next)
            }
        }
    }

    fun stopAutoPlay() {
        autoPlayJob?.cancel()
        _uiState.update { it.copy(isAutoPlaying = false) }
    }

    fun jumpToPly(ply: Int, fromUser: Boolean = false) {
        if (fromUser && _uiState.value.isAutoPlaying) {
            stopAutoPlay()
        }
        val state = _uiState.value
        val clamped = ply.coerceIn(0, state.boardsTimeline.lastIndex)
        val analyzed = if (clamped > 0 && clamped <= state.analyzedMoves.size) {
            state.analyzedMoves[clamped - 1]
        } else null

        val eval = if (analyzed != null) {
            EngineEvaluation(
                scoreCpWhite = analyzed.evalAfterCp,
                isMate = analyzed.isMateScore,
                mateInMoves = analyzed.mateIn,
                bestMoveSan = analyzed.bestMoveSan
            )
        } else state.currentEval

        _uiState.update {
            it.copy(
                currentPly = clamped,
                currentEval = eval,
                aiExplanation = null,
                aiNeedsSettingsPrompt = false
            )
        }
        evaluateCurrentPosition(preserveAnalyzedScore = analyzed != null)
    }

    fun flipBoard() {
        _uiState.update { it.copy(boardFlipped = !it.boardFlipped) }
    }

    private fun evaluateCurrentPosition(preserveAnalyzedScore: Boolean = false) {
        val state = _uiState.value
        val board = state.boardsTimeline.getOrNull(state.currentPly) ?: return
        val qualifiesTb = repository.tablebaseService.qualifies(board)
        _uiState.update {
            it.copy(
                tablebaseQualifies = qualifiesTb,
                tablebaseResult = null,
                tablebaseMessage = null
            )
        }
        liveEvalJob?.cancel()
        liveEvalJob = viewModelScope.launch {
            val s = repository.settingsRepository.settingsFlow.firstOrNull()
            val depth = s?.engineDepth ?: 14
            val useCloud = s?.cloudEngineEnabled ?: false
            val (eval, isCloud) = repository.advancedRemote.evaluateWithOptionalCloud(
                board = board,
                localDepth = depth,
                useCloud = useCloud,
                isOffline = false,
                multiPv = 3
            )
            _uiState.update { curr ->
                val mergedEval = if (preserveAnalyzedScore) {
                    curr.currentEval.copy(topLines = eval.topLines)
                } else eval
                curr.copy(currentEval = mergedEval, isCloudEval = isCloud)
            }
            if (qualifiesTb) {
                when (val tb = repository.probeTablebase(board.toFen())) {
                    is ApiResult.Success -> _uiState.update {
                        it.copy(tablebaseResult = tb.data, tablebaseMessage = tb.data.formattedSummaryArabic)
                    }
                    is ApiResult.Error -> _uiState.update {
                        it.copy(tablebaseMessage = "غير متوفر — ${tb.arabicMessage}")
                    }
                }
            }
        }
    }

    fun buildAnnotatedExportText(): String {
        val s = _uiState.value
        val g = s.activeGameItem
        val initialFen = s.boardsTimeline.firstOrNull()?.toFen() ?: ChessBoard.STARTING_FEN
        if (s.analyzedMoves.isNotEmpty()) {
            return repository.buildAnnotatedArabicPgn(
                white = g?.whiteName ?: "الأبيض",
                black = g?.blackName ?: "الأسود",
                result = g?.result ?: "*",
                analyzedMoves = s.analyzedMoves,
                initialFen = initialFen
            )
        }
        return g?.pgn ?: PgnParser.exportPgn("الأبيض", "الأسود", "*", s.sanMoves, initialFen)
    }

    fun requestMoveExplanation() {
        val state = _uiState.value
        val ply = state.currentPly
        if (ply <= 0 || ply > state.analyzedMoves.size) {
            _uiState.update { it.copy(aiExplanation = "قم بتشغيل التحليل الكامل واختر نقلة لشرحها.") }
            return
        }
        val analyzed = state.analyzedMoves[ply - 1]
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAiExplanation = true, aiNeedsSettingsPrompt = false) }
            when (
                val res = repository.explainMoveWithAi(
                    fenBefore = analyzed.fenBefore,
                    playedSan = analyzed.san,
                    bestSan = analyzed.bestMoveSan ?: analyzed.san,
                    evalLabel = analyzed.classification.arabicLabel
                )
            ) {
                is AiExplanationResult.Success -> _uiState.update {
                    it.copy(isLoadingAiExplanation = false, aiExplanation = res.sentence, aiNeedsSettingsPrompt = false)
                }
                AiExplanationResult.MissingKeyOrDisabled -> _uiState.update {
                    it.copy(
                        isLoadingAiExplanation = false,
                        aiNeedsSettingsPrompt = true,
                        aiExplanation = ChessEngine.buildHeuristicArabicExplanation(analyzed)
                    )
                }
                is AiExplanationResult.Error -> _uiState.update {
                    it.copy(
                        isLoadingAiExplanation = false,
                        aiExplanation = "${ChessEngine.buildHeuristicArabicExplanation(analyzed)}\n(${res.arabicMessage})"
                    )
                }
            }
        }
    }

    fun generateAndSaveCoachReview(onReady: () -> Unit = {}) {
        val state = _uiState.value
        if (state.analyzedMoves.isEmpty()) return
        val game = state.activeGameItem
        val title = if (game != null) "${game.whiteName} ضد ${game.blackName}" else "مباراة محللة"
        val pgn = game?.pgn.orEmpty()
        viewModelScope.launch {
            val report = repository.buildCoachReviewReport(title, pgn, state.analyzedMoves)
            val id = repository.saveCoachReview(report)
            _uiState.update { it.copy(activeCoachReview = report.copy(id = id)) }
            onReady()
        }
    }

    fun selectSavedReview(review: GameReviewEntity) {
        _uiState.update { it.copy(activeCoachReview = review) }
    }

    fun deleteSavedReview(id: Long) {
        viewModelScope.launch { repository.deleteCoachReview(id) }
    }
}
