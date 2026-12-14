package com.example.ui.screens.pro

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessVariant
import com.example.chess.ChessVariantsEngine
import com.example.chess.EngineEvaluation
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.chess.VariantResult
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import com.example.ui.components.ChessBoardView
import com.example.ui.components.HorizontalEvalBar
import com.example.ui.theme.AppI18n
import com.example.ui.theme.LocalAppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VariantsPlayScreen(
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    maxEngineDepth: Int,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val lang = LocalAppLanguage.current
    val resolvedCode = AppI18n.resolveEffectiveLanguage(lang).code

    val playableVariants = remember {
        listOf(
            ChessVariant.CHESS960,
            ChessVariant.KING_OF_THE_HILL,
            ChessVariant.THREE_CHECK,
            ChessVariant.ANTICHESS
        )
    }

    var selectedVariant by remember { mutableStateOf(ChessVariant.CHESS960) }
    var chess960Pos by remember { mutableIntStateOf(518) }
    var state by remember(selectedVariant) {
        mutableStateOf(ChessVariantsEngine.newGame(selectedVariant, chess960Pos))
    }
    var moveLog by remember(selectedVariant) { mutableStateOf<List<String>>(emptyList()) }
    var lastMove by remember(selectedVariant) { mutableStateOf<Pair<Square, Square>?>(null) }
    var evalCpWhite by remember(selectedVariant) { mutableIntStateOf(0) }
    var engineThinking by remember { mutableStateOf(false) }

    val legalMoves = remember(state) { ChessVariantsEngine.legalMoves(state) }

    fun resetVariant(new960: Int = chess960Pos) {
        chess960Pos = ((new960 % 960) + 960) % 960
        state = ChessVariantsEngine.newGame(selectedVariant, chess960Pos)
        moveLog = emptyList()
        lastMove = null
        evalCpWhite = 0
        engineThinking = false
    }

    fun triggerBotReply(afterUser: com.example.chess.VariantGameState) {
        if (afterUser.result != VariantResult.ONGOING) return
        engineThinking = true
        scope.launch {
            val (botMove, cp) = withContext(Dispatchers.Default) {
                ChessVariantsEngine.chooseBestVariantMove(afterUser, uiDepth = maxEngineDepth.coerceIn(10, 18))
            }
            evalCpWhite = cp
            if (botMove != null) {
                val updated = ChessVariantsEngine.applyVariantMove(afterUser, botMove)
                state = updated
                moveLog = moveLog + botMove.toUci()
                lastMove = botMove.from to botMove.to
            }
            engineThinking = false
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.SportsEsports, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(AppI18n.t(lang, "variants_title"), style = MaterialTheme.typography.headlineSmall)
            }
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                playableVariants.forEach { v ->
                    FilterChip(
                        selected = selectedVariant == v,
                        onClick = {
                            selectedVariant = v
                            resetVariant(chess960Pos)
                        },
                        label = { Text(v.localizedName(resolvedCode)) },
                        modifier = Modifier.testTag("variant_chip_${v.id}")
                    )
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(selectedVariant.localizedName(resolvedCode), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(selectedVariant.ruleSummaryArabic, style = MaterialTheme.typography.bodySmall)
                    if (selectedVariant == ChessVariant.CHESS960) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.small) {
                                Text(
                                    text = "وضعية #$chess960Pos / 959",
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            OutlinedButton(onClick = { resetVariant(Random.nextInt(960)) }) {
                                Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("توليد عشوائي")
                            }
                        }
                    } else if (selectedVariant == ChessVariant.THREE_CHECK) {
                        Text(
                            text = "عداد الكشات — الأبيض: ${state.whiteChecksGiven}/3 • الأسود: ${state.blackChecksGiven}/3",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (selectedVariant == ChessVariant.ANTICHESS) {
                        val mustCapture = legalMoves.any { it.isCapture }
                        if (mustCapture) {
                            Text(
                                text = "تنبيه: الأكل إجباري في هذا الدور!",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            HorizontalEvalBar(
                evaluation = EngineEvaluation(scoreCpWhite = evalCpWhite),
                isCloudSource = false
            )
        }

        item {
            ChessBoardView(
                board = state.board,
                flipped = false,
                interactive = !engineThinking && state.result == VariantResult.ONGOING && state.board.sideToMove == PieceColor.WHITE,
                showCoordinates = showCoordinates,
                palette = boardPalette,
                pieceStyle = pieceStyle,
                lastMove = lastMove,
                legalMovesOverride = legalMoves,
                showCheckHighlight = selectedVariant != ChessVariant.ANTICHESS,
                onMoveSelected = { move ->
                    val afterUser = ChessVariantsEngine.applyVariantMove(state, move)
                    state = afterUser
                    moveLog = moveLog + move.toUci()
                    lastMove = move.from to move.to
                    triggerBotReply(afterUser)
                }
            )
        }

        if (state.result != VariantResult.ONGOING) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("انتهت المباراة!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(state.resultReasonArabic, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { resetVariant(if (selectedVariant == ChessVariant.CHESS960) Random.nextInt(960) else 518) }) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("لعب جولة جديدة")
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
                    Text(
                        text = if (engineThinking) "المحرك يحسب نقلة التنويعة..." else if (state.board.sideToMove == PieceColor.WHITE) "دورك (الأبيض)" else "دور المحرك (الأسود)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedButton(onClick = { resetVariant(chess960Pos) }) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إعادة الضبط")
                    }
                }
            }
        }

        if (moveLog.isNotEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Text(
                        text = "النقلات: ${moveLog.joinToString(" ")}",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
