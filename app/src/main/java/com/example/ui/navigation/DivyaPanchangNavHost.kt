package com.example.ui.navigation

import android.Manifest
import android.app.Application
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.DivyaPanchangApp
import com.example.domain.model.AnimationMode
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeMode
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.example.ui.screens.bbhagti.BbhagtiScreen
import com.example.ui.screens.calendar.CalendarScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.info.AboutScreen
import com.example.ui.screens.info.PrivacyPolicyScreen
import com.example.ui.screens.info.TermsScreen
import com.example.ui.screens.kundli.KundliScreen
import com.example.ui.screens.mantra.MantraScreen
import com.example.ui.screens.muhurat.MuhuratScreen
import com.example.ui.screens.panchang.PanchangScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.splash.SplashScreen
import com.example.ui.theme.*
import com.example.viewmodel.*
import kotlinx.serialization.Serializable

@Serializable object RouteHome
@Serializable object RoutePanchang
@Serializable object RouteCalendar
@Serializable object RouteBhakti
@Serializable object RouteSettings
@Serializable object RouteKundli
@Serializable object RouteMuhurat
@Serializable object RouteAbout
@Serializable object RoutePrivacyPolicy
@Serializable object RouteTerms

private data class NavTab(
    val route: Any,
    val labelHi: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val primaryTabs = listOf(
    NavTab(RouteHome, "मुख्य", "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavTab(RoutePanchang, "पंचांग", "Panchang", Icons.Filled.WbSunny, Icons.Outlined.WbSunny, "nav_panchang"),
    NavTab(RouteCalendar, "कैलेंडर", "Calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    NavTab(RouteBhakti, "भक्ति", "Bhakti", Icons.Filled.SelfImprovement, Icons.Outlined.SelfImprovement, "nav_bhakti"),
    NavTab(RouteSettings, "सेटिंग्स", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DivyaPanchangRoot(
    pendingOpenRoute: String? = null,
    onConsumePendingRoute: () -> Unit = {},
    onUpdateSystemBars: (isDark: Boolean) -> Unit = {}
) {
    var showSplash by remember { mutableStateOf(true) }
    var bhaktiSubTab by remember { mutableIntStateOf(0) } // 0 = Mantra & Aarti, 1 = BBHAGTI Zone

    val context = LocalContext.current
    val app = context.applicationContext as DivyaPanchangApp
    val container = app.container

    val settingsVm: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
            app as Application,
            container.preferencesRepository,
            container.reminderRepository,
            container.reminderScheduler,
            container.backupRepository
        )
    )
    val settingsState by settingsVm.uiState.collectAsStateWithLifecycle()
    val prefs = settingsState.preferences

    DivyaPanchangTheme(
        themeMode = prefs.themeMode,
        animationMode = prefs.animationMode
    ) {
        val c = MaterialTheme.divyaColors
        LaunchedEffect(c.isDark) {
            onUpdateSystemBars(c.isDark)
        }

        if (showSplash) {
            SplashScreen(onFinished = { showSplash = false })
            return@DivyaPanchangTheme
        }

        val homePanchangVm: HomeAndPanchangViewModel = viewModel(
            factory = HomeAndPanchangViewModel.Factory(container.panchangRepository, container.preferencesRepository)
        )
        val calendarVm: CalendarViewModel = viewModel(
            factory = CalendarViewModel.Factory(
                container.panchangRepository,
                container.preferencesRepository,
                container.reminderRepository,
                container.reminderScheduler
            )
        )
        val kundliVm: KundliViewModel = viewModel(
            factory = KundliViewModel.Factory(container.kundliRepository, container.preferencesRepository)
        )
        val muhuratVm: MuhuratViewModel = viewModel(
            factory = MuhuratViewModel.Factory(container.panchangRepository, container.preferencesRepository)
        )
        val mantraVm: MantraViewModel = viewModel(
            factory = MantraViewModel.Factory(
                app as Application,
                container.mantraRepository,
                container.preferencesRepository
            )
        )
        val bbhagtiVm: BbhagtiViewModel = viewModel(
            factory = BbhagtiViewModel.Factory(
                app as Application,
                container.bbhagtiRepository,
                container.preferencesRepository
            )
        )

        val homeState by homePanchangVm.uiState.collectAsStateWithLifecycle()
        val calState by calendarVm.uiState.collectAsStateWithLifecycle()
        val kundliState by kundliVm.uiState.collectAsStateWithLifecycle()
        val muhuratState by muhuratVm.uiState.collectAsStateWithLifecycle()
        val mantraState by mantraVm.uiState.collectAsStateWithLifecycle()
        val bbhagtiState by bbhagtiVm.uiState.collectAsStateWithLifecycle()

        val lang = prefs.language
        val hi = lang == AppLanguage.HI

        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDest = backStackEntry?.destination
        val coroutineScope = rememberCoroutineScope()

        val autoNotifPermissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                container.reminderScheduler.scheduleDailyPanchangWorker(
                    hour24 = prefs.dailyNotifHour,
                    minute = prefs.dailyNotifMinute
                )
                if (prefs.bbhagtiVideoNotifEnabled) {
                    container.reminderScheduler.scheduleBbhagtiNewVideoWorker()
                }
            }
        }

        // Request POST_NOTIFICATIONS gracefully once on Android 13+ so 6 AM Panchang & BBHAGTI alerts work automatically
        LaunchedEffect(Unit) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !NotificationHelper.hasNotificationPermission(context)
            ) {
                val alreadyPrompted = container.preferencesRepository.notifPermissionPromptedFlow.first()
                if (!alreadyPrompted) {
                    coroutineScope.launch {
                        container.preferencesRepository.setNotifPermissionPrompted(true)
                    }
                    autoNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }

        fun navigateTop(route: Any) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        LaunchedEffect(pendingOpenRoute) {
            when (pendingOpenRoute) {
                NotificationHelper.ROUTE_VALUE_PANCHANG -> {
                    navigateTop(RoutePanchang)
                    onConsumePendingRoute()
                }
                NotificationHelper.ROUTE_VALUE_CALENDAR -> {
                    navigateTop(RouteCalendar)
                    onConsumePendingRoute()
                }
                NotificationHelper.ROUTE_VALUE_BBHAGTI -> {
                    bhaktiSubTab = 1
                    navigateTop(RouteBhakti)
                    onConsumePendingRoute()
                }
            }
        }

        val isSecondaryRoute = currentDest?.hasRoute(RouteKundli::class) == true ||
            currentDest?.hasRoute(RouteMuhurat::class) == true ||
            currentDest?.hasRoute(RouteAbout::class) == true ||
            currentDest?.hasRoute(RoutePrivacyPolicy::class) == true ||
            currentDest?.hasRoute(RouteTerms::class) == true

        val animMode = LocalAnimationMode.current
        val navDuration = when (animMode) {
            AnimationMode.DISABLED -> 0
            AnimationMode.REDUCED -> 120
            AnimationMode.FULL -> 220
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(c.background)
        ) {
            val useRail = maxWidth >= 680.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = c.cardSurface,
                        contentColor = c.saffron,
                        modifier = Modifier.windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)
                        )
                    ) {
                        Spacer(Modifier.height(12.dp))
                        primaryTabs.forEach { tab ->
                            val selected = currentDest?.hasRoute(tab.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (hi) tab.labelHi else tab.labelEn,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = c.saffron,
                                    indicatorColor = c.saffron,
                                    unselectedIconColor = c.mutedText,
                                    unselectedTextColor = c.mutedText
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                        HorizontalDivider(color = c.softBorder, modifier = Modifier.padding(vertical = 8.dp).width(44.dp))
                        NavigationRailItem(
                            selected = currentDest?.hasRoute(RouteKundli::class) == true,
                            onClick = { navigateTop(RouteKundli) },
                            icon = { Icon(Icons.Outlined.GridView, contentDescription = "Kundli") },
                            label = { Text(if (hi) "कुण्डली" else "Kundli") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = c.saffron,
                                indicatorColor = c.saffron,
                                unselectedIconColor = c.mutedText,
                                unselectedTextColor = c.mutedText
                            ),
                            modifier = Modifier.testTag("nav_kundli")
                        )
                        NavigationRailItem(
                            selected = currentDest?.hasRoute(RouteMuhurat::class) == true,
                            onClick = { navigateTop(RouteMuhurat) },
                            icon = { Icon(Icons.Outlined.EventAvailable, contentDescription = "Muhurat") },
                            label = { Text(if (hi) "मुहूर्त" else "Muhurat") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = c.saffron,
                                indicatorColor = c.saffron,
                                unselectedIconColor = c.mutedText,
                                unselectedTextColor = c.mutedText
                            ),
                            modifier = Modifier.testTag("nav_muhurat")
                        )
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = c.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        TopAppBar(
                            navigationIcon = {
                                if (isSecondaryRoute) {
                                    IconButton(
                                        onClick = { navController.popBackStack() },
                                        modifier = Modifier.size(48.dp).testTag("topbar_back")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = if (hi) "वापस" else "Back",
                                            tint = c.saffron
                                        )
                                    }
                                }
                            },
                            title = {
                                Column {
                                    Text(
                                        text = if (hi) "दिव्य पंचांग" else "Divya Panchang",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = c.primaryText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (hi) "केसरिया दिव्य • दृक् गणित" else "Saffron Divine • Drik Ganita",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c.goldHighlightText
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = {
                                        val nextMode = if (c.isDark) AppThemeMode.LIGHT else AppThemeMode.DARK
                                        settingsVm.setThemeMode(nextMode)
                                    },
                                    modifier = Modifier.size(48.dp).testTag("topbar_theme_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (c.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                        contentDescription = if (c.isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                                        tint = c.saffron
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = c.background,
                                titleContentColor = c.primaryText
                            )
                        )
                    },
                    bottomBar = {
                        if (!useRail) {
                            FloatingBottomNavBar(
                                tabs = primaryTabs,
                                currentDest = currentDest,
                                hi = hi,
                                onSelectTab = { navigateTop(it) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = RouteHome,
                            enterTransition = { fadeIn(tween(navDuration)) },
                            exitTransition = { fadeOut(tween(navDuration)) },
                            popEnterTransition = { fadeIn(tween(navDuration)) },
                            popExitTransition = { fadeOut(tween(navDuration)) },
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                        ) {
                            composable<RouteHome> {
                                HomeScreen(
                                    state = homeState,
                                    onToggleLanguage = homePanchangVm::toggleLanguage,
                                    onNavigatePanchang = { navigateTop(RoutePanchang) },
                                    onNavigateCalendar = { navigateTop(RouteCalendar) },
                                    onNavigateKundli = { navController.navigate(RouteKundli) { launchSingleTop = true } },
                                    onNavigateMuhurat = { navController.navigate(RouteMuhurat) { launchSingleTop = true } },
                                    onNavigateMantra = {
                                        bhaktiSubTab = 0
                                        navigateTop(RouteBhakti)
                                    },
                                    onNavigateBbhagti = {
                                        bhaktiSubTab = 1
                                        navigateTop(RouteBhakti)
                                    },
                                    onNavigateSettings = { navigateTop(RouteSettings) }
                                )
                            }
                            composable<RoutePanchang> {
                                PanchangScreen(
                                    state = homeState,
                                    onPrevDay = { homePanchangVm.shiftDateBy(-1) },
                                    onNextDay = { homePanchangVm.shiftDateBy(1) },
                                    onToday = homePanchangVm::resetToToday,
                                    onPickDate = homePanchangVm::selectDate,
                                    onOpenSettings = { navigateTop(RouteSettings) }
                                )
                            }
                            composable<RouteCalendar> {
                                CalendarScreen(
                                    state = calState,
                                    onPrevMonth = calendarVm::previousMonth,
                                    onNextMonth = calendarVm::nextMonth,
                                    onSelectYearMonth = calendarVm::setYearMonth,
                                    onShiftYear = calendarVm::shiftYear,
                                    onJumpToday = calendarVm::jumpToToday,
                                    onSelectCategory = calendarVm::selectCategory,
                                    onOpenDayDetail = calendarVm::openDayDetail,
                                    onOpenFestival = calendarVm::openFestivalDetail,
                                    onOpenFullPanchangForDate = { iso ->
                                        val (y, m, d) = com.example.domain.astronomy.DateTimeUtil.parseIsoDate(iso)
                                        homePanchangVm.selectDate(y, m, d)
                                        navigateTop(RoutePanchang)
                                    },
                                    onRunPipeline = { coreOnly -> calendarVm.runAutomatedPipeline(coreOnly) },
                                    onScheduleReminder = calendarVm::scheduleFestivalReminder,
                                    onClearFeedback = calendarVm::clearReminderFeedback
                                )
                            }
                            composable<RouteBhakti> {
                                BhaktiHubScreen(
                                    selectedTab = bhaktiSubTab,
                                    onSelectTab = { bhaktiSubTab = it },
                                    hi = hi,
                                    mantraContent = {
                                        MantraScreen(
                                            state = mantraState,
                                            onSelectCategory = mantraVm::selectCategory,
                                            onToggleFavoritesOnly = mantraVm::toggleFavoritesOnly,
                                            onSearchChange = mantraVm::updateSearch,
                                            onOpenMantra = mantraVm::openMantra,
                                            onToggleFavorite = mantraVm::toggleFavorite,
                                            onSelectRepeatTarget = mantraVm::selectRepeatTarget,
                                            onIncrementJapa = mantraVm::incrementJapa,
                                            onResetJapa = mantraVm::resetJapa,
                                            onToggleRecitation = mantraVm::toggleRecitation
                                        )
                                    },
                                    bbhagtiContent = {
                                        BbhagtiScreen(
                                            state = bbhagtiState,
                                            onRefresh = bbhagtiVm::refreshChannelCatalogue,
                                            onSelectCategory = bbhagtiVm::selectCategory,
                                            onSelectPlaylist = bbhagtiVm::selectPlaylist,
                                            onSearchChange = bbhagtiVm::updateSearch,
                                            onToggleFavorite = bbhagtiVm::toggleFavorite,
                                            onRecordPlay = bbhagtiVm::recordPlay,
                                            onPlayAll = bbhagtiVm::startPlayAll,
                                            onNextInQueue = bbhagtiVm::nextInQueue,
                                            onClearQueue = bbhagtiVm::clearQueue
                                        )
                                    }
                                )
                            }
                            composable<RouteKundli> {
                                BackHandler { navController.popBackStack() }
                                KundliScreen(
                                    state = kundliState,
                                    onGenerateKundli = kundliVm::generateKundli,
                                    onSaveActiveChart = kundliVm::saveActiveChart,
                                    onLoadSaved = kundliVm::loadSavedKundli,
                                    onDeleteSaved = kundliVm::deleteSavedKundli,
                                    onToggleChartStyle = kundliVm::toggleChartStyle,
                                    onComputeGunaMilan = kundliVm::computeGunaMilan,
                                    onClearMessage = kundliVm::clearStatusMessage
                                )
                            }
                            composable<RouteMuhurat> {
                                BackHandler { navController.popBackStack() }
                                MuhuratScreen(
                                    state = muhuratState,
                                    onSelectType = muhuratVm::selectType,
                                    onPrevMonth = muhuratVm::prevMonth,
                                    onNextMonth = muhuratVm::nextMonth
                                )
                            }
                            composable<RouteSettings> {
                                SettingsScreen(
                                    state = settingsState,
                                    onSetLanguage = settingsVm::setLanguage,
                                    onSetThemeMode = settingsVm::setThemeMode,
                                    onSetAnimationMode = settingsVm::setAnimationMode,
                                    onSetLocation = settingsVm::setLocation,
                                    onDetectGpsLocation = settingsVm::detectCoarseLocation,
                                    onSetTradition = settingsVm::setTradition,
                                    onUpdateNotifications = settingsVm::updateNotificationPrefs,
                                    onToggleBbhagtiNotifications = settingsVm::setBbhagtiVideoNotifEnabled,
                                    onSendTestNotification = settingsVm::sendTestNotification,
                                    onCheckBbhagtiVideoNow = settingsVm::checkBbhagtiNewVideoNow,
                                    onAddCustomReminder = settingsVm::addCustomReminder,
                                    onToggleReminder = settingsVm::toggleReminder,
                                    onDeleteReminder = settingsVm::deleteReminder,
                                    onExportBackup = settingsVm::exportBackup,
                                    onImportBackup = settingsVm::importBackup,
                                    onOpenAbout = { navController.navigate(RouteAbout) { launchSingleTop = true } },
                                    onOpenPrivacyPolicy = { navController.navigate(RoutePrivacyPolicy) { launchSingleTop = true } },
                                    onOpenTerms = { navController.navigate(RouteTerms) { launchSingleTop = true } },
                                    onClearStatus = settingsVm::clearStatusMessage
                                )
                            }
                            composable<RouteAbout> {
                                AboutScreen(
                                    lang = lang,
                                    onBack = { navController.popBackStack() },
                                    onOpenPrivacy = { navController.navigate(RoutePrivacyPolicy) { launchSingleTop = true } },
                                    onOpenTerms = { navController.navigate(RouteTerms) { launchSingleTop = true } }
                                )
                            }
                            composable<RoutePrivacyPolicy> {
                                PrivacyPolicyScreen(
                                    lang = lang,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable<RouteTerms> {
                                TermsScreen(
                                    lang = lang,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingBottomNavBar(
    tabs: List<NavTab>,
    currentDest: androidx.navigation.NavDestination?,
    hi: Boolean,
    onSelectTab: (Any) -> Unit
) {
    val c = MaterialTheme.divyaColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .shadow(elevation = 8.dp, shape = RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = c.cardSurface,
            border = BorderStroke(1.dp, c.softBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentDest?.hasRoute(tab.route::class) == true
                    val interactionSource = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (selected) c.saffronSoftBg else Color.Transparent)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(color = c.saffron),
                                onClick = { onSelectTab(tab.route) }
                            )
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag(tab.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.labelEn,
                            tint = if (selected) c.saffron else c.mutedText,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (hi) tab.labelHi else tab.labelEn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) c.saffron else c.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BhaktiHubScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    hi: Boolean,
    mantraContent: @Composable () -> Unit,
    bbhagtiContent: @Composable () -> Unit
) {
    val c = MaterialTheme.divyaColors
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            color = c.secondarySurface,
            border = BorderStroke(1.dp, c.softBorder)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SegmentedBhaktiTab(
                    label = if (hi) "मंत्र एवं आरती" else "Mantra & Aarti",
                    selected = selectedTab == 0,
                    onClick = { onSelectTab(0) },
                    modifier = Modifier.weight(1f).testTag("bhakti_tab_mantra")
                )
                SegmentedBhaktiTab(
                    label = if (hi) "BBHAGTI ज़ोन" else "BBHAGTI Zone",
                    selected = selectedTab == 1,
                    onClick = { onSelectTab(1) },
                    modifier = Modifier.weight(1f).testTag("bhakti_tab_bbhagti")
                )
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            if (selectedTab == 0) mantraContent() else bbhagtiContent()
        }
    }
}

@Composable
private fun SegmentedBhaktiTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) c.cardSurface else Color.Transparent,
        shadowElevation = if (selected && !c.isDark) 2.dp else 0.dp,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) c.saffron else c.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
