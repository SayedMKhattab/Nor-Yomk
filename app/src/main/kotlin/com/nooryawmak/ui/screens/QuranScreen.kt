package com.nooryawmak.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.data.local.prefs.NoorSkinsCatalog
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.QuranAyahDto
import com.nooryawmak.data.model.QuranSurahDto
import com.nooryawmak.data.seed.IslamicContentSeed
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.QuranicFontFamily
import com.nooryawmak.ui.theme.SoftGold

private fun toArabicDigits(num: Int): String {
    val map = "٠١٢٣٤٥٦٧٨٩"
    return num.toString().map { ch ->
        if (ch in '0'..'9') map[ch - '0'] else ch
    }.joinToString("")
}

private data class MushafPageGroup(
    val pageNumber: Int,
    val juzNumber: Int,
    val ayahs: List<QuranAyahDto>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    viewModel: NoorViewModel,
    onOpenPageSkins: () -> Unit = {},
    requestedSurahNumber: Int? = null,
    requestKey: Int = 0
) {
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val tafsirs by viewModel.tafsirs.collectAsStateWithLifecycle()
    val bookmarks by viewModel.quranBookmarks.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val activePageSkin = NoorSkinsCatalog.getPageCoverSkin(missionsState.equippedPageSkinId)
    val context = LocalContext.current

    var selectedSurah by remember { mutableStateOf<QuranSurahDto?>(null) }
    var activePageIndex by remember { mutableIntStateOf(0) }
    var viewAllPagesMode by remember { mutableStateOf(false) }
    var mushafSepia by remember { mutableStateOf(true) }
    var selectedAyahForTafsir by remember { mutableStateOf<QuranAyahDto?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTopicId by remember { mutableStateOf<String?>(null) }

    fun openSurah(surah: QuranSurahDto, ayahNumber: Int = 1) {
        selectedSurah = surah
        selectedAyahForTafsir = null
        val targetAyah = surah.ayahs.firstOrNull { it.n == ayahNumber } ?: surah.ayahs.firstOrNull()
        if (targetAyah != null) {
            val pageNumbers = surah.ayahs.map { it.p }.distinct()
            val idx = pageNumbers.indexOf(targetAyah.p)
            activePageIndex = if (idx >= 0) idx else 0
        } else {
            activePageIndex = 0
        }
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

        val mushafPages = remember(surah) {
            val groups = mutableListOf<MushafPageGroup>()
            val bucket = mutableListOf<QuranAyahDto>()
            var currentPage = -1
            var currentJuz = 1
            for (ayah in surah.ayahs) {
                if (ayah.p != currentPage && bucket.isNotEmpty()) {
                    groups.add(MushafPageGroup(currentPage, currentJuz, bucket.toList()))
                    bucket.clear()
                }
                currentPage = ayah.p
                currentJuz = ayah.j
                bucket.add(ayah)
            }
            if (bucket.isNotEmpty()) {
                groups.add(MushafPageGroup(currentPage, currentJuz, bucket.toList()))
            }
            groups.toList()
        }

        val safePageIndex = activePageIndex.coerceIn(0, (mushafPages.size - 1).coerceAtLeast(0))
        val visiblePages = if (viewAllPagesMode) {
            mushafPages
        } else {
            listOfNotNull(mushafPages.getOrNull(safePageIndex))
        }

        val handleSelectAyah: (QuranAyahDto) -> Unit = { ayah ->
            selectedAyahForTafsir = ayah
            viewModel.updateLastReadQuran(surah.number, ayah.n)
            val pIdx = mushafPages.indexOfFirst { it.pageNumber == ayah.p }
            if (pIdx >= 0) activePageIndex = pIdx
        }

        // Authentic Tafsir Bottom Sheet when any Ayah is tapped
        selectedAyahForTafsir?.let { activeAyah ->
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            val tafsirText = tafsirs.getOrNull(activeAyah.g - 1).orEmpty()
            val ayahIndex = surah.ayahs.indexOfFirst { it.g == activeAyah.g }
            val prevAyah = if (ayahIndex > 0) surah.ayahs[ayahIndex - 1] else null
            val nextAyah = if (ayahIndex in 0 until surah.ayahs.lastIndex) surah.ayahs[ayahIndex + 1] else null
            val isBookmarked = bookmarks.any { it.id == "${surah.number}:${activeAyah.n}" }

            ModalBottomSheet(
                onDismissRequest = { selectedAyahForTafsir = null },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "التفسير الميسر — مجمع الملك فهد لطباعة المصحف الشريف",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Text(
                        text = "${surah.name} · الآية ${toArabicDigits(activeAyah.n)} (صفحة ${toArabicDigits(activeAyah.p)})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${activeAyah.t} ﴿${toArabicDigits(activeAyah.n)}﴾",
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = QuranicFontFamily
                        )
                    }

                    Text(
                        text = "التفسير المعتمد:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = tafsirText.ifBlank { "جاري تحميل التفسير الميسر..." },
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            enabled = prevAyah != null,
                            onClick = { prevAyah?.let(handleSelectAyah) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("الآية السابقة")
                        }
                        OutlinedButton(
                            enabled = nextAyah != null,
                            onClick = { nextAyah?.let(handleSelectAyah) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("الآية التالية")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.toggleQuranBookmark(surah, activeAyah.n, activeAyah.t) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = if (isBookmarked) SoftGold else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(if (isBookmarked) "محفوظة" else "حفظ علامة")
                        }

                        Button(
                            onClick = {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "${activeAyah.t} ﴿${activeAyah.n}﴾\n[${surah.name} : ${activeAyah.n}]\n\nالتفسير الميسر:\n$tafsirText"
                                    )
                                }
                                context.startActivity(Intent.createChooser(send, "مشاركة الآية والتفسير"))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("مشاركة بالتفسير")
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            NoorSurfaceCard(contentPadding = 12.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                selectedSurah = null
                                selectedAyahForTafsir = null
                            }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                            }
                            Column {
                                Text(surah.name, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "${surah.revelationType} · ${surah.ayahCount} آية · ${mushafPages.size} صفحة",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                        if (availability != AudioAvailability.MISSING) {
                            OutlinedButton(onClick = {
                                viewModel.playAudio(AudioCategory.QURAN, surahAudioFile, surah.name)
                            }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("تلاوة")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !viewAllPagesMode,
                            onClick = { viewAllPagesMode = false },
                            label = { Text("صفحة المصحف") }
                        )
                        FilterChip(
                            selected = viewAllPagesMode,
                            onClick = { viewAllPagesMode = true },
                            label = { Text("عرض كل الصفحات") }
                        )
                        FilterChip(
                            selected = mushafSepia,
                            onClick = { mushafSepia = !mushafSepia },
                            label = { Text(if (mushafSepia) "ورق المصحف" else "خلفية قياسية") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = onOpenPageSkins,
                            label = { Text("أغلفة الصفحات") }
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "اضغط على أي آية داخل الصفحة لعرض التفسير الميسر المعتمد وحفظها.",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            if (mushafPages.size > 1 && !viewAllPagesMode) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    mushafPages.forEachIndexed { idx, pg ->
                        FilterChip(
                            selected = idx == safePageIndex,
                            onClick = {
                                activePageIndex = idx
                                selectedAyahForTafsir = null
                            },
                            label = { Text("صفحة ${pg.pageNumber}") }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(visiblePages, key = { it.pageNumber }) { pageGroup ->
                    val startsAtBeginning = pageGroup.ayahs.firstOrNull()?.n == 1
                    val pageBg = if (mushafSepia) {
                        if (settings.isDarkTheme) activePageSkin.mushafPaperDark else activePageSkin.mushafPaperLight
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                    val pageTextColor = if (mushafSepia) {
                        if (settings.isDarkTheme) Color(0xFFF2E6CC) else Color(0xFF1F170B)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                    val accentGold = if (settings.isDarkTheme) activePageSkin.accentDark else activePageSkin.accentLight
                    val pageBorder = if (settings.isDarkTheme) activePageSkin.borderDark else activePageSkin.borderLight
                    val highlightBg = if (settings.isDarkTheme) {
                        Color(0xFFC9A23F).copy(alpha = 0.28f)
                    } else {
                        Color(0xFFE2BE62).copy(alpha = 0.38f)
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = pageBg,
                        border = BorderStroke(1.6.dp, pageBorder.copy(alpha = 0.7f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الجزء ${toArabicDigits(pageGroup.juzNumber)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentGold
                                )
                                Text(
                                    text = surah.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = QuranicFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = accentGold
                                )
                                Text(
                                    text = "صفحة ${toArabicDigits(pageGroup.pageNumber)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentGold
                                )
                            }

                            HorizontalDivider(color = SoftGold.copy(alpha = 0.3f))

                            if (startsAtBeginning && surah.number != 1 && surah.number != 9) {
                                Text(
                                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontFamily = QuranicFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            val annotatedPage = remember(
                                pageGroup,
                                selectedAyahForTafsir,
                                bookmarks,
                                pageTextColor,
                                accentGold,
                                highlightBg
                            ) {
                                buildAnnotatedString {
                                    pageGroup.ayahs.forEachIndexed { i, ayah ->
                                        val isSelected = selectedAyahForTafsir?.g == ayah.g
                                        val isBookmarked = bookmarks.any { it.id == "${surah.number}:${ayah.n}" }
                                        val spanBg = when {
                                            isSelected -> highlightBg
                                            isBookmarked -> accentGold.copy(alpha = 0.14f)
                                            else -> Color.Transparent
                                        }
                                        val link = LinkAnnotation.Clickable(
                                            tag = "ayah_${ayah.g}",
                                            styles = TextLinkStyles(
                                                style = SpanStyle(
                                                    color = pageTextColor,
                                                    background = spanBg
                                                )
                                            ),
                                            linkInteractionListener = { handleSelectAyah(ayah) }
                                        )
                                        withLink(link) {
                                            append(ayah.t)
                                            append(" ")
                                            withStyle(
                                                SpanStyle(
                                                    color = accentGold,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            ) {
                                                append("﴿${toArabicDigits(ayah.n)}﴾")
                                            }
                                        }
                                        if (i < pageGroup.ayahs.lastIndex) {
                                            append(" ")
                                        }
                                    }
                                }
                            }

                            Text(
                                text = annotatedPage,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = QuranicFontFamily,
                                    fontSize = (22 * settings.arabicFontScale).sp,
                                    lineHeight = (40 * settings.arabicFontScale).sp,
                                    textAlign = TextAlign.Justify,
                                    color = pageTextColor
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            HorizontalDivider(color = SoftGold.copy(alpha = 0.3f))
                            Text(
                                text = "— ${toArabicDigits(pageGroup.pageNumber)} —",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = accentGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            if (mushafPages.size > 1 && !viewAllPagesMode) {
                NoorSurfaceCard(contentPadding = 10.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            enabled = safePageIndex > 0,
                            onClick = {
                                activePageIndex = (safePageIndex - 1).coerceAtLeast(0)
                                selectedAyahForTafsir = null
                            }
                        ) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("السابقة")
                        }
                        Text(
                            text = "صفحة ${mushafPages[safePageIndex].pageNumber} (${safePageIndex + 1}/${mushafPages.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            enabled = safePageIndex < mushafPages.lastIndex,
                            onClick = {
                                activePageIndex = (safePageIndex + 1).coerceAtMost(mushafPages.lastIndex)
                                selectedAyahForTafsir = null
                            }
                        ) {
                            Text("التالية")
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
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
            onValueChange = {
                if (viewModel.checkSecretSearchCode(it)) {
                    searchQuery = ""
                } else {
                    searchQuery = it
                }
            },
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
