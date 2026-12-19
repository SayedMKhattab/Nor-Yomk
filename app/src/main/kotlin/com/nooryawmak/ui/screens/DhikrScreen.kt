package com.nooryawmak.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.seed.MorningEveningAdhkarCatalog
import com.nooryawmak.data.seed.MorningEveningKey
import com.nooryawmak.data.seed.PostPrayerAdhkarCatalog
import com.nooryawmak.data.seed.PostPrayerKey
import com.nooryawmak.domain.dhikr.DhikrReminderSelector
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.components.TasbihRosaryCard
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.QuranicFontFamily
import com.nooryawmak.ui.theme.SoftGold
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

@Composable
fun DhikrScreen(
    viewModel: NoorViewModel,
    onOpenMissions: () -> Unit = {},
    onOpenTasbihSkinsStore: () -> Unit = {},
    onOpenTapSoundsStore: () -> Unit = {},
    requestedSectionMode: String? = null,
    requestedPostPrayer: PostPrayerKey? = null,
    requestKey: Int = 0
) {
    val adhkar by viewModel.adhkar.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var sectionMode by remember { mutableStateOf("tasbih") } // "tasbih", "morning", "evening", "post_prayer"
    var activePostPrayer by remember { mutableStateOf(PostPrayerKey.FAJR) }

    val todayKey = remember { LocalDate.now().toString() }
    val mePrefs = remember { context.getSharedPreferences("noor_morning_evening_prefs", Context.MODE_PRIVATE) }
    var meCounts by remember(todayKey) {
        val savedDate = mePrefs.getString("date_iso", "")
        val initial = if (savedDate == todayKey) {
            mePrefs.all.mapNotNull { (k, v) ->
                if (k.startsWith("c:") && v is Int) k.removePrefix("c:") to v else null
            }.toMap()
        } else {
            mePrefs.edit().clear().putString("date_iso", todayKey).apply()
            emptyMap()
        }
        mutableStateOf(initial)
    }

    fun incrementMeItem(key: MorningEveningKey, itemId: String, target: Int) {
        val mapKey = "${key.id}:$itemId"
        val curr = meCounts[mapKey] ?: 0
        if (curr >= target) return
        val nextVal = curr + 1
        val nextMap = meCounts.toMutableMap().apply { put(mapKey, nextVal) }
        meCounts = nextMap
        mePrefs.edit().putString("date_iso", todayKey).putInt("c:$mapKey", nextVal).apply()
    }

    fun resetMeSection(key: MorningEveningKey) {
        val prefix = "${key.id}:"
        val nextMap = meCounts.filterKeys { !it.startsWith(prefix) }
        val editor = mePrefs.edit().putString("date_iso", todayKey)
        meCounts.keys.filter { it.startsWith(prefix) }.forEach { editor.remove("c:$it") }
        editor.apply()
        meCounts = nextMap
    }

    LaunchedEffect(requestKey, requestedSectionMode, requestedPostPrayer) {
        if (requestedSectionMode in listOf("post_prayer", "tasbih", "morning", "evening")) {
            sectionMode = requestedSectionMode!!
        }
        if (requestedPostPrayer != null) {
            activePostPrayer = requestedPostPrayer
            sectionMode = "post_prayer"
        }
    }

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

        // Mode Switcher: Daily Tasbih, Morning, Evening, Post-Prayer Adhkar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = sectionMode == "tasbih",
                    onClick = { sectionMode = "tasbih" },
                    label = { Text("الأذكار والتسبيح", maxLines = 1, softWrap = false) }
                )
                FilterChip(
                    selected = sectionMode == "morning",
                    onClick = { sectionMode = "morning" },
                    label = { Text("أذكار الصباح", maxLines = 1, softWrap = false) }
                )
                FilterChip(
                    selected = sectionMode == "evening",
                    onClick = { sectionMode = "evening" },
                    label = { Text("أذكار المساء", maxLines = 1, softWrap = false) }
                )
                FilterChip(
                    selected = sectionMode == "post_prayer",
                    onClick = { sectionMode = "post_prayer" },
                    label = { Text("أذكار بعد الصلاة", maxLines = 1, softWrap = false) }
                )
            }
        }

        if (sectionMode == "morning" || sectionMode == "evening") {
            val meKey = if (sectionMode == "morning") MorningEveningKey.MORNING else MorningEveningKey.EVENING
            val meItems = MorningEveningAdhkarCatalog.itemsFor(meKey)
            val completedCount = meItems.count { item ->
                (meCounts["${meKey.id}:${item.id}"] ?: 0) >= item.targetCount
            }
            val isThisAudioPlaying = audioState.isPlaying &&
                audioState.activeCategory == AudioCategory.DHIKR &&
                audioState.activeFileName == meKey.audioFileName

            item {
                MorningEveningAutoScheduleCard(
                    viewModel = viewModel,
                    settings = settings,
                    isMorningPlaying = audioState.isPlaying && audioState.activeFileName == MorningEveningAdhkarCatalog.MORNING_AUDIO_FILE,
                    isEveningPlaying = audioState.isPlaying && audioState.activeFileName == MorningEveningAdhkarCatalog.EVENING_AUDIO_FILE
                )
            }

            item {
                NoorSurfaceCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    contentPadding = 14.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = meKey.labelAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = meKey.subtitleAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "المنجز اليوم: $completedCount من ${meItems.size} ذكر",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isThisAudioPlaying) {
                                Button(
                                    onClick = { viewModel.stopAllAudio() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("إيقاف التسجيل", maxLines = 1, softWrap = false)
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.playMorningEveningAudio(meKey) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("استماع للتسجيل الكامل", maxLines = 1, softWrap = false)
                                }
                            }
                            OutlinedButton(
                                onClick = { resetMeSection(meKey) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تصفير", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }

            items(meItems, key = { "${meKey.id}:${it.id}" }) { item ->
                val count = meCounts["${meKey.id}:${item.id}"] ?: 0
                val done = count >= item.targetCount
                val progress = (count.toFloat() / item.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)

                NoorSurfaceCard(
                    borderColor = if (done) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.outline
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.titleAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (done) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = if (done) "تم ✓" else "$count / ${item.targetCount}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${item.text}\n— ${item.source}\nتطبيق نور يومك")
                                    }
                                    context.startActivity(Intent.createChooser(send, "مشاركة الذكر"))
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة")
                                }
                            }
                        }

                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = QuranicFontFamily
                        )
                        Text(
                            text = item.source,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        item.virtueAr?.let { note ->
                            Text(
                                text = note,
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
                                CircularProgressIndicator(
                                    progress = { progress },
                                    strokeWidth = 3.5.dp,
                                    modifier = Modifier.size(38.dp)
                                )
                                Text(
                                    text = "${(progress * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Text(
                                text = if (done) "أتممت الذكر بحمد الله"
                                else "المتبقي: ${item.targetCount - count} من ${item.targetCount}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }

                        Button(
                            enabled = !done,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                incrementMeItem(meKey, item.id, item.targetCount)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                if (done) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (done) "اكتمل ✓"
                                else if (item.targetCount == 1) "تم القراءة (✓)"
                                else "تسبيح ($count/${item.targetCount})",
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else if (sectionMode == "post_prayer") {
            val itemsForPrayer = PostPrayerAdhkarCatalog.itemsFor(activePostPrayer)
            val completedItemsCount = itemsForPrayer.count { item ->
                val key = PostPrayerAdhkarCatalog.progressKey(activePostPrayer, item.id)
                (missionsState.postPrayerCounts[key] ?: 0) >= item.targetFor(activePostPrayer)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PostPrayerKey.entries.forEach { pKey ->
                            val listForKey = PostPrayerAdhkarCatalog.itemsFor(pKey)
                            val doneForKey = listForKey.count { item ->
                                val k = PostPrayerAdhkarCatalog.progressKey(pKey, item.id)
                                (missionsState.postPrayerCounts[k] ?: 0) >= item.targetFor(pKey)
                            }
                            FilterChip(
                                selected = activePostPrayer == pKey,
                                onClick = { activePostPrayer = pKey },
                                label = { Text("${pKey.labelAr} ($doneForKey/${listForKey.size})") }
                            )
                        }
                    }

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
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "أذكار ${activePostPrayer.labelAr}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = activePostPrayer.badgeNoteAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "المنجز: $completedItemsCount من ${itemsForPrayer.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(onClick = { viewModel.resetPostPrayer(activePostPrayer) }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "إعادة", modifier = Modifier.size(16.dp))
                                Text("تصفير")
                            }
                        }
                    }
                }
            }

            items(itemsForPrayer, key = { "${activePostPrayer.id}:${it.id}" }) { item ->
                val progressKey = PostPrayerAdhkarCatalog.progressKey(activePostPrayer, item.id)
                val count = missionsState.postPrayerCounts[progressKey] ?: 0
                val target = item.targetFor(activePostPrayer)
                val done = count >= target
                val progress = (count.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
                val audioAvailability = item.audioFileName?.let {
                    viewModel.audioAvailability(AudioCategory.DHIKR, it)
                } ?: AudioAvailability.MISSING

                NoorSurfaceCard(
                    borderColor = if (done) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.outline
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.titleAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (done) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = if (done) "تم ✓" else "$count / $target",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = QuranicFontFamily
                        )
                        Text(
                            text = item.source,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        item.noteAr?.let { note ->
                            Text(
                                text = note,
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGold
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
                                    CircularProgressIndicator(
                                        progress = { progress },
                                        strokeWidth = 4.dp,
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (done) "أتممت الذكر بحمد الله ($count / $target)"
                                    else "المتبقي: ${target - count} من $target",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    enabled = !done,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.incrementPostPrayerDhikr(activePostPrayer, item)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        if (done) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (done) "اكتمل ✓" else "تسبيح ($count/$target)",
                                        maxLines = 1,
                                        softWrap = false,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (item.audioFileName != null && audioAvailability != AudioAvailability.MISSING) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.playAudio(AudioCategory.DHIKR, item.audioFileName, item.titleAr)
                                        },
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "صوت", modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("استماع", maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Interactive Tasbih Bead Rosary (33 & 99 wrap-to-zero + skin switcher)
            item {
                TasbihRosaryCard(
                    mode = missionsState.tasbihMode,
                    currentCount = missionsState.tasbihCount,
                    rounds33 = missionsState.tasbihRounds33,
                    rounds99 = missionsState.tasbihRounds99,
                    totalTaps = missionsState.tasbihTotalTaps,
                    activePhraseId = missionsState.tasbihPhraseId,
                    equippedSkinId = missionsState.equippedTasbihSkinId,
                    unlockedSkinIds = missionsState.unlockedTasbihSkinIds,
                    onTapBead = { viewModel.tapTasbih() },
                    onChangeMode = { viewModel.setTasbihMode(it) },
                    onChangePhrase = { viewModel.setTasbihPhrase(it) },
                    onResetCurrent = { viewModel.resetTasbih() },
                    onEquipSkin = { viewModel.equipTasbihSkin(it) },
                    onOpenSkinsStore = onOpenTasbihSkinsStore,
                    equippedTapSoundId = missionsState.equippedTapSoundId,
                    onToggleMuteTapSound = { viewModel.toggleMuteTapSound() },
                    onOpenTapSoundsStore = onOpenTapSoundsStore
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

            // Morning & Evening Adhkar Auto-Playback Schedule Card
            item {
                MorningEveningAutoScheduleCard(
                    viewModel = viewModel,
                    settings = settings,
                    isMorningPlaying = audioState.isPlaying && audioState.activeFileName == MorningEveningAdhkarCatalog.MORNING_AUDIO_FILE,
                    isEveningPlaying = audioState.isPlaying && audioState.activeFileName == MorningEveningAdhkarCatalog.EVENING_AUDIO_FILE
                )
            }

            // Auto Random Dhikr Reminder Settings (Interval + Active Hours / Sleep Window)
            item {
                var showStartHourMenu by remember { mutableStateOf(false) }
                var showEndHourMenu by remember { mutableStateOf(false) }
                val minuteSteps = listOf(0, 15, 30, 45)

                val nextTriggerText = remember(settings.nextDhikrTriggerEpochMs, settings.timeZoneId, settings.dhikrRemindersEnabled) {
                    if (!settings.dhikrRemindersEnabled || settings.nextDhikrTriggerEpochMs <= 0L) {
                        null
                    } else {
                        runCatching {
                            val zone = runCatching { ZoneId.of(settings.timeZoneId) }.getOrDefault(ZoneId.systemDefault())
                            val zdt = Instant.ofEpochMilli(settings.nextDhikrTriggerEpochMs).atZone(zone)
                            DhikrReminderSelector.formatTimeArabic12h(zdt.hour, zdt.minute)
                        }.getOrNull()
                    }
                }

                val activeStartLabel = DhikrReminderSelector.formatTimeArabic12h(
                    settings.dhikrActiveStartHour,
                    settings.dhikrActiveStartMinute
                )
                val activeEndLabel = DhikrReminderSelector.formatTimeArabic12h(
                    settings.dhikrActiveEndHour,
                    settings.dhikrActiveEndMinute
                )
                val crossesMidnight = !settings.dhikrActive24Hours &&
                    (settings.dhikrActiveStartHour * 60 + settings.dhikrActiveStartMinute) >
                    (settings.dhikrActiveEndHour * 60 + settings.dhikrActiveEndMinute)

                NoorSurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("تذكير الذكر العشوائي التلقائي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (nextTriggerText != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = "التذكير القادم: $nextTriggerText",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            Switch(
                                checked = settings.dhikrRemindersEnabled,
                                onCheckedChange = { enabled ->
                                    viewModel.updateDhikrReminderSettings(
                                        enabled = enabled,
                                        intervalMinutes = intervalSlider.roundToInt(),
                                        startHour = settings.dhikrActiveStartHour,
                                        endHour = settings.dhikrActiveEndHour,
                                        randomMode = settings.dhikrRandomMode,
                                        soundMode = settings.dhikrSoundMode,
                                        is24Hours = settings.dhikrActive24Hours,
                                        startMinute = settings.dhikrActiveStartMinute,
                                        endMinute = settings.dhikrActiveEndMinute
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
                                    soundMode = settings.dhikrSoundMode,
                                    is24Hours = settings.dhikrActive24Hours,
                                    startMinute = settings.dhikrActiveStartMinute,
                                    endMinute = settings.dhikrActiveEndMinute
                                )
                            },
                            valueRange = 1f..60f
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Active Hours / Sleep Window Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تفعيل الأذكار طوال اليوم (24 ساعة)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (settings.dhikrActive24Hours) {
                                        "يعمل دون توقف ليلاً ونهاراً"
                                    } else {
                                        "يعمل حالياً من $activeStartLabel إلى $activeEndLabel"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.dhikrActive24Hours,
                                onCheckedChange = { allDay ->
                                    viewModel.updateDhikrReminderSettings(
                                        enabled = settings.dhikrRemindersEnabled,
                                        intervalMinutes = intervalSlider.roundToInt(),
                                        startHour = settings.dhikrActiveStartHour,
                                        endHour = settings.dhikrActiveEndHour,
                                        randomMode = settings.dhikrRandomMode,
                                        soundMode = settings.dhikrSoundMode,
                                        is24Hours = allDay,
                                        startMinute = settings.dhikrActiveStartMinute,
                                        endMinute = settings.dhikrActiveEndMinute
                                    )
                                }
                            )
                        }

                        if (!settings.dhikrActive24Hours) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Start Time Picker
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("من الساعة", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    Box {
                                        OutlinedButton(
                                            onClick = { showStartHourMenu = true },
                                            modifier = Modifier.fillMaxWidth(),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                        ) {
                                            Text(activeStartLabel, maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold)
                                        }
                                        DropdownMenu(expanded = showStartHourMenu, onDismissRequest = { showStartHourMenu = false }) {
                                            (0..23).forEach { h ->
                                                DropdownMenuItem(
                                                    text = { Text(DhikrReminderSelector.formatTimeArabic12h(h, settings.dhikrActiveStartMinute)) },
                                                    onClick = {
                                                        showStartHourMenu = false
                                                        viewModel.updateDhikrReminderSettings(
                                                            enabled = settings.dhikrRemindersEnabled,
                                                            intervalMinutes = intervalSlider.roundToInt(),
                                                            startHour = h,
                                                            endHour = settings.dhikrActiveEndHour,
                                                            randomMode = settings.dhikrRandomMode,
                                                            soundMode = settings.dhikrSoundMode,
                                                            is24Hours = false,
                                                            startMinute = settings.dhikrActiveStartMinute,
                                                            endMinute = settings.dhikrActiveEndMinute
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        minuteSteps.forEach { m ->
                                            FilterChip(
                                                selected = settings.dhikrActiveStartMinute == m,
                                                onClick = {
                                                    viewModel.updateDhikrReminderSettings(
                                                        enabled = settings.dhikrRemindersEnabled,
                                                        intervalMinutes = intervalSlider.roundToInt(),
                                                        startHour = settings.dhikrActiveStartHour,
                                                        endHour = settings.dhikrActiveEndHour,
                                                        randomMode = settings.dhikrRandomMode,
                                                        soundMode = settings.dhikrSoundMode,
                                                        is24Hours = false,
                                                        startMinute = m,
                                                        endMinute = settings.dhikrActiveEndMinute
                                                    )
                                                },
                                                label = { Text(":%02d".format(m), style = MaterialTheme.typography.labelSmall) }
                                            )
                                        }
                                    }
                                }

                                // End Time Picker
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("إلى الساعة", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    Box {
                                        OutlinedButton(
                                            onClick = { showEndHourMenu = true },
                                            modifier = Modifier.fillMaxWidth(),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                        ) {
                                            Text(activeEndLabel, maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold)
                                        }
                                        DropdownMenu(expanded = showEndHourMenu, onDismissRequest = { showEndHourMenu = false }) {
                                            (0..23).forEach { h ->
                                                DropdownMenuItem(
                                                    text = { Text(DhikrReminderSelector.formatTimeArabic12h(h, settings.dhikrActiveEndMinute)) },
                                                    onClick = {
                                                        showEndHourMenu = false
                                                        viewModel.updateDhikrReminderSettings(
                                                            enabled = settings.dhikrRemindersEnabled,
                                                            intervalMinutes = intervalSlider.roundToInt(),
                                                            startHour = settings.dhikrActiveStartHour,
                                                            endHour = h,
                                                            randomMode = settings.dhikrRandomMode,
                                                            soundMode = settings.dhikrSoundMode,
                                                            is24Hours = false,
                                                            startMinute = settings.dhikrActiveStartMinute,
                                                            endMinute = settings.dhikrActiveEndMinute
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        minuteSteps.forEach { m ->
                                            FilterChip(
                                                selected = settings.dhikrActiveEndMinute == m,
                                                onClick = {
                                                    viewModel.updateDhikrReminderSettings(
                                                        enabled = settings.dhikrRemindersEnabled,
                                                        intervalMinutes = intervalSlider.roundToInt(),
                                                        startHour = settings.dhikrActiveStartHour,
                                                        endHour = settings.dhikrActiveEndHour,
                                                        randomMode = settings.dhikrRandomMode,
                                                        soundMode = settings.dhikrSoundMode,
                                                        is24Hours = false,
                                                        startMinute = settings.dhikrActiveStartMinute,
                                                        endMinute = m
                                                    )
                                                },
                                                label = { Text(":%02d".format(m), style = MaterialTheme.typography.labelSmall) }
                                            )
                                        }
                                    }
                                }
                            }

                            if (crossesMidnight) {
                                Text(
                                    text = "ملاحظة: الفترة المختارة تعبر منتصف الليل (من $activeStartLabel حتى $activeEndLabel اليوم التالي).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftGold
                                )
                            }
                        }

                        Text(
                            text = "يتوقف تذكير الأذكار تلقائياً قبل كل صلاة مفروضة بدقيقة ولمدة 5 دقائق ثم يستأنف بدقة دون تراكم.",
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

                        Text(
                            dhikr.text,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = QuranicFontFamily
                        )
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
                                    CircularProgressIndicator(
                                        progress = { progress },
                                        strokeWidth = 3.5.dp,
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Text(
                                        text = "${(progress * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Text(
                                    text = "العداد: ${dhikr.currentCount} / ${dhikr.customTarget}",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            OutlinedButton(
                                onClick = { viewModel.resetDhikrCounter(dhikr.id) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تصفير", maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.incrementDhikr(dhikr)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تسبيح (+1)", maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold)
                            }
                            if (availability != AudioAvailability.MISSING) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.playAudio(AudioCategory.DHIKR, dhikr.audioFileName, dhikr.text)
                                    },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "صوت", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("استماع", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MorningEveningAutoScheduleCard(
    viewModel: NoorViewModel,
    settings: com.nooryawmak.data.local.prefs.AppSettings,
    isMorningPlaying: Boolean,
    isEveningPlaying: Boolean
) {
    val minuteSteps = listOf(0, 15, 30, 45)
    var showMorningHourMenu by remember { mutableStateOf(false) }
    var showEveningHourMenu by remember { mutableStateOf(false) }

    val morningLabel = DhikrReminderSelector.formatTimeArabic12h(
        settings.morningAdhkarHour,
        settings.morningAdhkarMinute
    )
    val eveningLabel = DhikrReminderSelector.formatTimeArabic12h(
        settings.eveningAdhkarHour,
        settings.eveningAdhkarMinute
    )

    NoorSurfaceCard(
        borderColor = SoftGold.copy(alpha = 0.45f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "التشغيل التلقائي لأذكار الصباح والمساء",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "يشتغل التسجيل الصوتي الكامل تلقائياً يومياً (6:00 ص و 6:00 م افتراضياً)، ويمكنك تعطيله أو تعديل وقته.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Morning Row
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.LightMode, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                        Column {
                            Text("أذكار الصباح", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = if (settings.morningAdhkarEnabled) "تعمل الساعة $morningLabel" else "التشغيل التلقائي متوقف",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = settings.morningAdhkarEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.updateMorningAdhkarSchedule(
                                enabled = enabled,
                                hour = settings.morningAdhkarHour,
                                minute = settings.morningAdhkarMinute
                            )
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { showMorningHourMenu = true },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(morningLabel, maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(expanded = showMorningHourMenu, onDismissRequest = { showMorningHourMenu = false }) {
                            (0..23).forEach { h ->
                                DropdownMenuItem(
                                    text = { Text(DhikrReminderSelector.formatTimeArabic12h(h, settings.morningAdhkarMinute)) },
                                    onClick = {
                                        showMorningHourMenu = false
                                        viewModel.updateMorningAdhkarSchedule(
                                            enabled = settings.morningAdhkarEnabled,
                                            hour = h,
                                            minute = settings.morningAdhkarMinute
                                        )
                                    }
                                )
                            }
                        }
                    }
                    if (isMorningPlaying) {
                        Button(onClick = { viewModel.stopAllAudio() }) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إيقاف", maxLines = 1, softWrap = false)
                        }
                    } else {
                        OutlinedButton(onClick = { viewModel.playMorningEveningAudio(MorningEveningKey.MORNING) }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تشغيل الآن", maxLines = 1, softWrap = false)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    minuteSteps.forEach { m ->
                        FilterChip(
                            selected = settings.morningAdhkarMinute == m,
                            onClick = {
                                viewModel.updateMorningAdhkarSchedule(
                                    enabled = settings.morningAdhkarEnabled,
                                    hour = settings.morningAdhkarHour,
                                    minute = m
                                )
                            },
                            label = { Text(":%02d".format(m), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Evening Row
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Column {
                            Text("أذكار المساء", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = if (settings.eveningAdhkarEnabled) "تعمل الساعة $eveningLabel" else "التشغيل التلقائي متوقف",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = settings.eveningAdhkarEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.updateEveningAdhkarSchedule(
                                enabled = enabled,
                                hour = settings.eveningAdhkarHour,
                                minute = settings.eveningAdhkarMinute
                            )
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { showEveningHourMenu = true },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(eveningLabel, maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(expanded = showEveningHourMenu, onDismissRequest = { showEveningHourMenu = false }) {
                            (0..23).forEach { h ->
                                DropdownMenuItem(
                                    text = { Text(DhikrReminderSelector.formatTimeArabic12h(h, settings.eveningAdhkarMinute)) },
                                    onClick = {
                                        showEveningHourMenu = false
                                        viewModel.updateEveningAdhkarSchedule(
                                            enabled = settings.eveningAdhkarEnabled,
                                            hour = h,
                                            minute = settings.eveningAdhkarMinute
                                        )
                                    }
                                )
                            }
                        }
                    }
                    if (isEveningPlaying) {
                        Button(onClick = { viewModel.stopAllAudio() }) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إيقاف", maxLines = 1, softWrap = false)
                        }
                    } else {
                        OutlinedButton(onClick = { viewModel.playMorningEveningAudio(MorningEveningKey.EVENING) }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تشغيل الآن", maxLines = 1, softWrap = false)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    minuteSteps.forEach { m ->
                        FilterChip(
                            selected = settings.eveningAdhkarMinute == m,
                            onClick = {
                                viewModel.updateEveningAdhkarSchedule(
                                    enabled = settings.eveningAdhkarEnabled,
                                    hour = settings.eveningAdhkarHour,
                                    minute = m
                                )
                            },
                            label = { Text(":%02d".format(m), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }
    }
}
