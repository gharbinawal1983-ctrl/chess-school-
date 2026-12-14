package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chess.Square
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import com.example.data.repository.OpeningCategory
import com.example.ui.components.BoardArrow
import com.example.ui.components.ChessBoardView
import com.example.ui.components.WinDrawLossBar
import com.example.ui.theme.ArabicFormatters
import com.example.ui.viewmodel.OpeningsTabMode
import com.example.ui.viewmodel.OpeningsUiState
import com.example.ui.viewmodel.OpeningsViewModel

@Composable
fun OpeningsScreen(
    state: OpeningsUiState,
    viewModel: OpeningsViewModel,
    boardPalette: BoardPalette,
    showCoordinates: Boolean,
    pieceStyle: PieceStyle = PieceStyle.CLASSIC,
    showLegalMoveDots: Boolean = true,
    highlightLastMove: Boolean = true,
    onAddExplorerLineToRepertoire: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val masteryList by viewModel.masteryList.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                OpeningsTabMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = state.mode == mode,
                        onClick = { viewModel.setMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(idx, OpeningsTabMode.entries.size)
                    ) {
                        Text(mode.arabicLabel)
                    }
                }
            }
        }

        if (state.mode == OpeningsTabMode.EXPLORER) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = state.mastersMode,
                        onClick = { viewModel.setMastersMode(true) },
                        label = { Text("مباريات الأساتذة") }
                    )
                    FilterChip(
                        selected = !state.mastersMode,
                        onClick = { viewModel.setMastersMode(false) },
                        label = { Text("لاعبو Lichess") }
                    )
                    Spacer(Modifier.weight(1f))
                    OutlinedButton(onClick = viewModel::explorerStepBack, enabled = state.explorerHistory.size > 1) {
                        Text("رجوع")
                    }
                    OutlinedButton(onClick = viewModel::explorerReset) {
                        Icon(Icons.Default.Refresh, contentDescription = "إعادة", modifier = Modifier.size(16.dp))
                    }
                }
            }

            item {
                val res = state.explorerResult
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val title = if (res != null && res.openingName.isNotBlank()) {
                            "${res.eco} — ${res.openingName}"
                        } else {
                            "استكشف الافتتاحية بالضغط على الرقعة أو النقلات"
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "المسار: " + state.explorerHistory.drop(1).joinToString(" ") { it.second }.ifBlank { "بداية الدور" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (res != null && (res.whiteWins + res.draws + res.blackWins) > 0) {
                            WinDrawLossBar(res.whiteWins, res.draws, res.blackWins)
                        }
                    }
                }
            }

            item {
                ChessBoardView(
                    board = state.explorerHistory.last().first,
                    interactive = true,
                    showCoordinates = showCoordinates,
                    showLegalMoveDots = showLegalMoveDots,
                    highlightLastMove = highlightLastMove,
                    palette = boardPalette,
                    pieceStyle = pieceStyle,
                    lastMove = state.explorerLastMove?.let { it.from to it.to },
                    onMoveSelected = viewModel::playExplorerMove
                )
                if (onAddExplorerLineToRepertoire != null) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onAddExplorerLineToRepertoire,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("افتح الخط الحالي في منشئ الريبيرتوار")
                    }
                }
            }

            if (state.isLoadingExplorer) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            state.explorerError?.let { err ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = err,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = viewModel::retryExplorer) {
                                Text("إعادة المحاولة")
                            }
                        }
                    }
                }
            }

            val moves = state.explorerResult?.moves.orEmpty()
            if (moves.isNotEmpty()) {
                item { Text("أشهر النقلات في هذا الموقف", style = MaterialTheme.typography.titleSmall) }
                items(moves) { m ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.playExplorerStatMove(m) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(m.san, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = ArabicFormatters.gamesCount(m.totalGames) +
                                        if (m.averageRating > 0) " • معدل ${m.averageRating}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            WinDrawLossBar(m.whiteWins, m.draws, m.blackWins)
                        }
                    }
                }
            }
        } else {
            // Opening Trainer Mode
            val activeOpening = state.selectedOpening
            if (activeOpening == null) {
                val filteredOpenings = viewModel.getFilteredOpenings(state.selectedCategory, state.searchQuery)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "مكتبة الافتتاحيات والمناورات (${filteredOpenings.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::setOpeningSearchQuery,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("opening_search_input"),
                            singleLine = true,
                            placeholder = { Text("ابحث باسم الافتتاح أو الغامبت أو رمز ECO...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.setOpeningSearchQuery("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "مسح البحث")
                                    }
                                }
                            }
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(OpeningCategory.entries) { category ->
                                FilterChip(
                                    selected = state.selectedCategory == category,
                                    onClick = { viewModel.setOpeningCategory(category) },
                                    label = { Text(category.arabicLabel) },
                                    modifier = Modifier.testTag("opening_category_${category.name}")
                                )
                            }
                        }
                    }
                }
                if (filteredOpenings.isEmpty()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Text(
                                text = "لا توجد افتتاحيات مطابقة لبحثك الحالي.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredOpenings, key = { it.id }) { opening ->
                        val mastery = masteryList.firstOrNull { it.openingId == opening.id }
                        val pct = mastery?.masteryPercent ?: 0
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("opening_card_${opening.id}")
                                .clickable { viewModel.startOpeningDrill(opening) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${opening.arabicName} (${opening.eco})",
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (opening.isGambit) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                                shape = MaterialTheme.shapes.small
                                            ) {
                                                Text(
                                                    text = "غامبت",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            Text(
                                                text = if (opening.userSideWhite) "بالأبيض" else "بالأسود",
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = opening.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "نسبة الإتقان: $pct%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = opening.category.arabicLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    BackHandler(enabled = true) {
                        viewModel.exitOpeningDrill()
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${activeOpening.arabicName} (${activeOpening.eco})",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "الخطوة ${state.trainerStepIndex} من ${activeOpening.steps.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = viewModel::exitOpeningDrill) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("القائمة")
                        }
                    }
                }

                item {
                    val hintArrow = if (state.trainerShowHintArrow && !state.trainerCompleted) {
                        val uci = activeOpening.steps.getOrNull(state.trainerStepIndex)?.expectedUci
                        if (uci != null && uci.length >= 4) {
                            val f = Square.fromAlgebraic(uci.take(2))
                            val t = Square.fromAlgebraic(uci.substring(2, 4))
                            if (f != null && t != null) listOf(BoardArrow(f, t, Color(0xCC2E8B57))) else emptyList()
                        } else emptyList()
                    } else emptyList()

                    ChessBoardView(
                        board = state.trainerBoard,
                        flipped = !activeOpening.userSideWhite,
                        interactive = !state.trainerCompleted,
                        showCoordinates = showCoordinates,
                        showLegalMoveDots = showLegalMoveDots,
                        highlightLastMove = highlightLastMove,
                        palette = boardPalette,
                        pieceStyle = pieceStyle,
                        lastMove = state.trainerLastMove?.let { it.from to it.to },
                        arrows = hintArrow,
                        onMoveSelected = viewModel::submitTrainerMove
                    )
                }

                item {
                    state.trainerFeedback?.let { fb ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    state.trainerCompleted -> MaterialTheme.colorScheme.primaryContainer
                                    state.trainerIsError -> MaterialTheme.colorScheme.tertiaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (state.trainerCompleted) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Text(fb, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = viewModel::showTrainerHint,
                            enabled = !state.trainerCompleted,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تلميح")
                        }
                        Button(
                            onClick = { viewModel.startOpeningDrill(activeOpening) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("إعادة التدريب")
                        }
                    }
                }
            }
        }
    }
}
