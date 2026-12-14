package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.chess.ChessBoard
import com.example.chess.GameTermination
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import com.example.data.repository.BuiltInCurriculum
import com.example.ui.components.BoardArrow
import com.example.ui.components.ChessBoardView
import com.example.ui.components.HorizontalEvalBar
import com.example.ui.theme.ArabicFormatters
import com.example.ui.viewmodel.TrainingSubTab
import com.example.ui.viewmodel.TrainingUiState
import com.example.ui.viewmodel.TrainingViewModel
import com.example.ui.viewmodel.VisionViewModel
import kotlin.math.roundToInt

@Composable
fun TrainingScreen(
    state: TrainingUiState,
    viewModel: TrainingViewModel,
    visionViewModel: VisionViewModel,
    boardPalette: BoardPalette,
    showCoordinates: Boolean,
    pieceStyle: PieceStyle = PieceStyle.CLASSIC,
    showLegalMoveDots: Boolean = true,
    highlightLastMove: Boolean = true,
    modifier: Modifier = Modifier
) {
    val endgameProgress by viewModel.endgameProgress.collectAsStateWithLifecycle()
    val lessonProgress by viewModel.lessonProgress.collectAsStateWithLifecycle()
    val visionState by visionViewModel.uiState.collectAsStateWithLifecycle()
    val visionProgress by visionViewModel.visionProgress.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TrainingSubTab.entries.forEachIndexed { idx, tab ->
                    SegmentedButton(
                        selected = state.activeSubTab == tab,
                        onClick = { viewModel.selectSubTab(tab) },
                        shape = SegmentedButtonDefaults.itemShape(idx, TrainingSubTab.entries.size)
                    ) {
                        Text(tab.arabicLabel, maxLines = 1)
                    }
                }
            }
        }

        when (state.activeSubTab) {
            TrainingSubTab.PLAY_ENGINE -> {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = state.activeEndgameDrill?.titleArabic ?: "مستوى المحرك: ~${state.engineElo} إيلو",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                IconButton(onClick = viewModel::toggleLiveEval) {
                                    Icon(
                                        imageVector = Icons.Default.Visibility,
                                        contentDescription = "إظهار أو إخفاء التقييم",
                                        tint = if (state.showLiveEval) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Slider(
                                value = state.engineElo.toFloat(),
                                onValueChange = { viewModel.setEngineElo((it / 100f).roundToInt() * 100) },
                                valueRange = 800f..2000f,
                                steps = 11
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = state.userColor == PieceColor.WHITE,
                                    onClick = { viewModel.startNewGame(PieceColor.WHITE) },
                                    label = { Text("العب بالأبيض") }
                                )
                                FilterChip(
                                    selected = state.userColor == PieceColor.BLACK,
                                    onClick = { viewModel.startNewGame(PieceColor.BLACK) },
                                    label = { Text("العب بالأسود") }
                                )
                            }
                        }
                    }
                }

                if (state.showLiveEval) {
                    item { HorizontalEvalBar(evaluation = state.evaluation) }
                }

                if (state.isEngineThinking) {
                    item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                }

                item {
                    val currentBoard = state.boardHistory.last()
                    val lastMove = state.moveHistory.lastOrNull()?.let { it.from to it.to }
                    val arrows = state.hintMove?.let {
                        listOf(BoardArrow(it.from, it.to, Color(0xCC2E8B57)))
                    } ?: emptyList()

                    ChessBoardView(
                        board = currentBoard,
                        flipped = state.userColor == PieceColor.BLACK,
                        interactive = !state.isEngineThinking && state.termination == GameTermination.ONGOING,
                        showCoordinates = showCoordinates,
                        showLegalMoveDots = showLegalMoveDots,
                        highlightLastMove = highlightLastMove,
                        palette = boardPalette,
                        pieceStyle = pieceStyle,
                        lastMove = lastMove,
                        arrows = arrows,
                        tablebaseBadgeText = if (state.tablebaseQualifies) {
                            state.tablebaseResult?.let { "سيزيجي: ${it.categoryArabic}" } ?: "جدول سيزيجي (≤7)"
                        } else null,
                        onMoveSelected = viewModel::playUserMove
                    )
                }

                state.tablebaseSummary?.let { tb ->
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Text(
                                text = tb,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                state.endgameOutcomeMessage?.let { outcome ->
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (state.endgameSuccess == true) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                }
                            )
                        ) {
                            Text(outcome, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(14.dp))
                        }
                    }
                } ?: run {
                    if (state.termination != GameTermination.ONGOING) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                                Text(
                                    text = "انتهت المباراة: ${state.termination.arabicDescription}",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }

                state.statusMessage?.let { msg ->
                    item {
                        Text(msg, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = viewModel::takeback,
                            enabled = state.boardHistory.size >= 2 && !state.isEngineThinking,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("engine_takeback_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تراجع")
                        }
                        OutlinedButton(
                            onClick = viewModel::requestHint,
                            enabled = !state.isEngineThinking && state.termination == GameTermination.ONGOING,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("engine_hint_btn")
                        ) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تلميح")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val drill = state.activeEndgameDrill
                                if (drill != null) viewModel.startEndgameDrill(drill)
                                else viewModel.startNewGame(state.userColor)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (state.activeEndgameDrill != null) "إعادة النهاية" else "مباراة جديدة")
                        }
                        OutlinedButton(
                            onClick = viewModel::saveCurrentGame,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("حفظ السجل")
                        }
                    }
                }
            }

            TrainingSubTab.ENDGAMES -> {
                val completedCount = endgameProgress.count { it.completed }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "تدريب النهايات الأساسية (${BuiltInCurriculum.endgameDrills.size} تمرينًا)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            LinearProgressIndicator(
                                progress = { completedCount / BuiltInCurriculum.endgameDrills.size.toFloat() },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "المكتمل: $completedCount من ${BuiltInCurriculum.endgameDrills.size}",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
                items(BuiltInCurriculum.endgameDrills, key = { it.id }) { drill ->
                    val prog = endgameProgress.firstOrNull { it.endgameId == drill.id }
                    val isDone = prog?.completed == true
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(drill.titleArabic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(drill.categoryArabic, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                if (isDone) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(4.dp))
                                            Text("مكتمل", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                            Text(drill.ruleArabic, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "الهدف: ${drill.targetDescription}" +
                                    if ((prog?.bestMovesCount ?: 0) > 0) " • أفضل نتيجة: ${ArabicFormatters.movesCount(prog?.bestMovesCount ?: 0)}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(onClick = { viewModel.startEndgameDrill(drill) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("ابدأ التدريب")
                            }
                        }
                    }
                }
            }

            TrainingSubTab.LESSONS -> {
                val activeLesson = state.activeLesson
                if (activeLesson == null) {
                    item {
                        Image(
                            painter = painterResource(id = R.drawable.img_tactics_banner_1796731896519),
                            contentDescription = "دروس التكتيك",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                    items(BuiltInCurriculum.tacticsLessons, key = { it.id }) { lesson ->
                        val prog = lessonProgress.firstOrNull { it.lessonId == lesson.id }
                        val solvedCount = prog?.solvedPuzzleIdsCsv?.split(',')?.count { it.isNotBlank() } ?: 0
                        val demoBoard = remember(lesson.demoFen) {
                            ChessBoard.fromFen(lesson.demoFen) ?: ChessBoard.initial()
                        }
                        val arrow = remember(lesson.highlightArrowUci) {
                            val f = Square.fromAlgebraic(lesson.highlightArrowUci.take(2))
                            val t = Square.fromAlgebraic(lesson.highlightArrowUci.substring(2, 4))
                            if (f != null && t != null) listOf(BoardArrow(f, t, Color(0xCC1B8A5A))) else emptyList()
                        }
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(lesson.titleArabic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (prog?.completed == true) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = if (prog?.completed == true) "مكتمل (3/3)" else "$solvedCount/3 تمارين",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(lesson.summaryArabic, style = MaterialTheme.typography.bodyMedium)
                                ChessBoardView(
                                    board = demoBoard,
                                    interactive = false,
                                    showCoordinates = showCoordinates,
                                    palette = boardPalette,
                                    pieceStyle = pieceStyle,
                                    arrows = arrow
                                )
                                Text(
                                    text = "القاعدة: ${lesson.keyRuleArabic}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Button(onClick = { viewModel.openLesson(lesson) }) {
                                    Text("ابدأ تمارين الدرس (3 ألغاز)")
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(activeLesson.titleArabic, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = viewModel::closeLesson) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("الدروس")
                            }
                        }
                    }
                    item {
                        val prog = lessonProgress.firstOrNull { it.lessonId == activeLesson.id }
                        val solvedIds = prog?.solvedPuzzleIdsCsv?.split(',')?.toSet().orEmpty()
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            activeLesson.practicePuzzleIds.forEachIndexed { idx, pid ->
                                val isDone = pid in solvedIds
                                FilterChip(
                                    selected = state.lessonPuzzleIndex == idx,
                                    onClick = { viewModel.selectLessonPuzzle(idx) },
                                    label = {
                                        Text(if (isDone) "تمرين ${idx + 1} ✓" else "تمرين ${idx + 1}")
                                    }
                                )
                            }
                        }
                    }
                    item {
                        val puzzle = viewModel.currentLessonPuzzle(activeLesson, state.lessonPuzzleIndex)
                        val side = puzzle?.let { ChessBoard.fromFen(it.fen)?.sideToMove } ?: PieceColor.WHITE
                        ChessBoardView(
                            board = state.lessonPuzzleBoard,
                            flipped = side == PieceColor.BLACK,
                            interactive = !state.lessonPuzzleSolved,
                            showCoordinates = showCoordinates,
                            showLegalMoveDots = showLegalMoveDots,
                            highlightLastMove = highlightLastMove,
                            palette = boardPalette,
                            pieceStyle = pieceStyle,
                            onMoveSelected = viewModel::submitLessonPuzzleMove
                        )
                    }
                    state.lessonFeedback?.let { fb ->
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (state.lessonPuzzleSolved) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Text(fb, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.selectLessonPuzzle(state.lessonPuzzleIndex) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("إعادة التمرين")
                            }
                            if (state.lessonPuzzleIndex + 1 < activeLesson.practicePuzzleIds.size) {
                                Button(
                                    onClick = { viewModel.selectLessonPuzzle(state.lessonPuzzleIndex + 1) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("التمرين التالي")
                                }
                            }
                        }
                    }
                }
            }

            TrainingSubTab.VISION -> {
                item {
                    VisionTrainingSection(
                        state = visionState,
                        progressList = visionProgress,
                        viewModel = visionViewModel,
                        boardPalette = boardPalette,
                        showCoordinates = showCoordinates,
                        pieceStyle = pieceStyle,
                        showLegalMoveDots = showLegalMoveDots,
                        highlightLastMove = highlightLastMove
                    )
                }
            }
        }
    }
}
