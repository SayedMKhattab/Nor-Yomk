package com.nooryawmak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nooryawmak.ui.NoorViewModel
import com.nooryawmak.ui.screens.CreatorSupportScreen
import com.nooryawmak.ui.screens.DhikrScreen
import com.nooryawmak.ui.screens.DuaScreen
import com.nooryawmak.ui.screens.HadithScreen
import com.nooryawmak.ui.screens.HomeScreen
import com.nooryawmak.ui.screens.PrayerTimesScreen
import com.nooryawmak.ui.screens.QuranScreen
import com.nooryawmak.ui.screens.SettingsScreen
import com.nooryawmak.ui.screens.SplashScreen
import com.nooryawmak.ui.theme.NoorYawmakTheme

enum class NoorTab(val route: String, val labelAr: String, val icon: ImageVector) {
    HOME("home", "الرئيسية", Icons.Rounded.Home),
    ADHKAR("adhkar", "الأذكار", Icons.Rounded.Favorite),
    DUA("dua", "الأدعية", Icons.Rounded.AutoStories),
    QURAN("quran", "القرآن الكريم", Icons.AutoMirrored.Rounded.MenuBook),
    PRAYER("prayer", "مواقيت الصلاة", Icons.Rounded.Schedule),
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

@Composable
private fun NoorRootContent(
    viewModel: NoorViewModel,
    initialOpenCreatorSupport: Boolean = false
) {
    var showSplash by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(NoorTab.HOME) }
    var showHadithModal by remember { mutableStateOf(false) }
    var showCreatorSupportModal by remember { mutableStateOf(initialOpenCreatorSupport) }

    val statusMsg by viewModel.statusMessage.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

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

    if (showCreatorSupportModal) {
        CreatorSupportScreen(
            viewModel = viewModel,
            onBack = { showCreatorSupportModal = false }
        )
        return
    }

    if (showHadithModal) {
        HadithScreen(
            viewModel = viewModel,
            onBack = { showHadithModal = false }
        )
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (audioState.isPlaying) {
                androidx.compose.material3.ExtendedFloatingActionButton(
                    onClick = { viewModel.audioEngine.stop() }
                ) {
                    Text(
                        if (audioState.activeCategory == com.nooryawmak.data.model.AudioCategory.ADHAN)
                            "إيقاف الأذان"
                        else
                            "إيقاف الصوت"
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NoorTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.labelAr) },
                        label = { Text(tab.labelAr, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                NoorTab.HOME -> HomeScreen(
                    viewModel = viewModel,
                    onNavigateTab = { activeTab = it },
                    onOpenHadith = { showHadithModal = true },
                    onOpenCreatorSupport = { showCreatorSupportModal = true }
                )
                NoorTab.ADHKAR -> DhikrScreen(viewModel)
                NoorTab.DUA -> DuaScreen(viewModel)
                NoorTab.QURAN -> QuranScreen(viewModel)
                NoorTab.PRAYER -> PrayerTimesScreen(viewModel)
                NoorTab.SETTINGS -> SettingsScreen(
                    viewModel = viewModel,
                    onOpenHadith = { showHadithModal = true },
                    onOpenCreatorSupport = { showCreatorSupportModal = true }
                )
            }
        }
    }
}
