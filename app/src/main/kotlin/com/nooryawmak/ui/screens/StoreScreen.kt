package com.nooryawmak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.local.prefs.NoorMissionsCatalog
import com.nooryawmak.data.local.prefs.NoorSkinsCatalog
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.components.PageSkinPreviewBox
import com.nooryawmak.ui.components.TasbihSkinPreviewCanvas
import com.nooryawmak.ui.theme.EmeraldDeep
import com.nooryawmak.ui.theme.EmeraldMedium
import com.nooryawmak.ui.theme.IvoryCanvas
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.SoftGold
import com.nooryawmak.ui.theme.SoftGoldLight
import java.text.NumberFormat
import java.util.Locale

private fun formatStorePoints(value: Int): String = NumberFormat.getNumberInstance(Locale.US).format(value)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(
    viewModel: NoorViewModel,
    requestedSection: String = "tasbih_skins",
    requestKey: Int = 0,
    onBack: () -> Unit
) {
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var activeSection by remember { mutableStateOf(requestedSection) }

    LaunchedEffect(requestKey, requestedSection) {
        if (requestedSection in listOf("tasbih_skins", "page_skins", "tap_sounds", "audio_store")) {
            activeSection = requestedSection
        }
    }

    val ownedTasbihCount = NoorSkinsCatalog.tasbihSkins.count {
        it.costPoints == 0 || missionsState.unlockedTasbihSkinIds.contains(it.id)
    }
    val ownedPageCount = NoorSkinsCatalog.pageCoverSkins.count {
        it.costPoints == 0 || missionsState.unlockedPageSkinIds.contains(it.id)
    }
    val ownedTapSoundsCount = NoorSkinsCatalog.tapSoundProfiles.count {
        it.costPoints == 0 || missionsState.unlockedTapSoundIds.contains(it.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = SoftGold
                        )
                        Text("متجر نور يومك")
                    }
                },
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
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Points & Inventory Summary Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMedium)))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "رصيد النقاط المتاح للشراء",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftGoldLight
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Stars, contentDescription = null, tint = SoftGold)
                                    Text(
                                        text = "${formatStorePoints(missionsState.pointsBalance)} نقطة",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = IvoryCanvas,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = IvoryCanvas.copy(alpha = 0.14f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${ownedTasbihCount + ownedPageCount + ownedTapSoundsCount} / ${NoorSkinsCatalog.tasbihSkins.size + NoorSkinsCatalog.pageCoverSkins.size + NoorSkinsCatalog.tapSoundProfiles.size}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SoftGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "المقتنيات",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IvoryCanvas.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "استبدل نقاطك بأسكنات السبحة الكريمة وأغلفة المصحف المزخرفة وأصوات التسبيح الهادئة.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryCanvas.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // 4 Standalone Store Category Chips (scrollable so labels never truncate)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeSection == "tasbih_skins",
                        onClick = { activeSection = "tasbih_skins" },
                        leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("السبح (${NoorSkinsCatalog.tasbihSkins.size})", maxLines = 1) }
                    )
                    FilterChip(
                        selected = activeSection == "page_skins",
                        onClick = { activeSection = "page_skins" },
                        leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("الأغلفة (${NoorSkinsCatalog.pageCoverSkins.size})", maxLines = 1) }
                    )
                    FilterChip(
                        selected = activeSection == "tap_sounds",
                        onClick = { activeSection = "tap_sounds" },
                        leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("أصوات التسبيح (${NoorSkinsCatalog.tapSoundProfiles.size})", maxLines = 1) }
                    )
                    FilterChip(
                        selected = activeSection == "audio_store",
                        onClick = { activeSection = "audio_store" },
                        leadingIcon = { Icon(Icons.Rounded.Headphones, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("التلاوات والأدعية", maxLines = 1) }
                    )
                }
            }

            if (activeSection == "tasbih_skins") {
                item {
                    NoorSurfaceCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        contentPadding = 14.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "متجر أسكنات السبحة (${ownedTasbihCount}/${NoorSkinsCatalog.tasbihSkins.size} مملوك)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "١٢ تصميماً مصقولاً من الأحجار الكريمة والأخشاب الطبيعية بفواصل ذهبية وفضية.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(NoorSkinsCatalog.tasbihSkins, key = { it.id }) { skin ->
                    val owned = skin.costPoints == 0 || missionsState.unlockedTasbihSkinIds.contains(skin.id)
                    val equipped = missionsState.equippedTasbihSkinId == skin.id
                    val canAfford = missionsState.pointsBalance >= skin.costPoints

                    NoorSurfaceCard(
                        borderColor = if (equipped) MaterialTheme.colorScheme.primary
                        else if (owned) SoftGold.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outline
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TasbihSkinPreviewCanvas(
                                skin = skin,
                                modifier = Modifier.size(84.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = skin.materialAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (equipped) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = when {
                                                equipped -> "مُفعّل ✓"
                                                owned -> "مملوك"
                                                else -> "${formatStorePoints(skin.costPoints)} نقطة"
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(skin.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = skin.descriptionAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (equipped) {
                                    OutlinedButton(
                                        enabled = false,
                                        onClick = {},
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("السبحة مفعّلة حالياً")
                                    }
                                } else if (owned) {
                                    Button(
                                        onClick = { viewModel.equipTasbihSkin(skin.id) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("تفعيل هذا المظهر")
                                    }
                                } else {
                                    Button(
                                        enabled = canAfford,
                                        onClick = { viewModel.unlockTasbihSkin(skin) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldDeep,
                                            contentColor = IvoryCanvas
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            if (canAfford) "شراء مقابل ${formatStorePoints(skin.costPoints)} نقطة"
                                            else "ينقصك ${formatStorePoints(skin.costPoints - missionsState.pointsBalance)} نقطة"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (activeSection == "page_skins") {
                item {
                    NoorSurfaceCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        contentPadding = 14.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "متجر أغلفة الصفحات والمصحف (${ownedPageCount}/${NoorSkinsCatalog.pageCoverSkins.size} مملوك)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "١٢ غلافاً زخرفياً بنقوش إسلامية أصيلة تحيط بصفحات التطبيق والمصحف الشريف.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(NoorSkinsCatalog.pageCoverSkins, key = { it.id }) { skin ->
                    val owned = skin.costPoints == 0 || missionsState.unlockedPageSkinIds.contains(skin.id)
                    val equipped = missionsState.equippedPageSkinId == skin.id
                    val canAfford = missionsState.pointsBalance >= skin.costPoints

                    NoorSurfaceCard(
                        borderColor = if (equipped) MaterialTheme.colorScheme.primary
                        else if (owned) SoftGold.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outline
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PageSkinPreviewBox(
                                skin = skin,
                                isDarkTheme = settings.isDarkTheme,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(skin.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(skin.editionAr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (equipped) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = when {
                                            equipped -> "مُفعّل ✓"
                                            owned -> "مملوك"
                                            else -> "${formatStorePoints(skin.costPoints)} نقطة"
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = skin.descriptionAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (equipped) {
                                OutlinedButton(
                                    enabled = false,
                                    onClick = {},
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("الغلاف مفعّل حالياً")
                                }
                            } else if (owned) {
                                Button(
                                    onClick = { viewModel.equipPageSkin(skin.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("تفعيل الغلاف")
                                }
                            } else {
                                Button(
                                    enabled = canAfford,
                                    onClick = { viewModel.unlockPageSkin(skin) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldDeep,
                                        contentColor = IvoryCanvas
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (canAfford) "شراء مقابل ${formatStorePoints(skin.costPoints)} نقطة"
                                        else "ينقصك ${formatStorePoints(skin.costPoints - missionsState.pointsBalance)} نقطة"
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (activeSection == "tap_sounds") {
                item {
                    NoorSurfaceCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        contentPadding = 14.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "متجر أصوات التسبيح والاستغفار ($ownedTapSoundsCount/${NoorSkinsCatalog.tapSoundProfiles.size} مملوك)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "أصوات خفيفة وهادئة غير مزعجة ترافق كل تسبيحة واستغفار، مع خيار كتم الصوت تماماً مجاناً.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(NoorSkinsCatalog.tapSoundProfiles, key = { it.id }) { sound ->
                    val owned = sound.costPoints == 0 || missionsState.unlockedTapSoundIds.contains(sound.id)
                    val equipped = missionsState.equippedTapSoundId == sound.id
                    val canAfford = missionsState.pointsBalance >= sound.costPoints

                    NoorSurfaceCard(
                        borderColor = if (equipped) MaterialTheme.colorScheme.primary
                        else if (owned) SoftGold.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outline
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (sound.id == "tap_silent") Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                        contentDescription = null,
                                        tint = if (equipped) MaterialTheme.colorScheme.primary else SoftGold
                                    )
                                    Column {
                                        Text(sound.characterAr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        Text(sound.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (equipped) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = when {
                                            equipped -> "مُفعّل ✓"
                                            sound.costPoints == 0 -> "مجاني"
                                            owned -> "مملوك"
                                            else -> "${formatStorePoints(sound.costPoints)} نقطة"
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = sound.descriptionAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (sound.id != "tap_silent") {
                                    OutlinedButton(
                                        onClick = { viewModel.previewTapSound(sound.id) }
                                    ) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("معاينة")
                                    }
                                }
                                if (equipped) {
                                    OutlinedButton(
                                        enabled = false,
                                        onClick = {},
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("مُفعّل حالياً")
                                    }
                                } else if (owned) {
                                    Button(
                                        onClick = { viewModel.equipTapSound(sound.id) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("تفعيل الصوت")
                                    }
                                } else {
                                    Button(
                                        enabled = canAfford,
                                        onClick = { viewModel.unlockTapSound(sound) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldDeep,
                                            contentColor = IvoryCanvas
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            if (canAfford) "شراء مقابل ${formatStorePoints(sound.costPoints)} نقطة"
                                            else "ينقصك ${formatStorePoints(sound.costPoints - missionsState.pointsBalance)} نقطة"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                items(NoorMissionsCatalog.audioStoreItems, key = { it.id }) { item ->
                    val isUnlocked = missionsState.unlockedAudioIds.contains(item.id)
                    val canAfford = missionsState.pointsBalance >= item.costPoints
                    val isPlayingThis = audioState.isPlaying &&
                        audioState.activeCategory == item.audioCategory &&
                        audioState.activeFileName == item.audioFileName

                    NoorSurfaceCard(
                        borderColor = if (isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outline
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.categoryLabelAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isUnlocked) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = when {
                                            !item.isBundled -> "قريباً"
                                            isUnlocked -> "مفتوح ✓"
                                            else -> "${item.costPoints} نقطة"
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(item.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = item.descriptionAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (!item.isBundled) {
                                Text(
                                    text = "قريباً — غير متوفر حالياً",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftGold
                                )
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            if (isPlayingThis) {
                                                viewModel.audioEngine.stop()
                                            } else {
                                                viewModel.playAudio(item.audioCategory, item.audioFileName, item.titleAr)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(if (isPlayingThis) "إيقاف" else if (isUnlocked) "تشغيل" else "معاينة")
                                    }

                                    if (!isUnlocked) {
                                        Button(
                                            enabled = canAfford,
                                            onClick = { viewModel.unlockStoreItem(item) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EmeraldDeep,
                                                contentColor = IvoryCanvas
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                if (canAfford) "فتح مقابل ${item.costPoints} نقطة"
                                                else "ينقصك ${item.costPoints - missionsState.pointsBalance} نقطة"
                                            )
                                        }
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
}
