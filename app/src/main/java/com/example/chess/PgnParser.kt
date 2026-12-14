package com.example.chess

data class ParsedPgnGame(
    val headers: Map<String, String>,
    val initialFen: String,
    val moves: List<Pair<ChessMove, String>>, // move + SAN
    val result: String
) {
    val white: String get() = headers["White"] ?: "الأبيض"
    val black: String get() = headers["Black"] ?: "الأسود"
    val whiteElo: String get() = headers["WhiteElo"] ?: "?"
    val blackElo: String get() = headers["BlackElo"] ?: "?"
    val eco: String get() = headers["ECO"] ?: ""
    val opening: String get() = headers["Opening"] ?: headers["ECOUrl"]?.substringAfterLast("/")?.replace("-", " ") ?: ""
    val date: String get() = headers["UTCDate"] ?: headers["Date"] ?: ""
}

object PgnParser {
    private val headerRegex = Regex("""\[([A-Za-z0-9_]+)\s+"([^"]*)"\]""")

    fun parse(pgn: String): ParsedPgnGame? {
        if (pgn.isBlank()) return null
        val headers = LinkedHashMap<String, String>()
        val bodyBuilder = StringBuilder()

        for (line in pgn.lines()) {
            val trimmed = line.trim()
            if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                val match = headerRegex.matchEntire(trimmed)
                if (match != null) {
                    headers[match.groupValues[1]] = match.groupValues[2]
                }
            } else if (trimmed.isNotEmpty()) {
                bodyBuilder.append(trimmed).append(' ')
            }
        }

        val initialFen = headers["FEN"] ?: ChessBoard.STARTING_FEN
        var board = ChessBoard.fromFen(initialFen) ?: return null

        val stripped = stripCommentsAndVariations(bodyBuilder.toString())
        val tokens = stripped.split(Regex("\\s+")).filter { it.isNotBlank() }

        val moves = mutableListOf<Pair<ChessMove, String>>()
        var result = headers["Result"] ?: "*"

        for (rawToken in tokens) {
            var token = rawToken
            // Strip move numbers like "1.", "12...", "1.e4"
            if (token.matches(Regex("""^\d+\.+$"""))) continue
            if (token.matches(Regex("""^\d+\.\.\.?.+"""))) {
                token = token.replaceFirst(Regex("""^\d+\.+"""), "")
            }
            if (token.startsWith("$")) continue // NAG
            if (token == "1-0" || token == "0-1" || token == "1/2-1/2" || token == "*") {
                result = token
                break
            }
            val move = board.parseSan(token) ?: break
            val san = board.moveToSan(move)
            board = board.applyMove(move)
            moves.add(move to san)
        }

        return ParsedPgnGame(
            headers = headers,
            initialFen = initialFen,
            moves = moves,
            result = result
        )
    }

    fun exportPgn(
        white: String,
        black: String,
        result: String,
        moves: List<String>,
        initialFen: String = ChessBoard.STARTING_FEN
    ): String {
        val sb = StringBuilder()
        sb.appendLine("""[Event "مدرسة الشطرنج"]""")
        sb.appendLine("""[White "$white"]""")
        sb.appendLine("""[Black "$black"]""")
        sb.appendLine("""[Result "$result"]""")
        if (initialFen != ChessBoard.STARTING_FEN) {
            sb.appendLine("""[FEN "$initialFen"]""")
        }
        sb.appendLine()
        for (i in moves.indices) {
            if (i % 2 == 0) {
                sb.append("${i / 2 + 1}. ")
            }
            sb.append(moves[i]).append(' ')
        }
        sb.append(result)
        return sb.toString()
    }

    private fun stripCommentsAndVariations(input: String): String {
        val out = StringBuilder(input.length)
        var inBrace = false
        var parenDepth = 0
        for (ch in input) {
            when {
                inBrace -> if (ch == '}') inBrace = false
                ch == '{' -> inBrace = true
                ch == '(' -> parenDepth++
                ch == ')' -> if (parenDepth > 0) parenDepth--
                parenDepth == 0 -> out.append(ch)
            }
        }
        return out.toString()
    }
}
