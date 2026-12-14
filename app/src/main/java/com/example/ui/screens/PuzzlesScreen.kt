package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.PieceColor
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import com.example.ui.components.BoardArrow
import com.example.ui.components.ChessBoardView
import com.example.ui.viewmodel.PuzzleRatingRange
import com.example.ui.viewmodel.PuzzlesTab
import com.example.ui.viewmodel.PuzzlesUiState
import com.example.ui.viewmodel.PuzzlesViewModel

@Composable
fun PuzzlesScreen(
    state: PuzzlesUiState,
    viewModel: PuzzlesViewModel,
    boardPalette: BoardPalette,
    showCoordinates: Boolean,
    pieceStyle: PieceStyle = PieceStyle.CLASSIC,
    showLegalMoveDots: Boolean = true,
    highlightLastMove: Boolean = true,
    favoritePuzzleIds: Set<String> = emptySet(),
    onToggleFavorite: (String) -> Unit = {},
    dailyStreak: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val srcHint = viewModel.expectedSourceSquare()
    val dstHint = viewModel.expectedTargetSquare()
    val hintArrows = if (srcHint != null && dstHint != null) {
        listOf(BoardArrow(srcHint, dstHint, Color(0xCC2E8B57)))
    } else emptyList()

    val favoritePuzzles = state.allPuzzles.filter { it.id in favoritePuzzleIds }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Score, Streak & Daily Challenge Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("النقاط: ${state.score}", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("السلسلة: ${maxOf(state.streak, dailyStreak)}", style = MaterialTheme.typography.labelLarge)
                    }
                }
                OutlinedButton(
                    onClick = viewModel::loadDailyPuzzle,
                    modifier = Modifier.testTag("puzzle_daily_btn")
                ) {
                    Icon(Icons.Default.Today, contentDescription = "تحدي اليوم", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تحدي اليوم")
                }
            }
        }

        // Solve vs Favorites Tab
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PuzzlesTab.entries.forEach { tab ->
                    val label = if (tab == PuzzlesTab.FAVORITES) {
                        "${tab.arabicLabel} (${favoritePuzzles.size})"
                    } else tab.arabicLabel
                    FilterChip(
                        selected = state.selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("puzzles_tab_${tab.name}")
                    )
                }
            }
        }

        if (state.selectedTab == PuzzlesTab.FAVORITES) {
            if (favoritePuzzles.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("لا توجد ألغاز مفضلة بعد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "اضغط على أيقونة القلب بجانب أي لغز لحفظه هنا والعودة لتدريبه لاحقًا.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else {
                items(favoritePuzzles, key = { it.id }) { fav ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.loadPuzzleById(fav.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fav.titleArabic, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${fav.themeArabic} • ${fav.difficultyArabic} • ${fav.rating} إيلو",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onToggleFavorite(fav.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "إزالة من المفضلة",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Theme, Difficulty & Rating Range Filters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        viewModel.themes.forEach { theme ->
                            FilterChip(
                                selected = state.selectedTheme == theme,
                                onClick = { viewModel.setThemeFilter(theme) },
                                label = { Text(theme) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        viewModel.difficulties.forEach { diff ->
                            FilterChip(
                                selected = state.selectedDifficulty == diff,
                                onClick = { viewModel.setDifficultyFilter(diff) },
                                label = { Text(diff) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PuzzleRatingRange.entries.forEach { range ->
                            FilterChip(
                                selected = state.selectedRatingRange == range,
                                onClick = { viewModel.setRatingRangeFilter(range) },
                                label = { Text(range.arabicLabel) },
                                modifier = Modifier.testTag("puzzle_rating_${range.name}")
                            )
                        }
                    }
                }
            }

            // Active Puzzle Header + Favorite Toggle
            item {
                val puzzle = state.activePuzzle
                val isFavorite = puzzle.id in favoritePuzzleIds
                val turnText = if (state.board.sideToMove == PieceColor.WHITE) "الأبيض" else "الأسود"
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(puzzle.titleArabic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "الموضوع: ${puzzle.themeArabic} • الصعوبة: ${puzzle.difficultyArabic} • ${puzzle.rating} إيلو • الدور: $turnText",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onToggleFavorite(puzzle.id) },
                            modifier = Modifier.testTag("puzzle_favorite_btn")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isFavorite) "إزالة من المفضلة" else "حفظ في المفضلة",
                                tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Board
            item {
                val initialSide = ChessBoard.fromFen(state.activePuzzle.fen)?.sideToMove ?: PieceColor.WHITE
                ChessBoardView(
                    board = state.board,
                    flipped = initialSide == PieceColor.BLACK,
                    interactive = !state.solved,
                    showCoordinates = showCoordinates,
                    showLegalMoveDots = showLegalMoveDots,
                    highlightLastMove = highlightLastMove,
                    palette = boardPalette,
                    pieceStyle = pieceStyle,
                    highlightedSquare = srcHint,
                    arrows = hintArrows,
                    onMoveSelected = viewModel::submitMove
                )
            }

            // Feedback + Hint Progression + Share Result
            item {
                state.feedbackMessage?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                state.solved -> MaterialTheme.colorScheme.primaryContainer
                                state.failedAttempt -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = msg, style = MaterialTheme.typography.bodyMedium)
                            if (!state.solved) {
                                Text(
                                    text = "تدرّج التلميحات (${state.hintLevel}/3): نصي ← إبراز القطعة ← سهم النقلة الأولى",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            putExtra(Intent.EXTRA_TEXT, viewModel.buildResultShareText(dailyStreak))
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "مشاركة نتيجة اللغز"))
                                    },
                                    modifier = Modifier.testTag("puzzle_share_result_btn")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("مشاركة النتيجة")
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = viewModel::requestGradedHint,
                        enabled = !state.solved,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("puzzle_hint_btn")
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("تلميح (${state.hintLevel}/3)")
                    }
                    OutlinedButton(
                        onClick = { viewModel.loadPuzzle(state.activePuzzle) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إعادة")
                    }
                    Button(
                        onClick = viewModel::nextPuzzle,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("puzzle_next_btn")
                    ) {
                        Text("التالي")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
