package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.EngineEvaluation
import com.example.chess.MoveClassification
import com.example.ui.theme.ClsBest
import com.example.ui.theme.ClsBlunder
import com.example.ui.theme.ClsBook
import com.example.ui.theme.ClsBrilliant
import com.example.ui.theme.ClsExcellent
import com.example.ui.theme.ClsGood
import com.example.ui.theme.ClsGreat
import com.example.ui.theme.ClsInaccuracy
import com.example.ui.theme.ClsMissedWin
import com.example.ui.theme.ClsMistake

@Composable
fun VerticalEvalBar(
    evaluation: EngineEvaluation,
    flipped: Boolean = false,
    isCloudSource: Boolean = false,
    modifier: Modifier = Modifier
) {
    val targetFraction = evaluation.toBarFraction()
    val animatedWhiteFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "evalBar"
    )
    val whiteOnBottom = !flipped
    val topFraction = if (whiteOnBottom) 1f - animatedWhiteFraction else animatedWhiteFraction
    val bottomFraction = 1f - topFraction
    val topColor = if (whiteOnBottom) Color(0xFF212422) else Color(0xFFF7F4EC)
    val bottomColor = if (whiteOnBottom) Color(0xFFF7F4EC) else Color(0xFF212422)

    Column(
        modifier = modifier.width(34.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (isCloudSource) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = if (isCloudSource) "سحابي" else "محلي",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCloudSource) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .width(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(8.dp)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(topFraction.coerceAtLeast(0.02f))
                    .background(topColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(bottomFraction.coerceAtLeast(0.02f))
                    .background(bottomColor),
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = evaluation.formatScore(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (whiteOnBottom) Color(0xFF1A1E1C) else Color(0xFFF7F4EC),
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
    }
}

@Composable
fun HorizontalEvalBar(
    evaluation: EngineEvaluation,
    isCloudSource: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animatedWhiteFraction by animateFloatAsState(
        targetValue = evaluation.toBarFraction(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "hEvalBar"
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.width(56.dp)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = evaluation.formatScore(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(animatedWhiteFraction.coerceAtLeast(0.03f))
                    .background(Color(0xFFF7F4EC))
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight((1f - animatedWhiteFraction).coerceAtLeast(0.03f))
                    .background(Color(0xFF212422))
            )
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (isCloudSource) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = if (isCloudSource) "سحابي" else "محلي",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

fun classificationColor(cls: MoveClassification): Color = when (cls) {
    MoveClassification.BOOK -> ClsBook
    MoveClassification.BRILLIANT -> ClsBrilliant
    MoveClassification.GREAT -> ClsGreat
    MoveClassification.BEST -> ClsBest
    MoveClassification.EXCELLENT -> ClsExcellent
    MoveClassification.GOOD -> ClsGood
    MoveClassification.INACCURACY -> ClsInaccuracy
    MoveClassification.MISTAKE -> ClsMistake
    MoveClassification.MISSED_WIN -> ClsMissedWin
    MoveClassification.BLUNDER -> ClsBlunder
}

@Composable
fun MoveClassificationBadge(
    classification: MoveClassification,
    modifier: Modifier = Modifier
) {
    val color = classificationColor(classification)
    Surface(
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = "${classification.badgeSymbol} ${classification.arabicLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun WinDrawLossBar(
    whiteWins: Long,
    draws: Long,
    blackWins: Long,
    modifier: Modifier = Modifier
) {
    val total = (whiteWins + draws + blackWins).coerceAtLeast(1L).toFloat()
    val wPct = (whiteWins / total * 100).toInt()
    val dPct = (draws / total * 100).toInt()
    val bPct = (100 - wPct - dPct).coerceAtLeast(0)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(5.dp))
        ) {
            if (wPct > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(wPct.toFloat())
                        .background(Color(0xFFF2EDE2))
                )
            }
            if (dPct > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(dPct.toFloat())
                        .background(Color(0xFF9AA39E))
                )
            }
            if (bPct > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(bPct.toFloat())
                        .background(Color(0xFF282E2B))
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("الأبيض $wPct%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("تعادل $dPct%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("الأسود $bPct%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun WeeklyProgressRing(
    completed: Int,
    goal: Int,
    unitLabel: String = "لغز",
    modifier: Modifier = Modifier
) {
    val progress = (completed.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ring"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary

    Box(modifier = modifier.size(74.dp), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = primaryColor,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$completed/$goal",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = unitLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
