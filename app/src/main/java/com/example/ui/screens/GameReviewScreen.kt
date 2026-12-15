package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.ChessEngine
import com.example.data.local.GameReviewEntity
import com.example.ui.theme.ClsBest
import com.example.ui.theme.ClsBlunder
import com.example.ui.theme.ClsInaccuracy
import com.example.ui.theme.ClsMistake

@Composable
fun GameReviewScreen(
    activeReview: GameReviewEntity?,
    recentFiveReviews: List<GameReviewEntity>,
    allReviews: List<GameReviewEntity>,
    onSelectReview: (GameReviewEntity) -> Unit,
    onDeleteReview: (Long) -> Unit,
    onBackToAnalysis: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("مراجعة المباراة", style = MaterialTheme.typography.headlineSmall)
                }
                OutlinedButton(onClick = onBackToAnalysis) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("العودة للتحليل")
                }
            }
        }

        if (activeReview != null) {
            item {
                val (whitePerfElo, blackPerfElo) = remember(activeReview) {
                    ChessEngine.estimatePerformanceFromReview(
                        whiteAccuracy = activeReview.whiteAccuracy,
                        blackAccuracy = activeReview.blackAccuracy,
                        blundersCount = activeReview.blundersCount,
                        mistakesCount = activeReview.mistakesCount,
                        pgn = activeReview.pgn
                    )
                }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = activeReview.matchTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AccuracyPill("دقة الأبيض", "${activeReview.whiteAccuracy}%", Modifier.weight(1f))
                            AccuracyPill("دقة الأسود", "${activeReview.blackAccuracy}%", Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AccuracyPill("أداء الأبيض (~Elo)", "$whitePerfElo", Modifier.weight(1f))
                            AccuracyPill("أداء الأسود (~Elo)", "$blackPerfElo", Modifier.weight(1f))
                        }
                    }
                }
            }

            // Phase Errors & Error Severity Breakdown
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("الأخطاء حسب المرحلة والنوع", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PhaseBox("الافتتاح", activeReview.openingErrors, Modifier.weight(1f))
                            PhaseBox("وسط اللعب", activeReview.middlegameErrors, Modifier.weight(1f))
                            PhaseBox("النهاية", activeReview.endgameErrors, Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SeverityChip("غير دقيقة", activeReview.inaccuraciesCount, ClsInaccuracy, Modifier.weight(1f))
                            SeverityChip("أخطاء", activeReview.mistakesCount, ClsMistake, Modifier.weight(1f))
                            SeverityChip("أخطاء فادحة", activeReview.blundersCount, ClsBlunder, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Recurring Pattern
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Psychology, contentDescription = null)
                            Text("أنماط الأخطاء المتكررة", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(activeReview.recurringPatternArabic, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Strengths & Weaknesses
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.ThumbUp, contentDescription = null, tint = ClsBest, modifier = Modifier.size(18.dp))
                            Text("نقاط القوة", style = MaterialTheme.typography.titleSmall, color = ClsBest)
                        }
                        Text(activeReview.strengthsArabic, style = MaterialTheme.typography.bodyMedium)

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.ThumbDown, contentDescription = null, tint = ClsBlunder, modifier = Modifier.size(18.dp))
                            Text("نقاط تحتاج تطويرًا", style = MaterialTheme.typography.titleSmall, color = ClsBlunder)
                        }
                        Text(activeReview.weaknessesArabic, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text(
                        text = "قم بتحليل أي مباراة بالكامل من تبويب التحليل ثم اضغط «مراجعة المباراة» لتوليد تقرير مفصل.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        // Comparison Chart with Last 5 Analyzed Games
        if (recentFiveReviews.isNotEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("مقارنة الدقة مع آخر 5 مباريات", style = MaterialTheme.typography.titleMedium)
                        AccuracyTrendChart(reviews = recentFiveReviews.reversed())
                    }
                }
            }
        }

        if (allReviews.isNotEmpty()) {
            item {
                Text("التقارير المحفوظة (${allReviews.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(allReviews, key = { it.id }) { rev ->
                val isSelected = rev.id == activeReview?.id
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectReview(rev) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rev.matchTitle,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val (wRevElo, bRevElo) = remember(rev) {
                                ChessEngine.estimatePerformanceFromReview(
                                    whiteAccuracy = rev.whiteAccuracy,
                                    blackAccuracy = rev.blackAccuracy,
                                    blundersCount = rev.blundersCount,
                                    mistakesCount = rev.mistakesCount,
                                    pgn = rev.pgn
                                )
                            }
                            Text(
                                text = "الدقة: ${rev.whiteAccuracy}% / ${rev.blackAccuracy}% • Elo: ~$wRevElo / ~$bRevElo • فادحة: ${rev.blundersCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onDeleteReview(rev.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف التقرير")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccuracyPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun PhaseBox(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$count", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun SeverityChip(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = 0.14f)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$count", style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}

@Composable
private fun AccuracyTrendChart(reviews: List<GameReviewEntity>) {
    val barColor = MaterialTheme.colorScheme.primary
    val lineColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            val w = size.width
            val h = size.height
            // Horizontal guide lines (50%, 75%, 100%)
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = h * (1f - frac)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }

            val count = reviews.size
            val slotW = w / count.coerceAtLeast(1)
            val barW = (slotW * 0.45f).coerceAtMost(36.dp.toPx())
            val path = Path()

            reviews.forEachIndexed { idx, rev ->
                val avgAcc = ((rev.whiteAccuracy + rev.blackAccuracy) / 2f).coerceIn(0f, 100f)
                val barH = (avgAcc / 100f) * h
                val centerX = slotW * idx + slotW / 2f
                val topY = h - barH

                drawRoundRect(
                    color = barColor.copy(alpha = 0.28f),
                    topLeft = Offset(centerX - barW / 2f, topY),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                if (idx == 0) path.moveTo(centerX, topY) else path.lineTo(centerX, topY)
                drawCircle(color = lineColor, radius = 5.dp.toPx(), center = Offset(centerX, topY))
            }
            if (count > 1) {
                drawPath(path, color = lineColor, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            reviews.forEachIndexed { idx, rev ->
                val avg = (rev.whiteAccuracy + rev.blackAccuracy) / 2
                Text(
                    text = "م${idx + 1}: $avg%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
