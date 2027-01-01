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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Work
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.DAILY_DIGEST_TOPICS
import com.example.data.DEFAULT_FAVORITE_TOPICS
import com.example.data.LiveNewsRepository
import com.example.data.LocalPulseSnapshot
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
import com.example.ai.NewsSummaryLanguage
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.MembershipPromoCard
import com.example.ui.components.SmartEditorialImage
import com.example.ui.components.rememberArticleTts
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    onNavigateSearch: () -> Unit = {},
    onNavigateOfflineLibrary: () -> Unit = {},
    onNavigateCommunity: () -> Unit = {},
    favoriteTopics: Set<String> = DEFAULT_FAVORITE_TOPICS,
    onSaveFavoriteTopics: (Set<String>) -> Unit = {},
    briefingTexts: Map<NewsSummaryLanguage, String> = emptyMap(),
    briefingLoadingLang: NewsSummaryLanguage? = null,
    briefingError: String? = null,
    onGenerateMorningBriefing: (List<String>, Set<String>, NewsSummaryLanguage) -> Unit = { _, _, _ -> },
    localPulse: LocalPulseSnapshot = LocalPulseSnapshot(),
    onOpenLocalPulse: () -> Unit = {},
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
    var showTopicPicker by remember { mutableStateOf(false) }
    var selectedBriefingLang by remember { mutableStateOf(NewsSummaryLanguage.ENGLISH) }
    val briefingTts = rememberArticleTts()

    val digestArticles = remember(newsroomState, favoriteTopics) {
        val raw = when (newsroomState) {
            is NewsroomFeedState.Loaded -> newsroomState.articles
            is NewsroomFeedState.Error -> newsroomState.cachedArticles
            NewsroomFeedState.Loading -> emptyList()
        }.filter { !it.isDemoSlot }
        val activeTopics = favoriteTopics.map { it.lowercase() }
        val matched = raw.filter { art ->
            val region = art.regionScope.ifBlank {
                LiveNewsRepository.inferRegionScope(art.title, art.category, art.sourceName)
            }.lowercase()
            val cat = art.category.lowercase()
            val titleLow = art.title.lowercase()
            activeTopics.any { t ->
                region.contains(t) || cat.contains(t) || titleLow.contains(t)
            }
        }
        (matched.ifEmpty { raw }).take(3)
    }

    // Clean compact 2x3 essential desk grid (keeps Home tidy; full list stays in More Desks)
    val tiles = listOf(
        QuickSectionTile("tv", "Viki’s TV", "Live Broadcast", Icons.Filled.LiveTv, onNavigateTv),
        QuickSectionTile("radio", "Live Radio", "24/7 Streams", Icons.Filled.Podcasts, onNavigateRadio),
        QuickSectionTile("movies", "Movies", "Trailers & Clips", Icons.Filled.Movie, onNavigateMovies),
        QuickSectionTile("community", "Polls & Tips", "Reader Voice", Icons.Filled.HowToVote, onNavigateCommunity),
        QuickSectionTile("offline", "Offline Saved", "Read Anytime", Icons.Filled.CloudDone, onNavigateOfflineLibrary),
        QuickSectionTile("ai_desk", "AI Desk", "Search & Docs", Icons.Filled.AutoAwesome, onNavigateAiDesk)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            .height(168.dp)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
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

        // Compact Local Pulse strip (Weather • Naira FX • Fuel Tracker)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenLocalPulse)
                    .testTag("home_local_pulse_strip"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudQueue,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    val weatherPart = localPulse.weather?.let {
                        "${it.city.name} ${"%.0f".format(java.util.Locale.US, it.tempC)}°C"
                    } ?: "Abia Weather"
                    val fxPart = localPulse.fx?.let {
                        val fmt = java.text.NumberFormat.getNumberInstance(java.util.Locale.US).apply { maximumFractionDigits = 0 }
                        "USD ₦${fmt.format(it.usdToNgn)}"
                    } ?: "Naira FX"
                    Text(
                        text = "$weatherPart  •  $fxPart  •  Fuel",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Live",
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusLiveGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Global Search Bar Shortcut (News, Movies & Music Lounge)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateSearch)
                    .testTag("home_global_search_bar"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = ForestGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Search news, movies & music lounge…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ForestGreen.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "Filter",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreen,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Personalized Daily Digest Card & Favorite Topic Picker
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_daily_digest_card"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DAILY DIGEST • FOR $greetingName".uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = favoriteTopics.take(3).joinToString(" • "),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = { showTopicPicker = true },
                            modifier = Modifier.testTag("home_topics_picker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "Pick favorite topics",
                                tint = ForestGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Topics", color = ForestGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (digestArticles.isEmpty()) {
                        Text(
                            text = "Pull to refresh in Newsroom to personalize your daily briefing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        digestArticles.forEachIndexed { idx, art ->
                            if (idx > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onNavigateNews)
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = art.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${art.category} • ${LiveNewsRepository.formatRelativeDate(art.publishedEpochMs)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Morning AI Audio Briefing (English / Igbo / Pidgin)
        item {
            val activeScript = briefingTexts[selectedBriefingLang]
            val isGenerating = briefingLoadingLang == selectedBriefingLang
            val isSpeakingBriefing = briefingTts.isSpeaking &&
                briefingTts.activeArticleId == "morning_briefing_${selectedBriefingLang.name}"
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_morning_briefing_card"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = ForestGreenDeep),
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MORNING AI AUDIO BRIEFING",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Listen to today’s news in your language",
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryBright
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NewsSummaryLanguage.entries, key = { it.name }) { lang ->
                            FilterChip(
                                selected = selectedBriefingLang == lang,
                                onClick = {
                                    briefingTts.stop()
                                    selectedBriefingLang = lang
                                },
                                label = { Text(lang.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ForestGreen,
                                    labelColor = IvoryBright,
                                    selectedContainerColor = WarmGold,
                                    selectedLabelColor = ForestGreenDeep
                                ),
                                modifier = Modifier.testTag("briefing_lang_${lang.name.lowercase()}")
                            )
                        }
                    }
                    if (!activeScript.isNullOrBlank()) {
                        Text(
                            text = activeScript,
                            style = MaterialTheme.typography.bodySmall,
                            color = Ivory.copy(alpha = 0.92f),
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (!briefingError.isNullOrBlank()) {
                        Text(
                            text = briefingError,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val headlines = (digestArticles + livePhotoArticles.take(5))
                                    .map { it.title }
                                    .distinct()
                                onGenerateMorningBriefing(headlines, favoriteTopics, selectedBriefingLang)
                            },
                            enabled = !isGenerating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold,
                                contentColor = ForestGreenDeep
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("generate_briefing_button")
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ForestGreenDeep
                                )
                            } else {
                                Text(if (activeScript.isNullOrBlank()) "Generate" else "Refresh", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (!activeScript.isNullOrBlank()) {
                            Button(
                                onClick = {
                                    if (isSpeakingBriefing) {
                                        briefingTts.stop()
                                    } else {
                                        briefingTts.speak(
                                            "morning_briefing_${selectedBriefingLang.name}",
                                            activeScript
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ForestGreen,
                                    contentColor = IvoryBright
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("listen_briefing_button")
                            ) {
                                Icon(
                                    imageVector = if (isSpeakingBriefing) Icons.Filled.Stop else Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSpeakingBriefing) "Stop" else "Listen")
                            }
                        }
                    }
                }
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

        // Essential 2x3 Quick Desks Grid (full directory available inside More Desks)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorialSectionHeader(
                    eyebrow = "Quick Access",
                    title = "Explore Key Desks",
                    subtitle = "TV, live radio, movies, community polls, offline library & AI desk."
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
    }
    if (showTopicPicker) {
        var draftTopics by remember(favoriteTopics) { mutableStateOf(favoriteTopics) }
        ModalBottomSheet(
            onDismissRequest = { showTopicPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Pick Your Favorite Topics",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "We tailor your Daily Digest on Home around the beats you choose.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DAILY_DIGEST_TOPICS.forEach { topic ->
                        val selected = draftTopics.contains(topic)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                draftTopics = if (selected) {
                                    (draftTopics - topic).ifEmpty { setOf(topic) }
                                } else {
                                    draftTopics + topic
                                }
                            },
                            label = { Text(topic) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreen,
                                selectedLabelColor = WarmGold
                            ),
                            modifier = Modifier.testTag("digest_topic_${topic.lowercase().replace(" ", "_")}")
                        )
                    }
                }
                Button(
                    onClick = {
                        onSaveFavoriteTopics(draftTopics)
                        showTopicPicker = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = IvoryBright
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_digest_topics_button")
                ) {
                    Text("Save My Topics")
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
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
