package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.ExtractionUiState
import com.example.data.LiveNewsRepository
import com.example.data.VideoSource
import com.example.media.DownloadItem
import com.example.media.DownloadManagerService
import com.example.media.DownloadMediaKind
import com.example.media.DownloadStatus
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FullscreenVideoDialog
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.SkeletonCompactRow
import com.example.ui.components.SmartEditorialImage
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.SportsArenaNavy
import com.example.ui.theme.SportsPitchGreen
import com.example.ui.theme.WarmGold
import java.io.File

/**
 * Module 2: Native "SaveFrom / Cobalt-Style" Embedded Media Downloader
 * + Built-in "In-App Downloads" Library with pause/resume, progress bars, preview, and MediaStore save.
 */
@Composable
fun DownloaderScreen(
    initialTab: Int = 0,
    extractionState: ExtractionUiState,
    downloads: List<DownloadItem>,
    isBackendConfigured: Boolean,
    onExtractUrl: (String) -> Unit,
    onStartDownload: (title: String, url: String, mimeType: String, quality: String) -> Unit,
    onPauseDownload: (String) -> Unit,
    onResumeDownload: (String) -> Unit,
    onRetryDownload: (String) -> Unit,
    onDeleteDownload: (String) -> Unit,
    onExportToGallery: (String) -> Unit,
    autoExportToPhone: Boolean = true,
    onToggleAutoExportToPhone: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var urlInput by remember { mutableStateOf("") }
    var previewVideo by remember { mutableStateOf<VideoSource?>(null) }
    var previewImage by remember { mutableStateOf<DownloadItem?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Direct Link", maxLines = 1) },
                modifier = Modifier.testTag("downloader_tab_extract")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("SaveFrom.net", maxLines = 1) },
                modifier = Modifier.testTag("downloader_tab_savefrom")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Downloads (${downloads.size})", maxLines = 1) },
                modifier = Modifier.testTag("downloader_tab_library")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    EditorialSectionHeader(
                        eyebrow = "Native Extractor • Zero Ads",
                        title = "Media Downloader",
                        subtitle = "Paste any video, audio, or image link to inspect selectable qualities and save inside the app."
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = urlInput,
                                onValueChange = { urlInput = it },
                                label = { Text("Paste media link (https://...)") },
                                placeholder = { Text("Direct MP4, MP3, image, or public media page") },
                                singleLine = true,
                                trailingIcon = {
                                    if (urlInput.isNotBlank()) {
                                        IconButton(onClick = { urlInput = "" }) {
                                            Icon(Icons.Filled.Close, contentDescription = "Clear URL")
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("downloader_url_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val pasted = clipboard.getText()?.text?.trim().orEmpty()
                                        if (pasted.isNotBlank()) {
                                            urlInput = pasted
                                            if (LiveNewsRepository.isSafeHttpUrl(pasted)) {
                                                onExtractUrl(pasted)
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("downloader_clipboard_button")
                                ) {
                                    Icon(Icons.Filled.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Auto-Paste", maxLines = 1)
                                }

                                Button(
                                    onClick = { onExtractUrl(urlInput) },
                                    enabled = urlInput.isNotBlank() && extractionState !is ExtractionUiState.Extracting,
                                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = IvoryBright),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("downloader_extract_button")
                                ) {
                                    if (extractionState is ExtractionUiState.Extracting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = IvoryBright
                                        )
                                    } else {
                                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Fetch Links", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isBackendConfigured) {
                                "Backend extractor active alongside direct media detection and the built-in SaveFrom.net tab. Zero pop-up ads or external redirects."
                            } else {
                                "Use Direct Link for MP4/MP3/images & OpenGraph pages, or switch to the SaveFrom.net tab (pop-ups & external redirects blocked) to route media straight into Downloads."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                when (extractionState) {
                    ExtractionUiState.Idle -> {
                        item {
                            EmptyStateCard(
                                title = "Ready to download",
                                message = "Tap Auto-Paste to grab a link from your clipboard, then choose MP4, MP3 Audio, or Original Image quality to save locally.",
                                icon = Icons.Filled.Download
                            )
                        }
                    }

                    ExtractionUiState.Extracting -> {
                        items(2) { SkeletonCompactRow() }
                    }

                    is ExtractionUiState.Error -> {
                        item {
                            OfflineStatusBanner(
                                message = extractionState.message,
                                onRetry = if (urlInput.isNotBlank()) ({ onExtractUrl(urlInput) }) else null
                            )
                        }
                    }

                    is ExtractionUiState.Success -> {
                        val res = extractionState.result
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.5.dp, WarmGold.copy(alpha = 0.7f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!res.thumbnailUrl.isNullOrBlank()) {
                                        SmartEditorialImage(
                                            imageUrl = res.thumbnailUrl,
                                            fallbackResId = null,
                                            contentDescription = res.title,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(160.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                    }
                                    Text(
                                        text = res.extractorUsed.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = res.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (res.note.isNotBlank()) {
                                        Text(
                                            text = res.note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    res.options.forEach { opt ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(shape = RoundedCornerShape(6.dp), color = SportsArenaNavy) {
                                                    Text(
                                                        text = opt.qualityBadge,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = WarmGold,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = opt.label,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (opt.estimatedSizeBytes > 0L) {
                                                        Text(
                                                            text = DownloadManagerService.formatBytes(opt.estimatedSizeBytes),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Button(
                                                    onClick = {
                                                        onStartDownload(res.title, opt.url, opt.mimeType, opt.qualityBadge)
                                                        selectedTab = 2
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = IvoryBright),
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Text("Download")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick peek at active downloads right under extractor
                val active = downloads.filter { it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.PAUSED }
                if (active.isNotEmpty()) {
                    item {
                        Text(
                            text = "ACTIVE QUEUE (${active.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(active, key = { "q_${it.id}" }) { d ->
                        DownloadLibraryItemCard(
                            item = d,
                            onPause = { onPauseDownload(d.id) },
                            onResume = { onResumeDownload(d.id) },
                            onRetry = { onRetryDownload(d.id) },
                            onDelete = { onDeleteDownload(d.id) },
                            onExport = { onExportToGallery(d.id) },
                            onPlay = {
                                if (d.mediaKind == DownloadMediaKind.IMAGE) {
                                    previewImage = d
                                } else {
                                    previewVideo = VideoSource.DirectStream("file://${d.localPath}", d.title, d.qualityLabel, false)
                                }
                            }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        } else if (selectedTab == 1) {
            SaveFromEmbeddedPane(
                initialUrl = urlInput,
                onInterceptDownload = { title, url, mime, quality ->
                    onStartDownload(title, url, mime, quality)
                    selectedTab = 2
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    EditorialSectionHeader(
                        eyebrow = "Local & Phone Storage Library",
                        title = "In-App Downloads",
                        subtitle = "Pause, resume, play offline, and save files straight into your phone’s Gallery, Music, or Downloads folder."
                    )
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = "Auto-save downloads to phone",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Automatically copy completed videos, songs & images to Movies / Music / Pictures / Downloads.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoExportToPhone,
                                onCheckedChange = onToggleAutoExportToPhone,
                                modifier = Modifier.testTag("auto_export_phone_switch")
                            )
                        }
                    }
                }

                if (downloads.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No downloads yet",
                            message = "Downloads from Discover & Watch or the Link Extractor appear here with real-time progress and offline playback.",
                            icon = Icons.Filled.Download,
                            actionLabel = "Extract a Link",
                            onAction = { selectedTab = 0 }
                        )
                    }
                } else {
                    items(downloads, key = { it.id }) { d ->
                        DownloadLibraryItemCard(
                            item = d,
                            onPause = { onPauseDownload(d.id) },
                            onResume = { onResumeDownload(d.id) },
                            onRetry = { onRetryDownload(d.id) },
                            onDelete = { onDeleteDownload(d.id) },
                            onExport = { onExportToGallery(d.id) },
                            onPlay = {
                                if (d.mediaKind == DownloadMediaKind.IMAGE) {
                                    previewImage = d
                                } else {
                                    previewVideo = VideoSource.DirectStream("file://${d.localPath}", d.title, d.qualityLabel, false)
                                }
                            }
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }

    previewVideo?.let { src ->
        FullscreenVideoDialog(source = src, onDismiss = { previewVideo = null })
    }

    previewImage?.let { img ->
        Dialog(onDismissRequest = { previewImage = null }) {
            Card(shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmartEditorialImage(
                        imageUrl = "file://${File(img.localPath).absolutePath}",
                        fallbackResId = null,
                        contentDescription = img.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Text(img.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Button(
                        onClick = { previewImage = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Close") }
                }
            }
        }
    }
}

@Composable
private fun DownloadLibraryItemCard(
    item: DownloadItem,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRetry: () -> Unit,
    onDelete: () -> Unit,
    onExport: () -> Unit,
    onPlay: () -> Unit
) {
    val icon = when (item.mediaKind) {
        DownloadMediaKind.VIDEO -> Icons.Filled.VideoFile
        DownloadMediaKind.AUDIO -> Icons.Filled.AudioFile
        DownloadMediaKind.IMAGE -> Icons.Filled.Image
        DownloadMediaKind.DOCUMENT -> Icons.Filled.InsertDriveFile
    }
    val statusColor = when (item.status) {
        DownloadStatus.COMPLETED -> SportsPitchGreen
        DownloadStatus.DOWNLOADING -> ForestGreen
        DownloadStatus.PAUSED -> Color(0xFFB8860B)
        DownloadStatus.FAILED -> MaterialTheme.colorScheme.error
        DownloadStatus.QUEUED -> SportsArenaNavy
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(10.dp), color = statusColor.copy(alpha = 0.14f), modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = statusColor, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val meta = buildString {
                        append(item.status.label)
                        if (item.qualityLabel.isNotBlank()) append(" • ").append(item.qualityLabel)
                        append(" • ").append(DownloadManagerService.formatBytes(item.downloadedBytes))
                        if (item.totalBytes > 0L) append(" / ").append(DownloadManagerService.formatBytes(item.totalBytes))
                        if (item.status == DownloadStatus.DOWNLOADING && item.speedBytesPerSec > 0L) {
                            append(" (${DownloadManagerService.formatBytes(item.speedBytesPerSec)}/s)")
                        }
                    }
                    Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete download", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (item.status == DownloadStatus.DOWNLOADING || item.status == DownloadStatus.PAUSED || item.status == DownloadStatus.QUEUED) {
                if (item.totalBytes > 0L) {
                    LinearProgressIndicator(
                        progress = { item.progressFraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = statusColor
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = statusColor
                    )
                }
            }

            if (!item.errorMessage.isNullOrBlank()) {
                Text(item.errorMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (item.status) {
                    DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
                        OutlinedButton(onClick = onPause, modifier = Modifier.weight(1f).height(48.dp)) {
                            Icon(Icons.Filled.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pause")
                        }
                    }
                    DownloadStatus.PAUSED -> {
                        Button(
                            onClick = onResume,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Resume")
                        }
                    }
                    DownloadStatus.FAILED -> {
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Retry")
                        }
                    }
                    DownloadStatus.COMPLETED -> {
                        if (item.mediaKind != DownloadMediaKind.DOCUMENT) {
                            Button(
                                onClick = onPlay,
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (item.mediaKind == DownloadMediaKind.IMAGE) "View" else "Play")
                            }
                        }
                        OutlinedButton(
                            onClick = onExport,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (item.exportedToGallery) "On Phone ✓" else "Save to Phone", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
