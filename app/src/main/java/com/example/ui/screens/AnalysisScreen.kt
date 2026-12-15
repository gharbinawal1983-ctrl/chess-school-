package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.LastPage
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArabicFormatters
import com.example.chess.ChessEngine
import com.example.chess.MoveClassification
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import com.example.ui.components.BoardArrow
import com.example.ui.components.ChessBoardView
import com.example.ui.components.CornerCoachOverlay
import com.example.ui.components.MoveClassificationBadge
import com.example.ui.components.VerticalEvalBar
import com.example.ui.components.classificationColor
import com.example.ui.viewmodel.AnalysisUiState
import com.example.ui.viewmodel.AnalysisViewModel
import com.example.ui.viewmodel.ImportPlatform

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalysisScreen(
    state: AnalysisUiState,
    viewModel: AnalysisViewModel,
    boardPalette: BoardPalette,
    showCoordinates: Boolean,
    onOpenGameReview: () -> Unit,
    onNavigateToSettings: () -> Unit,
    pieceStyle: PieceStyle = PieceStyle.CLASSIC,
    showLegalMoveDots: Boolean = true,
    highlightLastMove: Boolean = true,
    isOffline: Boolean = false,
    focusMode: Boolean = false,
    onToggleFocusMode: () -> Unit = {},
    onSelectBoardPalette: (BoardPalette) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showPgnDialog by remember { mutableStateOf(false) }
    var pgnInput by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    DisposableEffect(viewModel) {
        onDispose {
            viewModel.stopActiveAnalysis()
        }
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val pgnFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { content ->
                viewModel.loadPgnText(content)
            }
        }
    }

    val currentBoard by remember(state.boardsTimeline, state.currentPly) {
        derivedStateOf { state.boardsTimeline.getOrElse(state.currentPly) { state.boardsTimeline.first() } }
    }
    val currentMove by remember(state.rawMoves, state.currentPly) {
        derivedStateOf { if (state.currentPly > 0) state.rawMoves.getOrNull(state.currentPly - 1)?.first else null }
    }
    val currentAnalyzed by remember(state.analyzedMoves, state.currentPly) {
        derivedStateOf { if (state.currentPly > 0) state.analyzedMoves.getOrNull(state.currentPly - 1) else null }
    }

    val bestArrow = remember(currentAnalyzed, state.currentEval, state.tablebaseResult) {
        val tbUci = state.tablebaseResult?.bestMoveUci
        val uci = tbUci ?: currentAnalyzed?.bestMoveUci ?: state.currentEval.bestMove?.toUci()
        if (uci != null && uci.length >= 4) {
            val from = Square.fromAlgebraic(uci.take(2))
            val to = Square.fromAlgebraic(uci.substring(2, 4))
            if (from != null && to != null) listOf(BoardArrow(from, to, Color(0xCC1B8A5A))) else emptyList()
        } else emptyList()
    }
    val activeAnalyzed = currentAnalyzed
    val celebrationKey = remember(activeAnalyzed, state.isAnalyzing, state.isAutoPlaying) {
        if (activeAnalyzed != null &&
            !state.isAnalyzing &&
            !state.isAutoPlaying &&
            (activeAnalyzed.classification == MoveClassification.BRILLIANT ||
                activeAnalyzed.classification == MoveClassification.GREAT)
        ) {
            "${activeAnalyzed.ply}_${activeAnalyzed.classification.name}"
        } else null
    }
    val classificationSummaryCounts = remember(state.analyzedMoves) {
        MoveClassification.entries.mapNotNull { cls ->
            val whiteCount = state.analyzedMoves.count { it.ply % 2 == 1 && it.classification == cls }
            val blackCount = state.analyzedMoves.count { it.ply % 2 == 0 && it.classification == cls }
            val total = whiteCount + blackCount
            if (total > 0) Triple(cls, whiteCount, blackCount) else null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            Key.DirectionRight -> {
                                viewModel.jumpToPly(state.currentPly + 1, fromUser = true)
                                true
                            }
                            Key.DirectionLeft -> {
                                viewModel.jumpToPly(state.currentPly - 1, fromUser = true)
                                true
                            }
                            Key.Spacebar -> {
                                viewModel.toggleAutoPlay()
                                true
                            }
                            Key.MoveHome -> {
                                viewModel.jumpToPly(0, fromUser = true)
                                true
                            }
                            Key.MoveEnd -> {
                                viewModel.jumpToPly(state.boardsTimeline.lastIndex, fromUser = true)
                                true
                            }
                            else -> false
                        }
                    } else false
                },
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        // Import Panel (hidden in Focus Mode)
        if (!focusMode) {
        item(key = "import_panel") {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("استيراد مباراة للتحليل", style = MaterialTheme.typography.titleMedium)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ImportPlatform.entries.forEach { platform ->
                            FilterChip(
                                selected = state.selectedPlatform == platform,
                                onClick = { viewModel.selectPlatform(platform) },
                                label = { Text(platform.arabicLabel) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        OutlinedButton(onClick = { showPgnDialog = true }) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("لصق PGN")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = state.usernameInput,
                            onValueChange = viewModel::updateUsername,
                            label = { Text("اسم المستخدم في ${state.selectedPlatform.arabicLabel}") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_username_input")
                        )
                        Button(
                            onClick = viewModel::importGames,
                            enabled = !isOffline && !state.isFetchingGames && state.usernameInput.isNotBlank(),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("import_fetch_button")
                        ) {
                            if (state.isFetchingGames) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CloudDownload, contentDescription = "استيراد")
                            }
                        }
                    }

                    if (isOffline) {
                        Text(
                            text = "الاستيراد السحابي معطل في وضع عدم الاتصال — يمكنك لصق PGN أو استيراد ملف محلي.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    state.errorMessage?.let { err ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = err,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isOffline && state.usernameInput.isNotBlank() && !state.isFetchingGames) {
                                TextButton(onClick = viewModel::importGames) {
                                    Text("إعادة المحاولة")
                                }
                            }
                        }
                    }
                    state.statusMessage?.let { msg ->
                        Text(msg, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        }

        // Imported games selector list or Empty-state CTA
        if (!focusMode && state.importedGames.isEmpty() && state.rawMoves.isEmpty() && !state.isFetchingGames) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ابدأ بتحليل مباراتك الأولى", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "أدخل اسم المستخدم في Chess.com أو Lichess أعلاه، أو الصق نص PGN مباشرًا لتقييم كل نقلة بالمحرك.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedButton(onClick = { showPgnDialog = true }) {
                            Text("لصق PGN الآن")
                        }
                    }
                }
            }
        }
        if (!focusMode && state.importedGames.isNotEmpty()) {
            item {
                Text("المباريات المستوردة (${ArabicFormatters.gamesCount(state.importedGames.size)})", style = MaterialTheme.typography.titleSmall)
            }
            items(
                items = state.importedGames.take(6),
                key = { game -> "${game.whiteName}_${game.blackName}_${game.dateLabel}_${game.pgn.hashCode()}" }
            ) { game ->
                val isSelected = state.activeGameItem == game
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openGameForAnalysis(game) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${game.whiteName} (${game.whiteElo}) × ${game.blackName} (${game.blackElo})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${game.timeControl} • ${game.openingName.ifBlank { game.eco }} • ${ArabicFormatters.formatDateLabel(game.dateLabel)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = game.result,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Board + Eval Bar
        item(key = "board_and_eval") {
            state.activeGameItem?.let { g ->
                Text(
                    text = "${g.whiteName} ضد ${g.blackName} (${g.result})",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerticalEvalBar(
                    evaluation = state.currentEval,
                    flipped = state.boardFlipped,
                    isCloudSource = state.isCloudEval,
                    modifier = Modifier.height(310.dp)
                )
                ChessBoardView(
                    board = currentBoard,
                    flipped = state.boardFlipped,
                    interactive = false,
                    showCoordinates = showCoordinates,
                    showLegalMoveDots = showLegalMoveDots,
                    highlightLastMove = highlightLastMove,
                    animateMoves = !state.isAnalyzing && !state.isAutoPlaying,
                    badgeSquare = activeAnalyzed?.move?.to,
                    badgeSymbol = activeAnalyzed?.classification?.badgeSymbol,
                    badgeColor = activeAnalyzed?.classification?.let(::classificationColor),
                    celebrationKey = celebrationKey,
                    palette = boardPalette,
                    pieceStyle = pieceStyle,
                    lastMove = currentMove?.let { it.from to it.to },
                    arrows = bestArrow,
                    tablebaseBadgeText = if (state.tablebaseQualifies) {
                        state.tablebaseResult?.let { "سيزيجي: ${it.categoryArabic}" } ?: "جدول سيزيجي (≤7)"
                    } else null,
                    modifier = Modifier.weight(1f)
                )
            }
            state.tablebaseMessage?.let { tbMsg ->
                Spacer(Modifier.height(6.dp))
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Text(
                        text = tbMsg,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // Step Controls & Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.jumpToPly(0, fromUser = true) }) {
                    Icon(Icons.Default.FirstPage, contentDescription = "البداية")
                }
                IconButton(onClick = { viewModel.jumpToPly(state.currentPly - 1, fromUser = true) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "النقلة السابقة")
                }
                IconButton(
                    onClick = viewModel::toggleAutoPlay,
                    modifier = Modifier.testTag("analysis_play_pause_btn")
                ) {
                    Icon(
                        imageVector = if (state.isAutoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (state.isAutoPlaying) "إيقاف التشغيل التلقائي" else "تشغيل تلقائي"
                    )
                }
                IconButton(onClick = { viewModel.jumpToPly(state.currentPly + 1, fromUser = true) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "النقلة التالية")
                }
                IconButton(onClick = { viewModel.jumpToPly(state.boardsTimeline.lastIndex, fromUser = true) }) {
                    Icon(Icons.AutoMirrored.Filled.LastPage, contentDescription = "النهاية")
                }
                IconButton(onClick = viewModel::flipBoard) {
                    Icon(Icons.Default.SwapVert, contentDescription = "قلب الرقعة")
                }
                IconButton(
                    onClick = onToggleFocusMode,
                    modifier = Modifier.testTag("analysis_focus_btn")
                ) {
                    Icon(
                        imageVector = if (focusMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = if (focusMode) "الخروج من وضع التركيز" else "وضع التركيز"
                    )
                }
            }

            if (state.isAnalyzing) {
                LinearProgressIndicator(
                    progress = { state.analysisProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.totalPlies > 0) {
                            "جاري تحليل النقلة ${state.completedPlies} من ${state.totalPlies} (${(state.analysisProgress * 100).toInt()}%)..."
                        } else {
                            "جاري تحليل المباراة بالمحرك المحلي (${(state.analysisProgress * 100).toInt()}%)..."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = viewModel::stopActiveAnalysis,
                        modifier = Modifier.testTag("stop_analysis_btn")
                    ) {
                        Text("إيقاف")
                    }
                }
            }

            if (!focusMode) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = viewModel::runFullAnalysis,
                        enabled = !state.isAnalyzing && state.rawMoves.isNotEmpty(),
                        modifier = Modifier.testTag("run_full_analysis_btn")
                    ) {
                        Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تحليل كامل")
                    }
                    if (state.analyzedMoves.isNotEmpty()) {
                        FilledTonalButton(
                            onClick = { viewModel.generateAndSaveCoachReview(onReady = onOpenGameReview) },
                            modifier = Modifier.testTag("open_game_review_btn")
                        ) {
                            Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("مراجعة المباراة")
                        }
                    }
                    OutlinedButton(
                        onClick = viewModel::saveAnalysisLocally,
                        enabled = state.activeGameItem != null
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("حفظ")
                    }
                    OutlinedButton(onClick = { pgnFileLauncher.launch(arrayOf("*/*")) }) {
                        Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("استيراد ملف")
                    }
                }
            }
        }

        if (!focusMode) {
            item(key = "multipv_card") {
                AnalysisMultiPvCard(
                    lines = state.currentEval.topLines,
                    isCloudSource = state.isCloudEval
                )
            }
            item(key = "theme_bar") {
                AnalysisBoardThemeBar(
                    selectedPalette = boardPalette,
                    onSelectBoardPalette = onSelectBoardPalette
                )
            }
            item(key = "export_share_card") {
                AnalysisExportShareCard(
                    currentFen = remember(currentBoard) { currentBoard.toFen() },
                    state = state,
                    viewModel = viewModel
                )
            }
        }

        // Current Move Classification & Explanation
        if (!focusMode && activeAnalyzed != null) {
            item(key = "current_move_card") {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "النقلة ${(activeAnalyzed.ply + 1) / 2}: ${activeAnalyzed.san}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            MoveClassificationBadge(activeAnalyzed.classification)
                        }
                        if (activeAnalyzed.isSacrifice || activeAnalyzed.isOnlyMove) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (activeAnalyzed.isSacrifice) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = classificationColor(MoveClassification.BRILLIANT).copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "تضحية تكتيكية !!",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = classificationColor(MoveClassification.BRILLIANT),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                if (activeAnalyzed.isOnlyMove) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = classificationColor(MoveClassification.GREAT).copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "نقلة وحيدة حاسمة !",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = classificationColor(MoveClassification.GREAT),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (!activeAnalyzed.bestMoveSan.isNullOrBlank()) {
                            Text(
                                text = "أفضل نقلة للمحرك: ${activeAnalyzed.bestMoveSan} • التقييم: ${state.currentEval.formatScore()}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            text = ChessEngine.buildHeuristicArabicExplanation(activeAnalyzed),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = viewModel::requestMoveExplanation,
                            enabled = !state.isLoadingAiExplanation && !isOffline
                        ) {
                            if (state.isLoadingAiExplanation) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(if (isOffline) "الشرح الذكي (معطل بلا إنترنت)" else "تفسير ذكي للنقلة")
                        }
                        state.aiExplanation?.let { exp ->
                            Text(
                                text = exp,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (state.aiNeedsSettingsPrompt) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "لتفعيل الشرح بالذكاء الاصطناعي أضف مفتاح API.",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = onNavigateToSettings) {
                                        Text("الإعدادات")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val eloReport = state.performanceElo
        if (!focusMode && eloReport != null) {
            item(key = "performance_elo_card") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.testTag("performance_elo_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "تقدير تصنيف الأداء (Performance Elo)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = if (eloReport.isProvisional) "تقدير أولي" else "تقدير مكتمل",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PlayerEloCardBox(
                                playerLabel = state.activeGameItem?.whiteName?.ifBlank { "الأبيض" } ?: "الأبيض",
                                isWhitePiece = true,
                                estimatedElo = eloReport.white.estimatedElo,
                                accuracy = eloReport.white.accuracy,
                                avgCpl = eloReport.white.avgCpl,
                                tierArabic = eloReport.white.tierArabic,
                                modifier = Modifier.weight(1f)
                            )
                            PlayerEloCardBox(
                                playerLabel = state.activeGameItem?.blackName?.ifBlank { "الأسود" } ?: "الأسود",
                                isWhitePiece = false,
                                estimatedElo = eloReport.black.estimatedElo,
                                accuracy = eloReport.black.accuracy,
                                avgCpl = eloReport.black.avgCpl,
                                tierArabic = eloReport.black.tierArabic,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        if (!focusMode && classificationSummaryCounts.isNotEmpty()) {
            item(key = "classification_summary_card") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.testTag("classification_summary_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ملخص تصنيف النقلات (Chess.com)", style = MaterialTheme.typography.titleSmall)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            classificationSummaryCounts.forEach { (cls, whiteCount, blackCount) ->
                                val c = classificationColor(cls)
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = c.copy(alpha = 0.14f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = cls.badgeSymbol,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = c
                                        )
                                        Text(
                                            text = "${cls.arabicLabel}: $whiteCount/$blackCount",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Move list
        if (!focusMode && state.sanMoves.isNotEmpty()) {
            item(key = "move_list_card") {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("نقلات المباراة", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.sanMoves.forEachIndexed { idx, san ->
                                val ply = idx + 1
                                val isCurrent = state.currentPly == ply
                                val cls = state.analyzedMoves.getOrNull(idx)?.classification
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable { viewModel.jumpToPly(ply, fromUser = true) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (idx % 2 == 0) {
                                            Text(
                                                text = "${idx / 2 + 1}.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = san,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                        )
                                        if (cls != null) {
                                            val c = classificationColor(cls)
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(c)
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = cls.badgeSymbol,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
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

        if (state.cornerCoach.isVisible) {
            CornerCoachOverlay(
                coachState = state.cornerCoach,
                isOffline = isOffline,
                onSelectPersona = viewModel::selectCoachPersona,
                onToggleExpanded = viewModel::toggleCornerCoachExpanded,
                onRequestGemini = { viewModel.requestCornerCoachGeminiComment(isOffline = isOffline) },
                onToggleAutoGemini = viewModel::toggleCornerCoachAutoGemini,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }

    if (showPgnDialog) {
        AlertDialog(
            onDismissRequest = { showPgnDialog = false },
            title = { Text("لصق نص PGN") },
            text = {
                OutlinedTextField(
                    value = pgnInput,
                    onValueChange = { pgnInput = it },
                    label = { Text("الصق نقلات المباراة هنا") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.loadPgnText(pgnInput)
                        showPgnDialog = false
                    },
                    enabled = pgnInput.isNotBlank()
                ) {
                    Text("تحميل")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPgnDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun PlayerEloCardBox(
    playerLabel: String,
    isWhitePiece: Boolean,
    estimatedElo: Int,
    accuracy: Int,
    avgCpl: Int,
    tierArabic: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isWhitePiece) Color(0xFFF5F5F5) else Color(0xFF222222))
                )
                Text(
                    text = playerLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "~$estimatedElo",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "الدقة $accuracy% • ACPL $avgCpl",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = tierArabic,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
