package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.DocAnalysisMode
import com.example.ai.DocAnalysisResult
import com.example.ai.GroundedSearchResult
import com.example.ai.LoadedDocument
import com.example.ai.OfficeDocExtractor
import com.example.ai.VikisAiRepository
import com.example.data.AiRecord
import com.example.data.ClubProfileState
import com.example.data.CompetitionInfo
import com.example.data.DiscoverRepository
import com.example.data.EditorialDeskRepository
import com.example.data.EditorialRewriteItem
import com.example.data.EnquiryCategory
import com.example.data.ExtractionUiState
import com.example.data.FollowTargetType
import com.example.data.FootballMatchCenterRepository
import com.example.data.LeagueLeadersState
import com.example.data.LeagueTableState
import com.example.data.LeagueTeamSummary
import com.example.data.LiveNewsRepository
import com.example.data.LiveReleasesState
import com.example.data.MatchDetailSummary
import com.example.data.MatchStatus
import com.example.data.MediaBookmark
import com.example.data.MediaExtractorRepository
import com.example.data.MediaType
import com.example.data.NewsroomClient
import com.example.data.NewsroomFeedState
import com.example.data.PartnerMarketplaceRepository
import com.example.data.PartnerMarketplaceState
import com.example.data.ReleasesRepository
import com.example.data.ServiceEnquiry
import com.example.data.SportKind
import com.example.data.SportyMatchItem
import com.example.data.SportyScheduleState
import com.example.data.SportyTvRepository
import com.example.data.SportyTvVideoItem
import com.example.data.SportyTvYouTubeRepository
import com.example.data.TransferNewsState
import com.example.data.UiState
import com.example.data.UserFollow
import com.example.data.UserNotification
import com.example.data.UserProfile
import com.example.data.VikisRepository
import com.example.media.DownloadItem
import com.example.media.DownloadManagerService
import com.example.ui.screens.DiscoverUiState
import com.example.ui.screens.DocAnalysisUiState
import com.example.ui.screens.GroundedSearchUiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class VikisViewModel(
    private val repository: VikisRepository,
    private val newsroomClient: NewsroomClient,
    private val liveNewsRepository: LiveNewsRepository,
    private val sportyTvRepository: SportyTvRepository,
    private val matchCenterRepository: FootballMatchCenterRepository,
    private val partnerMarketplaceRepository: PartnerMarketplaceRepository,
    private val releasesRepository: ReleasesRepository,
    private val discoverRepository: DiscoverRepository,
    private val mediaExtractorRepository: MediaExtractorRepository,
    private val downloadManagerService: DownloadManagerService,
    private val editorialDeskRepository: EditorialDeskRepository,
    private val sportyTvYouTubeRepository: SportyTvYouTubeRepository,
    private val aiRepository: VikisAiRepository = VikisAiRepository(),
    val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String?,
    initialPhotoUrl: String?
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> handleStreamError("profile", error) { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val bookmarksState: StateFlow<UiState<List<MediaBookmark>>> = repository.observeBookmarks(currentUserId)
        .map<List<MediaBookmark>, UiState<List<MediaBookmark>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("bookmarks", error) { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val enquiriesState: StateFlow<UiState<List<ServiceEnquiry>>> = repository.observeEnquiries(currentUserId)
        .map<List<ServiceEnquiry>, UiState<List<ServiceEnquiry>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("enquiries", error) { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val notificationsState: StateFlow<UiState<List<UserNotification>>> = repository.observeNotifications(currentUserId)
        .map<List<UserNotification>, UiState<List<UserNotification>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("notifications", error) { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val followsState: StateFlow<UiState<List<UserFollow>>> = repository.observeFollows(currentUserId)
        .map<List<UserFollow>, UiState<List<UserFollow>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("follows", error) { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val aiRecordsState: StateFlow<UiState<List<AiRecord>>> = repository.observeAiRecords(currentUserId)
        .map<List<AiRecord>, UiState<List<AiRecord>>> { UiState.Success(it) }
        .catch { error -> handleStreamError("ai_records", error) { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _groundedSearchState = MutableStateFlow<GroundedSearchUiState>(GroundedSearchUiState.Idle)
    val groundedSearchState: StateFlow<GroundedSearchUiState> = _groundedSearchState.asStateFlow()

    private val _selectedDocument = MutableStateFlow<LoadedDocument?>(null)
    val selectedDocument: StateFlow<LoadedDocument?> = _selectedDocument.asStateFlow()

    private val _docAnalysisState = MutableStateFlow<DocAnalysisUiState>(DocAnalysisUiState.Idle)
    val docAnalysisState: StateFlow<DocAnalysisUiState> = _docAnalysisState.asStateFlow()

    private val _tableState = MutableStateFlow<LeagueTableState?>(null)
    val tableState: StateFlow<LeagueTableState?> = _tableState.asStateFlow()

    private val _matchSummaryState = MutableStateFlow<MatchDetailSummary?>(null)
    val matchSummaryState: StateFlow<MatchDetailSummary?> = _matchSummaryState.asStateFlow()

    private val _leadersState = MutableStateFlow<LeagueLeadersState?>(null)
    val leadersState: StateFlow<LeagueLeadersState?> = _leadersState.asStateFlow()

    private val _clubProfileState = MutableStateFlow<ClubProfileState?>(null)
    val clubProfileState: StateFlow<ClubProfileState?> = _clubProfileState.asStateFlow()

    private val _transferNewsState = MutableStateFlow<TransferNewsState>(TransferNewsState.Loading)
    val transferNewsState: StateFlow<TransferNewsState> = _transferNewsState.asStateFlow()

    private val _npflTableState = MutableStateFlow<LeagueTableState?>(null)
    val npflTableState: StateFlow<LeagueTableState?> = _npflTableState.asStateFlow()

    private val _npflTeams = MutableStateFlow<List<LeagueTeamSummary>>(emptyList())
    val npflTeams: StateFlow<List<LeagueTeamSummary>> = _npflTeams.asStateFlow()

    private val _npflNewsState = MutableStateFlow<TransferNewsState>(TransferNewsState.Loading)
    val npflNewsState: StateFlow<TransferNewsState> = _npflNewsState.asStateFlow()

    private val _nbaTableState = MutableStateFlow<LeagueTableState?>(null)
    val nbaTableState: StateFlow<LeagueTableState?> = _nbaTableState.asStateFlow()

    private val _nbaTeams = MutableStateFlow<List<LeagueTeamSummary>>(emptyList())
    val nbaTeams: StateFlow<List<LeagueTeamSummary>> = _nbaTeams.asStateFlow()

    private val _nbaNewsState = MutableStateFlow<TransferNewsState>(TransferNewsState.Loading)
    val nbaNewsState: StateFlow<TransferNewsState> = _nbaNewsState.asStateFlow()

    private val _newsroomState = MutableStateFlow<NewsroomFeedState>(NewsroomFeedState.Loading)
    val newsroomState: StateFlow<NewsroomFeedState> = _newsroomState.asStateFlow()

    private val _sportyScheduleState = MutableStateFlow<SportyScheduleState>(SportyScheduleState.Loading)
    val sportyScheduleState: StateFlow<SportyScheduleState> = _sportyScheduleState.asStateFlow()

    private val _partnerMarketplaceState = MutableStateFlow<PartnerMarketplaceState>(PartnerMarketplaceState.Loading)
    val partnerMarketplaceState: StateFlow<PartnerMarketplaceState> = _partnerMarketplaceState.asStateFlow()

    private val _liveReleasesState = MutableStateFlow(LiveReleasesState(isRefreshing = true))
    val liveReleasesState: StateFlow<LiveReleasesState> = _liveReleasesState.asStateFlow()

    private val _selectedLeagueTeams = MutableStateFlow<List<LeagueTeamSummary>>(emptyList())
    val selectedLeagueTeams: StateFlow<List<LeagueTeamSummary>> = _selectedLeagueTeams.asStateFlow()

    private val _isLoadingLeagueTeams = MutableStateFlow(false)
    val isLoadingLeagueTeams: StateFlow<Boolean> = _isLoadingLeagueTeams.asStateFlow()

    private val _discoverState = MutableStateFlow<DiscoverUiState>(DiscoverUiState.Loading)
    val discoverState: StateFlow<DiscoverUiState> = _discoverState.asStateFlow()

    private val _extractionState = MutableStateFlow<ExtractionUiState>(ExtractionUiState.Idle)
    val extractionState: StateFlow<ExtractionUiState> = _extractionState.asStateFlow()

    val downloads: StateFlow<List<DownloadItem>> = downloadManagerService.downloads
    val autoExportToPhone: StateFlow<Boolean> = downloadManagerService.autoExportToPhone

    val editorialRewrites: StateFlow<List<EditorialRewriteItem>> = editorialDeskRepository.rewrites

    private val _sportyTvVideos = MutableStateFlow<List<SportyTvVideoItem>>(emptyList())
    val sportyTvVideos: StateFlow<List<SportyTvVideoItem>> = _sportyTvVideos.asStateFlow()

    private val _isRefreshingSportyTv = MutableStateFlow(false)
    val isRefreshingSportyTv: StateFlow<Boolean> = _isRefreshingSportyTv.asStateFlow()

    val isExtractorBackendConfigured: Boolean
        get() = mediaExtractorRepository.isBackendConfigured

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isActionLoading = MutableStateFlow(false)
    val isActionLoading: StateFlow<Boolean> = _isActionLoading.asStateFlow()

    init {
        viewModelScope.launch {
            val res = repository.ensureUserProfile(
                displayName = initialDisplayName,
                email = initialEmail,
                photoUrl = initialPhotoUrl
            )
            res.onFailure {
                _statusMessage.value = "Could not sync your profile right now: ${it.localizedMessage}"
            }
        }
        // Load cached news immediately, then auto-sync every 15 minutes
        viewModelScope.launch {
            val cached = liveNewsRepository.loadCached()
            _newsroomState.value = NewsroomFeedState.Loaded(
                siteReachable = true,
                endpointNote = "Loaded cached feed — checking for latest stories...",
                articles = cached.articles,
                lastUpdatedMs = cached.lastUpdatedMs,
                isRefreshing = true
            )
            refreshNewsroom(silent = true)
            while (isActive) {
                delay(NEWS_POLL_INTERVAL_MS)
                refreshNewsroom(silent = true)
            }
        }
        // Load cached Sporty TV matches immediately, then auto-refresh (60s when live matches exist)
        viewModelScope.launch {
            val cached = sportyTvRepository.loadCached()
            if (cached.matches.isNotEmpty()) {
                _sportyScheduleState.value = SportyScheduleState.Loaded(
                    matches = cached.matches,
                    lastUpdatedMs = cached.lastUpdatedMs,
                    isRefreshing = true,
                    note = cached.note
                )
            }
            refreshSportySchedule(silent = true)
            while (isActive) {
                val hasLive = (_sportyScheduleState.value as? SportyScheduleState.Loaded)
                    ?.matches?.any { it.status == MatchStatus.LIVE } == true
                delay(if (hasLive) LIVE_MATCH_POLL_INTERVAL_MS else MATCH_IDLE_POLL_INTERVAL_MS)
                refreshSportySchedule(silent = true)
            }
        }
        // Load cached partner store goods (UgoJuli Shoe Hub + Janey Royal Collections), then sync live
        viewModelScope.launch {
            val cached = partnerMarketplaceRepository.loadCached()
            if (cached.products.isNotEmpty()) {
                _partnerMarketplaceState.value = PartnerMarketplaceState.Loaded(
                    products = cached.products,
                    lastUpdatedMs = cached.lastUpdatedMs,
                    isRefreshing = true
                )
            }
            refreshPartnerMarketplace(silent = true)
        }
        // Load cached transfer news immediately, then sync global football transfer desk
        viewModelScope.launch {
            val cachedTransfers = matchCenterRepository.loadCachedTransfers()
            if (cachedTransfers.isNotEmpty()) {
                _transferNewsState.value = TransferNewsState.Loaded(
                    items = cachedTransfers,
                    lastUpdatedMs = System.currentTimeMillis(),
                    isRefreshing = true
                )
            }
            refreshTransferNews()
        }
        // Load cached New Film & Song Releases, then sync live charts
        viewModelScope.launch {
            val cachedReleases = releasesRepository.loadCached()
            if (cachedReleases.songs.isNotEmpty() || cachedReleases.films.isNotEmpty()) {
                _liveReleasesState.value = cachedReleases.copy(isRefreshing = true)
            }
            refreshReleases()
        }
        // Load dedicated NPFL & NBA hubs (standings, teams, news & transfers)
        refreshNpflHub()
        refreshNbaHub()
        // Pre-populate Discover & Watch hub with open public media & trailers
        searchDiscover("")
        // Load persisted Viki's Media House editorial rewrites & SportyTV YouTube streams
        viewModelScope.launch { editorialDeskRepository.load() }
        refreshSportyTvVideos()
    }

    fun searchDiscover(query: String) {
        viewModelScope.launch {
            val prev = _discoverState.value as? DiscoverUiState.Loaded
            _discoverState.value = if (prev != null) {
                prev.copy(isRefreshing = true)
            } else {
                DiscoverUiState.Loading
            }
            runCatching { discoverRepository.discover(query) }
                .onSuccess { res ->
                    _discoverState.value = DiscoverUiState.Loaded(
                        items = res.items,
                        note = res.note,
                        isRefreshing = false
                    )
                }
                .onFailure { e ->
                    _discoverState.value = DiscoverUiState.Error(
                        message = e.localizedMessage ?: "Could not search media right now.",
                        cachedItems = prev?.items.orEmpty()
                    )
                }
        }
    }

    fun extractMediaUrl(url: String) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) {
            _extractionState.value = ExtractionUiState.Error("Paste a media or webpage link first.")
            return
        }
        viewModelScope.launch {
            _extractionState.value = ExtractionUiState.Extracting
            mediaExtractorRepository.extract(trimmed)
                .onSuccess { result ->
                    _extractionState.value = ExtractionUiState.Success(result)
                }
                .onFailure { err ->
                    _extractionState.value = ExtractionUiState.Error(
                        err.localizedMessage ?: "No direct downloadable media found on that link.",
                        needsBackendHint = !mediaExtractorRepository.isBackendConfigured
                    )
                }
        }
    }

    fun clearExtraction() {
        _extractionState.value = ExtractionUiState.Idle
    }

    fun enqueueDownload(title: String, url: String, mimeType: String, quality: String) {
        downloadManagerService.enqueueDownload(
            title = title,
            url = url,
            mimeType = mimeType,
            qualityLabel = quality
        )
        _statusMessage.value = "Added \"$title\" to In-App Downloads."
    }

    fun pauseDownload(id: String) = downloadManagerService.pauseDownload(id)
    fun resumeDownload(id: String) = downloadManagerService.resumeDownload(id)
    fun retryDownload(id: String) = downloadManagerService.retryDownload(id)
    fun deleteDownload(id: String) = downloadManagerService.deleteDownload(id)

    fun setAutoExportToPhone(enabled: Boolean) {
        downloadManagerService.setAutoExportToPhone(enabled)
        _statusMessage.value = if (enabled) {
            "Completed downloads will auto-save to your phone storage."
        } else {
            "Auto-save to phone turned off. You can still tap Save to Phone anytime."
        }
    }

    fun publishEditorialRewrite(item: EditorialRewriteItem) {
        viewModelScope.launch {
            editorialDeskRepository.publishRewrite(item)
                .onSuccess {
                    _statusMessage.value = "Published to Viki’s Desk with full author & source attribution."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Could not publish editorial rewrite."
                }
        }
    }

    fun refreshSportyTvVideos() {
        viewModelScope.launch {
            _isRefreshingSportyTv.value = true
            val list = runCatching { sportyTvYouTubeRepository.fetchLatestVideos() }
                .getOrDefault(emptyList())
            if (list.isNotEmpty()) {
                _sportyTvVideos.value = list
            }
            _isRefreshingSportyTv.value = false
        }
    }

    fun exportDownloadToGallery(id: String) {
        viewModelScope.launch {
            downloadManagerService.exportToDeviceMediaStore(id)
                .onSuccess { msg -> _statusMessage.value = msg }
                .onFailure { err -> _statusMessage.value = err.localizedMessage ?: "Could not save file to device." }
        }
    }

    fun loadLeagueTeams(comp: CompetitionInfo) {
        viewModelScope.launch {
            val cached = sportyTvRepository.loadCachedTeams(comp)
            if (cached.isNotEmpty()) {
                _selectedLeagueTeams.value = cached
            }
            _isLoadingLeagueTeams.value = cached.isEmpty()
            val live = runCatching { sportyTvRepository.fetchTeams(comp) }
                .getOrDefault(emptyList())
            if (live.isNotEmpty()) {
                _selectedLeagueTeams.value = live
            }
            _isLoadingLeagueTeams.value = false
        }
    }

    fun refreshReleases() {
        viewModelScope.launch {
            _liveReleasesState.value = _liveReleasesState.value.copy(isRefreshing = true)
            val synced = runCatching { releasesRepository.syncReleases() }.getOrNull()
            if (synced != null) {
                _liveReleasesState.value = synced
            } else {
                _liveReleasesState.value = _liveReleasesState.value.copy(isRefreshing = false)
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun refreshNewsroom(silent: Boolean = false) {
        viewModelScope.launch {
            val current = _newsroomState.value as? NewsroomFeedState.Loaded
            if (current != null) {
                _newsroomState.value = current.copy(isRefreshing = true)
            } else if (!silent) {
                _newsroomState.value = NewsroomFeedState.Loading
            }
            try {
                val synced = liveNewsRepository.syncLatestNews()
                _newsroomState.value = NewsroomFeedState.Loaded(
                    siteReachable = true,
                    endpointNote = "${synced.articles.size} live stories & editorials synced.",
                    articles = synced.articles,
                    lastUpdatedMs = synced.lastUpdatedMs,
                    isRefreshing = false
                )
            } catch (e: Exception) {
                val fallbackArticles = current?.articles.orEmpty()
                val fallbackTs = current?.lastUpdatedMs ?: 0L
                _newsroomState.value = NewsroomFeedState.Error(
                    message = e.localizedMessage ?: "Unable to refresh news right now.",
                    cachedArticles = fallbackArticles,
                    lastUpdatedMs = fallbackTs
                )
            }
        }
    }

    fun refreshSportySchedule(silent: Boolean = false) {
        viewModelScope.launch {
            val current = _sportyScheduleState.value as? SportyScheduleState.Loaded
            if (current != null) {
                _sportyScheduleState.value = current.copy(isRefreshing = true)
            } else if (!silent) {
                _sportyScheduleState.value = SportyScheduleState.Loading
            }
            try {
                val synced = sportyTvRepository.syncMatches(
                    onPartial = { partial ->
                        _sportyScheduleState.value = SportyScheduleState.Loaded(
                            matches = partial.matches,
                            lastUpdatedMs = partial.lastUpdatedMs,
                            isRefreshing = true,
                            note = partial.note
                        )
                    }
                )
                _sportyScheduleState.value = SportyScheduleState.Loaded(
                    matches = synced.matches,
                    lastUpdatedMs = synced.lastUpdatedMs,
                    isRefreshing = false,
                    note = synced.note
                )
            } catch (e: Exception) {
                val latest = (_sportyScheduleState.value as? SportyScheduleState.Loaded)
                _sportyScheduleState.value = SportyScheduleState.Error(
                    message = e.localizedMessage ?: "Unable to refresh match schedules right now.",
                    cachedMatches = latest?.matches ?: current?.matches.orEmpty(),
                    lastUpdatedMs = latest?.lastUpdatedMs ?: current?.lastUpdatedMs ?: 0L
                )
            }
        }
    }

    fun refreshPartnerMarketplace(silent: Boolean = false) {
        viewModelScope.launch {
            val current = _partnerMarketplaceState.value as? PartnerMarketplaceState.Loaded
            if (current != null) {
                _partnerMarketplaceState.value = current.copy(isRefreshing = true)
            } else if (!silent) {
                _partnerMarketplaceState.value = PartnerMarketplaceState.Loading
            }
            try {
                val synced = partnerMarketplaceRepository.syncAllStores()
                _partnerMarketplaceState.value = PartnerMarketplaceState.Loaded(
                    products = synced.products,
                    lastUpdatedMs = synced.lastUpdatedMs,
                    isRefreshing = false,
                    note = "${synced.products.size} live goods from UgoJuli Shoe Hub & Janey Royal Collections."
                )
            } catch (e: Exception) {
                _partnerMarketplaceState.value = PartnerMarketplaceState.Error(
                    message = e.localizedMessage ?: "Unable to load partner store goods right now.",
                    cachedProducts = current?.products.orEmpty(),
                    lastUpdatedMs = current?.lastUpdatedMs ?: 0L
                )
            }
        }
    }

    fun toggleBookmark(
        mediaId: String,
        mediaType: MediaType,
        title: String,
        subtitle: String,
        currentlySaved: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.toggleBookmark(mediaId, mediaType, title, subtitle, currentlySaved)
            result.onSuccess {
                _statusMessage.value = if (currentlySaved) "Removed from saved list." else "Saved to your account."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Unable to update saved items."
            }
        }
    }

    fun removeBookmark(bookmarkId: String) {
        viewModelScope.launch {
            repository.removeBookmark(bookmarkId)
                .onSuccess { _statusMessage.value = "Bookmark removed." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Unable to remove bookmark." }
        }
    }

    fun activateFreeTrial() {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.startOneMonthFreeTrial()
                .onSuccess { _statusMessage.value = "1-month free trial activated on your profile." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Unable to activate trial." }
            _isActionLoading.value = false
        }
    }

    fun logPaymentEnquiry(note: String, contactPhone: String?) {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.logPaymentEnquiry(note, contactPhone)
                .onSuccess {
                    _statusMessage.value = "Enquiry saved. Payment remains unverified until confirmed by an authorized provider."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Unable to save payment enquiry."
                }
            _isActionLoading.value = false
        }
    }

    fun submitEnquiry(
        category: EnquiryCategory,
        title: String,
        details: String,
        contactPhone: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.submitServiceEnquiry(category, title, details, contactPhone)
                .onSuccess {
                    _statusMessage.value = "Enquiry submitted pending desk review."
                    onSuccess()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Please check your enquiry details."
                }
            _isActionLoading.value = false
        }
    }

    fun updatePreferences(
        prefTvAlerts: Boolean,
        prefNewsAlerts: Boolean,
        prefRadioAlerts: Boolean,
        prefMembershipAlerts: Boolean
    ) {
        viewModelScope.launch {
            repository.updateAlertPreferences(
                prefTvAlerts = prefTvAlerts,
                prefNewsAlerts = prefNewsAlerts,
                prefRadioAlerts = prefRadioAlerts,
                prefMembershipAlerts = prefMembershipAlerts
            ).onFailure {
                _statusMessage.value = it.localizedMessage ?: "Could not save notification preference."
            }
        }
    }

    fun loadLeagueTable(comp: CompetitionInfo) {
        viewModelScope.launch {
            val cached = sportyTvRepository.loadCachedStandings(comp)
            _tableState.value = cached?.copy(isLoading = false) ?: LeagueTableState(
                leagueCode = comp.code,
                leagueName = comp.name,
                sport = comp.sport,
                rows = emptyList(),
                isLoading = true
            )
            _tableState.value = sportyTvRepository.fetchStandings(comp)
        }
    }

    fun loadMatchSummary(match: SportyMatchItem) {
        viewModelScope.launch {
            _matchSummaryState.value = MatchDetailSummary(
                matchId = match.id,
                leagueCode = match.leagueCode,
                isLoading = true
            )
            _matchSummaryState.value = matchCenterRepository.fetchMatchSummary(match)
        }
    }

    fun clearMatchSummary() {
        _matchSummaryState.value = null
    }

    fun loadLeagueLeaders(comp: CompetitionInfo) {
        viewModelScope.launch {
            _leadersState.value = LeagueLeadersState(
                leagueCode = comp.code,
                leagueName = comp.name,
                sport = comp.sport,
                isLoading = true
            )
            _leadersState.value = matchCenterRepository.fetchLeagueLeaders(comp)
        }
    }

    fun loadClubProfile(
        comp: CompetitionInfo,
        teamId: String,
        teamName: String,
        logoUrl: String? = null
    ) {
        viewModelScope.launch {
            _clubProfileState.value = ClubProfileState(
                leagueCode = comp.code,
                teamId = teamId,
                teamName = teamName,
                logoUrl = logoUrl,
                isLoading = true
            )
            _clubProfileState.value = matchCenterRepository.fetchClubProfile(comp, teamId, teamName, logoUrl)
        }
    }

    fun clearClubProfile() {
        _clubProfileState.value = null
    }

    fun refreshTransferNews() {
        viewModelScope.launch {
            val existing = (_transferNewsState.value as? TransferNewsState.Loaded)?.items.orEmpty()
            try {
                val synced = matchCenterRepository.syncTransferNews()
                if (synced.isNotEmpty()) {
                    _transferNewsState.value = TransferNewsState.Loaded(
                        items = synced,
                        lastUpdatedMs = System.currentTimeMillis(),
                        isRefreshing = false
                    )
                } else {
                    _transferNewsState.value = TransferNewsState.Loaded(emptyList(), 0L, false)
                }
            } catch (e: Exception) {
                _transferNewsState.value = TransferNewsState.Error(
                    message = e.localizedMessage ?: "Could not refresh transfers.",
                    cachedItems = existing
                )
            }
        }
    }

    fun refreshNpflHub() {
        val npflComp = SportyTvRepository.COMPETITIONS.firstOrNull { it.code == "nga.1" } ?: return
        viewModelScope.launch {
            val cachedTable = sportyTvRepository.loadCachedStandings(npflComp)
            _npflTableState.value = cachedTable ?: (_npflTableState.value ?: LeagueTableState(
                leagueCode = npflComp.code,
                leagueName = npflComp.name,
                sport = npflComp.sport,
                rows = emptyList(),
                isLoading = true
            ))
            _npflTableState.value = sportyTvRepository.fetchStandings(npflComp)
        }
        viewModelScope.launch {
            val cachedTeams = sportyTvRepository.loadCachedTeams(npflComp)
            if (cachedTeams.isNotEmpty() && _npflTeams.value.isEmpty()) {
                _npflTeams.value = cachedTeams
            }
            val teams = runCatching { sportyTvRepository.fetchTeams(npflComp) }.getOrDefault(emptyList())
            if (teams.isNotEmpty()) _npflTeams.value = teams
        }
        viewModelScope.launch {
            val existing = (_npflNewsState.value as? TransferNewsState.Loaded)?.items.orEmpty()
            try {
                val items = matchCenterRepository.syncNpflNewsAndTransfers()
                _npflNewsState.value = TransferNewsState.Loaded(
                    items = items,
                    lastUpdatedMs = System.currentTimeMillis(),
                    isRefreshing = false
                )
            } catch (e: Exception) {
                _npflNewsState.value = TransferNewsState.Error(
                    message = e.localizedMessage ?: "Could not load NPFL news.",
                    cachedItems = existing
                )
            }
        }
    }

    fun refreshNbaHub() {
        val nbaComp = SportyTvRepository.COMPETITIONS.firstOrNull { it.code == "nba" } ?: return
        viewModelScope.launch {
            val cachedTable = sportyTvRepository.loadCachedStandings(nbaComp)
            _nbaTableState.value = cachedTable ?: (_nbaTableState.value ?: LeagueTableState(
                leagueCode = nbaComp.code,
                leagueName = nbaComp.name,
                sport = nbaComp.sport,
                rows = emptyList(),
                isLoading = true
            ))
            _nbaTableState.value = sportyTvRepository.fetchStandings(nbaComp)
        }
        viewModelScope.launch {
            val cachedTeams = sportyTvRepository.loadCachedTeams(nbaComp)
            if (cachedTeams.isNotEmpty() && _nbaTeams.value.isEmpty()) {
                _nbaTeams.value = cachedTeams
            }
            val teams = runCatching { sportyTvRepository.fetchTeams(nbaComp) }.getOrDefault(emptyList())
            if (teams.isNotEmpty()) _nbaTeams.value = teams
        }
        viewModelScope.launch {
            val existing = (_nbaNewsState.value as? TransferNewsState.Loaded)?.items.orEmpty()
            try {
                val items = matchCenterRepository.syncNbaNews()
                _nbaNewsState.value = TransferNewsState.Loaded(
                    items = items,
                    lastUpdatedMs = System.currentTimeMillis(),
                    isRefreshing = false
                )
            } catch (e: Exception) {
                _nbaNewsState.value = TransferNewsState.Error(
                    message = e.localizedMessage ?: "Could not load NBA news.",
                    cachedItems = existing
                )
            }
        }
    }

    fun toggleFollow(
        targetId: String,
        targetType: FollowTargetType,
        sport: SportKind,
        name: String,
        subtitle: String,
        logoUrl: String?,
        currentlyFollowed: Boolean
    ) {
        viewModelScope.launch {
            repository.toggleFollow(targetId, targetType, sport, name, subtitle, logoUrl, currentlyFollowed)
                .onSuccess {
                    _statusMessage.value = if (currentlyFollowed) "Unfollowed $name." else "Now following $name."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Could not update follows."
                }
        }
    }

    fun updateProfileSettings(
        displayName: String,
        bio: String,
        homeRegion: String,
        prefTvAlerts: Boolean,
        prefNewsAlerts: Boolean,
        prefRadioAlerts: Boolean,
        prefMembershipAlerts: Boolean,
        prefSportsAlerts: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.updateProfileSettings(
                displayName = displayName,
                bio = bio,
                homeRegion = homeRegion,
                prefTvAlerts = prefTvAlerts,
                prefNewsAlerts = prefNewsAlerts,
                prefRadioAlerts = prefRadioAlerts,
                prefMembershipAlerts = prefMembershipAlerts,
                prefSportsAlerts = prefSportsAlerts
            ).onSuccess {
                _statusMessage.value = "Profile settings saved."
                onSuccess()
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Could not save profile settings."
            }
            _isActionLoading.value = false
        }
    }

    fun buildAccountBackupJson(): String {
        val profile = (profileState.value as? UiState.Success)?.data
        val bookmarks = (bookmarksState.value as? UiState.Success)?.data.orEmpty()
        val follows = (followsState.value as? UiState.Success)?.data.orEmpty()
        val enquiries = (enquiriesState.value as? UiState.Success)?.data.orEmpty()
        val notifications = (notificationsState.value as? UiState.Success)?.data.orEmpty()
        return repository.buildBackupJson(profile, bookmarks, follows, enquiries, notifications)
    }

    fun toggleNotificationRead(notificationId: String, currentlyRead: Boolean) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId, !currentlyRead)
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Could not update notification."
                }
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            repository.deleteNotification(notificationId)
                .onSuccess { _statusMessage.value = "Notification deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not delete notification." }
        }
    }

    fun loadLatestDigest() {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.loadLatestDigestNotifications()
                .onSuccess { _statusMessage.value = "Latest editorial digest loaded into your inbox." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Unable to load digest." }
            _isActionLoading.value = false
        }
    }

    fun runGroundedSearch(query: String) {
        val clean = query.trim()
        if (clean.length < 2) {
            _groundedSearchState.value = GroundedSearchUiState.Error(clean, "Enter at least 2 characters to search.")
            return
        }
        viewModelScope.launch {
            _groundedSearchState.value = GroundedSearchUiState.Streaming(clean, "")
            aiRepository.searchWithGoogleGrounding(
                query = clean,
                onPartialText = { partial ->
                    _groundedSearchState.value = GroundedSearchUiState.Streaming(clean, partial)
                }
            ).onSuccess { result ->
                _groundedSearchState.value = GroundedSearchUiState.Success(result)
            }.onFailure { err ->
                _groundedSearchState.value = GroundedSearchUiState.Error(
                    query = clean,
                    message = err.localizedMessage ?: "Could not complete live search right now."
                )
            }
        }
    }

    fun loadDocumentFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _docAnalysisState.value = DocAnalysisUiState.LoadingFile("selected file")
            OfficeDocExtractor.loadFromUri(context, uri)
                .onSuccess { doc ->
                    _selectedDocument.value = doc
                    _docAnalysisState.value = DocAnalysisUiState.Idle
                    _statusMessage.value = "Loaded \"${doc.displayName}\" (${doc.format.label})."
                }
                .onFailure { err ->
                    _docAnalysisState.value = DocAnalysisUiState.Error(
                        err.localizedMessage ?: "Could not read that file."
                    )
                }
        }
    }

    fun clearSelectedDocument() {
        _selectedDocument.value = null
        _docAnalysisState.value = DocAnalysisUiState.Idle
    }

    fun analyzeSelectedDocument(mode: DocAnalysisMode, question: String) {
        val doc = _selectedDocument.value
        if (doc == null) {
            _docAnalysisState.value = DocAnalysisUiState.Error("Please upload a PDF, Word, Excel, or PowerPoint file first.")
            return
        }
        viewModelScope.launch {
            _docAnalysisState.value = DocAnalysisUiState.Analyzing(mode, "")
            aiRepository.analyzeDocument(
                doc = doc,
                mode = mode,
                question = question,
                onPartialText = { partial ->
                    _docAnalysisState.value = DocAnalysisUiState.Analyzing(mode, partial)
                }
            ).onSuccess { result ->
                _docAnalysisState.value = DocAnalysisUiState.Success(result)
            }.onFailure { err ->
                _docAnalysisState.value = DocAnalysisUiState.Error(
                    err.localizedMessage ?: "Could not analyze this document."
                )
            }
        }
    }

    fun saveSearchResultToCloud(result: GroundedSearchResult) {
        viewModelScope.launch {
            repository.saveAiRecord(
                recordType = "SEARCH",
                title = result.query.take(140),
                promptOrFile = "Live Google Search (${result.sources.size} sources)",
                content = result.answer,
                sourceCount = result.sources.size,
                sourcesJson = VikisAiRepository.serializeSources(result.sources)
            ).onSuccess {
                _statusMessage.value = "Saved search briefing to Cloud Database."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Could not save briefing."
            }
        }
    }

    fun saveDocResultToCloud(result: DocAnalysisResult) {
        viewModelScope.launch {
            val title = result.structuredData?.documentTitle?.ifBlank { result.fileName }
                ?: "${result.mode.label}: ${result.fileName}"
            val subtitle = if (result.question.isNotBlank()) {
                "${result.fileName} • Q: ${result.question}"
            } else {
                result.fileName
            }
            repository.saveAiRecord(
                recordType = result.mode.recordType,
                title = title.take(140),
                promptOrFile = subtitle.take(280),
                content = result.answerText
            ).onSuccess {
                _statusMessage.value = "Saved document analysis to Cloud Database."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Could not save analysis."
            }
        }
    }

    fun deleteAiRecord(recordId: String) {
        viewModelScope.launch {
            repository.deleteAiRecord(recordId)
                .onSuccess { _statusMessage.value = "Deleted saved record." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not delete record." }
        }
    }

    private suspend fun handleStreamError(
        streamName: String,
        error: Throwable,
        emitError: suspend (UiState.Error) -> Unit
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $streamName", rootError)
        emitError(UiState.Error(rootError.message ?: "Unable to sync $streamName."))
    }

    private companion object {
        const val TAG = "VikisViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
        const val NEWS_POLL_INTERVAL_MS = 15L * 60L * 1000L
        const val LIVE_MATCH_POLL_INTERVAL_MS = 60L * 1000L
        const val MATCH_IDLE_POLL_INTERVAL_MS = 5L * 60L * 1000L
    }
}
