package com.example

import com.example.chess.AnalyzedMove
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.GameTermination
import com.example.chess.MoveClassification
import com.example.chess.PgnParser
import com.example.data.remote.AiExplanationService
import com.example.data.repository.BuiltInCurriculum
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessCoreTest {

    @Test
    fun allBuiltInPuzzles_haveLegalSolutions() {
        for (puzzle in BuiltInCurriculum.puzzles) {
            var board = ChessBoard.fromFen(puzzle.fen)
            assertNotNull("Invalid FEN in puzzle ${puzzle.id}", board)
            for ((idx, uci) in puzzle.solutionUci.withIndex()) {
                val applied = board!!.applyUciMove(uci)
                assertNotNull("Illegal move $uci at step $idx in puzzle ${puzzle.id}", applied)
                board = applied!!.first
            }
        }
    }

    @Test
    fun allBuiltInOpenings_haveLegalSteps() {
        val openings = BuiltInCurriculum.openings
        assertTrue("Expected comprehensive openings & gambits catalog (>= 45)", openings.size >= 45)
        assertTrue("Expected gambits in catalog", openings.count { it.isGambit } >= 15)
        assertEquals("Duplicate opening IDs found", openings.size, openings.map { it.id }.toSet().size)
        for (opening in openings) {
            var board = ChessBoard.initial()
            for ((idx, step) in opening.steps.withIndex()) {
                val applied = board.applyUciMove(step.expectedUci)
                assertNotNull("Illegal move ${step.expectedUci} at step $idx in ${opening.id}", applied)
                val computedSan = board.moveToSan(applied!!.second)
                assertEquals("SAN mismatch at step $idx in ${opening.id}", step.san, computedSan)
                board = applied.first
            }
        }
    }

    @Test
    fun pgnParser_parsesRealGameWithCastlingAndComments() {
        val pgn = """
            [Event "Test"]
            [White "Ahmad"]
            [Black "Omar"]
            [Result "1-0"]

            1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5 4. O-O {good castle} Nf6 5. d3 d6 1-0
        """.trimIndent()
        val parsed = PgnParser.parse(pgn)
        assertNotNull(parsed)
        assertEquals("Ahmad", parsed!!.white)
        assertEquals(10, parsed.moves.size)
        assertEquals("O-O", parsed.moves[6].second)
    }

    @Test
    fun engine_findsMateInOne() = runTest {
        val board = ChessBoard.fromFen("6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1")!!
        val eval = ChessEngine.evaluatePosition(board, uiDepth = 14, timeLimitMs = 500L)
        assertEquals("d1d8", eval.bestMove?.toUci())
        val after = board.applyMove(eval.bestMove!!)
        assertEquals(GameTermination.CHECKMATE_WHITE, after.getTermination())
        assertTrue(eval.isMate)
    }

    @Test
    fun all12EndgameDrills_haveValidFensAndLegalMoves() {
        assertEquals(12, BuiltInCurriculum.endgameDrills.size)
        for (drill in BuiltInCurriculum.endgameDrills) {
            val board = ChessBoard.fromFen(drill.fen)
            assertNotNull("Invalid FEN in endgame ${drill.id}", board)
            assertTrue("No legal moves in ${drill.id}", board!!.generateLegalMoves().isNotEmpty())
        }
    }

    @Test
    fun all5TacticsLessons_have3ValidPracticePuzzles() {
        assertEquals(5, BuiltInCurriculum.tacticsLessons.size)
        val puzzleIds = BuiltInCurriculum.puzzles.map { it.id }.toSet()
        for (lesson in BuiltInCurriculum.tacticsLessons) {
            assertNotNull("Invalid demo FEN in ${lesson.id}", ChessBoard.fromFen(lesson.demoFen))
            assertEquals("Expected 3 puzzles in ${lesson.id}", 3, lesson.practicePuzzleIds.size)
            for (pid in lesson.practicePuzzleIds) {
                assertTrue("Missing puzzle $pid referenced by ${lesson.id}", pid in puzzleIds)
            }
        }
    }

    @Test
    fun coachReviewClassificationAndAccuracy_worksAcrossMoves() {
        val board = ChessBoard.initial()
        val move1 = board.generateLegalMoves().first { it.toUci() == "e2e4" }
        val b1 = board.applyMove(move1)
        val move2 = b1.generateLegalMoves().first { it.toUci() == "e7e5" }
        val b2 = b1.applyMove(move2)

        val moves = listOf(
            AnalyzedMove(
                ply = 1,
                move = move1,
                san = "e4",
                fenBefore = board.toFen(),
                fenAfter = b1.toFen(),
                evalBeforeCp = 20,
                evalAfterCp = 25,
                centipawnLoss = 0,
                bestMoveUci = "e2e4",
                bestMoveSan = "e4",
                classification = MoveClassification.BEST
            ),
            AnalyzedMove(
                ply = 2,
                move = move2,
                san = "e5",
                fenBefore = b1.toFen(),
                fenAfter = b2.toFen(),
                evalBeforeCp = 25,
                evalAfterCp = 280,
                centipawnLoss = 255,
                bestMoveUci = "c7c5",
                bestMoveSan = "c5",
                classification = MoveClassification.BLUNDER
            )
        )
        assertEquals(99, ChessEngine.calculateAccuracy(moves, com.example.chess.PieceColor.WHITE))
        assertTrue(ChessEngine.calculateAccuracy(moves, com.example.chess.PieceColor.BLACK) < 70)
    }

    @Test
    fun aiExplanationService_buildsArabicPrompt() {
        val prompt = AiExplanationService().buildPrompt(
            fenBefore = ChessBoard.STARTING_FEN,
            evalLabel = "خطأ",
            playedSan = "f3",
            bestLineOrMove = "Nf3"
        )
        assertTrue(prompt.contains("ONE clear Arabic sentence"))
        assertTrue(prompt.contains("f3"))
        assertTrue(prompt.contains("Nf3"))
    }

    @Test
    fun all20FamousGames_parseCleanlyAndGuessPliesExist() {
        val games = com.example.data.repository.MastersAndTrapsCurriculum.famousGames
        assertEquals(20, games.size)
        for (g in games) {
            val parsed = PgnParser.parse(g.pgn)
            assertNotNull("Failed to parse famous game ${g.id}", parsed)
            assertTrue("No moves in ${g.id}", parsed!!.moves.isNotEmpty())
            for (step in g.keyMovesForGuess) {
                assertTrue(
                    "Invalid guess ply ${step.plyIndexZeroBased} in ${g.id} (total=${parsed.moves.size})",
                    step.plyIndexZeroBased in 0 until parsed.moves.size
                )
            }
        }
    }

    @Test
    fun all30OpeningTraps_parseCleanly() {
        val traps = com.example.data.repository.MastersAndTrapsCurriculum.openingTraps
        assertEquals(30, traps.size)
        for (t in traps) {
            val parsed = PgnParser.parse(t.pgn)
            assertNotNull("Failed to parse trap ${t.id}", parsed)
            assertTrue("Trap ${t.id} should have moves", parsed!!.moves.isNotEmpty())
        }
    }

    @Test
    fun calculationDrillsAndMiddlegameLessons_areLegal() {
        val calcs = com.example.data.repository.AdvancedCurriculum.calculationDrills
        assertEquals(6, calcs.size)
        for (c in calcs) {
            var b = ChessBoard.fromFen(c.fen)
            assertNotNull("Invalid FEN in ${c.id}", b)
            for (uci in c.expectedLineUci) {
                val applied = b!!.applyUciMove(uci)
                assertNotNull("Illegal UCI $uci in ${c.id}", applied)
                b = applied!!.first
            }
        }

        val mg = com.example.data.repository.AdvancedCurriculum.middlegameLessons
        assertEquals(5, mg.size)
        for (l in mg) {
            assertNotNull("Invalid demo FEN in ${l.id}", ChessBoard.fromFen(l.demoFen))
            assertEquals(2, l.practicePositions.size)
            for (p in l.practicePositions) {
                val pb = ChessBoard.fromFen(p.fen)
                assertNotNull("Invalid practice FEN in ${l.id}", pb)
                assertNotNull("Illegal practice solution ${p.solutionUci} in ${l.id}", pb!!.applyUciMove(p.solutionUci))
            }
        }
    }

    @Test
    fun tablebaseQualifies_andSm2Scheduling_workCorrectly() {
        val tb = com.example.data.remote.TablebaseService()
        assertTrue(tb.qualifies(ChessBoard.fromFen("8/8/8/4k3/8/8/3Q4/4K3 w - - 0 1")!!))
        assertTrue(!tb.qualifies(ChessBoard.initial()))

        val initial = com.example.data.local.SpacedRepetitionItemEntity(
            itemKey = "test",
            itemType = "PUZZLE",
            titleArabic = "اختبار",
            fen = ChessBoard.STARTING_FEN,
            solutionUciCsv = "e2e4",
            hintArabic = "hint"
        )
        val good1 = com.example.data.repository.Sm2Scheduler.nextReview(initial, 4)
        assertEquals(1, good1.repetitions)
        assertEquals(1, good1.intervalDays)
        val good2 = com.example.data.repository.Sm2Scheduler.nextReview(good1, 5)
        assertEquals(2, good2.repetitions)
        assertEquals(6, good2.intervalDays)
        val fail = com.example.data.repository.Sm2Scheduler.nextReview(good2, 1)
        assertEquals(0, fail.repetitions)
        assertEquals(1, fail.intervalDays)
    }

    @Test
    fun multiPvEvaluation_returnsTopThreeDistinctLines() = runTest {
        val eval = ChessEngine.evaluateMultiPv(ChessBoard.initial(), uiDepth = 12, multiPv = 3, timeLimitMs = 500L)
        assertEquals(3, eval.topLines.size)
        val ranks = eval.topLines.map { it.rank }
        assertEquals(listOf(1, 2, 3), ranks)
        val firstMoves = eval.topLines.map { it.firstMoveUci }.toSet()
        assertEquals(3, firstMoves.size)
        assertTrue(eval.topLines.all { it.lineSan.isNotEmpty() })
    }

    @Test
    fun puzzleLibraryExpansion_coversThemesAndRatingRanges() {
        val puzzles = BuiltInCurriculum.puzzles
        assertTrue("Expected expanded puzzle catalog (>= 30)", puzzles.size >= 30)
        assertEquals("Duplicate puzzle IDs found", puzzles.size, puzzles.map { it.id }.toSet().size)
        assertTrue(puzzles.any { it.rating < 1200 })
        assertTrue(puzzles.any { it.rating in 1200..1500 })
        assertTrue(puzzles.any { it.rating > 1500 })
        assertTrue(puzzles.any { it.themeArabic == "تشتيت" })
    }

    @Test
    fun beginnerCourse10Lessons_haveValidFensAndExpectedMoves() {
        val lessons = com.example.data.repository.BeginnerCourseCurriculum.lessons
        assertEquals(10, lessons.size)
        for (lesson in lessons) {
            assertNotNull("Invalid demo FEN in ${lesson.id}", ChessBoard.fromFen(lesson.demoFen))
            val drillBoard = ChessBoard.fromFen(lesson.drillFen)
            assertNotNull("Invalid drill FEN in ${lesson.id}", drillBoard)
            assertNotNull(
                "Expected move ${lesson.expectedMoveUci} is illegal in ${lesson.id}",
                drillBoard!!.applyUciMove(lesson.expectedMoveUci)
            )
        }
    }
}
