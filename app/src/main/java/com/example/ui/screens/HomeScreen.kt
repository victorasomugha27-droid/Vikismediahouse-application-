package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BrandCatalog
import com.example.data.LiveNewsRepository
import com.example.data.MediaBookmark
import com.example.data.MembershipStatus
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import com.example.data.MatchStatus
import com.example.data.NewsroomFeedState
import com.example.data.SportyScheduleState
import com.example.data.SportyTvRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.MembershipPromoCard
import com.example.ui.components.SmartEditorialImage
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.SportsArenaNavy
import com.example.ui.theme.SportsArenaSlate
import com.example.ui.theme.SportsCourtOrange
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusLiveGreen
import com.example.ui.theme.WarmGold

private data class QuickSectionTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    profileState: UiState<UserProfile?>,
    bookmarksState: UiState<List<MediaBookmark>>,
    newsroomState: NewsroomFeedState,
    sportyScheduleState: SportyScheduleState = SportyScheduleState.Loading,
    unreadCount: Int,
    isActionLoading: Boolean,
    onStartTrial: () -> Unit,
    onNavigateTv: () -> Unit,
    onNavigateMusic: () -> Unit,
    onNavigateNews: () -> Unit,
    onNavigateRadio: () -> Unit,
    onNavigateMovies: () -> Unit,
    onNavigateSporty: () -> Unit,
    onNavigateMarketplace: () -> Unit,
    onNavigateServices: () -> Unit,
    onNavigateJobs: () -> Unit,
    onNavigateRadioAds: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateAccount: () -> Unit,
    onNavigateAiDesk: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = (profileState as? UiState.Success)?.data
    val status = MembershipStatus.fromRaw(profile?.membershipStatus)
    val greetingName = profile?.displayName?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() } ?: "Member"
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val livePhotoArticles = remember(newsroomState) {
        val raw = when (newsroomState) {
            is NewsroomFeedState.Loaded -> newsroomState.articles
            is NewsroomFeedState.Error -> newsroomState.cachedArticles
            NewsroomFeedState.Loading -> emptyList()
        }
        raw.filter { !it.isDemoSlot && LiveNewsRepository.isValidNewsPhotoUrl(it.imageUrl) }
    }
    val liveNewsCount = livePhotoArticles.size
    val topScoreMatches = remember(sportyScheduleState) {
        val raw = when (sportyScheduleState) {
            is SportyScheduleState.Loaded -> sportyScheduleState.matches
            is SportyScheduleState.Error -> sportyScheduleState.cachedMatches
            SportyScheduleState.Loading -> emptyList()
        }
        val live = raw.filter { it.status == MatchStatus.LIVE }
        val rest = raw.filter { it.status != MatchStatus.LIVE && (it.isTopGame || it.leagueCode == "nba" || it.leagueCode == "eng.1" || it.leagueCode == "nga.1") }
        (live + rest).take(12)
    }
    var showIosGuide by remember { mutableStateOf(false) }

    val tiles = listOf(
        QuickSectionTile("ai_desk", "AI Search & Docs", "Live Web • PDF/Office", Icons.Filled.AutoAwesome, onNavigateAiDesk),
        QuickSectionTile("market", "Marketplace", "Shop Goods", Icons.Filled.Storefront, onNavigateMarketplace),
        QuickSectionTile("services", "Service Place", "Media & PR", Icons.Filled.LiveTv, onNavigateServices),
        QuickSectionTile("jobs", "Job Offers", "Media & Tech", Icons.Filled.Work, onNavigateJobs),
        QuickSectionTile("radio_ads", "Radio Advert", "Don 103.7 • Ikoro 93.3", Icons.Filled.Campaign, onNavigateRadioAds),
        QuickSectionTile("tv", "Viki’s TV", "Channels", Icons.Filled.LiveTv, onNavigateTv),
        QuickSectionTile("sporty", "Sports Hub", "Football & NBA", Icons.Filled.SportsSoccer, onNavigateSporty),
        QuickSectionTile("music", "Music Lounge", "Audio & Spotify", Icons.Filled.LibraryMusic, onNavigateMusic),
        QuickSectionTile("news", "Newsroom", "Live Stories", Icons.Filled.Newspaper, onNavigateNews),
        QuickSectionTile("radio", "Radio", "Stations", Icons.Filled.Podcasts, onNavigateRadio),
        QuickSectionTile("movies", "Movies", "Fullscreen", Icons.Filled.Movie, onNavigateMovies)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Editorial Masthead Hero (Pure photograph, zero overlays)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateTv)
                    .testTag("home_hero_card"),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = ForestGreenDeep),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_studio),
                        contentDescription = "Viki's Media House studio broadcast",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(204.dp)
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = BrandCatalog.SLOGAN.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Inside Viki’s Media House",
                            style = MaterialTheme.typography.displayMedium,
                            color = IvoryBright
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Abia State, Nigeria, entertainment, sports & world coverage",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ivory.copy(alpha = 0.88f),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = WarmGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Content Snapshot Categories (No numeric news counts shown)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SnapshotCountPill("Live", "News", onNavigateNews, Modifier.weight(1f))
                SnapshotCountPill("${SportyTvRepository.COMPETITIONS.size}", "Leagues", onNavigateSporty, Modifier.weight(1f))
                SnapshotCountPill("${BrandCatalog.marketplaceOfferings.size}", "Services", onNavigateServices, Modifier.weight(1f))
                SnapshotCountPill("${com.example.data.JobsAndRadioAdsCatalog.jobOffers.size}", "Jobs", onNavigateJobs, Modifier.weight(1f))
                SnapshotCountPill("2 FM", "Ads", onNavigateRadioAds, Modifier.weight(1f))
            }
        }

        // Dedicated Sports Hub Banner (Arena Navy contrast to Editorial News)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateSporty)
                    .testTag("home_sports_banner"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SportsArenaNavy),
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(SportsArenaNavy, SportsArenaSlate)))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SportsCourtOrange,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = IvoryBright, modifier = Modifier.size(24.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("FOOTBALL & NBA HUB • ${SportyTvRepository.COMPETITIONS.size} LEAGUES", style = MaterialTheme.typography.labelSmall, color = WarmGold, fontWeight = FontWeight.Bold)
                        Text("Live Scores, Tables & Highlights", style = MaterialTheme.typography.titleMedium, color = IvoryBright)
                        Text("NPFL, NBA East/West, EPL, La Liga, UCL & Saudi Pro", style = MaterialTheme.typography.labelSmall, color = Ivory.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Live Scores & NBA Preview Strip (Big 52dp Real Badges!)
        if (topScoreMatches.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialSectionHeader(
                        eyebrow = "LiveScore & ESPN",
                        title = "Live Scores & NBA",
                        subtitle = "Tap any match to open lineups, stats & tables.",
                        actionLabel = "All Matches",
                        onActionClick = onNavigateSporty
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(topScoreMatches, key = { "home_m_${it.id}" }) { m ->
                            Card(
                                modifier = Modifier
                                    .width(260.dp)
                                    .clickable(onClick = onNavigateSporty),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SportsArenaNavy),
                                border = BorderStroke(
                                    1.dp,
                                    if (m.status == MatchStatus.LIVE) com.example.ui.theme.SportsLiveRed else WarmGold.copy(alpha = 0.4f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = m.leagueName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmGold,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (m.status == MatchStatus.LIVE) com.example.ui.theme.SportsLiveRed else SportsArenaSlate
                                        ) {
                                            Text(
                                                text = if (m.status == MatchStatus.LIVE && m.displayClock.isNotBlank()) "LIVE ${m.displayClock}" else m.status.label.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                            SmartEditorialImage(
                                                imageUrl = m.homeLogoUrl,
                                                fallbackResId = R.drawable.img_sports_arena,
                                                contentDescription = m.homeTeam,
                                                isLogo = true,
                                                logoPadding = 4.dp,
                                                modifier = Modifier.size(52.dp).clip(CircleShape)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(m.homeAbbr.ifBlank { m.homeTeam.take(3) }, style = MaterialTheme.typography.labelSmall, color = IvoryBright, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                        Text(
                                            text = if (m.status == MatchStatus.UPCOMING) "VS" else "${m.homeScore} : ${m.awayScore}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = IvoryBright,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                            SmartEditorialImage(
                                                imageUrl = m.awayLogoUrl,
                                                fallbackResId = R.drawable.img_sports_arena,
                                                contentDescription = m.awayTeam,
                                                isLogo = true,
                                                logoPadding = 4.dp,
                                                modifier = Modifier.size(52.dp).clip(CircleShape)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(m.awayAbbr.ifBlank { m.awayTeam.take(3) }, style = MaterialTheme.typography.labelSmall, color = IvoryBright, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                    }
                                    Text(
                                        text = SportyTvRepository.formatLocalDateTime(m.kickoffUtcMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Ivory.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Real-Photo News Carousel (Zero illustrative images, credit below photo)
        item {
            val carouselArticles = remember(livePhotoArticles) { livePhotoArticles.take(12) }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorialSectionHeader(
                    eyebrow = "Verified Live Desk",
                    title = "Latest Stories & Updates",
                    subtitle = if (carouselArticles.isNotEmpty()) {
                        "Live news with verified publisher photos from Abia, Nigeria & the world."
                    } else {
                        "Syncing live stories with verified publisher photos..."
                    },
                    actionLabel = "All News",
                    onActionClick = onNavigateNews
                )
                if (carouselArticles.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(carouselArticles, key = { it.id }) { article ->
                            Card(
                                modifier = Modifier
                                    .width(276.dp)
                                    .clickable(onClick = onNavigateNews)
                                    .testTag("home_live_article_${article.id}"),
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column {
                                    SmartEditorialImage(
                                        imageUrl = article.imageUrl,
                                        fallbackResId = null,
                                        contentDescription = article.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(156.dp)
                                    )
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = article.category.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.tertiary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = LiveNewsRepository.formatRelativeDate(article.publishedEpochMs),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = article.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = article.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Photo: ${article.sourceName.ifBlank { article.imageCredit }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateNews),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "Pull to refresh in Newsroom to load verified-photo stories from Abia State, Nigeria, sports, entertainment & world desks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        // All 9 Sections Quick Grid (2 columns x 4 rows)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorialSectionHeader(
                    eyebrow = "Directory",
                    title = "Explore Every Desk",
                    subtitle = "Direct access to broadcast, newsroom, cinema, services & account."
                )
                tiles.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { tile ->
                            SectionHubCard(
                                tile = tile,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Saved Watchlist Preview (Firestore)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionHeader(
                    eyebrow = "Your Library",
                    title = "Saved Items",
                    actionLabel = "View Account",
                    onActionClick = onNavigateAccount
                )
                if (bookmarks.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = null,
                                tint = WarmGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Bookmark any TV channel, radio station, movie, or news story to keep it synced to your account.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(bookmarks.take(8), key = { it.id }) { bm ->
                            Card(
                                modifier = Modifier.width(210.dp),
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = bm.mediaType,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = bm.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = bm.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Membership Promo Banner
        item {
            MembershipPromoCard(
                statusLabel = status.label,
                isTrialAvailable = status == MembershipStatus.FREE && profile?.trialStartedAt == null,
                isLoading = isActionLoading,
                onStartTrial = onStartTrial,
                onOpenAccountOrEnquiry = onNavigateAccount
            )
        }

        // iOS / iPhone & Web App Access Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showIosGuide = true }
                    .testTag("home_ios_access_card"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = ForestGreen
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.PhoneIphone, contentDescription = null, tint = WarmGold, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Using an iPhone or iPad?",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Add the Viki’s Media House web app to your Home Screen via Safari.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Featured Abia State Newsroom Card
        item {
            val leadPhoto = livePhotoArticles.firstOrNull()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateNews)
                    .testTag("home_news_banner"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    if (leadPhoto != null) {
                        SmartEditorialImage(
                            imageUrl = leadPhoto.imageUrl,
                            fallbackResId = null,
                            contentDescription = leadPhoto.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        )
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "VERIFIED NEWSROOM",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Abia, Nigeria & World Dispatches",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Verified news sections across Abia State, Nigeria, sports, business, technology, entertainment & world desks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (leadPhoto != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lead photo: ${leadPhoto.sourceName.ifBlank { leadPhoto.imageCredit }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showIosGuide) {
        IosWebAccessSheet(onDismiss = { showIosGuide = false })
    }
}

@Composable
private fun StatusChipCard(
    label: String,
    value: String,
    dotColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(dotColor, shape = RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHubCard(
    tile: QuickSectionTile,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = tile.onClick)
            .testTag("hub_tile_${tile.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(10.dp),
                color = ForestGreen
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = null,
                        tint = WarmGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SnapshotCountPill(
    count: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
