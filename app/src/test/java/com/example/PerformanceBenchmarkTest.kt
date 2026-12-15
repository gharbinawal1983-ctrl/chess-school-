package com.example

import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.EngineManager
import com.example.chess.PgnParser
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerformanceBenchmarkTest {

    private val samplePgn = """
        [Event "Benchmark"]
        [White "White"]
        [Black "Black"]
        [Result "*"]

        1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 4. Ba4 Nf6 5. O-O Be7 6. Re1 b5 7. Bb3 d6 8. c3 O-O 9. h3 Nb8 10. d4 Nbd7 11. Nbd2 Bb7 12. Bc2 Re8 *
    """.trimIndent()

    @Test
    fun benchmarkEngineAnalysisAndCacheSpeed() = runBlocking {
        val parsed = PgnParser.parse(samplePgn)
        assertNotNull(parsed)
        val moves = parsed!!.moves
        assertEquals(24, moves.size)

        val initial = ChessBoard.initial()
        // JIT warmup at target depth=14 before timing
        ChessEngine.evaluatePosition(initial, uiDepth = 14, timeLimitMs = 320L)
        EngineManager.clearCache()

        // 1. Sequential uncached baseline
        val tSeq = System.nanoTime()
        var b = initial
        ChessEngine.evaluatePositionRaw(b, uiDepth = 14, timeLimitMs = 320L)
        for ((m, _) in moves) {
            b = b.applyMove(m)
            ChessEngine.evaluatePositionRaw(b, uiDepth = 14, timeLimitMs = 320L)
        }
        val sequentialColdMs = (System.nanoTime() - tSeq) / 1_000_000L

        // 2. Parallel cold run (4 workers, 5-ply chunks, progressive Flow)
        EngineManager.clearCache()
        val t0 = System.nanoTime()
        val emissions = ChessEngine.analyzeGame(initial, moves, uiDepth = 14).toList()
        val parallelColdMs = (System.nanoTime() - t0) / 1_000_000L

        assertEquals(24, emissions.size)
        assertEquals(24, emissions.last().analyzedMoves.size)
        assertTrue(emissions.last().isFinished)
        assertEquals((1..24).toList(), emissions.map { it.completedPlies })

        // 3. Warm cached run (100% cache hits)
        val t1 = System.nanoTime()
        val secondRun = ChessEngine.analyzeGame(initial, moves, uiDepth = 14).last()
        val warmMs = (System.nanoTime() - t1) / 1_000_000L

        assertEquals(24, secondRun.analyzedMoves.size)
        assertTrue("Warm cached run ($warmMs ms) should be dramatically faster than cold run ($parallelColdMs ms)", warmMs <= parallelColdMs)

        val t2 = System.nanoTime()
        val multiPv1 = ChessEngine.evaluateMultiPv(initial, uiDepth = 14, multiPv = 3, timeLimitMs = 450L)
        val multiColdMs = (System.nanoTime() - t2) / 1_000_000L

        val t3 = System.nanoTime()
        val multiPv2 = ChessEngine.evaluateMultiPv(initial, uiDepth = 14, multiPv = 3, timeLimitMs = 450L)
        val multiWarmMs = (System.nanoTime() - t3) / 1_000_000L

        assertEquals(multiPv1.topLines.size, multiPv2.topLines.size)

        println("BENCHMARK_AFTER|cores=${Runtime.getRuntime().availableProcessors()}|seq_24ply_ms=$sequentialColdMs|parallel_24ply_ms=$parallelColdMs|warm_24ply_ms=$warmMs|multipv_cold_ms=$multiColdMs|multipv_warm_ms=$multiWarmMs|cache_entries=${EngineManager.cacheSize()}")
    }
}
