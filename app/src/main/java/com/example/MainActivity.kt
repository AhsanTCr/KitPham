package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.MedicineEntity
import com.example.data.remote.AuthManager
import com.example.data.remote.configureAppCheck
import com.example.localization.StringsEn
import com.example.localization.StringsUr
import com.example.ui.screens.AiClinicalThinkingSheet
import com.example.ui.screens.ClinicalToolTab
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.EmergencyContactsSheet
import com.example.ui.screens.GlowingPillCircuitLogo
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsAboutScreen
import com.example.ui.screens.MedicineDetailSheet
import com.example.ui.screens.OnboardingIntroScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CyberTopBar
import com.example.ui.theme.DeepRoyalInk
import com.example.ui.theme.KitPhamTheme
import com.example.ui.theme.LanguageTogglePill
import com.example.ui.theme.LuminousCanvasBackground
import com.example.ui.theme.OutlinePastelBlue
import com.example.ui.theme.PastelSkyCard
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.RichSapphireInk
import com.example.ui.theme.RoyalSkyBlue
import com.example.updater.AppConfig
import com.example.updater.AutoUpdateDialog
import com.example.updater.UpdateUiState
import com.example.viewmodel.KitPhamViewModel

private enum class MainTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    DIRECTORY(Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_directory"),
    TOOLS(Icons.Filled.MedicalServices, Icons.Outlined.MedicalServices, "nav_tools"),
    REMINDERS(Icons.Filled.Alarm, Icons.Outlined.Alarm, "nav_reminders"),
    INSIGHTS(Icons.Filled.Analytics, Icons.Outlined.Analytics, "nav_insights")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App Check must be configured immediately after super.onCreate and before any Firebase/ViewModel calls
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        setContent {
            KitPhamTheme {
                val viewModel: KitPhamViewModel = viewModel(
                    factory = KitPhamViewModel.factory(applicationContext)
                )
                KitPhamRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun KitPhamRoot(viewModel: KitPhamViewModel) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val medicines by viewModel.medicines.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val userRatings by viewModel.userRatings.collectAsStateWithLifecycle()
    val isUrdu by viewModel.isUrdu.collectAsStateWithLifecycle()
    val hasSeenIntro by viewModel.hasSeenIntro.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val selectedMedicine by viewModel.selectedMedicine.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

    val strings = if (isUrdu) StringsUr else StringsEn

    var showSplash by remember { mutableStateOf(true) }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var activeClinicalTab by remember { mutableStateOf(ClinicalToolTab.SYMPTOMS) }
    var showEmergencySheet by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    var reminderPrefillMed by remember { mutableStateOf<MedicineEntity?>(null) }

    // Silent optional auto sign-in without blocking offline access
    LaunchedEffect(Unit) {
        AuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val layoutDirection = if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        when {
            showSplash -> {
                SplashScreen(
                    strings = strings,
                    onFinished = { showSplash = false }
                )
            }
            hasSeenIntro == false -> {
                OnboardingIntroScreen(
                    strings = strings,
                    onComplete = { viewModel.markIntroSeen() }
                )
            }
            else -> {
                val activeUpdateDialog = (updateState as? UpdateUiState.UpdateAvailable)
                    ?.takeIf { it.showDialog }

                BackHandler(
                    enabled = currentTab != MainTab.HOME &&
                        selectedMedicine == null &&
                        !showEmergencySheet &&
                        !showAiSheet &&
                        activeUpdateDialog == null
                ) {
                    currentTab = MainTab.HOME
                }

                LuminousCanvasBackground {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpandedScreen = maxWidth >= 840.dp

                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            topBar = {
                                CyberTopBar(
                                    title = strings.appName,
                                    subtitle = "v${AppConfig.INSTALLED_VERSION} • ${strings.tagline}",
                                    leadingContent = {
                                        GlowingPillCircuitLogo(modifier = Modifier.size(36.dp))
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                showEmergencySheet = true
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("topbar_emergency_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Emergency,
                                                contentDescription = "Pakistan Emergency Helplines",
                                                tint = AlertCoral
                                            )
                                        }
                                        LanguageTogglePill(
                                            isUrdu = isUrdu,
                                            onToggle = { viewModel.toggleLanguage() },
                                            modifier = Modifier.testTag("language_toggle_button")
                                        )
                                    }
                                )
                            },
                            bottomBar = {
                                if (!isExpandedScreen) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        HorizontalDivider(thickness = 1.dp, color = OutlinePastelBlue)
                                        NavigationBar(
                                            containerColor = PureIceWhite,
                                            contentColor = DeepRoyalInk,
                                            tonalElevation = 0.dp
                                        ) {
                                            MainTab.entries.forEach { tab ->
                                                val label = when (tab) {
                                                    MainTab.HOME -> strings.navHome
                                                    MainTab.DIRECTORY -> strings.navDirectory
                                                    MainTab.TOOLS -> strings.navTools
                                                    MainTab.REMINDERS -> strings.navReminders
                                                    MainTab.INSIGHTS -> strings.navInsights
                                                }
                                                val selected = currentTab == tab
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        currentTab = tab
                                                    },
                                                    modifier = Modifier.testTag(tab.tag),
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = label
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = label,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                            )
                                                        )
                                                    },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = RoyalSkyBlue,
                                                        selectedTextColor = RoyalSkyBlue,
                                                        indicatorColor = PastelSkyCard,
                                                        unselectedIconColor = RichSapphireInk,
                                                        unselectedTextColor = RichSapphireInk
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (isExpandedScreen) {
                                    Row(modifier = Modifier.fillMaxHeight()) {
                                        NavigationRail(
                                            containerColor = PureIceWhite,
                                            contentColor = DeepRoyalInk,
                                            modifier = Modifier.fillMaxHeight()
                                        ) {
                                            MainTab.entries.forEach { tab ->
                                                val label = when (tab) {
                                                    MainTab.HOME -> strings.navHome
                                                    MainTab.DIRECTORY -> strings.navDirectory
                                                    MainTab.TOOLS -> strings.navTools
                                                    MainTab.REMINDERS -> strings.navReminders
                                                    MainTab.INSIGHTS -> strings.navInsights
                                                }
                                                val selected = currentTab == tab
                                                NavigationRailItem(
                                                    selected = selected,
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        currentTab = tab
                                                    },
                                                    modifier = Modifier.testTag(tab.tag),
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = label
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = label,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    colors = NavigationRailItemDefaults.colors(
                                                        selectedIconColor = RoyalSkyBlue,
                                                        selectedTextColor = RoyalSkyBlue,
                                                        indicatorColor = PastelSkyCard,
                                                        unselectedIconColor = RichSapphireInk,
                                                        unselectedTextColor = RichSapphireInk
                                                    )
                                                )
                                            }
                                        }
                                        VerticalDivider(thickness = 1.dp, color = OutlinePastelBlue)
                                    }
                                }

                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .widthIn(max = 840.dp)
                                            .fillMaxSize()
                                    ) {
                                        AnimatedContent(
                                            targetState = currentTab,
                                            transitionSpec = {
                                                (slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(200))) togetherWith
                                                    (slideOutHorizontally(tween(200)) { -it / 4 } + fadeOut(tween(180)))
                                            },
                                            label = "main_tab_transition"
                                        ) { tab ->
                                            when (tab) {
                                                MainTab.HOME -> HomeScreen(
                                                    medicines = medicines,
                                                    isOnline = isOnline,
                                                    isRefreshing = isRefreshing,
                                                    updateState = updateState,
                                                    strings = strings,
                                                    onRefresh = { viewModel.refreshAll() },
                                                    onOpenUpdateDialog = { viewModel.openUpdateDialog() },
                                                    onDismissUpdateBanner = { viewModel.dismissUpdateBanner() },
                                                    onOpenMedicine = { viewModel.openMedicineDetail(it) },
                                                    onOpenClinicalTool = { tool ->
                                                        activeClinicalTab = tool
                                                        currentTab = MainTab.TOOLS
                                                    },
                                                    onOpenEmergencyModal = { showEmergencySheet = true },
                                                    onOpenAiModal = { showAiSheet = true }
                                                )
                                                MainTab.DIRECTORY -> DirectoryScreen(
                                                    medicines = medicines,
                                                    isRefreshing = isRefreshing,
                                                    onRefresh = { viewModel.refreshAll() },
                                                    strings = strings,
                                                    onOpenMedicine = { viewModel.openMedicineDetail(it) }
                                                )
                                                MainTab.TOOLS -> ToolsHubScreen(
                                                    medicines = medicines,
                                                    initialTab = activeClinicalTab,
                                                    aiState = aiState,
                                                    strings = strings,
                                                    viewModel = viewModel,
                                                    onOpenMedicine = { viewModel.openMedicineDetail(it) }
                                                )
                                                MainTab.REMINDERS -> RemindersScreen(
                                                    reminders = reminders,
                                                    medicines = medicines,
                                                    isRefreshing = isRefreshing,
                                                    onRefresh = { viewModel.refreshAll() },
                                                    prefillMedicine = reminderPrefillMed,
                                                    onClearPrefill = { reminderPrefillMed = null },
                                                    strings = strings,
                                                    viewModel = viewModel
                                                )
                                                MainTab.INSIGHTS -> InsightsAboutScreen(
                                                    stats = stats,
                                                    syncMessage = syncMessage,
                                                    updateState = updateState,
                                                    isRefreshing = isRefreshing,
                                                    onRefresh = { viewModel.refreshAll() },
                                                    strings = strings,
                                                    viewModel = viewModel,
                                                    onOpenMedicine = { viewModel.openMedicineDetail(it) },
                                                    onOpenEmergencyModal = { showEmergencySheet = true }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        val detailMed = selectedMedicine
                        if (detailMed != null) {
                            MedicineDetailSheet(
                                medicine = detailMed,
                                existingUserRating = userRatings[detailMed.id],
                                strings = strings,
                                onDismiss = { viewModel.closeMedicineDetail() },
                                onRateMedicine = { stars, note ->
                                    viewModel.rateMedicine(detailMed, stars, note)
                                },
                                onCreateReminder = { med ->
                                    viewModel.closeMedicineDetail()
                                    reminderPrefillMed = med
                                    currentTab = MainTab.REMINDERS
                                }
                            )
                        }

                        if (showEmergencySheet) {
                            EmergencyContactsSheet(
                                strings = strings,
                                onDismiss = { showEmergencySheet = false }
                            )
                        }

                        if (showAiSheet) {
                            AiClinicalThinkingSheet(
                                aiState = aiState,
                                strings = strings,
                                viewModel = viewModel,
                                onDismiss = { showAiSheet = false }
                            )
                        }

                        if (activeUpdateDialog != null) {
                            AutoUpdateDialog(
                                release = activeUpdateDialog.release,
                                onDownloadUpdate = {
                                    viewModel.openExternalUpdateBrowser(
                                        context = context,
                                        releaseUrl = activeUpdateDialog.release.releaseUrl
                                    )
                                },
                                onDismiss = { viewModel.dismissOptionalUpdateDialog() }
                            )
                        }
                    }
                }
            }
        }
    }
}
