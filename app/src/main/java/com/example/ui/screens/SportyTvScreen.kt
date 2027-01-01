package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClubProfileState
import com.example.data.CompetitionInfo
import com.example.data.FollowTargetType
import com.example.data.LeagueLeadersState
import com.example.data.LeagueStandingRow
import com.example.data.LeagueTableState
import com.example.data.LeagueTeamSummary
import com.example.data.LiveNewsRepository
import com.example.data.MatchDetailSummary
import com.example.data.MatchStatus
import com.example.data.SportKind
import com.example.data.SportyMatchItem
import com.example.data.SportyScheduleState
import com.example.data.SportyTvRepository
import com.example.data.TransferNewsState
import com.example.data.UserFollow
import com.example.data.VideoSource
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FullscreenVideoDialog
import com.example.ui.components.InAppVideoPlayer
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.SkeletonCompactRow
import com.example.ui.components.SkeletonMediaCard
import com.example.ui.components.SmartEditorialImage
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.SportsArenaNavy
import com.example.ui.theme.SportsArenaSlate
import com.example.ui.theme.SportsCourtOrange
import com.example.ui.theme.SportsLiveRed
import com.example.ui.theme.SportsPitchGreen
import com.example.ui.theme.SportsSoftSurface
import com.example.ui.theme.WarmGold

private enum class SportsStatusFilter(val label: String) {
    ALL("All"),
    FOLLOWING("Following"),
    LIVE("Live"),
    TODAY("Today"),
    UPCOMING("Upcoming"),
    FINISHED("Completed")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportyTvScreen(
    scheduleState: SportyScheduleState,
    tableState: LeagueTableState?,
    leadersState: LeagueLeadersState?,
    matchSummaryState: MatchDetailSummary?,
    clubProfileState: ClubProfileState?,
    transferNewsState: TransferNewsState,
    npflTableState: LeagueTableState?,
    npflTeams: List<LeagueTeamSummary>,
    npflNewsState: TransferNewsState,
    nbaTableState: LeagueTableState?,
    nbaTeams: List<LeagueTeamSummary>,
    nbaNewsState: TransferNewsState,
    follows: List<UserFollow>,
    selectedLeagueTeams: List<LeagueTeamSummary> = emptyList(),
    isLoadingLeagueTeams: Boolean = false,
    onRefresh: () -> Unit,
    onRefreshTransfers: () -> Unit,
    onRefreshNpfl: () -> Unit,
    onRefreshNba: () -> Unit,
    onLoadTable: (CompetitionInfo) -> Unit,
    onLoadLeaders: (CompetitionInfo) -> Unit,
    onLoadLeagueTeams: (CompetitionInfo) -> Unit = {},
    onLoadMatchSummary: (SportyMatchItem) -> Unit,
    onDismissMatchSummary: () -> Unit,
    onOpenClubProfile: (CompetitionInfo, String, String, String?) -> Unit,
    onDismissClubProfile: () -> Unit,
    onToggleFollow: (
        targetId: String,
        targetType: FollowTargetType,
        sport: SportKind,
        name: String,
        subtitle: String,
        logoUrl: String?,
        currentlyFollowed: Boolean
    ) -> Unit,
    remindedMatchIds: Set<String> = emptySet(),
    onToggleMatchReminder: (SportyMatchItem) -> Unit = {},
    matchPrediction: com.example.data.MatchPredictionTally? = null,
    onLoadMatchPrediction: (String) -> Unit = {},
    onDismissMatchPrediction: () -> Unit = {},
    onSubmitMatchPrediction: (String, com.example.data.MatchPick) -> Unit = { _, _ -> },
    leaderboard: List<com.example.data.PredictorLeaderboardEntry> = emptyList(),
    currentUserId: String? = null,
    modifier: Modifier = Modifier
) {
    // 0=Matches, 1=NPFL, 2=NBA, 3=Tables, 4=Clubs, 5=Players, 6=Transfers, 7=Leagues, 8=Following
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedSportFilter by remember { mutableStateOf<SportKind?>(null) }
    var selectedStatusFilter by remember { mutableStateOf(SportsStatusFilter.ALL) }
    var selectedLeagueCode by remember { mutableStateOf<String?>(null) }
    var selectedTableComp by remember {
        mutableStateOf(SportyTvRepository.COMPETITIONS.first { it.code == "eng.1" })
    }
    var selectedClubsComp by remember {
        mutableStateOf(SportyTvRepository.COMPETITIONS.first { it.code == "eng.1" })
    }
    var selectedLeadersComp by remember {
        mutableStateOf(SportyTvRepository.COMPETITIONS.first { it.code == "eng.1" })
    }
    var matchSearchQuery by remember { mutableStateOf("") }
    var detailMatch by remember { mutableStateOf<SportyMatchItem?>(null) }
    var fullscreenVideo by remember { mutableStateOf<VideoSource?>(null) }

    LaunchedEffect(selectedTab, selectedTableComp.code) {
        if (selectedTab == 3) {
            onLoadTable(selectedTableComp)
        }
    }
    LaunchedEffect(selectedTab, selectedClubsComp.code) {
        if (selectedTab == 4) {
            onLoadLeagueTeams(selectedClubsComp)
        }
    }
    LaunchedEffect(selectedTab, selectedLeadersComp.code) {
        if (selectedTab == 5) {
            onLoadLeaders(selectedLeadersComp)
        }
    }

    val allMatches = when (scheduleState) {
        is SportyScheduleState.Loaded -> scheduleState.matches
        is SportyScheduleState.Error -> scheduleState.cachedMatches
        SportyScheduleState.Loading -> emptyList()
    }
    val lastUpdatedMs = when (scheduleState) {
        is SportyScheduleState.Loaded -> scheduleState.lastUpdatedMs
        is SportyScheduleState.Error -> scheduleState.lastUpdatedMs
        SportyScheduleState.Loading -> 0L
    }
    val isRefreshing = (scheduleState as? SportyScheduleState.Loaded)?.isRefreshing == true

    val followedIds = remember(follows) { follows.map { it.targetId }.toSet() }
    val liveCount = remember(allMatches) { allMatches.count { it.status == MatchStatus.LIVE } }
    val topGames = remember(allMatches) {
        allMatches.filter { it.isTopGame || it.status == MatchStatus.LIVE }.take(10)
    }

    val filteredMatches = remember(allMatches, selectedSportFilter, selectedStatusFilter, selectedLeagueCode, followedIds, matchSearchQuery) {
        val q = matchSearchQuery.trim().lowercase()
        allMatches.filter { m ->
            val sportOk = selectedSportFilter == null || m.sport == selectedSportFilter
            val leagueOk = selectedLeagueCode == null || m.leagueCode == selectedLeagueCode
            val queryOk = q.isEmpty() ||
                m.homeTeam.lowercase().contains(q) ||
                m.awayTeam.lowercase().contains(q) ||
                m.leagueName.lowercase().contains(q) ||
                m.regionGroup.lowercase().contains(q)
            val statusOk = when (selectedStatusFilter) {
                SportsStatusFilter.ALL -> true
                SportsStatusFilter.FOLLOWING -> followedIds.contains(m.leagueCode) ||
                    followedIds.contains(m.homeTeamId) ||
                    followedIds.contains(m.awayTeamId)
                SportsStatusFilter.LIVE -> m.status == MatchStatus.LIVE
                SportsStatusFilter.TODAY -> SportyTvRepository.isTodayLocal(m.kickoffUtcMs) || m.status == MatchStatus.LIVE
                SportsStatusFilter.UPCOMING -> m.status == MatchStatus.UPCOMING
                SportsStatusFilter.FINISHED -> m.status == MatchStatus.FINISHED
            }
            sportOk && leagueOk && queryOk && statusOk
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Distinct Sports Arena Masthead
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(SportsArenaNavy, SportsArenaSlate)))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.SportsSoccer,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.SportsBasketball,
                            contentDescription = null,
                            tint = SportsCourtOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FOOTBALL & BASKETBALL",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Sports Hub",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryBright
                    )
                    Text(
                        text = if (lastUpdatedMs > 0L) {
                            "Updated ${LiveNewsRepository.formatTimestampShort(lastUpdatedMs)}" +
                                if (liveCount > 0) " • $liveCount live" else " • Local timezone"
                        } else {
                            "Nigeria, Europe, Saudi Pro League & NBA"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Ivory.copy(alpha = 0.8f)
                    )
                }
                IconButton(
                    onClick = {
                        onRefresh()
                        when (selectedTab) {
                            1 -> onRefreshNpfl()
                            2 -> onRefreshNba()
                            3 -> onLoadTable(selectedTableComp)
                            4 -> onLoadLeagueTeams(selectedClubsComp)
                            5 -> onLoadLeaders(selectedLeadersComp)
                            6 -> onRefreshTransfers()
                        }
                    },
                    modifier = Modifier.testTag("sports_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh sports scores",
                        tint = WarmGold
                    )
                }
            }
        }

        val tabs = listOf(
            "Matches",
            "NPFL",
            "NBA",
            "Tables",
            "Clubs",
            "Players",
            "Transfers",
            "Leagues (${SportyTvRepository.COMPETITIONS.size})",
            "Following (${follows.size})"
        )
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 8.dp,
            containerColor = SportsArenaNavy,
            contentColor = WarmGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = WarmGold
                )
            }
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = label,
                            color = if (selectedTab == idx) WarmGold else Ivory.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier.testTag("sports_tab_$idx")
                )
            }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                onRefresh()
                when (selectedTab) {
                    1 -> onRefreshNpfl()
                    2 -> onRefreshNba()
                    3 -> onLoadTable(selectedTableComp)
                    4 -> onLoadLeagueTeams(selectedClubsComp)
                    5 -> onLoadLeaders(selectedLeadersComp)
                    6 -> onRefreshTransfers()
                }
            },
            modifier = Modifier.weight(1f)
        ) {
            when (selectedTab) {
                0 -> MatchesTabContent(
                    scheduleState = scheduleState,
                    topGames = topGames,
                    filteredMatches = filteredMatches,
                    selectedSportFilter = selectedSportFilter,
                    selectedStatusFilter = selectedStatusFilter,
                    selectedLeagueCode = selectedLeagueCode,
                    searchQuery = matchSearchQuery,
                    liveCount = liveCount,
                    followedIds = followedIds,
                    onSearchChange = { matchSearchQuery = it },
                    onSelectSport = { selectedSportFilter = it },
                    onSelectStatus = { selectedStatusFilter = it },
                    onSelectLeague = { selectedLeagueCode = it },
                    onOpenMatch = {
                        detailMatch = it
                        onLoadMatchSummary(it)
                        onLoadMatchPrediction(it.id)
                    }
                )

                1 -> NpflHubTabContent(
                    tableState = npflTableState,
                    teams = npflTeams,
                    matches = allMatches,
                    newsState = npflNewsState,
                    followedIds = followedIds,
                    onOpenClub = onOpenClubProfile,
                    onToggleFollowTeam = { comp, teamId, teamName, logoUrl, followed ->
                        onToggleFollow(
                            teamId,
                            FollowTargetType.TEAM,
                            comp.sport,
                            teamName,
                            comp.shortName,
                            logoUrl,
                            followed
                        )
                    },
                    onOpenMatch = {
                        detailMatch = it
                        onLoadMatchSummary(it)
                        onLoadMatchPrediction(it.id)
                    }
                )

                2 -> NbaHubTabContent(
                    tableState = nbaTableState,
                    teams = nbaTeams,
                    matches = allMatches,
                    newsState = nbaNewsState,
                    followedIds = followedIds,
                    onOpenClub = onOpenClubProfile,
                    onToggleFollowTeam = { comp, teamId, teamName, logoUrl, followed ->
                        onToggleFollow(
                            teamId,
                            FollowTargetType.TEAM,
                            comp.sport,
                            teamName,
                            comp.shortName,
                            logoUrl,
                            followed
                        )
                    },
                    onOpenMatch = {
                        detailMatch = it
                        onLoadMatchSummary(it)
                        onLoadMatchPrediction(it.id)
                    }
                )

                3 -> TablesTabContent(
                    selectedComp = selectedTableComp,
                    tableState = tableState,
                    allMatches = allMatches,
                    followedIds = followedIds,
                    onSelectComp = { selectedTableComp = it },
                    onOpenClub = { row ->
                        onOpenClubProfile(selectedTableComp, row.teamId, row.teamName, row.logoUrl)
                    },
                    onToggleFollowTeam = { row, followed ->
                        onToggleFollow(
                            row.teamId,
                            FollowTargetType.TEAM,
                            selectedTableComp.sport,
                            row.teamName,
                            selectedTableComp.shortName,
                            row.logoUrl,
                            followed
                        )
                    }
                )

                4 -> ClubsDirectoryTabContent(
                    selectedComp = selectedClubsComp,
                    teams = selectedLeagueTeams,
                    isLoading = isLoadingLeagueTeams,
                    followedIds = followedIds,
                    onSelectComp = { selectedClubsComp = it },
                    onOpenClub = onOpenClubProfile,
                    onToggleFollow = { comp, team, followed ->
                        onToggleFollow(
                            team.teamId,
                            FollowTargetType.TEAM,
                            comp.sport,
                            team.name,
                            comp.shortName,
                            team.logoUrl,
                            followed
                        )
                    }
                )

                5 -> LeadersTabContent(
                    selectedComp = selectedLeadersComp,
                    leadersState = leadersState,
                    onSelectComp = { selectedLeadersComp = it },
                    onOpenClub = { teamId, teamName ->
                        onOpenClubProfile(selectedLeadersComp, teamId, teamName, null)
                    }
                )

                6 -> TransfersTabContent(state = transferNewsState)

                7 -> CompetitionsTabContent(
                    followedIds = followedIds,
                    onToggleFollowLeague = { comp, followed ->
                        onToggleFollow(
                            comp.code,
                            FollowTargetType.LEAGUE,
                            comp.sport,
                            comp.name,
                            "${comp.regionGroup} • ${comp.countryOrScope}",
                            comp.logoUrl,
                            followed
                        )
                    },
                    onOpenLeagueMatches = { comp ->
                        selectedLeagueCode = comp.code
                        selectedSportFilter = comp.sport
                        selectedTab = 0
                    },
                    onOpenLeagueTable = { comp ->
                        when (comp.code) {
                            "nga.1" -> selectedTab = 1
                            "nba" -> selectedTab = 2
                            else -> {
                                selectedTableComp = comp
                                selectedTab = 3
                            }
                        }
                    }
                )

                8 -> FollowingTabContent(
                    follows = follows,
                    allMatches = allMatches,
                    leaderboard = leaderboard,
                    currentUserId = currentUserId,
                    onUnfollow = { f ->
                        onToggleFollow(
                            f.targetId,
                            FollowTargetType.fromRaw(f.targetType),
                            SportKind.fromRaw(f.sport),
                            f.name,
                            f.subtitle,
                            f.logoUrl,
                            true
                        )
                    },
                    onBrowseCompetitions = { selectedTab = 7 },
                    onOpenMatch = {
                        detailMatch = it
                        onLoadMatchSummary(it)
                        onLoadMatchPrediction(it.id)
                    }
                )
            }
        }
    }

    detailMatch?.let { match ->
        val comp = SportyTvRepository.COMPETITIONS.firstOrNull { it.code == match.leagueCode }
            ?: SportyTvRepository.COMPETITIONS.first { it.code == "eng.1" }
        RichMatchDetailSheet(
            match = match,
            summary = matchSummaryState?.takeIf { it.matchId == match.id },
            isHomeFollowed = followedIds.contains(match.homeTeamId),
            isAwayFollowed = followedIds.contains(match.awayTeamId),
            isLeagueFollowed = followedIds.contains(match.leagueCode),
            onToggleFollow = onToggleFollow,
            onOpenClubProfile = { teamId, teamName, logoUrl ->
                onOpenClubProfile(comp, teamId, teamName, logoUrl)
            },
            onWatchFullscreen = { src -> fullscreenVideo = src },
            isReminded = remindedMatchIds.contains(match.id),
            onToggleReminder = { onToggleMatchReminder(match) },
            matchPrediction = matchPrediction?.takeIf { it.matchId == match.id },
            onSubmitPrediction = { pick -> onSubmitMatchPrediction(match.id, pick) },
            onDismiss = {
                detailMatch = null
                onDismissMatchSummary()
                onDismissMatchPrediction()
            }
        )
    }

    clubProfileState?.let { club ->
        val comp = SportyTvRepository.COMPETITIONS.firstOrNull { it.code == club.leagueCode }
            ?: SportyTvRepository.COMPETITIONS.first { it.code == "eng.1" }
        val isFollowed = followedIds.contains(club.teamId)
        ClubProfileSheet(
            state = club,
            isFollowed = isFollowed,
            sport = comp.sport,
            onToggleFollow = {
                onToggleFollow(
                    club.teamId,
                    FollowTargetType.TEAM,
                    comp.sport,
                    club.teamName,
                    comp.shortName,
                    club.logoUrl,
                    isFollowed
                )
            },
            onDismiss = onDismissClubProfile
        )
    }

    fullscreenVideo?.let { src ->
        FullscreenVideoDialog(
            source = src,
            onDismiss = { fullscreenVideo = null }
        )
    }
}

@Composable
private fun MatchesTabContent(
    scheduleState: SportyScheduleState,
    topGames: List<SportyMatchItem>,
    filteredMatches: List<SportyMatchItem>,
    selectedSportFilter: SportKind?,
    selectedStatusFilter: SportsStatusFilter,
    selectedLeagueCode: String?,
    searchQuery: String,
    liveCount: Int,
    followedIds: Set<String>,
    onSearchChange: (String) -> Unit,
    onSelectSport: (SportKind?) -> Unit,
    onSelectStatus: (SportsStatusFilter) -> Unit,
    onSelectLeague: (String?) -> Unit,
    onOpenMatch: (SportyMatchItem) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                androidx.compose.material3.OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search any club, league, country or NBA team...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("sports_search_input")
                )
            }
            if (topGames.isNotEmpty() && selectedLeagueCode == null && selectedStatusFilter == SportsStatusFilter.ALL && searchQuery.isBlank()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "WEEK'S TOP GAMES",
                                style = MaterialTheme.typography.labelMedium,
                                color = SportsArenaNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(topGames, key = { "top_${it.id}" }) { match ->
                                TopGameBannerCard(match = match, onClick = { onOpenMatch(match) })
                            }
                        }
                    }
                }
            }

            // Sport filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedSportFilter == null,
                            onClick = { onSelectSport(null) },
                            label = { Text("All Sports") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SportsArenaNavy,
                                selectedLabelColor = WarmGold
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedSportFilter == SportKind.FOOTBALL,
                            onClick = { onSelectSport(SportKind.FOOTBALL) },
                            leadingIcon = { Icon(Icons.Filled.SportsSoccer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Football") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SportsPitchGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedSportFilter == SportKind.BASKETBALL,
                            onClick = { onSelectSport(SportKind.BASKETBALL) },
                            leadingIcon = { Icon(Icons.Filled.SportsBasketball, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("NBA") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SportsCourtOrange,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Status filters
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SportsStatusFilter.entries) { filter ->
                        val label = when {
                            filter == SportsStatusFilter.LIVE && liveCount > 0 -> "Live ($liveCount)"
                            else -> filter.label
                        }
                        FilterChip(
                            selected = selectedStatusFilter == filter,
                            onClick = { onSelectStatus(filter) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (filter == SportsStatusFilter.LIVE) SportsLiveRed else SportsArenaSlate,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (selectedLeagueCode != null) {
                val activeComp = SportyTvRepository.COMPETITIONS.firstOrNull { it.code == selectedLeagueCode }
                item {
                    FilterChip(
                        selected = true,
                        onClick = { onSelectLeague(null) },
                        label = { Text("${activeComp?.shortName ?: selectedLeagueCode}  ✕") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarmGold,
                            selectedLabelColor = SportsArenaNavy
                        )
                    )
                }
            }

            if (scheduleState is SportyScheduleState.Error && filteredMatches.isNotEmpty()) {
                item {
                    OfflineStatusBanner(message = scheduleState.message)
                }
            }
            if (scheduleState is SportyScheduleState.Loading && filteredMatches.isEmpty()) {
                items(4) { SkeletonMediaCard() }
            } else if (scheduleState is SportyScheduleState.Error && filteredMatches.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Schedule unavailable",
                        message = scheduleState.message,
                        icon = Icons.Filled.SportsSoccer
                    )
                }
            } else if (filteredMatches.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No matches found",
                        message = when (selectedStatusFilter) {
                            SportsStatusFilter.FOLLOWING -> "Follow leagues or teams in the Competitions or Tables tab to see their fixtures here."
                            else -> "Try clearing a filter or pull down to refresh live scores."
                        },
                        icon = Icons.Filled.Schedule
                    )
                }
            } else if (isWide) {
                items(filteredMatches.chunked(2), key = { r -> r.joinToString("_") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { m ->
                            SportsMatchCard(
                                match = m,
                                isFollowed = followedIds.contains(m.leagueCode) ||
                                    followedIds.contains(m.homeTeamId) ||
                                    followedIds.contains(m.awayTeamId),
                                onClick = { onOpenMatch(m) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                items(filteredMatches, key = { it.id }) { m ->
                    SportsMatchCard(
                        match = m,
                        isFollowed = followedIds.contains(m.leagueCode) ||
                            followedIds.contains(m.homeTeamId) ||
                            followedIds.contains(m.awayTeamId),
                        onClick = { onOpenMatch(m) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopGameBannerCard(
    match: SportyMatchItem,
    onClick: () -> Unit
) {
    val accent = if (match.sport == SportKind.BASKETBALL) SportsCourtOrange else SportsPitchGreen
    Card(
        modifier = Modifier
            .width(292.dp)
            .clickable(onClick = onClick)
            .testTag("top_game_${match.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SportsArenaNavy),
        border = BorderStroke(1.dp, if (match.status == MatchStatus.LIVE) SportsLiveRed else WarmGold.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.leagueName,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmGold,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when (match.status) {
                        MatchStatus.LIVE -> SportsLiveRed
                        MatchStatus.UPCOMING -> accent
                        MatchStatus.FINISHED -> SportsArenaSlate
                    }
                ) {
                    Text(
                        text = if (match.status == MatchStatus.LIVE && match.displayClock.isNotBlank()) {
                            "LIVE ${match.displayClock}"
                        } else match.status.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TeamBadgeCompact(match.homeAbbr, match.homeTeam, match.homeLogoUrl, Modifier.weight(1f))
                Text(
                    text = if (match.status == MatchStatus.UPCOMING) "VS" else "${match.homeScore} : ${match.awayScore}",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryBright,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                TeamBadgeCompact(match.awayAbbr, match.awayTeam, match.awayLogoUrl, Modifier.weight(1f))
            }
            Text(
                text = listOfNotNull(
                    SportyTvRepository.formatLocalDateTime(match.kickoffUtcMs),
                    match.regionGroup.takeIf { it.isNotBlank() }
                ).joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                color = Ivory.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (match.id.startsWith("ls_")) "LIVESCORE" else "ESPN CENTER",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = match.statusDetail.ifBlank { match.status.label },
                    style = MaterialTheme.typography.labelSmall,
                    color = Ivory.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TeamBadgeCompact(
    abbr: String,
    fullName: String,
    logoUrl: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (!logoUrl.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(1.5.dp, WarmGold.copy(alpha = 0.7f)),
                shadowElevation = 2.dp,
                modifier = Modifier.size(64.dp)
            ) {
                SmartEditorialImage(
                    imageUrl = logoUrl,
                    fallbackResId = R.drawable.img_sports_arena,
                    contentDescription = fullName,
                    isLogo = true,
                    logoPadding = 5.dp,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SportsArenaSlate),
                contentAlignment = Alignment.Center
            ) {
                Text(abbr.take(3), style = MaterialTheme.typography.titleSmall, color = IvoryBright, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = abbr.ifBlank { fullName.take(3) },
            style = MaterialTheme.typography.labelSmall,
            color = IvoryBright,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun SportsMatchCard(
    match: SportyMatchItem,
    isFollowed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeBg = when (match.status) {
        MatchStatus.LIVE -> SportsLiveRed
        MatchStatus.UPCOMING -> if (match.sport == SportKind.BASKETBALL) SportsCourtOrange else SportsPitchGreen
        MatchStatus.FINISHED -> SportsArenaSlate
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("match_card_${match.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            width = if (match.status == MatchStatus.LIVE) 1.5.dp else 1.dp,
            color = if (match.status == MatchStatus.LIVE) SportsLiveRed.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = if (match.sport == SportKind.BASKETBALL) Icons.Filled.SportsBasketball else Icons.Filled.SportsSoccer,
                        contentDescription = null,
                        tint = if (match.sport == SportKind.BASKETBALL) SportsCourtOrange else SportsPitchGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = match.leagueName,
                        style = MaterialTheme.typography.labelMedium,
                        color = SportsArenaNavy,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isFollowed) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Filled.Favorite, contentDescription = "Following", tint = SportsLiveRed, modifier = Modifier.size(13.dp))
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                    Text(
                        text = if (match.status == MatchStatus.LIVE && match.displayClock.isNotBlank()) {
                            "LIVE • ${match.displayClock}"
                        } else match.status.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                MatchTeamColumn(
                    name = match.homeTeam,
                    abbr = match.homeAbbr,
                    record = match.homeRecord.ifBlank { match.homeAbbr },
                    logoUrl = match.homeLogoUrl,
                    modifier = Modifier.weight(1f)
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = if (match.status == MatchStatus.UPCOMING) "VS" else "${match.homeScore}  -  ${match.awayScore}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (match.status == MatchStatus.LIVE) SportsLiveRed else SportsArenaNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = match.statusDetail.ifBlank { match.status.label },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                MatchTeamColumn(
                    name = match.awayTeam,
                    abbr = match.awayAbbr,
                    record = match.awayRecord.ifBlank { match.awayAbbr },
                    logoUrl = match.awayLogoUrl,
                    modifier = Modifier.weight(1f)
                )
            }

            // Filled tag chips row (region, venue/round, broadcast source, sport)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SportsSoftSurface
                ) {
                    Text(
                        text = if (match.id.startsWith("ls_")) "LiveScore" else "ESPN",
                        style = MaterialTheme.typography.labelSmall,
                        color = SportsArenaNavy,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = match.regionGroup.ifBlank { match.sport.label },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                val extraTag = match.venue.ifBlank { match.broadcastInfo }.ifBlank { match.sport.label }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = extraTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            if (match.keyEvents.isNotEmpty()) {
                Text(
                    text = match.keyEvents.first(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (match.status == MatchStatus.LIVE) SportsLiveRed else SportsPitchGreen,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = SportyTvRepository.formatLocalDateTime(match.kickoffUtcMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = when {
                        match.status == MatchStatus.LIVE -> "Live Center • Stats"
                        match.status == MatchStatus.FINISHED -> "Result • Lineups"
                        else -> "Match Center"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = SportsArenaNavy,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MatchTeamColumn(
    name: String,
    abbr: String,
    record: String,
    logoUrl: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (!logoUrl.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.size(74.dp)
            ) {
                SmartEditorialImage(
                    imageUrl = logoUrl,
                    fallbackResId = R.drawable.img_sports_arena,
                    contentDescription = name,
                    isLogo = true,
                    logoPadding = 6.dp,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(SportsSoftSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(abbr.take(3), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SportsArenaNavy)
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
        if (record.isNotBlank()) {
            Text(
                text = record,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompetitionsTabContent(
    followedIds: Set<String>,
    onToggleFollowLeague: (CompetitionInfo, Boolean) -> Unit,
    onOpenLeagueMatches: (CompetitionInfo) -> Unit,
    onOpenLeagueTable: (CompetitionInfo) -> Unit
) {
    val grouped = remember {
        SportyTvRepository.COMPETITIONS.groupBy { it.regionGroup }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        grouped.forEach { (region, comps) ->
            item(key = "hdr_$region") {
                Text(
                    text = region.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = SportsArenaNavy,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(comps, key = { it.code }) { comp ->
                val isFollowed = followedIds.contains(comp.code)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, if (isFollowed) WarmGold else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!comp.logoUrl.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    SmartEditorialImage(
                                        imageUrl = comp.logoUrl,
                                        fallbackResId = null,
                                        contentDescription = comp.name,
                                        isLogo = true,
                                        logoPadding = 4.dp,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (comp.sport == SportKind.BASKETBALL) SportsCourtOrange else SportsArenaNavy,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (comp.sport == SportKind.BASKETBALL) Icons.Filled.SportsBasketball else Icons.Filled.SportsSoccer,
                                            contentDescription = null,
                                            tint = WarmGold,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(comp.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = "${comp.countryOrScope} • ${if (comp.supportsStandings) "Scores & Table" else "Scores / Feed"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onToggleFollowLeague(comp, isFollowed) },
                                modifier = Modifier.testTag("follow_league_${comp.code}")
                            ) {
                                Icon(
                                    imageVector = if (isFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = if (isFollowed) "Unfollow ${comp.name}" else "Follow ${comp.name}",
                                    tint = if (isFollowed) SportsLiveRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (comp.availabilityNote.isNotBlank()) {
                            Text(
                                text = comp.availabilityNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onOpenLeagueMatches(comp) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Matches", maxLines = 1)
                            }
                            Button(
                                onClick = { onOpenLeagueTable(comp) },
                                colors = ButtonDefaults.buttonColors(containerColor = SportsArenaNavy),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Table", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TablesTabContent(
    selectedComp: CompetitionInfo,
    tableState: LeagueTableState?,
    allMatches: List<SportyMatchItem>,
    followedIds: Set<String>,
    onSelectComp: (CompetitionInfo) -> Unit,
    onOpenClub: (LeagueStandingRow) -> Unit,
    onToggleFollowTeam: (LeagueStandingRow, Boolean) -> Unit
) {
    val activeState = tableState?.takeIf { it.leagueCode == selectedComp.code }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SportyTvRepository.COMPETITIONS, key = { "tbl_${it.code}" }) { comp ->
                    FilterChip(
                        selected = comp.code == selectedComp.code,
                        onClick = { onSelectComp(comp) },
                        label = { Text(comp.shortName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (comp.sport == SportKind.BASKETBALL) SportsCourtOrange else SportsArenaNavy,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (activeState == null || activeState.isLoading) {
            items(8) { SkeletonCompactRow() }
        } else if (!activeState.errorMessage.isNullOrBlank()) {
            item {
                OfflineStatusBanner(message = activeState.errorMessage)
            }
            item {
                EmptyStateCard(
                    title = "Table unavailable",
                    message = activeState.errorMessage,
                    icon = Icons.Filled.EmojiEvents
                )
            }
        } else if (activeState.rows.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Standings not published",
                    message = activeState.note.ifBlank { "No live standings are available for ${selectedComp.name} right now." },
                    icon = Icons.Filled.Info
                )
            }
        } else {
            val grouped = activeState.rows.groupBy { it.groupLabel }
            val firstGroupRows = grouped.values.firstOrNull().orEmpty()
            if (firstGroupRows.isNotEmpty()) {
                item(key = "chart_${selectedComp.code}") {
                    LeaguePointsBarChart(
                        rows = firstGroupRows,
                        sport = selectedComp.sport,
                        onSelectClub = onOpenClub
                    )
                }
            }
            grouped.forEach { (groupName, rows) ->
                if (selectedComp.sport == SportKind.FOOTBALL) {
                    item(key = "grp_$groupName") {
                        RichFootballStandingsTableCard(
                            title = groupName.ifBlank { selectedComp.name },
                            rows = rows,
                            recentMatches = allMatches.filter { it.leagueCode == selectedComp.code },
                            followedIds = followedIds,
                            onOpenClub = onOpenClub,
                            onToggleFollow = onToggleFollowTeam
                        )
                    }
                } else {
                item(key = "grp_$groupName") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = groupName.ifBlank { selectedComp.name },
                                style = MaterialTheme.typography.titleSmall,
                                color = SportsArenaNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SportsSoftSurface, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                                Text("Team (tap for squad)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                if (selectedComp.sport == SportKind.BASKETBALL) {
                                    Text("W", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                                    Text("L", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                                    Text("PCT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(42.dp))
                                    Text("GB", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                                } else {
                                    Text("P", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                                    Text("W", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                                    Text("GD", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(32.dp))
                                    Text("Pts", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                                }
                                Spacer(modifier = Modifier.width(34.dp))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            rows.forEach { row ->
                                val followed = followedIds.contains(row.teamId)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenClub(row) }
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.rank.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(24.dp)
                                    )
                                    if (!row.logoUrl.isNullOrBlank()) {
                                        SmartEditorialImage(
                                            imageUrl = row.logoUrl,
                                            fallbackResId = R.drawable.img_sports_arena,
                                            contentDescription = row.teamName,
                                            isLogo = true,
                                            logoPadding = 2.dp,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = row.teamName,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (selectedComp.sport == SportKind.BASKETBALL) {
                                        Text(row.wins, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                                        Text(row.losses, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                                        Text(row.goalDiffOrPct, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(42.dp))
                                        Text(row.pointsOrGb, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                                    } else {
                                        Text(row.played, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                                        Text(row.wins, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                                        Text(row.goalDiffOrPct, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(32.dp))
                                        Text(row.pointsOrGb, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SportsArenaNavy, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                                    }
                                    IconButton(
                                        onClick = { onToggleFollowTeam(row, followed) },
                                        modifier = Modifier.testTag("follow_team_${row.teamId}")
                                    ) {
                                        Icon(
                                            imageVector = if (followed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = "Follow ${row.teamName}",
                                            tint = if (followed) SportsLiveRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
                }
            }
            if (activeState.note.isNotBlank()) {
                item {
                    Text(
                        text = activeState.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FollowingTabContent(
    follows: List<UserFollow>,
    allMatches: List<SportyMatchItem>,
    leaderboard: List<com.example.data.PredictorLeaderboardEntry>,
    currentUserId: String?,
    onUnfollow: (UserFollow) -> Unit,
    onBrowseCompetitions: () -> Unit,
    onOpenMatch: (SportyMatchItem) -> Unit
) {
    val followedIds = remember(follows) { follows.map { it.targetId }.toSet() }
    val matchingFixtures = remember(allMatches, followedIds) {
        allMatches.filter {
            followedIds.contains(it.leagueCode) ||
                followedIds.contains(it.homeTeamId) ||
                followedIds.contains(it.awayTeamId)
        }
    }
    val myEntry = remember(leaderboard, currentUserId) {
        currentUserId?.let { uid -> leaderboard.firstOrNull { it.userId == uid } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "predictor_leaderboard_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("predictor_leaderboard_card"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SportsArenaNavy),
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TOP PREDICTORS & FAN BADGES",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = myEntry?.let {
                                    "Your Badge: ${it.badge} • ${it.totalPredictions} picks (Streak ${it.streakCount})"
                                } ?: "Open any match and predict the winner to earn fan badges.",
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryBright.copy(alpha = 0.85f)
                            )
                        }
                    }
                    if (leaderboard.isEmpty()) {
                        Text(
                            text = "No predictions logged yet. Be the first on the leaderboard!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Ivory.copy(alpha = 0.72f)
                        )
                    } else {
                        leaderboard.take(5).forEachIndexed { idx, entry ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (entry.userId == currentUserId) {
                                    WarmGold.copy(alpha = 0.2f)
                                } else {
                                    Color.White.copy(alpha = 0.08f)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WarmGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = IvoryBright,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = entry.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmGold
                                        )
                                    }
                                    Text(
                                        text = "${entry.totalPredictions} picks",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IvoryBright,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (follows.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Not following any teams or leagues yet",
                    message = "Tap the heart icon on any competition, team table row, or match detail sheet to sync your personalized sports feed.",
                    icon = Icons.Filled.FavoriteBorder,
                    actionLabel = "Browse Competitions",
                    onAction = onBrowseCompetitions
                )
            }
        } else {
            item {
                Text(
                    text = "YOUR FOLLOWED TEAMS & LEAGUES (${follows.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = SportsArenaNavy,
                    fontWeight = FontWeight.Bold
                )
            }
            items(follows, key = { it.id }) { f ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${f.sport} • ${f.targetType}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SportsArenaNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(f.name, style = MaterialTheme.typography.titleSmall)
                            if (f.subtitle.isNotBlank()) {
                                Text(f.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { onUnfollow(f) }) {
                            Icon(Icons.Filled.Favorite, contentDescription = "Unfollow ${f.name}", tint = SportsLiveRed)
                        }
                    }
                }
            }

            if (matchingFixtures.isNotEmpty()) {
                item {
                    Text(
                        text = "MATCHES FOR YOUR FOLLOWS (${matchingFixtures.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = SportsArenaNavy,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(matchingFixtures, key = { "flw_${it.id}" }) { m ->
                    SportsMatchCard(match = m, isFollowed = true, onClick = { onOpenMatch(m) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MatchDetailSheet(
    match: SportyMatchItem,
    isHomeFollowed: Boolean,
    isAwayFollowed: Boolean,
    isLeagueFollowed: Boolean,
    onToggleFollow: (
        targetId: String,
        targetType: FollowTargetType,
        sport: SportKind,
        name: String,
        subtitle: String,
        logoUrl: String?,
        currentlyFollowed: Boolean
    ) -> Unit,
    onWatchFullscreen: (VideoSource) -> Unit,
    onDismiss: () -> Unit
) {
    val videoSource: VideoSource? = remember(match) {
        when {
            !match.streamUrl.isNullOrBlank() -> VideoSource.DirectStream(
                url = match.streamUrl,
                title = "${match.homeTeam} vs ${match.awayTeam}",
                subtitle = "${match.leagueName} • ${match.statusDetail}",
                isLive = match.status == MatchStatus.LIVE
            )
            !match.youtubeVideoId.isNullOrBlank() -> VideoSource.YouTube(
                videoId = match.youtubeVideoId,
                title = match.highlightLabel ?: "${match.homeTeam} vs ${match.awayTeam}",
                subtitle = match.leagueName,
                isLive = match.status == MatchStatus.LIVE
            )
            else -> null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Arena Scoreboard Header
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SportsArenaNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(match.leagueName, style = MaterialTheme.typography.labelMedium, color = WarmGold, fontWeight = FontWeight.Bold)
                        Text(match.status.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = if (match.status == MatchStatus.LIVE) SportsLiveRed else IvoryBright, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TeamBadgeCompact(match.homeAbbr, match.homeTeam, match.homeLogoUrl, Modifier.weight(1f))
                        Text(
                            text = if (match.status == MatchStatus.UPCOMING) "VS" else "${match.homeScore}  :  ${match.awayScore}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryBright,
                            fontWeight = FontWeight.Bold
                        )
                        TeamBadgeCompact(match.awayAbbr, match.awayTeam, match.awayLogoUrl, Modifier.weight(1f))
                    }
                    Text(
                        text = SportyTvRepository.formatLocalDateTime(match.kickoffUtcMs) +
                            if (match.venue.isNotBlank()) " • ${match.venue}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = Ivory.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (match.broadcastInfo.isNotBlank()) {
                        Text(
                            text = "Broadcast listings: ${match.broadcastInfo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Follow Actions (persisted in Firestore)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        onToggleFollow(
                            match.homeTeamId.ifBlank { match.homeAbbr },
                            FollowTargetType.TEAM,
                            match.sport,
                            match.homeTeam,
                            match.leagueName,
                            match.homeLogoUrl,
                            isHomeFollowed
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (isHomeFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(match.homeAbbr.ifBlank { "Home" }, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        onToggleFollow(
                            match.awayTeamId.ifBlank { match.awayAbbr },
                            FollowTargetType.TEAM,
                            match.sport,
                            match.awayTeam,
                            match.leagueName,
                            match.awayLogoUrl,
                            isAwayFollowed
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (isAwayFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(match.awayAbbr.ifBlank { "Away" }, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        onToggleFollow(
                            match.leagueCode,
                            FollowTargetType.LEAGUE,
                            match.sport,
                            match.leagueName,
                            match.regionGroup,
                            null,
                            isLeagueFollowed
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (isLeagueFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("League", maxLines = 1)
                }
            }

            if (match.matchSummaryNote.isNotBlank()) {
                Text(match.matchSummaryNote, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }

            if (match.keyEvents.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Key Match Events", style = MaterialTheme.typography.labelLarge, color = SportsArenaNavy)
                        match.keyEvents.forEach { ev ->
                            Text("• $ev", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Official / Licensed Highlights & Video Section (never shows a broken player!)
            Text("Highlights & Broadcast", style = MaterialTheme.typography.titleMedium, color = SportsArenaNavy)
            if (videoSource != null) {
                InAppVideoPlayer(source = videoSource)
                Button(
                    onClick = { onWatchFullscreen(videoSource) },
                    colors = ButtonDefaults.buttonColors(containerColor = SportsArenaNavy),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Open Fullscreen")
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SportsSoftSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = SportsArenaNavy, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (match.status == MatchStatus.FINISHED) {
                                    "Official Highlights Unavailable"
                                } else {
                                    "Licensed Stream Not Configured"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = SportsArenaNavy
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (match.status == MatchStatus.FINISHED) {
                                    "Official highlight video is not yet published for this match. Check back or browse the Match Center stats and report."
                                } else {
                                    "Live stream will appear here inside the app when an official broadcast feed is available."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
