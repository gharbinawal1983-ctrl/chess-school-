package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AiProvider
import com.example.data.local.BoardPalette
import com.example.data.local.ClockGameStatEntity
import com.example.data.local.CustomPositionEntity
import com.example.data.local.DailyGoalType
import com.example.data.local.FontScaleLevel
import com.example.data.local.GuessGameScoreEntity
import com.example.data.local.OpeningMasteryEntity
import com.example.data.local.PatternDrillStatEntity
import com.example.data.local.PieceStyle
import com.example.data.local.PuzzleAttemptEntity
import com.example.data.local.RepertoireEntity
import com.example.data.local.SavedGameEntity
import com.example.data.local.SpacedRepetitionItemEntity
import com.example.data.local.ThemeMode
import com.example.data.local.UserSettings
import com.example.data.repository.ChessRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    val repository: ChessRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = repository.settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val savedGames: StateFlow<List<SavedGameEntity>> = repository.observeSavedGames()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lastAnalyzedGame: StateFlow<SavedGameEntity?> = repository.observeLastAnalyzedGame()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val openingMastery: StateFlow<List<OpeningMasteryEntity>> = repository.observeOpeningMastery()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val puzzleAttempts: StateFlow<List<PuzzleAttemptEntity>> = repository.observePuzzleAttempts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklySolvedCount: StateFlow<Int> = repository.observeWeeklySolvedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalSolvedCount: StateFlow<Int> = repository.observeSolvedPuzzleCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val repertoires: StateFlow<List<RepertoireEntity>> = repository.observeRepertoires()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spacedRepetitionItems: StateFlow<List<SpacedRepetitionItemEntity>> = repository.observeSpacedRepetitionItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customPositions: StateFlow<List<CustomPositionEntity>> = repository.observeCustomPositions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val guessScores: StateFlow<List<GuessGameScoreEntity>> = repository.observeGuessGameScores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val patternStats: StateFlow<List<PatternDrillStatEntity>> = repository.observePatternDrillStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clockStats: StateFlow<List<ClockGameStatEntity>> = repository.observeClockGameStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repository.settingsRepository.setThemeMode(mode) }
    fun setEngineDepth(depth: Int) = viewModelScope.launch { repository.settingsRepository.setEngineDepth(depth) }
    fun setEngineElo(elo: Int) = viewModelScope.launch { repository.settingsRepository.setEngineElo(elo) }
    fun setShowCoordinates(show: Boolean) = viewModelScope.launch { repository.settingsRepository.setShowCoordinates(show) }
    fun setShowLegalMoveDots(show: Boolean) = viewModelScope.launch { repository.settingsRepository.setShowLegalMoveDots(show) }
    fun setHighlightLastMove(show: Boolean) = viewModelScope.launch { repository.settingsRepository.setHighlightLastMove(show) }
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { repository.settingsRepository.setSoundEnabled(enabled) }
    fun setBoardPalette(palette: BoardPalette) = viewModelScope.launch { repository.settingsRepository.setBoardPalette(palette) }
    fun setPieceStyle(style: PieceStyle) = viewModelScope.launch { repository.settingsRepository.setPieceStyle(style) }
    fun setHighContrastMode(enabled: Boolean) = viewModelScope.launch { repository.settingsRepository.setHighContrastMode(enabled) }
    fun setFontScaleLevel(level: FontScaleLevel) = viewModelScope.launch { repository.settingsRepository.setFontScaleLevel(level) }
    fun setTtsEnabled(enabled: Boolean) = viewModelScope.launch { repository.settingsRepository.setTtsEnabled(enabled) }
    fun setCloudEngineEnabled(enabled: Boolean) = viewModelScope.launch { repository.settingsRepository.setCloudEngineEnabled(enabled) }
    fun setExperimentalFeaturesEnabled(enabled: Boolean) = viewModelScope.launch { repository.settingsRepository.setExperimentalFeaturesEnabled(enabled) }
    fun setAiEnabled(enabled: Boolean) = viewModelScope.launch { repository.settingsRepository.setAiEnabled(enabled) }
    fun setAiProvider(provider: AiProvider) = viewModelScope.launch { repository.settingsRepository.setAiProvider(provider) }
    fun saveApiKey(key: String) = viewModelScope.launch { repository.settingsRepository.saveApiKey(key) }
    fun setDailyGoalType(goal: DailyGoalType) = viewModelScope.launch { repository.settingsRepository.setDailyGoalType(goal) }
    fun toggleDailyPlanTask(taskId: String) = viewModelScope.launch { repository.settingsRepository.toggleDailyPlanTask(taskId) }
    fun toggleTrapLearned(trapId: String) = viewModelScope.launch { repository.settingsRepository.markTrapLearned(trapId) }
    fun toggleFavoritePuzzle(puzzleId: String) = viewModelScope.launch { repository.settingsRepository.toggleFavoritePuzzle(puzzleId) }
    fun unlockAchievements(ids: Set<String>) = viewModelScope.launch { repository.settingsRepository.unlockAchievements(ids) }
    fun deleteSavedGame(id: Long) = viewModelScope.launch { repository.deleteSavedGame(id) }
    fun setAppLanguage(language: com.example.ui.theme.AppLanguage) = viewModelScope.launch { repository.settingsRepository.setAppLanguage(language) }
    fun setDigestTargets(botUrl: String, chatId: String, email: String) = viewModelScope.launch {
        repository.settingsRepository.setDigestTargets(botUrl, chatId, email)
    }
    fun toggleOfflinePinnedGame(gameId: Long) = viewModelScope.launch {
        repository.settingsRepository.toggleOfflinePinnedGame(gameId)
    }
}
