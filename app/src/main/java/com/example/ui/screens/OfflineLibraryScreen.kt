package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LiveNewsRepository
import com.example.data.OfflineArticleRecord
import com.example.data.OfflineLibraryState
import com.example.data.OfflineMovieRecord
import com.example.data.OfflineSaveStatus
import com.example.data.VideoSource
import com.example.media.DownloadManagerService
import com.example.ui.components.ArticleReaderControlsBar
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InAppVideoPlayer
import com.example.ui.components.SmartEditorialImage
import com.example.ui.components.rememberArticleTts
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.SportsLiveRed
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusLiveGreen
import com.example.ui.theme.WarmGold

private enum class OfflineFilter(val label: String) {
    ALL("All"),
    ARTICLES("Articles"),
    MOVIES("Movies")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineLibraryScreen(
    offlineState: OfflineLibraryState,
    onRemoveArticle: (String) -> Unit,
    onRemoveMovie: (String) -> Unit,
    onRetryMovie: (String) -> Unit,
    onClearAll: () -> Unit,
    wifiOnlySync: Boolean = true,
    onToggleWifiOnlySync: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var filter by rememberSaveable { mutableStateOf(OfflineFilter.ALL) }
    var readingArticle by remember { mutableStateOf<OfflineArticleRecord?>(null) }
    var viewingMovie by remember { mutableStateOf<OfflineMovieRecord?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    var readerTextScale by remember { mutableFloatStateOf(1.0f) }
    val articleTts = rememberArticleTts()

    val showArticles = filter == OfflineFilter.ALL || filter == OfflineFilter.ARTICLES
    val showMovies = filter == OfflineFilter.ALL || filter == OfflineFilter.MOVIES

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "No Internet Needed",
                title = "Offline Saved Library",
                subtitle = "Bookmarked news articles and direct movie files cached privately on your device."
            )
        }

        // Storage Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = ForestGreenDeep)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = WarmGold
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = ForestGreenDeep,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Device Cache Ready",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Storage used: ${DownloadManagerService.formatBytes(offlineState.totalStorageBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmGold
                            )
                        }
                        if (offlineState.totalCount > 0) {
                            TextButton(
                                onClick = { confirmClear = true },
                                modifier = Modifier.testTag("offline_clear_all_button")
                            ) {
                                Text("Clear All", color = IvoryBright)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OfflineStatPill(
                            count = offlineState.articles.size.toString(),
                            label = "Articles",
                            modifier = Modifier.weight(1f)
                        )
                        OfflineStatPill(
                            count = offlineState.movies.count { it.status == OfflineSaveStatus.READY && it.hasLocalVideo }.toString(),
                            label = "Videos Ready",
                            modifier = Modifier.weight(1f)
                        )
                        OfflineStatPill(
                            count = offlineState.movies.size.toString(),
                            label = "Saved Movies",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Wi-Fi Only Sync & Battery Saver
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Wi-Fi Only Background Sync",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Saves mobile data and battery by syncing news only on unmetered Wi-Fi when battery isn’t low.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = wifiOnlySync,
                        onCheckedChange = onToggleWifiOnlySync,
                        modifier = Modifier.testTag("offline_wifi_only_switch")
                    )
                }
            }
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(OfflineFilter.entries) { item ->
                    FilterChip(
                        selected = filter == item,
                        onClick = { filter = item },
                        label = { Text(item.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen,
                            selectedLabelColor = WarmGold
                        ),
                        modifier = Modifier.testTag("offline_filter_${item.name.lowercase()}")
                    )
                }
            }
        }

        if (offlineState.totalCount == 0) {
            item {
                EmptyStateCard(
                    title = "Nothing saved offline yet",
                    message = "Tap the bookmark icon on any news article or movie to cache it privately for reading or watching without internet.",
                    icon = Icons.Filled.CloudOff
                )
            }
        }

        // Offline News Articles
        if (showArticles && offlineState.articles.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Newspaper, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Saved News Articles (${offlineState.articles.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            items(offlineState.articles, key = { "off_art_${it.id}" }) { record ->
                OfflineArticleCard(
                    record = record,
                    onOpen = { readingArticle = record },
                    onRemove = { onRemoveArticle(record.id) }
                )
            }
        }

        // Offline Movies & Trailers
        if (showMovies && offlineState.movies.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Movie, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Saved Movies & Trailers (${offlineState.movies.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            items(offlineState.movies, key = { "off_mov_${it.id}" }) { movie ->
                OfflineMovieCard(
                    movie = movie,
                    onOpen = { viewingMovie = movie },
                    onRetry = { onRetryMovie(movie.id) },
                    onRemove = { onRemoveMovie(movie.id) }
                )
            }
        }

        // Platform Transparency Note
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp).padding(top = 1.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Saved news articles and direct MP4/video trailers play completely offline from private app storage. YouTube videos keep their poster and synopsis offline, while streaming still requires internet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // In-App Offline Article Reader Sheet
    readingArticle?.let { record ->
        val art = remember(record) { record.toNewsroomArticle() }
        val paragraphs = remember(record.id, record.fullBody, record.summary) {
            record.fullBody.ifBlank { record.summary }
                .split("\n\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        }
        ModalBottomSheet(
            onDismissRequest = {
                articleTts.stop()
                readingArticle = null
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!art.imageUrl.isNullOrBlank()) {
                    SmartEditorialImage(
                        imageUrl = art.imageUrl,
                        fallbackResId = null,
                        contentDescription = art.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    if (art.imageCredit.isNotBlank()) {
                        Text(
                            text = art.imageCredit,
                            style = MaterialTheme.typography.labelSmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OfflineBadgePill(label = "Available Offline", bg = StatusLiveGreen, fg = Color.White)
                    Text(
                        text = listOfNotNull(
                            art.category.takeIf { it.isNotBlank() },
                            LiveNewsRepository.formatFullDateTime(art.publishedEpochMs).takeIf { art.publishedEpochMs > 0L }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = art.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (art.authorName.isNotBlank() || art.sourceName.isNotBlank()) {
                    Text(
                        text = "By ${art.authorName.ifBlank { art.sourceName }}" +
                            if (art.sourceName.isNotBlank() && art.sourceName != art.authorName) " • ${art.sourceName}" else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ArticleReaderControlsBar(
                    articleId = record.id,
                    fullSpeechText = "${art.title}. ${paragraphs.joinToString(" ")}",
                    ttsState = articleTts,
                    textScale = readerTextScale,
                    onTextScaleChange = { readerTextScale = it },
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                paragraphs.forEach { p ->
                    val baseStyle = MaterialTheme.typography.bodyLarge
                    Text(
                        text = p,
                        style = baseStyle.copy(
                            fontSize = baseStyle.fontSize * readerTextScale,
                            lineHeight = baseStyle.lineHeight * readerTextScale
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, art.title)
                                putExtra(Intent.EXTRA_TEXT, "${art.title}\n\n${art.summary}\n\n— Viki’s Media House")
                            }
                            runCatching { context.startActivity(Intent.createChooser(send, "Share story")) }
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                    Button(
                        onClick = {
                            onRemoveArticle(record.id)
                            readingArticle = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SportsLiveRed, contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Remove")
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // In-App Offline Movie Player Sheet
    viewingMovie?.let { movie ->
        val latest = offlineState.movies.firstOrNull { it.id == movie.id } ?: movie
        ModalBottomSheet(
            onDismissRequest = { viewingMovie = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val localUri = latest.localVideoUri
                if (localUri != null) {
                    InAppVideoPlayer(
                        source = VideoSource.DirectStream(
                            url = localUri,
                            title = latest.title,
                            subtitle = "${latest.category} • Playing from device storage",
                            isLive = false
                        )
                    )
                } else {
                    SmartEditorialImage(
                        imageUrl = latest.displayPosterUrl,
                        fallbackResId = latest.fallbackResId ?: R.drawable.img_cinema_reel,
                        contentDescription = latest.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val (bg, fg) = when (latest.status) {
                        OfflineSaveStatus.READY -> StatusLiveGreen to Color.White
                        OfflineSaveStatus.SAVING -> ForestGreen to WarmGold
                        OfflineSaveStatus.METADATA_ONLY -> StatusAmber to Color.White
                        OfflineSaveStatus.FAILED -> SportsLiveRed to Color.White
                    }
                    OfflineBadgePill(label = latest.status.label, bg = bg, fg = fg)
                    Text(
                        text = listOfNotNull(
                            latest.category.takeIf { it.isNotBlank() },
                            latest.releaseDateLabel.takeIf { it.isNotBlank() }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = latest.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (latest.director.isNotBlank()) {
                    Text(
                        text = "Director / Studio: ${latest.director}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = latest.summary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!latest.errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = latest.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (latest.status == OfflineSaveStatus.FAILED) {
                        OutlinedButton(
                            onClick = { onRetryMovie(latest.id) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry Download")
                        }
                    }
                    Button(
                        onClick = {
                            onRemoveMovie(latest.id)
                            viewingMovie = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SportsLiveRed, contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Remove Offline")
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear offline library?") },
            text = { Text("This deletes all locally cached news articles and downloaded movie files from your device. Your cloud bookmarks stay intact.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        confirmClear = false
                    }
                ) {
                    Text("Clear All", color = SportsLiveRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun OfflineArticleCard(
    record: OfflineArticleRecord,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    val imgUrl = remember(record.localImagePath, record.remoteImageUrl) {
        if (record.hasLocalImage) "file://${record.localImagePath}" else record.remoteImageUrl
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("offline_article_card_${record.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!imgUrl.isNullOrBlank()) {
                SmartEditorialImage(
                    imageUrl = imgUrl,
                    fallbackResId = R.drawable.img_hero_studio,
                    contentDescription = record.title,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OfflineBadgePill(
                        label = if (record.status == OfflineSaveStatus.SAVING) "Saving…" else "Offline",
                        bg = if (record.status == OfflineSaveStatus.SAVING) ForestGreen else StatusLiveGreen,
                        fg = if (record.status == OfflineSaveStatus.SAVING) WarmGold else Color.White
                    )
                    Text(
                        text = DownloadManagerService.formatBytes(record.sizeBytes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(
                        record.category.takeIf { it.isNotBlank() },
                        record.sourceName.takeIf { it.isNotBlank() }
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("offline_remove_article_${record.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Remove offline article",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun OfflineMovieCard(
    movie: OfflineMovieRecord,
    onOpen: () -> Unit,
    onRetry: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("offline_movie_card_${movie.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SmartEditorialImage(
                        imageUrl = movie.displayPosterUrl,
                        fallbackResId = movie.fallbackResId ?: R.drawable.img_cinema_reel,
                        contentDescription = movie.title,
                        modifier = Modifier
                            .size(width = 64.dp, height = 84.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    if (movie.hasLocalVideo) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ForestGreenDeep.copy(alpha = 0.85f),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = WarmGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else if (movie.status == OfflineSaveStatus.SAVING) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp,
                            color = WarmGold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val (bg, fg, label) = when (movie.status) {
                        OfflineSaveStatus.READY -> Triple(StatusLiveGreen, Color.White, "Ready Offline")
                        OfflineSaveStatus.SAVING -> Triple(
                            ForestGreen,
                            WarmGold,
                            if (movie.totalBytes > 0L) "${(movie.progressFraction * 100).toInt()}%" else "Downloading…"
                        )
                        OfflineSaveStatus.METADATA_ONLY -> Triple(StatusAmber, Color.White, "Info Saved")
                        OfflineSaveStatus.FAILED -> Triple(SportsLiveRed, Color.White, "Failed")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OfflineBadgePill(label = label, bg = bg, fg = fg)
                        if (movie.effectiveSizeBytes > 0L) {
                            Text(
                                text = DownloadManagerService.formatBytes(movie.effectiveSizeBytes),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(
                            movie.category.takeIf { it.isNotBlank() },
                            movie.durationOrSlot.ifBlank { movie.releaseDateLabel }.takeIf { it.isNotBlank() }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (movie.status == OfflineSaveStatus.FAILED) {
                    IconButton(onClick = onRetry) {
                        Icon(Icons.Filled.ErrorOutline, contentDescription = "Retry download", tint = SportsLiveRed)
                    }
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("offline_remove_movie_${movie.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove offline movie",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (movie.status == OfflineSaveStatus.SAVING) {
                if (movie.totalBytes > 0L) {
                    LinearProgressIndicator(
                        progress = { movie.progressFraction },
                        color = WarmGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 10.dp)
                    )
                } else {
                    LinearProgressIndicator(
                        color = WarmGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OfflineBadgePill(
    label: String,
    bg: Color,
    fg: Color
) {
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun OfflineStatPill(
    count: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ForestGreen
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.titleMedium,
                color = WarmGold,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = IvoryBright.copy(alpha = 0.88f),
                maxLines = 1
            )
        }
    }
}
