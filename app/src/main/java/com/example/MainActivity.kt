package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.data.configureAppCheck
import com.example.ui.AuthUiState
import com.example.ui.TrekGuideViewModel
import com.example.ui.components.TrekGuideEmblem
import com.example.ui.screens.*
import com.example.ui.theme.TrekGuideTheme

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainTabs = listOf(
    BottomNavTab("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab("explore", "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    BottomNavTab("navigation", "Navigate", Icons.Filled.Navigation, Icons.Outlined.Navigation),
    BottomNavTab("community", "Community", Icons.Filled.Groups, Icons.Outlined.Groups),
    BottomNavTab("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val vm: TrekGuideViewModel = viewModel()
            val prefs by vm.appPreferences.collectAsStateWithLifecycle()
            val authState by vm.authState.collectAsStateWithLifecycle()
            val authError by vm.authError.collectAsStateWithLifecycle()
            val snackbarMsg by vm.snackbarMessage.collectAsStateWithLifecycle()

            TrekGuideTheme(darkTheme = prefs.darkMode) {
                val snackbarHostState = remember { SnackbarHostState() }
                LaunchedEffect(snackbarMsg) {
                    snackbarMsg?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        vm.consumeMessage()
                    }
                }

                when (val state = authState) {
                    AuthUiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                TrekGuideEmblem(modifier = Modifier.size(64.dp))
                                CircularProgressIndicator()
                                Text("Loading TrekGuide...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    AuthUiState.SignedOut -> {
                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) }
                        ) { _ ->
                            AuthScreen(
                                errorMessage = authError,
                                onClearError = vm::clearAuthError,
                                onLogin = vm::login,
                                onRegister = vm::register
                            )
                        }
                    }

                    is AuthUiState.SignedIn -> {
                        TrekGuideMainShell(
                            vm = vm,
                            user = state.user,
                            snackbarHostState = snackbarHostState
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrekGuideMainShell(
    vm: TrekGuideViewModel,
    user: com.example.data.UserEntity,
    snackbarHostState: SnackbarHostState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"
    val showChrome = currentRoute in mainTabs.map { it.route }

    val trails by vm.trails.collectAsStateWithLifecycle()
    val guides by vm.guides.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val stats by vm.hikeStats.collectAsStateWithLifecycle()
    val bookings by vm.bookings.collectAsStateWithLifecycle()
    val alerts by vm.emergencyAlerts.collectAsStateWithLifecycle()
    val posts by vm.posts.collectAsStateWithLifecycle()
    val events by vm.events.collectAsStateWithLifecycle()
    val leaderboard by vm.leaderboard.collectAsStateWithLifecycle()
    val savedPlans by vm.savedPlans.collectAsStateWithLifecycle()
    val aiResults by vm.aiResults.collectAsStateWithLifecycle()
    val arUiState by vm.arUiState.collectAsStateWithLifecycle()
    val plannerUiState by vm.plannerUiState.collectAsStateWithLifecycle()
    val trailChecklists by vm.trailChecklists.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val unreadCount by vm.unreadNotificationCount.collectAsStateWithLifecycle()
    val subHistory by vm.subscriptionHistory.collectAsStateWithLifecycle()
    val badges by vm.badges.collectAsStateWithLifecycle()
    val activeNavTrailId by vm.activeNavTrailId.collectAsStateWithLifecycle()
    val wearable by vm.wearableState.collectAsStateWithLifecycle()
    val checkedSafetyIds by vm.checkedSafetyIds.collectAsStateWithLifecycle()
    val prefs by vm.appPreferences.collectAsStateWithLifecycle()
    val selectedWeatherPeak by vm.selectedWeatherPeak.collectAsStateWithLifecycle()
    val weatherState by vm.weatherState.collectAsStateWithLifecycle()

    fun goTop(route: String) {
        navController.navigate(route) {
            if (route in mainTabs.map { it.route }) {
                popUpTo("home") { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && showChrome) {
                NavigationRail(
                    header = { TrekGuideEmblem(modifier = Modifier.padding(top = 12.dp).size(36.dp)) },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(Modifier.height(12.dp))
                    mainTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { goTop(tab.route) },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1, softWrap = false) }
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.padding(bottom = if (showChrome && !useRail) 68.dp else 0.dp)) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showChrome && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            mainTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { goTop(tab.route) },
                                    icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1, softWrap = false) },
                                    modifier = Modifier.testTag("bottom_nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { _ ->
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("home") {
                        HomeScreen(
                            user = user,
                            stats = stats,
                            trails = trails,
                            bookings = bookings,
                            unreadNotifications = unreadCount,
                            selectedWeatherPeak = selectedWeatherPeak,
                            weatherState = weatherState,
                            onSelectWeatherPeak = vm::selectWeatherPeak,
                            onRefreshWeather = { vm.refreshWeather(force = true) },
                            onNavigate = { route -> goTop(route) },
                            onOpenTrail = { id -> navController.navigate("trail_detail/$id") },
                            onToggleFavorite = vm::toggleTrailFavorite
                        )
                    }

                    composable("explore") {
                        ExploreScreen(
                            trails = trails,
                            onOpenTrail = { id -> navController.navigate("trail_detail/$id") },
                            onToggleFavorite = vm::toggleTrailFavorite,
                            onStartNavForTrail = { id ->
                                vm.selectNavTrail(id)
                                goTop("navigation")
                            }
                        )
                    }

                    composable(
                        route = "trail_detail/{trailId}",
                        arguments = listOf(navArgument("trailId") { type = NavType.StringType })
                    ) { entry ->
                        val id = entry.arguments?.getString("trailId") ?: ""
                        val trail = trails.firstOrNull { it.id == id }
                        TrailDetailScreen(
                            trail = trail,
                            checkedItems = trailChecklists[id].orEmpty(),
                            guides = guides,
                            defaultHikerName = user.fullName,
                            onToggleChecklistItem = vm::toggleTrailChecklistItem,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = vm::toggleTrailFavorite,
                            onToggleOffline = vm::toggleTrailOffline,
                            onStartNavigation = { tid ->
                                vm.selectNavTrail(tid)
                                goTop("navigation")
                            },
                            onBookGuide = vm::bookGuide,
                            onViewBookings = { navController.navigate("guides") }
                        )
                    }

                    composable("navigation") {
                        NavigationScreen(
                            trails = trails,
                            selectedTrailId = activeNavTrailId,
                            onSelectTrail = vm::selectNavTrail,
                            onToggleOffline = vm::toggleTrailOffline,
                            onSaveSession = vm::completeHikingSession,
                            onOpenPrayerQibla = { navController.navigate("prayer_qibla") }
                        )
                    }

                    composable("prayer_qibla") {
                        PrayerQiblaScreen(
                            onBack = { navController.popBackStack() },
                            onNotify = vm::showMessage
                        )
                    }

                    composable("community") {
                        CommunityScreen(
                            posts = posts,
                            events = events,
                            leaderboard = leaderboard,
                            trails = trails,
                            currentUserName = user.fullName,
                            observeComments = vm::observeComments,
                            onCreatePost = vm::createPost,
                            onToggleLike = vm::toggleLike,
                            onAddComment = vm::addComment,
                            onToggleJoinEvent = vm::toggleJoinEvent
                        )
                    }

                    composable("profile") {
                        ProfileScreen(
                            user = user,
                            stats = stats,
                            earnedBadgesCount = badges.count { it.isEarned },
                            unreadNotifications = unreadCount,
                            onNavigate = { route -> navController.navigate(route) },
                            onLogout = vm::logout
                        )
                    }

                    composable("safety") {
                        SafetyScreen(
                            user = user,
                            alerts = alerts,
                            wearable = wearable,
                            checkedChecklistIds = checkedSafetyIds,
                            onBack = { navController.popBackStack() },
                            onTriggerSos = vm::triggerSos,
                            onToggleWearable = vm::toggleWearableConnection,
                            onToggleChecklist = vm::toggleSafetyChecklist,
                            onNotify = vm::showMessage
                        )
                    }

                    composable("ar_explorer") {
                        ArExplorerScreen(
                            arUiState = arUiState,
                            onIdentifyBitmap = vm::identifyNatureBitmap,
                            onIdentifyUri = vm::identifyNatureUri,
                            onClearResult = vm::clearArResult,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("planner") {
                        PlannerScreen(
                            plannerUiState = plannerUiState,
                            recommendations = aiResults,
                            savedPlans = savedPlans,
                            guides = guides,
                            defaultHikerName = user.fullName,
                            onBack = { navController.popBackStack() },
                            onGenerate = vm::generateAiPlan,
                            onSavePlan = vm::saveCurrentAiPlan,
                            onDeletePlan = vm::deleteSavedPlan,
                            onOpenTrail = { id -> navController.navigate("trail_detail/$id") },
                            onBookGuide = vm::bookGuide,
                            onViewBookings = { navController.navigate("guides") }
                        )
                    }

                    composable("guides") {
                        GuidesScreen(
                            guides = guides,
                            bookings = bookings,
                            trails = trails,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = vm::toggleGuideFavorite,
                            onBookGuide = vm::bookGuide,
                            onUpdateBookingStatus = vm::updateBookingStatus
                        )
                    }

                    composable("performance") {
                        PerformanceScreen(
                            stats = stats,
                            sessions = sessions,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("achievements") {
                        AchievementsScreen(
                            user = user,
                            badgeProgress = badges,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("history") {
                        HistoryScreen(
                            sessions = sessions,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("subscription") {
                        SubscriptionScreen(
                            user = user,
                            history = subHistory,
                            onBack = { navController.popBackStack() },
                            onSwitchPlan = vm::switchSubscription
                        )
                    }

                    composable("notifications") {
                        NotificationsScreen(
                            notifications = notifications,
                            onBack = { navController.popBackStack() },
                            onMarkRead = vm::markNotificationRead,
                            onMarkAllRead = vm::markAllNotificationsRead
                        )
                    }

                    composable("settings") {
                        SettingsScreen(
                            user = user,
                            prefs = prefs,
                            onBack = { navController.popBackStack() },
                            onUpdateProfile = vm::updateProfile,
                            onChangePassword = vm::changePassword,
                            onToggleDarkMode = vm::setDarkMode,
                            onSelectLanguage = vm::setLanguage,
                            onToggleNotification = vm::setNotificationPref,
                            onToggleShareLocation = vm::setShareLocation,
                            onTogglePublicProfile = vm::setPublicProfile,
                            onLogout = vm::logout
                        )
                    }
                }
            }
        }
    }
}
