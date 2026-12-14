package com.example.ui.screens.pro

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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BoardPalette
import com.example.data.local.PieceStyle
import com.example.data.remote.ImportedGameItem
import com.example.data.repository.EcoEncyclopediaCatalog
import com.example.data.repository.EcoOpeningEntry
import com.example.ui.components.ChessBoardView
import com.example.ui.theme.AppI18n
import com.example.ui.theme.LocalAppLanguage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EcoEncyclopediaScreen(
    boardPalette: BoardPalette,
    pieceStyle: PieceStyle,
    showCoordinates: Boolean,
    onOpenInAnalysis: (ImportedGameItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val langCode = AppI18n.resolveEffectiveLanguage(lang).code
    var query by remember { mutableStateOf("") }
    var selectedVolume by remember { mutableStateOf<Char?>(null) }
    var selectedEntry by remember { mutableStateOf<EcoOpeningEntry?>(EcoEncyclopediaCatalog.allEntries.firstOrNull()) }

    val totalCount = remember { EcoEncyclopediaCatalog.allEntries.size }
    val filtered = remember(query, selectedVolume) {
        EcoEncyclopediaCatalog.search(query, selectedVolume)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text(AppI18n.t(lang, "eco_title"), style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "الإجمالي المفهرس: $totalCount افتتاحية وتفريعًا من A00 حتى E99",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                label = { Text("ابحث برمز ECO (مثل B90 / C50) أو اسم الافتتاح") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("eco_search_input")
            )
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = selectedVolume == null,
                    onClick = { selectedVolume = null },
                    label = { Text("الكل ($totalCount)") }
                )
                listOf('A', 'B', 'C', 'D', 'E').forEach { vol ->
                    FilterChip(
                        selected = selectedVolume == vol,
                        onClick = { selectedVolume = vol },
                        label = { Text("مجلد $vol") }
                    )
                }
            }
        }

        selectedEntry?.let { entry ->
            item {
                val previewBoard = remember(entry.id) {
                    EcoEncyclopediaCatalog.computePreviewBoard(entry.movesSan)
                }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${entry.eco} • ${entry.localizedName(langCode)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.small) {
                                Text("ECO ${entry.eco}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                        Text(entry.movesSan, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(entry.summaryArabic, style = MaterialTheme.typography.bodySmall)
                        ChessBoardView(
                            board = previewBoard,
                            interactive = false,
                            showCoordinates = showCoordinates,
                            palette = boardPalette,
                            pieceStyle = pieceStyle
                        )
                        Button(
                            onClick = {
                                onOpenInAnalysis(
                                    ImportedGameItem(
                                        source = "ECO",
                                        whiteName = "الأبيض",
                                        blackName = "الأسود",
                                        whiteElo = "—",
                                        blackElo = "—",
                                        result = "*",
                                        timeControl = "كلاسيكي",
                                        eco = entry.eco,
                                        openingName = entry.nameArabic,
                                        dateLabel = "موسوعة ECO",
                                        pgn = entry.movesSan + " *"
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("فتح هذه الافتتاحية في التحليل")
                        }
                    }
                }
            }
        }

        item {
            Text("النتائج المطابقة: ${filtered.size} (عرض أول 80)", style = MaterialTheme.typography.labelLarge)
        }

        items(filtered.take(80), key = { it.id }) { entry ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedEntry?.id == entry.id) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth().clickable { selectedEntry = entry }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                        Text(
                            text = entry.eco,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.localizedName(langCode), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(entry.movesSan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        Text(entry.summaryArabic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
