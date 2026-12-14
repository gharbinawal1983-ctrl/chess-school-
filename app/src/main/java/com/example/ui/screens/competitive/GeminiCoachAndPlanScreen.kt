package com.example.ui.screens.competitive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.data.firebase.FirebaseSyncRepository
import com.example.data.firebase.GeminiCoachResult
import com.example.data.firebase.GeminiCoachService
import com.example.data.firebase.GeneratedWeeklyPlan
import com.example.data.firebase.WeeklyPlanDay
import com.example.data.local.BoardPalette
import com.example.data.local.OpeningMasteryEntity
import com.example.data.local.PieceStyle
import com.example.data.local.SavedGameEntity
import com.example.data.repository.ChessRepository
import com.example.data.repository.CrossGameAnalyticsEngine
import com.example.ui.components.ChessBoardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

enum class CoachHubTab(val arabicTitle: String) {
    CHAT_COACH("Chat Coach (محادثة)"),
    WEEKLY_PLAN("خطة دراسة شخصية")
}

private data class ChatBubble(val fromUser: Boolean, val text: String, val isError: Boolean = false)

private fun parseSavedPlanJson(raw: String): GeneratedWeeklyPlan? {
    if (raw.isBlank()) return null
    return runCatching {
        val obj = JSONObject(raw)
        val arr = obj.optJSONArray("days") ?: JSONArray()
        val days = buildList {
            for (i in 0 until arr.length()) {
                val d = arr.optJSONObject(i) ?: continue
                add(
                    WeeklyPlanDay(
                        dayArabic = d.optString("dayArabic", "اليوم ${i + 1}"),
                        pillarArabic = d.optString("pillarArabic", "تكتيك"),
                        taskArabic = d.optString("taskArabic", ""),
                        durationMinutes = d.optInt("durationMinutes", 20)
                    )
                )
            }
        }
        if (days.isEmpty()) null else GeneratedWeeklyPlan(
            focusAreaArabic = obj.optString("focusAreaArabic", "خطة شخصية"),
            summaryArabic = obj.optString("summaryArabic", ""),
            days = days,
            rawJson = raw
        )
    }.getOrNull()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeminiCoachAndPlanScreen(
    currentUid: String?,
    currentAnalysisFen: String,
    savedGames: List<SavedGameEntity>,
    openingMastery: List<OpeningMasteryEntity>,
    savedWeeklyPlanJson: String,
    repository: ChessRepository,
    geminiCoachService: GeminiCoachService,
    syncRepo: FirebaseSyncRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf(CoachHubTab.CHAT_COACH) }

    // Chat state
    var fenInput by remember(currentAnalysisFen) { mutableStateOf(currentAnalysisFen) }
    var questionInput by remember { mutableStateOf("") }
    var chatLoading by remember { mutableStateOf(false) }
    var messages by remember {
        mutableStateOf(
            listOf(
                ChatBubble(
                    fromUser = false,
                    text = "مرحبًا بك! أنا مدربك الذكي في مدرسة الشطرنج (مدعوم بـ Gemini). اسألني عن أي وضعية أو خطة افتتاح أو فكرة تكتيكية وسأحافظ على سياق محادثتنا."
                )
            )
        )
    }

    // Weekly Plan state
    var planLoading by remember { mutableStateOf(false) }
    var planError by remember { mutableStateOf<String?>(null) }
    var activePlan by remember(savedWeeklyPlanJson) { mutableStateOf(parseSavedPlanJson(savedWeeklyPlanJson)) }
    var planSyncNotice by remember { mutableStateOf<String?>(null) }

    val parsedBoard = remember(fenInput) { ChessBoard.fromFen(fenInput.trim()) }
    val isFenValid = parsedBoard != null
    val board = parsedBoard ?: ChessBoard.initial()

    val quickPrompts = remember {
        listOf(
            "ما الخطة الاستراتيجية الأنسب هنا؟",
            "ما أبرز نقطة ضعف يجب استغلالها؟",
            "اشرح لي أفضل نقلة للمحرك في هذا الموقف."
        )
    }

    fun sendChat(promptText: String) {
        val clean = promptText.trim()
        if (clean.isBlank() || chatLoading || !isFenValid || isOffline) return
        questionInput = ""
        messages = messages + ChatBubble(fromUser = true, text = clean)
        chatLoading = true
        scope.launch {
            val eval = withContext(Dispatchers.Default) {
                ChessEngine.evaluatePosition(board, uiDepth = 12, timeLimitMs = 350L)
            }
            val bestSan = eval.bestMove?.let { board.moveToSan(it) } ?: "—"
            when (val res = geminiCoachService.sendChatCoachMessage(
                fen = board.toFen(),
                evalText = eval.formatScore(),
                bestMoveSan = bestSan,
                userMessageArabic = clean
            )) {
                is GeminiCoachResult.Success -> {
                    messages = messages + ChatBubble(fromUser = false, text = res.data)
                }
                is GeminiCoachResult.Error -> {
                    messages = messages + ChatBubble(fromUser = false, text = res.arabicMessage, isError = true)
                }
            }
            chatLoading = false
        }
    }

    fun generatePlan() {
        if (planLoading || isOffline) return
        planLoading = true
        planError = null
        planSyncNotice = null
        scope.launch {
            val diag = withContext(Dispatchers.Default) {
                CrossGameAnalyticsEngine.analyzeAcrossGames(savedGames, openingMastery, repository)
            }
            val weakSummary = diag.openingStats.minByOrNull { it.avgAccuracy }?.let {
                "${it.openingArabic} (دقة ${it.avgAccuracy}%)"
            } ?: "لا توجد افتتاحيات محللة بعد — ابنِ أساسًا عامًا متوازنًا"

            when (val res = geminiCoachService.generateWeeklyStudyPlan(
                avgAccuracy = diag.overallAvgAccuracy,
                openingErrors = diag.openingErrorsTotal,
                middlegameErrors = diag.middlegameErrorsTotal,
                endgameErrors = diag.endgameErrorsTotal,
                weakestOpeningsSummary = weakSummary,
                analyzedGamesCount = diag.analyzedGamesCount
            )) {
                is GeminiCoachResult.Success -> {
                    activePlan = res.data
                    repository.settingsRepository.saveWeeklyPlanJson(res.data.rawJson)
                    if (currentUid != null) {
                        syncRepo.saveStudyPlanToCloud(
                            planId = "weekly_current",
                            summaryArabic = res.data.summaryArabic,
                            focusAreaArabic = res.data.focusAreaArabic,
                            planJson = res.data.rawJson
                        ).onSuccess {
                            planSyncNotice = "تمت مزامنة الخطة مع حسابك السحابي ✓"
                        }
                    }
                }
                is GeminiCoachResult.Error -> {
                    planError = res.arabicMessage
                }
            }
            planLoading = false
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("المدرب الذكي (Gemini)", style = MaterialTheme.typography.headlineSmall)
            }
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CoachHubTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.arabicTitle) },
                        modifier = Modifier.testTag("coach_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        if (isOffline) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Text(
                        text = "أنت في وضع عدم الاتصال حاليًا. اتصل بالإنترنت للتحدث مع المدرب الذكي Gemini أو توليد خطة أسبوعية جديدة.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (activeTab == CoachHubTab.CHAT_COACH) {
            item {
                ChessBoardView(
                    board = board,
                    interactive = false,
                    showCoordinates = showCoordinates,
                    palette = boardPalette,
                    pieceStyle = pieceStyle
                )
            }
            item {
                OutlinedTextField(
                    value = fenInput,
                    onValueChange = { fenInput = it },
                    label = { Text("وضعية الرقعة (FEN)") },
                    isError = !isFenValid,
                    supportingText = if (!isFenValid) {
                        { Text("صيغة FEN غير صالحة") }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickPrompts.forEach { p ->
                        FilterChip(
                            selected = false,
                            onClick = { sendChat(p) },
                            enabled = !chatLoading && isFenValid && !isOffline,
                            label = { Text(p) }
                        )
                    }
                    OutlinedButton(onClick = {
                        geminiCoachService.resetChatSession()
                        messages = listOf(
                            ChatBubble(false, "تم بدء جلسة حوارية جديدة. اسألني عن أي نقلة أو موقف!")
                        )
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("محادثة جديدة")
                    }
                }
            }

            items(messages) { bubble ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            bubble.isError -> MaterialTheme.colorScheme.errorContainer
                            bubble.fromUser -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (bubble.fromUser) "أنت:" else "المدرب Gemini:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(bubble.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (chatLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(Modifier.size(22.dp))
                        Text("المدرب يقرأ الموقف ويحضّر الرد...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = questionInput,
                        onValueChange = { questionInput = it },
                        label = { Text("اكتب سؤالك للمدرب...") },
                        enabled = !isOffline && !chatLoading,
                        modifier = Modifier.weight(1f).testTag("gemini_chat_input")
                    )
                    Button(
                        onClick = { sendChat(questionInput) },
                        enabled = !isOffline && !chatLoading && questionInput.isNotBlank() && isFenValid,
                        modifier = Modifier.testTag("gemini_chat_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال")
                    }
                }
            }
        } else {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("خطة دراسة أسبوعية مخصصة (7 أيام)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "يحلّل Gemini نقاط ضعفك في الافتتاح ووسط اللعب والنهايات من مبارياتك المحللة (${savedGames.count { it.analyzed }} مباراة) لبناء جدول أسبوعي متكامل.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = ::generatePlan,
                            enabled = !planLoading && !isOffline,
                            modifier = Modifier.fillMaxWidth().testTag("generate_weekly_plan_btn")
                        ) {
                            if (planLoading) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (activePlan == null) "توليد خطتي الأسبوعية الآن" else "تحديث الخطة الأسبوعية")
                            }
                        }
                    }
                }
            }

            planError?.let { err ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(err, color = MaterialTheme.colorScheme.onErrorContainer)
                            OutlinedButton(onClick = ::generatePlan) { Text("إعادة المحاولة") }
                        }
                    }
                }
            }

            planSyncNotice?.let { note ->
                item { Text(note, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
            }

            activePlan?.let { plan ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("المحور الرئيسي: ${plan.focusAreaArabic}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(plan.summaryArabic, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                items(plan.days) { day ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(day.dayArabic, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small) {
                                        Text(day.pillarArabic, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                Text(day.taskArabic, style = MaterialTheme.typography.bodySmall)
                            }
                            Text("${day.durationMinutes} د", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
