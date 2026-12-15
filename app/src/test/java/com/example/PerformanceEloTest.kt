package com.example

import com.example.chess.AnalyzedMove
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.MoveClassification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PerformanceEloTest {

    private fun sampleMove(ply: Int, cpl: Int, cls: MoveClassification): AnalyzedMove {
        val board = ChessBoard.initial()
        val move = board.generateLegalMoves().first { it.toUci() == "e2e4" }
        val next = board.applyMove(move)
        return AnalyzedMove(
            ply = ply,
            move = move,
            san = "e4",
            fenBefore = board.toFen(),
            fenAfter = next.toFen(),
            evalBeforeCp = 25,
            evalAfterCp = 25,
            centipawnLoss = cpl,
            bestMoveUci = "e2e4",
            bestMoveSan = "e4",
            classification = cls
        )
    }

    @Test
    fun estimatePerformanceElo_distinguishesMasterFromBlunderPlay() {
        val moves = mutableListOf<AnalyzedMove>()
        for (i in 0 until 8) {
            moves += sampleMove(ply = i * 2 + 1, cpl = if (i == 3) 0 else 1, cls = if (i == 3) MoveClassification.BRILLIANT else MoveClassification.BEST)
            moves += sampleMove(ply = i * 2 + 2, cpl = 180, cls = MoveClassification.BLUNDER)
        }

        val report = ChessEngine.estimatePerformanceElo(
            moves = moves,
            whiteHeaderElo = "2100",
            blackHeaderElo = "2200",
            result = "1-0"
        )

        assertFalse(report.isProvisional)
        assertTrue("Expected White master-level Elo >= 2300, got ${report.white.estimatedElo}", report.white.estimatedElo >= 2300)
        assertTrue("Expected Black low Elo <= 1050, got ${report.black.estimatedElo}", report.black.estimatedElo <= 1050)
        assertTrue(report.white.estimatedElo > report.black.estimatedElo + 1200)
    }

    @Test
    fun estimatePerformanceElo_marksShortGamesProvisionalAndHandlesEmpty() {
        val empty = ChessEngine.estimatePerformanceElo(emptyList())
        assertEquals(1200, empty.white.estimatedElo)
        assertTrue(empty.isProvisional)

        val shortGame = listOf(
            sampleMove(1, 5, MoveClassification.BOOK),
            sampleMove(2, 12, MoveClassification.EXCELLENT)
        )
        val report = ChessEngine.estimatePerformanceElo(shortGame)
        assertTrue(report.isProvisional)
        assertTrue(report.white.estimatedElo in 400..2850)
        assertTrue(report.black.estimatedElo in 400..2850)
    }

    @Test
    fun estimatePerformanceFromReview_respectsPgnHeadersAndAccuracy() {
        val pgn = """
            [White "A"]
            [Black "B"]
            [WhiteElo "1800"]
            [BlackElo "1850"]
            [Result "1-0"]

            1. e4 e5 1-0
        """.trimIndent()
        val (wElo, bElo) = ChessEngine.estimatePerformanceFromReview(
            whiteAccuracy = 88,
            blackAccuracy = 42,
            blundersCount = 2,
            mistakesCount = 3,
            pgn = pgn
        )
        assertTrue("White high accuracy + win should rate well > Black, got $wElo vs $bElo", wElo > bElo + 700)
        assertTrue(wElo in 1800..2500)
        assertTrue(bElo in 500..1500)
    }
}
