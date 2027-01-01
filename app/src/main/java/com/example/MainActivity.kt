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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.example.data.DiscoverRepository
import com.example.data.EditorialDeskRepository
import com.example.data.FootballMatchCenterRepository
import com.example.data.LiveNewsRepository
import com.example.data.MediaExtractorRepository
import com.example.data.MediaType
import com.example.data.NewsSyncWorker
import com.example.data.NewsroomClient
import com.example.data.PartnerMarketplaceRepository
import com.example.data.ReleasesRepository
import com.example.data.SportyTvRepository
import com.example.data.SportyTvYouTubeRepository
import com.example.data.ThemePreferences
import com.example.data.UiState
import com.example.data.VikisRepository
import com.example.media.AudioPlayerController
import com.example.media.DownloadManagerService
import com.example.media.DownloadStatus
import com.example.media.SpotifyAuthAndClient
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
import com.example.ui.screens.DiscoverWatchScreen
import com.example.ui.screens.DownloaderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.MoviesScreen
import com.example.ui.screens.NewsroomScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SportyTvScreen
import com.example.ui.screens.VikisTvScreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.VikisMediaTheme
import com.example.ui.theme.WarmGold
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI, ViewModel, or Firebase call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        if (FirebaseApp.getApps(this).isEmpty()) {
            setContent {
                MaterialTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("App setup incomplete")
                            Text(
                                "Firebase configuration is missing. Rebuild the APK with the correct google-services.json file."
                            )
                        }
                    }
                }
            }
            return
        }
        NewsSyncWorker.schedule(applicationContext)
        intent?.data?.takeIf { it.scheme == "vikismedia" && it.host == "spotify-callback" }?.let {
            spotifyCallbackFlow.value = it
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
            val useDarkTheme = when (themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            val scope = rememberCoroutineScope()
            VikisMediaTheme(darkTheme = useDarkTheme) {
                VikisMediaRoot(
                    isDarkTheme = useDarkTheme,
                    themeModeLabel = themeMode.label,
                    onToggleTheme = {
                        val next = if (useDarkTheme) AppThemeMode.LIGHT else AppThemeMode.DARK
                        scope.launch { themePrefs.setThemeMode(next) }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.data?.takeIf { it.scheme == "vikismedia" && it.host == "spotify-callback" }?.let {
            spotifyCallbackFlow.value = it
        }
    }
}

@Composable
private fun VikisMediaRoot(
    isDarkTheme: Boolean,
    themeModeLabel: String,
    onToggleTheme: () -> Unit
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
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedVikisShell(
                user = user,
                isDarkTheme = isDarkTheme,
                themeModeLabel = themeModeLabel,
                onToggleTheme = onToggleTheme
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
    onToggleTheme: () -> Unit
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
    val enquiriesState by viewModel.enquiriesState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val followsState by viewModel.followsState.collectAsStateWithLifecycle()
    val aiRecordsState by viewModel.aiRecordsState.collectAsStateWithLifecycle()
    val groundedSearchState by viewModel.groundedSearchState.collectAsStateWithLifecycle()
    val selectedDocument by viewModel.selectedDocument.collectAsStateWithLifecycle()
    val docAnalysisState by viewModel.docAnalysisState.collectAsStateWithLifecycle()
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
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isActionLoading by viewModel.isActionLoading.collectAsStateWithLifecycle()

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

    LaunchedEffect(spotifyClient) {
        spotifyClient.initialize()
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
        AppRoutes.AI_DESK
    )

    val topBarTitle = when (currentRoute) {
        AppRoutes.HOME -> BrandCatalog.BRAND_NAME
        AppRoutes.DISCOVER -> "Discover & Watch"
        AppRoutes.DOWNLOADER -> "Media Downloader"
        AppRoutes.DOWNLOADS_LIBRARY -> "In-App Downloads"
        AppRoutes.AI_DESK -> "AI Research & Docs"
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
                            onClick = { navController.navigate(AppRoutes.AI_DESK) },
                            modifier = Modifier.testTag("top_bar_ai_desk")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Open AI Search & Document Analyzer",
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("top_bar_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = if (isDarkTheme) "Switch to light mode" else "Switch to dark mode",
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
                                    onNavigateAiDesk = { navController.navigate(AppRoutes.AI_DESK) }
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
                                    }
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
                                    onRefreshReleases = { viewModel.refreshReleases() }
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
                                        viewModel.toggleBookmark(
                                            mediaId = article.id,
                                            mediaType = MediaType.NEWS,
                                            title = article.title,
                                            subtitle = article.summary.ifBlank { article.category },
                                            currentlySaved = saved
                                        )
                                    }
                                )
                            }
                            composable(AppRoutes.MOVIES) {
                                MoviesScreen(
                                    bookmarks = bookmarks,
                                    onToggleBookmark = { item, saved ->
                                        viewModel.toggleBookmark(item.id, item.type, item.title, item.subtitle, saved)
                                    },
                                    liveFilms = liveReleasesState.films,
                                    isRefreshingReleases = liveReleasesState.isRefreshing,
                                    onRefreshReleases = { viewModel.refreshReleases() }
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
                                    }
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
                                    onUpdatePreferences = { tv, news, radio, mem ->
                                        viewModel.updatePreferences(tv, news, radio, mem)
                                    }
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
                                    }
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
                                    onNavigateAiDesk = { navController.navigate(AppRoutes.AI_DESK) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
