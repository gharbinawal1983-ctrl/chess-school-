package com.example.ui.screens.competitive

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.PieceColor
import com.example.data.firebase.FirebaseSyncRepository
import com.example.data.firebase.GoogleSignInButton
import com.example.data.firebase.signOutFromFirebase
import com.example.data.local.BoardPalette
import com.example.data.local.OpeningMasteryEntity
import com.example.data.local.PieceStyle
import com.example.data.local.RepertoireEntity
import com.example.data.local.SavedGameEntity
import com.example.data.local.UserSettings
import com.example.data.repository.ChessRepository
import com.example.data.repository.CrossGameAnalyticsEngine
import com.example.data.repository.TacticalPuzzle
import com.example.ui.components.ChessBoardView
import com.example.ui.theme.ClsBest
import com.example.ui.theme.ClsBlunder
import com.example.ui.theme.ClsInaccuracy
import com.example.ui.theme.ClsMistake
import kotlinx.coroutines.launch

enum class MyStatsTab(val arabicTitle: String) {
    DASHBOARD("لوحة الأداء والرسوم"),
    PATTERNS("كشف الأنماط الخاطئة"),
    GAME_PUZZLES("ألغاز من مبارياتك")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyStatsAndMistakePuzzlesScreen(
    currentUid: String?,
    currentUserDisplayName: String?,
    currentUserEmail: String?,
    settings: UserSettings,
    savedGames: List<SavedGameEntity>,
    openingMastery: List<OpeningMasteryEntity>,
    repertoires: List<RepertoireEntity>,
    totalPuzzlesSolved: Int,
    completedLessonsCount: Int,
    repository: ChessRepository,
    syncRepo: FirebaseSyncRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf(MyStatsTab.DASHBOARD) }
    var syncBusy by remember { mutableStateOf(false) }
    var syncStatus by remember { mutableStateOf<String?>(null) }

    val diagnostic = remember(savedGames, openingMastery) {
        CrossGameAnalyticsEngine.analyzeAcrossGames(savedGames, openingMastery, repository)
    }
    val gamePuzzles = remember(savedGames) {
        CrossGameAnalyticsEngine.extractPuzzlesFromUserGames(savedGames, repository)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.QueryStats, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("إحصاءاتي والمزامنة السحابية", style = MaterialTheme.typography.headlineSmall)
            }
        }

        // Google Sign-In & Cloud Sync Card (Guest local fallback + 1-tap Sign-In)
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (currentUid == null) {
                        Text("وضع الضيف المحلي (محفوظ على الجهاز)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "جميع مبارياتك وألغازك محفوظة محليًا في Room. سجّل الدخول عبر Google لمزامنة تقدمك والريبيرتوار ونتائج Puzzle Rush عبر أجهزتك.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        GoogleSignInButton(
                            onAuthSuccess = { syncStatus = "مرحبًا! تم تسجيل الدخول بنجاح، يمكنك مزامنة تقدمك الآن." },
                            onAuthError = { err -> syncStatus = err }
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(currentUserDisplayName ?: "حساب متصل", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (!currentUserEmail.isNullOrBlank()) {
                                        Text(currentUserEmail, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    signOutFromFirebase(context, scope) {
                                        syncStatus = "تم تسجيل الخروج. ما زالت بياناتك المحلية محفوظة على الجهاز."
                                    }
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("خروج")
                            }
                        }

                        Button(
                            onClick = {
                                syncBusy = true
                                syncStatus = null
                                scope.launch {
                                    val summary = FirebaseSyncRepository.buildSyncSummaryJson(
                                        savedGamesCount = savedGames.size,
                                        totalPuzzlesSolved = totalPuzzlesSolved,
                                        completedLessonsCount = completedLessonsCount,
                                        repertoiresCount = repertoires.size,
                                        avgAccuracy = diagnostic.overallAvgAccuracy
                                    )
                                    val pRes = syncRepo.syncUserProfileAndProgress(
                                        displayName = currentUserDisplayName ?: "لاعب شطرنج",
                                        email = currentUserEmail,
                                        puzzleRushBest = settings.puzzleRushBest,
                                        dailyStreak = settings.dailyStreak,
                                        syncedGamesCount = savedGames.size,
                                        avgAccuracy = diagnostic.overallAvgAccuracy,
                                        summaryJson = summary
                                    )
                                    val rRes = syncRepo.syncRepertoireToCloud(repertoires)
                                    syncBusy = false
                                    syncStatus = if (pRes.isSuccess && rRes.isSuccess) {
                                        "تمت مزامنة ملفك الشخصي و${rRes.getOrDefault(0)} ريبيرتوار مع السحابة ✓"
                                    } else {
                                        pRes.exceptionOrNull()?.message ?: "تعذر إكمال المزامنة السحابية."
                                    }
                                }
                            },
                            enabled = !syncBusy && !isOffline,
                            modifier = Modifier.fillMaxWidth().testTag("cloud_sync_now_btn")
                        ) {
                            if (syncBusy) CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            else {
                                Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("مزامنة تقدمي مع السحابة الآن")
                            }
                        }
                    }
                    syncStatus?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
                }
            }
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MyStatsTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.arabicTitle) },
                        modifier = Modifier.testTag("mystats_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        when (activeTab) {
            MyStatsTab.DASHBOARD -> {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KpiSmallCard("متوسط الدقة", if (diagnostic.overallAvgAccuracy > 0) "${diagnostic.overallAvgAccuracy}%" else "—", Modifier.weight(1f))
                        KpiSmallCard("مباريات محللة", "${diagnostic.analyzedGamesCount}", Modifier.weight(1f))
                        KpiSmallCard("Puzzle Rush", "${settings.puzzleRushBest}", Modifier.weight(1f))
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("مقارنة مع مستوى التدريب", style = MaterialTheme.typography.titleMedium)
                            Text(diagnostic.levelBenchmarkArabic, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("منحنى تطوّر الدقة (آخر 10 مباريات)", style = MaterialTheme.typography.titleMedium)
                            if (diagnostic.accuracyTrend.isEmpty()) {
                                Text("حلّل مباراة واحدة على الأقل لعرض المنحنى البياني.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                val lineColor = MaterialTheme.colorScheme.primary
                                val barColor = MaterialTheme.colorScheme.secondary
                                Canvas(modifier = Modifier.fillMaxWidth().height(140.dp).padding(6.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val stepX = w / diagnostic.accuracyTrend.size.coerceAtLeast(1)
                                    val path = Path()
                                    diagnostic.accuracyTrend.forEachIndexed { idx, pair ->
                                        val x = stepX * idx + stepX / 2f
                                        val y = h - (pair.second.coerceIn(0, 100) / 100f) * h
                                        drawRoundRect(
                                            color = barColor.copy(alpha = 0.25f),
                                            topLeft = Offset(x - 10.dp.toPx(), y),
                                            size = Size(20.dp.toPx(), h - y),
                                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                        )
                                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                        drawCircle(lineColor, radius = 4.5.dp.toPx(), center = Offset(x, y))
                                    }
                                    if (diagnostic.accuracyTrend.size > 1) {
                                        drawPath(path, lineColor, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("توزيع الأخطاء حسب مرحلة اللعب", style = MaterialTheme.typography.titleMedium)
                            val totalPhase = (diagnostic.openingErrorsTotal + diagnostic.middlegameErrorsTotal + diagnostic.endgameErrorsTotal).coerceAtLeast(1)
                            PhaseBarRow("الافتتاح", diagnostic.openingErrorsTotal, totalPhase, ClsInaccuracy)
                            PhaseBarRow("وسط المباراة", diagnostic.middlegameErrorsTotal, totalPhase, ClsMistake)
                            PhaseBarRow("النهايات", diagnostic.endgameErrorsTotal, totalPhase, ClsBlunder)
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("نسبة النجاح والدقة حسب الافتتاح", style = MaterialTheme.typography.titleMedium)
                            if (diagnostic.openingStats.isEmpty()) {
                                Text("ستظهر إحصاءات افتتاحياتك هنا بعد تحليل المباريات أو التدرب في الافتتاحيات.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                diagnostic.openingStats.forEach { st ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${st.openingArabic} (${st.gamesCount})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        Text("نجاح ${st.winRatePercent}% • دقة ${st.avgAccuracy}%", style = MaterialTheme.typography.labelMedium, color = ClsBest)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            MyStatsTab.PATTERNS -> {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("كاشف الأنماط الخاطئة التلقائي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = if (diagnostic.isPatternDetectionUnlocked) {
                                    "مفعّل! تم تحليل ${diagnostic.analyzedGamesCount} مباريات واستخراج أنماط أخطائك المتكررة:"
                                } else {
                                    "يتفعل الكشف التلقائي عند تحليل ${diagnostic.patternUnlockThreshold} مباريات (${diagnostic.analyzedGamesCount}/${diagnostic.patternUnlockThreshold} مكتملة)."
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                            LinearProgressIndicator(
                                progress = { (diagnostic.analyzedGamesCount.toFloat() / diagnostic.patternUnlockThreshold).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                items(diagnostic.detectedPatterns, key = { it.id }) { pat ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text(pat.titleArabic, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small) {
                                    Text(pat.severityArabic, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Text(pat.detailArabic, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            MyStatsTab.GAME_PUZZLES -> {
                item {
                    MistakePuzzlesGeneratorSection(
                        puzzles = gamePuzzles,
                        boardPalette = boardPalette,
                        pieceStyle = pieceStyle,
                        showCoordinates = showCoordinates
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiSmallCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PhaseBarRow(label: String, count: Int, total: Int, barColor: Color) {
    val frac = (count.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(80.dp))
        Box(
            modifier = Modifier.weight(1f).height(14.dp).background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(frac.coerceAtLeast(if (count > 0) 0.05f else 0f)).height(14.dp).background(barColor, MaterialTheme.shapes.small)
            )
        }
        Text("$count", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(28.dp))
    }
}

@Composable
private fun MistakePuzzlesGeneratorSection(
    puzzles: List<TacticalPuzzle>,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean
) {
    var index by remember { mutableIntStateOf(0) }
    val active = puzzles.getOrNull(index % puzzles.size.coerceAtLeast(1))
    var board by remember(active?.id) {
        mutableStateOf(active?.let { ChessBoard.fromFen(it.fen) } ?: ChessBoard.initial())
    }
    var solved by remember(active?.id) { mutableStateOf(false) }
    var feedback by remember(active?.id) { mutableStateOf<String?>(null) }

    if (active == null) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Extension, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("مولّد الألغاز من مبارياتك", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "عند تحليل مبارياتك في تبويب «التحليل»، تُستخرج المواقف التي أخطأت فيها وتُحوَّل تلقائيًا إلى ألغاز تفاعلية تتدرّب عليها هنا!",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        return
    }

    val side = ChessBoard.fromFen(active.fen)?.sideToMove ?: PieceColor.WHITE
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("لغز من مباراتك (${index + 1}/${puzzles.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { index = (index + 1) % puzzles.size }) { Text("التالي") }
            }
            Text(active.titleArabic, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(active.hintArabic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ChessBoardView(
                board = board,
                flipped = side == PieceColor.BLACK,
                interactive = !solved,
                showCoordinates = showCoordinates,
                palette = boardPalette,
                pieceStyle = pieceStyle,
                onMoveSelected = { move ->
                    val expected = active.solutionUci.firstOrNull()
                    if (move.toUci() == expected) {
                        board = board.applyMove(move)
                        solved = true
                        feedback = "ممتاز! صحّحت خطأ مباراتك بنجاح ✓ (${active.hintArabic})"
                    } else {
                        feedback = "ليست النقلة الأفضل! ${active.hintArabic}"
                    }
                }
            )
            feedback?.let { Text(it, color = if (solved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold) }
        }
    }
}
