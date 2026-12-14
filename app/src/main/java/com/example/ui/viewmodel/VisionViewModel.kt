package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.GameTermination
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.local.VisionProgressEntity
import com.example.data.repository.BuiltInCurriculum
import com.example.data.repository.ChessRepository
import com.example.data.repository.TacticalPuzzle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class VisionMode(val arabicTitle: String, val subtitle: String) {
    BLINDFOLD("إخفاء القطع تدريجيًا", "تختفي أنواع القطع تدريجيًا بعد كل نقلة تلعبها"),
    SQUARE_TRACKING("تتبع المربعات", "انقر على المربع المطلوب بأسرع دقة بدون إحداثيات"),
    VISUAL_MEMORY("ذاكرة بصرية", "احفظ الموقف التكتيكي خلال ثوانٍ ثم أعد تنفيذ النقلة الصحيحة")
}

data class VisionUiState(
    val activeMode: VisionMode = VisionMode.BLINDFOLD,
    // Mode 1: Progressive Blindfold
    val blindfoldBoard: ChessBoard = ChessBoard.initial(),
    val blindfoldMovesPlayed: Int = 0,
    val hiddenPieceTypes: Set<PieceType> = emptySet(),
    val blindfoldPeek: Boolean = false,
    val blindfoldLastMove: ChessMove? = null,
    val blindfoldScore: Int = 0,
    val blindfoldThinking: Boolean = false,
    val blindfoldFeedback: String = "العب نقلاتك؛ بعد كل نقلة ستختفي مجموعة جديدة من القطع!",
    // Mode 2: Square Tracking
    val targetSquare: Square = Square.fromAlgebraic("e4")!!,
    val trackingFlipped: Boolean = false,
    val trackingScore: Int = 0,
    val trackingAttempts: Int = 0,
    val trackingHighlight: Square? = null,
    val trackingFeedback: String = "انقر على المربع المشار إليه أعلاه.",
    // Mode 3: Visual Memory
    val memoryPuzzle: TacticalPuzzle = BuiltInCurriculum.puzzles.first(),
    val memoryBoard: ChessBoard = ChessBoard.fromFen(BuiltInCurriculum.puzzles.first().fen) ?: ChessBoard.initial(),
    val memorySecondsLeft: Int = 4,
    val memoryPiecesHidden: Boolean = false,
    val memorySolved: Boolean = false,
    val memoryScore: Int = 0,
    val memoryFeedback: String = "تأمّل الموقف واحفظ مواقع القطع قبل الاختفاء!"
)

class VisionViewModel(
    private val repository: ChessRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VisionUiState())
    val uiState: StateFlow<VisionUiState> = _uiState.asStateFlow()

    val visionProgress: StateFlow<List<VisionProgressEntity>> = repository.observeVisionProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var memoryTimerJob: Job? = null
    private var memoryPuzzleIdx = 0

    fun selectMode(mode: VisionMode) {
        _uiState.update { it.copy(activeMode = mode) }
        if (mode == VisionMode.VISUAL_MEMORY && !_uiState.value.memoryPiecesHidden && _uiState.value.memorySecondsLeft == 4) {
            startMemoryRound(resetIndex = false)
        }
    }

    // --- Mode 1: Progressive Blindfold ---
    fun resetBlindfold() {
        _uiState.update {
            it.copy(
                blindfoldBoard = ChessBoard.initial(),
                blindfoldMovesPlayed = 0,
                hiddenPieceTypes = emptySet(),
                blindfoldPeek = false,
                blindfoldLastMove = null,
                blindfoldThinking = false,
                blindfoldFeedback = "ابدأ اللعب؛ ستختفي البيادق ثم الأحصنة والفيلة ثم بقية القطع!"
            )
        }
    }

    fun toggleBlindfoldPeek() {
        _uiState.update { it.copy(blindfoldPeek = !it.blindfoldPeek) }
    }

    fun playBlindfoldMove(move: ChessMove) {
        val state = _uiState.value
        if (state.blindfoldThinking || state.blindfoldBoard.getTermination() != GameTermination.ONGOING) return
        val nextBoard = state.blindfoldBoard.applyMove(move)
        val movesCount = state.blindfoldMovesPlayed + 1
        val nextHidden = hiddenSetForMoveCount(movesCount)
        val newScore = state.blindfoldScore + (5 + nextHidden.size * 3)

        _uiState.update {
            it.copy(
                blindfoldBoard = nextBoard,
                blindfoldMovesPlayed = movesCount,
                hiddenPieceTypes = nextHidden,
                blindfoldPeek = false,
                blindfoldLastMove = move,
                blindfoldScore = newScore,
                blindfoldThinking = nextBoard.getTermination() == GameTermination.ONGOING,
                blindfoldFeedback = "المخفي الآن: ${hiddenLabelArabic(nextHidden)}"
            )
        }
        viewModelScope.launch {
            repository.recordVisionSession("BLINDFOLD", newScore)
        }

        if (nextBoard.getTermination() == GameTermination.ONGOING) {
            viewModelScope.launch {
                val (reply, _) = ChessEngine.pickEngineMoveForElo(nextBoard, 1050)
                val afterReply = nextBoard.applyMove(reply)
                _uiState.update {
                    it.copy(
                        blindfoldBoard = afterReply,
                        blindfoldLastMove = reply,
                        blindfoldThinking = false
                    )
                }
            }
        }
    }

    private fun hiddenSetForMoveCount(moves: Int): Set<PieceType> = when {
        moves <= 0 -> emptySet()
        moves == 1 -> setOf(PieceType.PAWN)
        moves == 2 -> setOf(PieceType.PAWN, PieceType.KNIGHT)
        moves == 3 -> setOf(PieceType.PAWN, PieceType.KNIGHT, PieceType.BISHOP)
        moves == 4 -> setOf(PieceType.PAWN, PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK)
        else -> PieceType.entries.toSet()
    }

    private fun hiddenLabelArabic(set: Set<PieceType>): String {
        if (set.isEmpty()) return "لا شيء"
        if (set.size == PieceType.entries.size) return "جميع القطع (عمى شطرنجي كامل!)"
        return set.joinToString("، ") { it.arabicName }
    }

    // --- Mode 2: Square Tracking ---
    fun toggleTrackingOrientation() {
        _uiState.update { it.copy(trackingFlipped = !it.trackingFlipped) }
    }

    fun onSquareTapped(square: Square) {
        val state = _uiState.value
        val correct = square == state.targetSquare
        val nextScore = if (correct) state.trackingScore + 10 else (state.trackingScore - 2).coerceAtLeast(0)
        val nextAttempts = state.trackingAttempts + 1
        val nextTarget = Square(Random.nextInt(64))

        _uiState.update {
            it.copy(
                trackingScore = nextScore,
                trackingAttempts = nextAttempts,
                trackingHighlight = square,
                targetSquare = nextTarget,
                trackingFeedback = if (correct) {
                    "إصابة دقيقة! المربع التالي: ${nextTarget.toAlgebraic()}"
                } else {
                    "نقرت على ${square.toAlgebraic()} والمطلوب كان ${state.targetSquare.toAlgebraic()}."
                }
            )
        }
        viewModelScope.launch {
            repository.recordVisionSession("SQUARE_TRACKING", nextScore)
        }
    }

    // --- Mode 3: Visual Memory ---
    fun startMemoryRound(resetIndex: Boolean = false) {
        memoryTimerJob?.cancel()
        if (!resetIndex) {
            memoryPuzzleIdx = (memoryPuzzleIdx + 1) % BuiltInCurriculum.puzzles.size
        }
        val puzzle = BuiltInCurriculum.puzzles[memoryPuzzleIdx]
        val board = ChessBoard.fromFen(puzzle.fen) ?: ChessBoard.initial()
        _uiState.update {
            it.copy(
                memoryPuzzle = puzzle,
                memoryBoard = board,
                memorySecondsLeft = 4,
                memoryPiecesHidden = false,
                memorySolved = false,
                memoryFeedback = "احفظ الوضعية! ستختفي القطع خلال 4 ثوانٍ..."
            )
        }
        memoryTimerJob = viewModelScope.launch {
            for (sec in 3 downTo 0) {
                delay(1000L)
                _uiState.update {
                    it.copy(
                        memorySecondsLeft = sec,
                        memoryPiecesHidden = sec == 0,
                        memoryFeedback = if (sec == 0) {
                            "اختفت القطع! أعد تنفيذ النقلة الأولى الصحيحة للغز."
                        } else {
                            "احفظ الوضعية! ستختفي القطع خلال $sec ثوانٍ..."
                        }
                    )
                }
            }
        }
    }

    fun submitMemoryMove(move: ChessMove) {
        val state = _uiState.value
        if (state.memorySolved) return
        val expected = state.memoryPuzzle.solutionUci.firstOrNull() ?: return
        if (move.toUci() == expected) {
            val nextBoard = state.memoryBoard.applyMove(move)
            val newScore = state.memoryScore + 25
            _uiState.update {
                it.copy(
                    memoryBoard = nextBoard,
                    memoryPiecesHidden = false,
                    memorySolved = true,
                    memoryScore = newScore,
                    memoryFeedback = "ذاكرة بصرية مذهلة! نفّذت النقلة الصحيحة (+25 نقطة)."
                )
            }
            viewModelScope.launch {
                repository.recordVisionSession("VISUAL_MEMORY", newScore)
            }
        } else {
            _uiState.update {
                it.copy(memoryFeedback = "ليست النقلة المطلوبة! (${state.memoryPuzzle.hintArabic})")
            }
        }
    }
}
