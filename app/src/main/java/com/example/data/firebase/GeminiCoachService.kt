package com.example.data.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

data class WeeklyPlanDay(
    val dayArabic: String,
    val pillarArabic: String,
    val taskArabic: String,
    val durationMinutes: Int
)

data class GeneratedWeeklyPlan(
    val focusAreaArabic: String,
    val summaryArabic: String,
    val days: List<WeeklyPlanDay>,
    val rawJson: String
)

sealed interface GeminiCoachResult<out T> {
    data class Success<T>(val data: T) : GeminiCoachResult<T>
    data class Error(val arabicMessage: String) : GeminiCoachResult<Nothing>
}

class GeminiCoachService {
    companion object {
        private const val TAG = "GeminiCoachService"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val COACH_SYSTEM_INSTRUCTION = """
            أنت مدرب شطرنج خبير في تطبيق «مدرسة الشطرنج».
            - أجب دائمًا باللغة العربية الفصحى الواضحة والمختصرة والمباشرة.
            - التزم فقط بموضوع الشطرنج (التحليل، الخطط، التكتيك، الافتتاحيات، النهايات، إدارة الوقت، التدريب النفسي في الشطرنج). إذا سُئلت خارج الشطرنج فاعتذر بلطف ووجّه السؤال للشطرنج.
            - استخدم رمزيات النقلات القياسية (e4, Nf3, O-O) عند ذكرها.
            - عند وجود FEN، اربط شرحك مباشرة بسلامة الملك، السيطرة على المركز، النشاط، والتهديدات التكتيكية.
        """.trimIndent()
    }

    private var chatSession: Chat? = null
    private var usingFallbackModel: Boolean = false

    private fun createChatModel(useFallback: Boolean) = Firebase.ai(
        backend = GenerativeBackend.googleAI()
    ).generativeModel(
        modelName = if (useFallback) FALLBACK_MODEL else PRIMARY_MODEL,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = if (useFallback) ThinkingLevel.MINIMAL else ThinkingLevel.LOW
            }
            temperature = 0.45f
            maxOutputTokens = 1024
        },
        systemInstruction = content { text(COACH_SYSTEM_INSTRUCTION) }
    )

    fun resetChatSession() {
        chatSession = null
        usingFallbackModel = false
    }

    suspend fun sendChatCoachMessage(
        fen: String,
        evalText: String,
        bestMoveSan: String,
        userMessageArabic: String
    ): GeminiCoachResult<String> = withContext(Dispatchers.IO) {
        val enrichedPrompt = """
            [سياق الرقعة الحالي]
            FEN: $fen
            تقييم المحرك: $evalText
            أفضل نقلة حسب المحرك: $bestMoveSan

            سؤال اللاعب:
            $userMessageArabic
        """.trimIndent()

        suspend fun runWithSession(fallback: Boolean): String {
            if (chatSession == null || usingFallbackModel != fallback) {
                chatSession = createChatModel(fallback).startChat()
                usingFallbackModel = fallback
            }
            val sb = StringBuilder()
            val timeoutMs = if (fallback) FALLBACK_TIMEOUT_MS else PRIMARY_TIMEOUT_MS
            withTimeout(timeoutMs) {
                chatSession!!.sendMessageStream(enrichedPrompt).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
            }
            return sb.toString().trim()
        }

        try {
            val primaryText = runWithSession(false)
            if (primaryText.isNotBlank()) {
                return@withContext GeminiCoachResult.Success(primaryText)
            }
            GeminiCoachResult.Error("لم يصل رد نصي من المدرب الذكي، حاول إعادة صياغة السؤال.")
        } catch (e: CancellationException) {
            throw e
        } catch (primaryErr: Exception) {
            Log.w(TAG, "Primary Gemini chat failed, trying fallback model", primaryErr)
            return@withContext try {
                val fallbackText = runWithSession(true)
                if (fallbackText.isNotBlank()) {
                    GeminiCoachResult.Success(fallbackText)
                } else {
                    GeminiCoachResult.Error("لم يتمكن المدرب الذكي من توليد إجابة حاليًا.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (fallbackErr: Exception) {
                Log.e(TAG, "Gemini chat fallback failed", fallbackErr)
                GeminiCoachResult.Error(mapGeminiErrorArabic(fallbackErr))
            }
        }
    }

    suspend fun generateWeeklyStudyPlan(
        avgAccuracy: Int,
        openingErrors: Int,
        middlegameErrors: Int,
        endgameErrors: Int,
        weakestOpeningsSummary: String,
        analyzedGamesCount: Int
    ): GeminiCoachResult<GeneratedWeeklyPlan> = withContext(Dispatchers.IO) {
        val planSchema = Schema.obj(
            mapOf(
                "focusAreaArabic" to Schema.string("أهم محور أسبوعي للتحسن باللغة العربية"),
                "summaryArabic" to Schema.string("ملخص تشخيصي من جملتين بالعربية لمستوى اللاعب وأولويته"),
                "days" to Schema.array(
                    Schema.obj(
                        mapOf(
                            "dayArabic" to Schema.string("اسم اليوم بالعربية مثل السبت"),
                            "pillarArabic" to Schema.string("الركيزة: افتتاح / تكتيك / نهايات / تحليل"),
                            "taskArabic" to Schema.string("مهمة عملية واضحة بالعربية"),
                            "durationMinutes" to Schema.integer("المدة بالدقائق من 10 إلى 45")
                        )
                    ),
                    description = "خطة من 7 أيام متتالية"
                )
            )
        )

        val prompt = """
            أنشئ خطة دراسة شطرنج شخصية لمدة 7 أيام باللغة العربية فقط بناءً على بيانات اللاعب الفعلية التالية:
            - عدد المباريات المحللة: $analyzedGamesCount
            - متوسط الدقة العام: $avgAccuracy%
            - أخطاء الافتتاح: $openingErrors
            - أخطاء وسط المباراة: $middlegameErrors
            - أخطاء النهايات: $endgameErrors
            - أضعف الافتتاحيات أو الملاحظات: $weakestOpeningsSummary

            اجعل الخطة متوازنة بين 3 محاور أساسية (الافتتاح + التكتيك + النهايات) مع يوم سابع للمراجعة وحل ألغاز الأخطاء.
        """.trimIndent()

        suspend fun requestStructured(useFallback: Boolean): GeneratedWeeklyPlan {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = if (useFallback) FALLBACK_MODEL else PRIMARY_MODEL,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = if (useFallback) ThinkingLevel.MINIMAL else ThinkingLevel.LOW
                    }
                    responseMimeType = "application/json"
                    responseSchema = planSchema
                    maxOutputTokens = 4096
                    temperature = 0.35f
                }
            )
            val sb = StringBuilder()
            val timeoutMs = if (useFallback) FALLBACK_TIMEOUT_MS else PRIMARY_TIMEOUT_MS
            withTimeout(timeoutMs) {
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
            }
            val raw = sb.toString().trim()
            val json = JSONObject(raw)
            val focus = json.optString("focusAreaArabic", "توازن المراحل الثلاث")
            val summary = json.optString("summaryArabic", "خطة أسبوعية مبنية على نتائج تحليلك الأخيرة.")
            val arr = json.optJSONArray("days") ?: JSONArray()
            val days = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        WeeklyPlanDay(
                            dayArabic = obj.optString("dayArabic", "اليوم ${i + 1}"),
                            pillarArabic = obj.optString("pillarArabic", "تكتيك"),
                            taskArabic = obj.optString("taskArabic", "حل 5 ألغاز تكتيكية مركزة"),
                            durationMinutes = obj.optInt("durationMinutes", 20).coerceIn(5, 60)
                        )
                    )
                }
            }
            if (days.isEmpty()) {
                throw IllegalStateException("Empty structured study plan returned")
            }
            return GeneratedWeeklyPlan(
                focusAreaArabic = focus,
                summaryArabic = summary,
                days = days,
                rawJson = raw
            )
        }

        try {
            GeminiCoachResult.Success(requestStructured(false))
        } catch (e: CancellationException) {
            throw e
        } catch (primaryErr: Exception) {
            Log.w(TAG, "Primary study plan failed, trying fallback", primaryErr)
            try {
                GeminiCoachResult.Success(requestStructured(true))
            } catch (e: CancellationException) {
                throw e
            } catch (fallbackErr: Exception) {
                Log.e(TAG, "Study plan generation failed", fallbackErr)
                GeminiCoachResult.Error(mapGeminiErrorArabic(fallbackErr))
            }
        }
    }

    private fun mapGeminiErrorArabic(e: Exception): String {
        val msg = e.message.orEmpty()
        return when {
            msg.contains("403") || msg.contains("AppCheck", ignoreCase = true) ->
                "تعذر التحقق من أمان التطبيق (App Check). تأكد من تحديث التطبيق واتصال الإنترنت."
            msg.contains("timed out", ignoreCase = true) || msg.contains("Timeout", ignoreCase = true) ->
                "استغرق المدرب وقتًا أطول من المعتاد. يرجى المحاولة مرة أخرى."
            else -> "تعذر الاتصال بمدرب Gemini الذكي حاليًا. تحقق من اتصال الإنترنت وأعد المحاولة."
        }
    }
}
