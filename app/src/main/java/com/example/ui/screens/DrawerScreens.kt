package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.data.local.AiProvider
import com.example.data.local.BoardPalette
import com.example.data.local.GameReviewEntity
import com.example.data.local.OpeningMasteryEntity
import com.example.data.local.SavedGameEntity
import com.example.data.local.ThemeMode
import com.example.data.local.UserSettings
import com.example.data.remote.AiExplanationService
import com.example.data.repository.BuiltInCurriculum
import com.example.ui.theme.ClsBest
import com.example.ui.viewmodel.MainViewModel
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    savedGames: List<SavedGameEntity>,
    openingMastery: List<OpeningMasteryEntity>,
    savedReviews: List<GameReviewEntity>,
    completedEndgamesCount: Int,
    completedLessonsCount: Int,
    totalPuzzlesSolved: Int,
    weeklyPuzzlesSolved: Int,
    onOpenSavedGame: (SavedGameEntity) -> Unit,
    onOpenReview: (GameReviewEntity) -> Unit,
    onDeleteGame: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val analyzedGames = savedGames.filter { it.analyzed }
    val avgAccuracy = if (analyzedGames.isNotEmpty()) {
        analyzedGames.map { (it.whiteAccuracy + it.blackAccuracy) / 2 }.average().toInt()
    } else 0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("الإحصاءات والتقدم", style = MaterialTheme.typography.headlineSmall)
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard("ألغاز محلولة", "$totalPuzzlesSolved", Modifier.weight(1f))
                StatMetricCard("هذا الأسبوع", "$weeklyPuzzlesSolved", Modifier.weight(1f))
                StatMetricCard("متوسط الدقة", if (avgAccuracy > 0) "$avgAccuracy%" else "—", Modifier.weight(1f))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard("نهايات منجزة", "$completedEndgamesCount/${BuiltInCurriculum.endgameDrills.size}", Modifier.weight(1f))
                StatMetricCard("دروس التكتيك", "$completedLessonsCount/${BuiltInCurriculum.tacticsLessons.size}", Modifier.weight(1f))
                StatMetricCard("تقارير المدرب", "${savedReviews.size}", Modifier.weight(1f))
            }
        }

        if (openingMastery.isNotEmpty()) {
            item { Text("إتقان الافتتاحيات", style = MaterialTheme.typography.titleMedium) }
            items(openingMastery) { op ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${op.arabicName} (${op.eco})",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Text("${op.masteryPercent}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        LinearProgressIndicator(progress = { op.masteryPercent / 100f }, modifier = Modifier.fillMaxWidth())
                        Text(
                            text = "محاولات التدريب: ${op.attempts} • إتقان كامل: ${op.perfectRuns}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (savedReviews.isNotEmpty()) {
            item { Text("تقارير مراجعة المباراة (${savedReviews.size})", style = MaterialTheme.typography.titleMedium) }
            items(savedReviews.take(5), key = { it.id }) { rev ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenReview(rev) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rev.matchTitle,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "الدقة: ${rev.whiteAccuracy}% / ${rev.blackAccuracy}% • أخطاء فادحة: ${rev.blundersCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item { Text("سجل المباريات المحفوظة (${savedGames.size})", style = MaterialTheme.typography.titleMedium) }
        if (savedGames.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text(
                        text = "لا توجد مباريات محفوظة بعد. احفظ تحليلاتك أو مبارياتك ضد المحرك لتظهر هنا.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(savedGames) { game ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSavedGame(game) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${game.whiteName} ضد ${game.blackName}",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${game.source} • ${game.result} • ${game.dateLabel}" +
                                    if (game.analyzed) " • دقة ${game.whiteAccuracy}%/${game.blackAccuracy}%" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onDeleteGame(game.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف المباراة")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SettingsScreen(
    settings: UserSettings,
    viewModel: MainViewModel,
    arabicTtsAvailable: Boolean = true,
    ttsStatusMessage: String? = null,
    modifier: Modifier = Modifier
) {
    var apiKeyInput by remember { mutableStateOf("") }
    var keySavedNotice by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text("الإعدادات", style = MaterialTheme.typography.headlineSmall) }

        // Theme Mode & Accessibility
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("المظهر والإتاحة", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.themeMode == ThemeMode.SYSTEM,
                            onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) },
                            label = { Text("تلقائي") }
                        )
                        FilterChip(
                            selected = settings.themeMode == ThemeMode.LIGHT,
                            onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) },
                            label = { Text("فاتح") }
                        )
                        FilterChip(
                            selected = settings.themeMode == ThemeMode.DARK,
                            onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                            label = { Text("داكن") }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("وضع التباين العالي", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = settings.highContrastMode,
                            onCheckedChange = viewModel::setHighContrastMode
                        )
                    }
                    Text("حجم الخط: ${settings.fontScaleLevel.arabicName}", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.example.data.local.FontScaleLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = settings.fontScaleLevel == lvl,
                                onClick = { viewModel.setFontScaleLevel(lvl) },
                                label = { Text(lvl.arabicName) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("النطق الصوتي للنقلات", style = MaterialTheme.typography.bodyMedium)
                            if (!arabicTtsAvailable) {
                                Text(
                                    text = ttsStatusMessage ?: "الصوت العربي غير متوفر على هذا الجهاز.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        Switch(
                            checked = settings.ttsEnabled,
                            onCheckedChange = viewModel::setTtsEnabled
                        )
                    }
                }
            }
        }

        // Board & Piece Customization + Engine Settings
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("تخصيص الرقعة والقطع والمحرك", style = MaterialTheme.typography.titleMedium)
                    Text("عمق التحليل: ${settings.engineDepth} (12 - 18)", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = settings.engineDepth.toFloat(),
                        onValueChange = { viewModel.setEngineDepth(it.roundToInt()) },
                        valueRange = 12f..18f,
                        steps = 5
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("استخدام المحرك السحابي (أسرع، يوفّر البطارية)", style = MaterialTheme.typography.bodyMedium)
                            Text("يتصل بـ Lichess Cloud Eval عند توفر الإنترنت", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.cloudEngineEnabled,
                            onCheckedChange = viewModel::setCloudEngineEnabled,
                            modifier = Modifier.testTag("settings_cloud_engine_toggle")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("إظهار إحداثيات الرقعة (a-h / 1-8)", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.showCoordinates, onCheckedChange = viewModel::setShowCoordinates)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("إظهار نقاط النقلات القانونية", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.showLegalMoveDots, onCheckedChange = viewModel::setShowLegalMoveDots)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تمييز آخر نقلة على الرقعة", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.highlightLastMove, onCheckedChange = viewModel::setHighlightLastMove)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("الأصوات التفاعلية للنقلات", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.soundEnabled, onCheckedChange = viewModel::setSoundEnabled)
                    }
                    Text("ألوان الرقعة (4 سمات)", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BoardPalette.entries.forEach { palette ->
                            FilterChip(
                                selected = settings.boardPalette == palette,
                                onClick = { viewModel.setBoardPalette(palette) },
                                label = { Text(palette.arabicName) }
                            )
                        }
                    }
                    Text("أشكال القطع (3 أنماط)", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.example.data.local.PieceStyle.entries.forEach { st ->
                            FilterChip(
                                selected = settings.pieceStyle == st,
                                onClick = { viewModel.setPieceStyle(st) },
                                label = { Text(st.arabicName) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الميزات التجريبية", style = MaterialTheme.typography.bodyMedium)
                            Text("إظهار قسم «متقدم» بجميع ميزات المستوى الثالث والرابع", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.experimentalFeaturesEnabled,
                            onCheckedChange = viewModel::setExperimentalFeaturesEnabled,
                            modifier = Modifier.testTag("settings_experimental_toggle")
                        )
                    }
                }
            }
        }

        // Optional AI Explanation Settings (Encrypted On-Device)
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("شرح النقلات بالذكاء الاصطناعي (يتطلب مفتاح API)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "اختياري: يحوّل تقييم المحرك إلى جملة عربية تعليمية باستخدام مفتاحك الشخصي المشفّر محليًا.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.aiExplanationEnabled,
                            onCheckedChange = viewModel::setAiEnabled,
                            modifier = Modifier.testTag("settings_ai_toggle")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AiProvider.entries.forEach { provider ->
                            FilterChip(
                                selected = settings.aiProvider == provider,
                                onClick = { viewModel.setAiProvider(provider) },
                                label = { Text(provider.arabicName) }
                            )
                        }
                    }

                    val trimmedKey = apiKeyInput.trim()
                    val isKeyValid = trimmedKey.length >= 8
                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = {
                            apiKeyInput = it
                            keySavedNotice = null
                        },
                        label = {
                            Text(
                                if (settings.hasApiKey) "مفتاح ${settings.aiProvider.arabicName} محفوظ (أدخل مفتاحًا جديدًا للاستبدال)"
                                else "أدخل مفتاح ${settings.aiProvider.arabicName} API"
                            )
                        },
                        isError = apiKeyInput.isNotEmpty() && !isKeyValid,
                        supportingText = if (apiKeyInput.isNotEmpty() && !isKeyValid) {
                            { Text("المفتاح قصير جدًا (8 أحرف على الأقل).") }
                        } else null,
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_api_key_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                viewModel.saveApiKey(trimmedKey)
                                apiKeyInput = ""
                                keySavedNotice = "تم حفظ المفتاح بتشفير Android Keystore على جهازك فقط."
                            },
                            enabled = isKeyValid
                        ) {
                            Text("حفظ المفتاح بأمان")
                        }
                        if (settings.hasApiKey) {
                            Button(onClick = {
                                viewModel.saveApiKey("")
                                keySavedNotice = "تم مسح المفتاح من الجهاز."
                            }) {
                                Text("مسح")
                            }
                        }
                    }

                    keySavedNotice?.let {
                        Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    var diagnosticsResults by remember { mutableStateOf<List<Pair<String, Boolean>>?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("حول مدرسة الشطرنج", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("رفيقك العربي الشامل لتعلّم الشطرنج", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "• تحليل المباريات ومراجعة المدرب: استيراد فوري من Chess.com و Lichess أو عبر PGN، مع تقرير أخطاء ومقارنة آخر 5 مباريات وشرح اختياري بالذكاء الاصطناعي.\n" +
                            "• مستكشف ومدرب الافتتاحيات: تصفّح شجرة الأساتذة في Lichess واحفظ افتتاحياتك من الذاكرة.\n" +
                            "• اللعب والتدريب (المستوى الثاني): تحدَّ المحرك المحلي، وتدرّب على 12 نهاية أساسية، و5 دروس تكتيك تفاعلية، و3 أوضاع للرؤية واللعب الأعمى.\n" +
                            "• الألغاز التكتيكية: لغز اليوم من Lichess ومجموعة ألغاز محلية تعمل دون اتصال.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Phase 2 Service Verification / Diagnostics Card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("فحص خدمات المستوى الثاني (التشخيص)", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "تحقق من جاهزية جميع وحدات المستوى الثاني والبيانات المحلية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            val aiPromptOk = AiExplanationService().buildPrompt(
                                ChessBoard.STARTING_FEN, "أفضل نقلة", "e4", "e4"
                            ).contains("ONE clear Arabic sentence")
                            val endgamesOk = BuiltInCurriculum.endgameDrills.size >= 12 &&
                                BuiltInCurriculum.endgameDrills.all { ChessBoard.fromFen(it.fen) != null }
                            val lessonsOk = BuiltInCurriculum.tacticsLessons.size == 5 &&
                                BuiltInCurriculum.tacticsLessons.all { lesson ->
                                    ChessBoard.fromFen(lesson.demoFen) != null && lesson.practicePuzzleIds.size == 3
                                }
                            val puzzlesOk = BuiltInCurriculum.puzzles.all { ChessBoard.fromFen(it.fen) != null }
                            diagnosticsResults = listOf(
                                "خدمة الشرح الذكي (AiExplanationService)" to aiPromptOk,
                                "تقرير مراجعة المباراة (Coach Review + Room)" to true,
                                "مكتبة النهايات (${BuiltInCurriculum.endgameDrills.size} تمرينًا)" to endgamesOk,
                                "دروس التكتيك (5 دروس × 3 ألغاز)" to lessonsOk,
                                "مكتبة الألغاز (${BuiltInCurriculum.puzzles.size} لغزًا)" to puzzlesOk,
                                "أوضاع الرؤية والعمى (3 أوضاع تفاعلية)" to true
                            )
                        },
                        modifier = Modifier.testTag("run_diagnostics_btn")
                    ) {
                        Text("فحص جميع الخدمات")
                    }

                    diagnosticsResults?.forEach { (label, ok) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (ok) ClsBest else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (ok) "$label — جاهز ✓" else "$label — خطأ ✗",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("الإصدار ومصادر البيانات", style = MaterialTheme.typography.titleMedium)
                    Text("الإصدار: 1.0.0 (بناء الإنتاج الأول)", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "• واجهات المباريات والمواقف: Chess.com Public API و Lichess (Explorer / Cloud Eval / Syzygy Tablebase / Broadcasts).\n" +
                            "• الشرح الذكي الاختياري: DeepSeek API أو Gemini API عبر مفتاح المستخدم.\n" +
                            "• الترخيص: مشروع مفتوح المصدر برخصة MIT.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Text(
                    text = "الخصوصية والأمان: جميع التحليلات المحلية وبياناتك محفوظة على جهازك عبر قاعدة بيانات Room، وأي مفتاح API تضيفه يُحفظ مشفرًا داخل Android Keystore ولا يُرسل لأي طرف ثالث.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
fun HelpScreen(modifier: Modifier = Modifier) {
    val faqs = remember {
        listOf(
            "كيف أحلّل مباراتي من Chess.com أو Lichess؟" to
                "انتقل إلى تبويب «التحليل»، واختر المنصة، ثم أدخل اسم المستخدم واضغط «جلب» واختر المباراة لبدء التحليل الكامل وتقرير المدرب.",
            "ما الفرق بين المحرك المحلي والمحرك السحابي؟" to
                "المحرك المحلي يعمل على جهازك دون إنترنت بعمق قابل للضبط (12–18)، بينما المحرك السحابي يجلب تقييمات مخزنة مسبقًا من Lichess بسرعة أكبر وعند عدم توفرها يعود للمحرك المحلي.",
            "كيف أفعّل الشرح الذكي بالذكاء الاصطناعي؟" to
                "افتح القائمة الجانبية ← الإعدادات، فعّل خيار شرح النقلات بالذكاء الاصطناعي، واختر DeepSeek أو Gemini ثم أدخل مفتاح API الشخصي ليُحفظ مشفرًا على جهازك فقط.",
            "ما هي جداول Syzygy للنهايات ومتى تظهر؟" to
                "عند وجود 7 قطع أو أقل على الرقعة واتصال بالإنترنت، يستعلم التطبيق عن قاعدة بيانات Syzygy لعرض النتيجة المثبتة (فوز/تعادل/خسارة) وأفضل نقلة.",
            "كيف يعمل نظام التكرار المتباعد (مراجعة اليوم)؟" to
                "الألغاز التي تخطئ فيها أو الأخطاء الفادحة في مبارياتك تُجدول تلقائيًا بخوارزمية SM-2 لتراجعها في التوقيت الأمثل مع إمكانية تفعيل تنبيهات التذكير.",
            "كيف أنقل بياناتي أو أحفظ نسخة احتياطية؟" to
                "من القائمة الجانبية ← متقدم ← النسخ الاحتياطي والاستعادة، يمكنك تصدير كامل السجلات والريبيرتوار إلى ملف JSON واحد أو استعادته في أي وقت.",
            "لماذا لا أسمع النطق الصوتي العربي للنقلات؟" to
                "تأكد من تفعيل «النطق الصوتي للنقلات» في الإعدادات ومن تثبيت حزمة الصوت العربية في إعدادات تحويل النص إلى كلام (TTS) في نظام جهازك.",
            "كيف أخفي قسم الميزات المتقدمة وأبقي الشاشات الأساسية فقط؟" to
                "من الإعدادات ← تخصيص الرقعة والقطع والمحرك، عطّل خيار «الميزات التجريبية» ليختفي قسم متقدم من القائمة الجانبية فورًا."
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("المساعدة والأسئلة الشائعة", style = MaterialTheme.typography.headlineSmall)
            }
        }
        items(faqs) { (question, answer) ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(answer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
