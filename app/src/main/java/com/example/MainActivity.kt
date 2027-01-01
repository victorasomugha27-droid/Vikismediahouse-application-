package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.Coil
import coil.ImageLoader
import com.example.ai.configureAppCheck
import com.example.auth.signOutUser
import com.example.data.AppThemeMode
import com.example.data.AudioSource
import com.example.data.BrandCatalog
import com.example.data.CartPersistenceStore
import com.example.data.CommunityFeaturesRepository
import com.example.data.CommunityRepository
import com.example.data.DEFAULT_FAVORITE_TOPICS
import com.example.data.DiscoverRepository
import com.example.data.EditorialDeskRepository
import com.example.data.FootballMatchCenterRepository
import com.example.data.LiveNewsRepository
import com.example.data.LocalDataSaverEnabled
import com.example.data.MatchStatus
import com.example.data.MediaExtractorRepository
import com.example.data.MediaType
import com.example.data.NewsSyncWorker
import com.example.data.NewsroomClient
import com.example.data.NewsroomFeedState
import com.example.data.OfflineBookmarkStore
import com.example.data.PartnerMarketplaceRepository
import com.example.data.ReadingHistoryStore
import com.example.data.ReleasesRepository
import com.example.data.SafetyAndLeaderboardRepository
import com.example.data.SportyScheduleState
import com.example.data.SportyTvRepository
import com.example.data.SportyTvYouTubeRepository
import com.example.data.ThemePreferences
import com.example.data.UiState
import com.example.data.VikisRepository
import com.example.widget.VikisDigestWidget
import com.example.media.AudioPlayerController
import com.example.media.DownloadManagerService
import com.example.media.DownloadStatus
import com.example.media.SpotifyAuthAndClient
import com.example.notifications.BroadcastReminderWorker
import com.example.notifications.MatchReminderWorker
import com.example.notifications.VikisNotificationHelper
import com.example.ui.VikisViewModel
import com.example.ui.components.BrandEmblem
import com.example.ui.components.MiniAudioPlayerBar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AiDeskScreen
import com.example.ui.screens.AudioHubScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunityHubScreen
import com.example.ui.screens.DiscoverWatchScreen
import com.example.ui.screens.DownloaderScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocalPulseSheet
import com.example.ui.screens.MarketplaceCartSheet
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.MoviesScreen
import com.example.ui.screens.NewsroomScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OfflineLibraryScreen
import com.example.ui.screens.PaystackCheckoutSheet
import com.example.ui.screens.SportyTvScreen
import com.example.ui.screens.VikisTvScreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.VikisMediaTheme
import com.example.ui.theme.WarmGold
import com.example.utils.observeIsOnline
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private object AppRoutes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val DOWNLOADER = "downloader"
    const val DOWNLOADS_LIBRARY = "downloads_library"
    const val TV = "tv"
    const val SPORTY_TV = "sporty_tv"
    const val NEWS = "news"
    const val AUDIO_MUSIC = "audio_music"
    const val AUDIO_RADIO = "audio_radio"
    const val MORE = "more"
    const val MOVIES = "movies"
    const val MARKETPLACE = "marketplace"
    const val SERVICES = "services"
    const val JOBS = "jobs"
    const val RADIO_ADS = "radio_ads"
    const val NOTIFICATIONS = "notifications"
    const val ACCOUNT = "account"
    const val AI_DESK = "ai_desk"
    const val SEARCH = "search"
    const val OFFLINE_LIBRARY = "offline_library"
    const val COMMUNITY = "community"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelDestination(AppRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelDestination(AppRoutes.DISCOVER, "Discover", Icons.Filled.Explore, Icons.Outlined.Explore),
    TopLevelDestination(AppRoutes.DOWNLOADER, "Download", Icons.Filled.Download, Icons.Outlined.Download),
    TopLevelDestination(AppRoutes.SPORTY_TV, "Football", Icons.Filled.SportsSoccer, Icons.Outlined.SportsSoccer),
    TopLevelDestination(AppRoutes.NEWS, "News", Icons.Filled.Newspaper, Icons.Outlined.Newspaper)
)

private val railDestinations = listOf(
    TopLevelDestination(AppRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelDestination(AppRoutes.DISCOVER, "Discover", Icons.Filled.Explore, Icons.Outlined.Explore),
    TopLevelDestination(AppRoutes.DOWNLOADER, "Download", Icons.Filled.Download, Icons.Outlined.Download),
    TopLevelDestination(AppRoutes.SPORTY_TV, "Football", Icons.Filled.SportsSoccer, Icons.Outlined.SportsSoccer),
    TopLevelDestination(AppRoutes.NEWS, "News", Icons.Filled.Newspaper, Icons.Outlined.Newspaper),
    TopLevelDestination(AppRoutes.AUDIO_MUSIC, "Audio", Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic),
    TopLevelDestination(AppRoutes.MORE, "More", Icons.Filled.GridView, Icons.Outlined.GridView)
)

private val spotifyCallbackFlow = MutableStateFlow<android.net.Uri?>(null)
private val pendingNotificationRouteFlow = MutableStateFlow<String?>(null)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI, ViewModel, or Firebase call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        VikisNotificationHelper.createNotificationChannels(applicationContext)
        NewsSyncWorker.schedule(applicationContext)
        intent?.data?.takeIf { it.scheme == "vikismedia" && it.host == "spotify-callback" }?.let {
            spotifyCallbackFlow.value = it
        }
        intent?.getStringExtra(VikisNotificationHelper.EXTRA_TARGET_ROUTE)?.takeIf { it.isNotBlank() }?.let {
            pendingNotificationRouteFlow.value = it
        }
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36")
                    .header("Accept", "image/webp,image/png,image/jpeg,image/*,*/*;q=0.8")
                    .build()
                chain.proceed(req)
            }
            .build()
        Coil.setImageLoader(
            ImageLoader.Builder(applicationContext)
                .okHttpClient(okHttp)
                .crossfade(true)
                .respectCacheHeaders(false)
                .build()
        )
        setContent {
            val themePrefs = remember { ThemePreferences(applicationContext) }
            val themeMode by themePrefs.themeMode.collectAsStateWithLifecycle(initialValue = AppThemeMode.SYSTEM)
            val dataSaverEnabled by themePrefs.dataSaverEnabled.collectAsStateWithLifecycle(initialValue = false)
            val onboardingCompleted by themePrefs.onboardingCompleted.collectAsStateWithLifecycle(initialValue = null)
            val favoriteTopics by themePrefs.favoriteTopics.collectAsStateWithLifecycle(initialValue = DEFAULT_FAVORITE_TOPICS)
            val remindedMatchIds by themePrefs.remindedMatchIds.collectAsStateWithLifecycle(initialValue = emptySet())
            val remindedShowIds by themePrefs.remindedShowIds.collectAsStateWithLifecycle(initialValue = emptySet())
            val wifiOnlySync by themePrefs.wifiOnlySync.collectAsStateWithLifecycle(initialValue = true)
            val quietHoursEnabled by themePrefs.quietHoursEnabled.collectAsStateWithLifecycle(initialValue = false)
            val quietStartHour by themePrefs.quietStartHour.collectAsStateWithLifecycle(initialValue = 22)
            val quietEndHour by themePrefs.quietEndHour.collectAsStateWithLifecycle(initialValue = 7)
            val globalReaderTextScale by themePrefs.readerTextScale.collectAsStateWithLifecycle(initialValue = 1.0f)
            LaunchedEffect(wifiOnlySync) {
                NewsSyncWorker.schedule(applicationContext, wifiOnly = wifiOnlySync, replaceExisting = true)
            }
            val useDarkTheme = when (themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            val scope = rememberCoroutineScope()
            VikisMediaTheme(darkTheme = useDarkTheme) {
                CompositionLocalProvider(LocalDataSaverEnabled provides dataSaverEnabled) {
                    VikisMediaRoot(
                        isDarkTheme = useDarkTheme,
                        themeModeLabel = themeMode.label,
                        onToggleTheme = {
                            val next = if (useDarkTheme) AppThemeMode.LIGHT else AppThemeMode.DARK
                            scope.launch { themePrefs.setThemeMode(next) }
                        },
                        dataSaverEnabled = dataSaverEnabled,
                        onToggleDataSaver = {
                            scope.launch { themePrefs.setDataSaverEnabled(!dataSaverEnabled) }
                        },
                        onboardingCompleted = onboardingCompleted,
                        onOnboardingComplete = {
                            scope.launch { themePrefs.setOnboardingCompleted(true) }
                        },
                        favoriteTopics = favoriteTopics,
                        onSaveFavoriteTopics = { topics ->
                            scope.launch { themePrefs.setFavoriteTopics(topics) }
                        },
                        remindedMatchIds = remindedMatchIds,
                        onSetMatchReminded = { matchId, reminded ->
                            scope.launch { themePrefs.setMatchReminded(matchId, reminded) }
                        },
                        remindedShowIds = remindedShowIds,
                        onSetShowReminded = { showId, reminded ->
                            scope.launch { themePrefs.setShowReminded(showId, reminded) }
                        },
                        wifiOnlySync = wifiOnlySync,
                        onSetWifiOnlySync = { enabled ->
                            scope.launch { themePrefs.setWifiOnlySync(enabled) }
                        },
                        quietHoursEnabled = quietHoursEnabled,
                        quietStartHour = quietStartHour,
                        quietEndHour = quietEndHour,
                        onUpdateQuietHours = { enabled, start, end ->
                            scope.launch { themePrefs.setQuietHours(enabled, start, end) }
                        },
                        globalReaderTextScale = globalReaderTextScale,
                        onReaderTextScaleChange = { scale ->
                            scope.launch { themePrefs.setReaderTextScale(scale) }
                        },
                        onClearLocalPrefs = {
                            scope.launch { themePrefs.clearAllLocalPrefs() }
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.data?.takeIf { it.scheme == "vikismedia" && it.host == "spotify-callback" }?.let {
            spotifyCallbackFlow.value = it
        }
        intent.getStringExtra(VikisNotificationHelper.EXTRA_TARGET_ROUTE)?.takeIf { it.isNotBlank() }?.let {
            pendingNotificationRouteFlow.value = it
        }
    }
}

@Composable
private fun VikisMediaRoot(
    isDarkTheme: Boolean,
    themeModeLabel: String,
    onToggleTheme: () -> Unit,
    dataSaverEnabled: Boolean,
    onToggleDataSaver: () -> Unit,
    onboardingCompleted: Boolean?,
    onOnboardingComplete: () -> Unit,
    favoriteTopics: Set<String>,
    onSaveFavoriteTopics: (Set<String>) -> Unit,
    remindedMatchIds: Set<String>,
    onSetMatchReminded: (String, Boolean) -> Unit,
    remindedShowIds: Set<String>,
    onSetShowReminded: (String, Boolean) -> Unit,
    wifiOnlySync: Boolean,
    onSetWifiOnlySync: (Boolean) -> Unit,
    quietHoursEnabled: Boolean,
    quietStartHour: Int,
    quietEndHour: Int,
    onUpdateQuietHours: (Boolean, Int, Int) -> Unit,
    globalReaderTextScale: Float,
    onReaderTextScaleChange: (Float) -> Unit,
    onClearLocalPrefs: () -> Unit
) {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        if (onboardingCompleted == null) {
            Surface(modifier = Modifier.fillMaxSize(), color = ForestGreenDeep) {}
        } else {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                showOnboarding = !onboardingCompleted,
                onOnboardingComplete = onOnboardingComplete
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedVikisShell(
                user = user,
                isDarkTheme = isDarkTheme,
                themeModeLabel = themeModeLabel,
                onToggleTheme = onToggleTheme,
                dataSaverEnabled = dataSaverEnabled,
                onToggleDataSaver = onToggleDataSaver,
                favoriteTopics = favoriteTopics,
                onSaveFavoriteTopics = onSaveFavoriteTopics,
                remindedMatchIds = remindedMatchIds,
                onSetMatchReminded = onSetMatchReminded,
                remindedShowIds = remindedShowIds,
                onSetShowReminded = onSetShowReminded,
                wifiOnlySync = wifiOnlySync,
                onSetWifiOnlySync = onSetWifiOnlySync,
                quietHoursEnabled = quietHoursEnabled,
                quietStartHour = quietStartHour,
                quietEndHour = quietEndHour,
                onUpdateQuietHours = onUpdateQuietHours,
                globalReaderTextScale = globalReaderTextScale,
                onReaderTextScaleChange = onReaderTextScaleChange,
                onClearLocalPrefs = onClearLocalPrefs
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedVikisShell(
    user: FirebaseUser,
    isDarkTheme: Boolean,
    themeModeLabel: String,
    onToggleTheme: () -> Unit,
    dataSaverEnabled: Boolean,
    onToggleDataSaver: () -> Unit,
    favoriteTopics: Set<String>,
    onSaveFavoriteTopics: (Set<String>) -> Unit,
    remindedMatchIds: Set<String>,
    onSetMatchReminded: (String, Boolean) -> Unit,
    remindedShowIds: Set<String>,
    onSetShowReminded: (String, Boolean) -> Unit,
    wifiOnlySync: Boolean,
    onSetWifiOnlySync: (Boolean) -> Unit,
    quietHoursEnabled: Boolean,
    quietStartHour: Int,
    quietEndHour: Int,
    onUpdateQuietHours: (Boolean, Int, Int) -> Unit,
    globalReaderTextScale: Float,
    onReaderTextScaleChange: (Float) -> Unit,
    onClearLocalPrefs: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: VikisViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                VikisViewModel(
                    repository = VikisRepository(db),
                    newsroomClient = NewsroomClient(),
                    liveNewsRepository = LiveNewsRepository(app),
                    sportyTvRepository = SportyTvRepository(app),
                    matchCenterRepository = FootballMatchCenterRepository(app),
                    partnerMarketplaceRepository = PartnerMarketplaceRepository(app),
                    releasesRepository = ReleasesRepository(app),
                    discoverRepository = DiscoverRepository(),
                    mediaExtractorRepository = MediaExtractorRepository(),
                    downloadManagerService = DownloadManagerService(app),
                    editorialDeskRepository = EditorialDeskRepository(app),
                    sportyTvYouTubeRepository = SportyTvYouTubeRepository(),
                    offlineBookmarkStore = OfflineBookmarkStore(app),
                    communityRepository = CommunityRepository(db),
                    featuresRepository = CommunityFeaturesRepository(db),
                    safetyRepository = SafetyAndLeaderboardRepository(db),
                    cartStore = CartPersistenceStore(app),
                    readingHistoryStore = ReadingHistoryStore(app),
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName ?: "Viki Member",
                    initialEmail = user.email,
                    initialPhotoUrl = user.photoUrl?.toString()
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val offlineLibraryState by viewModel.offlineLibraryState.collectAsStateWithLifecycle()
    val enquiriesState by viewModel.enquiriesState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val followsState by viewModel.followsState.collectAsStateWithLifecycle()
    val aiRecordsState by viewModel.aiRecordsState.collectAsStateWithLifecycle()
    val groundedSearchState by viewModel.groundedSearchState.collectAsStateWithLifecycle()
    val selectedDocument by viewModel.selectedDocument.collectAsStateWithLifecycle()
    val docAnalysisState by viewModel.docAnalysisState.collectAsStateWithLifecycle()
    val fcmToken by viewModel.fcmToken.collectAsStateWithLifecycle()
    val fcmSyncedTopics by viewModel.fcmSyncedTopics.collectAsStateWithLifecycle()
    val isSyncingFcm by viewModel.isSyncingFcm.collectAsStateWithLifecycle()
    val fcmStatusNote by viewModel.fcmStatusNote.collectAsStateWithLifecycle()
    val tableState by viewModel.tableState.collectAsStateWithLifecycle()
    val leadersState by viewModel.leadersState.collectAsStateWithLifecycle()
    val matchSummaryState by viewModel.matchSummaryState.collectAsStateWithLifecycle()
    val clubProfileState by viewModel.clubProfileState.collectAsStateWithLifecycle()
    val transferNewsState by viewModel.transferNewsState.collectAsStateWithLifecycle()
    val npflTableState by viewModel.npflTableState.collectAsStateWithLifecycle()
    val npflTeams by viewModel.npflTeams.collectAsStateWithLifecycle()
    val npflNewsState by viewModel.npflNewsState.collectAsStateWithLifecycle()
    val nbaTableState by viewModel.nbaTableState.collectAsStateWithLifecycle()
    val nbaTeams by viewModel.nbaTeams.collectAsStateWithLifecycle()
    val nbaNewsState by viewModel.nbaNewsState.collectAsStateWithLifecycle()
    val selectedLeagueTeams by viewModel.selectedLeagueTeams.collectAsStateWithLifecycle()
    val isLoadingLeagueTeams by viewModel.isLoadingLeagueTeams.collectAsStateWithLifecycle()
    val discoverState by viewModel.discoverState.collectAsStateWithLifecycle()
    val extractionState by viewModel.extractionState.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val autoExportToPhone by viewModel.autoExportToPhone.collectAsStateWithLifecycle()
    val editorialRewrites by viewModel.editorialRewrites.collectAsStateWithLifecycle()
    val sportyTvVideos by viewModel.sportyTvVideos.collectAsStateWithLifecycle()
    val isRefreshingSportyTv by viewModel.isRefreshingSportyTv.collectAsStateWithLifecycle()
    val newsroomState by viewModel.newsroomState.collectAsStateWithLifecycle()
    val sportyScheduleState by viewModel.sportyScheduleState.collectAsStateWithLifecycle()
    val partnerMarketplaceState by viewModel.partnerMarketplaceState.collectAsStateWithLifecycle()
    val liveReleasesState by viewModel.liveReleasesState.collectAsStateWithLifecycle()
    val languageSummaries by viewModel.languageSummaries.collectAsStateWithLifecycle()
    val summaryLoadingKey by viewModel.summaryLoadingKey.collectAsStateWithLifecycle()
    val summaryError by viewModel.summaryError.collectAsStateWithLifecycle()
    val newsTips by viewModel.newsTips.collectAsStateWithLifecycle()
    val myArticleReactions by viewModel.myArticleReactions.collectAsStateWithLifecycle()
    val pollTallies by viewModel.pollTallies.collectAsStateWithLifecycle()
    val activeMatchPrediction by viewModel.activeMatchPrediction.collectAsStateWithLifecycle()
    val briefingTexts by viewModel.briefingTexts.collectAsStateWithLifecycle()
    val briefingLoadingLang by viewModel.briefingLoadingLang.collectAsStateWithLifecycle()
    val briefingError by viewModel.briefingError.collectAsStateWithLifecycle()
    val localPulse by viewModel.localPulse.collectAsStateWithLifecycle()
    val selectedPulseCity by viewModel.selectedPulseCity.collectAsStateWithLifecycle()
    val liveNgStations by viewModel.liveNgStations.collectAsStateWithLifecycle()
    val isLoadingNgStations by viewModel.isLoadingNgStations.collectAsStateWithLifecycle()
    val radioShoutouts by viewModel.radioShoutouts.collectAsStateWithLifecycle()
    val editorialTipQueue by viewModel.editorialTipQueue.collectAsStateWithLifecycle()
    val fuelReports by viewModel.fuelReports.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val activeArticleComments by viewModel.activeArticleComments.collectAsStateWithLifecycle()
    val blockedUsers by viewModel.blockedUsers.collectAsStateWithLifecycle()
    val blockedUserIds by viewModel.blockedUserIds.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val readingHistory by viewModel.readingHistory.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isActionLoading by viewModel.isActionLoading.collectAsStateWithLifecycle()
    var showLocalPulseSheet by remember { mutableStateOf(false) }
    var showCartSheet by remember { mutableStateOf(false) }
    var showPaystackSheet by remember { mutableStateOf(false) }

    LaunchedEffect(newsroomState, sportyScheduleState) {
        val articles = when (val s = newsroomState) {
            is NewsroomFeedState.Loaded -> s.articles
            is NewsroomFeedState.Error -> s.cachedArticles
            NewsroomFeedState.Loading -> emptyList()
        }.filter { !it.isDemoSlot }
        val lead = articles.firstOrNull()
        val matches = when (val ms = sportyScheduleState) {
            is SportyScheduleState.Loaded -> ms.matches
            is SportyScheduleState.Error -> ms.cachedMatches
            SportyScheduleState.Loading -> emptyList()
        }
        val featuredMatch = matches.firstOrNull { it.status == MatchStatus.LIVE }
            ?: matches.firstOrNull { it.isTopGame }
            ?: matches.firstOrNull()
        val scoreLine = featuredMatch?.let { m ->
            val scoreText = if (m.status == MatchStatus.UPCOMING) {
                "vs"
            } else {
                "${m.homeScore}-${m.awayScore}"
            }
            val badge = if (m.status == MatchStatus.LIVE) "LIVE" else m.leagueName.take(12)
            "$badge • ${m.homeAbbr.ifBlank { m.homeTeam.take(3) }} $scoreText ${m.awayAbbr.ifBlank { m.awayTeam.take(3) }}"
        }
        val updatedLabel = lead?.let {
            LiveNewsRepository.formatRelativeDate(it.publishedEpochMs)
        }
        if (lead != null || scoreLine != null) {
            VikisDigestWidget.updateDigest(
                context = context,
                headline = lead?.title,
                updatedLabel = updatedLabel,
                scoreLine = scoreLine
            )
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val follows = (followsState as? UiState.Success)?.data.orEmpty()
    val aiRecords = (aiRecordsState as? UiState.Success)?.data.orEmpty()
    val enquiries = (enquiriesState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val unreadCount = remember(notifications) { notifications.count { !it.read } }
    val activeDownloadsCount = remember(downloads) {
        downloads.count { it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED }
    }

    val spotifyClient = remember(context) { SpotifyAuthAndClient(context) }
    val spotifyState by spotifyClient.state.collectAsStateWithLifecycle()
    val pendingSpotifyUri by spotifyCallbackFlow.collectAsStateWithLifecycle()
    val pendingNotificationRoute by pendingNotificationRouteFlow.collectAsStateWithLifecycle()
    val isOnline by remember(context) { observeIsOnline(context) }
        .collectAsStateWithLifecycle(initialValue = true)

    LaunchedEffect(spotifyClient) {
        spotifyClient.initialize()
    }

    LaunchedEffect(user.uid, profile?.id) {
        viewModel.syncFcmState(context)
    }

    val audioController = remember(context, spotifyClient) {
        AudioPlayerController(
            context = context,
            onFallbackToSpotify = {
                scope.launch {
                    if (spotifyClient.state.value.isConnected) {
                        spotifyClient.playFallbackContext()
                    }
                }
            }
        )
    }
    DisposableEffect(audioController) {
        onDispose { audioController.release() }
    }
    val audioState by audioController.state.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(pendingSpotifyUri) {
        val uri = pendingSpotifyUri ?: return@LaunchedEffect
        val handled = spotifyClient.handleRedirectUri(uri)
        if (handled) {
            spotifyCallbackFlow.value = null
            if (spotifyClient.state.value.isConnected) {
                snackbarHostState.showSnackbar("Spotify account connected.")
            } else {
                spotifyClient.state.value.errorMessage?.let { snackbarHostState.showSnackbar(it) }
            }
        }
    }

    LaunchedEffect(pendingNotificationRoute) {
        val route = pendingNotificationRoute ?: return@LaunchedEffect
        pendingNotificationRouteFlow.value = null
        val allowedTopLevel = setOf(AppRoutes.HOME, AppRoutes.SPORTY_TV, AppRoutes.NEWS)
        if (route in allowedTopLevel) {
            navigateTopLevel(route)
        } else if (route in setOf(
                AppRoutes.TV,
                AppRoutes.AUDIO_RADIO,
                AppRoutes.AUDIO_MUSIC,
                AppRoutes.NOTIFICATIONS,
                AppRoutes.ACCOUNT,
                AppRoutes.AI_DESK,
                AppRoutes.SEARCH,
                AppRoutes.OFFLINE_LIBRARY,
                AppRoutes.COMMUNITY
            )
        ) {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    val isSecondaryScreen = currentRoute in setOf(
        AppRoutes.TV,
        AppRoutes.MOVIES,
        AppRoutes.MARKETPLACE,
        AppRoutes.SERVICES,
        AppRoutes.JOBS,
        AppRoutes.RADIO_ADS,
        AppRoutes.NOTIFICATIONS,
        AppRoutes.ACCOUNT,
        AppRoutes.AUDIO_MUSIC,
        AppRoutes.AUDIO_RADIO,
        AppRoutes.MORE,
        AppRoutes.DOWNLOADS_LIBRARY,
        AppRoutes.AI_DESK,
        AppRoutes.SEARCH,
        AppRoutes.OFFLINE_LIBRARY,
        AppRoutes.COMMUNITY
    )

    val topBarTitle = when (currentRoute) {
        AppRoutes.HOME -> BrandCatalog.BRAND_NAME
        AppRoutes.DISCOVER -> "Discover & Watch"
        AppRoutes.DOWNLOADER -> "Media Downloader"
        AppRoutes.DOWNLOADS_LIBRARY -> "In-App Downloads"
        AppRoutes.AI_DESK -> "AI Research & Docs"
        AppRoutes.SEARCH -> "Search Hub"
        AppRoutes.OFFLINE_LIBRARY -> "Offline Library"
        AppRoutes.COMMUNITY -> "Polls & News Tips"
        AppRoutes.TV -> "Viki’s TV"
        AppRoutes.SPORTY_TV -> "Football & Sports"
        AppRoutes.NEWS -> "News Hub"
        AppRoutes.AUDIO_MUSIC -> "Music Lounge & Radio"
        AppRoutes.AUDIO_RADIO -> "Radio Stations"
        AppRoutes.MORE -> "More Desks"
        AppRoutes.MOVIES -> "Movies & Videos"
        AppRoutes.MARKETPLACE -> "Marketplace"
        AppRoutes.SERVICES -> "Service Place"
        AppRoutes.JOBS -> "Job Offers"
        AppRoutes.RADIO_ADS -> "Radio Adverts"
        AppRoutes.NOTIFICATIONS -> "Notifications"
        AppRoutes.ACCOUNT -> "Account & Settings"
        else -> BrandCatalog.BRAND_NAME
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ForestGreen,
                        titleContentColor = IvoryBright,
                        navigationIconContentColor = WarmGold,
                        actionIconContentColor = WarmGold
                    ),
                    navigationIcon = {
                        if (isSecondaryScreen) {
                            IconButton(
                                onClick = { navController.popBackStack() },
                                modifier = Modifier.testTag("top_bar_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.padding(start = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BrandEmblem(size = 40.dp)
                            }
                        }
                    },
                    title = {
                        Text(
                            text = topBarTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            maxLines = 1
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { navController.navigate(AppRoutes.SEARCH) { launchSingleTop = true } },
                            modifier = Modifier.testTag("top_bar_search")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search news, movies and music",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = { navController.navigate(AppRoutes.AI_DESK) { launchSingleTop = true } },
                            modifier = Modifier.testTag("top_bar_ai_desk")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Open AI Search & Document Analyzer",
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        IconButton(
                            onClick = { navController.navigate(AppRoutes.MORE) },
                            modifier = Modifier.testTag("top_bar_more")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GridView,
                                contentDescription = "More desks (Audio, Radio, Marketplace, Account)",
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        IconButton(
                            onClick = { navController.navigate(AppRoutes.NOTIFICATIONS) },
                            modifier = Modifier.testTag("top_bar_notifications")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge(containerColor = WarmGold, contentColor = ForestGreenDeep) {
                                            Text(unreadCount.coerceAtMost(9).toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Notifications",
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                Column {
                    val showMiniBar = (audioState.currentTrack != null || audioState.activeSource == AudioSource.SPOTIFY_FALLBACK) &&
                        currentRoute != AppRoutes.AUDIO_MUSIC
                    if (showMiniBar) {
                        MiniAudioPlayerBar(
                            audioState = audioState,
                            onTogglePlayPause = {
                                if (audioState.activeSource == AudioSource.SPOTIFY_FALLBACK) {
                                    scope.launch { spotifyClient.togglePlayPause() }
                                } else {
                                    audioController.togglePlayPause()
                                }
                            },
                            onNext = {
                                if (audioState.activeSource == AudioSource.SPOTIFY_FALLBACK) {
                                    scope.launch { spotifyClient.skipNext() }
                                } else {
                                    audioController.playNext()
                                }
                            },
                            onClose = { audioController.stop() },
                            onOpenPlayer = { navigateTopLevel(AppRoutes.AUDIO_MUSIC) }
                        )
                    }
                    if (!useNavRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 3.dp
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route ||
                                    (dest.route == AppRoutes.AUDIO_MUSIC && currentRoute == AppRoutes.AUDIO_RADIO)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ForestGreenDeep,
                                        selectedTextColor = ForestGreen,
                                        indicatorColor = WarmGold
                                    ),
                                    modifier = Modifier.testTag("nav_bottom_${dest.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = MaterialTheme.colorScheme.background
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ) {
                            Spacer(modifier = Modifier.size(12.dp))
                            railDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route ||
                                    (dest.route == AppRoutes.AUDIO_MUSIC && currentRoute == AppRoutes.AUDIO_RADIO)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ForestGreenDeep,
                                        selectedTextColor = ForestGreen,
                                        indicatorColor = WarmGold
                                    )
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!isOnline && currentRoute != AppRoutes.OFFLINE_LIBRARY) {
                            Surface(
                                color = StatusAmber.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("global_offline_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CloudOff,
                                            contentDescription = "Offline",
                                            tint = StatusAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "You’re offline. Showing cached & saved items.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    TextButton(
                                        onClick = { navController.navigate(AppRoutes.OFFLINE_LIBRARY) { launchSingleTop = true } }
                                    ) {
                                        Text(
                                            text = "Offline Library",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ForestGreen
                                        )
                                    }
                                }
                            }
                        }
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            NavHost(
                            navController = navController,
                            startDestination = AppRoutes.HOME,
                            modifier = Modifier.widthIn(max = 1120.dp)
                        ) {
                            composable(AppRoutes.HOME) {
                                HomeScreen(
                                    profileState = profileState,
                                    bookmarksState = bookmarksState,
                                    newsroomState = newsroomState,
                                    sportyScheduleState = sportyScheduleState,
                                    unreadCount = unreadCount,
                                    isActionLoading = isActionLoading,
                                    onStartTrial = { viewModel.activateFreeTrial() },
                                    onNavigateTv = { navController.navigate(AppRoutes.TV) },
                                    onNavigateMusic = { navigateTopLevel(AppRoutes.AUDIO_MUSIC) },
                                    onNavigateNews = { navigateTopLevel(AppRoutes.NEWS) },
                                    onNavigateRadio = { navController.navigate(AppRoutes.AUDIO_RADIO) },
                                    onNavigateMovies = { navController.navigate(AppRoutes.MOVIES) },
                                    onNavigateSporty = { navigateTopLevel(AppRoutes.SPORTY_TV) },
                                    onNavigateMarketplace = { navController.navigate(AppRoutes.MARKETPLACE) },
                                    onNavigateServices = { navController.navigate(AppRoutes.SERVICES) },
                                    onNavigateJobs = { navController.navigate(AppRoutes.JOBS) },
                                    onNavigateRadioAds = { navController.navigate(AppRoutes.RADIO_ADS) },
                                    onNavigateNotifications = { navController.navigate(AppRoutes.NOTIFICATIONS) },
                                    onNavigateAccount = { navController.navigate(AppRoutes.ACCOUNT) },
                                    onNavigateAiDesk = { navController.navigate(AppRoutes.AI_DESK) },
                                    onNavigateSearch = { navController.navigate(AppRoutes.SEARCH) },
                                    onNavigateOfflineLibrary = { navController.navigate(AppRoutes.OFFLINE_LIBRARY) },
                                    onNavigateCommunity = { navController.navigate(AppRoutes.COMMUNITY) },
                                    favoriteTopics = favoriteTopics,
                                    onSaveFavoriteTopics = onSaveFavoriteTopics,
                                    briefingTexts = briefingTexts,
                                    briefingLoadingLang = briefingLoadingLang,
                                    briefingError = briefingError,
                                    onGenerateMorningBriefing = { headlines, topics, lang ->
                                        viewModel.generateMorningBriefing(headlines, topics, lang)
                                    },
                                    localPulse = localPulse,
                                    onOpenLocalPulse = { showLocalPulseSheet = true }
                                )
                            }
                            composable(AppRoutes.COMMUNITY) {
                                CommunityHubScreen(
                                    pollTallies = pollTallies,
                                    newsTips = newsTips,
                                    isActionLoading = isActionLoading,
                                    onVotePoll = { pollId, optionIndex ->
                                        viewModel.voteOnPoll(pollId, optionIndex)
                                    },
                                    onSubmitNewsTip = { headline, location, category, details, phone, photoName, done ->
                                        viewModel.submitNewsTip(headline, location, category, details, phone, photoName, done)
                                    },
                                    onDeleteNewsTip = { tipId -> viewModel.deleteNewsTip(tipId) },
                                    editorialQueue = editorialTipQueue,
                                    onUpdateQueueStatus = { tipId, status -> viewModel.updateEditorialTipStatus(tipId, status) },
                                    currentUserId = user.uid,
                                    blockedUserIds = blockedUserIds,
                                    onBlockUser = { uid, name -> viewModel.blockUser(uid, name) },
                                    onReportTip = { tipId, reportedUid, reason, snippet ->
                                        viewModel.reportContent("EDITORIAL_TIP", tipId, reportedUid, reason, snippet)
                                    }
                                )
                            }
                            composable(AppRoutes.OFFLINE_LIBRARY) {
                                OfflineLibraryScreen(
                                    offlineState = offlineLibraryState,
                                    onRemoveArticle = { viewModel.removeOfflineArticle(it) },
                                    onRemoveMovie = { viewModel.removeOfflineMovie(it) },
                                    onRetryMovie = { viewModel.retryOfflineMovie(it) },
                                    onClearAll = { viewModel.clearAllOfflineBookmarks() },
                                    wifiOnlySync = wifiOnlySync,
                                    onToggleWifiOnlySync = onSetWifiOnlySync
                                )
                            }
                            composable(AppRoutes.SEARCH) {
                                GlobalSearchScreen(
                                    newsroomState = newsroomState,
                                    liveFilms = liveReleasesState.films,
                                    liveSongs = liveReleasesState.songs,
                                    bookmarks = bookmarks,
                                    audioState = audioState,
                                    onPlayTrack = { track, queue -> audioController.playTrack(track, queue) },
                                    onToggleBookmark = { id, type, title, sub, saved ->
                                        viewModel.toggleBookmark(id, type, title, sub, saved)
                                    },
                                    onToggleArticleOffline = { article, saved ->
                                        viewModel.toggleArticleBookmarkOffline(article, saved)
                                    },
                                    onToggleMovieOffline = { item, saved ->
                                        viewModel.toggleMovieBookmarkOffline(item, saved)
                                    },
                                    onToggleFilmOffline = { film, saved ->
                                        viewModel.toggleFilmBookmarkOffline(film, saved)
                                    }
                                )
                            }
                            composable(AppRoutes.AI_DESK) {
                                AiDeskScreen(
                                    searchState = groundedSearchState,
                                    selectedDocument = selectedDocument,
                                    docState = docAnalysisState,
                                    savedRecords = aiRecords,
                                    onRunSearch = { viewModel.runGroundedSearch(it) },
                                    onSaveSearchResult = { viewModel.saveSearchResultToCloud(it) },
                                    onDocumentUriPicked = { uri -> viewModel.loadDocumentFromUri(context, uri) },
                                    onClearDocument = { viewModel.clearSelectedDocument() },
                                    onAnalyzeDocument = { mode, question ->
                                        viewModel.analyzeSelectedDocument(mode, question)
                                    },
                                    onSaveDocResult = { viewModel.saveDocResultToCloud(it) },
                                    onDeleteSavedRecord = { viewModel.deleteAiRecord(it) }
                                )
                            }
                            composable(AppRoutes.DISCOVER) {
                                DiscoverWatchScreen(
                                    discoverState = discoverState,
                                    sportyScheduleState = sportyScheduleState,
                                    activeDownloadsCount = activeDownloadsCount,
                                    onSearch = { viewModel.searchDiscover(it) },
                                    onDownloadItem = { title, url, mime, quality ->
                                        viewModel.enqueueDownload(title, url, mime, quality)
                                    },
                                    onOpenDownloadsLibrary = {
                                        navController.navigate(AppRoutes.DOWNLOADS_LIBRARY)
                                    },
                                    onOpenFootballHub = { navigateTopLevel(AppRoutes.SPORTY_TV) }
                                )
                            }
                            composable(AppRoutes.DOWNLOADER) {
                                DownloaderScreen(
                                    initialTab = 0,
                                    extractionState = extractionState,
                                    downloads = downloads,
                                    isBackendConfigured = viewModel.isExtractorBackendConfigured,
                                    onExtractUrl = { viewModel.extractMediaUrl(it) },
                                    onStartDownload = { title, url, mime, quality ->
                                        viewModel.enqueueDownload(title, url, mime, quality)
                                    },
                                    onPauseDownload = { viewModel.pauseDownload(it) },
                                    onResumeDownload = { viewModel.resumeDownload(it) },
                                    onRetryDownload = { viewModel.retryDownload(it) },
                                    onDeleteDownload = { viewModel.deleteDownload(it) },
                                    onExportToGallery = { viewModel.exportDownloadToGallery(it) },
                                    autoExportToPhone = autoExportToPhone,
                                    onToggleAutoExportToPhone = { viewModel.setAutoExportToPhone(it) }
                                )
                            }
                            composable(AppRoutes.DOWNLOADS_LIBRARY) {
                                DownloaderScreen(
                                    initialTab = 2,
                                    extractionState = extractionState,
                                    downloads = downloads,
                                    isBackendConfigured = viewModel.isExtractorBackendConfigured,
                                    onExtractUrl = { viewModel.extractMediaUrl(it) },
                                    onStartDownload = { title, url, mime, quality ->
                                        viewModel.enqueueDownload(title, url, mime, quality)
                                    },
                                    onPauseDownload = { viewModel.pauseDownload(it) },
                                    onResumeDownload = { viewModel.resumeDownload(it) },
                                    onRetryDownload = { viewModel.retryDownload(it) },
                                    onDeleteDownload = { viewModel.deleteDownload(it) },
                                    onExportToGallery = { viewModel.exportDownloadToGallery(it) },
                                    autoExportToPhone = autoExportToPhone,
                                    onToggleAutoExportToPhone = { viewModel.setAutoExportToPhone(it) }
                                )
                            }
                            composable(AppRoutes.SPORTY_TV) {
                                SportyTvScreen(
                                    scheduleState = sportyScheduleState,
                                    tableState = tableState,
                                    leadersState = leadersState,
                                    matchSummaryState = matchSummaryState,
                                    clubProfileState = clubProfileState,
                                    transferNewsState = transferNewsState,
                                    npflTableState = npflTableState,
                                    npflTeams = npflTeams,
                                    npflNewsState = npflNewsState,
                                    nbaTableState = nbaTableState,
                                    nbaTeams = nbaTeams,
                                    nbaNewsState = nbaNewsState,
                                    follows = follows,
                                    selectedLeagueTeams = selectedLeagueTeams,
                                    isLoadingLeagueTeams = isLoadingLeagueTeams,
                                    onRefresh = { viewModel.refreshSportySchedule() },
                                    onRefreshTransfers = { viewModel.refreshTransferNews() },
                                    onRefreshNpfl = { viewModel.refreshNpflHub() },
                                    onRefreshNba = { viewModel.refreshNbaHub() },
                                    onLoadTable = { viewModel.loadLeagueTable(it) },
                                    onLoadLeaders = { viewModel.loadLeagueLeaders(it) },
                                    onLoadLeagueTeams = { viewModel.loadLeagueTeams(it) },
                                    onLoadMatchSummary = { viewModel.loadMatchSummary(it) },
                                    onDismissMatchSummary = { viewModel.clearMatchSummary() },
                                    onOpenClubProfile = { comp, teamId, teamName, logoUrl ->
                                        viewModel.loadClubProfile(comp, teamId, teamName, logoUrl)
                                    },
                                    onDismissClubProfile = { viewModel.clearClubProfile() },
                                    onToggleFollow = { id, type, sport, name, sub, logo, currentlyFollowed ->
                                        viewModel.toggleFollow(id, type, sport, name, sub, logo, currentlyFollowed)
                                    },
                                    remindedMatchIds = remindedMatchIds,
                                    onToggleMatchReminder = { match ->
                                        val already = remindedMatchIds.contains(match.id)
                                        if (already) {
                                            MatchReminderWorker.cancel(context, match.id)
                                            onSetMatchReminded(match.id, false)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Kickoff reminder removed.")
                                            }
                                        } else {
                                            MatchReminderWorker.schedule(
                                                context = context,
                                                matchId = match.id,
                                                homeTeam = match.homeTeam,
                                                awayTeam = match.awayTeam,
                                                leagueName = match.leagueName,
                                                kickoffUtcMs = match.kickoffUtcMs
                                            )
                                            onSetMatchReminded(match.id, true)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Reminder set for 15 min before ${match.homeAbbr} vs ${match.awayAbbr}.")
                                            }
                                        }
                                    },
                                    matchPrediction = activeMatchPrediction,
                                    onLoadMatchPrediction = { viewModel.loadMatchPrediction(it) },
                                    onDismissMatchPrediction = { viewModel.clearMatchPrediction() },
                                    onSubmitMatchPrediction = { matchId, pick ->
                                        viewModel.submitMatchPrediction(matchId, pick)
                                    },
                                    leaderboard = leaderboard,
                                    currentUserId = user.uid
                                )
                            }
                            composable(AppRoutes.TV) {
                                VikisTvScreen(
                                    bookmarks = bookmarks,
                                    onToggleBookmark = { item, saved ->
                                        viewModel.toggleBookmark(item.id, item.type, item.title, item.subtitle, saved)
                                    },
                                    sportyTvVideos = sportyTvVideos,
                                    isRefreshingSportyTv = isRefreshingSportyTv,
                                    onRefreshSportyTv = { viewModel.refreshSportyTvVideos() }
                                )
                            }
                            composable(AppRoutes.AUDIO_MUSIC) {
                                AudioHubScreen(
                                    initialTab = 0,
                                    bookmarks = bookmarks,
                                    audioState = audioState,
                                    spotifyState = spotifyState,
                                    onPlayTrack = { track, queue -> audioController.playTrack(track, queue) },
                                    onTogglePlayPause = {
                                        if (audioState.activeSource == AudioSource.SPOTIFY_FALLBACK) {
                                            scope.launch {
                                                spotifyClient.togglePlayPause().onFailure {
                                                    snackbarHostState.showSnackbar(it.localizedMessage ?: "Use the embedded Spotify player below.")
                                                }
                                            }
                                        } else {
                                            audioController.togglePlayPause()
                                        }
                                    },
                                    onNextTrack = {
                                        if (audioState.activeSource == AudioSource.SPOTIFY_FALLBACK) {
                                            scope.launch { spotifyClient.skipNext() }
                                        } else {
                                            audioController.playNext()
                                        }
                                    },
                                    onPreviousTrack = {
                                        if (audioState.activeSource == AudioSource.SPOTIFY_FALLBACK) {
                                            scope.launch { spotifyClient.skipPrevious() }
                                        } else {
                                            audioController.playPrevious()
                                        }
                                    },
                                    onSeekTo = { audioController.seekTo(it) },
                                    onVolumeChange = { vol ->
                                        audioController.setVolume(vol)
                                        if (audioState.activeSource == AudioSource.SPOTIFY_FALLBACK) {
                                            scope.launch { spotifyClient.setVolumePercent((vol * 100).toInt()) }
                                        }
                                    },
                                    onSwitchToSpotifyFallback = {
                                        audioController.switchToSpotifyFallback("Switched to Spotify fallback player.")
                                    },
                                    onReturnToPrimary = { audioController.returnToPrimarySource() },
                                    onConnectSpotify = {
                                        scope.launch {
                                            spotifyClient.buildAuthorizeIntent()
                                                .onSuccess { intent -> context.startActivity(intent) }
                                                .onFailure { snackbarHostState.showSnackbar(it.localizedMessage ?: "Spotify sign-in requires SPOTIFY_CLIENT_ID.") }
                                        }
                                    },
                                    onDisconnectSpotify = {
                                        scope.launch {
                                            spotifyClient.disconnect()
                                            snackbarHostState.showSnackbar("Spotify account disconnected.")
                                        }
                                    },
                                    onToggleBookmark = { item, saved ->
                                        viewModel.toggleBookmark(item.id, item.type, item.title, item.subtitle, saved)
                                    },
                                    liveSongs = liveReleasesState.songs,
                                    isRefreshingReleases = liveReleasesState.isRefreshing,
                                    onRefreshReleases = { viewModel.refreshReleases() },
                                    onSetSleepTimer = { audioController.setSleepTimer(it) },
                                    liveNgStations = liveNgStations,
                                    isLoadingNgStations = isLoadingNgStations,
                                    onRefreshNgStations = { viewModel.refreshNgRadioStations() },
                                    remindedShowIds = remindedShowIds,
                                    onToggleShowReminder = { show ->
                                        val already = remindedShowIds.contains(show.id)
                                        if (already) {
                                            BroadcastReminderWorker.cancel(context, show.id)
                                            onSetShowReminded(show.id, false)
                                            scope.launch { snackbarHostState.showSnackbar("Show reminder removed.") }
                                        } else {
                                            BroadcastReminderWorker.schedule(
                                                context = context,
                                                showId = show.id,
                                                showTitle = show.title,
                                                stationName = show.station,
                                                startEpochMs = show.nextStartEpochMs()
                                            )
                                            onSetShowReminded(show.id, true)
                                            scope.launch { snackbarHostState.showSnackbar("Alert set 10 min before ${show.title}.") }
                                        }
                                    },
                                    radioShoutouts = radioShoutouts,
                                    currentUserId = user.uid,
                                    onSubmitShoutout = { type, station, msg -> viewModel.submitRadioShoutout(type, station, msg) },
                                    onDeleteShoutout = { viewModel.deleteRadioShoutout(it) },
                                    blockedUserIds = blockedUserIds,
                                    onBlockUser = { uid, name -> viewModel.blockUser(uid, name) },
                                    onReportShoutout = { sid, reportedUid, reason, snippet ->
                                        viewModel.reportContent("SHOUTOUT", sid, reportedUid, reason, snippet)
                                    }
                                )
                            }
                            composable(AppRoutes.AUDIO_RADIO) {
                                AudioHubScreen(
                                    initialTab = 1,
                                    bookmarks = bookmarks,
                                    audioState = audioState,
                                    spotifyState = spotifyState,
                                    onPlayTrack = { track, queue -> audioController.playTrack(track, queue) },
                                    onTogglePlayPause = { audioController.togglePlayPause() },
                                    onNextTrack = { audioController.playNext() },
                                    onPreviousTrack = { audioController.playPrevious() },
                                    onSeekTo = { audioController.seekTo(it) },
                                    onVolumeChange = { audioController.setVolume(it) },
                                    onSwitchToSpotifyFallback = {
                                        audioController.switchToSpotifyFallback("Switched to Spotify fallback player.")
                                    },
                                    onReturnToPrimary = { audioController.returnToPrimarySource() },
                                    onConnectSpotify = {
                                        scope.launch {
                                            spotifyClient.buildAuthorizeIntent()
                                                .onSuccess { intent -> context.startActivity(intent) }
                                                .onFailure { snackbarHostState.showSnackbar(it.localizedMessage ?: "Spotify sign-in requires SPOTIFY_CLIENT_ID.") }
                                        }
                                    },
                                    onDisconnectSpotify = {
                                        scope.launch { spotifyClient.disconnect() }
                                    },
                                    onToggleBookmark = { item, saved ->
                                        viewModel.toggleBookmark(item.id, item.type, item.title, item.subtitle, saved)
                                    },
                                    onSetSleepTimer = { audioController.setSleepTimer(it) },
                                    liveNgStations = liveNgStations,
                                    isLoadingNgStations = isLoadingNgStations,
                                    onRefreshNgStations = { viewModel.refreshNgRadioStations() },
                                    remindedShowIds = remindedShowIds,
                                    onToggleShowReminder = { show ->
                                        val already = remindedShowIds.contains(show.id)
                                        if (already) {
                                            BroadcastReminderWorker.cancel(context, show.id)
                                            onSetShowReminded(show.id, false)
                                            scope.launch { snackbarHostState.showSnackbar("Show reminder removed.") }
                                        } else {
                                            BroadcastReminderWorker.schedule(
                                                context = context,
                                                showId = show.id,
                                                showTitle = show.title,
                                                stationName = show.station,
                                                startEpochMs = show.nextStartEpochMs()
                                            )
                                            onSetShowReminded(show.id, true)
                                            scope.launch { snackbarHostState.showSnackbar("Alert set 10 min before ${show.title}.") }
                                        }
                                    },
                                    radioShoutouts = radioShoutouts,
                                    currentUserId = user.uid,
                                    onSubmitShoutout = { type, station, msg -> viewModel.submitRadioShoutout(type, station, msg) },
                                    onDeleteShoutout = { viewModel.deleteRadioShoutout(it) },
                                    blockedUserIds = blockedUserIds,
                                    onBlockUser = { uid, name -> viewModel.blockUser(uid, name) },
                                    onReportShoutout = { sid, reportedUid, reason, snippet ->
                                        viewModel.reportContent("SHOUTOUT", sid, reportedUid, reason, snippet)
                                    }
                                )
                            }
                            composable(AppRoutes.NEWS) {
                                NewsroomScreen(
                                    newsroomState = newsroomState,
                                    bookmarks = bookmarks,
                                    editorialRewrites = editorialRewrites,
                                    onPublishRewrite = { viewModel.publishEditorialRewrite(it) },
                                    onRefresh = { viewModel.refreshNewsroom() },
                                    onToggleArticleBookmark = { article, saved ->
                                        viewModel.toggleArticleBookmarkOffline(article, saved)
                                    },
                                    offlineArticleIds = offlineLibraryState.articleIds,
                                    onOpenOfflineLibrary = { navController.navigate(AppRoutes.OFFLINE_LIBRARY) },
                                    languageSummaries = languageSummaries,
                                    summaryLoadingKey = summaryLoadingKey,
                                    summaryError = summaryError,
                                    onRequestLanguageSummary = { article, lang ->
                                        viewModel.generateArticleSummary(article, lang)
                                    },
                                    myArticleReactions = myArticleReactions,
                                    onToggleReaction = { articleId, reaction ->
                                        viewModel.toggleArticleReaction(articleId, reaction)
                                    },
                                    onOpenCommunity = { navController.navigate(AppRoutes.COMMUNITY) },
                                    articleComments = activeArticleComments,
                                    currentUserId = user.uid,
                                    onLoadArticleComments = { viewModel.loadArticleComments(it) },
                                    onClearArticleComments = { viewModel.clearArticleComments() },
                                    onPostArticleComment = { articleId, body -> viewModel.postArticleComment(articleId, body) },
                                    onDeleteArticleComment = { articleId, commentId -> viewModel.deleteArticleComment(articleId, commentId) },
                                    blockedUserIds = blockedUserIds,
                                    onBlockUser = { uid, name -> viewModel.blockUser(uid, name) },
                                    onReportComment = { cid, reportedUid, reason, snippet ->
                                        viewModel.reportContent("COMMENT", cid, reportedUid, reason, snippet)
                                    },
                                    readingHistory = readingHistory,
                                    onRecordArticleRead = { art -> viewModel.recordArticleRead(art) },
                                    onClearReadingHistory = { viewModel.clearReadingHistory() },
                                    globalReaderTextScale = globalReaderTextScale,
                                    onReaderTextScaleChange = onReaderTextScaleChange
                                )
                            }
                            composable(AppRoutes.MOVIES) {
                                MoviesScreen(
                                    bookmarks = bookmarks,
                                    onToggleBookmark = { item, saved ->
                                        viewModel.toggleMovieBookmarkOffline(item, saved)
                                    },
                                    liveFilms = liveReleasesState.films,
                                    isRefreshingReleases = liveReleasesState.isRefreshing,
                                    onRefreshReleases = { viewModel.refreshReleases() },
                                    offlineMovies = offlineLibraryState.movies,
                                    onToggleFilmBookmark = { film, saved ->
                                        viewModel.toggleFilmBookmarkOffline(film, saved)
                                    },
                                    onOpenOfflineLibrary = { navController.navigate(AppRoutes.OFFLINE_LIBRARY) }
                                )
                            }
                            val renderCommerceHub: @Composable (Int) -> Unit = { startTab ->
                                MarketplaceScreen(
                                    initialTab = startTab,
                                    partnerState = partnerMarketplaceState,
                                    bookmarks = bookmarks,
                                    enquiries = enquiries,
                                    isActionLoading = isActionLoading,
                                    onRefreshPartnerGoods = { viewModel.refreshPartnerMarketplace() },
                                    onToggleProductBookmark = { product, saved ->
                                        viewModel.toggleBookmark(
                                            mediaId = product.id,
                                            mediaType = MediaType.SERVICE,
                                            title = product.name,
                                            subtitle = "${product.store.displayName} • ${PartnerMarketplaceRepository.formatNaira(product.priceNgn)}",
                                            currentlySaved = saved
                                        )
                                    },
                                    onToggleJobBookmark = { job, saved ->
                                        viewModel.toggleBookmark(
                                            mediaId = job.id,
                                            mediaType = MediaType.SERVICE,
                                            title = job.title,
                                            subtitle = "${job.company} • ${job.location}",
                                            currentlySaved = saved
                                        )
                                    },
                                    onSubmitEnquiry = { cat, title, details, phone, done ->
                                        viewModel.submitEnquiry(cat, title, details, phone, done)
                                    },
                                    cartCount = cartItems.sumOf { it.quantity },
                                    onAddToCart = { product, size -> viewModel.addToCart(product, size) },
                                    onOpenCart = { showCartSheet = true }
                                )
                            }
                            composable(AppRoutes.MARKETPLACE) { renderCommerceHub(0) }
                            composable(AppRoutes.SERVICES) { renderCommerceHub(1) }
                            composable(AppRoutes.JOBS) { renderCommerceHub(2) }
                            composable(AppRoutes.RADIO_ADS) { renderCommerceHub(3) }
                            composable(AppRoutes.NOTIFICATIONS) {
                                NotificationsScreen(
                                    notificationsState = notificationsState,
                                    profile = profile,
                                    isActionLoading = isActionLoading,
                                    onLoadLatestDigest = { viewModel.loadLatestDigest() },
                                    onToggleRead = { id, read -> viewModel.toggleNotificationRead(id, read) },
                                    onDeleteNotification = { id -> viewModel.deleteNotification(id) },
                                    onUpdatePreferences = { tv, news, radio, mem, sports ->
                                        viewModel.updatePreferences(tv, news, radio, mem, sports, context)
                                    },
                                    fcmToken = fcmToken,
                                    fcmSyncedTopics = fcmSyncedTopics,
                                    isSyncingFcm = isSyncingFcm,
                                    fcmStatusNote = fcmStatusNote,
                                    onRefreshFcmToken = { viewModel.syncFcmState(context, forceRefreshToken = true) },
                                    quietHoursEnabled = quietHoursEnabled,
                                    quietStartHour = quietStartHour,
                                    quietEndHour = quietEndHour,
                                    onUpdateQuietHours = onUpdateQuietHours
                                )
                            }
                            composable(AppRoutes.ACCOUNT) {
                                AccountScreen(
                                    profileState = profileState,
                                    bookmarks = bookmarks,
                                    follows = follows,
                                    enquiries = enquiries,
                                    unreadCount = unreadCount,
                                    isActionLoading = isActionLoading,
                                    onStartTrial = { viewModel.activateFreeTrial() },
                                    onLogPaymentEnquiry = {
                                        viewModel.logPaymentEnquiry(
                                            note = "Member tapped Subscribe — WhatsApp Enquiry for ₦2,000/month plan.",
                                            contactPhone = null
                                        )
                                    },
                                    onSaveProfileSettings = { name, bio, region, tv, news, radio, mem, sports ->
                                        viewModel.updateProfileSettings(
                                            displayName = name,
                                            bio = bio,
                                            homeRegion = region,
                                            prefTvAlerts = tv,
                                            prefNewsAlerts = news,
                                            prefRadioAlerts = radio,
                                            prefMembershipAlerts = mem,
                                            prefSportsAlerts = sports
                                        )
                                    },
                                    onBuildBackupJson = { viewModel.buildAccountBackupJson() },
                                    onRemoveBookmark = { id -> viewModel.removeBookmark(id) },
                                    onUnfollow = { f ->
                                        viewModel.toggleFollow(
                                            f.targetId,
                                            com.example.data.FollowTargetType.fromRaw(f.targetType),
                                            com.example.data.SportKind.fromRaw(f.sport),
                                            f.name,
                                            f.subtitle,
                                            f.logoUrl,
                                            true
                                        )
                                    },
                                    onSignOut = {
                                        signOutUser(credentialManager, scope)
                                    },
                                    offlineSavedCount = offlineLibraryState.totalCount,
                                    onOpenOfflineLibrary = { navController.navigate(AppRoutes.OFFLINE_LIBRARY) },
                                    onOpenPaystackCheckout = { showPaystackSheet = true },
                                    wifiOnlySync = wifiOnlySync,
                                    onToggleWifiOnlySync = onSetWifiOnlySync,
                                    onDeleteAccount = {
                                        viewModel.deleteAccount(
                                            onComplete = {
                                                onClearLocalPrefs()
                                                signOutUser(credentialManager, scope)
                                            },
                                            onReauthRequired = { msg ->
                                                onClearLocalPrefs()
                                                scope.launch { snackbarHostState.showSnackbar(msg) }
                                                signOutUser(credentialManager, scope)
                                            }
                                        )
                                    },
                                    blockedUsers = blockedUsers,
                                    onUnblockUser = { uid -> viewModel.unblockUser(uid) },
                                    globalReaderTextScale = globalReaderTextScale,
                                    onReaderTextScaleChange = onReaderTextScaleChange,
                                    readingHistoryCount = readingHistory.size,
                                    onClearReadingHistory = { viewModel.clearReadingHistory() }
                                )
                            }
                            composable(AppRoutes.MORE) {
                                MoreHubScreen(
                                    unreadCount = unreadCount,
                                    themeModeLabel = themeModeLabel,
                                    onToggleTheme = onToggleTheme,
                                    onNavigateDiscover = { navigateTopLevel(AppRoutes.DISCOVER) },
                                    onNavigateDownloader = { navigateTopLevel(AppRoutes.DOWNLOADER) },
                                    onNavigateAudio = { navController.navigate(AppRoutes.AUDIO_MUSIC) },
                                    onNavigateSporty = { navigateTopLevel(AppRoutes.SPORTY_TV) },
                                    onNavigateMovies = { navController.navigate(AppRoutes.MOVIES) },
                                    onNavigateMarketplace = { navController.navigate(AppRoutes.MARKETPLACE) },
                                    onNavigateServices = { navController.navigate(AppRoutes.SERVICES) },
                                    onNavigateJobs = { navController.navigate(AppRoutes.JOBS) },
                                    onNavigateRadioAds = { navController.navigate(AppRoutes.RADIO_ADS) },
                                    onNavigateNotifications = { navController.navigate(AppRoutes.NOTIFICATIONS) },
                                    onNavigateAccount = { navController.navigate(AppRoutes.ACCOUNT) },
                                    onNavigateRadio = { navController.navigate(AppRoutes.AUDIO_RADIO) },
                                    onNavigateAiDesk = { navController.navigate(AppRoutes.AI_DESK) },
                                    onNavigateSearch = { navController.navigate(AppRoutes.SEARCH) },
                                    offlineSavedCount = offlineLibraryState.totalCount,
                                    onNavigateOfflineLibrary = { navController.navigate(AppRoutes.OFFLINE_LIBRARY) },
                                    dataSaverEnabled = dataSaverEnabled,
                                    onToggleDataSaver = onToggleDataSaver,
                                    onNavigateCommunity = { navController.navigate(AppRoutes.COMMUNITY) }
                                )
                            }
                        }
                        }
                    }
                }
            }
        }
    }

    if (showLocalPulseSheet) {
        LocalPulseSheet(
            snapshot = localPulse,
            selectedCity = selectedPulseCity,
            fuelReports = fuelReports,
            currentUserId = user.uid,
            isSignedIn = true,
            onSelectCity = { viewModel.selectPulseCity(it) },
            onRefresh = { viewModel.refreshLocalPulse() },
            onSubmitFuelReport = { city, station, pms, diesel ->
                viewModel.submitFuelReport(city, station, pms, diesel)
            },
            onDeleteFuelReport = { viewModel.deleteFuelReport(it) },
            onRequireSignIn = {},
            onDismiss = { showLocalPulseSheet = false }
        )
    }

    if (showCartSheet) {
        MarketplaceCartSheet(
            cartItems = cartItems,
            orders = orders,
            defaultCustomerName = profile?.displayName ?: user.displayName.orEmpty(),
            isSignedIn = true,
            onUpdateQty = { key, delta -> viewModel.updateCartQty(key, delta) },
            onRemoveItem = { viewModel.removeFromCart(it) },
            onPlaceOrder = { name, phone, address, method ->
                viewModel.placeCartOrder(name, phone, address, method)
            },
            onDeleteOrder = { viewModel.deleteOrder(it) },
            onRequireSignIn = {},
            onDismiss = { showCartSheet = false }
        )
    }

    if (showPaystackSheet) {
        PaystackCheckoutSheet(
            defaultEmail = profile?.email ?: user.email.orEmpty(),
            isSignedIn = true,
            isTrialActive = profile?.trialStartedAt != null,
            onStartFreeTrial = { viewModel.activateFreeTrial() },
            onLogEnquiry = { note, phone -> viewModel.logPaymentEnquiry(note, phone) },
            onRequireSignIn = {},
            onDismiss = { showPaystackSheet = false }
        )
    }
}
