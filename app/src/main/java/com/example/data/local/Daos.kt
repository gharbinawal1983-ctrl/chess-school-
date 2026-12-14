package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedGameDao {
    @Query("SELECT * FROM saved_games ORDER BY createdAt DESC")
    fun observeAllGames(): Flow<List<SavedGameEntity>>

    @Query("SELECT * FROM saved_games ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<SavedGameEntity>

    @Query("SELECT * FROM saved_games WHERE analyzed = 1 ORDER BY createdAt DESC LIMIT 1")
    fun observeLastAnalyzedGame(): Flow<SavedGameEntity?>

    @Query("SELECT * FROM saved_games WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SavedGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: SavedGameEntity): Long

    @Query("DELETE FROM saved_games WHERE id = :id")
    suspend fun deleteGame(id: Long)

    @Query("DELETE FROM saved_games")
    suspend fun clearAll()
}

@Dao
interface OpeningMasteryDao {
    @Query("SELECT * FROM opening_mastery ORDER BY lastPracticedAt DESC")
    fun observeAllMastery(): Flow<List<OpeningMasteryEntity>>

    @Query("SELECT * FROM opening_mastery")
    suspend fun getAllOnce(): List<OpeningMasteryEntity>

    @Query("SELECT * FROM opening_mastery WHERE openingId = :id LIMIT 1")
    suspend fun getById(id: String): OpeningMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMastery(entry: OpeningMasteryEntity)

    @Query("DELETE FROM opening_mastery")
    suspend fun clearAll()
}

@Dao
interface PuzzleAttemptDao {
    @Query("SELECT * FROM puzzle_attempts ORDER BY timestamp DESC")
    fun observeAllAttempts(): Flow<List<PuzzleAttemptEntity>>

    @Query("SELECT * FROM puzzle_attempts")
    suspend fun getAllOnce(): List<PuzzleAttemptEntity>

    @Query("SELECT COUNT(*) FROM puzzle_attempts WHERE solved = 1")
    fun observeSolvedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM puzzle_attempts WHERE solved = 1 AND timestamp >= :sinceMillis")
    fun observeWeeklySolvedCount(sinceMillis: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: PuzzleAttemptEntity)

    @Query("DELETE FROM puzzle_attempts")
    suspend fun clearAll()
}

@Dao
interface GameReviewDao {
    @Query("SELECT * FROM game_reviews ORDER BY createdAt DESC")
    fun observeAllReviews(): Flow<List<GameReviewEntity>>

    @Query("SELECT * FROM game_reviews")
    suspend fun getAllOnce(): List<GameReviewEntity>

    @Query("SELECT * FROM game_reviews ORDER BY createdAt DESC LIMIT 5")
    fun observeRecentFiveReviews(): Flow<List<GameReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: GameReviewEntity): Long

    @Query("DELETE FROM game_reviews WHERE id = :id")
    suspend fun deleteReview(id: Long)

    @Query("DELETE FROM game_reviews")
    suspend fun clearAll()
}

@Dao
interface EndgameProgressDao {
    @Query("SELECT * FROM endgame_progress")
    fun observeAllProgress(): Flow<List<EndgameProgressEntity>>

    @Query("SELECT * FROM endgame_progress")
    suspend fun getAllOnce(): List<EndgameProgressEntity>

    @Query("SELECT * FROM endgame_progress WHERE endgameId = :id LIMIT 1")
    suspend fun getById(id: String): EndgameProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: EndgameProgressEntity)

    @Query("DELETE FROM endgame_progress")
    suspend fun clearAll()
}

@Dao
interface TacticsLessonProgressDao {
    @Query("SELECT * FROM tactics_lesson_progress")
    fun observeAllProgress(): Flow<List<TacticsLessonProgressEntity>>

    @Query("SELECT * FROM tactics_lesson_progress")
    suspend fun getAllOnce(): List<TacticsLessonProgressEntity>

    @Query("SELECT * FROM tactics_lesson_progress WHERE lessonId = :id LIMIT 1")
    suspend fun getById(id: String): TacticsLessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: TacticsLessonProgressEntity)

    @Query("DELETE FROM tactics_lesson_progress")
    suspend fun clearAll()
}

@Dao
interface VisionProgressDao {
    @Query("SELECT * FROM vision_progress")
    fun observeAllProgress(): Flow<List<VisionProgressEntity>>

    @Query("SELECT * FROM vision_progress")
    suspend fun getAllOnce(): List<VisionProgressEntity>

    @Query("SELECT * FROM vision_progress WHERE modeId = :modeId LIMIT 1")
    suspend fun getById(modeId: String): VisionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: VisionProgressEntity)

    @Query("DELETE FROM vision_progress")
    suspend fun clearAll()
}

// --- Phase 3 + 4 DAOs ---

@Dao
interface RepertoireDao {
    @Query("SELECT * FROM repertoires ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<RepertoireEntity>>

    @Query("SELECT * FROM repertoires")
    suspend fun getAllOnce(): List<RepertoireEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RepertoireEntity): Long

    @Query("DELETE FROM repertoires WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM repertoires")
    suspend fun clearAll()
}

@Dao
interface SpacedRepetitionDao {
    @Query("SELECT * FROM spaced_repetition_items ORDER BY nextReviewEpochMs ASC")
    fun observeAll(): Flow<List<SpacedRepetitionItemEntity>>

    @Query("SELECT * FROM spaced_repetition_items")
    suspend fun getAllOnce(): List<SpacedRepetitionItemEntity>

    @Query("SELECT * FROM spaced_repetition_items WHERE itemKey = :key LIMIT 1")
    suspend fun getByKey(key: String): SpacedRepetitionItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SpacedRepetitionItemEntity)

    @Query("DELETE FROM spaced_repetition_items WHERE itemKey = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM spaced_repetition_items")
    suspend fun clearAll()
}

@Dao
interface CustomPositionDao {
    @Query("SELECT * FROM custom_positions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CustomPositionEntity>>

    @Query("SELECT * FROM custom_positions")
    suspend fun getAllOnce(): List<CustomPositionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CustomPositionEntity): Long

    @Query("DELETE FROM custom_positions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM custom_positions")
    suspend fun clearAll()
}

@Dao
interface GuessGameScoreDao {
    @Query("SELECT * FROM guess_game_scores ORDER BY playedAt DESC")
    fun observeAll(): Flow<List<GuessGameScoreEntity>>

    @Query("SELECT * FROM guess_game_scores")
    suspend fun getAllOnce(): List<GuessGameScoreEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: GuessGameScoreEntity)

    @Query("DELETE FROM guess_game_scores")
    suspend fun clearAll()
}

@Dao
interface PatternDrillStatDao {
    @Query("SELECT * FROM pattern_drill_stats ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<PatternDrillStatEntity>>

    @Query("SELECT * FROM pattern_drill_stats")
    suspend fun getAllOnce(): List<PatternDrillStatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PatternDrillStatEntity)

    @Query("DELETE FROM pattern_drill_stats")
    suspend fun clearAll()
}

@Dao
interface ClockGameStatDao {
    @Query("SELECT * FROM clock_game_stats ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ClockGameStatEntity>>

    @Query("SELECT * FROM clock_game_stats")
    suspend fun getAllOnce(): List<ClockGameStatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ClockGameStatEntity)

    @Query("DELETE FROM clock_game_stats")
    suspend fun clearAll()
}
