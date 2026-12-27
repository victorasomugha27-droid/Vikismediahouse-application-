package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DiscoverMediaItem
import com.example.data.DiscoverSourceType
import com.example.data.MatchStatus
import com.example.data.SportyMatchItem
import com.example.data.SportyScheduleState
import com.example.data.SportyTvRepository
import com.example.data.VideoSource
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FullscreenVideoDialog
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.SkeletonMediaCard
import com.example.ui.components.SmartEditorialImage
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.SportsArenaNavy
import com.example.ui.theme.SportsLiveRed
import com.example.ui.theme.WarmGold

sealed interface DiscoverUiState {
    data object Loading : DiscoverUiState
    data class Loaded(
        val items: List<DiscoverMediaItem>,
        val note: String,
        val isRefreshing: Boolean = false
    ) : DiscoverUiState
    data class Error(
        val message: String,
        val cachedItems: List<DiscoverMediaItem> = emptyList()
    ) : DiscoverUiState
}

/**
 * Module 1: In-App Live Games, Films & Download Hub (Google-Powered Discovery).
 * Zero external browser redirects — streams & trailers play inside FullscreenVideoDialog
 * and downloadable media routes directly into DownloadManagerService.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverWatchScreen(
    discoverState: DiscoverUiState,
    sportyScheduleState: SportyScheduleState,
    activeDownloadsCount: Int,
    onSearch: (String) -> Unit,
    onDownloadItem: (title: String, url: String, mimeType: String, quality: String) -> Unit,
    onOpenDownloadsLibrary: () -> Unit,
    onOpenFootballHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var playingSource by remember { mutableStateOf<VideoSource?>(null) }

    val filters = listOf("All", "Live Matches", "Films", "Trailers", "Audio", "Downloadable")

    val liveMatchItems = remember(sportyScheduleState) {
        val raw = when (sportyScheduleState) {
            is SportyScheduleState.Loaded -> sportyScheduleState.matches
            is SportyScheduleState.Error -> sportyScheduleState.cachedMatches
            SportyScheduleState.Loading -> emptyList()
        }
        raw.filter { it.status == MatchStatus.LIVE || it.isTopGame }
            .take(12)
            .map { m ->
                val vSrc: VideoSource? = when {
                    !m.streamUrl.isNullOrBlank() -> VideoSource.DirectStream(
                        url = m.streamUrl,
                        title = "${m.homeTeam} vs ${m.awayTeam}",
                        subtitle = "${m.leagueName} • ${m.statusDetail}",
                        isLive = m.status == MatchStatus.LIVE
                    )
                    !m.youtubeVideoId.isNullOrBlank() -> VideoSource.YouTube(
                        videoId = m.youtubeVideoId,
                        title = m.highlightLabel ?: "${m.homeTeam} vs ${m.awayTeam}",
                        subtitle = m.leagueName,
                        isLive = m.status == MatchStatus.LIVE
                    )
                    else -> null
                }
                DiscoverMediaItem(
                    id = "match_${m.id}",
                    title = "${m.homeTeam} vs ${m.awayTeam}",
                    subtitle = "${m.leagueName} • ${if (m.status == MatchStatus.UPCOMING) SportyTvRepository.formatLocalDateTime(m.kickoffUtcMs) else "${m.homeScore}-${m.awayScore} (${m.statusDetail})"}",
                    thumbnailUrl = m.homeLogoUrl ?: m.awayLogoUrl,
                    qualityBadge = if (m.status == MatchStatus.LIVE) "LIVE" else "MATCH",
                    sourceType = DiscoverSourceType.LIVE_MATCH,
                    sourceName = m.leagueName,
                    videoSource = vSrc,
                    isDownloadable = false
                )
            }
    }

    val mediaItems = when (discoverState) {
        is DiscoverUiState.Loaded -> discoverState.items
        is DiscoverUiState.Error -> discoverState.cachedItems
        DiscoverUiState.Loading -> emptyList()
    }
    val allItems = remember(liveMatchItems, mediaItems) {
        liveMatchItems + mediaItems
    }
    val filteredItems = remember(allItems, selectedFilter) {
        when (selectedFilter) {
            "Live Matches" -> allItems.filter { it.sourceType == DiscoverSourceType.LIVE_MATCH }
            "Films" -> allItems.filter { it.sourceType == DiscoverSourceType.FILM }
            "Trailers" -> allItems.filter { it.sourceType == DiscoverSourceType.TRAILER }
            "Audio" -> allItems.filter { it.sourceType == DiscoverSourceType.AUDIO }
            "Downloadable" -> allItems.filter { it.isDownloadable && !it.downloadUrl.isNullOrBlank() }
            else -> allItems
        }
    }
    val isRefreshing = (discoverState as? DiscoverUiState.Loaded)?.isRefreshing == true

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { onSearch(query) },
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorialSectionHeader(
                        eyebrow = "Zero Browser Redirects",
                        title = "Discover & Watch",
                        subtitle = "Live games, open-access films, official trailers & direct downloads.",
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onOpenDownloadsLibrary,
                        modifier = Modifier.testTag("discover_open_downloads")
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (activeDownloadsCount > 0) "Library ($activeDownloadsCount)" else "Library", maxLines = 1)
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search films, trailers, documentaries, highlights...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            IconButton(onClick = {
                                query = ""
                                onSearch("")
                            }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear")
                            }
                        } else {
                            IconButton(onClick = { onSearch(query) }) {
                                Icon(Icons.Filled.Search, contentDescription = "Run search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { chip ->
                        FilterChip(
                            selected = selectedFilter == chip,
                            onClick = { selectedFilter = chip },
                            label = { Text(chip) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreen,
                                selectedLabelColor = WarmGold
                            ),
                            modifier = Modifier.testTag("discover_filter_${chip.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }

            if (discoverState is DiscoverUiState.Error) {
                item {
                    OfflineStatusBanner(
                        message = discoverState.message,
                        onRetry = { onSearch(query) }
                    )
                }
            } else if (discoverState is DiscoverUiState.Loaded && discoverState.note.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = discoverState.note,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            if (discoverState is DiscoverUiState.Loading && mediaItems.isEmpty()) {
                items(4) { SkeletonMediaCard() }
            } else if (filteredItems.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No media found",
                        message = "Try another keyword or clear your filter to view live matches, CC films, and trailers.",
                        icon = Icons.Filled.Movie
                    )
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    DiscoverMediaCard(
                        item = item,
                        onWatchInApp = {
                            if (item.videoSource != null) {
                                playingSource = item.videoSource
                            } else if (item.sourceType == DiscoverSourceType.LIVE_MATCH) {
                                onOpenFootballHub()
                            }
                        },
                        onDownload = {
                            val url = item.downloadUrl ?: return@DiscoverMediaCard
                            onDownloadItem(item.title, url, item.downloadMimeType, item.qualityBadge)
                        }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    playingSource?.let { src ->
        FullscreenVideoDialog(
            source = src,
            onDismiss = { playingSource = null }
        )
    }
}

@Composable
private fun DiscoverMediaCard(
    item: DiscoverMediaItem,
    onWatchInApp: () -> Unit,
    onDownload: () -> Unit
) {
    val badgeColor = when (item.sourceType) {
        DiscoverSourceType.LIVE_MATCH -> if (item.qualityBadge == "LIVE") SportsLiveRed else SportsArenaNavy
        DiscoverSourceType.FILM -> ForestGreen
        DiscoverSourceType.TRAILER -> Color(0xFF7B4A00)
        DiscoverSourceType.AUDIO -> Color(0xFF1F4D7A)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onWatchInApp)
            .testTag("discover_card_${item.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            if (!item.thumbnailUrl.isNullOrBlank()) {
                SmartEditorialImage(
                    imageUrl = item.thumbnailUrl,
                    fallbackResId = null,
                    contentDescription = item.title,
                    isLogo = item.sourceType == DiscoverSourceType.LIVE_MATCH,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (item.sourceType == DiscoverSourceType.LIVE_MATCH) 112.dp else 178.dp)
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(6.dp), color = badgeColor) {
                        Text(
                            text = item.qualityBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${item.sourceType.label} • ${item.sourceName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onWatchInApp,
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = IvoryBright),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (item.sourceType == DiscoverSourceType.LIVE_MATCH && item.videoSource == null) {
                                Icons.Filled.LiveTv
                            } else {
                                Icons.Filled.PlayArrow
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                item.videoSource != null -> "Play In-App"
                                item.sourceType == DiscoverSourceType.LIVE_MATCH -> "Match Center"
                                else -> "Open"
                            },
                            maxLines = 1
                        )
                    }
                    if (item.isDownloadable && !item.downloadUrl.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = onDownload,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
