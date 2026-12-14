package com.example.data.remote

import com.example.chess.ChessBoard
import com.example.chess.PgnParser
import com.example.data.local.AiProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class ImportedGameItem(
    val source: String,
    val whiteName: String,
    val blackName: String,
    val whiteElo: String,
    val blackElo: String,
    val result: String,
    val timeControl: String,
    val eco: String,
    val openingName: String,
    val pgn: String,
    val dateLabel: String
)

data class ExplorerMoveStat(
    val uci: String,
    val san: String,
    val whiteWins: Long,
    val draws: Long,
    val blackWins: Long,
    val averageRating: Int
) {
    val totalGames: Long get() = whiteWins + draws + blackWins
}

data class OpeningExplorerResult(
    val eco: String,
    val openingName: String,
    val whiteWins: Long,
    val draws: Long,
    val blackWins: Long,
    val moves: List<ExplorerMoveStat>
)

data class RemotePuzzleData(
    val id: String,
    val fen: String,
    val solutionUci: List<String>,
    val rating: Int,
    val themes: List<String>
)

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val arabicMessage: String) : ApiResult<Nothing>()
}

class ChessApiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val userAgent = "ChessSchoolArabic/1.0 (Android; contact: support@chessschool.local)"

    suspend fun fetchChessComGames(username: String): ApiResult<List<ImportedGameItem>> =
        withContext(Dispatchers.IO) {
            val cleanUser = username.trim().lowercase()
            if (cleanUser.isEmpty()) {
                return@withContext ApiResult.Error("يرجى إدخال اسم المستخدم في Chess.com.")
            }
            try {
                val encUser = URLEncoder.encode(cleanUser, "UTF-8")
                val archivesReq = Request.Builder()
                    .url("https://api.chess.com/pub/player/$encUser/games/archives")
                    .header("User-Agent", userAgent)
                    .build()

                val archivesJson = client.newCall(archivesReq).execute().use { resp ->
                    if (resp.code == 404) {
                        return@withContext ApiResult.Error("لم يتم العثور على اللاعب \"$cleanUser\" في Chess.com.")
                    }
                    if (resp.code == 429) {
                        return@withContext ApiResult.Error("تم تجاوز حد الطلبات في Chess.com، حاول بعد قليل.")
                    }
                    if (!resp.isSuccessful) {
                        return@withContext ApiResult.Error("تعذر الاتصال بخادم Chess.com (رمز ${resp.code}).")
                    }
                    resp.body?.string() ?: ""
                }

                val archivesArr = JSONObject(archivesJson).optJSONArray("archives")
                if (archivesArr == null || archivesArr.length() == 0) {
                    return@withContext ApiResult.Error("لا توجد مباريات محفوظة لهذا الحساب في Chess.com.")
                }

                // Fetch latest 1-2 monthly archives up to 15 games
                val collected = mutableListOf<ImportedGameItem>()
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)

                for (idx in (archivesArr.length() - 1) downTo maxOf(0, archivesArr.length() - 2)) {
                    val archiveUrl = archivesArr.getString(idx)
                    val gamesReq = Request.Builder()
                        .url(archiveUrl)
                        .header("User-Agent", userAgent)
                        .build()
                    val gamesJson = client.newCall(gamesReq).execute().use { resp ->
                        if (!resp.isSuccessful) return@use ""
                        resp.body?.string() ?: ""
                    }
                    if (gamesJson.isBlank()) continue
                    val gamesArr = JSONObject(gamesJson).optJSONArray("games") ?: continue
                    for (gIdx in (gamesArr.length() - 1) downTo 0) {
                        val obj = gamesArr.getJSONObject(gIdx)
                        if (obj.optString("rules", "chess") != "chess") continue
                        val pgn = obj.optString("pgn", "")
                        if (pgn.isBlank()) continue

                        val whiteObj = obj.optJSONObject("white")
                        val blackObj = obj.optJSONObject("black")
                        val whiteName = whiteObj?.optString("username", "الأبيض") ?: "الأبيض"
                        val blackName = blackObj?.optString("username", "الأسود") ?: "الأسود"
                        val whiteElo = whiteObj?.optInt("rating", 0)?.takeIf { it > 0 }?.toString() ?: "?"
                        val blackElo = blackObj?.optInt("rating", 0)?.takeIf { it > 0 }?.toString() ?: "?"
                        val parsed = PgnParser.parse(pgn)
                        val endSec = obj.optLong("end_time", 0L)
                        val dateLabel = if (endSec > 0L) sdf.format(Date(endSec * 1000L)) else parsed?.date.orEmpty()

                        collected.add(
                            ImportedGameItem(
                                source = "Chess.com",
                                whiteName = whiteName,
                                blackName = blackName,
                                whiteElo = whiteElo,
                                blackElo = blackElo,
                                result = parsed?.result ?: "*",
                                timeControl = translateTimeClass(obj.optString("time_class", "")),
                                eco = parsed?.eco.orEmpty(),
                                openingName = parsed?.opening.orEmpty(),
                                pgn = pgn,
                                dateLabel = dateLabel
                            )
                        )
                        if (collected.size >= 15) break
                    }
                    if (collected.size >= 15) break
                }

                if (collected.isEmpty()) {
                    ApiResult.Error("لم يتم العثور على مباريات شطرنج قياسية لهذا الحساب.")
                } else {
                    ApiResult.Success(collected)
                }
            } catch (_: IOException) {
                ApiResult.Error("تعذر الاتصال بالإنترنت. تحقق من الشبكة وحاول مجددًا.")
            } catch (_: Exception) {
                ApiResult.Error("حدث خطأ أثناء قراءة بيانات Chess.com.")
            }
        }

    suspend fun fetchLichessGames(username: String): ApiResult<List<ImportedGameItem>> =
        withContext(Dispatchers.IO) {
            val cleanUser = username.trim()
            if (cleanUser.isEmpty()) {
                return@withContext ApiResult.Error("يرجى إدخال اسم المستخدم في Lichess.")
            }
            try {
                val encUser = URLEncoder.encode(cleanUser, "UTF-8")
                val url = "https://lichess.org/api/games/user/$encUser?max=15&pgnInJson=true&opening=true&perfType=ultraBullet,bullet,blitz,rapid,classical"
                val req = Request.Builder()
                    .url(url)
                    .header("Accept", "application/x-ndjson")
                    .header("User-Agent", userAgent)
                    .build()

                val bodyStr = client.newCall(req).execute().use { resp ->
                    if (resp.code == 404) {
                        return@withContext ApiResult.Error("لم يتم العثور على اللاعب \"$cleanUser\" في Lichess.")
                    }
                    if (resp.code == 429) {
                        return@withContext ApiResult.Error("تم تجاوز حد الطلبات في Lichess، حاول بعد دقيقة.")
                    }
                    if (!resp.isSuccessful) {
                        return@withContext ApiResult.Error("تعذر الاتصال بخادم Lichess (رمز ${resp.code}).")
                    }
                    resp.body?.string() ?: ""
                }

                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val games = mutableListOf<ImportedGameItem>()
                for (line in bodyStr.lines()) {
                    if (line.isBlank()) continue
                    val obj = JSONObject(line)
                    val pgn = obj.optString("pgn", "")
                    if (pgn.isBlank()) continue

                    val players = obj.optJSONObject("players")
                    val whiteObj = players?.optJSONObject("white")
                    val blackObj = players?.optJSONObject("black")
                    val whiteName = whiteObj?.optJSONObject("user")?.optString("name")
                        ?: whiteObj?.optString("name") ?: "الأبيض"
                    val blackName = blackObj?.optJSONObject("user")?.optString("name")
                        ?: blackObj?.optString("name") ?: "الأسود"
                    val whiteElo = whiteObj?.optInt("rating", 0)?.takeIf { it > 0 }?.toString() ?: "?"
                    val blackElo = blackObj?.optInt("rating", 0)?.takeIf { it > 0 }?.toString() ?: "?"

                    val winner = obj.optString("winner", "")
                    val result = when (winner) {
                        "white" -> "1-0"
                        "black" -> "0-1"
                        else -> "1/2-1/2"
                    }
                    val openingObj = obj.optJSONObject("opening")
                    val createdAt = obj.optLong("createdAt", 0L)
                    val dateLabel = if (createdAt > 0L) sdf.format(Date(createdAt)) else ""

                    games.add(
                        ImportedGameItem(
                            source = "Lichess",
                            whiteName = whiteName,
                            blackName = blackName,
                            whiteElo = whiteElo,
                            blackElo = blackElo,
                            result = result,
                            timeControl = translateTimeClass(obj.optString("speed", "")),
                            eco = openingObj?.optString("eco", "") ?: "",
                            openingName = openingObj?.optString("name", "") ?: "",
                            pgn = pgn,
                            dateLabel = dateLabel
                        )
                    )
                }

                if (games.isEmpty()) {
                    ApiResult.Error("لا توجد مباريات متاحة لهذا الحساب في Lichess.")
                } else {
                    ApiResult.Success(games)
                }
            } catch (_: IOException) {
                ApiResult.Error("تعذر الاتصال بالإنترنت. تحقق من الشبكة وحاول مجددًا.")
            } catch (_: Exception) {
                ApiResult.Error("حدث خطأ أثناء قراءة مباريات Lichess.")
            }
        }

    suspend fun fetchOpeningExplorer(fen: String, mastersMode: Boolean): ApiResult<OpeningExplorerResult> =
        withContext(Dispatchers.IO) {
            try {
                val encFen = URLEncoder.encode(fen, "UTF-8")
                val url = if (mastersMode) {
                    "https://explorer.lichess.ovh/masters?fen=$encFen&topGames=0"
                } else {
                    "https://explorer.lichess.ovh/lichess?fen=$encFen&speeds=blitz,rapid,classical&ratings=1600,1800,2000,2200&topGames=0"
                }
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .build()

                val jsonStr = client.newCall(req).execute().use { resp ->
                    if (resp.code == 429) {
                        return@withContext ApiResult.Error("طلبات كثيرة لمستكشف الافتتاحيات، انتظر ثوانٍ.")
                    }
                    if (!resp.isSuccessful) {
                        return@withContext ApiResult.Error("تعذر تحميل بيانات الافتتاحية (${resp.code}).")
                    }
                    resp.body?.string() ?: ""
                }

                val obj = JSONObject(jsonStr)
                val openingObj = obj.optJSONObject("opening")
                val movesArr = obj.optJSONArray("moves") ?: JSONArray()
                val moves = mutableListOf<ExplorerMoveStat>()
                for (i in 0 until minOf(movesArr.length(), 10)) {
                    val m = movesArr.getJSONObject(i)
                    moves.add(
                        ExplorerMoveStat(
                            uci = m.optString("uci"),
                            san = m.optString("san"),
                            whiteWins = m.optLong("white", 0L),
                            draws = m.optLong("draws", 0L),
                            blackWins = m.optLong("black", 0L),
                            averageRating = m.optInt("averageRating", 0)
                        )
                    )
                }

                ApiResult.Success(
                    OpeningExplorerResult(
                        eco = openingObj?.optString("eco", "") ?: "",
                        openingName = openingObj?.optString("name", "") ?: "",
                        whiteWins = obj.optLong("white", 0L),
                        draws = obj.optLong("draws", 0L),
                        blackWins = obj.optLong("black", 0L),
                        moves = moves
                    )
                )
            } catch (_: IOException) {
                ApiResult.Error("لا يوجد اتصال بالإنترنت لتحميل شجرة Lichess.")
            } catch (_: Exception) {
                ApiResult.Error("تعذر قراءة بيانات مستكشف الافتتاحيات.")
            }
        }

    suspend fun fetchLichessDailyPuzzle(): ApiResult<RemotePuzzleData> =
        withContext(Dispatchers.IO) {
            try {
                val req = Request.Builder()
                    .url("https://lichess.org/api/puzzle/daily")
                    .header("User-Agent", userAgent)
                    .build()

                val jsonStr = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        return@withContext ApiResult.Error("تعذر جلب لغز اليوم من Lichess (${resp.code}).")
                    }
                    resp.body?.string() ?: ""
                }

                val root = JSONObject(jsonStr)
                val gamePgn = root.getJSONObject("game").getString("pgn")
                val puzzle = root.getJSONObject("puzzle")
                val id = puzzle.getString("id")
                val rating = puzzle.optInt("rating", 1500)
                val initialPly = puzzle.optInt("initialPly", 0)
                val solArr = puzzle.getJSONArray("solution")
                val solution = List(solArr.length()) { solArr.getString(it) }
                val themesArr = puzzle.optJSONArray("themes") ?: JSONArray()
                val themes = List(themesArr.length()) { themesArr.getString(it) }

                val parsed = PgnParser.parse(gamePgn)
                    ?: return@withContext ApiResult.Error("تعذر تحليل وضعية لغز اليوم.")

                val firstSol = solution.firstOrNull()
                    ?: return@withContext ApiResult.Error("لغز غير مكتمل.")

                // Determine exact board where firstSol is legal (initialPly + 1 or initialPly)
                var boardA = ChessBoard.fromFen(parsed.initialFen) ?: ChessBoard.initial()
                val limitA = minOf(initialPly + 1, parsed.moves.size)
                for (i in 0 until limitA) {
                    boardA = boardA.applyMove(parsed.moves[i].first)
                }

                val chosenBoard = if (boardA.applyUciMove(firstSol) != null) {
                    boardA
                } else {
                    var boardB = ChessBoard.fromFen(parsed.initialFen) ?: ChessBoard.initial()
                    val limitB = minOf(initialPly, parsed.moves.size)
                    for (i in 0 until limitB) {
                        boardB = boardB.applyMove(parsed.moves[i].first)
                    }
                    boardB
                }

                if (chosenBoard.applyUciMove(firstSol) == null) {
                    return@withContext ApiResult.Error("تعذر مطابقة حل لغز اليوم مع الرقعة.")
                }

                ApiResult.Success(
                    RemotePuzzleData(
                        id = id,
                        fen = chosenBoard.toFen(),
                        solutionUci = solution,
                        rating = rating,
                        themes = themes
                    )
                )
            } catch (_: IOException) {
                ApiResult.Error("تعذر الاتصال لجلب لغز اليوم — تم استخدام الألغاز المحلية.")
            } catch (_: Exception) {
                ApiResult.Error("تعذر تحميل لغز اليوم من Lichess.")
            }
        }

    suspend fun explainMoveWithUserAiKey(
        provider: AiProvider,
        apiKey: String,
        fenBefore: String,
        playedSan: String,
        bestSan: String,
        evalLabel: String
    ): ApiResult<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext ApiResult.Error("يرجى إدخال مفتاح API في الإعدادات لتفعيل التفسير الذكي.")
        }
        val prompt = """
            أنت مدرب شطرنج خبير. اشرح في جملة عربية واحدة واضحة ومختصرة لماذا كانت النقلة ($playedSan) بهذا التقييم ($evalLabel) وما فكرة النقلة الأفضل ($bestSan) في الوضعية FEN: $fenBefore.
            اكتب جملة واحدة فقط بالعربية الفصحى المبسطة بدون مقدمات.
        """.trimIndent()

        try {
            val mediaType = "application/json; charset=utf-8".toMediaType()
            when (provider) {
                AiProvider.GEMINI -> {
                    val bodyJson = JSONObject().apply {
                        put("contents", JSONArray().apply {
                            put(JSONObject().apply {
                                put("parts", JSONArray().apply {
                                    put(JSONObject().apply { put("text", prompt) })
                                })
                            })
                        })
                    }
                    val req = Request.Builder()
                        .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${apiKey.trim()}")
                        .post(bodyJson.toString().toRequestBody(mediaType))
                        .build()

                    val respStr = client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            return@withContext ApiResult.Error("فشل اتصال Gemini (رمز ${resp.code}). تحقق من صلاحية المفتاح.")
                        }
                        resp.body?.string() ?: ""
                    }
                    val text = JSONObject(respStr)
                        .optJSONArray("candidates")
                        ?.optJSONObject(0)
                        ?.optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?.optJSONObject(0)
                        ?.optString("text", "")
                        ?.trim()
                    if (text.isNullOrBlank()) ApiResult.Error("لم يرجع النموذج تفسيرًا.")
                    else ApiResult.Success(text)
                }

                AiProvider.DEEPSEEK -> {
                    val bodyJson = JSONObject().apply {
                        put("model", "deepseek-chat")
                        put("messages", JSONArray().apply {
                            put(JSONObject().apply {
                                put("role", "user")
                                put("content", prompt)
                            })
                        })
                        put("max_tokens", 140)
                    }
                    val req = Request.Builder()
                        .url("https://api.deepseek.com/chat/completions")
                        .header("Authorization", "Bearer ${apiKey.trim()}")
                        .post(bodyJson.toString().toRequestBody(mediaType))
                        .build()

                    val respStr = client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            return@withContext ApiResult.Error("فشل اتصال DeepSeek (رمز ${resp.code}). تحقق من صلاحية المفتاح.")
                        }
                        resp.body?.string() ?: ""
                    }
                    val text = JSONObject(respStr)
                        .optJSONArray("choices")
                        ?.optJSONObject(0)
                        ?.optJSONObject("message")
                        ?.optString("content", "")
                        ?.trim()
                    if (text.isNullOrBlank()) ApiResult.Error("لم يرجع DeepSeek تفسيرًا.")
                    else ApiResult.Success(text)
                }
            }
        } catch (_: IOException) {
            ApiResult.Error("تعذر الاتصال بخدمة الذكاء الاصطناعي، تحقق من الشبكة.")
        } catch (_: Exception) {
            ApiResult.Error("حدث خطأ أثناء طلب التفسير الذكي.")
        }
    }

    private fun translateTimeClass(tc: String): String = when (tc.lowercase()) {
        "bullet", "ultrabullet" -> "طلقة"
        "blitz" -> "خاطف"
        "rapid" -> "سريع"
        "classical", "daily" -> "كلاسيكي"
        else -> tc.ifBlank { "قياسي" }
    }
}
