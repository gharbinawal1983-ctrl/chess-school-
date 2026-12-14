package com.example.chess

class ChessBoard private constructor(
    private val squares: Array<Piece?>,
    val sideToMove: PieceColor,
    val castlingRights: Int, // bitmask: 1=K, 2=Q, 4=k, 8=q
    val enPassantSquare: Square?,
    val halfMoveClock: Int,
    val fullMoveNumber: Int,
    private val positionHistory: Map<String, Int> = emptyMap()
) {
    fun pieceAt(square: Square): Piece? = squares[square.index]

    fun pieceAt(file: Int, rank: Int): Piece? {
        if (file !in 0..7 || rank !in 0..7) return null
        return squares[rank * 8 + file]
    }

    fun copyArray(): Array<Piece?> = squares.copyOf()

    fun kingSquare(color: PieceColor): Square? {
        for (i in 0..63) {
            val p = squares[i]
            if (p != null && p.color == color && p.type == PieceType.KING) {
                return Square(i)
            }
        }
        return null
    }

    fun isInCheck(color: PieceColor = sideToMove): Boolean {
        val kSq = kingSquare(color) ?: return false
        return isSquareAttackedBy(kSq, color.opposite())
    }

    fun isSquareAttackedBy(target: Square, attacker: PieceColor): Boolean {
        val tf = target.file
        val tr = target.rank

        // Pawn attacks
        val pawnDir = if (attacker == PieceColor.WHITE) -1 else 1
        val pr = tr + pawnDir
        if (pr in 0..7) {
            for (df in intArrayOf(-1, 1)) {
                val pf = tf + df
                if (pf in 0..7) {
                    val p = pieceAt(pf, pr)
                    if (p != null && p.color == attacker && p.type == PieceType.PAWN) return true
                }
            }
        }

        // Knight attacks
        for (i in KNIGHT_OFFSETS.indices) {
            val nf = tf + KNIGHT_OFFSETS[i][0]
            val nr = tr + KNIGHT_OFFSETS[i][1]
            if (nf in 0..7 && nr in 0..7) {
                val p = pieceAt(nf, nr)
                if (p != null && p.color == attacker && p.type == PieceType.KNIGHT) return true
            }
        }

        // King attacks
        for (df in -1..1) {
            for (dr in -1..1) {
                if (df == 0 && dr == 0) continue
                val kf = tf + df
                val kr = tr + dr
                if (kf in 0..7 && kr in 0..7) {
                    val p = pieceAt(kf, kr)
                    if (p != null && p.color == attacker && p.type == PieceType.KING) return true
                }
            }
        }

        // Orthogonal rays (Rook / Queen)
        for (d in ORTHO_DIRS) {
            var f = tf + d[0]
            var r = tr + d[1]
            while (f in 0..7 && r in 0..7) {
                val p = pieceAt(f, r)
                if (p != null) {
                    if (p.color == attacker && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                f += d[0]
                r += d[1]
            }
        }

        // Diagonal rays (Bishop / Queen)
        for (d in DIAG_DIRS) {
            var f = tf + d[0]
            var r = tr + d[1]
            while (f in 0..7 && r in 0..7) {
                val p = pieceAt(f, r)
                if (p != null) {
                    if (p.color == attacker && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                f += d[0]
                r += d[1]
            }
        }

        return false
    }

    fun generateLegalMoves(): List<ChessMove> {
        val pseudo = generatePseudoLegalMoves()
        val legal = ArrayList<ChessMove>(pseudo.size)
        for (move in pseudo) {
            val next = applyMoveUnchecked(move, recordHistory = false)
            if (!next.isInCheck(sideToMove)) {
                legal.add(move)
            }
        }
        return legal
    }

    fun generateLegalMovesFrom(from: Square): List<ChessMove> {
        val p = pieceAt(from) ?: return emptyList()
        if (p.color != sideToMove) return emptyList()
        return generateLegalMoves().filter { it.from == from }
    }

    private fun generatePseudoLegalMoves(): List<ChessMove> {
        val moves = ArrayList<ChessMove>(48)
        val us = sideToMove
        val them = us.opposite()

        for (idx in 0..63) {
            val piece = squares[idx] ?: continue
            if (piece.color != us) continue
            val from = Square(idx)
            val f = from.file
            val r = from.rank

            when (piece.type) {
                PieceType.PAWN -> {
                    val dir = if (us == PieceColor.WHITE) 1 else -1
                    val startRank = if (us == PieceColor.WHITE) 1 else 6
                    val promoRank = if (us == PieceColor.WHITE) 7 else 0
                    val oneStepR = r + dir
                    if (oneStepR in 0..7 && pieceAt(f, oneStepR) == null) {
                        val to = Square.of(f, oneStepR)
                        if (oneStepR == promoRank) {
                            addPromotions(from, to, false, moves)
                        } else {
                            moves.add(ChessMove(from, to))
                            if (r == startRank) {
                                val twoStepR = r + dir * 2
                                if (pieceAt(f, twoStepR) == null) {
                                    moves.add(ChessMove(from, Square.of(f, twoStepR)))
                                }
                            }
                        }
                    }
                    // Captures
                    for (df in intArrayOf(-1, 1)) {
                        val cf = f + df
                        val cr = r + dir
                        if (cf in 0..7 && cr in 0..7) {
                            val targetSq = Square.of(cf, cr)
                            val targetPiece = pieceAt(targetSq)
                            if (targetPiece != null && targetPiece.color == them) {
                                if (cr == promoRank) {
                                    addPromotions(from, targetSq, true, moves)
                                } else {
                                    moves.add(ChessMove(from, targetSq, isCapture = true))
                                }
                            } else if (enPassantSquare == targetSq) {
                                moves.add(ChessMove(from, targetSq, isCapture = true, isEnPassant = true))
                            }
                        }
                    }
                }

                PieceType.KNIGHT -> {
                    for (o in KNIGHT_OFFSETS) {
                        val nf = f + o[0]
                        val nr = r + o[1]
                        if (nf in 0..7 && nr in 0..7) {
                            val to = Square.of(nf, nr)
                            val target = pieceAt(to)
                            if (target == null) {
                                moves.add(ChessMove(from, to))
                            } else if (target.color == them) {
                                moves.add(ChessMove(from, to, isCapture = true))
                            }
                        }
                    }
                }

                PieceType.BISHOP -> addSlidingMoves(from, DIAG_DIRS, us, moves)
                PieceType.ROOK -> addSlidingMoves(from, ORTHO_DIRS, us, moves)
                PieceType.QUEEN -> {
                    addSlidingMoves(from, DIAG_DIRS, us, moves)
                    addSlidingMoves(from, ORTHO_DIRS, us, moves)
                }

                PieceType.KING -> {
                    for (df in -1..1) {
                        for (dr in -1..1) {
                            if (df == 0 && dr == 0) continue
                            val nf = f + df
                            val nr = r + dr
                            if (nf in 0..7 && nr in 0..7) {
                                val to = Square.of(nf, nr)
                                val target = pieceAt(to)
                                if (target == null) {
                                    moves.add(ChessMove(from, to))
                                } else if (target.color == them) {
                                    moves.add(ChessMove(from, to, isCapture = true))
                                }
                            }
                        }
                    }
                    // Castling
                    val homeRank = if (us == PieceColor.WHITE) 0 else 7
                    if (f == 4 && r == homeRank && !isSquareAttackedBy(from, them)) {
                        val kFlag = if (us == PieceColor.WHITE) CASTLE_WK else CASTLE_BK
                        val qFlag = if (us == PieceColor.WHITE) CASTLE_WQ else CASTLE_BQ
                        if ((castlingRights and kFlag) != 0) {
                            val f1 = Square.of(5, homeRank)
                            val g1 = Square.of(6, homeRank)
                            val rook = pieceAt(7, homeRank)
                            if (rook?.type == PieceType.ROOK && rook.color == us &&
                                pieceAt(f1) == null && pieceAt(g1) == null &&
                                !isSquareAttackedBy(f1, them) && !isSquareAttackedBy(g1, them)
                            ) {
                                moves.add(ChessMove(from, g1, isCastleKingSide = true))
                            }
                        }
                        if ((castlingRights and qFlag) != 0) {
                            val d1 = Square.of(3, homeRank)
                            val c1 = Square.of(2, homeRank)
                            val b1 = Square.of(1, homeRank)
                            val rook = pieceAt(0, homeRank)
                            if (rook?.type == PieceType.ROOK && rook.color == us &&
                                pieceAt(d1) == null && pieceAt(c1) == null && pieceAt(b1) == null &&
                                !isSquareAttackedBy(d1, them) && !isSquareAttackedBy(c1, them)
                            ) {
                                moves.add(ChessMove(from, c1, isCastleQueenSide = true))
                            }
                        }
                    }
                }
            }
        }
        return moves
    }

    private fun addPromotions(
        from: Square,
        to: Square,
        isCapture: Boolean,
        moves: MutableList<ChessMove>
    ) {
        moves.add(ChessMove(from, to, PieceType.QUEEN, isCapture = isCapture))
        moves.add(ChessMove(from, to, PieceType.ROOK, isCapture = isCapture))
        moves.add(ChessMove(from, to, PieceType.BISHOP, isCapture = isCapture))
        moves.add(ChessMove(from, to, PieceType.KNIGHT, isCapture = isCapture))
    }

    private fun addSlidingMoves(
        from: Square,
        dirs: Array<IntArray>,
        us: PieceColor,
        moves: MutableList<ChessMove>
    ) {
        val them = us.opposite()
        for (d in dirs) {
            var f = from.file + d[0]
            var r = from.rank + d[1]
            while (f in 0..7 && r in 0..7) {
                val to = Square.of(f, r)
                val target = pieceAt(to)
                if (target == null) {
                    moves.add(ChessMove(from, to))
                } else {
                    if (target.color == them) {
                        moves.add(ChessMove(from, to, isCapture = true))
                    }
                    break
                }
                f += d[0]
                r += d[1]
            }
        }
    }

    fun applyMove(move: ChessMove): ChessBoard = applyMoveUnchecked(move, recordHistory = true)

    fun applyUciMove(uci: String): Pair<ChessBoard, ChessMove>? {
        val clean = uci.trim().lowercase()
        if (clean.length < 4) return null
        val from = Square.fromAlgebraic(clean.substring(0, 2)) ?: return null
        val to = Square.fromAlgebraic(clean.substring(2, 4)) ?: return null
        val promo = if (clean.length >= 5) {
            when (clean[4]) {
                'q' -> PieceType.QUEEN
                'r' -> PieceType.ROOK
                'b' -> PieceType.BISHOP
                'n' -> PieceType.KNIGHT
                else -> null
            }
        } else null
        val match = generateLegalMoves().firstOrNull {
            it.from == from && it.to == to && it.promotion == promo
        } ?: return null
        return applyMove(match) to match
    }

    private fun applyMoveUnchecked(move: ChessMove, recordHistory: Boolean): ChessBoard {
        val nextSquares = squares.copyOf()
        val moving = nextSquares[move.from.index]
        nextSquares[move.from.index] = null

        var newEp: Square? = null
        var newCastle = castlingRights

        if (moving != null) {
            // En passant capture
            if (move.isEnPassant) {
                val capRank = if (moving.color == PieceColor.WHITE) move.to.rank - 1 else move.to.rank + 1
                nextSquares[Square.of(move.to.file, capRank).index] = null
            }

            // Castling rook move
            if (move.isCastleKingSide) {
                val r = move.from.rank
                val rook = nextSquares[Square.of(7, r).index]
                nextSquares[Square.of(7, r).index] = null
                nextSquares[Square.of(5, r).index] = rook
            } else if (move.isCastleQueenSide) {
                val r = move.from.rank
                val rook = nextSquares[Square.of(0, r).index]
                nextSquares[Square.of(0, r).index] = null
                nextSquares[Square.of(3, r).index] = rook
            }

            // Double pawn push sets EP square
            if (moving.type == PieceType.PAWN && kotlin.math.abs(move.to.rank - move.from.rank) == 2) {
                val midRank = (move.from.rank + move.to.rank) / 2
                newEp = Square.of(move.from.file, midRank)
            }

            // Place moving / promoted piece
            val placedPiece = if (move.promotion != null) {
                Piece(move.promotion, moving.color)
            } else {
                moving
            }
            nextSquares[move.to.index] = placedPiece

            // Update castling rights
            if (moving.type == PieceType.KING) {
                newCastle = if (moving.color == PieceColor.WHITE) {
                    newCastle and (CASTLE_WK or CASTLE_WQ).inv()
                } else {
                    newCastle and (CASTLE_BK or CASTLE_BQ).inv()
                }
            }
            if (move.from.index == 0 || move.to.index == 0) newCastle = newCastle and CASTLE_WQ.inv()
            if (move.from.index == 7 || move.to.index == 7) newCastle = newCastle and CASTLE_WK.inv()
            if (move.from.index == 56 || move.to.index == 56) newCastle = newCastle and CASTLE_BQ.inv()
            if (move.from.index == 63 || move.to.index == 63) newCastle = newCastle and CASTLE_BK.inv()
        }

        val resetClock = moving?.type == PieceType.PAWN || move.isCapture
        val nextHalf = if (resetClock) 0 else halfMoveClock + 1
        val nextFull = if (sideToMove == PieceColor.BLACK) fullMoveNumber + 1 else fullMoveNumber
        val nextSide = sideToMove.opposite()

        val tempBoard = ChessBoard(
            squares = nextSquares,
            sideToMove = nextSide,
            castlingRights = newCastle,
            enPassantSquare = newEp,
            halfMoveClock = nextHalf,
            fullMoveNumber = nextFull,
            positionHistory = positionHistory
        )

        if (!recordHistory) return tempBoard

        val key = tempBoard.positionKey()
        val nextHist = positionHistory.toMutableMap()
        nextHist[key] = (nextHist[key] ?: 0) + 1
        return ChessBoard(
            squares = nextSquares,
            sideToMove = nextSide,
            castlingRights = newCastle,
            enPassantSquare = newEp,
            halfMoveClock = nextHalf,
            fullMoveNumber = nextFull,
            positionHistory = nextHist
        )
    }

    fun moveToSan(move: ChessMove): String {
        if (move.isCastleKingSide) return withCheckSuffix("O-O", move)
        if (move.isCastleQueenSide) return withCheckSuffix("O-O-O", move)
        val piece = pieceAt(move.from) ?: return move.toUci()
        val sb = StringBuilder()
        if (piece.type == PieceType.PAWN) {
            if (move.isCapture) {
                sb.append('a' + move.from.file)
                sb.append('x')
            }
            sb.append(move.to.toAlgebraic())
            if (move.promotion != null) {
                sb.append('=')
                sb.append(move.promotion.symbol)
            }
        } else {
            sb.append(piece.type.symbol)
            val others = generateLegalMoves().filter {
                it.from != move.from && it.to == move.to && pieceAt(it.from)?.type == piece.type
            }
            if (others.isNotEmpty()) {
                val sameFile = others.any { it.from.file == move.from.file }
                val sameRank = others.any { it.from.rank == move.from.rank }
                if (!sameFile) {
                    sb.append('a' + move.from.file)
                } else if (!sameRank) {
                    sb.append('1' + move.from.rank)
                } else {
                    sb.append(move.from.toAlgebraic())
                }
            }
            if (move.isCapture) sb.append('x')
            sb.append(move.to.toAlgebraic())
        }
        return withCheckSuffix(sb.toString(), move)
    }

    private fun withCheckSuffix(base: String, move: ChessMove): String {
        val next = applyMoveUnchecked(move, recordHistory = false)
        return when {
            next.isInCheck() && next.generateLegalMoves().isEmpty() -> "$base#"
            next.isInCheck() -> "$base+"
            else -> base
        }
    }

    fun parseSan(rawSan: String): ChessMove? {
        var san = rawSan.trim()
            .replace("+", "")
            .replace("#", "")
            .replace("!", "")
            .replace("?", "")
        if (san.isEmpty()) return null
        val legal = generateLegalMoves()

        if (san == "O-O" || san == "0-0") {
            return legal.firstOrNull { it.isCastleKingSide }
        }
        if (san == "O-O-O" || san == "0-0-0") {
            return legal.firstOrNull { it.isCastleQueenSide }
        }

        // Promotion
        var promo: PieceType? = null
        val eqIdx = san.indexOf('=')
        if (eqIdx != -1 && eqIdx + 1 < san.length) {
            promo = when (san[eqIdx + 1].uppercaseChar()) {
                'Q' -> PieceType.QUEEN
                'R' -> PieceType.ROOK
                'B' -> PieceType.BISHOP
                'N' -> PieceType.KNIGHT
                else -> null
            }
            san = san.substring(0, eqIdx)
        } else if (san.length >= 3 && san.last().uppercaseChar() in charArrayOf('Q', 'R', 'B', 'N') && san[san.length - 2].isDigit()) {
            promo = when (san.last().uppercaseChar()) {
                'Q' -> PieceType.QUEEN
                'R' -> PieceType.ROOK
                'B' -> PieceType.BISHOP
                'N' -> PieceType.KNIGHT
                else -> null
            }
            san = san.dropLast(1)
        }

        val clean = san.replace("x", "")
        if (clean.length < 2) return null
        val destStr = clean.takeLast(2)
        val dest = Square.fromAlgebraic(destStr) ?: return null
        val prefix = clean.dropLast(2)

        val pieceType: PieceType
        val disambig: String
        if (prefix.isNotEmpty() && prefix[0] in charArrayOf('K', 'Q', 'R', 'B', 'N')) {
            pieceType = when (prefix[0]) {
                'K' -> PieceType.KING
                'Q' -> PieceType.QUEEN
                'R' -> PieceType.ROOK
                'B' -> PieceType.BISHOP
                else -> PieceType.KNIGHT
            }
            disambig = prefix.substring(1)
        } else {
            pieceType = PieceType.PAWN
            disambig = prefix
        }

        return legal.firstOrNull { move ->
            val p = pieceAt(move.from) ?: return@firstOrNull false
            if (p.type != pieceType || move.to != dest || move.promotion != promo) return@firstOrNull false
            when (disambig.length) {
                0 -> true
                1 -> {
                    val ch = disambig[0]
                    if (ch in 'a'..'h') move.from.file == (ch - 'a')
                    else if (ch in '1'..'8') move.from.rank == (ch - '1')
                    else false
                }
                2 -> move.from.toAlgebraic() == disambig
                else -> false
            }
        }
    }

    fun getTermination(): GameTermination {
        val legal = generateLegalMoves()
        if (legal.isEmpty()) {
            return if (isInCheck()) {
                if (sideToMove == PieceColor.WHITE) GameTermination.CHECKMATE_BLACK
                else GameTermination.CHECKMATE_WHITE
            } else {
                GameTermination.STALEMATE
            }
        }
        if (halfMoveClock >= 100) return GameTermination.FIFTY_MOVE_RULE
        if ((positionHistory[positionKey()] ?: 0) >= 3) return GameTermination.THREEFOLD_REPETITION
        if (isInsufficientMaterial()) return GameTermination.INSUFFICIENT_MATERIAL
        return GameTermination.ONGOING
    }

    private fun isInsufficientMaterial(): Boolean {
        val pieces = mutableListOf<Pair<Square, Piece>>()
        for (i in 0..63) {
            val p = squares[i]
            if (p != null && p.type != PieceType.KING) {
                pieces.add(Square(i) to p)
            }
        }
        if (pieces.isEmpty()) return true
        if (pieces.size == 1) {
            val t = pieces[0].second.type
            return t == PieceType.KNIGHT || t == PieceType.BISHOP
        }
        if (pieces.size == 2 &&
            pieces[0].second.type == PieceType.BISHOP &&
            pieces[1].second.type == PieceType.BISHOP
        ) {
            val sqColor0 = (pieces[0].first.file + pieces[0].first.rank) % 2
            val sqColor1 = (pieces[1].first.file + pieces[1].first.rank) % 2
            return sqColor0 == sqColor1
        }
        return false
    }

    fun positionKey(): String = toFen().substringBeforeLast(' ').substringBeforeLast(' ')

    fun toFen(): String {
        val sb = StringBuilder()
        for (r in 7 downTo 0) {
            var empty = 0
            for (f in 0..7) {
                val p = pieceAt(f, r)
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    sb.append(p.toFenChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (r > 0) sb.append('/')
        }
        sb.append(if (sideToMove == PieceColor.WHITE) " w " else " b ")
        val castleSb = StringBuilder()
        if ((castlingRights and CASTLE_WK) != 0) castleSb.append('K')
        if ((castlingRights and CASTLE_WQ) != 0) castleSb.append('Q')
        if ((castlingRights and CASTLE_BK) != 0) castleSb.append('k')
        if ((castlingRights and CASTLE_BQ) != 0) castleSb.append('q')
        sb.append(if (castleSb.isEmpty()) "-" else castleSb.toString())
        sb.append(' ')
        sb.append(enPassantSquare?.toAlgebraic() ?: "-")
        sb.append(" $halfMoveClock $fullMoveNumber")
        return sb.toString()
    }

    companion object {
        const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
        const val CASTLE_WK = 1
        const val CASTLE_WQ = 2
        const val CASTLE_BK = 4
        const val CASTLE_BQ = 8

        private val KNIGHT_OFFSETS = arrayOf(
            intArrayOf(1, 2), intArrayOf(2, 1), intArrayOf(2, -1), intArrayOf(1, -2),
            intArrayOf(-1, -2), intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, 2)
        )
        private val ORTHO_DIRS = arrayOf(
            intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1)
        )
        private val DIAG_DIRS = arrayOf(
            intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1)
        )

        fun initial(): ChessBoard = fromFen(STARTING_FEN)!!

        fun fromFen(fen: String): ChessBoard? {
            val parts = fen.trim().split(Regex("\\s+"))
            if (parts.size < 4) return null
            val rows = parts[0].split('/')
            if (rows.size != 8) return null
            val board = arrayOfNulls<Piece>(64)

            for (rIdx in 0..7) {
                val rank = 7 - rIdx
                var file = 0
                for (ch in rows[rIdx]) {
                    if (ch.isDigit()) {
                        file += ch.digitToInt()
                    } else {
                        if (file > 7) return null
                        val piece = Piece.fromFenChar(ch) ?: return null
                        board[rank * 8 + file] = piece
                        file++
                    }
                }
                if (file != 8) return null
            }

            val side = if (parts[1] == "b") PieceColor.BLACK else PieceColor.WHITE
            var castle = 0
            val cStr = parts[2]
            if (cStr != "-") {
                if ('K' in cStr) castle = castle or CASTLE_WK
                if ('Q' in cStr) castle = castle or CASTLE_WQ
                if ('k' in cStr) castle = castle or CASTLE_BK
                if ('q' in cStr) castle = castle or CASTLE_BQ
            }
            val ep = if (parts[3] == "-") null else Square.fromAlgebraic(parts[3])
            val half = parts.getOrNull(4)?.toIntOrNull() ?: 0
            val full = parts.getOrNull(5)?.toIntOrNull() ?: 1

            val initialBoard = ChessBoard(board, side, castle, ep, half, full)
            val key = initialBoard.positionKey()
            return ChessBoard(board, side, castle, ep, half, full, mapOf(key to 1))
        }
    }
}
