package com.example.ui.screens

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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.PieceColor
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import com.example.data.local.VisionProgressEntity
import com.example.ui.components.ChessBoardView
import com.example.ui.viewmodel.VisionMode
import com.example.ui.viewmodel.VisionUiState
import com.example.ui.viewmodel.VisionViewModel

@Composable
fun VisionTrainingSection(
    state: VisionUiState,
    progressList: List<VisionProgressEntity>,
    viewModel: VisionViewModel,
    boardPalette: BoardPalette,
    showCoordinates: Boolean,
    pieceStyle: PieceStyle = PieceStyle.CLASSIC,
    showLegalMoveDots: Boolean = true,
    highlightLastMove: Boolean = true
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Mode chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VisionMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.activeMode == mode,
                    onClick = { viewModel.selectMode(mode) },
                    label = { Text(mode.arabicTitle, maxLines = 1) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val activeProgress = progressList.firstOrNull {
            it.modeId == when (state.activeMode) {
                VisionMode.BLINDFOLD -> "BLINDFOLD"
                VisionMode.SQUARE_TRACKING -> "SQUARE_TRACKING"
                VisionMode.VISUAL_MEMORY -> "VISUAL_MEMORY"
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(state.activeMode.arabicTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "أعلى نتيجة: ${activeProgress?.highScore ?: 0}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                Text(
                    text = state.activeMode.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when (state.activeMode) {
            VisionMode.BLINDFOLD -> {
                ChessBoardView(
                    board = state.blindfoldBoard,
                    interactive = !state.blindfoldThinking,
                    showCoordinates = showCoordinates,
                    showLegalMoveDots = showLegalMoveDots,
                    highlightLastMove = highlightLastMove,
                    palette = boardPalette,
                    pieceStyle = pieceStyle,
                    lastMove = state.blindfoldLastMove?.let { it.from to it.to },
                    hiddenPieceTypes = if (state.blindfoldPeek) emptySet() else state.hiddenPieceTypes,
                    onMoveSelected = viewModel::playBlindfoldMove
                )
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text(
                        text = "${state.blindfoldFeedback}\nالنقاط: ${state.blindfoldScore} • النقلات: ${state.blindfoldMovesPlayed}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = viewModel::toggleBlindfoldPeek, modifier = Modifier.weight(1f)) {
                        Icon(
                            if (state.blindfoldPeek) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.blindfoldPeek) "إخفاء" else "نظرة سريعة")
                    }
                    Button(onClick = viewModel::resetBlindfold, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إعادة")
                    }
                }
            }

            VisionMode.SQUARE_TRACKING -> {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("المربع المطلوب", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = state.targetSquare.toAlgebraic().uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("vision_target_square")
                            )
                        }
                        Text(
                            text = "النقاط: ${state.trackingScore}\nالمحاولات: ${state.trackingAttempts}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                ChessBoardView(
                    board = ChessBoard.fromFen("8/8/8/8/8/8/8/8 w - - 0 1")!!,
                    flipped = state.trackingFlipped,
                    interactive = true,
                    showCoordinates = false,
                    palette = boardPalette,
                    pieceStyle = pieceStyle,
                    highlightedSquare = state.trackingHighlight,
                    onSquareClickOverride = viewModel::onSquareTapped
                )
                Text(state.trackingFeedback, style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = viewModel::toggleTrackingOrientation, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.SwapVert, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.trackingFlipped) "المنظور: الأسود" else "المنظور: الأبيض")
                }
            }

            VisionMode.VISUAL_MEMORY -> {
                if (!state.memoryPiecesHidden && !state.memorySolved) {
                    LinearProgressIndicator(
                        progress = { state.memorySecondsLeft / 4f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                val startSide = ChessBoard.fromFen(state.memoryPuzzle.fen)?.sideToMove ?: PieceColor.WHITE
                ChessBoardView(
                    board = state.memoryBoard,
                    flipped = startSide == PieceColor.BLACK,
                    interactive = state.memoryPiecesHidden && !state.memorySolved,
                    showCoordinates = showCoordinates,
                    showLegalMoveDots = showLegalMoveDots,
                    highlightLastMove = highlightLastMove,
                    palette = boardPalette,
                    pieceStyle = pieceStyle,
                    hideAllPieces = state.memoryPiecesHidden && !state.memorySolved,
                    onMoveSelected = viewModel::submitMemoryMove
                )
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text(
                        text = "${state.memoryFeedback}\nنقاط الذاكرة: ${state.memoryScore}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { viewModel.startMemoryRound(resetIndex = true) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إعادة العرض")
                    }
                    Button(onClick = { viewModel.startMemoryRound(resetIndex = false) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("جولة جديدة")
                    }
                }
            }
        }
    }
}
