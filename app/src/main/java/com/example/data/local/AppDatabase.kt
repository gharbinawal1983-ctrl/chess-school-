package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SavedGameEntity::class,
        OpeningMasteryEntity::class,
        PuzzleAttemptEntity::class,
        GameReviewEntity::class,
        EndgameProgressEntity::class,
        TacticsLessonProgressEntity::class,
        VisionProgressEntity::class,
        RepertoireEntity::class,
        SpacedRepetitionItemEntity::class,
        CustomPositionEntity::class,
        GuessGameScoreEntity::class,
        PatternDrillStatEntity::class,
        ClockGameStatEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedGameDao(): SavedGameDao
    abstract fun openingMasteryDao(): OpeningMasteryDao
    abstract fun puzzleAttemptDao(): PuzzleAttemptDao
    abstract fun gameReviewDao(): GameReviewDao
    abstract fun endgameProgressDao(): EndgameProgressDao
    abstract fun tacticsLessonProgressDao(): TacticsLessonProgressDao
    abstract fun visionProgressDao(): VisionProgressDao
    abstract fun repertoireDao(): RepertoireDao
    abstract fun spacedRepetitionDao(): SpacedRepetitionDao
    abstract fun customPositionDao(): CustomPositionDao
    abstract fun guessGameScoreDao(): GuessGameScoreDao
    abstract fun patternDrillStatDao(): PatternDrillStatDao
    abstract fun clockGameStatDao(): ClockGameStatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chess_school_db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

/**
 * Centralized local storage registry (equivalent to HiveSetup.init()) registering
 * every Room table/DAO and DataStore settings instance in one place.
 */
object StorageRegistry {
    lateinit var database: AppDatabase
        private set
    lateinit var settings: SettingsRepository
        private set

    fun init(context: Context) {
        val appCtx = context.applicationContext
        database = AppDatabase.getInstance(appCtx)
        settings = SettingsRepository(appCtx)
    }
}
