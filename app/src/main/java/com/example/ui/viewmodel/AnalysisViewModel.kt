package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.AnalyzedMove
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.CoachCommentGenerator
import com.example.chess.CoachPersona
import com.example.chess.CornerCoachState
import com.example.chess.EngineEvaluation
import com.example.chess.EngineManager
import com.example.chess.ParsedPgnGame
import com.example.chess.PerformanceEloReport
import com.example.chess.PgnParser
import com.example.data.firebase.GeminiCoachResult
import com.example.data.firebase.GeminiCoachService
import com.example.data.local.GameReviewEntity
import com.example.data.local.SavedGameEntity
import com.example.data.remote.AiExplanationResult
import com.example.data.remote.ApiResult
import com.example.data.remote.ImportedGameItem
import com.example.data.remote.TablebaseResult
import com.example.data.repository.ChessRepository
import com.example.ui.theme.AppLanguage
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
    val completedPlies: Int = 0,
    val totalPlies: Int = 0,
    val analyzedMoves: List<AnalyzedMove> = emptyList(),
    val performanceElo: PerformanceEloReport? = null,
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
    val cornerCoach: CornerCoachState = CornerCoachState(),
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class AnalysisViewModel(
    private val repository: ChessRepository,
    private val geminiCoachService: GeminiCoachService = GeminiCoachService()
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
    private var cornerCoachGeminiJob: Job? = null
    private var currentAppLanguage: AppLanguage = AppLanguage.AUTO

    init {
        viewModelScope.launch {
            var initializedUser = false
            repository.settingsRepository.settingsFlow.collect { s ->
                currentAppLanguage = s.appLanguage
                if (!initializedUser) {
                    initializedUser = true
                    val user = if (_uiState.value.selectedPlatform == ImportPlatform.CHESS_COM) {
                        s.lastChessComUser
                    } else {
                        s.lastLichessUser
                    }
                    if (user.isNotBlank()) {
                        _uiState.update { it.copy(usernameInput = user) }
                    }
                }
                refreshCornerCoachComment(triggerAutoGemini = false)
            }
        }
        refreshCornerCoachComment(triggerAutoGemini = false)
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
                performanceElo = null,
                isAnalyzing = false,
                analysisProgress = 0f,
                aiExplanation = null,
                errorMessage = null,
                statusMessage = "تم تحميل الموقف المخصص للتحليل."
            )
        }
        refreshCornerCoachComment(triggerAutoGemini = false)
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
                performanceElo = if (preAnalyzed.size >= 2) {
                    ChessEngine.estimatePerformanceElo(
                        moves = preAnalyzed,
                        whiteHeaderElo = item.whiteElo,
                        blackHeaderElo = item.blackElo,
                        result = item.result
                    )
                } else null,
                isAnalyzing = false,
                analysisProgress = if (preAnalyzed.isNotEmpty()) 1f else 0f,
                aiExplanation = null,
                errorMessage = null
            )
        }
        refreshCornerCoachComment(triggerAutoGemini = false)
        evaluateCurrentPosition()
    }

    fun stopActiveAnalysis() {
        analysisJob?.cancel()
        analysisJob = null
        liveEvalJob?.cancel()
        liveEvalJob = null
        EngineManager.stop("analysis_screen")
        _uiState.update { it.copy(isAnalyzing = false) }
    }

    override fun onCleared() {
        stopActiveAnalysis()
        stopAutoPlay()
        cornerCoachGeminiJob?.cancel()
        super.onCleared()
    }

    fun runFullAnalysis() {
        val state = _uiState.value
        val moves = state.rawMoves
        if (moves.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "اختر أو استورد مباراة أولًا للتحليل.") }
            return
        }
        analysisJob?.cancel()
        val job = viewModelScope.launch {
            val depth = repository.settingsRepository.settingsFlow.firstOrNull()?.engineDepth ?: 14
            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analysisProgress = 0f,
                    completedPlies = 0,
                    totalPlies = moves.size,
                    analyzedMoves = emptyList(),
                    performanceElo = null,
                    errorMessage = null
                )
            }
            val startBoard = state.boardsTimeline.firstOrNull() ?: ChessBoard.initial()
            val activeItem = state.activeGameItem
            ChessEngine.analyzeGame(startBoard, moves, depth).collect { progress ->
                val frac = if (progress.totalPlies > 0) {
                    progress.completedPlies.toFloat() / progress.totalPlies
                } else 1f
                val eloReport = if (progress.analyzedMoves.size >= 2 || progress.isFinished) {
                    ChessEngine.estimatePerformanceElo(
                        moves = progress.analyzedMoves,
                        whiteHeaderElo = activeItem?.whiteElo,
                        blackHeaderElo = activeItem?.blackElo,
                        result = activeItem?.result
                    )
                } else null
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
                        performanceElo = eloReport,
                        analysisProgress = frac,
                        completedPlies = progress.completedPlies,
                        totalPlies = progress.totalPlies,
                        isAnalyzing = !progress.isFinished,
                        currentEval = evalForCurrentPly,
                        statusMessage = if (progress.isFinished) "اكتمل تحليل المباراة!" else null
                    )
                }
                refreshCornerCoachComment(triggerAutoGemini = false)
            }
        }
        analysisJob = job
        EngineManager.registerJob("analysis_screen", job)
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
            val eloReport = state.performanceElo ?: ChessEngine.estimatePerformanceElo(
                moves = state.analyzedMoves,
                whiteHeaderElo = item.whiteElo,
                blackHeaderElo = item.blackElo,
                result = item.result
            )
            "\nدقة الأبيض: $whiteAcc% (~${eloReport.white.estimatedElo} Elo) | دقة الأسود: $blackAcc% (~${eloReport.black.estimatedElo} Elo)"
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
        refreshCornerCoachComment(triggerAutoGemini = true)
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
            val cached = EngineManager.getCachedEvaluation(board.toFen(), depth, multiPv = 3)
            if (cached == null) {
                delay(75L) // Debounce rapid ply scrubbing while keeping cached hits instant
            }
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
            refreshCornerCoachComment(triggerAutoGemini = false)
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

    fun selectCoachPersona(persona: CoachPersona) {
        _uiState.update {
            it.copy(
                cornerCoach = it.cornerCoach.copy(
                    selectedPersona = persona,
                    isExpanded = true,
                    geminiError = null
                )
            )
        }
        refreshCornerCoachComment(triggerAutoGemini = true)
    }

    fun toggleCornerCoachExpanded() {
        val nextExpanded = !_uiState.value.cornerCoach.isExpanded
        _uiState.update {
            it.copy(cornerCoach = it.cornerCoach.copy(isExpanded = nextExpanded))
        }
        if (nextExpanded) {
            refreshCornerCoachComment(triggerAutoGemini = true)
        }
    }

    fun toggleCornerCoachAutoGemini() {
        val nextAuto = !_uiState.value.cornerCoach.autoAskGemini
        _uiState.update {
            it.copy(cornerCoach = it.cornerCoach.copy(autoAskGemini = nextAuto))
        }
        if (nextAuto) {
            requestCornerCoachGeminiComment()
        }
    }

    fun requestCornerCoachGeminiComment(isOffline: Boolean = false) {
        val state = _uiState.value
        val coach = state.cornerCoach
        val board = state.boardsTimeline.getOrElse(state.currentPly) { state.boardsTimeline.first() }
        val fen = board.toFen()
        val analyzed = if (state.currentPly > 0) state.analyzedMoves.getOrNull(state.currentPly - 1) else null
        val san = analyzed?.san ?: if (state.currentPly > 0) state.sanMoves.getOrNull(state.currentPly - 1) else null
        val persona = coach.selectedPersona
        val lang = currentAppLanguage

        val cached = geminiCoachService.getCachedPersonaComment(persona, fen, san, lang)
        if (!cached.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    cornerCoach = it.cornerCoach.copy(
                        geminiComment = cached,
                        isGeminiLoading = false,
                        geminiError = null
                    )
                )
            }
            return
        }

        if (isOffline) {
            _uiState.update {
                it.copy(
                    cornerCoach = it.cornerCoach.copy(
                        isGeminiLoading = false,
                        geminiError = "غير متصل بالإنترنت — يُعرض التوجيه المحلي الفوري حاليًا."
                    )
                )
            }
            return
        }

        cornerCoachGeminiJob?.cancel()
        cornerCoachGeminiJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    cornerCoach = it.cornerCoach.copy(
                        isGeminiLoading = true,
                        geminiError = null
                    )
                )
            }
            val result = geminiCoachService.generatePersonaMoveComment(
                persona = persona,
                fen = fen,
                moveSan = san,
                classificationLabel = analyzed?.classification?.arabicLabel,
                evalText = state.currentEval.formatScore(),
                bestMoveSan = analyzed?.bestMoveSan ?: state.currentEval.bestMoveSan,
                isSacrifice = analyzed?.isSacrifice == true,
                isOnlyMove = analyzed?.isOnlyMove == true,
                lang = lang
            )
            _uiState.update { curr ->
                // Guard against stale response if user switched ply or persona while awaiting Gemini
                val activeBoard = curr.boardsTimeline.getOrElse(curr.currentPly) { curr.boardsTimeline.first() }
                if (activeBoard.toFen() != fen || curr.cornerCoach.selectedPersona != persona) {
                    return@update curr
                }
                when (result) {
                    is GeminiCoachResult.Success -> curr.copy(
                        cornerCoach = curr.cornerCoach.copy(
                            geminiComment = result.data,
                            isGeminiLoading = false,
                            geminiError = null
                        )
                    )
                    is GeminiCoachResult.Error -> curr.copy(
                        cornerCoach = curr.cornerCoach.copy(
                            isGeminiLoading = false,
                            geminiError = result.arabicMessage
                        )
                    )
                }
            }
        }
    }

    private fun refreshCornerCoachComment(triggerAutoGemini: Boolean) {
        val state = _uiState.value
        val coach = state.cornerCoach
        val board = state.boardsTimeline.getOrElse(state.currentPly) { state.boardsTimeline.first() }
        val fen = board.toFen()
        val analyzed = if (state.currentPly > 0) state.analyzedMoves.getOrNull(state.currentPly - 1) else null
        val san = analyzed?.san ?: if (state.currentPly > 0) state.sanMoves.getOrNull(state.currentPly - 1) else null
        val instant = CoachCommentGenerator.buildInstantComment(
            persona = coach.selectedPersona,
            analyzed = analyzed,
            eval = state.currentEval,
            fen = fen,
            san = san,
            ply = state.currentPly,
            lang = currentAppLanguage
        )
        val cachedGemini = geminiCoachService.getCachedPersonaComment(
            persona = coach.selectedPersona,
            fen = fen,
            moveSan = san,
            lang = currentAppLanguage
        )
        _uiState.update { curr ->
            curr.copy(
                cornerCoach = curr.cornerCoach.copy(
                    localComment = instant,
                    geminiComment = cachedGemini,
                    geminiError = null,
                    isGeminiLoading = false
                )
            )
        }
        if (triggerAutoGemini && coach.autoAskGemini && coach.isExpanded && cachedGemini == null) {
            requestCornerCoachGeminiComment()
        }
    }
}
