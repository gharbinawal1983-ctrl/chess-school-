package com.example.data.remote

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
import java.util.concurrent.TimeUnit

sealed class AiExplanationResult {
    data class Success(val sentence: String) : AiExplanationResult()
    data object MissingKeyOrDisabled : AiExplanationResult()
    data class Error(val arabicMessage: String) : AiExplanationResult()
}

class AiExplanationService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()
) {
    fun buildPrompt(
        fenBefore: String,
        evalLabel: String,
        playedSan: String,
        bestLineOrMove: String
    ): String = """
        Explain in ONE clear Arabic sentence why the played move ($playedSan) is weaker than the best move ($bestLineOrMove) given position FEN ($fenBefore) and engine evaluation ($evalLabel). Mention the tactical/positional idea.
        Reply ONLY with that single clear Arabic sentence.
    """.trimIndent()

    suspend fun explainMove(
        provider: AiProvider,
        apiKey: String,
        fenBefore: String,
        evalLabel: String,
        playedSan: String,
        bestLineOrMove: String
    ): AiExplanationResult = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isEmpty()) {
            return@withContext AiExplanationResult.MissingKeyOrDisabled
        }
        val prompt = buildPrompt(fenBefore, evalLabel, playedSan, bestLineOrMove)
        val mediaType = "application/json; charset=utf-8".toMediaType()

        try {
            when (provider) {
                AiProvider.DEEPSEEK -> {
                    val bodyJson = JSONObject().apply {
                        put("model", "deepseek-chat")
                        put("messages", JSONArray().apply {
                            put(JSONObject().apply {
                                put("role", "system")
                                put("content", "أنت مدرب شطرنج خبير تجيب بجملة عربية واحدة دقيقة وواضحة.")
                            })
                            put(JSONObject().apply {
                                put("role", "user")
                                put("content", prompt)
                            })
                        })
                        put("max_tokens", 160)
                        put("temperature", 0.3)
                    }
                    val req = Request.Builder()
                        .url("https://api.deepseek.com/v1/chat/completions")
                        .header("Authorization", "Bearer $trimmedKey")
                        .post(bodyJson.toString().toRequestBody(mediaType))
                        .build()

                    val respStr = client.newCall(req).execute().use { resp ->
                        if (resp.code == 401 || resp.code == 403) {
                            return@withContext AiExplanationResult.Error("مفتاح DeepSeek غير صالح أو منتهي الصلاحية.")
                        }
                        if (!resp.isSuccessful) {
                            return@withContext AiExplanationResult.Error("تعذر الاتصال بـ DeepSeek (رمز ${resp.code}).")
                        }
                        resp.body?.string().orEmpty()
                    }
                    val text = JSONObject(respStr)
                        .optJSONArray("choices")
                        ?.optJSONObject(0)
                        ?.optJSONObject("message")
                        ?.optString("content", "")
                        ?.trim()
                    if (text.isNullOrBlank()) {
                        AiExplanationResult.Error("لم يتم استلام تفسير من DeepSeek.")
                    } else {
                        AiExplanationResult.Success(text)
                    }
                }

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
                        .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$trimmedKey")
                        .post(bodyJson.toString().toRequestBody(mediaType))
                        .build()

                    val respStr = client.newCall(req).execute().use { resp ->
                        if (resp.code == 400 || resp.code == 401 || resp.code == 403) {
                            return@withContext AiExplanationResult.Error("مفتاح Gemini غير صالح. تحقق منه في الإعدادات.")
                        }
                        if (!resp.isSuccessful) {
                            return@withContext AiExplanationResult.Error("تعذر الاتصال بـ Gemini (رمز ${resp.code}).")
                        }
                        resp.body?.string().orEmpty()
                    }
                    val text = JSONObject(respStr)
                        .optJSONArray("candidates")
                        ?.optJSONObject(0)
                        ?.optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?.optJSONObject(0)
                        ?.optString("text", "")
                        ?.trim()
                    if (text.isNullOrBlank()) {
                        AiExplanationResult.Error("لم يتم استلام تفسير من Gemini.")
                    } else {
                        AiExplanationResult.Success(text)
                    }
                }
            }
        } catch (_: IOException) {
            AiExplanationResult.Error("تعذر الاتصال بالإنترنت لطلب التفسير الذكي.")
        } catch (_: Exception) {
            AiExplanationResult.Error("حدث خطأ غير متوقع أثناء تحليل التفسير الذكي.")
        }
    }
}
