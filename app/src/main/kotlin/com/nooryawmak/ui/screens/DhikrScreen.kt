package com.nooryawmak.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.SoftGold
import kotlin.math.roundToInt

@Composable
fun DhikrScreen(
    viewModel: NoorViewModel,
    onOpenMissions: () -> Unit = {}
) {
    val adhkar by viewModel.adhkar.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var intervalSlider by remember(settings.dhikrIntervalMinutes) {
        mutableFloatStateOf(settings.dhikrIntervalMinutes.toFloat())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("الأذكار والتسبيح", style = MaterialTheme.typography.headlineMedium)
            Text(
                "الأعداد المقترحة للتنظيم فقط وليست أعداداً واجبة شرعاً إلا بما ثبت في السنة.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Quick Shortcut to Daily Missions & Audio Store
        item {
            NoorSurfaceCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                            Text("مهماتي اليومية · ${missionsState.pointsBalance} نقطة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "كل تسبيحة تُحتسب تلقائياً في مهامك اليومية لفتح تسجيلات متجر الأصوات.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = onOpenMissions) {
                        Text("المهام")
                    }
                }
            }
        }

        // Auto Random Dhikr Reminder Settings
        item {
            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تذكير الذكر العشوائي التلقائي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = settings.dhikrRemindersEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.updateDhikrReminderSettings(
                                    enabled = enabled,
                                    intervalMinutes = intervalSlider.roundToInt(),
                                    startHour = settings.dhikrActiveStartHour,
                                    endHour = settings.dhikrActiveEndHour,
                                    randomMode = settings.dhikrRandomMode,
                                    soundMode = settings.dhikrSoundMode
                                )
                            }
                        )
                    }
                    Text("الفاصل الزمني: كل ${intervalSlider.roundToInt()} دقيقة (من 1 إلى 60 دقيقة)")
                    Slider(
                        value = intervalSlider,
                        onValueChange = { intervalSlider = it },
                        onValueChangeFinished = {
                            viewModel.updateDhikrReminderSettings(
                                enabled = settings.dhikrRemindersEnabled,
                                intervalMinutes = intervalSlider.roundToInt(),
                                startHour = settings.dhikrActiveStartHour,
                                endHour = settings.dhikrActiveEndHour,
                                randomMode = settings.dhikrRandomMode,
                                soundMode = settings.dhikrSoundMode
                            )
                        },
                        valueRange = 1f..60f
                    )
                    Text(
                        text = "يتوقف تذكير الأذكار التلقائي تلقائياً قبل كل صلاة مفروضة بدقيقة ولمدة 5 دقائق ثم يستأنف دون إرسال أي إشعارات متراكمة.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.sendTestDhikrNotification() }) {
                            Text("اختبار الإشعار الآن")
                        }
                    }
                }
            }
        }

        items(adhkar, key = { it.id }) { dhikr ->
            val availability = viewModel.audioAvailability(AudioCategory.DHIKR, dhikr.audioFileName)
            val progress = (dhikr.currentCount.toFloat() / dhikr.customTarget.coerceAtLeast(1)).coerceIn(0f, 1f)

            NoorSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(dhikr.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Row {
                            IconButton(onClick = { viewModel.toggleDhikrFavorite(dhikr) }) {
                                Icon(
                                    if (dhikr.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "تفضيل",
                                    tint = if (dhikr.isFavorite) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${dhikr.text}\n— تطبيق نور يومك")
                                }
                                context.startActivity(Intent.createChooser(send, "مشاركة الذكر"))
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = "مشاركة")
                            }
                        }
                    }

                    Text(dhikr.text, style = MaterialTheme.typography.titleMedium)
                    Text(dhikr.source, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("العداد: ${dhikr.currentCount} / ${dhikr.customTarget}", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { viewModel.resetDhikrCounter(dhikr.id) }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", modifier = Modifier.size(18.dp))
                            }
                            if (availability != AudioAvailability.MISSING) {
                                OutlinedButton(onClick = {
                                    viewModel.playAudio(AudioCategory.DHIKR, dhikr.audioFileName, dhikr.text)
                                }) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "صوت", modifier = Modifier.size(18.dp))
                                    Text("استماع")
                                }
                            }
                            Button(onClick = { viewModel.incrementDhikr(dhikr) }) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("تسبيح")
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
