package com.example.ui.screens.competitive

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.Square
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import com.example.data.remote.ImportedGameItem
import com.example.data.repository.BeginnerCourseCurriculum
import com.example.data.repository.BeginnerLesson
import com.example.ui.components.BoardArrow
import com.example.ui.components.ChessBoardView
import com.example.ui.screens.advanced.AnnotatedMastersScreen

enum class LessonsHubTab(val arabicTitle: String) {
    BEGINNER_COURSE("دورة المبتدئين (10 دروس)"),
    MASTER_GAMES("مكتبة مباريات كبار (20)")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BeginnerAndMastersHubScreen(
    completedBeginnerIdsCsv: String,
    onMarkBeginnerCompleted: (String) -> Unit,
    onPlayFirstFullGameVsEngine: () -> Unit,
    onOpenMasterGameInAnalysis: (ImportedGameItem) -> Unit,
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(LessonsHubTab.BEGINNER_COURSE) }
    val completedSet = remember(completedBeginnerIdsCsv) {
        completedBeginnerIdsCsv.split(',').filter { it.isNotBlank() }.toSet()
    }
    var selectedLesson by remember { mutableStateOf<BeginnerLesson?>(null) }

    BackHandler(enabled = activeTab == LessonsHubTab.BEGINNER_COURSE && selectedLesson != null) {
        selectedLesson = null
    }

    Column(modifier = modifier.fillMaxSize()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LessonsHubTab.entries.forEach { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(tab.arabicTitle) },
                    modifier = Modifier.testTag("lessons_hub_${tab.name.lowercase()}")
                )
            }
        }

        if (activeTab == LessonsHubTab.MASTER_GAMES) {
            AnnotatedMastersScreen(
                boardPalette = boardPalette,
                pieceStyle = pieceStyle,
                showCoordinates = showCoordinates,
                onOpenInAnalysis = onOpenMasterGameInAnalysis,
                modifier = Modifier.weight(1f)
            )
        } else {
            val allLessons = BeginnerCourseCurriculum.lessons
            val activeLesson = selectedLesson
            if (activeLesson == null) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("دورة المبتدئين من الصفر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "التقدم: ${completedSet.size} من ${allLessons.size} دروس (من القواعد الأساسية إلى أول مباراة كاملة)",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                LinearProgressIndicator(
                                    progress = { completedSet.size.toFloat() / allLessons.size.coerceAtLeast(1) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    items(allLessons, key = { it.id }) { lesson ->
                        val isDone = lesson.id in completedSet
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDone) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth().clickable { selectedLesson = lesson }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = "${lesson.number}",
                                        color = if (isDone) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lesson.titleArabic, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(lesson.stageArabic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                if (isDone) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "مكتمل", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            } else {
                var drillBoard by remember(activeLesson.id) {
                    mutableStateOf(ChessBoard.fromFen(activeLesson.drillFen) ?: ChessBoard.initial())
                }
                var drillSolved by remember(activeLesson.id) { mutableStateOf(false) }
                var feedback by remember(activeLesson.id) { mutableStateOf<String?>(null) }

                val arrowFrom = Square.fromAlgebraic(activeLesson.highlightArrowUci.take(2))
                val arrowTo = Square.fromAlgebraic(activeLesson.highlightArrowUci.substring(2, 4))
                val arrows = if (!drillSolved && arrowFrom != null && arrowTo != null) {
                    listOf(BoardArrow(arrowFrom, arrowTo, Color(0xCC1B8A5A)))
                } else emptyList()

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("الدرس ${activeLesson.number}: ${activeLesson.titleArabic}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            OutlinedButton(onClick = { selectedLesson = null }) { Text("كل الدروس") }
                        }
                    }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(activeLesson.stageArabic, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text(activeLesson.explanationArabic, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("التمرين التفاعلي:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(activeLesson.drillPromptArabic, style = MaterialTheme.typography.bodyMedium)
                                ChessBoardView(
                                    board = drillBoard,
                                    interactive = !drillSolved,
                                    showCoordinates = showCoordinates,
                                    palette = boardPalette,
                                    pieceStyle = pieceStyle,
                                    arrows = arrows,
                                    onMoveSelected = { move ->
                                        if (move.toUci() == activeLesson.expectedMoveUci) {
                                            drillBoard = drillBoard.applyMove(move)
                                            drillSolved = true
                                            feedback = "أحسنت! أتممت الدرس ${activeLesson.number} بنجاح ✓"
                                            onMarkBeginnerCompleted(activeLesson.id)
                                        } else {
                                            feedback = "حاول مجددًا! تلميح: ${activeLesson.hintArabic}"
                                        }
                                    }
                                )
                                feedback?.let { msg ->
                                    Text(
                                        text = msg,
                                        fontWeight = FontWeight.Bold,
                                        color = if (drillSolved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        drillBoard = ChessBoard.fromFen(activeLesson.drillFen) ?: ChessBoard.initial()
                                        drillSolved = false
                                        feedback = null
                                    }) { Text("إعادة التمرين") }

                                    val nextLesson = allLessons.getOrNull(activeLesson.number)
                                    if (nextLesson != null) {
                                        Button(onClick = { selectedLesson = nextLesson }) {
                                            Text("الدرس التالي (${nextLesson.number})")
                                        }
                                    } else {
                                        Button(onClick = onPlayFirstFullGameVsEngine) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("ابدأ مباراتك الأولى ضد المحرك")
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
