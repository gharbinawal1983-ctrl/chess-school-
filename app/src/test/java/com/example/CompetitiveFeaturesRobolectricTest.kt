package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.chess.MoveClassification
import com.example.data.local.AppDatabase
import com.example.data.local.SavedGameEntity
import com.example.data.local.SettingsRepository
import com.example.data.remote.ChessApiService
import com.example.data.repository.ChessRepository
import com.example.data.repository.CrossGameAnalyticsEngine
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CompetitiveFeaturesRobolectricTest {

    @Test
    fun crossGameAnalyticsEngine_unlocksPatternsAtFiveGamesAndExtractsPuzzles() {
        val analysisArray = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("ply", 1)
                    put("uci", "e2e4")
                    put("san", "e4")
                    put("cls", MoveClassification.BEST.name)
                    put("cpl", 0)
                    put("bestUci", "e2e4")
                    put("bestSan", "e4")
                }
            )
            put(
                JSONObject().apply {
                    put("ply", 2)
                    put("uci", "e7e5")
                    put("san", "e5")
                    put("cls", MoveClassification.GOOD.name)
                    put("cpl", 15)
                    put("bestUci", "e7e5")
                    put("bestSan", "e5")
                }
            )
            put(
                JSONObject().apply {
                    put("ply", 3)
                    put("uci", "d1h5")
                    put("san", "Qh5")
                    put("cls", MoveClassification.BLUNDER.name)
                    put("cpl", 285)
                    put("bestUci", "g1f3")
                    put("bestSan", "Nf3")
                }
            )
        }

        val fourGames = (1..4).map { idx ->
            SavedGameEntity(
                id = idx.toLong(),
                source = "PGN",
                whiteName = "أحمد",
                blackName = "سعيد",
                whiteElo = "1350",
                blackElo = "1380",
                result = "1-0",
                eco = "C20",
                openingName = "افتتاح بيدق الملك",
                pgn = "1. e4 e5 2. Qh5",
                dateLabel = "2026-12-01",
                analyzed = true,
                whiteAccuracy = 72,
                blackAccuracy = 76,
                analysisJson = analysisArray.toString()
            )
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getInstance(context)
        val repo = ChessRepository(db, ChessApiService(), SettingsRepository(context))

        val lockedDiag = CrossGameAnalyticsEngine.analyzeAcrossGames(fourGames, emptyList(), repo)
        assertFalse(lockedDiag.isPatternDetectionUnlocked)
        assertEquals(0, lockedDiag.detectedPatterns.size)

        val fiveGames = fourGames + fourGames.first().copy(id = 5L)
        val unlockedDiag = CrossGameAnalyticsEngine.analyzeAcrossGames(fiveGames, emptyList(), repo)
        assertTrue(unlockedDiag.isPatternDetectionUnlocked)
        assertTrue(unlockedDiag.detectedPatterns.isNotEmpty())
        assertTrue(unlockedDiag.openingErrorsTotal >= 5)

        val extracted = CrossGameAnalyticsEngine.extractPuzzlesFromUserGames(fiveGames, repo)
        assertTrue("Expected extracted puzzle from user blunder", extracted.isNotEmpty())
        assertEquals("g1f3", extracted.first().solutionUci.first())
    }
}
