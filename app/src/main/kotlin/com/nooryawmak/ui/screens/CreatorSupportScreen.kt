package com.nooryawmak.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.IslamicConstants
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.theme.EmeraldDeep
import com.nooryawmak.ui.theme.EmeraldMedium
import com.nooryawmak.ui.theme.IvoryCanvas
import com.nooryawmak.ui.theme.SoftGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorSupportScreen(
    viewModel: NoorViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val availability = viewModel.audioAvailability(
        AudioCategory.DUA,
        IslamicConstants.CREATOR_SUPPORT_DUA_AUDIO_FILE
    )
    val isThisPlaying = audioState.isPlaying &&
        audioState.activeCategory == AudioCategory.DUA &&
        audioState.activeFileName == IslamicConstants.CREATOR_SUPPORT_DUA_AUDIO_FILE

    val fullShareText = buildString {
        appendLine(IslamicConstants.CREATOR_SUPPORT_DUA_TITLE_AR)
        appendLine()
        IslamicConstants.CREATOR_SUPPORT_DUA_LINES.forEach { appendLine(it) }
        appendLine()
        append("— تطبيق نور يومك")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("دعم صاحب التطبيق") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMedium)))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = SoftGold)
                            Text(
                                text = IslamicConstants.CREATOR_SUPPORT_DUA_TITLE_AR,
                                style = MaterialTheme.typography.titleMedium,
                                color = SoftGold,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IslamicConstants.CREATOR_SUPPORT_DUA_LINES.forEachIndexed { idx, line ->
                            val isLast = idx == IslamicConstants.CREATOR_SUPPORT_DUA_LINES.lastIndex
                            Text(
                                text = line,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isLast) SoftGold else IvoryCanvas,
                                fontWeight = if (isLast) FontWeight.Bold else FontWeight.Normal,
                                textAlign = if (isLast) TextAlign.Center else TextAlign.Start,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (availability != AudioAvailability.MISSING) {
                                if (isThisPlaying) {
                                    Button(
                                        onClick = { viewModel.audioEngine.stop() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                        )
                                    ) {
                                        Icon(Icons.Rounded.Stop, contentDescription = null)
                                        Text("إيقاف الصوت")
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            viewModel.playAudio(
                                                AudioCategory.DUA,
                                                IslamicConstants.CREATOR_SUPPORT_DUA_AUDIO_FILE,
                                                "دعاء لصانع التطبيق"
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = SoftGold,
                                            contentColor = EmeraldDeep
                                        )
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                        Text("استماع للدعاء")
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, fullShareText)
                                    }
                                    context.startActivity(Intent.createChooser(send, "مشاركة الدعاء"))
                                }
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = IvoryCanvas)
                                Text("مشاركة", color = IvoryCanvas)
                            }
                        }
                    }
                }
            }

            item {
                Card {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("التذكير الأسبوعي بالدعاء لصانع التطبيق", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "يعرض تذكيراً أسبوعياً للدعاء لصانع التطبيق ووالديه وأهله دون تكرار في نفس الأسبوع.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
