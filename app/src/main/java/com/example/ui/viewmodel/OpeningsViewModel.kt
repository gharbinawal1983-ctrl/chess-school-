package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.PieceColor
import com.example.data.local.OpeningMasteryEntity
import com.example.data.remote.ApiResult
import com.example.data.remote.ExplorerMoveStat
import com.example.data.remote.OpeningExplorerResult
import com.example.data.repository.BuiltInCurriculum
import com.example.data.repository.ChessRepository
import com.example.data.repository.OpeningCategory
import com.example.data.repository.TrainingOpening
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class OpeningsTabMode(val arabicLabel: String) {
    EXPLORER("مستكشف الافتتاحيات"),
    TRAINER("مدرب الحفظ")
}

data class OpeningsUiState(
    val mode: OpeningsTabMode = OpeningsTabMode.EXPLORER,
    // Explorer
    val mastersMode: Boolean = true,
    val explorerHistory: List<Pair<ChessBoard, String>> = listOf(ChessBoard.initial() to "وضعية البداية"),
    val explorerResult: OpeningExplorerResult? = null,
    val isLoadingExplorer: Boolean = false,
    val explorerError: String? = null,
    val explorerLastMove: ChessMove? = null,
    // Trainer
    val selectedOpening: TrainingOpening? = null,
    val trainerBoard: ChessBoard = ChessBoard.initial(),
    val trainerStepIndex: Int = 0,
    val trainerFeedback: String? = null,
    val trainerIsError: Boolean = false,
    val trainerMistakeCount: Int = 0,
    val trainerShowHintArrow: Boolean = false,
    val trainerCompleted: Boolean = false,
    val trainerLastMove: ChessMove? = null,
    val selectedCategory: OpeningCategory = OpeningCategory.ALL,
    val searchQuery: String = ""
)

class OpeningsViewModel(
    private val repository: ChessRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OpeningsUiState())
    val uiState: StateFlow<OpeningsUiState> = _uiState.asStateFlow()

    val masteryList: StateFlow<List<OpeningMasteryEntity>> = repository.observeOpeningMastery()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadExplorerForCurrent()
    }

    fun setMode(mode: OpeningsTabMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun setMastersMode(masters: Boolean) {
        _uiState.update { it.copy(mastersMode = masters) }
        loadExplorerForCurrent()
    }

    fun playExplorerMove(move: ChessMove) {
        val currentBoard = _uiState.value.explorerHistory.last().first
        val san = currentBoard.moveToSan(move)
        val next = currentBoard.applyMove(move)
        _uiState.update {
            it.copy(
                explorerHistory = it.explorerHistory + (next to san),
                explorerLastMove = move
            )
        }
        loadExplorerForCurrent()
    }

    fun playExplorerStatMove(stat: ExplorerMoveStat) {
        val currentBoard = _uiState.value.explorerHistory.last().first
        val applied = currentBoard.applyUciMove(stat.uci) ?: return
        _uiState.update {
            it.copy(
                explorerHistory = it.explorerHistory + (applied.first to stat.san),
                explorerLastMove = applied.second
            )
        }
        loadExplorerForCurrent()
    }

    fun explorerStepBack() {
        val hist = _uiState.value.explorerHistory
        if (hist.size <= 1) return
        _uiState.update {
            it.copy(
                explorerHistory = hist.dropLast(1),
                explorerLastMove = null
            )
        }
        loadExplorerForCurrent()
    }

    fun explorerReset() {
        _uiState.update {
            it.copy(
                explorerHistory = listOf(ChessBoard.initial() to "وضعية البداية"),
                explorerLastMove = null
            )
        }
        loadExplorerForCurrent()
    }

    fun retryExplorer() = loadExplorerForCurrent()

    private fun loadExplorerForCurrent() {
        val state = _uiState.value
        val fen = state.explorerHistory.last().first.toFen()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingExplorer = true, explorerError = null) }
            when (val res = repository.fetchExplorer(fen, state.mastersMode)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoadingExplorer = false, explorerResult = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingExplorer = false, explorerError = res.arabicMessage)
                }
            }
        }
    }

    // --- Opening Trainer ---
    fun startOpeningDrill(opening: TrainingOpening) {
        _uiState.update {
            it.copy(
                mode = OpeningsTabMode.TRAINER,
                selectedOpening = opening,
                trainerBoard = ChessBoard.initial(),
                trainerStepIndex = 0,
                trainerFeedback = "ابدأ بلعب الخط الأول في ${opening.arabicName}.",
                trainerIsError = false,
                trainerMistakeCount = 0,
                trainerShowHintArrow = false,
                trainerCompleted = false,
                trainerLastMove = null
            )
        }
        maybeAutoPlayOpponentStep()
    }

    fun exitOpeningDrill() {
        _uiState.update { it.copy(selectedOpening = null) }
    }

    fun showTrainerHint() {
        _uiState.update { it.copy(trainerShowHintArrow = true) }
    }

    fun submitTrainerMove(move: ChessMove) {
        val state = _uiState.value
        val opening = state.selectedOpening ?: return
        if (state.trainerCompleted) return
        val step = opening.steps.getOrNull(state.trainerStepIndex) ?: return

        val expectedTurnColor = if (opening.userSideWhite) PieceColor.WHITE else PieceColor.BLACK
        if (state.trainerBoard.sideToMove != expectedTurnColor) return

        if (move.toUci() == step.expectedUci) {
            val nextBoard = state.trainerBoard.applyMove(move)
            val nextIdx = state.trainerStepIndex + 1
            val done = nextIdx >= opening.steps.size
            _uiState.update {
                it.copy(
                    trainerBoard = nextBoard,
                    trainerStepIndex = nextIdx,
                    trainerFeedback = "أحسنت! (${step.san}): ${step.arabicExplanation}",
                    trainerIsError = false,
                    trainerShowHintArrow = false,
                    trainerCompleted = done,
                    trainerLastMove = move
                )
            }
            if (done) {
                viewModelScope.launch {
                    repository.recordOpeningPractice(opening, state.trainerMistakeCount == 0)
                }
            } else {
                maybeAutoPlayOpponentStep()
            }
        } else {
            _uiState.update {
                it.copy(
                    trainerMistakeCount = it.trainerMistakeCount + 1,
                    trainerFeedback = "نقلة غير صحيحة لهذا الخط! تلميح: جرّب (${step.san}) — ${step.arabicExplanation}",
                    trainerIsError = true,
                    trainerShowHintArrow = true
                )
            }
        }
    }

    private fun maybeAutoPlayOpponentStep() {
        val state = _uiState.value
        val opening = state.selectedOpening ?: return
        if (state.trainerCompleted) return
        val userColor = if (opening.userSideWhite) PieceColor.WHITE else PieceColor.BLACK
        if (state.trainerBoard.sideToMove == userColor) return

        val step = opening.steps.getOrNull(state.trainerStepIndex) ?: run {
            _uiState.update { it.copy(trainerCompleted = true) }
            return
        }

        viewModelScope.launch {
            delay(380L)
            val curr = _uiState.value
            val applied = curr.trainerBoard.applyUciMove(step.expectedUci) ?: return@launch
            val nextIdx = curr.trainerStepIndex + 1
            val done = nextIdx >= opening.steps.size
            _uiState.update {
                it.copy(
                    trainerBoard = applied.first,
                    trainerStepIndex = nextIdx,
                    trainerFeedback = "لعب الخصم (${step.san}): ${step.arabicExplanation}",
                    trainerIsError = false,
                    trainerCompleted = done,
                    trainerLastMove = applied.second
                )
            }
            if (done) {
                repository.recordOpeningPractice(opening, _uiState.value.trainerMistakeCount == 0)
            }
        }
    }

    fun setOpeningCategory(category: OpeningCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun setOpeningSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun getAllOpenings(): List<TrainingOpening> = BuiltInCurriculum.openings

    fun getFilteredOpenings(
        category: OpeningCategory = _uiState.value.selectedCategory,
        query: String = _uiState.value.searchQuery
    ): List<TrainingOpening> {
        val q = query.trim().lowercase()
        return BuiltInCurriculum.openings.filter { op ->
            val catMatch = when (category) {
                OpeningCategory.ALL -> true
                OpeningCategory.GAMBITS -> op.isGambit || op.category == OpeningCategory.GAMBITS
                else -> op.category == category
            }
            val queryMatch = q.isEmpty() ||
                op.arabicName.lowercase().contains(q) ||
                op.englishName.lowercase().contains(q) ||
                op.eco.lowercase().contains(q) ||
                op.description.lowercase().contains(q)
            catMatch && queryMatch
        }
    }
}
