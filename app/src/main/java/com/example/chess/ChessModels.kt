package com.example.chess

enum class PieceColor {
    WHITE, BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val symbol: Char, val valueCp: Int, val arabicName: String) {
    PAWN('P', 100, "بيدق"),
    KNIGHT('N', 320, "حصان"),
    BISHOP('B', 330, "فيل"),
    ROOK('R', 500, "رخ"),
    QUEEN('Q', 900, "وزير"),
    KING('K', 20000, "ملك")
}

data class Piece(
    val type: PieceType,
    val color: PieceColor
) {
    fun toFenChar(): Char {
        val c = type.symbol
        return if (color == PieceColor.WHITE) c else c.lowercaseChar()
    }

    companion object {
        fun fromFenChar(c: Char): Piece? {
            val color = if (c.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
            val type = when (c.uppercaseChar()) {
                'P' -> PieceType.PAWN
                'N' -> PieceType.KNIGHT
                'B' -> PieceType.BISHOP
                'R' -> PieceType.ROOK
                'Q' -> PieceType.QUEEN
                'K' -> PieceType.KING
                else -> return null
            }
            return Piece(type, color)
        }
    }
}

/**
 * Square index: 0 = a1, 7 = h1, 56 = a8, 63 = h8.
 * rank = index / 8 (0..7 -> '1'..'8')
 * file = index % 8 (0..7 -> 'a'..'h')
 */
@JvmInline
value class Square(val index: Int) {
    val file: Int get() = index % 8
    val rank: Int get() = index / 8

    fun toAlgebraic(): String {
        val f = ('a' + file)
        val r = ('1' + rank)
        return "$f$r"
    }

    companion object {
        fun of(file: Int, rank: Int): Square = Square(rank * 8 + file)

        fun fromAlgebraic(str: String): Square? {
            if (str.length < 2) return null
            val f = str[0] - 'a'
            val r = str[1] - '1'
            if (f !in 0..7 || r !in 0..7) return null
            return of(f, r)
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCapture: Boolean = false,
    val isEnPassant: Boolean = false,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false
) {
    fun toUci(): String {
        val promo = when (promotion) {
            PieceType.QUEEN -> "q"
            PieceType.ROOK -> "r"
            PieceType.BISHOP -> "b"
            PieceType.KNIGHT -> "n"
            else -> ""
        }
        return "${from.toAlgebraic()}${to.toAlgebraic()}$promo"
    }
}

enum class MoveClassification(val arabicLabel: String, val badgeSymbol: String) {
    BOOK("كتاب افتتاحي", "📖"),
    BRILLIANT("مذهلة", "!!"),
    GREAT("عظيمة", "!"),
    BEST("أفضل نقلة", "★"),
    EXCELLENT("ممتازة", "✓"),
    GOOD("جيدة", "✓"),
    INACCURACY("غير دقيقة", "?!"),
    MISTAKE("خطأ", "?"),
    MISSED_WIN("فوز ضائع", "×"),
    BLUNDER("خطأ فادح", "??")
}

enum class GameTermination(val arabicDescription: String) {
    ONGOING("مستمرة"),
    CHECKMATE_WHITE("كش مات — فوز الأبيض"),
    CHECKMATE_BLACK("كش مات — فوز الأسود"),
    STALEMATE("تعادل — خنق الملك"),
    INSUFFICIENT_MATERIAL("تعادل — نقص القطع"),
    FIFTY_MOVE_RULE("تعادل — قاعدة الخمسين نقلة"),
    THREEFOLD_REPETITION("تعادل — تكرار الوضعية ثلاث مرات")
}

data class AnalyzedMove(
    val ply: Int,
    val move: ChessMove,
    val san: String,
    val fenBefore: String,
    val fenAfter: String,
    val evalBeforeCp: Int,
    val evalAfterCp: Int,
    val centipawnLoss: Int,
    val bestMoveUci: String?,
    val bestMoveSan: String?,
    val classification: MoveClassification,
    val isMateScore: Boolean = false,
    val mateIn: Int? = null,
    val secondBestEvalCp: Int? = null,
    val isSacrifice: Boolean = false,
    val isOnlyMove: Boolean = false
)

data class PlayerPerformanceElo(
    val color: PieceColor,
    val estimatedElo: Int,
    val accuracy: Int,
    val avgCpl: Int,
    val moveCount: Int,
    val tierArabic: String,
    val confidenceArabic: String
)

data class PerformanceEloReport(
    val white: PlayerPerformanceElo,
    val black: PlayerPerformanceElo,
    val isProvisional: Boolean
)
