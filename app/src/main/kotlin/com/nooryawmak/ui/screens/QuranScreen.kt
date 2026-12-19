package com.nooryawmak.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nooryawmak.NoorTab
import com.nooryawmak.data.ArabicSearchUtil
import com.nooryawmak.data.local.prefs.NoorSkinsCatalog
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.model.QuranAyahDto
import com.nooryawmak.data.model.QuranSurahDto
import com.nooryawmak.data.seed.IslamicContentSeed
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.components.MushafOrnamentOverlay
import com.nooryawmak.ui.theme.NoorSurfaceCard
import com.nooryawmak.ui.theme.QuranicFontFamily
import com.nooryawmak.ui.theme.SoftGold
import com.nooryawmak.ui.theme.SoftGoldBright
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun toArabicDigits(num: Int): String {
    val map = "٠١٢٣٤٥٦٧٨٩"
    return num.toString().map { ch ->
        if (ch in '0'..'9') map[ch - '0'] else ch
    }.joinToString("")
}

private data class GlobalMushafSlide(
    val surah: QuranSurahDto,
    val pageNumber: Int,
    val juzNumber: Int,
    val ayahs: List<QuranAyahDto>,
    val pageInSurah: Int,
    val totalPagesInSurah: Int,
    val startsSurah: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    viewModel: NoorViewModel,
    onOpenPageSkins: () -> Unit = {},
    onOpenStore: () -> Unit = {},
    onSelectAppTab: (NoorTab) -> Unit = {},
    onReadingModeChanged: (Boolean) -> Unit = {},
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
    val coroutineScope = rememberCoroutineScope()

    val allMushafSlides = remember(surahs) {
        val slides = mutableListOf<GlobalMushafSlide>()
        surahs.forEach { surah ->
            val rawGroups = mutableListOf<Triple<Int, Int, List<QuranAyahDto>>>()
            val bucket = mutableListOf<QuranAyahDto>()
            var currentPage = -1
            var currentJuz = 1
            for (ayah in surah.ayahs) {
                if (ayah.p != currentPage && bucket.isNotEmpty()) {
                    rawGroups.add(Triple(currentPage, currentJuz, bucket.toList()))
                    bucket.clear()
                }
                currentPage = ayah.p
                currentJuz = ayah.j
                bucket.add(ayah)
            }
            if (bucket.isNotEmpty()) {
                rawGroups.add(Triple(currentPage, currentJuz, bucket.toList()))
            }
            rawGroups.forEachIndexed { idx, (pgNum, juzNum, ayahs) ->
                slides.add(
                    GlobalMushafSlide(
                        surah = surah,
                        pageNumber = pgNum,
                        juzNumber = juzNum,
                        ayahs = ayahs,
                        pageInSurah = idx + 1,
                        totalPagesInSurah = rawGroups.size,
                        startsSurah = idx == 0
                    )
                )
            }
        }
        slides.toList()
    }

    var isReadingMode by rememberSaveable { mutableStateOf(false) }
    var targetSlideIndex by rememberSaveable { mutableIntStateOf(0) }
    var jumpTrigger by remember { mutableIntStateOf(0) }
    var mushafSepia by rememberSaveable { mutableStateOf(true) }
    var selectedAyahForTafsir by remember { mutableStateOf<Pair<QuranSurahDto, QuranAyahDto>?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedTopicId by rememberSaveable { mutableStateOf<String?>(null) }

    var topBarVisible by remember { mutableStateOf(false) }
    var topBarTick by remember { mutableIntStateOf(0) }
    var bottomBarVisible by remember { mutableStateOf(false) }
    var bottomBarTick by remember { mutableIntStateOf(0) }
    var lastHandledRequestKey by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = isReadingMode || selectedAyahForTafsir != null || selectedTopicId != null) {
        when {
            selectedAyahForTafsir != null -> selectedAyahForTafsir = null
            isReadingMode -> isReadingMode = false
            selectedTopicId != null -> selectedTopicId = null
        }
    }

    LaunchedEffect(isReadingMode) {
        onReadingModeChanged(isReadingMode)
    }

    LaunchedEffect(topBarVisible, topBarTick) {
        if (topBarVisible) {
            delay(2000L)
            topBarVisible = false
        }
    }

    LaunchedEffect(bottomBarVisible, bottomBarTick) {
        if (bottomBarVisible) {
            delay(2000L)
            bottomBarVisible = false
        }
    }

    fun revealTopBar() {
        topBarVisible = true
        topBarTick += 1
    }

    fun revealBottomBar() {
        bottomBarVisible = true
        bottomBarTick += 1
    }

    fun openSurah(surah: QuranSurahDto, ayahNumber: Int = 1) {
        val slideIdx = allMushafSlides.indexOfFirst {
            it.surah.number == surah.number && it.ayahs.any { a -> a.n == ayahNumber }
        }.let { found ->
            if (found >= 0) found else allMushafSlides.indexOfFirst { it.surah.number == surah.number }
        }.coerceAtLeast(0)

        selectedAyahForTafsir = null
        targetSlideIndex = slideIdx
        jumpTrigger += 1
        topBarVisible = false
        bottomBarVisible = false
        isReadingMode = true
        viewModel.updateLastReadQuran(surah.number, ayahNumber)
    }

    LaunchedEffect(requestKey, requestedSurahNumber, allMushafSlides) {
        if (requestKey > 0 && requestKey != lastHandledRequestKey && requestedSurahNumber != null && allMushafSlides.isNotEmpty()) {
            lastHandledRequestKey = requestKey
            surahs.firstOrNull { it.number == requestedSurahNumber }?.let { surah ->
                openSurah(surah, 1)
            }
        }
    }

    if (isReadingMode && allMushafSlides.isNotEmpty()) {
        val pagerState = rememberPagerState(
            initialPage = targetSlideIndex.coerceIn(0, allMushafSlides.lastIndex),
            pageCount = { allMushafSlides.size }
        )

        LaunchedEffect(jumpTrigger) {
            val safeTarget = targetSlideIndex.coerceIn(0, allMushafSlides.lastIndex)
            if (pagerState.currentPage != safeTarget) {
                pagerState.scrollToPage(safeTarget)
            }
        }

        LaunchedEffect(pagerState.settledPage, allMushafSlides) {
            val slide = allMushafSlides.getOrNull(pagerState.settledPage) ?: return@LaunchedEffect
            val keepResumedAyah =
                settings.lastReadSurah == slide.surah.number &&
                    slide.ayahs.any { it.n == settings.lastReadAyah }
            if (!keepResumedAyah) {
                val firstAyahNum = slide.ayahs.firstOrNull()?.n ?: 1
                viewModel.updateLastReadQuran(slide.surah.number, firstAyahNum)
            }
        }

        val currentSlide = allMushafSlides.getOrNull(pagerState.currentPage) ?: allMushafSlides.first()
        val currentSurah = currentSlide.surah
        val surahAudioFile = "surah_%03d.mp3".format(currentSurah.number)
        val availability = viewModel.audioAvailability(AudioCategory.QURAN, surahAudioFile)

        val handleSelectAyah: (QuranSurahDto, QuranAyahDto) -> Unit = { surahObj, ayah ->
            selectedAyahForTafsir = surahObj to ayah
            viewModel.updateLastReadQuran(surahObj.number, ayah.n)
        }

        selectedAyahForTafsir?.let { (activeSurahObj, activeAyah) ->
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            val tafsirText = tafsirs.getOrNull(activeAyah.g - 1).orEmpty()
            val ayahIndex = activeSurahObj.ayahs.indexOfFirst { it.g == activeAyah.g }
            val prevAyah = if (ayahIndex > 0) activeSurahObj.ayahs[ayahIndex - 1] else null
            val nextAyah = if (ayahIndex in 0 until activeSurahObj.ayahs.lastIndex) {
                activeSurahObj.ayahs[ayahIndex + 1]
            } else {
                null
            }
            val isBookmarked = bookmarks.any { it.id == "${activeSurahObj.number}:${activeAyah.n}" }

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
                        text = "${activeSurahObj.name} · الآية ${toArabicDigits(activeAyah.n)} (صفحة ${toArabicDigits(activeAyah.p)})",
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
                            onClick = { prevAyah?.let { handleSelectAyah(activeSurahObj, it) } },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("الآية السابقة")
                        }
                        OutlinedButton(
                            enabled = nextAyah != null,
                            onClick = { nextAyah?.let { handleSelectAyah(activeSurahObj, it) } },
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
                            onClick = { viewModel.toggleQuranBookmark(activeSurahObj, activeAyah.n, activeAyah.t) },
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
                                        "${activeAyah.t} ﴿${activeAyah.n}﴾\n[${activeSurahObj.name} : ${activeAyah.n}]\n\nالتفسير الميسر:\n$tafsirText"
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBg)
        ) {
            // Full-Screen Horizontal Swipeable Mushaf Pager (seamlessly spans all 114 Surahs)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { slideIndex ->
                val slide = allMushafSlides[slideIndex]
                val slideSurah = slide.surah

                Box(modifier = Modifier.fillMaxSize()) {
                    MushafOrnamentOverlay(
                        skin = activePageSkin,
                        isDarkTheme = settings.isDarkTheme,
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        insetDp = 7f,
                        cornerSizeDp = 24f
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 22.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الجزء ${toArabicDigits(slide.juzNumber)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentGold
                                )
                                Text(
                                    text = slideSurah.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = QuranicFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = accentGold
                                )
                                Text(
                                    text = "صفحة ${toArabicDigits(slide.pageNumber)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentGold
                                )
                            }

                            HorizontalDivider(color = pageBorder.copy(alpha = 0.35f))

                            if (slide.startsSurah) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = accentGold.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, pageBorder.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = slideSurah.name,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontFamily = QuranicFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        color = accentGold
                                    )
                                }

                                if (slideSurah.number != 1 && slideSurah.number != 9) {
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
                            }

                            val annotatedPage = remember(
                                slide,
                                selectedAyahForTafsir,
                                bookmarks,
                                pageTextColor,
                                accentGold,
                                highlightBg
                            ) {
                                buildAnnotatedString {
                                    slide.ayahs.forEachIndexed { i, ayah ->
                                        val isSelected = selectedAyahForTafsir?.second?.g == ayah.g
                                        val isBookmarked = bookmarks.any { it.id == "${slideSurah.number}:${ayah.n}" }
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
                                            linkInteractionListener = { handleSelectAyah(slideSurah, ayah) }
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
                                        if (i < slide.ayahs.lastIndex) {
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
                                    lineHeight = (41 * settings.arabicFontScale).sp,
                                    textAlign = TextAlign.Justify,
                                    color = pageTextColor
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            HorizontalDivider(color = pageBorder.copy(alpha = 0.3f))
                            Text(
                                text = "— ${toArabicDigits(slide.pageNumber)} · اسحب يميناً ويساراً للتقليب —",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentGold.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Top Edge Swipe-Down Catcher to Reveal Top Icons (2s auto-hide)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(54.dp)
                    .zIndex(2f)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount > 10f) {
                                revealTopBar()
                            }
                        }
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                if (!topBarVisible) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .width(46.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(accentGold.copy(alpha = 0.38f))
                            .clickable { revealTopBar() }
                    )
                }
            }

            // Bottom Edge Swipe-Up Catcher to Reveal Bottom Navigation Icons (2s auto-hide)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(54.dp)
                    .zIndex(2f)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount < -10f) {
                                revealBottomBar()
                            }
                        }
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                if (!bottomBarVisible) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .width(46.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(accentGold.copy(alpha = 0.38f))
                            .clickable { revealBottomBar() }
                    )
                }
            }

            // Auto-Hiding Top Toolbar (reveals on downward swipe from top, fades after 2 seconds)
            AnimatedVisibility(
                visible = topBarVisible,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .zIndex(5f)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, pageBorder.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(onClick = {
                                    isReadingMode = false
                                    selectedAyahForTafsir = null
                                }) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع لقائمة السور")
                                }
                                Column {
                                    Text(
                                        text = currentSurah.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "صفحة ${toArabicDigits(currentSlide.pageNumber)} · الجزء ${toArabicDigits(currentSlide.juzNumber)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (availability != AudioAvailability.MISSING) {
                                    IconButton(onClick = {
                                        revealTopBar()
                                        viewModel.playAudio(AudioCategory.QURAN, surahAudioFile, currentSurah.name)
                                    }) {
                                        Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = "تلاوة السورة",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(onClick = {
                                    revealTopBar()
                                    mushafSepia = !mushafSepia
                                }) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = "لون الورق",
                                        tint = if (mushafSepia) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    isReadingMode = false
                                    onOpenPageSkins()
                                }) {
                                    Icon(
                                        Icons.Rounded.Palette,
                                        contentDescription = "أغلفة الصفحات",
                                        tint = SoftGold
                                    )
                                }
                                IconButton(onClick = {
                                    isReadingMode = false
                                    onOpenStore()
                                }) {
                                    Icon(
                                        Icons.Rounded.Storefront,
                                        contentDescription = "المتجر",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = {
                                    revealTopBar()
                                    viewModel.toggleDarkTheme()
                                }) {
                                    Icon(
                                        imageVector = if (settings.isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                        contentDescription = "الوضع النهاري أو الليلي",
                                        tint = if (settings.isDarkTheme) SoftGoldBright else SoftGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Auto-Hiding Bottom Navigation Bar (reveals on upward swipe from bottom, fades after 2 seconds)
            AnimatedVisibility(
                visible = bottomBarVisible,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .zIndex(5f)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, pageBorder.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                enabled = pagerState.currentPage > 0,
                                onClick = {
                                    revealBottomBar()
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("السابقة", style = MaterialTheme.typography.labelSmall)
                            }

                            Text(
                                text = "صفحة ${toArabicDigits(currentSlide.pageNumber)} (${pagerState.currentPage + 1}/${allMushafSlides.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Button(
                                enabled = pagerState.currentPage < allMushafSlides.lastIndex,
                                onClick = {
                                    revealBottomBar()
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(
                                            (pagerState.currentPage + 1).coerceAtMost(allMushafSlides.lastIndex)
                                        )
                                    }
                                }
                            ) {
                                Text("التالية", style = MaterialTheme.typography.labelSmall)
                                Icon(Icons.Rounded.ChevronLeft, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NoorTab.entries.forEach { tab ->
                                val isActive = tab == NoorTab.QURAN
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (tab == NoorTab.QURAN) {
                                                isReadingMode = false
                                                selectedAyahForTafsir = null
                                            } else {
                                                isReadingMode = false
                                                onSelectAppTab(tab)
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.labelAr,
                                        tint = if (isActive) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = tab.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isActive) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1
                                    )
                                }
                            }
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
            label = { Text("ابحث باسم السورة أو الآية (مع أو بدون تشكيل)") },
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
            val indexedQuran = remember(surahs) {
                surahs.map { surah ->
                    Triple(
                        surah,
                        ArabicSearchUtil.prepareTarget(surah.name),
                        surah.ayahs.map { ayah -> ayah to ArabicSearchUtil.prepareTarget(ayah.t) }
                    )
                }
            }
            val preparedQuery = remember(searchQuery) { ArabicSearchUtil.prepareQuery(searchQuery) }
            val trimmedRawQuery = remember(searchQuery) { searchQuery.trim() }

            val verseSearchMatches = remember(indexedQuran, preparedQuery) {
                if (preparedQuery.stripped.length < 2) {
                    emptyList()
                } else {
                    val hits = mutableListOf<Pair<QuranSurahDto, QuranAyahDto>>()
                    for ((surah, _, indexedAyahs) in indexedQuran) {
                        for ((ayah, ayahTarget) in indexedAyahs) {
                            if (ArabicSearchUtil.matchesPrepared(ayahTarget, preparedQuery)) {
                                hits.add(surah to ayah)
                                if (hits.size >= 40) break
                            }
                        }
                        if (hits.size >= 40) break
                    }
                    hits.toList()
                }
            }

            val filteredSurahs = remember(surahs, indexedQuran, preparedQuery, trimmedRawQuery) {
                if (trimmedRawQuery.isBlank()) {
                    surahs
                } else {
                    indexedQuran
                        .filter { (surah, nameTarget, _) ->
                            ArabicSearchUtil.matchesPrepared(nameTarget, preparedQuery) ||
                                surah.englishName.contains(trimmedRawQuery, ignoreCase = true) ||
                                surah.number.toString() == trimmedRawQuery
                        }
                        .map { it.first }
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (verseSearchMatches.isNotEmpty()) {
                    item(key = "verse_hits_header") {
                        Text(
                            text = "نتائج البحث في الآيات (${verseSearchMatches.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(
                        items = verseSearchMatches,
                        key = { (surah, ayah) -> "hit_${surah.number}_${ayah.n}" }
                    ) { (surah, ayah) ->
                        NoorSurfaceCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openSurah(surah, ayah.n) },
                            contentPadding = 14.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${surah.name} · الآية ${ayah.n}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = ayah.t,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = QuranicFontFamily
                                )
                            }
                        }
                    }
                }

                if (filteredSurahs.isNotEmpty() && verseSearchMatches.isNotEmpty()) {
                    item(key = "surah_hits_header") {
                        Text(
                            text = "السور المطابقة (${filteredSurahs.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }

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

                if (trimmedRawQuery.isNotBlank() && filteredSurahs.isEmpty() && verseSearchMatches.isEmpty()) {
                    item(key = "empty_search") {
                        NoorSurfaceCard(contentPadding = 18.dp) {
                            Text(
                                text = "لا توجد نتائج مطابقة للبحث في أسماء السور أو الآيات.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
