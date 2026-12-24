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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.BookmarkBorder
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.example.data.SongUpdateItem
import com.example.ui.components.ChannelDirectoryCard
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.HonestStreamStandbyCard
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.WarmGold

@Composable
fun VikisTvScreen(
    bookmarks: List<MediaBookmark>,
    onToggleBookmark: (MediaChannelItem, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val channels = BrandCatalog.tvChannels
    var selectedChannelId by remember { mutableStateOf(channels.first().id) }
    val selectedChannel = channels.firstOrNull { it.id == selectedChannelId } ?: channels.first()
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.mediaId }.toSet() }
    val categories = remember { listOf("All") + channels.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("All") }
    val visibleChannels = remember(selectedCategory) {
        if (selectedCategory == "All") channels else channels.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Broadcast",
                title = "Viki’s TV",
                subtitle = "${channels.size} channels and today’s full programme lineup."
            )
        }
        item {
            HonestStreamStandbyCard(
                channelTitle = selectedChannel.title,
                channelTypeLabel = "${selectedChannel.type.label} • ${selectedChannel.durationOrSlot ?: selectedChannel.scheduleOrTag}",
                bannerResId = selectedChannel.imageResId ?: R.drawable.img_hero_studio
            )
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
        items(visibleChannels, key = { it.id }) { channel ->
            val isSaved = bookmarkedIds.contains(channel.id)
            ChannelDirectoryCard(
                item = channel,
                isSelected = channel.id == selectedChannel.id,
                isBookmarked = isSaved,
                onSelect = { selectedChannelId = channel.id },
                onToggleBookmark = { onToggleBookmark(channel, isSaved) }
            )
        }
        item {
            EditorialSectionHeader(
                eyebrow = "Programme Guide",
                title = "Today’s Broadcast Lineup",
                subtitle = "Planned broadcast slots across our desks."
            )
        }
        items(BrandCatalog.tvScheduleToday, key = { it.id }) { slot ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = slot.imageResId),
                        contentDescription = slot.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 88.dp, height = 72.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = WarmGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${slot.timeSlot} • ${slot.desk.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = slot.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = slot.summary,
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
            MusicLoungeScreen(
                bookmarks = bookmarks,
                onToggleBookmark = onToggleBookmark
            )
        } else {
            // Radio tab intentionally left completely unchanged as requested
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
private fun MusicLoungeScreen(
    bookmarks: List<MediaBookmark>,
    onToggleBookmark: (MediaChannelItem, Boolean) -> Unit
) {
    val channels = BrandCatalog.musicChannels
    var selectedChannelId by remember { mutableStateOf(channels.first().id) }
    val selectedChannel = channels.firstOrNull { it.id == selectedChannelId } ?: channels.first()
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.mediaId }.toSet() }

    val songGenres = remember { listOf("All") + BrandCatalog.songUpdates.map { it.genre }.distinct() }
    var selectedSongGenre by remember { mutableStateOf("All") }
    val visibleSongs = remember(selectedSongGenre) {
        if (selectedSongGenre == "All") BrandCatalog.songUpdates
        else BrandCatalog.songUpdates.filter { it.genre == selectedSongGenre }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Curated Sound",
                title = "Music Lounge",
                subtitle = "${channels.size} listening rooms and ${BrandCatalog.songUpdates.size} curated songs."
            )
        }
        item {
            HonestStreamStandbyCard(
                channelTitle = selectedChannel.title,
                channelTypeLabel = "${selectedChannel.type.label} • ${selectedChannel.durationOrSlot ?: selectedChannel.scheduleOrTag}",
                bannerResId = selectedChannel.imageResId ?: R.drawable.img_afrobeats_stage
            )
        }
        item {
            EditorialSectionHeader(
                eyebrow = "Selection",
                title = "Songs & Studio Sessions",
                subtitle = "Bookmark favorites to your library."
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(songGenres) { genre ->
                    FilterChip(
                        selected = selectedSongGenre == genre,
                        onClick = { selectedSongGenre = genre },
                        label = { Text(genre) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen,
                            selectedLabelColor = WarmGold
                        )
                    )
                }
            }
        }
        items(visibleSongs, key = { it.id }) { song ->
            val saved = bookmarkedIds.contains(song.id)
            SongUpdateCard(
                song = song,
                isBookmarked = saved,
                onToggleBookmark = {
                    val asChannelItem = MediaChannelItem(
                        id = song.id,
                        type = MediaType.MUSIC,
                        title = "${song.title} — ${song.artist}",
                        subtitle = "${song.genre} • ${song.duration} • ${song.releaseLabel}",
                        scheduleOrTag = song.releaseLabel,
                        category = song.genre,
                        streamUrl = null
                    )
                    onToggleBookmark(asChannelItem, saved)
                }
            )
        }
        item {
            EditorialSectionHeader(
                eyebrow = "Channels",
                title = "All Music Lounge Channels"
            )
        }
        items(channels, key = { it.id }) { channel ->
            val isSaved = bookmarkedIds.contains(channel.id)
            ChannelDirectoryCard(
                item = channel,
                isSelected = channel.id == selectedChannel.id,
                isBookmarked = isSaved,
                onSelect = { selectedChannelId = channel.id },
                onToggleBookmark = { onToggleBookmark(channel, isSaved) }
            )
        }
    }
}

@Composable
private fun SongUpdateCard(
    song: SongUpdateItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("song_card_${song.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = song.imageResId),
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${song.genre} • ${song.duration}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${song.artist} • ${song.mood}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("bookmark_${song.id}")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove saved song" else "Save song",
                    tint = if (isBookmarked) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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
    var inspectedMovie by remember { mutableStateOf<MediaChannelItem?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Cinema & Video",
                title = "Movies & News Videos",
                subtitle = "${allItems.size} news briefings, documentaries, shorts, and concert films."
            )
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
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { inspectedMovie = item }
                    .testTag("movie_card_${item.id}"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = item.imageResId ?: R.drawable.img_cinema_reel),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = listOfNotNull(item.category, item.durationOrSlot)
                                    .joinToString(" • "),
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

    inspectedMovie?.let { movie ->
        val isSaved = bookmarkedIds.contains(movie.id)
        ModalBottomSheet(
            onDismissRequest = { inspectedMovie = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = movie.imageResId ?: R.drawable.img_cinema_reel),
                    contentDescription = movie.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Text(
                    text = "${movie.scheduleOrTag.uppercase()} • ${movie.durationOrSlot.orEmpty()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = movie.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Playback unavailable until an authorized, licensed video URL is configured.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Button(
                    onClick = {
                        onToggleBookmark(movie, isSaved)
                        inspectedMovie = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isSaved) "Remove from Watchlist" else "Save to Watchlist")
                }
                Spacer(modifier = Modifier.height(18.dp))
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
