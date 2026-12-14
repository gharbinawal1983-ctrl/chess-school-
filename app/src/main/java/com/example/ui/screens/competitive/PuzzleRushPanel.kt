package com.example.ui.screens.competitive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.chess.PieceColor
import com.example.data.firebase.CloudRushScore
import com.example.data.firebase.FirebaseSyncRepository
import com.example.data.firebase.UiState
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import com.example.data.repository.BuiltInCurriculum
import com.example.data.repository.ChessRepository
import com.example.data.repository.TacticalPuzzle
import com.example.ui.components.ChessBoardView
import com.example.ui.theme.ArabicFormatters
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PuzzleRushSection(
    localBestScore: Int,
    userDisplayName: String?,
    isSignedIn: Boolean,
    syncRepo: FirebaseSyncRepository?,
    leaderboardState: UiState<List<CloudRushScore>>?,
    repository: ChessRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val sortedPuzzles = remember { BuiltInCurriculum.puzzles.sortedBy { it.rating } }

    var isRunning by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }
    var remainingSec by remember { mutableIntStateOf(180) }
    var lives by remember { mutableIntStateOf(3) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var bestStreakInRun by remember { mutableIntStateOf(0) }
    var puzzleIndex by remember { mutableIntStateOf(0) }
    var stepIndex by remember { mutableIntStateOf(0) }
    var currentPuzzle by remember { mutableStateOf(sortedPuzzles.first()) }
    var board by remember { mutableStateOf(ChessBoard.fromFen(sortedPuzzles.first().fen) ?: ChessBoard.initial()) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var cloudNotice by remember { mutableStateOf<String?>(null) }

    fun loadRushPuzzle(idx: Int) {
        val next = sortedPuzzles[idx % sortedPuzzles.size]
        currentPuzzle = next
        board = ChessBoard.fromFen(next.fen) ?: ChessBoard.initial()
        stepIndex = 0
    }

    fun finishRun() {
        isRunning = false
        isFinished = true
        scope.launch {
            repository.settingsRepository.recordPuzzleRushScore(score)
            if (isSignedIn && syncRepo != null) {
                val res = syncRepo.submitPuzzleRushScore(
                    displayName = userDisplayName ?: "متسابق الشطرنج",
                    score = score,
                    streak = bestStreakInRun
                )
                cloudNotice = if (res.isSuccess) {
                    "تم تسجيل نتيجتك ($score) في لوحة المتصدرين السحابية ✓"
                } else {
                    "حُفظت النتيجة محليًا؛ تعذر تحديث الترتيب السحابي حاليًا."
                }
            }
        }
    }

    fun startNewRun() {
        remainingSec = 180
        lives = 3
        score = 0
        streak = 0
        bestStreakInRun = 0
        puzzleIndex = 0
        isFinished = false
        isRunning = true
        feedback = "ابدأ! حل أكبر عدد من الألغاز خلال 3 دقائق."
        cloudNotice = null
        loadRushPuzzle(0)
    }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        while (isRunning && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
            if (remainingSec <= 0) {
                finishRun()
            }
        }
    }

    val mins = remainingSec / 60
    val secs = remainingSec % 60
    val timerText = String.format(java.util.Locale.US, "%d:%02d", mins, secs)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("سباق الألغاز (Puzzle Rush — 3 دقائق)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.small) {
                        Text(
                            text = "أفضل نتيجة: ${maxOf(localBestScore, score)}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Timer, contentDescription = "الوقت المتبقي", modifier = Modifier.size(18.dp))
                        Text(timerText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Text("النقاط: $score • السلسلة: $streak", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(3) { i ->
                            Icon(
                                imageVector = if (i < lives) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (i < lives) "فرصة متبقية" else "فرصة مفقودة",
                                tint = if (i < lives) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = ::startNewRun,
                    modifier = Modifier.fillMaxWidth().testTag("puzzle_rush_start_btn")
                ) {
                    Icon(if (isRunning) Icons.Default.Refresh else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isRunning) "إعادة السباق من البداية" else "ابدأ سباق الـ 3 دقائق")
                }
            }
        }

        if (isRunning) {
            val initialSide = ChessBoard.fromFen(currentPuzzle.fen)?.sideToMove ?: PieceColor.WHITE
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${currentPuzzle.titleArabic} • تصنيف ${currentPuzzle.rating} • ${if (board.sideToMove == PieceColor.WHITE) "دور الأبيض" else "دور الأسود"}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    ChessBoardView(
                        board = board,
                        flipped = initialSide == PieceColor.BLACK,
                        interactive = true,
                        showCoordinates = showCoordinates,
                        palette = boardPalette,
                        pieceStyle = pieceStyle,
                        onMoveSelected = { move ->
                            val expected = currentPuzzle.solutionUci.getOrNull(stepIndex)
                            if (expected != null && move.toUci() == expected) {
                                var nextBoard = board.applyMove(move)
                                var nextStep = stepIndex + 1
                                val autoReply = currentPuzzle.solutionUci.getOrNull(nextStep)
                                if (autoReply != null && nextStep < currentPuzzle.solutionUci.lastIndex) {
                                    nextBoard.applyUciMove(autoReply)?.let {
                                        nextBoard = it.first
                                        nextStep += 1
                                    }
                                }
                                board = nextBoard
                                stepIndex = nextStep
                                if (nextStep >= currentPuzzle.solutionUci.size) {
                                    streak += 1
                                    if (streak > bestStreakInRun) bestStreakInRun = streak
                                    val bonus = 1 + (streak / 4)
                                    score += bonus
                                    feedback = "صحيح (+$bonus)! انتقل للغز التالي ⚡"
                                    puzzleIndex += 1
                                    loadRushPuzzle(puzzleIndex)
                                }
                            } else {
                                lives -= 1
                                streak = 0
                                if (lives <= 0) {
                                    feedback = "انتهت المحاولات الثلاث! نتيجتك النهائية: $score"
                                    finishRun()
                                } else {
                                    feedback = "نقلة خاطئة! تبقى ${ArabicFormatters.countPhrase(lives, "فرصة واحدة", "فرصتان", "فرص", "فرصة")}."
                                    puzzleIndex += 1
                                    loadRushPuzzle(puzzleIndex)
                                }
                            }
                        }
                    )
                }
            }
        }

        feedback?.let { msg ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Text(msg, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
        }

        if (isFinished) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("انتهى السباق!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("النتيجة النهائية: $score نقطة • أطول سلسلة متتالية: $bestStreakInRun")
                    cloudNotice?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
                }
            }
        }

        // Leaderboard section
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("ترتيب أفضل نتائج Puzzle Rush", style = MaterialTheme.typography.titleMedium)
                }
                if (!isSignedIn || leaderboardState == null) {
                    Text(
                        text = "أفضل نتيجة محلية محفوظة: $localBestScore نقطة. سجّل الدخول عبر Google لمنافسة الآخرين على الترتيب السحابي!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    when (leaderboardState) {
                        is UiState.Loading -> Text("جاري تحميل الترتيب...", style = MaterialTheme.typography.bodySmall)
                        is UiState.Error -> Text(leaderboardState.arabicMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        is UiState.Success -> {
                            val rows = leaderboardState.data
                            if (rows.isEmpty()) {
                                Text("كن أول من يسجل نتيجة في الترتيب العام!", style = MaterialTheme.typography.bodySmall)
                            } else {
                                rows.take(10).forEachIndexed { idx, entry ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${idx + 1}. ${entry.displayName}", fontWeight = FontWeight.Bold)
                                        Text("${entry.bestScore} نقطة (سلسلة ${entry.bestStreak})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
