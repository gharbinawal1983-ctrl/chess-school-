package com.example.data.remote

import com.example.chess.ChessBoard
import com.example.chess.Square
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class TablebaseResult(
    val categoryArabic: String, // "فوز" / "تعادل" / "خسارة"
    val dtz: Int?,
    val dtm: Int?,
    val bestMoveUci: String?,
    val bestMoveSan: String?,
    val formattedSummaryArabic: String
)

class TablebaseService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    fun countPieces(board: ChessBoard): Int {
        var count = 0
        for (i in 0..63) {
            if (board.pieceAt(Square(i)) != null) count++
        }
        return count
    }

    fun qualifies(board: ChessBoard): Boolean = countPieces(board) <= 7

    suspend fun probe(fen: String): ApiResult<TablebaseResult> = withContext(Dispatchers.IO) {
        val board = ChessBoard.fromFen(fen)
            ?: return@withContext ApiResult.Error("وضعية غير صالحة لفحص جدول النهايات.")
        if (!qualifies(board)) {
            return@withContext ApiResult.Error("جداول سيزيجي متاحة للوضعيات ذات 7 قطع فأقل.")
        }
        try {
            val encFen = URLEncoder.encode(fen.replace(' ', '_'), "UTF-8")
            val req = Request.Builder()
                .url("https://tablebase.lichess.ovh/standard?fen=$encFen")
                .header("User-Agent", "ChessSchoolArabic/2.0")
                .build()

            val body = client.newCall(req).execute().use { resp ->
                if (resp.code == 404) {
                    return@withContext ApiResult.Error("الوضعية غير موجودة في جدول سيزيجي.")
                }
                if (!resp.isSuccessful) {
                    return@withContext ApiResult.Error("تعذر الاستعلام عن جدول سيزيجي (${resp.code}).")
                }
                resp.body?.string().orEmpty()
            }

            val root = JSONObject(body)
            val category = root.optString("category", "")
            val dtz = if (root.isNull("dtz")) null else root.optInt("dtz")
            val dtm = if (root.isNull("dtm")) null else root.optInt("dtm")
            val movesArr = root.optJSONArray("moves")
            val bestObj = if (movesArr != null && movesArr.length() > 0) movesArr.getJSONObject(0) else null
            val bestSan = bestObj?.optString("san")?.takeIf { it.isNotBlank() }
            val bestUci = bestObj?.optString("uci")?.takeIf { it.isNotBlank() }

            val catAr = when (category) {
                "win", "cursed-win", "maybe-win" -> "فوز"
                "loss", "blessed-loss", "maybe-loss" -> "خسارة"
                else -> "تعادل"
            }
            val dtzText = dtz?.let { " • DTZ: $it" }.orEmpty()
            val moveText = bestSan?.let { " • أفضل نقلة: $it" }.orEmpty()
            val summary = "نتيجة مثبتة: $catAr$moveText$dtzText"

            ApiResult.Success(
                TablebaseResult(
                    categoryArabic = catAr,
                    dtz = dtz,
                    dtm = dtm,
                    bestMoveUci = bestUci,
                    bestMoveSan = bestSan,
                    formattedSummaryArabic = summary
                )
            )
        } catch (_: IOException) {
            ApiResult.Error("لا يوجد اتصال بالإنترنت لاستشارة جدول سيزيجي.")
        } catch (_: Exception) {
            ApiResult.Error("تعذر تحليل استجابة جدول سيزيجي.")
        }
    }
}
