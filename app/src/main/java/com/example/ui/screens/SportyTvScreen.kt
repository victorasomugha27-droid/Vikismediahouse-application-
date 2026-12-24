package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.LiveNewsRepository
import com.example.data.MatchStatus
import com.example.data.SportyMatchItem
import com.example.data.SportyScheduleState
import com.example.data.SportyTvRepository
import com.example.data.VideoSource
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FullscreenVideoDialog
import com.example.ui.components.InAppVideoPlayer
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SmartEditorialImage
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusLiveGreen
import com.example.ui.theme.WarmGold

private enum class MatchFilter(val label: String) {
    ALL("All"),
    TODAY("Today"),
    LIVE("Live"),
    UPCOMING("Upcoming"),
    FINISHED("Finished"),
    SPORTY_TV("Sporty TV Leagues")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportyTvScreen(
    scheduleState: SportyScheduleState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(MatchFilter.ALL) }
    var activeFullscreenVideo by remember { mutableStateOf<VideoSource?>(null) }

    val defaultStreamUrl = remember {
        BuildConfig.SPORTY_TV_STREAM_URL.trim().takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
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

    val liveCount = remember(allMatches) { allMatches.count { it.status == MatchStatus.LIVE } }
    val filteredMatches = remember(allMatches, selectedFilter) {
        when (selectedFilter) {
            MatchFilter.ALL -> allMatches
            MatchFilter.TODAY -> allMatches.filter { SportyTvRepository.isTodayLocal(it.kickoffUtcMs) || it.status == MatchStatus.LIVE }
            MatchFilter.LIVE -> allMatches.filter { it.status == MatchStatus.LIVE }
            MatchFilter.UPCOMING -> allMatches.filter { it.status == MatchStatus.UPCOMING }
            MatchFilter.FINISHED -> allMatches.filter { it.status == MatchStatus.FINISHED }
            MatchFilter.SPORTY_TV -> allMatches.filter { it.isSportyTvLeague }
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EditorialSectionHeader(
                        eyebrow = "Sporty TV & Live Football",
                        title = "Matches / Sporty TV",
                        subtitle = if (lastUpdatedMs > 0L) {
                            "Last updated ${LiveNewsRepository.formatTimestampShort(lastUpdatedMs)}" +
                                if (liveCount > 0) " • $liveCount live • auto-refreshing" else ""
                        } else {
                            "Live, upcoming & finished matches in your local timezone."
                        },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("refresh_sporty_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh match schedule",
                            tint = ForestGreen
                        )
                    }
                }
            }

            // Embedded Sporty TV In-App Stream Player (no external redirect!)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = ForestGreenDeep),
                    border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (defaultStreamUrl != null) {
                            InAppVideoPlayer(
                                source = VideoSource.DirectStream(
                                    url = defaultStreamUrl,
                                    title = "Sporty TV Live Feed",
                                    subtitle = "Playing inside Viki’s Media House",
                                    isLive = true
                                )
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = WarmGold,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.SportsSoccer,
                                            contentDescription = null,
                                            tint = ForestGreenDeep,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "In-App Fullscreen Match Player Ready",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IvoryBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Add a licensed HLS (.m3u8) or MP4 stream URL in SPORTY_TV_STREAM_URL to watch live matches directly inside this screen.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Ivory.copy(alpha = 0.82f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    activeFullscreenVideo = VideoSource.YouTube(
                                        videoId = "-c8LoR84Xjs",
                                        title = "Live Broadcast Desk (Fullscreen Preview)",
                                        subtitle = "Configure SPORTY_TV_STREAM_URL for direct match video",
                                        isLive = true
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmGold,
                                    contentColor = ForestGreenDeep
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sporty_open_fullscreen_player")
                            ) {
                                Icon(Icons.Filled.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Test In-App Fullscreen Player")
                            }
                        }
                    }
                }
            }

            if (scheduleState is SportyScheduleState.Loaded && scheduleState.note.isNotBlank()) {
                item {
                    Text(
                        text = scheduleState.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MatchFilter.entries) { filter ->
                        val chipLabel = if (filter == MatchFilter.LIVE && liveCount > 0) {
                            "Live ($liveCount)"
                        } else filter.label
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(chipLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreen,
                                selectedLabelColor = WarmGold
                            ),
                            modifier = Modifier.testTag("sporty_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            if (scheduleState is SportyScheduleState.Loading && allMatches.isEmpty()) {
                item { LoadingStateCard("Syncing live football schedules...") }
            } else if (scheduleState is SportyScheduleState.Error && allMatches.isEmpty()) {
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
                        title = "No ${selectedFilter.label.lowercase()} matches",
                        message = "Switch to 'All' or pull down to refresh the live schedule.",
                        icon = Icons.Filled.Schedule
                    )
                }
            } else {
                items(filteredMatches, key = { it.id }) { match ->
                    SportyMatchCard(
                        match = match,
                        onWatchInApp = {
                            when {
                                !match.streamUrl.isNullOrBlank() -> {
                                    activeFullscreenVideo = VideoSource.DirectStream(
                                        url = match.streamUrl,
                                        title = "${match.homeTeam} vs ${match.awayTeam}",
                                        subtitle = "${match.leagueName} • ${match.statusDetail}",
                                        isLive = match.status == MatchStatus.LIVE
                                    )
                                }
                                !match.youtubeVideoId.isNullOrBlank() -> {
                                    activeFullscreenVideo = VideoSource.YouTube(
                                        videoId = match.youtubeVideoId,
                                        title = "${match.homeTeam} vs ${match.awayTeam}",
                                        subtitle = match.leagueName,
                                        isLive = match.status == MatchStatus.LIVE
                                    )
                                }
                                else -> {
                                    activeFullscreenVideo = null
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    activeFullscreenVideo?.let { src ->
        FullscreenVideoDialog(
            source = src,
            onDismiss = { activeFullscreenVideo = null }
        )
    }
}

@Composable
private fun SportyMatchCard(
    match: SportyMatchItem,
    onWatchInApp: () -> Unit
) {
    val badgeColor = when (match.status) {
        MatchStatus.LIVE -> AlertCrimson
        MatchStatus.UPCOMING -> ForestGreen
        MatchStatus.FINISHED -> MaterialTheme.colorScheme.outline
    }
    val hasPlayableStream = !match.streamUrl.isNullOrBlank() || !match.youtubeVideoId.isNullOrBlank()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = hasPlayableStream, onClick = onWatchInApp)
            .testTag("match_card_${match.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            width = if (match.status == MatchStatus.LIVE) 1.5.dp else 1.dp,
            color = if (match.status == MatchStatus.LIVE) AlertCrimson.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (match.isSportyTvLeague) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Sporty TV league",
                            tint = WarmGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = match.leagueName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeColor
                ) {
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

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamColumn(
                    name = match.homeTeam,
                    abbr = match.homeAbbr,
                    logoUrl = match.homeLogoUrl,
                    modifier = Modifier.weight(1f)
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    if (match.status == MatchStatus.UPCOMING) {
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "${match.homeScore}  -  ${match.awayScore}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (match.status == MatchStatus.LIVE) AlertCrimson else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = match.statusDetail,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (match.status == MatchStatus.LIVE) StatusLiveGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                TeamColumn(
                    name = match.awayTeam,
                    abbr = match.awayAbbr,
                    logoUrl = match.awayLogoUrl,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = SportyTvRepository.formatLocalDateTime(match.kickoffUtcMs),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                    if (match.venue.isNotBlank()) {
                        Text(
                            text = match.venue,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (hasPlayableStream) {
                    Button(
                        onClick = onWatchInApp,
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Watch", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Text(
                        text = if (match.isSportyTvLeague) "Sporty TV League" else "Scoreboard",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (match.isSportyTvLeague) StatusAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamColumn(
    name: String,
    abbr: String,
    logoUrl: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!logoUrl.isNullOrBlank()) {
            SmartEditorialImage(
                imageUrl = logoUrl,
                fallbackResId = R.drawable.img_sports_arena,
                contentDescription = name,
                isLogo = true,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = abbr.take(3),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
