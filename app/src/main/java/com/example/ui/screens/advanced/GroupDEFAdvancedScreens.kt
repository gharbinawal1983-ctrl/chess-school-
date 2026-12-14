package com.example.ui.screens.advanced

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.GameTermination
import com.example.chess.PgnParser
import com.example.chess.PieceColor
import com.example.data.local.BoardPalette
import com.example.data.local.ClockGameStatEntity
import com.example.data.local.PieceStyle
import com.example.data.local.UserSettings
import com.example.data.remote.AiExplanationResult
import com.example.data.remote.ApiResult
import com.example.data.remote.ImportedGameItem
import com.example.data.repository.AdvancedCurriculum
import com.example.data.repository.ChessRepository
import com.example.data.repository.MastersAndTrapsCurriculum
import com.example.ui.components.ChessBoardView
import com.example.ui.theme.ArabicFormatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun AchievementsScreen(
    settings: UserSettings,
    savedGamesCount: Int,
    totalPuzzlesSolved: Int,
    completedEndgamesCount: Int,
    completedLessonsCount: Int,
    repertoiresCount: Int,
    guessScoresCount: Int,
    patternStatsCount: Int,
    clockStatsCount: Int,
    visionTotalSessions: Int,
    onUnlockAchievements: (Set<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    val trapsLearnedCount = remember(settings.learnedTrapsCsv) {
        settings.learnedTrapsCsv.split(',').count { it.isNotBlank() }
    }
    val evaluatedUnlocked = remember(
        savedGamesCount, totalPuzzlesSolved, settings.dailyStreak,
        completedEndgamesCount, completedLessonsCount, trapsLearnedCount,
        repertoiresCount, guessScoresCount, patternStatsCount, clockStatsCount, visionTotalSessions
    ) {
        buildSet {
            if (savedGamesCount >= 1) add("ach_first_game")
            if (savedGamesCount >= 5) add("ach_5_games")
            if (totalPuzzlesSolved >= 1) add("ach_first_puzzle")
            if (totalPuzzlesSolved >= 10) add("ach_10_puzzles")
            if (totalPuzzlesSolved >= 25) add("ach_25_puzzles")
            if (settings.dailyStreak >= 3) add("ach_streak_3")
            if (settings.dailyStreak >= 7) add("ach_streak_7")
            if (settings.dailyStreak >= 30) add("ach_streak_30")
            if (completedEndgamesCount >= 1) add("ach_first_endgame")
            if (completedEndgamesCount >= 6) add("ach_6_endgames")
            if (completedEndgamesCount >= 12) add("ach_all_endgames")
            if (completedLessonsCount >= 1) add("ach_first_lesson")
            if (completedLessonsCount >= 5) add("ach_all_lessons")
            if (trapsLearnedCount >= 5) add("ach_5_traps")
            if (trapsLearnedCount >= 15) add("ach_15_traps")
            if (visionTotalSessions >= 1) add("ach_vision")
            if (repertoiresCount >= 1) add("ach_repertoire")
            if (guessScoresCount >= 1) add("ach_guess_game")
            if (patternStatsCount >= 1) add("ach_pattern")
            if (clockStatsCount >= 1) add("ach_clock")
        }
    }

    val persisted = remember(settings.unlockedAchievementsCsv) {
        settings.unlockedAchievementsCsv.split(',').filter { it.isNotBlank() }.toSet()
    }
    val allUnlocked = persisted + evaluatedUnlocked
    val newlyUnlocked = evaluatedUnlocked - persisted

    LaunchedEffect(newlyUnlocked) {
        if (newlyUnlocked.isNotEmpty()) {
            onUnlockAchievements(newlyUnlocked)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("الإنجازات والسلاسل اليومية", style = MaterialTheme.typography.headlineSmall) }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("السلسلة اليومية: ${ArabicFormatters.daysCount(settings.dailyStreak)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("الإنجازات المفتوحة: ${allUnlocked.size} من ${AdvancedCurriculum.achievements.size}", style = MaterialTheme.typography.bodySmall)
                        LinearProgressIndicator(
                            progress = { allUnlocked.size.toFloat() / AdvancedCurriculum.achievements.size },
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        )
                    }
                }
            }
        }

        if (newlyUnlocked.isNotEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Text(
                        text = "تهانينا! فتحت ${ArabicFormatters.countPhrase(newlyUnlocked.size, "إنجاز واحد جديد", "إنجازان جديدان", "إنجازات جديدة", "إنجازًا جديدًا")} 🎉",
                        modifier = Modifier.padding(12.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        items(AdvancedCurriculum.achievements, key = { it.id }) { ach ->
            val unlocked = ach.id in allUnlocked
            val bg by animateColorAsState(
                targetValue = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                label = "ach_bg"
            )
            Card(colors = CardDefaults.cardColors(containerColor = bg)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                        contentDescription = if (unlocked) "مفتوح" else "مقفل",
                        tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ach.titleArabic, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(ach.descriptionArabic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = if (unlocked) "مكتمل ✓" else "مقفل",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChessClockScreen(
    clockStats: List<ClockGameStatEntity>,
    repository: ChessRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val presets = listOf(
        "3+2" to (180_000L to 2_000L),
        "5+3" to (300_000L to 3_000L),
        "10+0" to (600_000L to 0L),
        "15+10" to (900_000L to 10_000L)
    )
    var selectedLabel by remember { mutableStateOf("5+3") }
    var customMin by remember { mutableIntStateOf(7) }
    var customIncSec by remember { mutableIntStateOf(5) }
    var useCustom by remember { mutableStateOf(false) }

    var baseMs by remember { mutableLongStateOf(300_000L) }
    var incMs by remember { mutableLongStateOf(3_000L) }
    var whiteTimeMs by remember { mutableLongStateOf(300_000L) }
    var blackTimeMs by remember { mutableLongStateOf(300_000L) }
    var board by remember { mutableStateOf(ChessBoard.initial()) }
    var running by remember { mutableStateOf(false) }
    var gameResultMsg by remember { mutableStateOf<String?>(null) }
    var userThinkDurationsSec by remember { mutableStateOf<List<Double>>(emptyList()) }
    var turnStartMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    fun resetClock(label: String, base: Long, inc: Long) {
        selectedLabel = label
        baseMs = base
        incMs = inc
        whiteTimeMs = base
        blackTimeMs = base
        board = ChessBoard.initial()
        running = false
        gameResultMsg = null
        userThinkDurationsSec = emptyList()
        turnStartMs = System.currentTimeMillis()
    }

    LaunchedEffect(running, board.sideToMove) {
        if (!running || gameResultMsg != null) return@LaunchedEffect
        var lastTick = System.currentTimeMillis()
        while (running && gameResultMsg == null) {
            delay(250L)
            val now = System.currentTimeMillis()
            val dt = now - lastTick
            lastTick = now
            if (board.sideToMove == PieceColor.WHITE) {
                whiteTimeMs = (whiteTimeMs - dt).coerceAtLeast(0L)
                if (whiteTimeMs == 0L) {
                    running = false
                    gameResultMsg = "انتهى وقت الأبيض (سقوط العلم)! فاز الأسود بالوقت."
                    val avg = userThinkDurationsSec.takeIf { it.isNotEmpty() }?.average() ?: 0.0
                    val maxThink = userThinkDurationsSec.maxOrNull() ?: 0.0
                    scope.launch { repository.recordClockGameStat(selectedLabel, avg, maxThink, "خسارة بالوقت") }
                }
            } else {
                blackTimeMs = (blackTimeMs - dt).coerceAtLeast(0L)
                if (blackTimeMs == 0L) {
                    running = false
                    gameResultMsg = "انتهى وقت الأسود! فزت بالوقت."
                    val avg = userThinkDurationsSec.takeIf { it.isNotEmpty() }?.average() ?: 0.0
                    val maxThink = userThinkDurationsSec.maxOrNull() ?: 0.0
                    scope.launch { repository.recordClockGameStat(selectedLabel, avg, maxThink, "فوز بالوقت") }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("ساعة الشطرنج وإدارة الوقت", style = MaterialTheme.typography.headlineSmall)
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        presets.forEach { (label, pair) ->
                            FilterChip(
                                selected = !useCustom && selectedLabel == label,
                                onClick = {
                                    useCustom = false
                                    resetClock(label, pair.first, pair.second)
                                },
                                label = { Text(label) }
                            )
                        }
                        FilterChip(
                            selected = useCustom,
                            onClick = { useCustom = true },
                            label = { Text("مخصّص") }
                        )
                    }
                    if (useCustom) {
                        Text("الوقت: $customMin دقيقة • الزيادة: $customIncSec ثانية", style = MaterialTheme.typography.bodySmall)
                        Slider(value = customMin.toFloat(), onValueChange = { customMin = it.roundToInt() }, valueRange = 1f..30f)
                        Slider(value = customIncSec.toFloat(), onValueChange = { customIncSec = it.roundToInt() }, valueRange = 0f..30f)
                        Button(onClick = {
                            resetClock("$customMin+$customIncSec", customMin * 60_000L, customIncSec * 1_000L)
                        }) { Text("تطبيق الساعة المخصّصة") }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = if (board.sideToMove == PieceColor.BLACK && running) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("المحرك (الأسود)", style = MaterialTheme.typography.labelLarge)
                        Text(ArabicFormatters.formatClockMs(blackTimeMs), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    color = if (board.sideToMove == PieceColor.WHITE && running) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("أنت (الأبيض)", style = MaterialTheme.typography.labelLarge)
                        Text(ArabicFormatters.formatClockMs(whiteTimeMs), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            ChessBoardView(
                board = board,
                interactive = gameResultMsg == null && board.sideToMove == PieceColor.WHITE,
                showCoordinates = showCoordinates,
                palette = boardPalette,
                pieceStyle = pieceStyle,
                onMoveSelected = { move ->
                    if (!running) {
                        running = true
                        turnStartMs = System.currentTimeMillis()
                    }
                    val thinkSec = ((System.currentTimeMillis() - turnStartMs).coerceAtLeast(200L)) / 1000.0
                    userThinkDurationsSec = userThinkDurationsSec + thinkSec
                    whiteTimeMs += incMs
                    val afterUser = board.applyMove(move)
                    board = afterUser

                    val term = afterUser.getTermination()
                    if (term != GameTermination.ONGOING) {
                        running = false
                        val avg = userThinkDurationsSec.average()
                        val maxThink = userThinkDurationsSec.maxOrNull() ?: 0.0
                        val label = when (term) {
                            GameTermination.CHECKMATE_WHITE, GameTermination.CHECKMATE_BLACK -> "فزت بكش مات!"
                            else -> "انتهت المباراة بالتعادل"
                        }
                        gameResultMsg = label
                        scope.launch { repository.recordClockGameStat(selectedLabel, avg, maxThink, label) }
                        return@ChessBoardView
                    }

                    scope.launch {
                        val t0 = System.currentTimeMillis()
                        val (reply, _) = ChessEngine.pickEngineMoveForElo(afterUser, 1200)
                        val spent = System.currentTimeMillis() - t0
                        blackTimeMs = (blackTimeMs - spent + incMs).coerceAtLeast(1000L)
                        board = afterUser.applyMove(reply)
                        turnStartMs = System.currentTimeMillis()
                    }
                }
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { resetClock(selectedLabel, baseMs, incMs) }) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("مباراة جديدة")
                }
                OutlinedButton(onClick = { running = !running }, enabled = gameResultMsg == null) {
                    Text(if (running) "إيقاف مؤقت" else "استئناف")
                }
            }
        }

        gameResultMsg?.let { res ->
            val avg = userThinkDurationsSec.takeIf { it.isNotEmpty() }?.average() ?: 0.0
            val maxThink = userThinkDurationsSec.maxOrNull() ?: 0.0
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(res, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("تحليل إدارة الوقت: متوسط التفكير ${ArabicFormatters.formatDecimal1(avg)}ث • أطول تفكير ${ArabicFormatters.formatDecimal1(maxThink)}ث")
                    }
                }
            }
        }

        if (clockStats.isNotEmpty()) {
            item { Text("سجل مباريات الساعة (${clockStats.size})", style = MaterialTheme.typography.titleMedium) }
            items(clockStats.take(5), key = { it.id }) { st ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${st.timeControlLabel} • ${st.resultArabic}", fontWeight = FontWeight.Bold)
                        Text("متوسط ${ArabicFormatters.formatDecimal1(st.avgMoveSeconds)}ث", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiCoachChatScreen(
    settings: UserSettings,
    currentAnalysisFen: String,
    isOffline: Boolean,
    repository: ChessRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var fenInput by remember { mutableStateOf(currentAnalysisFen) }
    var question by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var messages by remember { mutableStateOf<List<Pair<Boolean, String>>>(emptyList()) }

    val parsedBoard = remember(fenInput) { ChessBoard.fromFen(fenInput.trim()) }
    val isFenValid = parsedBoard != null
    val board = parsedBoard ?: ChessBoard.initial()
    val coachReady = settings.hasApiKey && settings.aiExplanationEnabled && !isOffline

    val presetQuestions = listOf(
        "ما خطتي الأساسية في هذا الموقف؟",
        "ما أفضل نقلة مقترحة ولماذا؟",
        "ما أبرز نقاط الضعف لدي هنا؟"
    )

    fun sendQuestion(q: String) {
        if (q.isBlank() || !coachReady || loading || !isFenValid) return
        val userQ = q.trim()
        question = ""
        messages = messages + (true to userQ)
        loading = true
        scope.launch {
            val eval = withContext(Dispatchers.Default) {
                ChessEngine.evaluatePosition(board, settings.engineDepth.coerceAtMost(12))
            }
            val bestSan = eval.bestMove?.let { board.moveToSan(it) } ?: "—"
            val res = repository.askAiCoach(
                fen = board.toFen(),
                recentMovesSan = emptyList(),
                engineBestSan = bestSan,
                evalText = eval.formatScore(),
                questionArabic = userQ
            )
            val replyText = when (res) {
                is AiExplanationResult.Success -> res.sentence
                is AiExplanationResult.MissingKeyOrDisabled -> "يرجى تفعيل شرح الذكاء الاصطناعي وإدخال مفتاح API في الإعدادات."
                is AiExplanationResult.Error -> res.arabicMessage
            }
            messages = messages + (false to replyText)
            loading = false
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
                Text("المدرب الذكي التفاعلي", style = MaterialTheme.typography.headlineSmall)
            }
        }

        if (!coachReady) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = when {
                                isOffline -> "المدرب الذكي غير متاح في وضع عدم الاتصال."
                                !settings.hasApiKey -> "هذه الميزة معطّلة افتراضيًا لعدم وجود مفتاح API محفوظ."
                                else -> "فعّل خيار شرح الذكاء الاصطناعي من الإعدادات لاستخدام المدرب التفاعلي."
                            },
                            fontWeight = FontWeight.Bold
                        )
                        if (!isOffline) {
                            OutlinedButton(onClick = onNavigateToSettings) { Text("فتح الإعدادات") }
                        }
                    }
                }
            }
        }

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
                    { Text("صيغة FEN غير صالحة — أدخل وضعية صحيحة لإرسال السؤال.") }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presetQuestions.forEach { q ->
                    FilterChip(
                        selected = false,
                        onClick = { sendQuestion(q) },
                        enabled = coachReady && !loading && isFenValid,
                        label = { Text(q) }
                    )
                }
            }
        }

        items(messages) { (isUser, text) ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(if (isUser) "سؤالك:" else "المدرب الذكي:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (loading) {
            item { CircularProgressIndicator(modifier = Modifier.size(28.dp)) }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("اسأل المدرب عن الشطرنج...") },
                    enabled = coachReady,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { sendQuestion(question) },
                    enabled = coachReady && question.isNotBlank() && !loading && isFenValid
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال")
                }
            }
        }
    }
}

@Composable
fun TeachingScenariosScreen(
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val scenarios = AdvancedCurriculum.teachingScenarios
    var selected by remember { mutableStateOf(scenarios.first()) }
    var board by remember(selected.id) { mutableStateOf(ChessBoard.fromFen(selected.fen) ?: ChessBoard.initial()) }
    var feedback by remember(selected.id) { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("سيناريوهات تعليمية (ضد محرك ضعيف)", style = MaterialTheme.typography.headlineSmall)
            }
        }

        items(scenarios, key = { it.id }) { sc ->
            FilterChip(
                selected = selected.id == sc.id,
                onClick = { selected = sc },
                label = { Text("${sc.titleArabic} (${sc.levelArabic})") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(selected.titleArabic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("الهدف: ${selected.goalArabic}", style = MaterialTheme.typography.bodyMedium)
                    Text("التقييم المستهدف: ${selected.engineExpectedNoteArabic}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    ChessBoardView(
                        board = board,
                        interactive = true,
                        showCoordinates = showCoordinates,
                        palette = boardPalette,
                        pieceStyle = pieceStyle,
                        onMoveSelected = { mv ->
                            val next = board.applyMove(mv)
                            board = next
                            scope.launch {
                                val afterReply = if (next.getTermination() == GameTermination.ONGOING) {
                                    val (reply, _) = ChessEngine.pickEngineMoveForElo(next, selected.engineElo)
                                    next.applyMove(reply)
                                } else next
                                board = afterReply
                                val eval = ChessEngine.evaluatePosition(afterReply, 12)
                                feedback = "التقييم الحالي: ${eval.formatScore()}"
                            }
                        }
                    )
                    feedback?.let { Text(it, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                    OutlinedButton(onClick = {
                        board = ChessBoard.fromFen(selected.fen) ?: ChessBoard.initial()
                        feedback = null
                    }) {
                        Text("إعادة السيناريو")
                    }
                }
            }
        }
    }
}

@Composable
fun WatchMasterGamesScreen(
    repository: ChessRepository,
    isOffline: Boolean,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    onAnalyzeGame: (ImportedGameItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var broadcasts by remember { mutableStateOf<List<ImportedGameItem>>(emptyList()) }
    var selectedGame by remember { mutableStateOf<ImportedGameItem?>(null) }
    var ply by remember { mutableIntStateOf(0) }
    var infoMsg by remember { mutableStateOf<String?>(null) }
    var refreshNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(isOffline, refreshNonce) {
        val fallbackGames = MastersAndTrapsCurriculum.famousGames.take(6).map { g ->
            ImportedGameItem("مكتبة الأساتذة", g.whitePlayer, g.blackPlayer, "أستاذ كبير", "أستاذ كبير", "*", "كلاسيكي", "", g.openingArabic, g.pgn, g.year.toString())
        }
        if (!isOffline) {
            loading = true
            when (val fetched = repository.fetchMasterBroadcasts()) {
                is ApiResult.Success -> {
                    broadcasts = fetched.data.map { b ->
                        ImportedGameItem(
                            source = b.tournamentArabic,
                            whiteName = b.whiteName,
                            blackName = b.blackName,
                            whiteElo = "أستاذ كبير",
                            blackElo = "أستاذ كبير",
                            result = b.result,
                            timeControl = "بث مباشر",
                            eco = "",
                            openingName = b.roundTitle,
                            pgn = b.pgn,
                            dateLabel = "اليوم"
                        )
                    }
                    infoMsg = "تم تحميل ${ArabicFormatters.gamesCount(fetched.data.size)} من بث بطولات Lichess المباشرة."
                }
                is ApiResult.Error -> {
                    broadcasts = fallbackGames
                    infoMsg = fetched.arabicMessage
                }
            }
            loading = false
        } else {
            broadcasts = fallbackGames
            infoMsg = "وضع عدم الاتصال: تُعرض مباريات أساتذة محفوظة محليًا."
        }
    }

    val active = selectedGame
    val parsed = remember(active) { active?.let { PgnParser.parse(it.pgn) } }
    val boards = remember(parsed) {
        if (parsed == null) listOf(ChessBoard.initial())
        else mutableListOf(ChessBoard.initial()).apply { parsed.moves.forEach { add(last().applyMove(it.first)) } }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.LiveTv, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "مباريات الأساتذة المباشرة",
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (active != null) {
                    OutlinedButton(onClick = { selectedGame = null }) { Text("البثوث") }
                } else if (!isOffline) {
                    OutlinedButton(onClick = { refreshNonce += 1 }, enabled = !loading) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("تحديث")
                    }
                }
            }
        }

        if (loading) {
            item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        }
        infoMsg?.let { item { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } }

        if (active == null) {
            items(broadcasts) { itemGame ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedGame = itemGame
                        ply = 0
                    }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${itemGame.whiteName} ضد ${itemGame.blackName}",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${itemGame.source} • ${itemGame.openingName.ifBlank { itemGame.dateLabel }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${active.whiteName} ضد ${active.blackName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        ChessBoardView(
                            board = boards.getOrElse(ply) { boards.last() },
                            interactive = false,
                            showCoordinates = showCoordinates,
                            palette = boardPalette,
                            pieceStyle = pieceStyle
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { if (ply > 0) ply -= 1 }, enabled = ply > 0) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "السابق")
                            }
                            Text("نقلة $ply / ${(boards.size - 1).coerceAtLeast(0)}")
                            OutlinedButton(onClick = { if (ply < boards.lastIndex) ply += 1 }, enabled = ply < boards.lastIndex) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "التالي")
                            }
                        }
                        if (active.pgn.isNotBlank()) {
                            Button(onClick = { onAnalyzeGame(active) }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("حلل هذه المباراة")
                            }
                        } else {
                            Text("بث البطولة متاح للمتابعة؛ اختر مباراة مكتملة PGN لتحليلها تفصيليًا.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
