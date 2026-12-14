package com.example.chess

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.coroutineContext
import kotlin.math.abs
import kotlin.random.Random

data class EnginePvLine(
    val rank: Int,
    val scoreCpWhite: Int,
    val isMate: Boolean = false,
    val mateInMoves: Int? = null,
    val firstMoveSan: String,
    val firstMoveUci: String,
    val lineSan: List<String>
) {
    fun formatScore(): String {
        if (isMate && mateInMoves != null) {
            return if (mateInMoves > 0) "+#${mateInMoves}" else "-#${abs(mateInMoves)}"
        }
        val pawns = scoreCpWhite / 100.0
        return if (pawns >= 0) String.format(Locale.US, "+%.1f", pawns) else String.format(Locale.US, "%.1f", pawns)
    }
}

data class EngineEvaluation(
    val scoreCpWhite: Int, // Positive = White better, Negative = Black better
    val isMate: Boolean = false,
    val mateInMoves: Int? = null, // Positive = White mates, Negative = Black mates
    val bestMove: ChessMove? = null,
    val bestMoveSan: String? = null,
    val pvSan: List<String> = emptyList(),
    val depthReached: Int = 0,
    val topLines: List<EnginePvLine> = emptyList()
) {
    fun formatScore(): String {
        if (isMate && mateInMoves != null) {
            return if (mateInMoves > 0) "+#${mateInMoves}" else "-#${abs(mateInMoves)}"
        }
        val pawns = scoreCpWhite / 100.0
        return if (pawns >= 0) String.format(Locale.US, "+%.1f", pawns) else String.format(Locale.US, "%.1f", pawns)
    }

    /** Normalized 0f..1f where 0.5f is equal, 1f is White winning, 0f is Black winning. */
    fun toBarFraction(): Float {
        if (isMate && mateInMoves != null) {
            return if (mateInMoves > 0) 0.98f else 0.02f
        }
        val clamped = scoreCpWhite.coerceIn(-1000, 1000)
        // Smooth sigmoid-like mapping
        val tanh = kotlin.math.tanh(clamped / 400.0)
        return ((tanh + 1.0) / 2.0).toFloat().coerceIn(0.03f, 0.97f)
    }
}

data class GameAnalysisProgress(
    val completedPlies: Int,
    val totalPlies: Int,
    val analyzedMoves: List<AnalyzedMove>,
    val isFinished: Boolean
)

object ChessEngine {
    private const val MATE_VALUE = 30_000
    private const val INF = 50_000

    private val PAWN_PST = intArrayOf(
         0,  0,  0,  0,  0,  0,  0,  0,
         5, 10, 10,-20,-20, 10, 10,  5,
         5, -5,-10,  0,  0,-10, -5,  5,
         0,  0,  0, 20, 20,  0,  0,  0,
         5,  5, 10, 25, 25, 10,  5,  5,
        10, 10, 20, 30, 30, 20, 10, 10,
        50, 50, 50, 50, 50, 50, 50, 50,
         0,  0,  0,  0,  0,  0,  0,  0
    )

    private val KNIGHT_PST = intArrayOf(
        -50,-40,-30,-30,-30,-30,-40,-50,
        -40,-20,  0,  5,  5,  0,-20,-40,
        -30,  5, 10, 15, 15, 10,  5,-30,
        -30,  0, 15, 20, 20, 15,  0,-30,
        -30,  5, 15, 20, 20, 15,  5,-30,
        -30,  0, 10, 15, 15, 10,  0,-30,
        -40,-20,  0,  0,  0,  0,-20,-40,
        -50,-40,-30,-30,-30,-30,-40,-50
    )

    private val BISHOP_PST = intArrayOf(
        -20,-10,-10,-10,-10,-10,-10,-20,
        -10,  5,  0,  0,  0,  0,  5,-10,
        -10, 10, 10, 10, 10, 10, 10,-10,
        -10,  0, 10, 10, 10, 10,  0,-10,
        -10,  5,  5, 10, 10,  5,  5,-10,
        -10,  0,  5, 10, 10,  5,  0,-10,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -20,-10,-10,-10,-10,-10,-10,-20
    )

    private val ROOK_PST = intArrayOf(
         0,  0,  0,  5,  5,  0,  0,  0,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
         5, 10, 10, 10, 10, 10, 10,  5,
         0,  0,  0,  0,  0,  0,  0,  0
    )

    private val QUEEN_PST = intArrayOf(
        -20,-10,-10, -5, -5,-10,-10,-20,
        -10,  0,  5,  0,  0,  0,  0,-10,
        -10,  5,  5,  5,  5,  5,  0,-10,
          0,  0,  5,  5,  5,  5,  0, -5,
         -5,  0,  5,  5,  5,  5,  0, -5,
        -10,  0,  5,  5,  5,  5,  0,-10,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -20,-10,-10, -5, -5,-10,-10,-20
    )

    private val KING_MID_PST = intArrayOf(
         20, 30, 10,  0,  0, 10, 30, 20,
         20, 20,  0,  0,  0,  0, 20, 20,
        -10,-20,-20,-20,-20,-20,-20,-10,
        -20,-30,-30,-40,-40,-30,-30,-20,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30
    )

    suspend fun evaluatePosition(
        board: ChessBoard,
        uiDepth: Int = 14,
        timeLimitMs: Long = 550L
    ): EngineEvaluation = withContext(Dispatchers.Default) {
        val searchDepth = when {
            uiDepth <= 12 -> 2
            uiDepth <= 15 -> 3
            else -> 4
        }
        val deadline = System.currentTimeMillis() + timeLimitMs
        val legalMoves = orderMoves(board, board.generateLegalMoves())
        if (legalMoves.isEmpty()) {
            val scoreWhite = if (board.isInCheck()) {
                if (board.sideToMove == PieceColor.WHITE) -MATE_VALUE else MATE_VALUE
            } else 0
            return@withContext EngineEvaluation(
                scoreCpWhite = scoreWhite,
                isMate = board.isInCheck(),
                mateInMoves = if (board.isInCheck()) 0 else null,
                depthReached = 0
            )
        }

        var bestMove = legalMoves.first()
        var bestScoreSide = 0
        var reachedDepth = 0

        // Iterative deepening up to searchDepth within timeLimitMs
        for (d in 1..searchDepth) {
            coroutineContext.ensureActive()
            if (d > 1 && System.currentTimeMillis() > deadline) break

            var alpha = -INF
            val beta = INF
            var currentBest = legalMoves.first()
            var currentBestScore = -INF

            val ordered = if (d > 1) {
                listOf(bestMove) + legalMoves.filter { it != bestMove }
            } else legalMoves

            for (move in ordered) {
                coroutineContext.ensureActive()
                val next = board.applyMove(move)
                val score = -alphaBeta(next, d - 1, -beta, -alpha, 1, deadline)
                if (score > currentBestScore) {
                    currentBestScore = score
                    currentBest = move
                }
                if (score > alpha) {
                    alpha = score
                }
                if (d > 1 && System.currentTimeMillis() > deadline) break
            }

            bestMove = currentBest
            bestScoreSide = currentBestScore
            reachedDepth = d
        }

        val scoreWhite = if (board.sideToMove == PieceColor.WHITE) bestScoreSide else -bestScoreSide
        val isMate = abs(scoreWhite) > MATE_VALUE - 500
        val matePlies = if (isMate) (MATE_VALUE - abs(scoreWhite)).coerceAtLeast(1) else null
        val mateMoves = matePlies?.let { ((it + 1) / 2) * if (scoreWhite > 0) 1 else -1 }

        EngineEvaluation(
            scoreCpWhite = scoreWhite,
            isMate = isMate,
            mateInMoves = mateMoves,
            bestMove = bestMove,
            bestMoveSan = board.moveToSan(bestMove),
            pvSan = listOf(board.moveToSan(bestMove)),
            depthReached = reachedDepth,
            topLines = listOf(
                EnginePvLine(
                    rank = 1,
                    scoreCpWhite = scoreWhite,
                    isMate = isMate,
                    mateInMoves = mateMoves,
                    firstMoveSan = board.moveToSan(bestMove),
                    firstMoveUci = bestMove.toUci(),
                    lineSan = listOf(board.moveToSan(bestMove))
                )
            )
        )
    }

    suspend fun evaluateMultiPv(
        board: ChessBoard,
        uiDepth: Int = 14,
        multiPv: Int = 3,
        timeLimitMs: Long = 520L
    ): EngineEvaluation = withContext(Dispatchers.Default) {
        val searchDepth = when {
            uiDepth <= 12 -> 2
            uiDepth <= 15 -> 3
            else -> 4
        }
        val deadline = System.currentTimeMillis() + timeLimitMs
        val legalMoves = orderMoves(board, board.generateLegalMoves())
        if (legalMoves.isEmpty()) {
            val scoreWhite = if (board.isInCheck()) {
                if (board.sideToMove == PieceColor.WHITE) -MATE_VALUE else MATE_VALUE
            } else 0
            return@withContext EngineEvaluation(
                scoreCpWhite = scoreWhite,
                isMate = board.isInCheck(),
                mateInMoves = if (board.isInCheck()) 0 else null,
                depthReached = 0
            )
        }

        val pvCount = multiPv.coerceIn(1, legalMoves.size)
        val scoredMoves = mutableListOf<Pair<ChessMove, Int>>()
        var reachedDepth = 1

        for (d in 1..searchDepth) {
            coroutineContext.ensureActive()
            if (d > 1 && System.currentTimeMillis() > deadline) break
            val currentPass = mutableListOf<Pair<ChessMove, Int>>()
            val ordered = if (d > 1 && scoredMoves.isNotEmpty()) {
                scoredMoves.sortedByDescending { it.second }.map { it.first }
            } else legalMoves

            for (move in ordered) {
                coroutineContext.ensureActive()
                val next = board.applyMove(move)
                val score = -alphaBeta(next, d - 1, -INF, INF, 1, deadline)
                currentPass.add(move to score)
                if (d > 1 && System.currentTimeMillis() > deadline) break
            }
            if (currentPass.size == legalMoves.size || scoredMoves.isEmpty()) {
                scoredMoves.clear()
                scoredMoves.addAll(currentPass)
                reachedDepth = d
            }
        }

        val sorted = scoredMoves.sortedByDescending { it.second }.take(pvCount)
        val lines = sorted.mapIndexed { idx, (move, scoreSide) ->
            val scoreWhite = if (board.sideToMove == PieceColor.WHITE) scoreSide else -scoreSide
            val isMate = abs(scoreWhite) > MATE_VALUE - 500
            val matePlies = if (isMate) (MATE_VALUE - abs(scoreWhite)).coerceAtLeast(1) else null
            val mateMoves = matePlies?.let { ((it + 1) / 2) * if (scoreWhite > 0) 1 else -1 }
            val lineSan = extractQuickPvSan(board, move, maxPlies = 4)
            EnginePvLine(
                rank = idx + 1,
                scoreCpWhite = scoreWhite,
                isMate = isMate,
                mateInMoves = mateMoves,
                firstMoveSan = lineSan.firstOrNull() ?: board.moveToSan(move),
                firstMoveUci = move.toUci(),
                lineSan = lineSan
            )
        }

        val primary = lines.first()
        val bestMove = sorted.first().first
        EngineEvaluation(
            scoreCpWhite = primary.scoreCpWhite,
            isMate = primary.isMate,
            mateInMoves = primary.mateInMoves,
            bestMove = bestMove,
            bestMoveSan = primary.firstMoveSan,
            pvSan = primary.lineSan,
            depthReached = reachedDepth,
            topLines = lines
        )
    }

    private fun extractQuickPvSan(
        startBoard: ChessBoard,
        firstMove: ChessMove,
        maxPlies: Int
    ): List<String> {
        val result = mutableListOf(startBoard.moveToSan(firstMove))
        var curr = startBoard.applyMove(firstMove)
        for (step in 1 until maxPlies) {
            val legal = orderMoves(curr, curr.generateLegalMoves())
            if (legal.isEmpty()) break
            var bestReply = legal.first()
            var bestScore = -INF
            for (candidate in legal.take(10)) {
                val after = curr.applyMove(candidate)
                val s = -evaluateStatic(after)
                if (s > bestScore) {
                    bestScore = s
                    bestReply = candidate
                }
            }
            result.add(curr.moveToSan(bestReply))
            curr = curr.applyMove(bestReply)
        }
        return result
    }

    suspend fun pickEngineMoveForElo(
        board: ChessBoard,
        targetElo: Int
    ): Pair<ChessMove, EngineEvaluation> = withContext(Dispatchers.Default) {
        val legal = orderMoves(board, board.generateLegalMoves())
        val searchDepth = when {
            targetElo < 1000 -> 1
            targetElo < 1450 -> 2
            targetElo < 1800 -> 3
            else -> 4
        }
        val deadline = System.currentTimeMillis() + when {
            targetElo < 1200 -> 250L
            targetElo < 1600 -> 450L
            else -> 800L
        }

        val scoredMoves = mutableListOf<Pair<ChessMove, Int>>()
        for (move in legal) {
            coroutineContext.ensureActive()
            val next = board.applyMove(move)
            val s = -alphaBeta(next, searchDepth - 1, -INF, INF, 1, deadline)
            // Add controlled noise for lower Elo levels
            val noiseRange = when {
                targetElo <= 900 -> 220
                targetElo <= 1150 -> 110
                targetElo <= 1400 -> 45
                targetElo <= 1650 -> 15
                else -> 0
            }
            val noisy = if (noiseRange > 0 && abs(s) < MATE_VALUE - 500) {
                s + Random.nextInt(-noiseRange, noiseRange + 1)
            } else s
            scoredMoves.add(move to noisy)
        }

        val chosen = scoredMoves.maxByOrNull { it.second }?.first ?: legal.first()
        val eval = evaluatePosition(board, uiDepth = if (targetElo >= 1600) 15 else 13, timeLimitMs = 350L)
        chosen to eval
    }

    fun analyzeGame(
        initialBoard: ChessBoard,
        moves: List<Pair<ChessMove, String>>,
        uiDepth: Int = 14
    ): Flow<GameAnalysisProgress> = flow {
        val total = moves.size
        val analyzed = mutableListOf<AnalyzedMove>()
        var board = initialBoard
        var prevEval = evaluatePosition(board, uiDepth, timeLimitMs = 320L)

        for (i in moves.indices) {
            coroutineContext.ensureActive()
            val (move, san) = moves[i]
            val moverColor = board.sideToMove
            val fenBefore = board.toFen()
            val bestMoveUci = prevEval.bestMove?.toUci()
            val bestMoveSan = prevEval.bestMoveSan

            val nextBoard = board.applyMove(move)
            val fenAfter = nextBoard.toFen()
            val nextEval = evaluatePosition(nextBoard, uiDepth, timeLimitMs = 320L)

            val evalBeforeMover = if (moverColor == PieceColor.WHITE) prevEval.scoreCpWhite else -prevEval.scoreCpWhite
            val evalAfterMover = if (moverColor == PieceColor.WHITE) nextEval.scoreCpWhite else -nextEval.scoreCpWhite

            val cpl = (evalBeforeMover - evalAfterMover).coerceAtLeast(0)
            val isEngineBest = bestMoveUci == move.toUci()
            val classification = classifyMove(cpl, isEngineBest, move.isCapture, evalAfterMover)

            analyzed.add(
                AnalyzedMove(
                    ply = i + 1,
                    move = move,
                    san = san,
                    fenBefore = fenBefore,
                    fenAfter = fenAfter,
                    evalBeforeCp = prevEval.scoreCpWhite,
                    evalAfterCp = nextEval.scoreCpWhite,
                    centipawnLoss = if (isEngineBest) 0 else cpl,
                    bestMoveUci = bestMoveUci,
                    bestMoveSan = bestMoveSan,
                    classification = classification,
                    isMateScore = nextEval.isMate,
                    mateIn = nextEval.mateInMoves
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

            board = nextBoard
            prevEval = nextEval
        }
    }.flowOn(Dispatchers.Default)

    private fun classifyMove(
        cpl: Int,
        isBest: Boolean,
        isCapture: Boolean,
        evalAfterMover: Int
    ): MoveClassification {
        return when {
            isBest && isCapture && evalAfterMover >= 150 -> MoveClassification.BRILLIANT
            isBest || cpl <= 10 -> MoveClassification.BEST
            cpl <= 25 -> MoveClassification.EXCELLENT
            cpl <= 60 -> MoveClassification.GOOD
            cpl <= 120 -> MoveClassification.INACCURACY
            cpl <= 250 -> MoveClassification.MISTAKE
            else -> MoveClassification.BLUNDER
        }
    }

    private suspend fun alphaBeta(
        board: ChessBoard,
        depth: Int,
        alphaInit: Int,
        beta: Int,
        ply: Int,
        deadline: Long
    ): Int {
        coroutineContext.ensureActive()
        if (depth <= 0 || System.currentTimeMillis() > deadline) {
            return quiescence(board, alphaInit, beta, 0)
        }

        val legal = orderMoves(board, board.generateLegalMoves())
        if (legal.isEmpty()) {
            return if (board.isInCheck()) -MATE_VALUE + ply else 0
        }

        var alpha = alphaInit
        var best = -INF
        for (move in legal) {
            val next = board.applyMove(move)
            val score = -alphaBeta(next, depth - 1, -beta, -alpha, ply + 1, deadline)
            if (score > best) best = score
            if (score > alpha) alpha = score
            if (alpha >= beta) break
        }
        return best
    }

    private fun quiescence(board: ChessBoard, alphaInit: Int, beta: Int, qDepth: Int): Int {
        val standPat = evaluateStatic(board)
        if (qDepth >= 3) return standPat
        var alpha = alphaInit
        if (standPat >= beta) return beta
        if (alpha < standPat) alpha = standPat

        val captures = orderMoves(board, board.generateLegalMoves().filter { it.isCapture || it.promotion != null })
        for (move in captures) {
            val next = board.applyMove(move)
            val score = -quiescence(next, -beta, -alpha, qDepth + 1)
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    private fun orderMoves(board: ChessBoard, moves: List<ChessMove>): List<ChessMove> {
        return moves.sortedByDescending { move ->
            var score = 0
            if (move.isCapture) {
                val victim = board.pieceAt(move.to)?.type?.valueCp ?: 100
                val attacker = board.pieceAt(move.from)?.type?.valueCp ?: 100
                score += 10_000 + victim * 10 - attacker
            }
            if (move.promotion != null) score += 9_000 + move.promotion.valueCp
            if (move.isCastleKingSide || move.isCastleQueenSide) score += 500
            score
        }
    }

    /** Static evaluation from sideToMove's perspective. */
    private fun evaluateStatic(board: ChessBoard): Int {
        var whiteScore = 0
        var blackScore = 0

        for (idx in 0..63) {
            val p = board.pieceAt(Square(idx)) ?: continue
            val rank = idx / 8
            val file = idx % 8
            val pstIdx = if (p.color == PieceColor.WHITE) rank * 8 + file else (7 - rank) * 8 + file

            val positional = when (p.type) {
                PieceType.PAWN -> PAWN_PST[pstIdx]
                PieceType.KNIGHT -> KNIGHT_PST[pstIdx]
                PieceType.BISHOP -> BISHOP_PST[pstIdx]
                PieceType.ROOK -> ROOK_PST[pstIdx]
                PieceType.QUEEN -> QUEEN_PST[pstIdx]
                PieceType.KING -> KING_MID_PST[pstIdx]
            }
            val total = p.type.valueCp + positional
            if (p.color == PieceColor.WHITE) whiteScore += total else blackScore += total
        }

        val diff = whiteScore - blackScore
        return if (board.sideToMove == PieceColor.WHITE) diff else -diff
    }

    fun calculateAccuracy(moves: List<AnalyzedMove>, color: PieceColor): Int {
        val playerMoves = moves.filter {
            (it.ply % 2 == 1 && color == PieceColor.WHITE) ||
                (it.ply % 2 == 0 && color == PieceColor.BLACK)
        }
        if (playerMoves.isEmpty()) return 100
        val avgCpl = playerMoves.map { it.centipawnLoss.coerceAtMost(400) }.average()
        val acc = (103.1668 * kotlin.math.exp(-0.04354 * avgCpl) - 3.1669).toInt()
        return acc.coerceIn(15, 99)
    }

    fun buildHeuristicArabicExplanation(analyzed: AnalyzedMove): String {
        val best = analyzed.bestMoveSan ?: "النقلة المثلى"
        return when (analyzed.classification) {
            MoveClassification.BRILLIANT ->
                "نقلة مذهلة (${analyzed.san})! تخلق تفوقًا تكتيكيًا حاسمًا وتضغط بقوة على الخصم."
            MoveClassification.BEST ->
                "أحسنت! (${analyzed.san}) هي أفضل نقلة متاحة وتحافظ على توازن وقوة انتشارك."
            MoveClassification.EXCELLENT ->
                "نقلة قوية جدًا (${analyzed.san})، قريبة تمامًا من تقييم المحرك الأعلى ($best)."
            MoveClassification.GOOD ->
                "نقلة منطقية (${analyzed.san})، وإن كانت النقلة ($best) تمنحك أفضلية أدق قليلًا."
            MoveClassification.INACCURACY ->
                "نقلة غير دقيقة (${analyzed.san}) تفقد جزءًا من الأفضلية؛ كان الأفضل لعب ($best)."
            MoveClassification.MISTAKE ->
                "خطأ تكتيكي أو موضعي (${analyzed.san}) يتيح للخصم فرصة التعويض؛ البديل الأقوى كان ($best)."
            MoveClassification.BLUNDER ->
                "خطأ فادح (${analyzed.san}) يكلف أفضلية كبيرة أو مادة؛ كان يجب لعب ($best) لحماية الوضعية."
        }
    }
}
