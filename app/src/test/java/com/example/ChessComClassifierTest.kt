package com.example

import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.EngineEvaluation
import com.example.chess.EnginePvLine
import com.example.chess.MoveClassification
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessComClassifierTest {

    @Test
    fun classifyMoveChessCom_detectsAll10Categories() {
        val start = ChessBoard.initial()
        val e2e4 = start.generateLegalMoves().first { it.toUci() == "e2e4" }
        val afterE4 = start.applyMove(e2e4)

        // 1. BOOK
        val bookDetails = ChessEngine.classifyMoveChessCom(
            ply = 1,
            fenBefore = start.toFen(),
            boardBefore = start,
            boardAfter = afterE4,
            move = e2e4,
            prevEval = EngineEvaluation(scoreCpWhite = 25, bestMove = e2e4),
            nextEval = EngineEvaluation(scoreCpWhite = 25)
        )
        assertEquals(MoveClassification.BOOK, bookDetails.classification)

        // 2. BRILLIANT (tactical sacrifice retaining winning advantage: queen captures pawn defended by e7 pawn)
        val sacBoard = ChessBoard.fromFen("4k3/4p3/3p4/8/8/8/3Q4/4K3 w - - 0 1")!!
        val sacMove = sacBoard.generateLegalMoves().first { it.toUci() == "d2d6" }
        val afterSac = sacBoard.applyMove(sacMove)
        val brilliantDetails = ChessEngine.classifyMoveChessCom(
            ply = 21,
            fenBefore = sacBoard.toFen(),
            boardBefore = sacBoard,
            boardAfter = afterSac,
            move = sacMove,
            prevEval = EngineEvaluation(
                scoreCpWhite = 340,
                bestMove = sacMove,
                topLines = listOf(
                    EnginePvLine(1, 340, firstMoveSan = "Qxd6", firstMoveUci = "d2d6", lineSan = listOf("Qxd6")),
                    EnginePvLine(2, 180, firstMoveSan = "Qe2", firstMoveUci = "d2e2", lineSan = listOf("Qe2"))
                )
            ),
            nextEval = EngineEvaluation(scoreCpWhite = 340)
        )
        assertTrue(brilliantDetails.isSacrifice)
        assertEquals(MoveClassification.BRILLIANT, brilliantDetails.classification)

        // 3. GREAT (only move: second-best line drops >= 150cp, non-sacrifice)
        val quietBoard = ChessBoard.fromFen("4k3/8/8/8/8/4Q3/4P3/4K3 w - - 0 1")!!
        val onlyMove = quietBoard.generateLegalMoves().first { it.toUci() == "e3e4" }
        val afterOnly = quietBoard.applyMove(onlyMove)
        val greatDetails = ChessEngine.classifyMoveChessCom(
            ply = 30,
            fenBefore = quietBoard.toFen(),
            boardBefore = quietBoard,
            boardAfter = afterOnly,
            move = onlyMove,
            prevEval = EngineEvaluation(
                scoreCpWhite = 210,
                bestMove = onlyMove,
                topLines = listOf(
                    EnginePvLine(1, 210, firstMoveSan = "Qe4", firstMoveUci = "e3e4", lineSan = listOf("Qe4")),
                    EnginePvLine(2, 20, firstMoveSan = "Qd3", firstMoveUci = "e3d3", lineSan = listOf("Qd3"))
                )
            ),
            nextEval = EngineEvaluation(scoreCpWhite = 210)
        )
        assertTrue(greatDetails.isOnlyMove)
        assertEquals(MoveClassification.GREAT, greatDetails.classification)

        // 4. BEST
        val bestAlt = quietBoard.generateLegalMoves().first { it.toUci() == "e3d3" }
        val bestDetails = ChessEngine.classifyMoveChessCom(
            ply = 30,
            fenBefore = quietBoard.toFen(),
            boardBefore = quietBoard,
            boardAfter = quietBoard.applyMove(bestAlt),
            move = bestAlt,
            prevEval = EngineEvaluation(
                scoreCpWhite = 120,
                bestMove = bestAlt,
                topLines = listOf(
                    EnginePvLine(1, 120, firstMoveSan = "Qd3", firstMoveUci = "e3d3", lineSan = listOf("Qd3")),
                    EnginePvLine(2, 100, firstMoveSan = "Qe4", firstMoveUci = "e3e4", lineSan = listOf("Qe4"))
                )
            ),
            nextEval = EngineEvaluation(scoreCpWhite = 120)
        )
        assertEquals(MoveClassification.BEST, bestDetails.classification)

        // 5. EXCELLENT (cpl = 20)
        val altMove = quietBoard.generateLegalMoves().first { it.toUci() == "e3f3" }
        val excDetails = ChessEngine.classifyMoveChessCom(
            ply = 30,
            fenBefore = quietBoard.toFen(),
            boardBefore = quietBoard,
            boardAfter = quietBoard.applyMove(altMove),
            move = altMove,
            prevEval = EngineEvaluation(scoreCpWhite = 120, bestMove = bestAlt),
            nextEval = EngineEvaluation(scoreCpWhite = 100)
        )
        assertEquals(MoveClassification.EXCELLENT, excDetails.classification)

        // 6. GOOD (cpl = 45)
        val goodDetails = ChessEngine.classifyMoveChessCom(
            ply = 30,
            fenBefore = quietBoard.toFen(),
            boardBefore = quietBoard,
            boardAfter = quietBoard.applyMove(altMove),
            move = altMove,
            prevEval = EngineEvaluation(scoreCpWhite = 120, bestMove = bestAlt),
            nextEval = EngineEvaluation(scoreCpWhite = 75)
        )
        assertEquals(MoveClassification.GOOD, goodDetails.classification)

        // 7. INACCURACY (cpl = 90)
        val inaccDetails = ChessEngine.classifyMoveChessCom(
            ply = 30,
            fenBefore = quietBoard.toFen(),
            boardBefore = quietBoard,
            boardAfter = quietBoard.applyMove(altMove),
            move = altMove,
            prevEval = EngineEvaluation(scoreCpWhite = 120, bestMove = bestAlt),
            nextEval = EngineEvaluation(scoreCpWhite = 30)
        )
        assertEquals(MoveClassification.INACCURACY, inaccDetails.classification)

        // 8. MISTAKE (cpl = 180)
        val mistakeDetails = ChessEngine.classifyMoveChessCom(
            ply = 30,
            fenBefore = quietBoard.toFen(),
            boardBefore = quietBoard,
            boardAfter = quietBoard.applyMove(altMove),
            move = altMove,
            prevEval = EngineEvaluation(scoreCpWhite = 120, bestMove = bestAlt),
            nextEval = EngineEvaluation(scoreCpWhite = -60)
        )
        assertEquals(MoveClassification.MISTAKE, mistakeDetails.classification)

        // 9. MISSED_WIN (had decisive advantage/mate >= 320, settled into balanced range)
        val missedWinDetails = ChessEngine.classifyMoveChessCom(
            ply = 30,
            fenBefore = quietBoard.toFen(),
            boardBefore = quietBoard,
            boardAfter = quietBoard.applyMove(altMove),
            move = altMove,
            prevEval = EngineEvaluation(scoreCpWhite = 420, bestMove = bestAlt),
            nextEval = EngineEvaluation(scoreCpWhite = 20)
        )
        assertEquals(MoveClassification.MISSED_WIN, missedWinDetails.classification)

        // 10. BLUNDER (cpl > 240 into losing position)
        val blunderDetails = ChessEngine.classifyMoveChessCom(
            ply = 30,
            fenBefore = quietBoard.toFen(),
            boardBefore = quietBoard,
            boardAfter = quietBoard.applyMove(altMove),
            move = altMove,
            prevEval = EngineEvaluation(scoreCpWhite = 120, bestMove = bestAlt),
            nextEval = EngineEvaluation(scoreCpWhite = -250)
        )
        assertEquals(MoveClassification.BLUNDER, blunderDetails.classification)
    }

    @Test
    fun analyzeGame_populatesMultiPv2FieldsAndBadges() = runTest {
        val board0 = ChessBoard.initial()
        val m1 = board0.generateLegalMoves().first { it.toUci() == "e2e4" }
        val b1 = board0.applyMove(m1)
        val m2 = b1.generateLegalMoves().first { it.toUci() == "e7e5" }
        val b2 = b1.applyMove(m2)
        val m3 = b2.generateLegalMoves().first { it.toUci() == "g1f3" }

        val progress = ChessEngine.analyzeGame(
            initialBoard = board0,
            moves = listOf(m1 to "e4", m2 to "e5", m3 to "Nf3"),
            uiDepth = 12
        ).last()
        assertTrue(progress.isFinished)
        val analyzed = progress.analyzedMoves
        assertEquals(3, analyzed.size)
        assertTrue(analyzed.all { it.secondBestEvalCp != null })
        assertEquals(MoveClassification.BOOK, analyzed.first().classification)
        assertTrue(MoveClassification.entries.all { it.badgeSymbol.isNotBlank() && it.arabicLabel.isNotBlank() })
    }
}
