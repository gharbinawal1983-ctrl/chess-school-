package com.example.ui.screens.pro

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.OpeningMasteryEntity
import com.example.data.local.PuzzleAttemptEntity
import com.example.data.local.SavedGameEntity
import com.example.data.local.UserSettings
import com.example.data.repository.ChessRepository
import com.example.data.repository.PsychologicalStyleAnalyzer
import com.example.ui.theme.AppI18n
import com.example.ui.theme.LocalAppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CoachPsychologyAndDigestScreen(
    settings: UserSettings,
    savedGames: List<SavedGameEntity>,
    puzzleAttempts: List<PuzzleAttemptEntity>,
    openingMastery: List<OpeningMasteryEntity>,
    currentAnalysisFen: String,
    repository: ChessRepository,
    onSaveDigestTargets: (botUrl: String, chatId: String, email: String) -> Unit,
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val lang = LocalAppLanguage.current
    val langCode = AppI18n.resolveEffectiveLanguage(lang).code

    val profile = remember(savedGames, openingMastery) {
        PsychologicalStyleAnalyzer.analyzeProfile(savedGames, openingMastery, repository)
    }
    val digest = remember(savedGames, puzzleAttempts, openingMastery, settings.dailyStreak) {
        PsychologicalStyleAnalyzer.buildWeeklyDigest(
            savedGames = savedGames,
            puzzleAttempts = puzzleAttempts,
            openingMastery = openingMastery,
            streakDays = settings.dailyStreak,
            repository = repository
        )
    }

    var botUrlInput by remember(settings.telegramBotUrl) { mutableStateOf(settings.telegramBotUrl) }
    var chatIdInput by remember(settings.telegramChatId) { mutableStateOf(settings.telegramChatId) }
    var emailInput by remember(settings.weeklyEmail) { mutableStateOf(settings.weeklyEmail) }
    var dispatchStatus by remember { mutableStateOf<String?>(null) }

    val digestText = when (langCode) {
        "en" -> digest.formattedTextEnglish
        "fr" -> digest.formattedTextFrench
        else -> digest.formattedTextArabic
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(AppI18n.t(lang, "psych_title"), style = MaterialTheme.typography.headlineSmall)
            }
        }

        // 1) التحليل النفسي للأسلوب
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "نمطك الشخصي: ${profile.primaryType.localizedTitle(langCode)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(profile.primaryType.summaryArabic, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "مُستخلَص من ${profile.gamesAnalyzed} مباراة محللة",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("خريطة السمات النفسية والتكتيكية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    val primary = MaterialTheme.colorScheme.primary
                    val grid = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    val axes = listOf(
                        profile.aggressionScore,
                        profile.tacticalPrecisionScore,
                        profile.positionalControlScore,
                        profile.defenseScore,
                        profile.riskAppetiteScore
                    )
                    Canvas(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val rMax = (minOf(size.width, size.height) * 0.42f)
                        for (ring in 1..3) {
                            val r = rMax * (ring / 3f)
                            val ringPath = Path()
                            axes.indices.forEach { i ->
                                val angle = -PI / 2.0 + i * (2.0 * PI / axes.size)
                                val pt = Offset(center.x + (r * cos(angle)).toFloat(), center.y + (r * sin(angle)).toFloat())
                                if (i == 0) ringPath.moveTo(pt.x, pt.y) else ringPath.lineTo(pt.x, pt.y)
                            }
                            ringPath.close()
                            drawPath(ringPath, color = grid, style = Stroke(width = 1.dp.toPx()))
                        }
                        val poly = Path()
                        axes.forEachIndexed { i, score ->
                            val r = rMax * (score / 100f)
                            val angle = -PI / 2.0 + i * (2.0 * PI / axes.size)
                            val pt = Offset(center.x + (r * cos(angle)).toFloat(), center.y + (r * sin(angle)).toFloat())
                            if (i == 0) poly.moveTo(pt.x, pt.y) else poly.lineTo(pt.x, pt.y)
                            drawCircle(primary, radius = 4.dp.toPx(), center = pt)
                        }
                        poly.close()
                        drawPath(poly, color = primary.copy(alpha = 0.25f))
                        drawPath(poly, color = primary, style = Stroke(width = 2.dp.toPx()))
                    }

                    StyleMeterRow("النزعة الهجومية", profile.aggressionScore)
                    StyleMeterRow("الصلابة الدفاعية", profile.defenseScore)
                    StyleMeterRow("الجرأة والمخاطرة", profile.riskAppetiteScore)
                    StyleMeterRow("الدقة التكتيكية", profile.tacticalPrecisionScore)
                    StyleMeterRow("السيطرة الاستراتيجية", profile.positionalControlScore)
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("توصيات المدرب لتطوير شخصيتك الشطرنجية", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    profile.recommendationsArabic.forEach { rec ->
                        Text("• $rec", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // 2) التقرير الأسبوعي وتكامل تيليجرام والبريد
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Summarize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("التقرير الأسبوعي عبر تيليجرام / البريد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Text(digestText, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                    }

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("البريد الإلكتروني للتقرير الأسبوعي") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = botUrlInput,
                        onValueChange = { botUrlInput = it },
                        label = { Text("رابط خادم بوت تيليجرام (اختياري /server/telegram)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = chatIdInput,
                        onValueChange = { chatIdInput = it },
                        label = { Text("معرّف محادثة تيليجرام (Chat ID)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                onSaveDigestTargets(botUrlInput, chatIdInput, emailInput)
                                dispatchStatus = "تم حفظ إعدادات التقرير وبوت تيليجرام ✓"
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("حفظ الإعدادات") }

                        Button(
                            onClick = {
                                val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:${Uri.encode(emailInput.trim())}")
                                    putExtra(Intent.EXTRA_SUBJECT, "التقرير الأسبوعي — مدرسة الشطرنج")
                                    putExtra(Intent.EXTRA_TEXT, digestText)
                                }
                                runCatching { context.startActivity(Intent.createChooser(mailIntent, "إرسال التقرير بالبريد")) }
                                    .onFailure { dispatchStatus = "لا يوجد تطبيق بريد مهيأ على الجهاز." }
                            },
                            modifier = Modifier.weight(1f).testTag("send_weekly_email_btn")
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("إرسال بالبريد")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, digestText)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "مشاركة التقرير عبر تيليجرام"))
                            },
                            modifier = Modifier.weight(1f).testTag("share_telegram_digest_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("مشاركة لتيليجرام")
                        }

                        if (botUrlInput.isNotBlank() && chatIdInput.isNotBlank()) {
                            OutlinedButton(
                                enabled = !isOffline,
                                onClick = {
                                    scope.launch {
                                        val cleanBase = botUrlInput.trim().trimEnd('/')
                                        val ok = withContext(Dispatchers.IO) {
                                            runCatching {
                                                val payload = JSONObject().apply {
                                                    put("chatId", chatIdInput.trim())
                                                    put("reportText", digestText)
                                                }.toString()
                                                val req = Request.Builder()
                                                    .url("$cleanBase/api/telegram/weekly-report")
                                                    .post(payload.toRequestBody("application/json".toMediaType()))
                                                    .build()
                                                OkHttpClient().newCall(req).execute().use { it.isSuccessful }
                                            }.getOrDefault(false)
                                        }
                                        dispatchStatus = if (ok) "تم إرسال التقرير تلقائيًا عبر بوت تيليجرام ✓" else "تعذر الاتصال بخادم تيليجرام. تحقق من الرابط وChat ID."
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("إرسال للبوت") }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString("/analyze $currentAnalysisFen"))
                            dispatchStatus = "تم نسخ أمر /analyze <FEN> — الصقه في بوت تيليجرام للتحليل الفوري!"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("نسخ أمر تحليل FEN لبوت تيليجرام")
                    }

                    dispatchStatus?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
                }
            }
        }
    }
}

@Composable
private fun StyleMeterRow(label: String, value: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("$value%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
