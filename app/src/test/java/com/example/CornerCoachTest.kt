package com.example

import com.example.chess.AnalyzedMove
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.CoachCommentGenerator
import com.example.chess.CoachPersona
import com.example.chess.EngineEvaluation
import com.example.chess.MoveClassification
import com.example.chess.Square
import com.example.ui.theme.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CornerCoachTest {

    private fun sampleAnalyzedMove(
        cls: MoveClassification,
        san: String = "Nxf7",
        bestSan: String? = "Be2",
        isSacrifice: Boolean = cls == MoveClassification.BRILLIANT,
        isOnlyMove: Boolean = cls == MoveClassification.GREAT
    ): AnalyzedMove {
        return AnalyzedMove(
            ply = 15,
            move = ChessMove(Square.fromAlgebraic("g5")!!, Square.fromAlgebraic("f7")!!, isCapture = true),
            san = san,
            fenBefore = ChessBoard.STARTING_FEN,
            fenAfter = ChessBoard.STARTING_FEN,
            evalBeforeCp = 120,
            evalAfterCp = if (cls == MoveClassification.BLUNDER) -340 else 280,
            centipawnLoss = if (cls == MoveClassification.BLUNDER) 460 else 0,
            bestMoveUci = "f1e2",
            bestMoveSan = bestSan,
            classification = cls,
            isSacrifice = isSacrifice,
            isOnlyMove = isOnlyMove
        )
    }

    @Test
    fun allFourPersonasProduceDistinctLocalizedComments() {
        val analyzed = sampleAnalyzedMove(MoveClassification.BRILLIANT)
        val eval = EngineEvaluation(scoreCpWhite = 280, bestMoveSan = "Be2")

        for (lang in listOf(AppLanguage.AR, AppLanguage.EN, AppLanguage.FR)) {
            val comments = CoachPersona.entries.map { persona ->
                CoachCommentGenerator.buildInstantComment(
                    persona = persona,
                    analyzed = analyzed,
                    eval = eval,
                    fen = ChessBoard.STARTING_FEN,
                    san = analyzed.san,
                    ply = 15,
                    lang = lang
                )
            }
            assertEquals("Expected 4 unique persona comments in $lang", 4, comments.toSet().size)
            comments.forEach { text ->
                assertTrue("Comment must mention move SAN", text.contains(analyzed.san))
            }
        }
    }

    @Test
    fun classificationsIncludeBestMoveAlternativeWhenMistakeOrBlunder() {
        val blunder = sampleAnalyzedMove(MoveClassification.BLUNDER, san = "Qh5", bestSan = "Nf3")
        val eval = EngineEvaluation(scoreCpWhite = -340, bestMoveSan = "Nf3")

        CoachPersona.entries.forEach { persona ->
            val ar = CoachCommentGenerator.buildInstantComment(
                persona = persona,
                analyzed = blunder,
                eval = eval,
                fen = ChessBoard.STARTING_FEN,
                san = "Qh5",
                ply = 15,
                lang = AppLanguage.AR
            )
            assertTrue("Should mention Qh5 for ${persona.id}", ar.contains("Qh5"))
            assertTrue("Should suggest Nf3 alternative for ${persona.id}", ar.contains("Nf3"))
        }
    }

    @Test
    fun startingPositionAndPreAnalysisFallbackWorkOffline() {
        val eval = EngineEvaluation(scoreCpWhite = 25, bestMoveSan = "e4")

        val startComment = CoachCommentGenerator.buildInstantComment(
            persona = CoachPersona.OLD_MASTER,
            analyzed = null,
            eval = eval,
            fen = ChessBoard.STARTING_FEN,
            san = null,
            ply = 0,
            lang = AppLanguage.AR
        )
        val preAnalysisComment = CoachCommentGenerator.buildInstantComment(
            persona = CoachPersona.HIKARU,
            analyzed = null,
            eval = eval,
            fen = ChessBoard.STARTING_FEN,
            san = "e4",
            ply = 1,
            lang = AppLanguage.AR
        )

        assertTrue(startComment.contains("e4"))
        assertTrue(preAnalysisComment.contains("e4"))
        assertNotEquals(startComment, preAnalysisComment)
    }
}
