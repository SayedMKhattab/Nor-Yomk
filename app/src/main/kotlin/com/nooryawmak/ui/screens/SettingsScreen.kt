package com.nooryawmak.ui.screens

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.IslamicConstants
import com.nooryawmak.ui.NoorViewModel

@Composable
fun SettingsScreen(
    viewModel: NoorViewModel,
    onOpenHadith: () -> Unit,
    onOpenCreatorSupport: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val monthlyStats by viewModel.monthlyStats.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showMethodMenu by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var exportedJson by remember { mutableStateOf<String?>(null) }

    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val dndGranted = nm.isNotificationPolicyAccessGranted
    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    val batteryUnrestricted = pm.isIgnoringBatteryOptimizations(context.packageName)

    val totalWeekDhikr = monthlyStats.take(7).sumOf { it.dhikrCount }
    val totalMonthDhikr = monthlyStats.sumOf { it.dhikrCount }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("تأكيد إعادة الضبط") },
            text = { Text("هل تريد استعادة جميع الإعدادات إلى القيم الافتراضية؟") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    viewModel.resetAllSettings()
                }) { Text("نعم، استعادة") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("إلغاء") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("الإعدادات والإحصائيات", style = MaterialTheme.typography.headlineMedium)
        }

        // User Statistics
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("إحصائيات الذكر", style = MaterialTheme.typography.titleMedium)
                    Text("ذكر الأسبوع: $totalWeekDhikr · ذكر الشهر: $totalMonthDhikr")
                    Text("الهدف اليومي: ${settings.dailyDhikrGoal} تسبيحة")
                }
            }
        }

        // Weekly Creator Supplication section
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("دعوة لصانع التطبيق (أسبوعي)", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = settings.weeklyCreatorDuaEnabled,
                            onCheckedChange = {
                                viewModel.updateWeeklyCreatorDua(
                                    enabled = it,
                                    dayOfWeek = settings.weeklyCreatorDuaDayOfWeek,
                                    hour = settings.weeklyCreatorDuaHour,
                                    minute = settings.weeklyCreatorDuaMinute,
                                    soundMode = settings.weeklyCreatorDuaSoundMode
                                )
                            }
                        )
                    }
                    Text(IslamicConstants.CREATOR_SUPPLICATION_AR, style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = onOpenCreatorSupport, modifier = Modifier.fillMaxWidth()) {
                        Text("فتح صفحة دعم صاحب التطبيق")
                    }
                }
            }
        }

        // Appearance & Font Size
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("الوضع الليلي (Dark Mode)", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = settings.isDarkTheme,
                            onCheckedChange = { viewModel.updateThemeAndFont(it, settings.arabicFontScale) }
                        )
                    }
                    Text("حجم الخط العربي: ${(settings.arabicFontScale * 100).toInt()}%")
                    Slider(
                        value = settings.arabicFontScale,
                        onValueChange = { viewModel.updateThemeAndFont(settings.isDarkTheme, it) },
                        valueRange = 0.85f..1.55f
                    )
                }
            }
        }

        // Calculation Method
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("طريقة حساب مواقيت الصلاة", style = MaterialTheme.typography.titleMedium)
                    val currentMethod = CalculationMethod.entries.firstOrNull { it.id == settings.calculationMethodId }
                        ?: CalculationMethod.EGYPTIAN
                    OutlinedButton(onClick = { showMethodMenu = true }) {
                        Text(currentMethod.arabicName)
                    }
                    DropdownMenu(expanded = showMethodMenu, onDismissRequest = { showMethodMenu = false }) {
                        CalculationMethod.entries.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.arabicName) },
                                onClick = {
                                    showMethodMenu = false
                                    viewModel.updateCalculationMethod(m)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Android Permissions & Battery Optimization Guidance
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("أذونات أندرويد واستمرارية التنبيهات", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "تحترم أنظمة أندرويد وضع عدم الإزعاج والوضع الصامت. يمكنك منح إذن الوصول لعدم الإزعاج واستثناء التطبيق من تحسين البطارية لعمل الأذان والأذكار عند إغلاق التطبيق.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                        }) {
                            Text(if (dndGranted) "إذن عدم الإزعاج مفعل" else "إعدادات عدم الإزعاج")
                        }
                        OutlinedButton(onClick = {
                            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                        }) {
                            Text(if (batteryUnrestricted) "البطارية غير مقيدة" else "إعدادات البطارية")
                        }
                    }
                }
            }
        }

        // Hadith Library, Backup & Reset
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onOpenHadith, modifier = Modifier.fillMaxWidth()) {
                        Text("فتح مكتبة الحديث الشريف")
                    }
                    OutlinedButton(
                        onClick = { viewModel.exportBackup { exportedJson = it } },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("تصدير نسخة احتياطية للإعدادات (JSON)")
                    }
                    exportedJson?.let { json ->
                        Text(json.take(240) + "...", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إعادة ضبط الإعدادات الافتراضية")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
