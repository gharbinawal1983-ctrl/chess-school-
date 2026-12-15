package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.CoachPersona
import com.example.chess.CornerCoachState
import com.example.ui.theme.AppI18n
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.LocalAppLanguage

@Composable
fun CornerCoachOverlay(
    coachState: CornerCoachState,
    isOffline: Boolean,
    onSelectPersona: (CoachPersona) -> Unit,
    onToggleExpanded: () -> Unit,
    onRequestGemini: () -> Unit,
    onToggleAutoGemini: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = AppI18n.resolveEffectiveLanguage(LocalAppLanguage.current)
    val persona = coachState.selectedPersona
    val accentColor = Color(persona.accentHex)
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp + navBottom),
        contentAlignment = Alignment.BottomEnd
    ) {
        if (!coachState.isExpanded) {
            Surface(
                onClick = onToggleExpanded,
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f)),
                modifier = Modifier
                    .widthIn(min = 48.dp)
                    .testTag("corner_coach_toggle_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(persona.badgeEmoji, fontSize = 16.sp)
                    }
                    Text(
                        text = coachLabel(lang, persona.localizedName(lang)),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Default.ExpandLess,
                        contentDescription = expandLabel(lang),
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = coachState.isExpanded,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 10.dp,
                border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
                    .testTag("corner_coach_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(persona.badgeEmoji, fontSize = 20.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = persona.localizedName(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = persona.localizedTitle(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onRequestGemini,
                            enabled = !coachState.isGeminiLoading,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("corner_coach_gemini_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = askGeminiLabel(lang),
                                tint = accentColor
                            )
                        }
                        IconButton(
                            onClick = onToggleExpanded,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("corner_coach_collapse_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExpandMore,
                                contentDescription = collapseLabel(lang)
                            )
                        }
                    }

                    // 4 Persona switcher chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CoachPersona.entries.forEach { option ->
                            val selected = option == persona
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectPersona(option) },
                                label = {
                                    Text(
                                        text = "${option.badgeEmoji} ${option.localizedName(lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("coach_persona_chip_${option.id}")
                            )
                        }
                    }

                    // Instant local coach bubble (zero latency, works offline)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = localBadgeLabel(lang),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            Text(
                                text = coachState.localComment.ifBlank { fallbackPromptLabel(lang) },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Gemini controls + optional live response
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onRequestGemini,
                            enabled = !coachState.isGeminiLoading,
                            modifier = Modifier.testTag("corner_coach_ask_gemini_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(4.dp))
                            Text(
                                text = if (coachState.isGeminiLoading) loadingLabel(lang) else askGeminiLabel(lang),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        FilterChip(
                            selected = coachState.autoAskGemini,
                            onClick = onToggleAutoGemini,
                            label = {
                                Text(
                                    text = autoGeminiLabel(lang),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.testTag("corner_coach_auto_gemini_chip")
                        )
                    }

                    if (coachState.isGeminiLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text(
                                text = loadingStatusLabel(lang, persona.localizedName(lang)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (!coachState.geminiComment.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("corner_coach_gemini_response")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = liveGeminiBadgeLabel(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = coachState.geminiComment,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    } else if (!coachState.geminiError.isNullOrBlank()) {
                        Text(
                            text = coachState.geminiError,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (isOffline) {
                        Text(
                            text = offlineHintLabel(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun coachLabel(lang: AppLanguage, name: String): String = when (lang) {
    AppLanguage.EN -> "Coach: $name"
    AppLanguage.FR -> "Coach : $name"
    AppLanguage.AR, AppLanguage.AUTO -> "المدرب: $name"
}

private fun expandLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.EN -> "Expand Coach"
    AppLanguage.FR -> "Ouvrir le coach"
    AppLanguage.AR, AppLanguage.AUTO -> "فتح المدرب الشخصي"
}

private fun collapseLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.EN -> "Minimize Coach"
    AppLanguage.FR -> "Réduire le coach"
    AppLanguage.AR, AppLanguage.AUTO -> "تصغير المدرب"
}

private fun localBadgeLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.EN -> "Instant Local Coach"
    AppLanguage.FR -> "Coach local instantané"
    AppLanguage.AR, AppLanguage.AUTO -> "توجيه محلي فوري"
}

private fun liveGeminiBadgeLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.EN -> "✨ Live Gemini Coach"
    AppLanguage.FR -> "✨ Coach Gemini en direct"
    AppLanguage.AR, AppLanguage.AUTO -> "✨ تفسير Gemini الحي"
}

private fun askGeminiLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.EN -> "Ask Gemini"
    AppLanguage.FR -> "Demander à Gemini"
    AppLanguage.AR, AppLanguage.AUTO -> "اسأل Gemini"
}

private fun autoGeminiLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.EN -> "Auto Gemini"
    AppLanguage.FR -> "Auto Gemini"
    AppLanguage.AR, AppLanguage.AUTO -> "تلقائي"
}

private fun loadingLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.EN -> "Thinking..."
    AppLanguage.FR -> "Réflexion..."
    AppLanguage.AR, AppLanguage.AUTO -> "يفكّر..."
}

private fun loadingStatusLabel(lang: AppLanguage, name: String): String = when (lang) {
    AppLanguage.EN -> "Asking $name via Gemini..."
    AppLanguage.FR -> "Consultation de $name via Gemini..."
    AppLanguage.AR, AppLanguage.AUTO -> "جاري سؤال $name عبر Gemini..."
}

private fun offlineHintLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.EN -> "Offline mode — instant local coach active"
    AppLanguage.FR -> "Hors ligne — coach local instantané actif"
    AppLanguage.AR, AppLanguage.AUTO -> "وضع أوفلاين — يعمل المدرب المحلي الفوري"
}

private fun fallbackPromptLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.EN -> "Navigate moves or run Full Analysis for live commentary."
    AppLanguage.FR -> "Parcourez les coups ou lancez l'analyse complète."
    AppLanguage.AR, AppLanguage.AUTO -> "تنقل بين النقلات أو شغّل «تحليل كامل» لسماع تعليق المدرب."
}
