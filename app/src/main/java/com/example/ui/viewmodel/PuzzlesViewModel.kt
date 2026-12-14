package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.Square
import com.example.data.remote.ApiResult
import com.example.data.repository.BuiltInCurriculum
import com.example.data.repository.ChessRepository
import com.example.data.repository.TacticalPuzzle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class PuzzleRatingRange(val arabicLabel: String) {
    ALL("كل التصنيفات"),
    UNDER_1200("أقل من 1200"),
    MID_1200_1500("1200 - 1500"),
    OVER_1500("فوق 1500");

    fun matches(rating: Int): Boolean = when (this) {
        ALL -> true
        UNDER_1200 -> rating < 1200
        MID_1200_1500 -> rating in 1200..1500
        OVER_1500 -> rating > 1500
    }
}

enum class PuzzlesTab(val arabicLabel: String) {
    SOLVE("حل الألغاز"),
    FAVORITES("المفضلة")
}

data class PuzzlesUiState(
    val allPuzzles: List<TacticalPuzzle> = BuiltInCurriculum.puzzles,
    val selectedTab: PuzzlesTab = PuzzlesTab.SOLVE,
    val selectedTheme: String = "الكل",
    val selectedDifficulty: String = "الكل",
    val selectedRatingRange: PuzzleRatingRange = PuzzleRatingRange.ALL,
    val activePuzzle: TacticalPuzzle = BuiltInCurriculum.puzzles.first(),
    val board: ChessBoard = ChessBoard.fromFen(BuiltInCurriculum.puzzles.first().fen) ?: ChessBoard.initial(),
    val stepIndex: Int = 0,
    val hintLevel: Int = 0, // 0=none, 1=text, 2=square highlight, 3=arrow
    val lastSolveHintsUsed: Int = 0,
    val solved: Boolean = false,
    val failedAttempt: Boolean = false,
    val streak: Int = 0,
    val score: Int = 0,
    val feedbackMessage: String? = null,
    val isFetchingDaily: Boolean = false,
    val dailyLoaded: Boolean = false
)

class PuzzlesViewModel(
    private val repository: ChessRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PuzzlesUiState())
    val uiState: StateFlow<PuzzlesUiState> = _uiState.asStateFlow()

    val themes = listOf("الكل", "شوكة", "ربط", "سيخ", "تضحية", "إزالة المدافع", "كش مزدوج", "تشتيت", "نهاية")
    val difficulties = listOf("الكل", "سهل", "متوسط", "صعب")

    init {
        fetchDailyPuzzleLazily()
    }

    fun deterministicDailyPuzzle(dateKey: String = todayDateKey()): TacticalPuzzle {
        val pool = BuiltInCurriculum.puzzles
        val idx = abs(dateKey.hashCode()) % pool.size
        val base = pool[idx]
        return base.copy(
            titleArabic = "تحدي اليوم ($dateKey): ${base.titleArabic}",
            isDaily = true
        )
    }

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun fetchDailyPuzzleLazily() {
        viewModelScope.launch {
            val fixedDaily = deterministicDailyPuzzle()
            _uiState.update {
                it.copy(
                    allPuzzles = listOf(fixedDaily) + BuiltInCurriculum.puzzles.filterNot { p -> p.id == fixedDaily.id },
                    isFetchingDaily = true
                )
            }
            when (val res = repository.fetchDailyPuzzle()) {
                is ApiResult.Success -> {
                    val data = res.data
                    val mappedThemes = mapLichessThemes(data.themes)
                    val lichessDaily = TacticalPuzzle(
                        id = "daily_${data.id}",
                        titleArabic = "تحدي Lichess اليومي",
                        themeArabic = mappedThemes,
                        difficultyArabic = when {
                            data.rating < 1300 -> "سهل"
                            data.rating < 1700 -> "متوسط"
                            else -> "صعب"
                        },
                        rating = data.rating,
                        fen = data.fen,
                        solutionUci = data.solutionUci,
                        hintArabic = "لغز تكتيكي يومي بتصنيف ${data.rating} — ركّز على التهديدات الإجبارية (كش، أكل، تهديد).",
                        isDaily = true
                    )
                    val updatedList = listOf(fixedDaily, lichessDaily) +
                        BuiltInCurriculum.puzzles.filterNot { p -> p.id == fixedDaily.id }
                    _uiState.update {
                        it.copy(
                            allPuzzles = updatedList,
                            isFetchingDaily = false,
                            dailyLoaded = true
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isFetchingDaily = false) }
                }
            }
        }
    }

    fun selectTab(tab: PuzzlesTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setThemeFilter(theme: String) {
        _uiState.update { it.copy(selectedTheme = theme) }
        selectFirstMatchingPuzzle()
    }

    fun setDifficultyFilter(difficulty: String) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
        selectFirstMatchingPuzzle()
    }

    fun setRatingRangeFilter(range: PuzzleRatingRange) {
        _uiState.update { it.copy(selectedRatingRange = range) }
        selectFirstMatchingPuzzle()
    }

    private fun selectFirstMatchingPuzzle() {
        val filtered = getFilteredPuzzles()
        if (filtered.isNotEmpty() && filtered.none { it.id == _uiState.value.activePuzzle.id }) {
            loadPuzzle(filtered.first())
        }
    }

    fun getFilteredPuzzles(): List<TacticalPuzzle> {
        val s = _uiState.value
        return s.allPuzzles.filter { p ->
            val themeMatch = s.selectedTheme == "الكل" || p.themeArabic == s.selectedTheme
            val diffMatch = s.selectedDifficulty == "الكل" || p.difficultyArabic == s.selectedDifficulty
            val ratingMatch = s.selectedRatingRange.matches(p.rating)
            themeMatch && diffMatch && ratingMatch
        }
    }

    fun loadPuzzleById(id: String) {
        val match = _uiState.value.allPuzzles.firstOrNull { it.id == id } ?: return
        loadPuzzle(match)
        _uiState.update { it.copy(selectedTab = PuzzlesTab.SOLVE) }
    }

    fun loadDailyPuzzle() {
        val daily = _uiState.value.allPuzzles.firstOrNull { it.isDaily } ?: deterministicDailyPuzzle()
        loadPuzzle(daily)
        _uiState.update { it.copy(selectedTab = PuzzlesTab.SOLVE) }
    }

    fun loadPuzzle(puzzle: TacticalPuzzle) {
        val b = ChessBoard.fromFen(puzzle.fen) ?: ChessBoard.initial()
        _uiState.update {
            it.copy(
                activePuzzle = puzzle,
                board = b,
                stepIndex = 0,
                hintLevel = 0,
                lastSolveHintsUsed = 0,
                solved = false,
                failedAttempt = false,
                feedbackMessage = "دورك للعب! جد أفضل نقلة."
            )
        }
    }

    fun nextPuzzle() {
        val filtered = getFilteredPuzzles().ifEmpty { _uiState.value.allPuzzles }
        val idx = filtered.indexOfFirst { it.id == _uiState.value.activePuzzle.id }
        val next = filtered[(idx + 1) % filtered.size]
        loadPuzzle(next)
    }

    fun requestGradedHint() {
        val state = _uiState.value
        if (state.solved) return
        val nextLevel = (state.hintLevel + 1).coerceAtMost(3)
        val msg = when (nextLevel) {
            1 -> "المستوى 1 (تلميح نصي): ${state.activePuzzle.hintArabic}"
            2 -> "المستوى 2 (تحديد القطعة): تم تمييز مربع القطعة المطلوب تحريكها."
            else -> "المستوى 3 (النقلة الأولى): تم إظهار سهم النقلة الصحيحة على الرقعة."
        }
        _uiState.update { it.copy(hintLevel = nextLevel, feedbackMessage = msg) }
    }

    fun submitMove(move: ChessMove) {
        val state = _uiState.value
        if (state.solved) return
        val expectedUci = state.activePuzzle.solutionUci.getOrNull(state.stepIndex) ?: return

        if (move.toUci() == expectedUci) {
            val nextBoard = state.board.applyMove(move)
            val nextStep = state.stepIndex + 1
            if (nextStep >= state.activePuzzle.solutionUci.size) {
                val hintsUsed = state.hintLevel
                val gained = (20 - hintsUsed * 5).coerceAtLeast(5)
                _uiState.update {
                    it.copy(
                        board = nextBoard,
                        stepIndex = nextStep,
                        solved = true,
                        streak = it.streak + 1,
                        score = it.score + gained,
                        lastSolveHintsUsed = hintsUsed,
                        hintLevel = 0,
                        feedbackMessage = "ممتاز! حللت اللغز بنجاح (+$gained نقطة)."
                    )
                }
                viewModelScope.launch {
                    repository.recordPuzzleAttempt(
                        puzzleId = state.activePuzzle.id,
                        theme = state.activePuzzle.themeArabic,
                        rating = state.activePuzzle.rating,
                        solved = true,
                        hintsUsed = hintsUsed
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        board = nextBoard,
                        stepIndex = nextStep,
                        hintLevel = 0,
                        feedbackMessage = "نقلة صحيحة! أكمل التركيبة..."
                    )
                }
                viewModelScope.launch {
                    delay(380L)
                    val curr = _uiState.value
                    val replyUci = curr.activePuzzle.solutionUci.getOrNull(curr.stepIndex) ?: return@launch
                    val applied = curr.board.applyUciMove(replyUci) ?: return@launch
                    val afterReplyStep = curr.stepIndex + 1
                    val done = afterReplyStep >= curr.activePuzzle.solutionUci.size
                    _uiState.update {
                        it.copy(
                            board = applied.first,
                            stepIndex = afterReplyStep,
                            solved = done,
                            feedbackMessage = if (done) "رائع! اكتمل الحل." else "الآن دورك لإتمام الضربة!"
                        )
                    }
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    failedAttempt = true,
                    streak = 0,
                    feedbackMessage = "ليست النقلة الأدق — أعد المحاولة أو اطلب تلميحًا."
                )
            }
        }
    }

    fun expectedSourceSquare(): Square? {
        val state = _uiState.value
        if (state.hintLevel < 2 || state.solved) return null
        val uci = state.activePuzzle.solutionUci.getOrNull(state.stepIndex) ?: return null
        return Square.fromAlgebraic(uci.take(2))
    }

    fun expectedTargetSquare(): Square? {
        val state = _uiState.value
        if (state.hintLevel < 3 || state.solved) return null
        val uci = state.activePuzzle.solutionUci.getOrNull(state.stepIndex) ?: return null
        return Square.fromAlgebraic(uci.substring(2, 4))
    }

    fun buildResultShareText(dailyStreak: Int): String {
        val s = _uiState.value
        val p = s.activePuzzle
        val challengeLabel = if (p.isDaily) "تحدي اليوم في مدرسة الشطرنج" else "لغز تكتيكي في مدرسة الشطرنج"
        val hintSummary = if (s.lastSolveHintsUsed == 0) "بدون تلميحات" else "${s.lastSolveHintsUsed}/3 تلميحات"
        return "$challengeLabel ♟️\nاللغز: ${p.titleArabic} (${p.rating} إيلو)\nالنتيجة: تم الحل بنجاح ($hintSummary)\nالسلسلة الحالية: ${maxOf(s.streak, dailyStreak)} | النقاط: ${s.score}"
    }

    private fun mapLichessThemes(themes: List<String>): String {
        return when {
            "fork" in themes -> "شوكة"
            "pin" in themes -> "ربط"
            "skewer" in themes -> "سيخ"
            "sacrifice" in themes -> "تضحية"
            "deflection" in themes || "attraction" in themes -> "تشتيت"
            "doubleCheck" in themes || "discoveredAttack" in themes -> "كش مزدوج"
            "endgame" in themes || "mateIn1" in themes || "mateIn2" in themes -> "نهاية"
            else -> "تكتيك"
        }
    }
}
