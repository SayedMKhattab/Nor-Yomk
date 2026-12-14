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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.ui.NoorViewModel
import kotlin.math.roundToInt

@Composable
fun DhikrScreen(viewModel: NoorViewModel) {
    val adhkar by viewModel.adhkar.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var intervalSlider by remember(settings.dhikrIntervalMinutes) {
        mutableFloatStateOf(settings.dhikrIntervalMinutes.toFloat())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("الأذكار والتسبيح", style = MaterialTheme.typography.headlineMedium)
            Text(
                "الأعداد المقترحة للتنظيم فقط وليست أعداداً واجبة شرعاً إلا بما ثبت في السنة.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تذكير الذكر العشوائي التلقائي", style = MaterialTheme.typography.titleMedium)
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

            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(dhikr.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Row {
                            IconButton(onClick = { viewModel.toggleDhikrFavorite(dhikr) }) {
                                Icon(
                                    if (dhikr.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "تفضيل"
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

                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("العداد: ${dhikr.currentCount} / ${dhikr.customTarget}")
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { viewModel.resetDhikrCounter(dhikr.id) }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "تصفير")
                            }
                            if (availability != AudioAvailability.MISSING) {
                                OutlinedButton(onClick = {
                                    viewModel.playAudio(AudioCategory.DHIKR, dhikr.audioFileName, dhikr.text)
                                }) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "صوت")
                                    Text("استماع")
                                }
                            }
                            Button(onClick = { viewModel.incrementDhikr(dhikr) }) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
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
