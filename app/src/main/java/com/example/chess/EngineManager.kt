package com.example.chess

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Singleton engine orchestrator providing:
 * - Thread-safe bounded `fen + depth + multiPv` result memoization
 * - Bounded parallel chunk execution (2..4 coroutine workers)
 * - Progressive ply-by-ply Flow emission
 * - Immediate cancellation (`stop`) on screen navigation or new game load
 */
object EngineManager {
    private const val MAX_CACHE_ENTRIES = 1200
    private const val CHUNK_SIZE = 5

    private val evalCache = ConcurrentHashMap<String, EngineEvaluation>(256)
    private val cacheOrder = ConcurrentLinkedQueue<String>()
    private val activeJobs = ConcurrentHashMap<String, Job>()

    private val workerCount: Int = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
    private val engineDispatcher = Dispatchers.Default.limitedParallelism(workerCount)

    private fun cacheKey(fen: String, uiDepth: Int, multiPv: Int): String = "$fen|$uiDepth|$multiPv"

    fun getCachedEvaluation(fen: String, uiDepth: Int, multiPv: Int = 1): EngineEvaluation? =
        evalCache[cacheKey(fen, uiDepth, multiPv)]

    private fun putCachedEvaluation(key: String, eval: EngineEvaluation) {
        if (evalCache.putIfAbsent(key, eval) == null) {
            cacheOrder.add(key)
            while (evalCache.size > MAX_CACHE_ENTRIES) {
                val oldest = cacheOrder.poll() ?: break
                evalCache.remove(oldest)
            }
        } else {
            evalCache[key] = eval
        }
    }

    fun clearCache() {
        evalCache.clear()
        cacheOrder.clear()
    }

    fun cacheSize(): Int = evalCache.size

    fun registerJob(scopeKey: String, job: Job) {
        activeJobs.put(scopeKey, job)?.cancel()
    }

    fun stop(scopeKey: String) {
        activeJobs.remove(scopeKey)?.cancel()
    }

    fun stopAll() {
        activeJobs.keys.toList().forEach { key ->
            activeJobs.remove(key)?.cancel()
        }
    }

    suspend fun evaluatePositionCached(
        board: ChessBoard,
        uiDepth: Int = 14,
        timeLimitMs: Long = 550L,
        precomputedFen: String? = null
    ): EngineEvaluation {
        val fen = precomputedFen ?: board.toFen()
        val key = cacheKey(fen, uiDepth, 1)
        evalCache[key]?.let { return it }
        val result = ChessEngine.evaluatePositionRaw(board, uiDepth, timeLimitMs, engineDispatcher)
        putCachedEvaluation(key, result)
        return result
    }

    suspend fun evaluateMultiPvCached(
        board: ChessBoard,
        uiDepth: Int = 14,
        multiPv: Int = 3,
        timeLimitMs: Long = 520L,
        precomputedFen: String? = null
    ): EngineEvaluation {
        val fen = precomputedFen ?: board.toFen()
        val key = cacheKey(fen, uiDepth, multiPv)
        evalCache[key]?.let { return it }
        val result = ChessEngine.evaluateMultiPvRaw(board, uiDepth, multiPv, timeLimitMs, engineDispatcher)
        putCachedEvaluation(key, result)
        return result
    }

    fun analyzeGameParallel(
        initialBoard: ChessBoard,
        moves: List<Pair<ChessMove, String>>,
        uiDepth: Int = 14
    ): Flow<GameAnalysisProgress> = flow {
        val total = moves.size
        if (total == 0) {
            emit(
                GameAnalysisProgress(
                    completedPlies = 0,
                    totalPlies = 0,
                    analyzedMoves = emptyList(),
                    isFinished = true
                )
            )
            return@flow
        }

        // Precompute full board timeline once on the background dispatcher
        val boards = ArrayList<ChessBoard>(total + 1)
        val fens = ArrayList<String>(total + 1)
        var cursor = initialBoard
        boards.add(cursor)
        fens.add(cursor.toFen())
        for ((move, _) in moves) {
            cursor = cursor.applyMove(move)
            boards.add(cursor)
            fens.add(cursor.toFen())
        }

        val evalDeferreds = Array(boards.size) { CompletableDeferred<EngineEvaluation>() }
        val semaphore = Semaphore(workerCount)

        coroutineScope {
            // Chunk positions into 5-ply slices and process across 2..4 parallel workers with Multi-PV=2
            val chunkIndices = (boards.indices).chunked(CHUNK_SIZE)
            for (chunk in chunkIndices) {
                launch(engineDispatcher) {
                    semaphore.withPermit {
                        for (posIdx in chunk) {
                            coroutineContext.ensureActive()
                            val fen = fens[posIdx]
                            val key2 = cacheKey(fen, uiDepth, 2)
                            val cached = evalCache[key2]
                            val eval = if (cached != null) {
                                cached
                            } else {
                                ChessEngine.evaluateMultiPvBlocking(boards[posIdx], uiDepth, multiPv = 2, timeLimitMs = 310L).also {
                                    putCachedEvaluation(key2, it)
                                    putCachedEvaluation(cacheKey(fen, uiDepth, 1), it)
                                }
                            }
                            evalDeferreds[posIdx].complete(eval)
                        }
                    }
                }
            }

            // Stream ply-by-ply results strictly in original move order as soon as ready
            val analyzed = ArrayList<AnalyzedMove>(total)
            var prevEval = evalDeferreds[0].await()
            for (i in 0 until total) {
                coroutineContext.ensureActive()
                val nextEval = evalDeferreds[i + 1].await()
                val (move, san) = moves[i]
                val boardBefore = boards[i]
                val boardAfter = boards[i + 1]
                val moverColor = boardBefore.sideToMove
                val bestMoveUci = prevEval.bestMove?.toUci()
                val bestMoveSan = prevEval.bestMoveSan

                val evalBeforeMover = if (moverColor == PieceColor.WHITE) prevEval.scoreCpWhite else -prevEval.scoreCpWhite
                val evalAfterMover = if (moverColor == PieceColor.WHITE) nextEval.scoreCpWhite else -nextEval.scoreCpWhite

                val cpl = (evalBeforeMover - evalAfterMover).coerceAtLeast(0)
                val isEngineBest = bestMoveUci == move.toUci()
                val details = ChessEngine.classifyMoveChessCom(
                    ply = i + 1,
                    fenBefore = fens[i],
                    boardBefore = boardBefore,
                    boardAfter = boardAfter,
                    move = move,
                    prevEval = prevEval,
                    nextEval = nextEval
                )

                analyzed.add(
                    AnalyzedMove(
                        ply = i + 1,
                        move = move,
                        san = san,
                        fenBefore = fens[i],
                        fenAfter = fens[i + 1],
                        evalBeforeCp = prevEval.scoreCpWhite,
                        evalAfterCp = nextEval.scoreCpWhite,
                        centipawnLoss = if (isEngineBest) 0 else cpl,
                        bestMoveUci = bestMoveUci,
                        bestMoveSan = bestMoveSan,
                        classification = details.classification,
                        isMateScore = nextEval.isMate,
                        mateIn = nextEval.mateInMoves,
                        secondBestEvalCp = details.secondBestEvalCp,
                        isSacrifice = details.isSacrifice,
                        isOnlyMove = details.isOnlyMove
                    )
                )

                emit(
                    GameAnalysisProgress(
                        completedPlies = i + 1,
                        totalPlies = total,
                        analyzedMoves = analyzed.toList(),
                        isFinished = i + 1 == total
                    )
                )

                prevEval = nextEval
            }
        }
    }.flowOn(engineDispatcher)
}
