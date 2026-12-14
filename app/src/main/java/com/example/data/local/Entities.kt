package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_games")
data class SavedGameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: String,
    val whiteName: String,
    val blackName: String,
    val whiteElo: String,
    val blackElo: String,
    val result: String,
    val eco: String,
    val openingName: String,
    val pgn: String,
    val dateLabel: String,
    val analyzed: Boolean = false,
    val whiteAccuracy: Int = 0,
    val blackAccuracy: Int = 0,
    val analysisJson: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "opening_mastery")
data class OpeningMasteryEntity(
    @PrimaryKey val openingId: String,
    val eco: String,
    val arabicName: String,
    val attempts: Int = 0,
    val perfectRuns: Int = 0,
    val masteryPercent: Int = 0,
    val lastPracticedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "puzzle_attempts")
data class PuzzleAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val puzzleId: String,
    val theme: String,
    val rating: Int,
    val solved: Boolean,
    val hintsUsed: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_reviews")
data class GameReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchTitle: String,
    val whiteAccuracy: Int,
    val blackAccuracy: Int,
    val openingErrors: Int,
    val middlegameErrors: Int,
    val endgameErrors: Int,
    val blundersCount: Int,
    val mistakesCount: Int,
    val inaccuraciesCount: Int,
    val recurringPatternArabic: String,
    val strengthsArabic: String,
    val weaknessesArabic: String,
    val pgn: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "endgame_progress")
data class EndgameProgressEntity(
    @PrimaryKey val endgameId: String,
    val titleArabic: String,
    val completed: Boolean = false,
    val attempts: Int = 0,
    val bestMovesCount: Int = 0,
    val lastPlayedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tactics_lesson_progress")
data class TacticsLessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val titleArabic: String,
    val solvedPuzzleIdsCsv: String = "",
    val completed: Boolean = false,
    val lastPracticedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vision_progress")
data class VisionProgressEntity(
    @PrimaryKey val modeId: String,
    val highScore: Int = 0,
    val totalSessions: Int = 0,
    val lastScore: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

// --- Phase 3 + 4 Entities ---

@Entity(tableName = "repertoires")
data class RepertoireEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameArabic: String,
    val sideWhite: Boolean,
    val linesJson: String, // JSON array of UCI line strings
    val version: Int = 1,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "spaced_repetition_items")
data class SpacedRepetitionItemEntity(
    @PrimaryKey val itemKey: String,
    val itemType: String, // "PUZZLE" or "MISTAKE"
    val titleArabic: String,
    val fen: String,
    val solutionUciCsv: String,
    val hintArabic: String,
    val repetitions: Int = 0,
    val intervalDays: Int = 1,
    val easeFactor: Double = 2.5,
    val nextReviewEpochMs: Long = System.currentTimeMillis(),
    val lastQuality: Int = 0
)

@Entity(tableName = "custom_positions")
data class CustomPositionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleArabic: String,
    val fen: String,
    val notesArabic: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "guess_game_scores")
data class GuessGameScoreEntity(
    @PrimaryKey val gameId: String,
    val titleArabic: String,
    val accuracyPercent: Int,
    val movesCorrect: Int,
    val movesTotal: Int,
    val playedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pattern_drill_stats")
data class PatternDrillStatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patternTypeArabic: String,
    val correct: Boolean,
    val reactionTimeMs: Long,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "clock_game_stats")
data class ClockGameStatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timeControlLabel: String,
    val avgMoveSeconds: Double,
    val longestThinkSeconds: Double,
    val resultArabic: String,
    val timestamp: Long = System.currentTimeMillis()
)
