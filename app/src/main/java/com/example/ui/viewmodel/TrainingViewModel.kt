package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.EngineEvaluation
import com.example.chess.GameTermination
import com.example.chess.PgnParser
import com.example.chess.PieceColor
import com.example.data.local.EndgameProgressEntity
import com.example.data.local.TacticsLessonProgressEntity
import com.example.data.remote.ApiResult
import com.example.data.remote.ImportedGameItem
import com.example.data.remote.TablebaseResult
import com.example.data.repository.BuiltInCurriculum
import com.example.data.repository.ChessRepository
import com.example.data.repository.EndgameDrill
import com.example.data.repository.EndgameGoal
import com.example.data.repository.TacticalPuzzle
import com.example.data.repository.TacticsLesson
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TrainingSubTab(val arabicLabel: String) {
    PLAY_ENGINE("ضد المحرك"),
    ENDGAMES("النهايات"),
    LESSONS("التكتيك"),
    VISION("الرؤية")
}

data class TrainingUiState(
    val activeSubTab: TrainingSubTab = TrainingSubTab.PLAY_ENGINE,
    val userColor: PieceColor = PieceColor.WHITE,
    val engineElo: Int = 1200,
    val showLiveEval: Boolean = true,
    val boardHistory: List<ChessBoard> = listOf(ChessBoard.initial()),
    val sanHistory: List<String> = emptyList(),
    val moveHistory: List<ChessMove> = emptyList(),
    val initialFen: String = ChessBoard.STARTING_FEN,
    val activeEndgameDrill: EndgameDrill? = null,
    val endgameOutcomeMessage: String? = null,
    val endgameSuccess: Boolean? = null,
    val tablebaseQualifies: Boolean = false,
    val tablebaseSummary: String? = null,
    val tablebaseResult: TablebaseResult? = null,
    val isEngineThinking: Boolean = false,
    val evaluation: EngineEvaluation = EngineEvaluation(scoreCpWhite = 20),
    val hintMove: ChessMove? = null,
    val termination: GameTermination = GameTermination.ONGOING,
    val statusMessage: String? = null,
    // Tactics Lesson interactive practice
    val activeLesson: TacticsLesson? = null,
    val lessonPuzzleIndex: Int = 0,
    val lessonPuzzleBoard: ChessBoard = ChessBoard.initial(),
    val lessonPuzzleStep: Int = 0,
    val lessonPuzzleSolved: Boolean = false,
    val lessonFeedback: String? = null
)

class TrainingViewModel(
    private val repository: ChessRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrainingUiState())
    val uiState: StateFlow<TrainingUiState> = _uiState.asStateFlow()

    val endgameProgress: StateFlow<List<EndgameProgressEntity>> = repository.observeEndgameProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lessonProgress: StateFlow<List<TacticsLessonProgressEntity>> = repository.observeTacticsLessonProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var engineJob: Job? = null

    init {
        viewModelScope.launch {
            val elo = repository.settingsRepository.settingsFlow.firstOrNull()?.engineElo ?: 1200
            _uiState.update { it.copy(engineElo = elo) }
        }
    }

    fun selectSubTab(tab: TrainingSubTab) {
        _uiState.update { it.copy(activeSubTab = tab) }
    }

    fun setEngineElo(elo: Int) {
        _uiState.update { it.copy(engineElo = elo) }
        viewModelScope.launch { repository.settingsRepository.setEngineElo(elo) }
    }

    fun toggleLiveEval() {
        _uiState.update { it.copy(showLiveEval = !it.showLiveEval) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun startNewGame(userColor: PieceColor = _uiState.value.userColor) {
        engineJob?.cancel()
        val initial = ChessBoard.initial()
        _uiState.update {
            it.copy(
                activeSubTab = TrainingSubTab.PLAY_ENGINE,
                userColor = userColor,
                boardHistory = listOf(initial),
                sanHistory = emptyList(),
                moveHistory = emptyList(),
                initialFen = ChessBoard.STARTING_FEN,
                activeEndgameDrill = null,
                endgameOutcomeMessage = null,
                endgameSuccess = null,
                isEngineThinking = false,
                evaluation = EngineEvaluation(scoreCpWhite = 20),
                hintMove = null,
                termination = GameTermination.ONGOING,
                statusMessage = null
            )
        }
        if (userColor == PieceColor.BLACK) {
            triggerEngineReply()
        }
    }

    fun startEndgameDrill(drill: EndgameDrill) {
        engineJob?.cancel()
        val board = ChessBoard.fromFen(drill.fen) ?: return
        _uiState.update {
            it.copy(
                activeSubTab = TrainingSubTab.PLAY_ENGINE,
                userColor = board.sideToMove,
                engineElo = drill.recommendedElo,
                boardHistory = listOf(board),
                sanHistory = emptyList(),
                moveHistory = emptyList(),
                initialFen = drill.fen,
                activeEndgameDrill = drill,
                endgameOutcomeMessage = null,
                endgameSuccess = null,
                isEngineThinking = false,
                hintMove = null,
                termination = board.getTermination(),
                statusMessage = "تدريب النهاية: ${drill.titleArabic} — ${drill.targetDescription}"
            )
        }
        refreshEvaluation()
    }

    fun startFromCustomFen(fen: String, titleArabic: String = "موقف مخصص", elo: Int = 1200) {
        engineJob?.cancel()
        val board = ChessBoard.fromFen(fen) ?: return
        _uiState.update {
            it.copy(
                activeSubTab = TrainingSubTab.PLAY_ENGINE,
                userColor = board.sideToMove,
                engineElo = elo,
                boardHistory = listOf(board),
                sanHistory = emptyList(),
                moveHistory = emptyList(),
                initialFen = fen,
                activeEndgameDrill = null,
                endgameOutcomeMessage = null,
                endgameSuccess = null,
                isEngineThinking = false,
                hintMove = null,
                termination = board.getTermination(),
                statusMessage = "اللعب من الموقف: $titleArabic"
            )
        }
        refreshEvaluation()
    }

    fun playUserMove(move: ChessMove) {
        val state = _uiState.value
        if (state.isEngineThinking || state.termination != GameTermination.ONGOING) return
        val currentBoard = state.boardHistory.last()
        if (currentBoard.sideToMove != state.userColor) return

        val san = currentBoard.moveToSan(move)
        val nextBoard = currentBoard.applyMove(move)
        val term = nextBoard.getTermination()

        _uiState.update {
            it.copy(
                boardHistory = it.boardHistory + nextBoard,
                sanHistory = it.sanHistory + san,
                moveHistory = it.moveHistory + move,
                hintMove = null,
                termination = term
            )
        }

        if (term == GameTermination.ONGOING) {
            triggerEngineReply()
        } else {
            evaluateEndgameCompletion(term)
            refreshEvaluation()
        }
    }

    private fun triggerEngineReply() {
        engineJob?.cancel()
        engineJob = viewModelScope.launch {
            val state = _uiState.value
            val board = state.boardHistory.last()
            if (board.getTermination() != GameTermination.ONGOING) return@launch

            _uiState.update { it.copy(isEngineThinking = true) }
            val (replyMove, eval) = ChessEngine.pickEngineMoveForElo(board, state.engineElo)
            val san = board.moveToSan(replyMove)
            val nextBoard = board.applyMove(replyMove)
            val term = nextBoard.getTermination()

            _uiState.update {
                it.copy(
                    boardHistory = it.boardHistory + nextBoard,
                    sanHistory = it.sanHistory + san,
                    moveHistory = it.moveHistory + replyMove,
                    isEngineThinking = false,
                    evaluation = eval,
                    termination = term
                )
            }
            if (term != GameTermination.ONGOING) {
                evaluateEndgameCompletion(term)
            }
        }
    }

    private fun evaluateEndgameCompletion(term: GameTermination) {
        val state = _uiState.value
        val drill = state.activeEndgameDrill ?: return
        val userWon = (state.userColor == PieceColor.WHITE && term == GameTermination.CHECKMATE_WHITE) ||
            (state.userColor == PieceColor.BLACK && term == GameTermination.CHECKMATE_BLACK)
        val isDraw = term == GameTermination.STALEMATE ||
            term == GameTermination.INSUFFICIENT_MATERIAL ||
            term == GameTermination.FIFTY_MOVE_RULE ||
            term == GameTermination.THREEFOLD_REPETITION

        val success = when (drill.goalType) {
            EndgameGoal.CHECKMATE_OR_WIN_MATERIAL -> userWon
            EndgameGoal.HOLD_DRAW_OR_WIN -> userWon || isDraw
        }

        val msg = if (success) {
            "أحسنت! أتممت نهاية «${drill.titleArabic}» بنجاح وتم تسجيل الإنجاز."
        } else {
            "لم تكتمل النهاية بنجاح (${term.arabicDescription}). حاول مجددًا!"
        }
        _uiState.update {
            it.copy(
                endgameOutcomeMessage = msg,
                endgameSuccess = success
            )
        }
        viewModelScope.launch {
            repository.recordEndgameResult(
                endgameId = drill.id,
                titleArabic = drill.titleArabic,
                won = success,
                movesCount = (state.sanHistory.size + 1) / 2
            )
        }
    }

    fun takeback() {
        val state = _uiState.value
        if (state.isEngineThinking) return
        val popCount = when {
            state.boardHistory.size >= 3 && state.boardHistory.last().sideToMove == state.userColor -> 2
            state.boardHistory.size >= 2 -> 1
            else -> 0
        }
        if (popCount == 0) return

        val newBoards = state.boardHistory.dropLast(popCount)
        _uiState.update {
            it.copy(
                boardHistory = newBoards,
                sanHistory = it.sanHistory.dropLast(popCount),
                moveHistory = it.moveHistory.dropLast(popCount),
                hintMove = null,
                endgameOutcomeMessage = null,
                endgameSuccess = null,
                termination = newBoards.last().getTermination()
            )
        }
        refreshEvaluation()
    }

    fun requestHint() {
        val state = _uiState.value
        if (state.isEngineThinking || state.termination != GameTermination.ONGOING) return
        val board = state.boardHistory.last()
        viewModelScope.launch {
            val eval = ChessEngine.evaluatePosition(board, uiDepth = 15, timeLimitMs = 450L)
            _uiState.update { it.copy(hintMove = eval.bestMove, evaluation = eval) }
        }
    }

    private fun refreshEvaluation() {
        val board = _uiState.value.boardHistory.last()
        val qualifiesTb = repository.tablebaseService.qualifies(board)
        _uiState.update { it.copy(tablebaseQualifies = qualifiesTb, tablebaseResult = null, tablebaseSummary = null) }
        viewModelScope.launch {
            val eval = ChessEngine.evaluatePosition(board, uiDepth = 13, timeLimitMs = 280L)
            _uiState.update { it.copy(evaluation = eval) }
            if (qualifiesTb) {
                when (val tb = repository.probeTablebase(board.toFen())) {
                    is ApiResult.Success -> _uiState.update {
                        it.copy(tablebaseResult = tb.data, tablebaseSummary = tb.data.formattedSummaryArabic)
                    }
                    is ApiResult.Error -> _uiState.update {
                        it.copy(tablebaseSummary = tb.arabicMessage)
                    }
                }
            }
        }
    }

    fun saveCurrentGame() {
        val state = _uiState.value
        if (state.sanHistory.isEmpty()) {
            _uiState.update { it.copy(statusMessage = "العب بعض النقلات أولًا قبل الحفظ.") }
            return
        }
        val resultStr = when (state.termination) {
            GameTermination.CHECKMATE_WHITE -> "1-0"
            GameTermination.CHECKMATE_BLACK -> "0-1"
            GameTermination.STALEMATE,
            GameTermination.INSUFFICIENT_MATERIAL,
            GameTermination.FIFTY_MOVE_RULE,
            GameTermination.THREEFOLD_REPETITION -> "1/2-1/2"
            GameTermination.ONGOING -> "*"
        }
        val whiteName = if (state.userColor == PieceColor.WHITE) "أنت" else "المحرك (${state.engineElo})"
        val blackName = if (state.userColor == PieceColor.BLACK) "أنت" else "المحرك (${state.engineElo})"
        val pgn = PgnParser.exportPgn(whiteName, blackName, resultStr, state.sanHistory, state.initialFen)

        viewModelScope.launch {
            repository.saveAnalyzedGame(
                item = ImportedGameItem(
                    source = "ضد المحرك",
                    whiteName = whiteName,
                    blackName = blackName,
                    whiteElo = if (state.userColor == PieceColor.WHITE) "—" else "${state.engineElo}",
                    blackElo = if (state.userColor == PieceColor.BLACK) "—" else "${state.engineElo}",
                    result = resultStr,
                    timeControl = "تدريب",
                    eco = "",
                    openingName = state.activeEndgameDrill?.titleArabic ?: "مباراة ضد المحرك",
                    pgn = pgn,
                    dateLabel = "اليوم"
                ),
                analyzedMoves = emptyList()
            )
            _uiState.update { it.copy(statusMessage = "تم حفظ المباراة في السجل المحلي.") }
        }
    }

    // --- Structured Tactics Lesson Practice (3 puzzles per lesson) ---
    fun openLesson(lesson: TacticsLesson) {
        val firstPuzzle = currentLessonPuzzle(lesson, 0) ?: return
        val board = ChessBoard.fromFen(firstPuzzle.fen) ?: ChessBoard.initial()
        _uiState.update {
            it.copy(
                activeLesson = lesson,
                lessonPuzzleIndex = 0,
                lessonPuzzleBoard = board,
                lessonPuzzleStep = 0,
                lessonPuzzleSolved = false,
                lessonFeedback = "التمرين 1 من ${lesson.practicePuzzleIds.size}: ${firstPuzzle.titleArabic}"
            )
        }
    }

    fun closeLesson() {
        _uiState.update { it.copy(activeLesson = null) }
    }

    fun selectLessonPuzzle(index: Int) {
        val lesson = _uiState.value.activeLesson ?: return
        val puzzle = currentLessonPuzzle(lesson, index) ?: return
        val board = ChessBoard.fromFen(puzzle.fen) ?: ChessBoard.initial()
        _uiState.update {
            it.copy(
                lessonPuzzleIndex = index,
                lessonPuzzleBoard = board,
                lessonPuzzleStep = 0,
                lessonPuzzleSolved = false,
                lessonFeedback = "التمرين ${index + 1} من ${lesson.practicePuzzleIds.size}: ${puzzle.titleArabic}"
            )
        }
    }

    fun submitLessonPuzzleMove(move: ChessMove) {
        val state = _uiState.value
        val lesson = state.activeLesson ?: return
        if (state.lessonPuzzleSolved) return
        val puzzle = currentLessonPuzzle(lesson, state.lessonPuzzleIndex) ?: return
        val expected = puzzle.solutionUci.getOrNull(state.lessonPuzzleStep) ?: return

        if (move.toUci() == expected) {
            val nextBoard = state.lessonPuzzleBoard.applyMove(move)
            val nextStep = state.lessonPuzzleStep + 1
            if (nextStep >= puzzle.solutionUci.size) {
                _uiState.update {
                    it.copy(
                        lessonPuzzleBoard = nextBoard,
                        lessonPuzzleStep = nextStep,
                        lessonPuzzleSolved = true,
                        lessonFeedback = "ممتاز! أتممت التمرين بنجاح."
                    )
                }
                viewModelScope.launch {
                    repository.recordLessonPuzzleSolved(lesson, puzzle.id)
                }
            } else {
                _uiState.update {
                    it.copy(
                        lessonPuzzleBoard = nextBoard,
                        lessonPuzzleStep = nextStep,
                        lessonFeedback = "نقلة صحيحة! أكمل التركيبة..."
                    )
                }
                viewModelScope.launch {
                    delay(350L)
                    val curr = _uiState.value
                    val reply = puzzle.solutionUci.getOrNull(curr.lessonPuzzleStep) ?: return@launch
                    val applied = curr.lessonPuzzleBoard.applyUciMove(reply) ?: return@launch
                    val afterStep = curr.lessonPuzzleStep + 1
                    val done = afterStep >= puzzle.solutionUci.size
                    _uiState.update {
                        it.copy(
                            lessonPuzzleBoard = applied.first,
                            lessonPuzzleStep = afterStep,
                            lessonPuzzleSolved = done,
                            lessonFeedback = if (done) "رائع! أتممت التمرين." else "دورك لإتمام الضربة!"
                        )
                    }
                    if (done) {
                        repository.recordLessonPuzzleSolved(lesson, puzzle.id)
                    }
                }
            }
        } else {
            _uiState.update {
                it.copy(lessonFeedback = "حاول مجددًا! ${puzzle.hintArabic}")
            }
        }
    }

    fun currentLessonPuzzle(lesson: TacticsLesson, index: Int): TacticalPuzzle? {
        val id = lesson.practicePuzzleIds.getOrNull(index) ?: return null
        return BuiltInCurriculum.puzzles.firstOrNull { it.id == id }
    }
}
