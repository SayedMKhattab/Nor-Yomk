package com.nooryawmak

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nooryawmak.data.local.prefs.NoorSkinsCatalog
import com.nooryawmak.data.model.AudioCategory
import com.nooryawmak.data.seed.PostPrayerKey
import com.nooryawmak.domain.lockscreen.LockScreenContentService
import com.nooryawmak.domain.scheduler.NoorSchedulers
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.components.PageCoverFrame
import com.nooryawmak.ui.screens.CreatorSupportScreen
import com.nooryawmak.ui.screens.DhikrScreen
import com.nooryawmak.ui.screens.DuaScreen
import com.nooryawmak.ui.screens.HadithScreen
import com.nooryawmak.ui.screens.HomeScreen
import com.nooryawmak.ui.screens.MissionsScreen
import com.nooryawmak.ui.screens.PrayerTimesScreen
import com.nooryawmak.ui.screens.QuranScreen
import com.nooryawmak.ui.screens.SettingsScreen
import com.nooryawmak.ui.screens.SplashScreen
import com.nooryawmak.ui.screens.StoreScreen
import com.nooryawmak.ui.theme.IvoryCanvas
import com.nooryawmak.ui.theme.NoorYawmakTheme
import com.nooryawmak.ui.theme.SoftGold
import com.nooryawmak.ui.theme.SoftGoldBright
import java.time.LocalTime

enum class NoorTab(val route: String, val labelAr: String, val icon: ImageVector) {
    HOME("home", "الرئيسية", Icons.Rounded.Home),
    ADHKAR("adhkar", "الأذكار", Icons.Rounded.Favorite),
    DUA("dua", "الأدعية", Icons.Rounded.AutoStories),
    QURAN("quran", "القرآن", Icons.AutoMirrored.Rounded.MenuBook),
    PRAYER("prayer", "الصلاة", Icons.Rounded.Schedule),
    SETTINGS("settings", "الإعدادات", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val openCreatorSupportOnLaunch = intent?.getBooleanExtra(EXTRA_OPEN_CREATOR_SUPPORT, false) == true
        setContent {
            val viewModel: NoorViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                NoorYawmakTheme(
                    darkTheme = settings.isDarkTheme,
                    fontScale = settings.arabicFontScale
                ) {
                    NoorRootContent(viewModel, initialOpenCreatorSupport = openCreatorSupportOnLaunch)
                }
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_CREATOR_SUPPORT = "extra_open_creator_support"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoorRootContent(
    viewModel: NoorViewModel,
    initialOpenCreatorSupport: Boolean = false
) {
    var showSplash by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(NoorTab.HOME) }
    val tabBackStack = remember { mutableStateListOf<NoorTab>() }
    var showMissionsModal by remember { mutableStateOf(false) }
    var showStoreModal by remember { mutableStateOf(false) }
    var requestedStoreSection by remember { mutableStateOf("tasbih_skins") }
    var storeRequestKey by remember { mutableIntStateOf(0) }
    var isQuranReadingFullscreen by remember { mutableStateOf(false) }

    var showHadithModal by remember { mutableStateOf(false) }
    var showCreatorSupportModal by remember { mutableStateOf(initialOpenCreatorSupport) }

    var requestedPostPrayer by remember { mutableStateOf<PostPrayerKey?>(null) }
    var requestedDhikrMode by remember { mutableStateOf<String?>(null) }
    var dhikrRequestKey by remember { mutableIntStateOf(0) }

    var requestedSurah by remember { mutableStateOf<Int?>(null) }
    var quranRequestKey by remember { mutableIntStateOf(0) }

    var requestedDuaCategory by remember { mutableStateOf<String?>(null) }
    var duaRequestKey by remember { mutableIntStateOf(0) }

    fun navigateToTab(target: NoorTab) {
        if (target == activeTab) return
        if (tabBackStack.lastOrNull() != activeTab) {
            if (tabBackStack.size >= 20) tabBackStack.removeAt(0)
            tabBackStack.add(activeTab)
        }
        activeTab = target
    }

    fun popBackTab() {
        if (tabBackStack.isNotEmpty()) {
            activeTab = tabBackStack.removeAt(tabBackStack.lastIndex)
        } else if (activeTab != NoorTab.HOME) {
            activeTab = NoorTab.HOME
        }
    }

    fun openMissionsModal() {
        showStoreModal = false
        showMissionsModal = true
    }

    fun openStoreSection(section: String = "tasbih_skins") {
        showMissionsModal = false
        requestedStoreSection = section
        storeRequestKey += 1
        showStoreModal = true
    }

    fun openPostPrayer(prayer: PostPrayerKey) {
        showMissionsModal = false
        showStoreModal = false
        requestedPostPrayer = prayer
        requestedDhikrMode = "post_prayer"
        dhikrRequestKey += 1
        navigateToTab(NoorTab.ADHKAR)
    }

    fun openMorningEveningAdhkar() {
        showMissionsModal = false
        showStoreModal = false
        val hour = LocalTime.now().hour
        requestedDhikrMode = if (hour in 4..15) "morning" else "evening"
        dhikrRequestKey += 1
        navigateToTab(NoorTab.ADHKAR)
    }

    fun openSurah(surahNumber: Int) {
        showMissionsModal = false
        showStoreModal = false
        requestedSurah = surahNumber
        quranRequestKey += 1
        navigateToTab(NoorTab.QURAN)
    }

    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val statusMsg by viewModel.statusMessage.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var didRunStartupPermissions by remember { mutableStateOf(false) }
    var showSpecialPermissionsDialog by remember { mutableStateOf(false) }

    val runtimePermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val locationGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locationGranted && !settings.hasCompletedLocationOnboarding) {
            viewModel.refreshLocationFromGps()
        }
        val alarmMissing = isExactAlarmPermissionMissing(context)
        val batteryRestricted = isBatteryOptimizationRestricted(context)
        if (alarmMissing || batteryRestricted) {
            showSpecialPermissionsDialog = true
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, settings.lockScreenCardEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                NoorSchedulers.ensureAlarmsHealthy(context)
                LockScreenContentService.syncWithSettings(context, settings.lockScreenCardEnabled)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(activeTab) {
        if (activeTab != NoorTab.QURAN) {
            isQuranReadingFullscreen = false
        }
    }

    LaunchedEffect(showSplash) {
        if (!showSplash && !didRunStartupPermissions) {
            didRunStartupPermissions = true
            val needed = buildList {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                }
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    add(Manifest.permission.ACCESS_FINE_LOCATION)
                }
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    add(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            }
            if (needed.isNotEmpty()) {
                runtimePermissionsLauncher.launch(needed.toTypedArray())
            } else {
                val alarmMissing = isExactAlarmPermissionMissing(context)
                val batteryRestricted = isBatteryOptimizationRestricted(context)
                if (alarmMissing || batteryRestricted) {
                    showSpecialPermissionsDialog = true
                }
            }
        }
    }

    LaunchedEffect(statusMsg) {
        statusMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(audioState.missingFileErrorAr) {
        audioState.missingFileErrorAr?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.audioEngine.clearError()
        }
    }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    if (showSpecialPermissionsDialog) {
        val alarmMissing = isExactAlarmPermissionMissing(context)
        val batteryRestricted = isBatteryOptimizationRestricted(context)

        AlertDialog(
            onDismissRequest = { showSpecialPermissionsDialog = false },
            title = { Text("استكمال أذونات الأذان والتنبيهات") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "لضمان عمل الأذان وأذكار التذكير في موعدها الدقيق حتى عند إغلاق الشاشة، يُنصح بمنح الأذونات التالية:"
                    )
                    if (alarmMissing) {
                        Text("• إذن المنبه الدقيق (الأذان في وقته)", fontWeight = FontWeight.SemiBold)
                    }
                    if (batteryRestricted) {
                        Text("• استثناء التطبيق من توفير البطارية", fontWeight = FontWeight.SemiBold)
                        Text(
                            "سيتم فتح نافذة السماح المباشرة لتطبيق «نور يومك» مباشرة دون الحاجة للبحث في القائمة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (alarmMissing) {
                            OutlinedButton(
                                onClick = {
                                    showSpecialPermissionsDialog = false
                                    requestIgnoreBatteryOptimizationsForApp(context)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("استثناء البطارية الآن (مباشر)")
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                showSpecialPermissionsDialog = false
                                openAppDetailsSettings(context)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("فتح صفحة التطبيق (البطارية والأذونات)")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showSpecialPermissionsDialog = false
                    if (alarmMissing && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:${context.packageName}")
                                )
                            )
                        }
                    } else if (batteryRestricted) {
                        requestIgnoreBatteryOptimizationsForApp(context)
                    }
                }) {
                    Text(if (alarmMissing) "تفعيل المنبه الدقيق" else "استثناء البطارية الآن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSpecialPermissionsDialog = false }) {
                    Text("لاحقاً")
                }
            }
        )
    }

    if (showCreatorSupportModal) {
        BackHandler { showCreatorSupportModal = false }
        CreatorSupportScreen(
            viewModel = viewModel,
            onBack = { showCreatorSupportModal = false }
        )
        return
    }

    if (showHadithModal) {
        BackHandler { showHadithModal = false }
        HadithScreen(
            viewModel = viewModel,
            onBack = { showHadithModal = false }
        )
        return
    }

    if (showStoreModal) {
        BackHandler { showStoreModal = false }
        StoreScreen(
            viewModel = viewModel,
            requestedSection = requestedStoreSection,
            requestKey = storeRequestKey,
            onBack = { showStoreModal = false }
        )
        return
    }

    if (showMissionsModal) {
        BackHandler { showMissionsModal = false }
        MissionsScreen(
            viewModel = viewModel,
            onOpenQuran = {
                showMissionsModal = false
                navigateToTab(NoorTab.QURAN)
            },
            onOpenStore = { openStoreSection("tasbih_skins") },
            onOpenMorningEveningAdhkar = { openMorningEveningAdhkar() },
            onOpenPostPrayerAdhkar = { prayer -> openPostPrayer(prayer) },
            onBack = { showMissionsModal = false }
        )
        return
    }

    BackHandler(enabled = tabBackStack.isNotEmpty() || activeTab != NoorTab.HOME) {
        popBackTab()
    }

    val hideScaffoldChrome = activeTab == NoorTab.QURAN && isQuranReadingFullscreen

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (!hideScaffoldChrome) {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_logo),
                                    contentDescription = "نور يومك",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(32.dp)
                                )
                                Column {
                                    Text(
                                        text = "نور يومك",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = activeTab.labelAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        },
                        actions = {
                            Surface(
                                onClick = { openMissionsModal() },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.4f)),
                                modifier = Modifier.padding(end = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stars,
                                        contentDescription = "مهماتي اليومية",
                                        tint = SoftGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${missionsState.pointsBalance}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            IconButton(
                                onClick = { openStoreSection("tasbih_skins") },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = "المتجر",
                                    tint = SoftGold
                                )
                            }

                            IconButton(
                                onClick = { showHadithModal = true },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Book,
                                    contentDescription = "الحديث الشريف",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            IconButton(
                                onClick = { showCreatorSupportModal = true },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = "دعم صاحب التطبيق",
                                    tint = SoftGold
                                )
                            }

                            IconButton(
                                onClick = { viewModel.toggleDarkTheme() },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = if (settings.isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = if (settings.isDarkTheme) "الوضع النهاري" else "الوضع الليلي",
                                    tint = if (settings.isDarkTheme) SoftGoldBright else SoftGold
                                )
                            }
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        },
        floatingActionButton = {
            if (audioState.isPlaying) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.stopAllAudio() },
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = IvoryCanvas,
                    icon = { Icon(Icons.Rounded.Stop, contentDescription = null) },
                    text = {
                        Text(
                            if (audioState.activeCategory == AudioCategory.ADHAN)
                                "إيقاف الأذان"
                            else
                                "إيقاف الصوت"
                        )
                    }
                )
            }
        },
        bottomBar = {
            if (!hideScaffoldChrome) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        NoorTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                alwaysShowLabel = true,
                                icon = {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        if (selected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 20.dp, height = 3.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(MaterialTheme.colorScheme.primary)
                                            )
                                        } else {
                                            Box(modifier = Modifier.height(3.dp))
                                        }
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.labelAr,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = tab.labelAr,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val activePageSkin = NoorSkinsCatalog.getPageCoverSkin(missionsState.equippedPageSkinId)

        PageCoverFrame(
            skin = activePageSkin,
            isDarkTheme = settings.isDarkTheme,
            onOpenPageSkins = { openStoreSection("page_skins") },
            frameVisible = !hideScaffoldChrome,
            modifier = if (hideScaffoldChrome) {
                Modifier.fillMaxSize()
            } else {
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            }
        ) {
            when (activeTab) {
                NoorTab.HOME -> HomeScreen(
                    viewModel = viewModel,
                    onNavigateTab = { navigateToTab(it) },
                    onOpenMissions = { openMissionsModal() },
                    onOpenStore = { openStoreSection("tasbih_skins") },
                    onOpenHadith = { showHadithModal = true },
                    onOpenCreatorSupport = { showCreatorSupportModal = true },
                    onOpenMorningEveningAdhkar = { openMorningEveningAdhkar() },
                    onOpenPostPrayerAdhkar = { prayer -> openPostPrayer(prayer) },
                    onOpenSurah = { surahNum -> openSurah(surahNum) }
                )
                NoorTab.ADHKAR -> DhikrScreen(
                    viewModel = viewModel,
                    onOpenMissions = { openMissionsModal() },
                    onOpenTasbihSkinsStore = { openStoreSection("tasbih_skins") },
                    onOpenTapSoundsStore = { openStoreSection("tap_sounds") },
                    requestedSectionMode = requestedDhikrMode,
                    requestedPostPrayer = requestedPostPrayer,
                    requestKey = dhikrRequestKey
                )
                NoorTab.DUA -> DuaScreen(
                    viewModel = viewModel,
                    requestedCategory = requestedDuaCategory,
                    requestKey = duaRequestKey
                )
                NoorTab.QURAN -> QuranScreen(
                    viewModel = viewModel,
                    onOpenPageSkins = { openStoreSection("page_skins") },
                    onOpenStore = { openStoreSection("tasbih_skins") },
                    onSelectAppTab = { tab ->
                        isQuranReadingFullscreen = false
                        navigateToTab(tab)
                    },
                    onReadingModeChanged = { isReading ->
                        isQuranReadingFullscreen = isReading
                    },
                    requestedSurahNumber = requestedSurah,
                    requestKey = quranRequestKey
                )
                NoorTab.PRAYER -> PrayerTimesScreen(
                    viewModel = viewModel,
                    onOpenPostPrayerAdhkar = { prayer -> openPostPrayer(prayer) }
                )
                NoorTab.SETTINGS -> SettingsScreen(
                    viewModel = viewModel,
                    onOpenHadith = { showHadithModal = true },
                    onOpenCreatorSupport = { showCreatorSupportModal = true }
                )
            }
        }
    }
}

private fun isExactAlarmPermissionMissing(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
    return !alarmManager.canScheduleExactAlarms()
}

private fun isBatteryOptimizationRestricted(context: Context): Boolean {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
    return !powerManager.isIgnoringBatteryOptimizations(context.packageName)
}

@SuppressLint("BatteryLife")
internal fun requestIgnoreBatteryOptimizationsForApp(context: Context) {
    val packageUri = Uri.parse("package:${context.packageName}")
    val directDialog = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, packageUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (directDialog.resolveActivity(context.packageManager) != null) {
        val launched = runCatching {
            context.startActivity(directDialog)
            true
        }.getOrDefault(false)
        if (launched) return
    }
    openAppDetailsSettings(context)
}

internal fun openAppDetailsSettings(context: Context) {
    val packageUri = Uri.parse("package:${context.packageName}")
    val appDetails = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val launched = runCatching {
        context.startActivity(appDetails)
        true
    }.getOrDefault(false)
    if (!launched) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }
}
