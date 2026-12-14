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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SavedGameEntity
import com.example.data.local.UserSettings
import com.example.ui.theme.AppI18n
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.LocalAppLanguage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EcosystemAndLanguageScreen(
    settings: UserSettings,
    savedGames: List<SavedGameEntity>,
    onSelectLanguage: (AppLanguage) -> Unit,
    onTogglePinOfflineGame: (Long) -> Unit,
    onOpenSavedGame: (SavedGameEntity) -> Unit,
    onOpenSupportPage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val resolvedLang = AppI18n.resolveEffectiveLanguage(settings.appLanguage)

    val pinnedIds = remember(settings.offlinePinnedGameIdsCsv) {
        settings.offlinePinnedGameIdsCsv.split(',').mapNotNull { it.toLongOrNull() }.toSet()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(AppI18n.t(lang, "ecosystem_title"), style = MaterialTheme.typography.headlineSmall)
            }
        }

        // 1) تأكيد مجانية المنصة بالكامل
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "جميع الميزات مجانية 100% للجميع",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "تحليل غير محدود حتى عمق 18، جميع الألغاز، موسوعة ECO، التنويعات، والمدرب الذكي متاحة مجانًا بدون اشتراكات أو قيود أو إعلانات.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(
                        onClick = onOpenSupportPage,
                        modifier = Modifier.testTag("ecosystem_support_link")
                    ) {
                        Icon(Icons.Default.Coffee, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(AppI18n.t(lang, "footer_support_link"))
                    }
                }
            }
        }

        // 2) دعم متعدد اللغات (عربي RTL / إنجليزي LTR / فرنسي LTR)
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("اللغة والاتجاه (عربي / English / Français)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "اللغة النشطة الآن: ${resolvedLang.nativeLabel} (${if (resolvedLang == AppLanguage.AR) "RTL" else "LTR"})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppLanguage.entries.forEach { option ->
                            FilterChip(
                                selected = settings.appLanguage == option,
                                onClick = { onSelectLanguage(option) },
                                label = { Text(option.labelArabic) },
                                modifier = Modifier.testTag("lang_chip_${option.code}")
                            )
                        }
                    }
                }
            }
        }

        // 3) حزمة الجوال (Expo) وPWA والعمل دون اتصال للتحليلات
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.InstallMobile, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("تطبيق الجوال (React Native) وPWA للويب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "• هذا التطبيق (Android الأصلي) يحفظ جميع تحليلاتك ومبارياتك محليًا في Room للعمل دون اتصال.\n• يتوفر تغليف React Native + Expo في مجلد `/mobile` وملفات PWA (manifest + Service Worker) في `/web-pwa`.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.OfflinePin, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("التحليلات المثبتة للعمل دون اتصال (${pinnedIds.size})", style = MaterialTheme.typography.titleMedium)
            }
        }

        if (savedGames.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text(
                        text = "احفظ تحليل أي مباراة من تبويب «التحليل» لتثبيته والوصول إليه دون إنترنت.",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            items(savedGames.take(15), key = { it.id }) { game ->
                val isPinned = game.id in pinnedIds
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${game.whiteName} ضد ${game.blackName}", fontWeight = FontWeight.Bold)
                            Text(
                                text = "${game.openingName.ifBlank { game.eco }} • دقة ${game.whiteAccuracy}%/${game.blackAccuracy}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onTogglePinOfflineGame(game.id) }) {
                            Icon(
                                imageVector = if (isPinned) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isPinned) "إزالة من المثبتة" else "تثبيت دون اتصال",
                                tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = { onOpenSavedGame(game) }) { Text("فتح") }
                    }
                }
            }
        }
    }
}
