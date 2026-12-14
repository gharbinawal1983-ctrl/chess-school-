package com.example.ui.screens.pro

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * صفحة الدعم الاختياري (/support) — اختيارية تمامًا ولا تفتح أي ميزة ولا تُفرض على المستخدم.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupportScreen(
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var shamCashExpanded by remember { mutableStateOf(false) }
    var feedbackNotice by remember { mutableStateOf<String?>(null) }

    fun openOptionalUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            feedbackNotice = "تعذر فتح المتصفح على هذا الجهاز."
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .testTag("support_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Coffee,
                                contentDescription = "أيقونة القهوة",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "☕ ادعم \"مدرسة الشطرنج\"",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "\"مدرسة الشطرنج\" مجانية بالكامل، لكل من يريد أن يتعلم.\nلا اشتراكات، لا حدود، لا إعلانات.",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "كل ميزات الموقع متاحة للجميع مجاناً، والدعم اختياري تماماً.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "إذا أعجبك الموقع وأردت دعمه:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { openOptionalUrl("https://www.buymeacoffee.com/chessschool") },
                                modifier = Modifier.testTag("support_btn_bmc")
                            ) {
                                Text("☕ Buy Me a Coffee")
                            }

                            OutlinedButton(
                                onClick = { openOptionalUrl("https://www.paypal.com/paypalme/chessschool") },
                                modifier = Modifier.testTag("support_btn_paypal")
                            ) {
                                Text("💙 PayPal")
                            }

                            OutlinedButton(
                                onClick = { openOptionalUrl("https://github.com/sponsors") },
                                modifier = Modifier.testTag("support_btn_github")
                            ) {
                                Text("🐙 GitHub Sponsors")
                            }

                            OutlinedButton(
                                onClick = { shamCashExpanded = !shamCashExpanded },
                                modifier = Modifier.testTag("support_btn_shamcash")
                            ) {
                                Text("💳 شام كاش")
                            }
                        }

                        if (shamCashExpanded) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "الدعم الاختياري عبر شام كاش (Sham Cash)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "يمكنك استخدام حساب شام كاش الخاص بمشروع «مدرسة الشطرنج» للمساهمة الاختيارية في تغطية الخوادم وتطوير المحتوى العربي.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        feedbackNotice?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "كل مساهمة تساعد في:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text("• تطوير ميزات جديدة", style = MaterialTheme.typography.bodyMedium)
                        Text("• إبقاء الموقع مجانياً للجميع", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (onBack != null) {
                item {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("support_back_btn")
                    ) {
                        Text("← العودة إلى المنصة")
                    }
                }
            }
        }
    }
}
