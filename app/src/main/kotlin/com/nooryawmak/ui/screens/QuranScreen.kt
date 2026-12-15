package com.nooryawmak.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.QuranSurahDto
import com.nooryawmak.data.seed.IslamicContentSeed
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.QuranicFontFamily
import com.nooryawmak.ui.theme.SoftGold

@Composable
fun QuranScreen(
    viewModel: NoorViewModel,
    requestedSurahNumber: Int? = null,
    requestKey: Int = 0
) {
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val bookmarks by viewModel.quranBookmarks.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedSurah by remember { mutableStateOf<QuranSurahDto?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTopicId by remember { mutableStateOf<String?>(null) }

    fun openSurah(surah: QuranSurahDto, ayahNumber: Int = 1) {
        selectedSurah = surah
        viewModel.updateLastReadQuran(surah.number, ayahNumber)
    }

    LaunchedEffect(requestKey, requestedSurahNumber, surahs) {
        if (requestKey > 0 && requestedSurahNumber != null && surahs.isNotEmpty()) {
            surahs.firstOrNull { it.number == requestedSurahNumber }?.let { surah ->
                openSurah(surah, 1)
            }
        }
    }

    selectedSurah?.let { surah ->
        val surahAudioFile = "surah_%03d.mp3".format(surah.number)
        val availability = viewModel.audioAvailability(AudioCategory.QURAN, surahAudioFile)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            NoorSurfaceCard(contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { selectedSurah = null }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                        }
                        Column {
                            Text(surah.name, style = MaterialTheme.typography.titleLarge)
                            Text("${surah.revelationType} · ${surah.ayahCount} آية", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (availability != AudioAvailability.MISSING) {
                        OutlinedButton(onClick = { viewModel.playAudio(AudioCategory.QURAN, surahAudioFile, surah.name) }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("تلاوة")
                        }
                    }
                }
            }

            if (surah.number != 1 && surah.number != 9) {
                Text(
                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = QuranicFontFamily,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(surah.ayahs, key = { it.g }) { ayah ->
                    val isBookmarked = bookmarks.any { it.id == "${surah.number}:${ayah.n}" }
                    NoorSurfaceCard(contentPadding = 14.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${ayah.t} ﴿${ayah.n}﴾",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = QuranicFontFamily
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("الجزء ${ayah.j} · الصفحة ${ayah.p}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row {
                                    IconButton(onClick = {
                                        viewModel.toggleQuranBookmark(surah, ayah.n, ayah.t)
                                        viewModel.updateLastReadQuran(surah.number, ayah.n)
                                    }) {
                                        Icon(
                                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "علامة مرجعية",
                                            tint = if (isBookmarked) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${ayah.t}\n[${surah.name} : ${ayah.n}]")
                                        }
                                        context.startActivity(Intent.createChooser(send, "مشاركة الآية"))
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة")
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
        return
    }

    val lastReadSurahObj = surahs.firstOrNull { it.number == settings.lastReadSurah }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Text("القرآن الكريم", style = MaterialTheme.typography.headlineMedium)

        lastReadSurahObj?.let { lrSurah ->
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
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "تابع القراءة",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${lrSurah.name} · الآية ${settings.lastReadAyah}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(onClick = { openSurah(lrSurah, settings.lastReadAyah) }) {
                        Text("استئناف")
                    }
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("ابحث باسم السورة أو نص الآية") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTopicId == null,
                onClick = { selectedTopicId = null },
                label = { Text("جميع السور (114)") }
            )
            IslamicContentSeed.quranTopics.forEach { topic ->
                FilterChip(
                    selected = selectedTopicId == topic.id,
                    onClick = { selectedTopicId = topic.id },
                    label = { Text(topic.titleAr) }
                )
            }
        }

        val activeTopic = IslamicContentSeed.quranTopics.firstOrNull { it.id == selectedTopicId }
        if (activeTopic != null) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(activeTopic.refs) { (surahNum, ayahNum) ->
                    val surah = surahs.firstOrNull { it.number == surahNum }
                    val ayah = surah?.ayahs?.firstOrNull { it.n == ayahNum }
                    if (surah != null && ayah != null) {
                        NoorSurfaceCard(
                            modifier = Modifier.clickable { openSurah(surah, ayah.n) },
                            contentPadding = 14.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${surah.name} · الآية ${ayah.n}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(ayah.t, style = MaterialTheme.typography.titleMedium, fontFamily = QuranicFontFamily)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        } else {
            val filteredSurahs = remember(surahs, searchQuery) {
                if (searchQuery.isBlank()) surahs
                else surahs.filter { s ->
                    s.name.contains(searchQuery) ||
                        s.englishName.contains(searchQuery, ignoreCase = true) ||
                        s.ayahs.any { a -> a.t.contains(searchQuery) }
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    NoorSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openSurah(surah, 1) },
                        contentPadding = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${surah.number}. ${surah.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${surah.revelationType} · ${surah.ayahCount} آية", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(surah.englishName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
