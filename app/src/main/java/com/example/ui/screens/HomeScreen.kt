package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavedGameEntity
import com.example.data.repository.TacticalPuzzle
import com.example.ui.components.WeeklyProgressRing
import com.example.ui.theme.ArabicFormatters

private data class QuickShortcut(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    weeklySolved: Int,
    dailyStreak: Int,
    dueReviewCount: Int,
    dailyPlanCompleted: Int,
    dailyPlanTotal: Int,
    dailyPuzzle: TacticalPuzzle,
    lastAnalyzedGame: SavedGameEntity?,
    onNavigateToAnalysis: () -> Unit,
    onOpenSavedGame: (SavedGameEntity) -> Unit,
    onNavigateToPuzzles: () -> Unit,
    onNavigateToEngine: () -> Unit,
    onNavigateToOpeningsTrainer: () -> Unit,
    onNavigateToEndgames: () -> Unit,
    onNavigateToTacticsLessons: () -> Unit,
    onNavigateToVision: () -> Unit,
    onNavigateToDailyPlan: () -> Unit,
    onNavigateToSpacedRepetition: () -> Unit,
    unlockedAchievementsCount: Int = 0,
    totalAchievementsCount: Int = 20,
    onNavigateToAchievements: () -> Unit = {},
    onNavigateToSupport: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val shortcuts = listOf(
        QuickShortcut("خطة اليوم", "$dailyPlanCompleted/$dailyPlanTotal مكتمل", Icons.Default.AutoAwesome, "shortcut_daily_plan", onNavigateToDailyPlan),
        QuickShortcut("مراجعة اليوم", if (dueReviewCount > 0) "$dueReviewCount مستحق" else "مكتملة", Icons.AutoMirrored.Filled.MenuBook, "shortcut_sr", onNavigateToSpacedRepetition),
        QuickShortcut("ضد المحرك", "800 - 2000 إيلو", Icons.Default.SmartToy, "shortcut_engine", onNavigateToEngine),
        QuickShortcut("مدرب الافتتاحيات", "تدريب من الذاكرة", Icons.AutoMirrored.Filled.MenuBook, "shortcut_openings", onNavigateToOpeningsTrainer),
        QuickShortcut("النهايات", "12 تمرينًا أساسيًا", Icons.Default.School, "shortcut_endgames", onNavigateToEndgames),
        QuickShortcut("دروس التكتيك", "5 مهارات + 15 لغزًا", Icons.Default.AutoAwesome, "shortcut_lessons", onNavigateToTacticsLessons),
        QuickShortcut("الرؤية والعمى", "3 أوضاع بصرية", Icons.Default.Analytics, "shortcut_vision", onNavigateToVision),
        QuickShortcut("الألغاز", "تكتيك يومي", Icons.Default.Extension, "shortcut_puzzles", onNavigateToPuzzles)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_chess_hero_banner_1796731894701),
                    contentDescription = "شعار مدرسة الشطرنج",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x330D2B1F),
                                    Color(0xD90A241A)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "أهلًا بك في مدرسة الشطرنج",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "طوّر مستواك عبر تحليل المباريات، الافتتاحيات، والألغاز التكتيكية.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Daily Streak & Simple Achievements Strip
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_streak_card")
                    .clickable(onClick = onNavigateToAchievements),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "السلسلة اليومية",
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Column {
                            Text(
                                text = "السلسلة اليومية: ${ArabicFormatters.daysCount(dailyStreak)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "حافظ على التدريب اليومي لرفع سلسلتك",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "الأوسمة",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$unlockedAchievementsCount/$totalAchievementsCount",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Import Games CTA Card
        item {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_import_card")
                    .clickable(onClick = onNavigateToAnalysis)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CloudDownload,
                                    contentDescription = "استيراد المباريات",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "استورد مبارياتك",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "من Chess.com و Lichess وحلّل كل نقلة بالمحرك",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Weekly Progress + Puzzle of the Day
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "التقدم الأسبوعي",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        WeeklyProgressRing(completed = weeklySolved, goal = 15)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "الهدف الأسبوعي: 15 لغزًا",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_daily_puzzle_card")
                        .clickable(onClick = onNavigateToPuzzles),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "تحدي اليوم",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = dailyPuzzle.titleArabic,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "التصنيف: ${dailyPuzzle.rating} • ${dailyPuzzle.themeArabic}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.height(10.dp))
                        FilledTonalButton(
                            onClick = onNavigateToPuzzles,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            Text("حل الآن")
                        }
                    }
                }
            }
        }

        // Daily Streak & Training Plan Strip
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToDailyPlan),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "خطة التدريب اليومية • السلسلة: ${ArabicFormatters.daysCount(dailyStreak)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "أنجزت $dailyPlanCompleted من $dailyPlanTotal مهام اليوم" +
                                if (dueReviewCount > 0) " • $dueReviewCount للمراجعة" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    WeeklyProgressRing(completed = dailyPlanCompleted, goal = dailyPlanTotal.coerceAtLeast(1), unitLabel = "مهمة")
                }
            }
        }

        // Last Analyzed Game Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("آخر مباراة محللة", style = MaterialTheme.typography.titleMedium)
                        }
                        if (lastAnalyzedGame != null) {
                            Text(
                                text = lastAnalyzedGame.source,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (lastAnalyzedGame != null) {
                        Text(
                            text = "${lastAnalyzedGame.whiteName} ضد ${lastAnalyzedGame.blackName}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "الدقة: الأبيض ${lastAnalyzedGame.whiteAccuracy}% • الأسود ${lastAnalyzedGame.blackAccuracy}% • النتيجة ${lastAnalyzedGame.result}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onOpenSavedGame(lastAnalyzedGame) },
                            modifier = Modifier.testTag("open_last_analyzed_btn")
                        ) {
                            Text("فتح التحليل")
                        }
                    } else {
                        Text(
                            text = "لم تحلّل أي مباراة بعد. استورد مباراة من Chess.com أو Lichess واكتشف دقة نقلاتك.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick Training Shortcuts
        item {
            Text(
                text = "اختصارات التدريب السريع",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(shortcuts) { item ->
                    ElevatedCard(
                        modifier = Modifier
                            .width(152.dp)
                            .testTag(item.testTag)
                            .clickable(onClick = item.onClick)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // تذييل اختياري بسيط لصفحة الدعم
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.TextButton(
                    onClick = onNavigateToSupport,
                    modifier = Modifier.testTag("home_footer_support_link")
                ) {
                    Text(
                        text = "☕ ادعم الموقع",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
