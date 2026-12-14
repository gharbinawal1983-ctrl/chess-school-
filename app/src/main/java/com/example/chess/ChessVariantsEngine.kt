package com.example.chess

import kotlin.math.abs
import kotlin.random.Random

/**
 * تنويعات الشطرنج المدعومة في الحزمة الاحترافية:
 * 1) Chess960 (فشر العشوائي)
 * 2) King of the Hill (ملك التل)
 * 3) Three-check (ثلاث كشات)
 * 4) Antichess (الشطرنج العكسي)
 */
enum class ChessVariant(
    val id: String,
    val arabicName: String,
    val englishName: String,
    val frenchName: String,
    val ruleSummaryArabic: String
) {
    STANDARD(
        id = "standard",
        arabicName = "الشطرنج الكلاسيكي",
        englishName = "Standard Chess",
        frenchName = "Échecs classiques",
        ruleSummaryArabic = "القواعد القياسية المعتمدة من الفيفا الدولية للشطرنج (FIDE)."
    ),
    CHESS960(
        id = "chess960",
        arabicName = "Chess960 (فشر العشوائي)",
        englishName = "Chess960",
        frenchName = "Échecs 960",
        ruleSummaryArabic = "توزيع عشوائي من 960 وضعية بداية (الفيلان على لونين مختلفين والملك بين الرخين) مع التبييت إلى g1/c1."
    ),
    KING_OF_THE_HILL(
        id = "koth",
        arabicName = "ملك التل (King of the Hill)",
        englishName = "King of the Hill",
        frenchName = "Roi de la colline",
        ruleSummaryArabic = "اربح فورًا عبر كش مات أو إيصال ملكك إلى أحد المربعات المركزية الأربعة (d4, e4, d5, e5)."
    ),
    THREE_CHECK(
        id = "three_check",
        arabicName = "ثلاث كشات (Three-check)",
        englishName = "Three-check",
        frenchName = "Trois échecs",
        ruleSummaryArabic = "اربح بالكش مات أو بتوجيه 3 كشات ناجحة لملك الخصم خلال المباراة."
    ),
    ANTICHESS(
        id = "antichess",
        arabicName = "الشطرنج العكسي (Antichess)",
        englishName = "Antichess",
        frenchName = "Qui perd gagne",
        ruleSummaryArabic = "الأكل إجباري دائمًا، لا يوجد كش أو تبييت، ويمكن ترقية البيدق لملك. الفائز هو من يفقد جميع قطعه أو لا يملك نقلة قانونية!"
    );

    fun localizedName(langCode: String): String = when (langCode) {
        "en" -> englishName
        "fr" -> frenchName
        else -> arabicName
    }
}

enum class VariantResult {
    ONGOING,
    WHITE_WINS,
    BLACK_WINS,
    DRAW
}

data class VariantGameState(
    val variant: ChessVariant,
    val board: ChessBoard,
    val chess960Index: Int = 518,
    val whiteRookQueenFile: Int = 0,
    val whiteRookKingFile: Int = 7,
    val blackRookQueenFile: Int = 0,
    val blackRookKingFile: Int = 7,
    val whiteCanCastleK: Boolean = variant != ChessVariant.ANTICHESS,
    val whiteCanCastleQ: Boolean = variant != ChessVariant.ANTICHESS,
    val blackCanCastleK: Boolean = variant != ChessVariant.ANTICHESS,
    val blackCanCastleQ: Boolean = variant != ChessVariant.ANTICHESS,
    val whiteChecksGiven: Int = 0,
    val blackChecksGiven: Int = 0,
    val result: VariantResult = VariantResult.ONGOING,
    val resultReasonArabic: String = ""
)

object ChessVariantsEngine {
    private val HILL_SQUARES = setOf(
        Square.fromAlgebraic("d4")!!,
        Square.fromAlgebraic("e4")!!,
        Square.fromAlgebraic("d5")!!,
        Square.fromAlgebraic("e5")!!
    )

    private val KNIGHT_TABLE = arrayOf(
        intArrayOf(5, 3, 4), intArrayOf(5, 4, 3), intArrayOf(5, 3, 2), intArrayOf(5, 2, 3),
        intArrayOf(5, 4, 1), intArrayOf(5, 1, 4), intArrayOf(5, 2, 1), intArrayOf(5, 1, 2),
        intArrayOf(5, 0, 1), intArrayOf(5, 1, 0)
    )

    /**
     * توليد وضعية Chess960 الرسمية حسب ترقيم Scharnagl (0..959)
     */
    fun generateChess960Fen(index: Int = Random.nextInt(960)): String {
        val id = ((index % 960) + 960) % 960
        val row = CharArray(8) { ' ' }

        // 1) فيل المربعات الفاتحة (b, d, f, h -> 1, 3, 5, 7)
        val lightBishopFile = (id % 4) * 2 + 1
        row[lightBishopFile] = 'B'
        var n = id / 4

        // 2) فيل المربعات الداكنة (a, c, e, g -> 0, 2, 4, 6)
        val darkBishopFile = (n % 4) * 2
        row[darkBishopFile] = 'B'
        n /= 4

        // 3) الوزير في أحد المربعات الستة المتبقية
        val queenPos = n % 6
        n /= 6
        var emptyIdx = 0
        for (f in 0..7) {
            if (row[f] == ' ') {
                if (emptyIdx == queenPos) {
                    row[f] = 'Q'
                    break
                }
                emptyIdx++
            }
        }

        // 4) الحصانان في المربعات الخمسة المتبقية (0..9)
        val knightPair = when (n) {
            0 -> 0 to 1
            1 -> 0 to 2
            2 -> 0 to 3
            3 -> 0 to 4
            4 -> 1 to 2
            5 -> 1 to 3
            6 -> 1 to 4
            7 -> 2 to 3
            8 -> 2 to 4
            else -> 3 to 4
        }
        val remaining5 = (0..7).filter { row[it] == ' ' }
        row[remaining5[knightPair.first]] = 'N'
        row[remaining5[knightPair.second]] = 'N'

        // 5) المتبقي 3 مربعات: رخ - ملك - رخ بالضرورة
        val remaining3 = (0..7).filter { row[it] == ' ' }
        row[remaining3[0]] = 'R'
        row[remaining3[1]] = 'K'
        row[remaining3[2]] = 'R'

        val whiteRank = String(row)
        val blackRank = whiteRank.lowercase()
        return "$blackRank/pppppppp/8/8/8/8/PPPPPPPP/$whiteRank w KQkq - 0 1"
    }

    fun newGame(variant: ChessVariant, chess960Index: Int = Random.nextInt(960)): VariantGameState {
        val fen = if (variant == ChessVariant.CHESS960) {
            generateChess960Fen(chess960Index)
        } else {
            ChessBoard.STARTING_FEN
        }
        val board = ChessBoard.fromFen(fen) ?: ChessBoard.initial()
        val whiteRooks = (0..7).filter { f -> board.pieceAt(f, 0)?.type == PieceType.ROOK }
        val wQ = whiteRooks.firstOrNull() ?: 0
        val wK = whiteRooks.lastOrNull() ?: 7
        val canCastle = variant != ChessVariant.ANTICHESS
        return VariantGameState(
            variant = variant,
            board = board,
            chess960Index = ((chess960Index % 960) + 960) % 960,
            whiteRookQueenFile = wQ,
            whiteRookKingFile = wK,
            blackRookQueenFile = wQ,
            blackRookKingFile = wK,
            whiteCanCastleK = canCastle,
            whiteCanCastleQ = canCastle,
            blackCanCastleK = canCastle,
            blackCanCastleQ = canCastle
        )
    }

    /**
     * استخراج النقلات القانونية حسب قواعد التنويعة المختارة
     */
    fun legalMoves(state: VariantGameState): List<ChessMove> {
        if (state.result != VariantResult.ONGOING) return emptyList()
        return when (state.variant) {
            ChessVariant.ANTICHESS -> generateAntichessMoves(state.board)
            ChessVariant.CHESS960 -> generateChess960Moves(state)
            ChessVariant.STANDARD, ChessVariant.KING_OF_THE_HILL, ChessVariant.THREE_CHECK ->
                state.board.generateLegalMoves()
        }
    }

    private fun generateAntichessMoves(board: ChessBoard): List<ChessMove> {
        val us = board.sideToMove
        val them = us.opposite()
        val pseudo = mutableListOf<ChessMove>()
        val knightOffsets = arrayOf(
            intArrayOf(1, 2), intArrayOf(2, 1), intArrayOf(2, -1), intArrayOf(1, -2),
            intArrayOf(-1, -2), intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, 2)
        )
        val ortho = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
        val diag = arrayOf(intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1))

        fun addPromoAntichess(from: Square, to: Square, isCap: Boolean) {
            pseudo.add(ChessMove(from, to, PieceType.QUEEN, isCapture = isCap))
            pseudo.add(ChessMove(from, to, PieceType.ROOK, isCapture = isCap))
            pseudo.add(ChessMove(from, to, PieceType.BISHOP, isCapture = isCap))
            pseudo.add(ChessMove(from, to, PieceType.KNIGHT, isCapture = isCap))
            // في الشطرنج العكسي يمكن ترقية البيدق إلى ملك أيضًا
            pseudo.add(ChessMove(from, to, PieceType.KING, isCapture = isCap))
        }

        for (idx in 0..63) {
            val piece = board.pieceAt(Square(idx)) ?: continue
            if (piece.color != us) continue
            val from = Square(idx)
            val f = from.file
            val r = from.rank
            when (piece.type) {
                PieceType.PAWN -> {
                    val dir = if (us == PieceColor.WHITE) 1 else -1
                    val startR = if (us == PieceColor.WHITE) 1 else 6
                    val promoR = if (us == PieceColor.WHITE) 7 else 0
                    val r1 = r + dir
                    if (r1 in 0..7 && board.pieceAt(f, r1) == null) {
                        val to1 = Square.of(f, r1)
                        if (r1 == promoR) addPromoAntichess(from, to1, false)
                        else {
                            pseudo.add(ChessMove(from, to1))
                            if (r == startR) {
                                val r2 = r + dir * 2
                                if (board.pieceAt(f, r2) == null) {
                                    pseudo.add(ChessMove(from, Square.of(f, r2)))
                                }
                            }
                        }
                    }
                    for (df in intArrayOf(-1, 1)) {
                        val cf = f + df
                        val cr = r + dir
                        if (cf in 0..7 && cr in 0..7) {
                            val to = Square.of(cf, cr)
                            val target = board.pieceAt(to)
                            if (target != null && target.color == them) {
                                if (cr == promoR) addPromoAntichess(from, to, true)
                                else pseudo.add(ChessMove(from, to, isCapture = true))
                            } else if (board.enPassantSquare == to) {
                                pseudo.add(ChessMove(from, to, isCapture = true, isEnPassant = true))
                            }
                        }
                    }
                }
                PieceType.KNIGHT -> {
                    for (o in knightOffsets) {
                        val nf = f + o[0]
                        val nr = r + o[1]
                        if (nf in 0..7 && nr in 0..7) {
                            val to = Square.of(nf, nr)
                            val target = board.pieceAt(to)
                            if (target == null) pseudo.add(ChessMove(from, to))
                            else if (target.color == them) pseudo.add(ChessMove(from, to, isCapture = true))
                        }
                    }
                }
                PieceType.BISHOP, PieceType.ROOK, PieceType.QUEEN -> {
                    val dirs = when (piece.type) {
                        PieceType.BISHOP -> diag
                        PieceType.ROOK -> ortho
                        else -> diag + ortho
                    }
                    for (d in dirs) {
                        var nf = f + d[0]
                        var nr = r + d[1]
                        while (nf in 0..7 && nr in 0..7) {
                            val to = Square.of(nf, nr)
                            val target = board.pieceAt(to)
                            if (target == null) pseudo.add(ChessMove(from, to))
                            else {
                                if (target.color == them) pseudo.add(ChessMove(from, to, isCapture = true))
                                break
                            }
                            nf += d[0]
                            nr += d[1]
                        }
                    }
                }
                PieceType.KING -> {
                    for (df in -1..1) {
                        for (dr in -1..1) {
                            if (df == 0 && dr == 0) continue
                            val nf = f + df
                            val nr = r + dr
                            if (nf in 0..7 && nr in 0..7) {
                                val to = Square.of(nf, nr)
                                val target = board.pieceAt(to)
                                if (target == null) pseudo.add(ChessMove(from, to))
                                else if (target.color == them) pseudo.add(ChessMove(from, to, isCapture = true))
                            }
                        }
                    }
                }
            }
        }
        // الأكل إجباري إذا توفرت أي نقلة أكل
        val captures = pseudo.filter { it.isCapture }
        return captures.ifEmpty { pseudo }
    }

    private fun generateChess960Moves(state: VariantGameState): List<ChessMove> {
        val board = state.board
        val standardMoves = board.generateLegalMoves()
            .filterNot { it.isCastleKingSide || it.isCastleQueenSide }
            .toMutableList()

        val us = board.sideToMove
        val them = us.opposite()
        val homeRank = if (us == PieceColor.WHITE) 0 else 7
        val kingSq = board.kingSquare(us) ?: return standardMoves
        if (kingSq.rank != homeRank || board.isSquareAttackedBy(kingSq, them)) {
            return standardMoves
        }

        val canK = if (us == PieceColor.WHITE) state.whiteCanCastleK else state.blackCanCastleK
        val canQ = if (us == PieceColor.WHITE) state.whiteCanCastleQ else state.blackCanCastleQ
        val rookKFile = if (us == PieceColor.WHITE) state.whiteRookKingFile else state.blackRookKingFile
        val rookQFile = if (us == PieceColor.WHITE) state.whiteRookQueenFile else state.blackRookQueenFile

        fun canCastle960(rookFile: Int, kingDestFile: Int, rookDestFile: Int): Boolean {
            val rookPiece = board.pieceAt(rookFile, homeRank) ?: return false
            if (rookPiece.color != us || rookPiece.type != PieceType.ROOK) return false

            val minClear = minOf(kingSq.file, rookFile, kingDestFile, rookDestFile)
            val maxClear = maxOf(kingSq.file, rookFile, kingDestFile, rookDestFile)
            for (f in minClear..maxClear) {
                if (f != kingSq.file && f != rookFile && board.pieceAt(f, homeRank) != null) {
                    return false
                }
            }
            val kStep = if (kingDestFile >= kingSq.file) 1 else -1
            var kf = kingSq.file
            while (true) {
                if (board.isSquareAttackedBy(Square.of(kf, homeRank), them)) return false
                if (kf == kingDestFile) break
                kf += kStep
            }
            return true
        }

        if (canK && canCastle960(rookKFile, 6, 5)) {
            val dest = Square.of(6, homeRank)
            if (dest != kingSq) {
                standardMoves.add(ChessMove(kingSq, dest, isCastleKingSide = true))
            }
        }
        if (canQ && canCastle960(rookQFile, 2, 3)) {
            val dest = Square.of(2, homeRank)
            if (dest != kingSq) {
                standardMoves.add(ChessMove(kingSq, dest, isCastleQueenSide = true))
            }
        }
        return standardMoves
    }

    /**
     * تنفيذ النقلة وتحديث حالة التنويعة (بما فيها تبييت 960، عدّاد الكشات، وملك التل)
     */
    fun applyVariantMove(state: VariantGameState, move: ChessMove): VariantGameState {
        val board = state.board
        val us = board.sideToMove
        val movingPiece = board.pieceAt(move.from)

        val nextBoard = if (state.variant == ChessVariant.CHESS960 && (move.isCastleKingSide || move.isCastleQueenSide)) {
            applyChess960CastlingBoard(state, move)
        } else {
            board.applyMove(move)
        }

        // تحديث صلاحيات التبييت
        var wK = state.whiteCanCastleK
        var wQ = state.whiteCanCastleQ
        var bK = state.blackCanCastleK
        var bQ = state.blackCanCastleQ
        if (movingPiece?.type == PieceType.KING) {
            if (us == PieceColor.WHITE) { wK = false; wQ = false } else { bK = false; bQ = false }
        }
        if (move.from == Square.of(state.whiteRookKingFile, 0) || move.to == Square.of(state.whiteRookKingFile, 0)) wK = false
        if (move.from == Square.of(state.whiteRookQueenFile, 0) || move.to == Square.of(state.whiteRookQueenFile, 0)) wQ = false
        if (move.from == Square.of(state.blackRookKingFile, 7) || move.to == Square.of(state.blackRookKingFile, 7)) bK = false
        if (move.from == Square.of(state.blackRookQueenFile, 7) || move.to == Square.of(state.blackRookQueenFile, 7)) bQ = false

        val deliveredCheck = state.variant != ChessVariant.ANTICHESS && nextBoard.isInCheck(nextBoard.sideToMove)
        val newWChecks = state.whiteChecksGiven + if (us == PieceColor.WHITE && deliveredCheck) 1 else 0
        val newBChecks = state.blackChecksGiven + if (us == PieceColor.BLACK && deliveredCheck) 1 else 0

        val intermediate = state.copy(
            board = nextBoard,
            whiteCanCastleK = wK,
            whiteCanCastleQ = wQ,
            blackCanCastleK = bK,
            blackCanCastleQ = bQ,
            whiteChecksGiven = newWChecks,
            blackChecksGiven = newBChecks
        )

        return evaluateVariantTermination(intermediate)
    }

    private fun applyChess960CastlingBoard(state: VariantGameState, move: ChessMove): ChessBoard {
        val board = state.board
        val us = board.sideToMove
        val homeRank = if (us == PieceColor.WHITE) 0 else 7
        val rookFile = if (move.isCastleKingSide) {
            if (us == PieceColor.WHITE) state.whiteRookKingFile else state.blackRookKingFile
        } else {
            if (us == PieceColor.WHITE) state.whiteRookQueenFile else state.blackRookQueenFile
        }
        val kingDestFile = if (move.isCastleKingSide) 6 else 2
        val rookDestFile = if (move.isCastleKingSide) 5 else 3

        val squares = board.copyArray()
        val kingPiece = squares[move.from.index]
        val rookPiece = squares[Square.of(rookFile, homeRank).index]
        squares[move.from.index] = null
        squares[Square.of(rookFile, homeRank).index] = null
        squares[Square.of(kingDestFile, homeRank).index] = kingPiece
        squares[Square.of(rookDestFile, homeRank).index] = rookPiece

        // بناء FEN محدث لحفظ الترتيب الجديد للقطع
        val sb = StringBuilder()
        for (r in 7 downTo 0) {
            var empty = 0
            for (f in 0..7) {
                val p = squares[r * 8 + f]
                if (p == null) empty++
                else {
                    if (empty > 0) { sb.append(empty); empty = 0 }
                    sb.append(p.toFenChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (r > 0) sb.append('/')
        }
        val nextSide = if (us == PieceColor.WHITE) "b" else "w"
        val fen = "$sb $nextSide - - ${board.halfMoveClock + 1} ${if (us == PieceColor.BLACK) board.fullMoveNumber + 1 else board.fullMoveNumber}"
        return ChessBoard.fromFen(fen) ?: board.applyMove(move)
    }

    private fun evaluateVariantTermination(state: VariantGameState): VariantGameState {
        val board = state.board
        return when (state.variant) {
            ChessVariant.KING_OF_THE_HILL -> {
                val wKing = board.kingSquare(PieceColor.WHITE)
                val bKing = board.kingSquare(PieceColor.BLACK)
                when {
                    wKing in HILL_SQUARES -> state.copy(result = VariantResult.WHITE_WINS, resultReasonArabic = "وصل الملك الأبيض إلى قمة التل!")
                    bKing in HILL_SQUARES -> state.copy(result = VariantResult.BLACK_WINS, resultReasonArabic = "وصل الملك الأسود إلى قمة التل!")
                    else -> mapStandardTermination(state)
                }
            }
            ChessVariant.THREE_CHECK -> {
                when {
                    state.whiteChecksGiven >= 3 -> state.copy(result = VariantResult.WHITE_WINS, resultReasonArabic = "فوز الأبيض بتوجيه 3 كشات!")
                    state.blackChecksGiven >= 3 -> state.copy(result = VariantResult.BLACK_WINS, resultReasonArabic = "فوز الأسود بتوجيه 3 كشات!")
                    else -> mapStandardTermination(state)
                }
            }
            ChessVariant.ANTICHESS -> {
                val whitePieces = (0..63).count { board.pieceAt(Square(it))?.color == PieceColor.WHITE }
                val blackPieces = (0..63).count { board.pieceAt(Square(it))?.color == PieceColor.BLACK }
                val legal = generateAntichessMoves(board)
                when {
                    whitePieces == 0 -> state.copy(result = VariantResult.WHITE_WINS, resultReasonArabic = "فاز الأبيض بعد فقدان كل قطعه!")
                    blackPieces == 0 -> state.copy(result = VariantResult.BLACK_WINS, resultReasonArabic = "فاز الأسود بعد فقدان كل قطعه!")
                    legal.isEmpty() -> if (board.sideToMove == PieceColor.WHITE) {
                        state.copy(result = VariantResult.WHITE_WINS, resultReasonArabic = "فاز الأبيض (لا توجد نقلات قانونية له)!")
                    } else {
                        state.copy(result = VariantResult.BLACK_WINS, resultReasonArabic = "فاز الأسود (لا توجد نقلات قانونية له)!")
                    }
                    board.halfMoveClock >= 100 -> state.copy(result = VariantResult.DRAW, resultReasonArabic = "تعادل بقاعدة الخمسين نقلة")
                    else -> state
                }
            }
            ChessVariant.CHESS960 -> {
                val legal = generateChess960Moves(state)
                if (legal.isEmpty()) {
                    if (board.isInCheck()) {
                        if (board.sideToMove == PieceColor.WHITE) {
                            state.copy(result = VariantResult.BLACK_WINS, resultReasonArabic = "كش مات — فوز الأسود")
                        } else {
                            state.copy(result = VariantResult.WHITE_WINS, resultReasonArabic = "كش مات — فوز الأبيض")
                        }
                    } else {
                        state.copy(result = VariantResult.DRAW, resultReasonArabic = "تعادل — خنق الملك")
                    }
                } else {
                    when (board.getTermination()) {
                        GameTermination.FIFTY_MOVE_RULE -> state.copy(result = VariantResult.DRAW, resultReasonArabic = "تعادل — قاعدة الخمسين نقلة")
                        GameTermination.INSUFFICIENT_MATERIAL -> state.copy(result = VariantResult.DRAW, resultReasonArabic = "تعادل — نقص القطع")
                        GameTermination.THREEFOLD_REPETITION -> state.copy(result = VariantResult.DRAW, resultReasonArabic = "تعادل — تكرار الموقف 3 مرات")
                        else -> state
                    }
                }
            }
            ChessVariant.STANDARD -> mapStandardTermination(state)
        }
    }

    private fun mapStandardTermination(state: VariantGameState): VariantGameState {
        return when (val term = state.board.getTermination()) {
            GameTermination.CHECKMATE_WHITE -> state.copy(result = VariantResult.WHITE_WINS, resultReasonArabic = term.arabicDescription)
            GameTermination.CHECKMATE_BLACK -> state.copy(result = VariantResult.BLACK_WINS, resultReasonArabic = term.arabicDescription)
            GameTermination.STALEMATE,
            GameTermination.INSUFFICIENT_MATERIAL,
            GameTermination.FIFTY_MOVE_RULE,
            GameTermination.THREEFOLD_REPETITION -> state.copy(result = VariantResult.DRAW, resultReasonArabic = term.arabicDescription)
            GameTermination.ONGOING -> state
        }
    }

    /**
     * اختيار أفضل نقلة ذكية للمحرك حسب قواعد كل تنويعة
     */
    suspend fun chooseBestVariantMove(state: VariantGameState, uiDepth: Int = 12): Pair<ChessMove?, Int> {
        val legal = legalMoves(state)
        if (legal.isEmpty()) return null to 0

        if (state.variant == ChessVariant.STANDARD || state.variant == ChessVariant.CHESS960) {
            val eval = ChessEngine.evaluatePosition(state.board, uiDepth = uiDepth, timeLimitMs = 450L)
            val best = eval.bestMove?.takeIf { candidate ->
                legal.any { it.from == candidate.from && it.to == candidate.to && it.promotion == candidate.promotion }
            } ?: legal.maxByOrNull { scoreStaticState(applyVariantMove(state, it), state.board.sideToMove) }
            return best to eval.scoreCpWhite
        }

        val us = state.board.sideToMove
        var bestMove = legal.first()
        var bestScore = Int.MIN_VALUE / 2

        for (mv in legal) {
            val next = applyVariantMove(state, mv)
            val sc = if (next.result != VariantResult.ONGOING) {
                scoreTerminal(next.result, us)
            } else {
                val replies = legalMoves(next)
                if (replies.isEmpty()) {
                    scoreStaticState(next, us)
                } else {
                    var worstReply = Int.MAX_VALUE / 2
                    for (r in replies.take(18)) {
                        val afterReply = applyVariantMove(next, r)
                        val replyScore = scoreStaticState(afterReply, us)
                        if (replyScore < worstReply) worstReply = replyScore
                    }
                    worstReply
                }
            }
            if (sc > bestScore) {
                bestScore = sc
                bestMove = mv
            }
        }
        val whitePerspectiveCp = if (us == PieceColor.WHITE) bestScore else -bestScore
        return bestMove to whitePerspectiveCp.coerceIn(-30000, 30000)
    }

    private fun scoreTerminal(result: VariantResult, perspective: PieceColor): Int = when (result) {
        VariantResult.WHITE_WINS -> if (perspective == PieceColor.WHITE) 25000 else -25000
        VariantResult.BLACK_WINS -> if (perspective == PieceColor.BLACK) 25000 else -25000
        VariantResult.DRAW -> 0
        VariantResult.ONGOING -> 0
    }

    private fun scoreStaticState(state: VariantGameState, perspective: PieceColor): Int {
        if (state.result != VariantResult.ONGOING) return scoreTerminal(state.result, perspective)
        val board = state.board
        var materialWhite = 0
        for (i in 0..63) {
            val p = board.pieceAt(Square(i)) ?: continue
            val valCp = when (p.type) {
                PieceType.PAWN -> 100
                PieceType.KNIGHT -> 310
                PieceType.BISHOP -> 330
                PieceType.ROOK -> 500
                PieceType.QUEEN -> 900
                PieceType.KING -> if (state.variant == ChessVariant.ANTICHESS) 150 else 0
            }
            materialWhite += if (p.color == PieceColor.WHITE) valCp else -valCp
        }

        val bonusWhite = when (state.variant) {
            ChessVariant.ANTICHESS -> {
                // في الشطرنج العكسي، قلة القطع ميزة!
                -materialWhite
            }
            ChessVariant.KING_OF_THE_HILL -> {
                val wk = board.kingSquare(PieceColor.WHITE)
                val bk = board.kingSquare(PieceColor.BLACK)
                val wDist = wk?.let { abs(it.file * 2 - 7) + abs(it.rank * 2 - 7) } ?: 10
                val bDist = bk?.let { abs(it.file * 2 - 7) + abs(it.rank * 2 - 7) } ?: 10
                materialWhite + (bDist - wDist) * 35
            }
            ChessVariant.THREE_CHECK -> {
                materialWhite + (state.whiteChecksGiven - state.blackChecksGiven) * 180
            }
            else -> materialWhite
        }
        return if (perspective == PieceColor.WHITE) bonusWhite else -bonusWhite
    }
}
