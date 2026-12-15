package com.example.data.remote

import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.EngineEvaluation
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
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit

data class CloudEvalPvLine(
    val pvNumber: Int,
    val scoreCpWhite: Int,
    val mateMoves: Int?,
    val firstUci: String,
    val movesLine: String
)

data class CloudEvalResponse(
    val depth: Int,
    val knodes: Long,
    val primaryEval: EngineEvaluation,
    val pvs: List<CloudEvalPvLine>
)

data class EngineComparisonSnapshot(
    val fen: String,
    val primaryNameArabic: String,
    val primaryEval: EngineEvaluation,
    val secondaryNameArabic: String,
    val secondaryEval: EngineEvaluation?,
    val secondaryAvailable: Boolean,
    val noticeArabic: String?,
    val centipawnDiff: Int,
    val hasStrongDisagreement: Boolean
)

/**
 * Interface ready for future mobile LC0 (Leela Chess Zero) FFI/TFLite integration.
 */
interface SecondaryEngineAdapter {
    val engineNameArabic: String
    fun isAvailable(): Boolean
    suspend fun evaluate(board: ChessBoard, depth: Int): EngineEvaluation?
}

class MobileLc0PlaceholderAdapter : SecondaryEngineAdapter {
    override val engineNameArabic: String = "ليلا تشيس زيرو (LC0)"
    override fun isAvailable(): Boolean = false

    // TODO: Wire native Lc0 neural weights via JNI/ONNX when bundled for Android.
    override suspend fun evaluate(board: ChessBoard, depth: Int): EngineEvaluation? = null
}

data class MasterBroadcastGame(
    val id: String,
    val tournamentArabic: String,
    val roundTitle: String,
    val whiteName: String,
    val blackName: String,
    val result: String,
    val pgn: String
)

class AdvancedRemoteServices(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    private val userAgent = "ChessSchoolArabic/2.0 (Android)"
    private val cloudCache = ConcurrentHashMap<String, Pair<Long, CloudEvalResponse>>()
    private val cloudCacheOrder = ConcurrentLinkedQueue<String>()

    suspend fun fetchLichessCloudEval(fen: String, multiPv: Int = 3): ApiResult<CloudEvalResponse> =
        withContext(Dispatchers.IO) {
            val cacheKey = "$fen|$multiPv"
            val now = System.currentTimeMillis()
            cloudCache[cacheKey]?.let { (ts, cached) ->
                if (now - ts < 5 * 60_000L) {
                    return@withContext ApiResult.Success(cached)
                }
            }
            try {
                val encFen = URLEncoder.encode(fen, "UTF-8")
                val url = "https://lichess.org/api/cloud-eval?fen=$encFen&multiPv=$multiPv"
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .build()

                val body = client.newCall(req).execute().use { resp ->
                    if (resp.code == 404) {
                        return@withContext ApiResult.Error("الوضعية غير مخزنة في السحابة — تم استخدام المحرك المحلي.")
                    }
                    if (!resp.isSuccessful) {
                        return@withContext ApiResult.Error("تعذر الاتصال بالمحرك السحابي (${resp.code}).")
                    }
                    resp.body?.string().orEmpty()
                }

                val root = JSONObject(body)
                val depth = root.optInt("depth", 20)
                val knodes = root.optLong("knodes", 0L)
                val pvsArr = root.optJSONArray("pvs") ?: JSONArray()
                val board = ChessBoard.fromFen(fen)
                val pvs = mutableListOf<CloudEvalPvLine>()

                for (i in 0 until pvsArr.length()) {
                    val item = pvsArr.getJSONObject(i)
                    val movesStr = item.optString("moves", "").trim()
                    val firstUci = movesStr.split(' ').firstOrNull().orEmpty()
                    val mate = if (item.has("mate") && !item.isNull("mate")) item.optInt("mate") else null
                    val cp = if (item.has("cp") && !item.isNull("cp")) {
                        item.optInt("cp")
                    } else if (mate != null) {
                        if (mate > 0) 30000 - mate else -30000 - mate
                    } else 0
                    pvs.add(
                        CloudEvalPvLine(
                            pvNumber = i + 1,
                            scoreCpWhite = cp,
                            mateMoves = mate,
                            firstUci = firstUci,
                            movesLine = movesStr
                        )
                    )
                }

                val top = pvs.firstOrNull()
                    ?: return@withContext ApiResult.Error("لم يرجع المحرك السحابي خطوطًا.")

                val bestMove = if (board != null && top.firstUci.length >= 4) {
                    board.applyUciMove(top.firstUci)?.second
                } else null

                val eval = EngineEvaluation(
                    scoreCpWhite = top.scoreCpWhite,
                    isMate = top.mateMoves != null,
                    mateInMoves = top.mateMoves,
                    bestMove = bestMove,
                    bestMoveSan = if (board != null && bestMove != null) board.moveToSan(bestMove) else top.firstUci,
                    pvSan = top.movesLine.split(' ').take(5),
                    depthReached = depth
                )
                val responseObj = CloudEvalResponse(depth, knodes, eval, pvs)
                if (cloudCache.putIfAbsent(cacheKey, now to responseObj) == null) {
                    cloudCacheOrder.add(cacheKey)
                    while (cloudCache.size > 256) {
                        val oldest = cloudCacheOrder.poll() ?: break
                        cloudCache.remove(oldest)
                    }
                } else {
                    cloudCache[cacheKey] = now to responseObj
                }
                ApiResult.Success(responseObj)
            } catch (_: IOException) {
                ApiResult.Error("تعذر الاتصال بالمحرك السحابي — التحويل للمحرك المحلي.")
            } catch (_: Exception) {
                ApiResult.Error("خطأ في قراءة تقييم السحابة.")
            }
        }

    suspend fun evaluateWithOptionalCloud(
        board: ChessBoard,
        localDepth: Int,
        useCloud: Boolean,
        isOffline: Boolean,
        multiPv: Int = 3
    ): Pair<EngineEvaluation, Boolean> { // eval to isCloudSource
        if (useCloud && !isOffline) {
            val cloud = fetchLichessCloudEval(board.toFen(), multiPv = multiPv)
            if (cloud is ApiResult.Success) {
                val baseEval = cloud.data.primaryEval
                val pvLines = cloud.data.pvs.map { pv ->
                    val sanTokens = mutableListOf<String>()
                    var cur = board
                    for (uciToken in pv.movesLine.split(' ').take(5)) {
                        val applied = cur.applyUciMove(uciToken) ?: break
                        sanTokens.add(cur.moveToSan(applied.second))
                        cur = applied.first
                    }
                    val firstSan = sanTokens.firstOrNull() ?: pv.firstUci
                    com.example.chess.EnginePvLine(
                        rank = pv.pvNumber,
                        scoreCpWhite = pv.scoreCpWhite,
                        isMate = pv.mateMoves != null,
                        mateInMoves = pv.mateMoves,
                        firstMoveSan = firstSan,
                        firstMoveUci = pv.firstUci,
                        lineSan = if (sanTokens.isNotEmpty()) sanTokens else listOf(pv.firstUci)
                    )
                }
                return baseEval.copy(topLines = pvLines) to true
            }
        }
        return ChessEngine.evaluateMultiPv(
            board = board,
            uiDepth = localDepth,
            multiPv = multiPv,
            timeLimitMs = 460L
        ) to false
    }

    suspend fun compareEngines(
        board: ChessBoard,
        localDepth: Int,
        isOffline: Boolean,
        lc0Adapter: SecondaryEngineAdapter = MobileLc0PlaceholderAdapter()
    ): EngineComparisonSnapshot {
        val stockfishEval = ChessEngine.evaluatePosition(board, uiDepth = localDepth, timeLimitMs = 480L)
        val lc0Eval = if (lc0Adapter.isAvailable()) lc0Adapter.evaluate(board, localDepth) else null
        if (lc0Eval != null) {
            val diff = kotlin.math.abs(stockfishEval.scoreCpWhite - lc0Eval.scoreCpWhite)
            return EngineComparisonSnapshot(
                fen = board.toFen(),
                primaryNameArabic = "المحرك المحلي (Stockfish-style)",
                primaryEval = stockfishEval,
                secondaryNameArabic = lc0Adapter.engineNameArabic,
                secondaryEval = lc0Eval,
                secondaryAvailable = true,
                noticeArabic = null,
                centipawnDiff = diff,
                hasStrongDisagreement = diff > 50
            )
        }

        // Compare against Lichess Cloud Eval (multi-depth Stockfish 16 NNUE) when online; explain LC0 status
        val cloudSuccess = if (!isOffline) fetchLichessCloudEval(board.toFen(), multiPv = 1) as? ApiResult.Success else null
        val secondaryEval = cloudSuccess?.data?.primaryEval
        val diff = if (secondaryEval != null) {
            kotlin.math.abs(stockfishEval.scoreCpWhite - secondaryEval.scoreCpWhite)
        } else 0
        val notice = buildString {
            append("تنبيه: نسخة ليلا تشيس زيرو (LC0) للأجهزة المحمولة غير مدمجة حاليًا؛ تم إبقاء الواجهة البرمجية جاهزة للتكامل المستقبلي.")
            if (secondaryEval != null) {
                append(" يتم حاليًا عرض مقارنة مع المحرك السحابي عالي العمق.")
            }
        }
        return EngineComparisonSnapshot(
            fen = board.toFen(),
            primaryNameArabic = "المحرك المحلي (عمق $localDepth)",
            primaryEval = stockfishEval,
            secondaryNameArabic = if (secondaryEval != null) "المحرك السحابي (عمق ${cloudSuccess.data.depth})" else "ليلا تشيس زيرو (LC0)",
            secondaryEval = secondaryEval,
            secondaryAvailable = secondaryEval != null,
            noticeArabic = notice,
            centipawnDiff = diff,
            hasStrongDisagreement = secondaryEval != null && diff > 50
        )
    }

    suspend fun askChessCoach(
        provider: AiProvider,
        apiKey: String,
        fen: String,
        recentMovesSan: List<String>,
        engineBestSan: String,
        evalText: String,
        userQuestionArabic: String
    ): AiExplanationResult = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isEmpty()) return@withContext AiExplanationResult.MissingKeyOrDisabled

        val lower = userQuestionArabic.lowercase()
        val chessHints = listOf(
            "شطرنج", "نقل", "ملك", "وزير", "رخ", "فيل", "حصان", "بيدق", "خط", "موقف",
            "افتتاح", "نهاية", "تكتيك", "مات", "كش", "تبييت", "أفضل", "لماذا", "خطأ", "تقييم", "رقعة"
        )
        val looksChessRelated = chessHints.any { lower.contains(it) } || userQuestionArabic.length <= 24
        if (!looksChessRelated && (lower.contains("طبخ") || lower.contains("برمج") || lower.contains("طقس") || lower.contains("سياس"))) {
            return@withContext AiExplanationResult.Error(
                "أعتذر، أنا مدرب شطرنج مخصص للإجابة فقط عن أسئلة الشطرنج والوضعية الحالية."
            )
        }

        val systemPrompt = """
            أنت مدرب شطرنج عربي محترف. أجب فقط عن الأسئلة المتعلقة بالشطرنج والوضعية الحالية.
            إذا كان السؤال خارج نطاق الشطرنج، اعتذر بأدب بالعربية واطلب أن يقتصر السؤال على الشطرنج.
            اجعل إجابتك عربية واضحة ومباشرة ومفيدة عمليًا للاعب.
        """.trimIndent()

        val userPrompt = """
            الوضعية الحالية (FEN): $fen
            آخر النقلات: ${recentMovesSan.takeLast(8).joinToString(" ")}
            تقييم المحرك: $evalText | أفضل نقلة: $engineBestSan
            سؤال اللاعب: $userQuestionArabic
        """.trimIndent()

        val mediaType = "application/json; charset=utf-8".toMediaType()
        try {
            when (provider) {
                AiProvider.DEEPSEEK -> {
                    val body = JSONObject().apply {
                        put("model", "deepseek-chat")
                        put("messages", JSONArray().apply {
                            put(JSONObject().apply { put("role", "system"); put("content", systemPrompt) })
                            put(JSONObject().apply { put("role", "user"); put("content", userPrompt) })
                        })
                        put("max_tokens", 280)
                        put("temperature", 0.3)
                    }
                    val req = Request.Builder()
                        .url("https://api.deepseek.com/v1/chat/completions")
                        .header("Authorization", "Bearer $trimmedKey")
                        .post(body.toString().toRequestBody(mediaType))
                        .build()
                    val respStr = client.newCall(req).execute().use { resp ->
                        if (resp.code == 401 || resp.code == 403) {
                            return@withContext AiExplanationResult.Error("مفتاح DeepSeek غير صالح.")
                        }
                        if (!resp.isSuccessful) {
                            return@withContext AiExplanationResult.Error("تعذر الاتصال بـ DeepSeek (${resp.code}).")
                        }
                        resp.body?.string().orEmpty()
                    }
                    val reply = JSONObject(respStr)
                        .optJSONArray("choices")?.optJSONObject(0)
                        ?.optJSONObject("message")?.optString("content", "")?.trim()
                    if (reply.isNullOrBlank()) AiExplanationResult.Error("لم يتم استلام رد من المدرب.")
                    else AiExplanationResult.Success(reply)
                }

                AiProvider.GEMINI -> {
                    val body = JSONObject().apply {
                        put("contents", JSONArray().apply {
                            put(JSONObject().apply {
                                put("parts", JSONArray().apply {
                                    put(JSONObject().apply { put("text", "$systemPrompt\n\n$userPrompt") })
                                })
                            })
                        })
                    }
                    val req = Request.Builder()
                        .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$trimmedKey")
                        .post(body.toString().toRequestBody(mediaType))
                        .build()
                    val respStr = client.newCall(req).execute().use { resp ->
                        if (resp.code == 400 || resp.code == 401 || resp.code == 403) {
                            return@withContext AiExplanationResult.Error("مفتاح Gemini غير صالح.")
                        }
                        if (!resp.isSuccessful) {
                            return@withContext AiExplanationResult.Error("تعذر الاتصال بـ Gemini (${resp.code}).")
                        }
                        resp.body?.string().orEmpty()
                    }
                    val reply = JSONObject(respStr)
                        .optJSONArray("candidates")?.optJSONObject(0)
                        ?.optJSONObject("content")?.optJSONArray("parts")
                        ?.optJSONObject(0)?.optString("text", "")?.trim()
                    if (reply.isNullOrBlank()) AiExplanationResult.Error("لم يتم استلام رد من Gemini.")
                    else AiExplanationResult.Success(reply)
                }
            }
        } catch (_: IOException) {
            AiExplanationResult.Error("لا يوجد اتصال بالإنترنت لمحادثة المدرب الذكي.")
        } catch (_: Exception) {
            AiExplanationResult.Error("حدث خطأ أثناء التواصل مع المدرب الذكي.")
        }
    }

    suspend fun fetchMasterBroadcasts(): ApiResult<List<MasterBroadcastGame>> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("https://lichess.org/api/broadcast?nb=10")
                .header("Accept", "application/x-ndjson")
                .header("User-Agent", userAgent)
                .build()
            val raw = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext ApiResult.Error("تعذر جلب البث المباشر للأساتذة (${resp.code}).")
                }
                resp.body?.string().orEmpty()
            }
            val collected = mutableListOf<MasterBroadcastGame>()
            for (line in raw.lines().take(5)) {
                if (line.isBlank()) continue
                val obj = JSONObject(line)
                val tour = obj.optJSONObject("tour")
                val rounds = obj.optJSONArray("rounds") ?: continue
                val firstRound = if (rounds.length() > 0) rounds.getJSONObject(rounds.length() - 1) else continue
                val roundId = firstRound.optString("id", "")
                val tourName = tour?.optString("name", "بطولة دولية") ?: "بطولة دولية"
                val roundName = firstRound.optString("name", "الجولة الحالية")
                if (roundId.isBlank()) continue

                val pgnReq = Request.Builder()
                    .url("https://lichess.org/api/broadcast/round/$roundId.pgn")
                    .header("User-Agent", userAgent)
                    .build()
                val pgnText = client.newCall(pgnReq).execute().use { pgnResp ->
                    if (!pgnResp.isSuccessful) "" else pgnResp.body?.string().orEmpty()
                }
                val parsedGames = splitMultiPgn(pgnText).take(3)
                parsedGames.forEachIndexed { idx, singlePgn ->
                    val white = Regex("""\[White\s+"([^"]+)"]""").find(singlePgn)?.groupValues?.getOrNull(1) ?: "أستاذ أبيض"
                    val black = Regex("""\[Black\s+"([^"]+)"]""").find(singlePgn)?.groupValues?.getOrNull(1) ?: "أستاذ أسود"
                    val result = Regex("""\[Result\s+"([^"]+)"]""").find(singlePgn)?.groupValues?.getOrNull(1) ?: "*"
                    collected.add(
                        MasterBroadcastGame(
                            id = "${roundId}_$idx",
                            tournamentArabic = tourName,
                            roundTitle = roundName,
                            whiteName = white,
                            blackName = black,
                            result = result,
                            pgn = singlePgn
                        )
                    )
                }
                if (collected.size >= 8) break
            }
            if (collected.isEmpty()) {
                ApiResult.Error("لا توجد مباريات بث متاحة حاليًا — يتم عرض مختارات الأساتذة.")
            } else {
                ApiResult.Success(collected)
            }
        } catch (_: IOException) {
            ApiResult.Error("لا يوجد اتصال بالإنترنت — يتم عرض مختارات الأساتذة المحفوظة.")
        } catch (_: Exception) {
            ApiResult.Error("تعذر تحليل البث المباشر — يتم عرض مختارات الأساتذة.")
        }
    }

    suspend fun fetchRawTextFromUrl(rawUrl: String): ApiResult<String> = withContext(Dispatchers.IO) {
        val cleaned = rawUrl.trim()
        if (!cleaned.startsWith("http://", ignoreCase = true) && !cleaned.startsWith("https://", ignoreCase = true)) {
            return@withContext ApiResult.Error("يرجى إدخال رابط يبدأ بـ http:// أو https://")
        }
        try {
            val req = Request.Builder()
                .url(cleaned)
                .header("User-Agent", userAgent)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext ApiResult.Error("تعذر تحميل الملف من الرابط (${resp.code}).")
                }
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) {
                    ApiResult.Error("الملف المُحمّل فارغ.")
                } else {
                    ApiResult.Success(body)
                }
            }
        } catch (_: IOException) {
            ApiResult.Error("تعذر الاتصال بالخادم لجلب ملف PGN.")
        } catch (_: Exception) {
            ApiResult.Error("الرابط غير صالح أو تعذر قراءته.")
        }
    }

    fun splitMultiPgn(rawPgn: String): List<String> {
        val games = mutableListOf<String>()
        val current = StringBuilder()
        var sawMoves = false
        for (line in rawPgn.lines()) {
            val t = line.trim()
            if (t.startsWith("[Event ") && sawMoves && current.isNotBlank()) {
                games.add(current.toString().trim())
                current.clear()
                sawMoves = false
            }
            if (t.isNotEmpty() && !t.startsWith("[")) {
                sawMoves = true
            }
            current.appendLine(line)
        }
        if (current.isNotBlank()) {
            games.add(current.toString().trim())
        }
        return games.filter { it.isNotBlank() }
    }
}
