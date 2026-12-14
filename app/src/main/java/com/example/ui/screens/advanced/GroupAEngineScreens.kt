package com.example.ui.screens.advanced

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.EngineEvaluation
import com.example.chess.MoveClassification
import com.example.chess.Square
import com.example.data.local.BoardPalette
import com.example.data.local.OpeningMasteryEntity
import com.example.data.local.PieceStyle
import com.example.data.local.SavedGameEntity
import com.example.data.remote.EngineComparisonSnapshot
import com.example.data.repository.AdvancedCurriculum
import com.example.data.repository.ChessRepository
import com.example.ui.components.BoardArrow
import com.example.ui.components.ChessBoardView
import com.example.ui.theme.ClsBest
import com.example.ui.theme.ClsBlunder
import com.example.ui.theme.ClsInaccuracy
import com.example.ui.theme.ClsMistake
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiEngineComparisonScreen(
    repository: ChessRepository,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    engineDepth: Int,
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val samplePositions = remember {
        listOf(
            "الوضعية الابتدائية" to ChessBoard.STARTING_FEN,
            "افتتاح إيطالي" to "r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            "مناورة تكتيكية" to "2qr2k1/5ppp/8/8/8/3Q4/5PPP/3R2K1 w - - 0 1",
            "نهاية معقدة" to "8/5pp1/6k1/8/3B4/4K3/5PP1/6n1 w - - 0 1"
        )
    }
    var fenInput by remember { mutableStateOf(samplePositions[1].second) }
    var board by remember { mutableStateOf(ChessBoard.fromFen(samplePositions[1].second) ?: ChessBoard.initial()) }
    var snapshot by remember { mutableStateOf<EngineComparisonSnapshot?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var fenError by remember { mutableStateOf<String?>(null) }
    val isFenValid = remember(fenInput) { ChessBoard.fromFen(fenInput.trim()) != null }

    fun runCompare(targetFen: String) {
        val parsed = ChessBoard.fromFen(targetFen.trim())
        if (parsed == null) {
            fenError = "صيغة FEN غير صالحة. تأكد من الحقول الستة ووجود الملكين."
            return
        }
        fenError = null
        board = parsed
        isLoading = true
        scope.launch {
            snapshot = repository.advancedRemote.compareEngines(parsed, engineDepth, isOffline)
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { runCompare(fenInput) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("مقارنة المحركات", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                samplePositions.forEach { (label, fen) ->
                    FilterChip(
                        selected = fenInput == fen,
                        onClick = {
                            fenInput = fen
                            runCompare(fen)
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = fenInput,
                onValueChange = {
                    fenInput = it
                    fenError = null
                },
                label = { Text("وضعية FEN للمقارنة") },
                isError = !isFenValid,
                supportingText = if (!isFenValid || fenError != null) {
                    { Text(fenError ?: "صيغة FEN غير صالحة حاليًا.") }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (isOffline) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "وضع عدم الاتصال: تُجرى المقارنة بالمحرك المحلي فقط، والمقارنة السحابية متوقفة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { runCompare(fenInput) },
                enabled = !isLoading && isFenValid,
                modifier = Modifier.testTag("compare_engines_btn")
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                else Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("تشغيل المقارنة الآن")
            }
        }
        item {
            val arrows = listOfNotNull(
                snapshot?.primaryEval?.bestMove?.let { BoardArrow(it.from, it.to, Color(0xCC1B8A5A)) },
                snapshot?.secondaryEval?.bestMove?.let { BoardArrow(it.from, it.to, Color(0xCC2563EB)) }
            )
            ChessBoardView(
                board = board,
                interactive = false,
                showCoordinates = showCoordinates,
                palette = boardPalette,
                pieceStyle = pieceStyle,
                arrows = arrows
            )
        }
        snapshot?.let { snap ->
            if (snap.hasStrongDisagreement) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = ClsMistake)
                            Text(
                                text = "اختلاف ملحوظ بين المحركين يتجاوز 50 سنتي بيدق (${snap.centipawnDiff} cp)!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EngineCompareCard(
                        title = snap.primaryNameArabic,
                        evalText = snap.primaryEval.formatScore(),
                        bestMove = snap.primaryEval.bestMoveSan ?: "—",
                        highlight = snap.hasStrongDisagreement,
                        modifier = Modifier.weight(1f)
                    )
                    EngineCompareCard(
                        title = snap.secondaryNameArabic,
                        evalText = snap.secondaryEval?.formatScore() ?: "غير متاح",
                        bestMove = snap.secondaryEval?.bestMoveSan ?: "قيد التطوير (LC0)",
                        highlight = snap.hasStrongDisagreement,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            snap.noticeArabic?.let { note ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isOffline) {
                                TextButton(onClick = { runCompare(fenInput) }) {
                                    Text("إعادة الفحص")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EngineCompareCard(
    title: String,
    evalText: String,
    bestMove: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text("التقييم: $evalText", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text("أفضل نقلة: $bestMove", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun CalculationTrainingScreen(
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val drills = AdvancedCurriculum.calculationDrills
    var idx by remember { mutableIntStateOf(0) }
    val active = drills[idx]

    var board by remember(active.id) { mutableStateOf(ChessBoard.fromFen(active.fen) ?: ChessBoard.initial()) }
    var playerLineSan by remember(active.id) { mutableStateOf<List<String>>(emptyList()) }
    var playerLineUci by remember(active.id) { mutableStateOf<List<String>>(emptyList()) }
    var treeExpanded by remember(active.id) { mutableStateOf(true) }
    var finalEval by remember(active.id) { mutableStateOf<EngineEvaluation?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("تدريب الحساب (${idx + 1}/${drills.size})", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(active.titleArabic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(active.ideaArabic, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            ChessBoardView(
                board = board,
                interactive = playerLineUci.size < active.expectedLineUci.size + 1,
                showCoordinates = showCoordinates,
                palette = boardPalette,
                pieceStyle = pieceStyle,
                onMoveSelected = { move ->
                    val san = board.moveToSan(move)
                    val next = board.applyMove(move)
                    board = next
                    playerLineSan = playerLineSan + san
                    playerLineUci = playerLineUci + move.toUci()
                }
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        scope.launch {
                            finalEval = ChessEngine.evaluatePosition(board, uiDepth = 14, timeLimitMs = 450L)
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("calc_evaluate_line_btn")
                ) {
                    Text("تقييم نهاية التفريع")
                }
                OutlinedButton(
                    onClick = {
                        board = ChessBoard.fromFen(active.fen) ?: ChessBoard.initial()
                        playerLineSan = emptyList()
                        playerLineUci = emptyList()
                        finalEval = null
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("إعادة")
                }
                OutlinedButton(onClick = { idx = (idx + 1) % drills.size }) {
                    Text("التالي")
                }
            }
        }

        // Collapsible Variations Tree
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { treeExpanded = !treeExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("شجرة التفريعات (خطك مقابل خط المحرك)", style = MaterialTheme.typography.titleSmall)
                        Icon(if (treeExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                    }
                    AnimatedVisibility(visible = treeExpanded) {
                        Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "• خطك المحسوب: ${if (playerLineSan.isEmpty()) "لم تحسب نقلات بعد" else playerLineSan.joinToString(" → ")}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "• خط المحرك المتوقع: ${active.expectedLineSanArabic}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val matched = playerLineUci == active.expectedLineUci
                            if (playerLineUci.isNotEmpty()) {
                                Text(
                                    text = if (matched) "مطابقة كاملة لتفريع المحرك! ✓" else "تفريع مختلف — افحص التقييم أدناه.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (matched) ClsBest else ClsInaccuracy
                                )
                            }
                            finalEval?.let { ev ->
                                Text(
                                    text = "تقييم الوضعية النهائية بعد تفريعك: ${ev.formatScore()} (أفضل رد: ${ev.bestMoveSan ?: "—"})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdvancedStatsScreen(
    repository: ChessRepository,
    savedGames: List<SavedGameEntity>,
    openingMastery: List<OpeningMasteryEntity>,
    modifier: Modifier = Modifier
) {
    val analyzedGames = remember(savedGames) { savedGames.filter { it.analyzed } }
    val allAnalyzedMoves = remember(analyzedGames) {
        analyzedGames.flatMap { game ->
            repository.deserializeAnalysis(ChessBoard.initial(), game.analysisJson)
        }
    }
    val countsByType = remember(allAnalyzedMoves) {
        MoveClassification.entries.associateWith { cls ->
            allAnalyzedMoves.count { it.classification == cls }
        }
    }
    val squareErrors = remember(allAnalyzedMoves) {
        val map = IntArray(64)
        allAnalyzedMoves
            .filter {
                it.classification == MoveClassification.MISTAKE ||
                    it.classification == MoveClassification.BLUNDER
            }
            .forEach { m ->
                map[m.move.to.index]++
            }
        map
    }
    val top5Openings = remember(openingMastery) {
        openingMastery.sortedByDescending { it.masteryPercent }.take(5)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.QueryStats, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("الإحصاءات المتقدمة", style = MaterialTheme.typography.headlineSmall)
            }
        }

        // 1. Accuracy / Distribution by move type
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("توزيع النقلات حسب الدقة", style = MaterialTheme.typography.titleMedium)
                    val total = allAnalyzedMoves.size.coerceAtLeast(1).toFloat()
                    MoveClassification.entries.forEach { cls ->
                        val count = countsByType[cls] ?: 0
                        val frac = count / total
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(cls.arabicLabel, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(72.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac.coerceAtLeast(if (count > 0) 0.05f else 0f))
                                        .height(14.dp)
                                        .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small)
                                )
                            }
                            Text("$count", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(28.dp))
                        }
                    }
                }
            }
        }

        // 2. Improvement Curve over time
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("منحنى تطور الدقة عبر الزمن", style = MaterialTheme.typography.titleMedium)
                    if (analyzedGames.isEmpty()) {
                        Text("حلّل مبارياتك ليظهر منحنى التطور هنا.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        val series = analyzedGames.take(10).reversed().map { (it.whiteAccuracy + it.blackAccuracy) / 2 }
                        val lineColor = MaterialTheme.colorScheme.primary
                        val barColor = MaterialTheme.colorScheme.secondary
                        Canvas(modifier = Modifier.fillMaxWidth().height(130.dp).padding(6.dp)) {
                            val w = size.width
                            val h = size.height
                            val stepX = w / series.size.coerceAtLeast(1)
                            val path = Path()
                            series.forEachIndexed { i, acc ->
                                val x = stepX * i + stepX / 2f
                                val y = h - (acc.coerceIn(0, 100) / 100f) * h
                                drawRoundRect(
                                    color = barColor.copy(alpha = 0.25f),
                                    topLeft = Offset(x - 10.dp.toPx(), y),
                                    size = Size(20.dp.toPx(), h - y),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                drawCircle(lineColor, radius = 4.5.dp.toPx(), center = Offset(x, y))
                            }
                            if (series.size > 1) {
                                drawPath(path, lineColor, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
                            }
                        }
                    }
                }
            }
        }

        // 3. Top 5 Best-Performing Openings
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("أفضل 5 افتتاحيات أداءً", style = MaterialTheme.typography.titleMedium)
                    if (top5Openings.isEmpty()) {
                        Text("تدرّب على الافتتاحيات في مدرب الافتتاحيات لعرض أعلى 5 افتتاحيات.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        top5Openings.forEachIndexed { idx, op ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${idx + 1}. ${op.arabicName} (${op.eco})", style = MaterialTheme.typography.bodyMedium)
                                Text("${op.masteryPercent}%", fontWeight = FontWeight.Bold, color = ClsBest)
                            }
                        }
                    }
                }
            }
        }

        // 4. Error Heatmap on 8x8 Board
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الخريطة الحرارية لمربعات الأخطاء", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "توضح المربعات التي يكثر فيها الوقوع في أخطاء أو أخطاء فادحة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val maxErr = (squareErrors.maxOrNull() ?: 1).coerceAtLeast(1)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                            for (vr in 0..7) {
                                val rank = 7 - vr
                                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    for (file in 0..7) {
                                        val sq = Square.of(file, rank)
                                        val errs = squareErrors[sq.index]
                                        val intensity = (errs.toFloat() / maxErr).coerceIn(0f, 1f)
                                        val base = if ((file + rank) % 2 != 0) Color(0xFFEEEED2) else Color(0xFF769656)
                                        val tint = if (errs > 0) ClsBlunder.copy(alpha = 0.25f + intensity * 0.65f) else base
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                                .background(tint),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (errs > 0) {
                                                Text("$errs", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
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
    }
}
