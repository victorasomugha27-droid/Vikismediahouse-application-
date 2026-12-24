package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BrandCatalog
import com.example.data.MediaBookmark
import com.example.data.MediaChannelItem
import com.example.data.MediaType
import com.example.ui.components.ChannelDirectoryCard
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.HonestStreamStandbyCard
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.WarmGold

@Composable
fun VikisTvScreen(
    bookmarks: List<MediaBookmark>,
    onToggleBookmark: (MediaChannelItem, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    ChannelStandbyScreen(
        eyebrow = "Section 2 • Broadcast",
        title = "Viki’s TV",
        subtitle = "Live channels directory. Playback stays paused until verified legal stream URLs are configured.",
        bannerResId = R.drawable.img_hero_studio,
        channels = BrandCatalog.tvChannels,
        bookmarks = bookmarks,
        onToggleBookmark = onToggleBookmark,
        modifier = modifier
    )
}

@Composable
fun AudioHubScreen(
    initialTab: Int = 0,
    bookmarks: List<MediaBookmark>,
    onToggleBookmark: (MediaChannelItem, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = WarmGold,
                    height = 3.dp
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Music Lounge") },
                icon = { Icon(Icons.Filled.LibraryMusic, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("audio_tab_music")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Radio") },
                icon = { Icon(Icons.Filled.Podcasts, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("audio_tab_radio")
            )
        }

        if (selectedTab == 0) {
            ChannelStandbyScreen(
                eyebrow = "Section 3 • Curated Sound",
                title = "Music Lounge",
                subtitle = "Afrobeats, Highlife, Gospel & Acoustic channels awaiting authorized audio stream URLs.",
                bannerResId = R.drawable.img_music_lounge,
                channels = BrandCatalog.musicChannels,
                bookmarks = bookmarks,
                onToggleBookmark = onToggleBookmark
            )
        } else {
            ChannelStandbyScreen(
                eyebrow = "Section 5 • Live Audio",
                title = "Radio Stations",
                subtitle = "Regional talk, trade updates, and evening programmes awaiting verified broadcast URLs.",
                bannerResId = R.drawable.img_music_lounge,
                channels = BrandCatalog.radioStations,
                bookmarks = bookmarks,
                onToggleBookmark = onToggleBookmark
            )
        }
    }
}

@Composable
fun MoviesScreen(
    bookmarks: List<MediaBookmark>,
    onToggleBookmark: (MediaChannelItem, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val allItems = BrandCatalog.moviesAndVideos
    val categories = remember { listOf("All") + allItems.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("All") }
    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") allItems else allItems.filter { it.category == selectedCategory }
    }
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.mediaId }.toSet() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Section 6 • Cinema",
                title = "Movies & Videos",
                subtitle = "Documentaries, regional short films, and studio sessions. Licensed video URLs are not yet configured."
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_cinema_reel),
                        contentDescription = "Viki's Media House screening room",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = null,
                                tint = StatusAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "VIDEO STREAMING PENDING CONFIGURATION",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "No placeholder video URLs are embedded. Save titles to your watchlist now and play them once authorized video links are published.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen,
                            selectedLabelColor = WarmGold
                        )
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { item ->
            val saved = bookmarkedIds.contains(item.id)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.scheduleOrTag.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Playback unavailable until licensed URL is added",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusAmber
                        )
                    }
                    IconButton(
                        onClick = { onToggleBookmark(item, saved) },
                        modifier = Modifier.testTag("bookmark_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (saved) "Remove from watchlist" else "Save to watchlist",
                            tint = if (saved) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelStandbyScreen(
    eyebrow: String,
    title: String,
    subtitle: String,
    bannerResId: Int,
    channels: List<MediaChannelItem>,
    bookmarks: List<MediaBookmark>,
    onToggleBookmark: (MediaChannelItem, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedChannelId by remember(channels) { mutableStateOf(channels.firstOrNull()?.id.orEmpty()) }
    val selectedChannel = channels.firstOrNull { it.id == selectedChannelId } ?: channels.firstOrNull()
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.mediaId }.toSet() }

    val categories = remember(channels) { listOf("All") + channels.map { it.category }.distinct() }
    var selectedCategory by remember(channels) { mutableStateOf("All") }
    val visibleChannels = remember(selectedCategory, channels) {
        if (selectedCategory == "All") channels else channels.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = eyebrow,
                title = title,
                subtitle = subtitle
            )
        }
        if (selectedChannel != null) {
            item {
                HonestStreamStandbyCard(
                    channelTitle = selectedChannel.title,
                    channelTypeLabel = "${selectedChannel.type.label} • ${selectedChannel.scheduleOrTag}",
                    bannerResId = bannerResId
                )
            }
        }
        if (categories.size > 2) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreen,
                                selectedLabelColor = WarmGold
                            )
                        )
                    }
                }
            }
        }
        items(visibleChannels, key = { it.id }) { channel ->
            val isSaved = bookmarkedIds.contains(channel.id)
            ChannelDirectoryCard(
                item = channel,
                isSelected = channel.id == selectedChannel?.id,
                isBookmarked = isSaved,
                onSelect = { selectedChannelId = channel.id },
                onToggleBookmark = { onToggleBookmark(channel, isSaved) }
            )
        }
    }
}
