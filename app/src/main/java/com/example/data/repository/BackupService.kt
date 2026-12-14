package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.ClockGameStatEntity
import com.example.data.local.CustomPositionEntity
import com.example.data.local.EndgameProgressEntity
import com.example.data.local.GameReviewEntity
import com.example.data.local.GuessGameScoreEntity
import com.example.data.local.OpeningMasteryEntity
import com.example.data.local.PatternDrillStatEntity
import com.example.data.local.PuzzleAttemptEntity
import com.example.data.local.RepertoireEntity
import com.example.data.local.SavedGameEntity
import com.example.data.local.SpacedRepetitionItemEntity
import com.example.data.local.TacticsLessonProgressEntity
import com.example.data.local.VisionProgressEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * SuperMemo SM-2 algorithm for scheduling puzzle & mistake reviews.
 */
object Sm2Scheduler {
    private const val DAY_MS = 24L * 60 * 60 * 1000

    fun nextReview(
        current: SpacedRepetitionItemEntity,
        quality: Int, // 0..5 (>=3 means recalled)
        nowMs: Long = System.currentTimeMillis()
    ): SpacedRepetitionItemEntity {
        val q = quality.coerceIn(0, 5)
        val newReps: Int
        val newInterval: Int
        if (q < 3) {
            newReps = 0
            newInterval = 1
        } else {
            newReps = current.repetitions + 1
            newInterval = when (newReps) {
                1 -> 1
                2 -> 6
                else -> (current.intervalDays * current.easeFactor).roundToInt().coerceAtLeast(1)
            }
        }
        val delta = 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)
        val newEf = (current.easeFactor + delta).coerceAtLeast(1.3)
        return current.copy(
            repetitions = newReps,
            intervalDays = newInterval,
            easeFactor = newEf,
            nextReviewEpochMs = nowMs + newInterval * DAY_MS,
            lastQuality = q
        )
    }
}

class BackupService(private val db: AppDatabase) {

    suspend fun exportAllToJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("version", 3)
        root.put("exportedAt", System.currentTimeMillis())

        val gamesArr = JSONArray()
        db.savedGameDao().getAllOnce().forEach { g ->
            gamesArr.put(JSONObject().apply {
                put("source", g.source)
                put("whiteName", g.whiteName)
                put("blackName", g.blackName)
                put("whiteElo", g.whiteElo)
                put("blackElo", g.blackElo)
                put("result", g.result)
                put("eco", g.eco)
                put("openingName", g.openingName)
                put("pgn", g.pgn)
                put("dateLabel", g.dateLabel)
                put("analyzed", g.analyzed)
                put("whiteAccuracy", g.whiteAccuracy)
                put("blackAccuracy", g.blackAccuracy)
                put("analysisJson", g.analysisJson)
            })
        }
        root.put("saved_games", gamesArr)

        val openingsArr = JSONArray()
        db.openingMasteryDao().getAllOnce().forEach { o ->
            openingsArr.put(JSONObject().apply {
                put("openingId", o.openingId)
                put("eco", o.eco)
                put("arabicName", o.arabicName)
                put("attempts", o.attempts)
                put("perfectRuns", o.perfectRuns)
                put("masteryPercent", o.masteryPercent)
            })
        }
        root.put("opening_mastery", openingsArr)

        val repArr = JSONArray()
        db.repertoireDao().getAllOnce().forEach { r ->
            repArr.put(JSONObject().apply {
                put("nameArabic", r.nameArabic)
                put("sideWhite", r.sideWhite)
                put("linesJson", r.linesJson)
                put("version", r.version)
            })
        }
        root.put("repertoires", repArr)

        val srArr = JSONArray()
        db.spacedRepetitionDao().getAllOnce().forEach { s ->
            srArr.put(JSONObject().apply {
                put("itemKey", s.itemKey)
                put("itemType", s.itemType)
                put("titleArabic", s.titleArabic)
                put("fen", s.fen)
                put("solutionUciCsv", s.solutionUciCsv)
                put("hintArabic", s.hintArabic)
                put("repetitions", s.repetitions)
                put("intervalDays", s.intervalDays)
                put("easeFactor", s.easeFactor)
                put("nextReviewEpochMs", s.nextReviewEpochMs)
            })
        }
        root.put("spaced_repetition", srArr)

        val customArr = JSONArray()
        db.customPositionDao().getAllOnce().forEach { c ->
            customArr.put(JSONObject().apply {
                put("titleArabic", c.titleArabic)
                put("fen", c.fen)
                put("notesArabic", c.notesArabic)
            })
        }
        root.put("custom_positions", customArr)

        val reviewsArr = JSONArray()
        db.gameReviewDao().getAllOnce().forEach { rv ->
            reviewsArr.put(JSONObject().apply {
                put("matchTitle", rv.matchTitle)
                put("whiteAccuracy", rv.whiteAccuracy)
                put("blackAccuracy", rv.blackAccuracy)
                put("openingErrors", rv.openingErrors)
                put("middlegameErrors", rv.middlegameErrors)
                put("endgameErrors", rv.endgameErrors)
                put("blundersCount", rv.blundersCount)
                put("mistakesCount", rv.mistakesCount)
                put("inaccuraciesCount", rv.inaccuraciesCount)
                put("recurringPatternArabic", rv.recurringPatternArabic)
                put("strengthsArabic", rv.strengthsArabic)
                put("weaknessesArabic", rv.weaknessesArabic)
                put("pgn", rv.pgn)
            })
        }
        root.put("game_reviews", reviewsArr)

        root.toString(2)
    }

    suspend fun importFromJson(jsonText: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(jsonText)
            var restoredCount = 0

            db.savedGameDao().clearAll()
            db.openingMasteryDao().clearAll()
            db.repertoireDao().clearAll()
            db.spacedRepetitionDao().clearAll()
            db.customPositionDao().clearAll()
            db.gameReviewDao().clearAll()

            root.optJSONArray("saved_games")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.savedGameDao().insertGame(
                        SavedGameEntity(
                            source = o.optString("source", "نسخة احتياطية"),
                            whiteName = o.optString("whiteName", "الأبيض"),
                            blackName = o.optString("blackName", "الأسود"),
                            whiteElo = o.optString("whiteElo", "?"),
                            blackElo = o.optString("blackElo", "?"),
                            result = o.optString("result", "*"),
                            eco = o.optString("eco", ""),
                            openingName = o.optString("openingName", ""),
                            pgn = o.optString("pgn", ""),
                            dateLabel = o.optString("dateLabel", ""),
                            analyzed = o.optBoolean("analyzed", false),
                            whiteAccuracy = o.optInt("whiteAccuracy", 0),
                            blackAccuracy = o.optInt("blackAccuracy", 0),
                            analysisJson = o.optString("analysisJson", "")
                        )
                    )
                    restoredCount++
                }
            }

            root.optJSONArray("opening_mastery")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.openingMasteryDao().upsertMastery(
                        OpeningMasteryEntity(
                            openingId = o.getString("openingId"),
                            eco = o.optString("eco", ""),
                            arabicName = o.optString("arabicName", ""),
                            attempts = o.optInt("attempts", 0),
                            perfectRuns = o.optInt("perfectRuns", 0),
                            masteryPercent = o.optInt("masteryPercent", 0)
                        )
                    )
                    restoredCount++
                }
            }

            root.optJSONArray("repertoires")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.repertoireDao().upsert(
                        RepertoireEntity(
                            nameArabic = o.getString("nameArabic"),
                            sideWhite = o.optBoolean("sideWhite", true),
                            linesJson = o.optString("linesJson", "[]"),
                            version = o.optInt("version", 1)
                        )
                    )
                    restoredCount++
                }
            }

            root.optJSONArray("spaced_repetition")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.spacedRepetitionDao().upsert(
                        SpacedRepetitionItemEntity(
                            itemKey = o.getString("itemKey"),
                            itemType = o.optString("itemType", "PUZZLE"),
                            titleArabic = o.optString("titleArabic", ""),
                            fen = o.getString("fen"),
                            solutionUciCsv = o.optString("solutionUciCsv", ""),
                            hintArabic = o.optString("hintArabic", ""),
                            repetitions = o.optInt("repetitions", 0),
                            intervalDays = o.optInt("intervalDays", 1),
                            easeFactor = o.optDouble("easeFactor", 2.5),
                            nextReviewEpochMs = o.optLong("nextReviewEpochMs", System.currentTimeMillis())
                        )
                    )
                    restoredCount++
                }
            }

            root.optJSONArray("custom_positions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.customPositionDao().insert(
                        CustomPositionEntity(
                            titleArabic = o.getString("titleArabic"),
                            fen = o.getString("fen"),
                            notesArabic = o.optString("notesArabic", "")
                        )
                    )
                    restoredCount++
                }
            }

            root.optJSONArray("game_reviews")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.gameReviewDao().insertReview(
                        GameReviewEntity(
                            matchTitle = o.optString("matchTitle", "مباراة"),
                            whiteAccuracy = o.optInt("whiteAccuracy", 75),
                            blackAccuracy = o.optInt("blackAccuracy", 75),
                            openingErrors = o.optInt("openingErrors", 0),
                            middlegameErrors = o.optInt("middlegameErrors", 0),
                            endgameErrors = o.optInt("endgameErrors", 0),
                            blundersCount = o.optInt("blundersCount", 0),
                            mistakesCount = o.optInt("mistakesCount", 0),
                            inaccuraciesCount = o.optInt("inaccuraciesCount", 0),
                            recurringPatternArabic = o.optString("recurringPatternArabic", ""),
                            strengthsArabic = o.optString("strengthsArabic", ""),
                            weaknessesArabic = o.optString("weaknessesArabic", ""),
                            pgn = o.optString("pgn", "")
                        )
                    )
                    restoredCount++
                }
            }
            restoredCount
        }
    }
}
