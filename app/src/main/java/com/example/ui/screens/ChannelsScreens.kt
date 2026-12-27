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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.AudioSource
import com.example.data.BrandCatalog
import com.example.data.FilmReleaseItem
import com.example.data.MediaBookmark
import com.example.data.MediaCatalog
import com.example.data.MediaChannelItem
import com.example.data.MediaType
import com.example.data.SongUpdateItem
import com.example.data.SportyTvVideoItem
import com.example.data.VideoSource
import com.example.media.AudioPlayerState
import com.example.media.SpotifySessionState
import com.example.ui.components.ChannelDirectoryCard
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.HonestStreamStandbyCard
import com.example.ui.components.InAppVideoPlayer
import com.example.ui.components.SmartEditorialImage
import com.example.ui.components.SpotifyEmbedPlayer
import com.example.ui.components.YouTubeEmbedPlayer
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.WarmGold

@Composable
fun VikisTvScreen(
    bookmarks: List<MediaBookmark>,
    onToggleBookmark: (MediaChannelItem, Boolean) -> Unit,
    sportyTvVideos: List<SportyTvVideoItem> = emptyList(),
    isRefreshingSportyTv: Boolean = false,
    onRefreshSportyTv: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val channels = BrandCatalog.tvChannels
    var selectedChannelId by remember { mutableStateOf(channels.first().id) }
    var selectedSportyVideo by remember { mutableStateOf<SportyTvVideoItem?>(null) }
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
                eyebrow = "Broadcast & Live YouTube",
                title = "Viki’s TV",
                subtitle = "Watch live SportyTV football streams & news channels embedded right here."
            )
        }
        item {
            val activeSporty = selectedSportyVideo
            val ytId = activeSporty?.videoId ?: selectedChannel.youtubeVideoId
            val playerTitle = activeSporty?.title ?: selectedChannel.title
            val playerSubtitle = activeSporty?.let { "SportyTV Official • ${it.publishedLabel}" } ?: selectedChannel.subtitle
            val isLiveStream = activeSporty?.isLiveOrMatch ?: true

            if (!ytId.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        YouTubeEmbedPlayer(
                            videoId = ytId,
                            title = playerTitle,
                            externalUrl = null,
                            isLive = isLiveStream
                        )
                        Text(
                            text = playerSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                HonestStreamStandbyCard(
                    channelTitle = selectedChannel.title,
                    channelTypeLabel = "${selectedChannel.type.label} • ${selectedChannel.durationOrSlot ?: selectedChannel.scheduleOrTag}",
                    bannerResId = selectedChannel.imageResId ?: R.drawable.img_hero_studio
                )
            }
        }
        // SportyTV Live Football Matches & Highlights (embedded from official YouTube channel)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SPORTYTV LIVE FOOTBALL • YOUTUBE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Matches & Highlights",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap any SportyTV match or show to watch embedded inside Viki’s TV.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onRefreshSportyTv,
                    modifier = Modifier.testTag("refresh_sportytv_youtube")
                ) {
                    if (isRefreshingSportyTv) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ForestGreen)
                    } else {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh SportyTV streams", tint = ForestGreen)
                    }
                }
            }
        }
        if (sportyTvVideos.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(sportyTvVideos, key = { "stv_yt_${it.videoId}" }) { vid ->
                        val isSel = selectedSportyVideo?.videoId == vid.videoId
                        Card(
                            modifier = Modifier
                                .width(224.dp)
                                .clickable { selectedSportyVideo = vid }
                                .testTag("sportytv_video_${vid.videoId}"),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSel) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            border = BorderStroke(
                                width = if (isSel) 1.5.dp else 1.dp,
                                color = if (isSel) WarmGold else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column {
                                SmartEditorialImage(
                                    imageUrl = vid.thumbnailUrl,
                                    fallbackResId = R.drawable.img_sports_arena,
                                    contentDescription = vid.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(126.dp)
                                )
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (vid.isLiveOrMatch) Color(0xFFD32F2F) else ForestGreen
                                    ) {
                                        Text(
                                            text = if (vid.isLiveOrMatch) "SPORTYTV MATCH" else "SPORTYTV",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = vid.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = vid.publishedLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        // Quick in-app live news channel switcher (no external browser redirects)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MediaCatalog.youtubeLiveNewsChannels, key = { "quick_${it.id}" }) { liveChan ->
                    OutlinedButton(
                        onClick = {
                            selectedSportyVideo = null
                            selectedChannelId = liveChan.id
                        },
                        modifier = Modifier.testTag("quick_live_${liveChan.id}")
                    ) {
                        Text(liveChan.title.removeSuffix(" Live"))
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
        items(visibleChannels, key = { it.id }) { channel ->
            val isSaved = bookmarkedIds.contains(channel.id)
            ChannelDirectoryCard(
                item = channel,
                isSelected = channel.id == selectedChannel.id,
                isBookmarked = isSaved,
                onSelect = {
                    selectedSportyVideo = null
                    selectedChannelId = channel.id
                },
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
    audioState: AudioPlayerState,
    spotifyState: SpotifySessionState,
    onPlayTrack: (SongUpdateItem, List<SongUpdateItem>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSwitchToSpotifyFallback: () -> Unit,
    onReturnToPrimary: () -> Unit,
    onConnectSpotify: () -> Unit,
    onDisconnectSpotify: () -> Unit,
    onToggleBookmark: (MediaChannelItem, Boolean) -> Unit,
    liveSongs: List<SongUpdateItem> = emptyList(),
    isRefreshingReleases: Boolean = false,
    onRefreshReleases: () -> Unit = {},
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
                audioState = audioState,
                spotifyState = spotifyState,
                onPlayTrack = onPlayTrack,
                onTogglePlayPause = onTogglePlayPause,
                onNextTrack = onNextTrack,
                onPreviousTrack = onPreviousTrack,
                onSeekTo = onSeekTo,
                onVolumeChange = onVolumeChange,
                onSwitchToSpotifyFallback = onSwitchToSpotifyFallback,
                onReturnToPrimary = onReturnToPrimary,
                onConnectSpotify = onConnectSpotify,
                onDisconnectSpotify = onDisconnectSpotify,
                onToggleBookmark = onToggleBookmark,
                liveSongs = liveSongs,
                isRefreshingReleases = isRefreshingReleases,
                onRefreshReleases = onRefreshReleases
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
    audioState: AudioPlayerState,
    spotifyState: SpotifySessionState,
    onPlayTrack: (SongUpdateItem, List<SongUpdateItem>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSwitchToSpotifyFallback: () -> Unit,
    onReturnToPrimary: () -> Unit,
    onConnectSpotify: () -> Unit,
    onDisconnectSpotify: () -> Unit,
    onToggleBookmark: (MediaChannelItem, Boolean) -> Unit,
    liveSongs: List<SongUpdateItem>,
    isRefreshingReleases: Boolean,
    onRefreshReleases: () -> Unit
) {
    val ytMusicVideos = MediaCatalog.youtubeMusicVideos
    var selectedYtId by remember { mutableStateOf(ytMusicVideos.first().id) }
    val selectedYt = ytMusicVideos.firstOrNull { it.id == selectedYtId } ?: ytMusicVideos.first()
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
                eyebrow = "Free Audio & YouTube Music",
                title = "Music Lounge",
                subtitle = "Stream free audio directly inside the app or watch official YouTube music channels."
            )
        }

        // Embedded Audio Player Card (Primary Media3 ExoPlayer + Automatic Spotify Fallback)
        item {
            val isSpotifyMode = audioState.activeSource == AudioSource.SPOTIFY_FALLBACK
            val spotifyAccent = Color(0xFF1DB954)
            val activeTrack = audioState.currentTrack ?: BrandCatalog.songUpdates.first()
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = ForestGreenDeep),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Explicit Active Playback Source Indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSpotifyMode) spotifyAccent.copy(alpha = 0.2f) else WarmGold.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, if (isSpotifyMode) spotifyAccent else WarmGold)
                        ) {
                            Text(
                                text = if (isSpotifyMode) "SPOTIFY FALLBACK" else "PRIMARY AUDIO PLAYER",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSpotifyMode) Color(0xFF6CE296) else WarmGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (isSpotifyMode) onReturnToPrimary() else onSwitchToSpotifyFallback()
                            },
                            border = BorderStroke(1.dp, Ivory.copy(alpha = 0.4f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = null,
                                tint = IvoryBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSpotifyMode) "Primary" else "Spotify",
                                style = MaterialTheme.typography.labelSmall,
                                color = IvoryBright
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isSpotifyMode) {
                        if (!audioState.fallbackReason.isNullOrBlank()) {
                            Text(
                                text = audioState.fallbackReason,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmGold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        Text(
                            text = if (spotifyState.isConnected && spotifyState.currentTrackTitle.isNotBlank()) {
                                "${spotifyState.currentTrackTitle} — ${spotifyState.currentTrackArtist}"
                            } else {
                                "Spotify Account: ${spotifyState.accountHintEmail}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryBright,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                spotifyState.isConnected -> "Connected as ${spotifyState.accountDisplayName.ifBlank { spotifyState.accountHintEmail }}"
                                spotifyState.isSessionExpired -> "Spotify session expired — reconnect to resume remote control."
                                !spotifyState.isConfigured -> "Add SPOTIFY_CLIENT_ID in Secrets for full OAuth remote control. Embedded playlist plays below."
                                else -> "Connect your Spotify account for remote controls, or play the embedded playlist below."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Ivory.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SpotifyEmbedPlayer(playlistId = spotifyState.fallbackPlaylistId)
                        Spacer(modifier = Modifier.height(10.dp))
                        if (spotifyState.errorMessage != null) {
                            Text(
                                text = spotifyState.errorMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmGold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (spotifyState.isConnected) onDisconnectSpotify() else onConnectSpotify()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = spotifyAccent,
                                    contentColor = Color.Black
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("spotify_connect_button")
                            ) {
                                Text(
                                    text = when {
                                        spotifyState.isAuthorizing -> "Connecting..."
                                        spotifyState.isConnected -> "Disconnect Spotify"
                                        spotifyState.isSessionExpired -> "Reconnect Spotify"
                                        else -> "Connect Spotify"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SmartEditorialImage(
                                imageUrl = activeTrack.imageUrl,
                                fallbackResId = activeTrack.imageResId,
                                contentDescription = activeTrack.title,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeTrack.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = audioState.errorMessage ?: "${activeTrack.artist} • ${activeTrack.genre}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Ivory.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (audioState.durationMs > 0L) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Slider(
                                value = audioState.positionMs.toFloat().coerceIn(0f, audioState.durationMs.toFloat()),
                                onValueChange = { onSeekTo(it.toLong()) },
                                valueRange = 0f..audioState.durationMs.toFloat().coerceAtLeast(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = WarmGold,
                                    activeTrackColor = WarmGold,
                                    inactiveTrackColor = ForestGreen
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatDurationMs(audioState.positionMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Ivory.copy(alpha = 0.72f)
                                )
                                Text(
                                    text = formatDurationMs(audioState.durationMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Ivory.copy(alpha = 0.72f)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    // Shared Playback Controls (Play/Pause, Previous, Next)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onPreviousTrack) {
                            Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous track", tint = IvoryBright, modifier = Modifier.size(30.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (isSpotifyMode) spotifyAccent else WarmGold,
                            modifier = Modifier
                                .size(54.dp)
                                .clickable {
                                    if (!isSpotifyMode && audioState.currentTrack == null) {
                                        onPlayTrack(activeTrack, BrandCatalog.songUpdates)
                                    } else {
                                        onTogglePlayPause()
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                val showingPlay = if (isSpotifyMode) spotifyState.isPlayingRemotely else audioState.isPlaying
                                if (!isSpotifyMode && audioState.isBuffering) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.5.dp,
                                        color = ForestGreenDeep
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (showingPlay) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (showingPlay) "Pause" else "Play",
                                        tint = ForestGreenDeep,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        IconButton(onClick = onNextTrack) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "Next track", tint = IvoryBright, modifier = Modifier.size(30.dp))
                        }
                    }

                    // Volume Slider (wired to ExoPlayer volume or Spotify Web API volume)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Volume",
                            tint = Ivory.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val displayVolume = if (isSpotifyMode) spotifyState.volumePercent / 100f else audioState.volume
                        Slider(
                            value = displayVolume.coerceIn(0f, 1f),
                            onValueChange = onVolumeChange,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = if (isSpotifyMode) spotifyAccent else WarmGold,
                                activeTrackColor = if (isSpotifyMode) spotifyAccent else WarmGold,
                                inactiveTrackColor = ForestGreen
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${(displayVolume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Ivory.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }

        // Embedded YouTube Music Channel Player
        item {
            EditorialSectionHeader(
                eyebrow = "YouTube Music",
                title = "Official Videos & Live Lo-Fi",
                subtitle = "Wizkid, Burna Boy, Davido, Asake, Tems, Ayra Starr, Fela Kuti & Chillhop."
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    YouTubeEmbedPlayer(
                        videoId = selectedYt.youtubeVideoId ?: "jipQpjUA_o8",
                        title = selectedYt.title,
                        externalUrl = selectedYt.youtubeChannelUrl
                    )
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ytMusicVideos, key = { it.id }) { vid ->
                    val isSel = vid.id == selectedYt.id
                    Card(
                        modifier = Modifier
                            .width(184.dp)
                            .clickable { selectedYtId = vid.id },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSel) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(
                            width = if (isSel) 1.5.dp else 1.dp,
                            color = if (isSel) WarmGold else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column {
                            SmartEditorialImage(
                                imageUrl = vid.imageUrl,
                                fallbackResId = vid.imageResId,
                                contentDescription = vid.title,
                                isLogo = vid.imageIsLogo,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp)
                            )
                            Text(
                                text = vid.title,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Live New Song Releases (Nigeria & Global Charts — playable in-app previews)
        if (liveSongs.isNotEmpty() || isRefreshingReleases) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LIVE CHARTS • NIGERIA & GLOBAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "New Song Releases (${liveSongs.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap any trending track to play its in-app audio preview instantly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onRefreshReleases,
                        modifier = Modifier.testTag("refresh_song_releases")
                    ) {
                        if (isRefreshingReleases) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ForestGreen)
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh song releases", tint = ForestGreen)
                        }
                    }
                }
            }
            if (liveSongs.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(liveSongs, key = { it.id }) { song ->
                            val isCurrent = audioState.currentTrack?.id == song.id
                            val isPlayingNow = isCurrent && audioState.isPlaying
                            Card(
                                modifier = Modifier
                                    .width(156.dp)
                                    .clickable { onPlayTrack(song, liveSongs) }
                                    .testTag("release_song_${song.id}"),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrent) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(
                                    width = if (isCurrent) 1.5.dp else 1.dp,
                                    color = if (isCurrent) WarmGold else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column {
                                    SmartEditorialImage(
                                        imageUrl = song.imageUrl,
                                        fallbackResId = song.imageResId,
                                        contentDescription = "${song.title} by ${song.artist}",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(142.dp)
                                    )
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = song.releaseLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.tertiary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                imageVector = if (isPlayingNow) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = null,
                                                tint = ForestGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = song.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = song.artist,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        }

        // Playable Free Audio Library
        item {
            EditorialSectionHeader(
                eyebrow = "Playable Now",
                title = "Free Audio Library (${visibleSongs.size})",
                subtitle = "Tap any track to stream instantly with zero ads or login walls."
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
            val isCurrent = audioState.currentTrack?.id == song.id
            val isPlayingNow = isCurrent && audioState.isPlaying
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlayTrack(song, visibleSongs) }
                    .testTag("song_card_${song.id}"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(
                    width = if (isCurrent) 1.5.dp else 1.dp,
                    color = if (isCurrent) WarmGold else MaterialTheme.colorScheme.outlineVariant
                )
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
                            .size(56.dp)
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
                    IconButton(onClick = { onPlayTrack(song, visibleSongs) }) {
                        Icon(
                            imageVector = when {
                                isPlayingNow -> Icons.Filled.Pause
                                isCurrent && audioState.isBuffering -> Icons.Filled.GraphicEq
                                else -> Icons.Filled.PlayArrow
                            },
                            contentDescription = if (isPlayingNow) "Pause" else "Play track",
                            tint = ForestGreen
                        )
                    }
                    IconButton(
                        onClick = {
                            val asChannelItem = MediaChannelItem(
                                id = song.id,
                                type = MediaType.MUSIC,
                                title = "${song.title} — ${song.artist}",
                                subtitle = "${song.genre} • ${song.duration}",
                                scheduleOrTag = song.releaseLabel,
                                category = song.genre,
                                streamUrl = song.audioUrl
                            )
                            onToggleBookmark(asChannelItem, saved)
                        },
                        modifier = Modifier.testTag("bookmark_${song.id}")
                    ) {
                        Icon(
                            imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (saved) "Remove saved song" else "Save song",
                            tint = if (saved) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoviesScreen(
    bookmarks: List<MediaBookmark>,
    onToggleBookmark: (MediaChannelItem, Boolean) -> Unit,
    liveFilms: List<FilmReleaseItem> = emptyList(),
    isRefreshingReleases: Boolean = false,
    onRefreshReleases: () -> Unit = {},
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
    var inspectedFilm by remember { mutableStateOf<FilmReleaseItem?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Cinema, Trailers & Live YouTube",
                title = "Movies & New Releases",
                subtitle = "Watch trending 2026 film trailers and YouTube channels right inside the app."
            )
        }
        if (liveFilms.isNotEmpty() || isRefreshingReleases) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Movie, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "New Film Releases (${liveFilms.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap any poster for synopsis & in-app trailer preview.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onRefreshReleases,
                        modifier = Modifier.testTag("refresh_film_releases")
                    ) {
                        if (isRefreshingReleases) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ForestGreen)
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh film releases", tint = ForestGreen)
                        }
                    }
                }
            }
            if (liveFilms.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(liveFilms, key = { it.id }) { film ->
                            Card(
                                modifier = Modifier
                                    .width(152.dp)
                                    .clickable { inspectedFilm = film }
                                    .testTag("film_release_${film.id}"),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column {
                                    SmartEditorialImage(
                                        imageUrl = film.posterUrl,
                                        fallbackResId = R.drawable.img_cinema_reel,
                                        contentDescription = film.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(210.dp)
                                    )
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "#${film.rank} • ${film.genre}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = film.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = film.releaseDateLabel,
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
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { inspectedMovie = item }
                    .testTag("movie_card_${item.id}"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    SmartEditorialImage(
                        imageUrl = item.imageUrl,
                        fallbackResId = item.imageResId ?: R.drawable.img_cinema_reel,
                        contentDescription = item.title,
                        isLogo = item.imageIsLogo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp)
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!movie.youtubeVideoId.isNullOrBlank()) {
                    YouTubeEmbedPlayer(
                        videoId = movie.youtubeVideoId,
                        title = movie.title,
                        externalUrl = movie.youtubeChannelUrl
                    )
                } else {
                    SmartEditorialImage(
                        imageUrl = movie.imageUrl,
                        fallbackResId = movie.imageResId ?: R.drawable.img_cinema_reel,
                        contentDescription = movie.title,
                        isLogo = movie.imageIsLogo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                Text(
                    text = listOfNotNull(movie.category, movie.durationOrSlot).joinToString(" • "),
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
                if (movie.youtubeVideoId.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Direct video playback for this feature activates once a licensed streaming link is configured.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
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
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    inspectedFilm?.let { film ->
        val asChannel = MediaChannelItem(
            id = film.id,
            type = MediaType.MOVIE,
            title = film.title,
            subtitle = "${film.director} • ${film.genre}",
            scheduleOrTag = film.releaseDateLabel,
            category = film.genre,
            streamUrl = film.trailerUrl,
            imageUrl = film.posterUrl
        )
        val isSaved = bookmarkedIds.contains(film.id)
        ModalBottomSheet(
            onDismissRequest = { inspectedFilm = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!film.trailerUrl.isNullOrBlank()) {
                    InAppVideoPlayer(
                        source = VideoSource.DirectStream(
                            url = film.trailerUrl,
                            title = film.title,
                            subtitle = "${film.genre} • Trailer Preview",
                            isLive = false
                        )
                    )
                } else {
                    SmartEditorialImage(
                        imageUrl = film.posterUrl,
                        fallbackResId = R.drawable.img_cinema_reel,
                        contentDescription = film.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                Text(
                    text = "#${film.rank} Chart Release • ${film.genre} • ${film.releaseDateLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = film.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Director / Studio: ${film.director}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = film.summary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Button(
                    onClick = {
                        onToggleBookmark(asChannel, isSaved)
                        inspectedFilm = null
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
                Text(
                    text = "Film artwork & trailer preview via public iTunes Chart RSS.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(20.dp))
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
