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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.model.CalculationMethod
import com.nooryawmak.data.model.IslamicConstants
import com.nooryawmak.openAppDetailsSettings
import com.nooryawmak.requestIgnoreBatteryOptimizationsForApp
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.SoftGold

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

    val lifecycleOwner = LocalLifecycleOwner.current
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    var dndGranted by remember { mutableStateOf(nm.isNotificationPolicyAccessGranted) }
    var batteryUnrestricted by remember { mutableStateOf(pm.isIgnoringBatteryOptimizations(context.packageName)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                dndGranted = nm.isNotificationPolicyAccessGranted
                batteryUnrestricted = pm.isIgnoringBatteryOptimizations(context.packageName)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val channelAudit = remember(settings.dhikrSoundMode) { viewModel.inspectNotificationChannels() }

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
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("الإعدادات والإحصائيات", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "تُحفظ جميع الإعدادات، النقاط، والمهام محلياً وتلقائياً على جهازك (لتغيير الوضع النهاري/الليلي استخدم الأيقونة أعلى الشاشة).",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // User Statistics
        item {
            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("إحصائيات الذكر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("ذكر الأسبوع: $totalWeekDhikr · ذكر الشهر: $totalMonthDhikr")
                    Text("الهدف اليومي: ${settings.dailyDhikrGoal} تسبيحة", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Arabic Typography Size (Dark/Light toggle intentionally moved to top app bar)
        item {
            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("حجم الخط العربي: ${(settings.arabicFontScale * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("طريقة حساب مواقيت الصلاة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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

        // Weekly Creator Supplication section
        item {
            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("دعوة لصانع التطبيق (أسبوعي)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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

        // Android Permissions, Channel Audio Audit & Battery Optimization Guidance
        item {
            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("أذونات أندرويد واستمرارية صوت الأذكار", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "كل ذكر يستخدم قناة إشعارات مخصصة بصوته الشرعي دون نغمة النظام الافتراضية، ويتم التحقق تلقائياً من عدم تداخل الأصوات.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (!channelAudit.areNotificationsEnabled || channelAudit.anyCustomChannelMuted || channelAudit.anyCustomChannelSystemModified) {
                        Text(
                            text = "تنبيه النظام: قام إعداد إشعارات الهاتف بتعديل أو كتم إحدى قنوات الأذكار. يرجى مراجعة إعدادات إشعارات التطبيق.",
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftGold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("قنوات الإشعارات")
                        }
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (dndGranted) "عدم الإزعاج مفعل" else "عدم الإزعاج")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            requestIgnoreBatteryOptimizationsForApp(context)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (batteryUnrestricted) "البطارية غير مقيدة (موصى به ✓)" else "استثناء التطبيق من تحسين البطارية (مباشر)")
                    }
                    OutlinedButton(
                        onClick = {
                            openAppDetailsSettings(context)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("فتح صفحة التطبيق مباشرة (البطارية والأذونات)")
                    }
                    Text(
                        text = "في هواتف أوبو وريلمي وشاومي وسامسونج: إذا لم تظهر نافذة السماح أو لم تجد التطبيق في قائمة البطارية، افتح «صفحة التطبيق مباشرة» ثم اختر استهلاك البطارية ← السماح بالنشاط في الخلفية / غير مقيد.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Hadith Library & Reset Defaults (Manual Backup completely removed)
        item {
            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onOpenHadith, modifier = Modifier.fillMaxWidth()) {
                        Text("فتح مكتبة الحديث الشريف")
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
