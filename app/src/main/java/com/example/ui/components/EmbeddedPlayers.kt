package com.example.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.LocalDataSaverEnabled
import com.example.data.VideoSource
import com.example.media.AudioPlayerState
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.WarmGold

@Composable
fun SmartEditorialImage(
    imageUrl: String?,
    fallbackResId: Int?,
    contentDescription: String,
    isLogo: Boolean = false,
    logoPadding: androidx.compose.ui.unit.Dp = 3.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dataSaverEnabled = LocalDataSaverEnabled.current
    val isRemotePhoto = !isLogo && !imageUrl.isNullOrBlank() && !imageUrl.startsWith("file://")
    var userApprovedLoad by remember(imageUrl) { mutableStateOf(false) }

    if (isRemotePhoto && dataSaverEnabled && !userApprovedLoad) {
        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable { userApprovedLoad = true }
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudDownload,
                    contentDescription = "Tap to load photo in Data Saver mode",
                    tint = ForestGreen,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Data Saver • Tap to load photo",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else if (isLogo && !imageUrl.isNullOrBlank()) {
        Box(
            modifier = modifier
                .background(Color.White)
                .padding(logoPadding),
            contentAlignment = Alignment.Center
        ) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 1.8.dp,
                            color = ForestGreen
                        )
                    }
                },
                error = {
                    if (fallbackResId != null) {
                        Image(
                            painter = painterResource(id = fallbackResId),
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contentDescription.take(3).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                        }
                    }
                }
            )
        }
    } else if (!imageUrl.isNullOrBlank()) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            loading = {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = ForestGreen
                    )
                }
            },
            error = {
                if (fallbackResId != null) {
                    Image(
                        painter = painterResource(id = fallbackResId),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        )
    } else if (fallbackResId != null) {
        Image(
            painter = painterResource(id = fallbackResId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)
        )
    }
}

@Composable
fun YouTubeEmbedPlayer(
    videoId: String,
    title: String,
    externalUrl: String? = null,
    isLive: Boolean = false,
    modifier: Modifier = Modifier
) {
    InAppVideoPlayer(
        source = VideoSource.YouTube(
            videoId = videoId,
            title = title,
            subtitle = if (isLive) "Playing inside Viki’s Media House" else "In-app video player",
            isLive = isLive
        ),
        modifier = modifier
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SpotifyEmbedPlayer(
    playlistId: String,
    modifier: Modifier = Modifier
) {
    val safeId = remember(playlistId) {
        if (Regex("^[A-Za-z0-9]{10,40}$").matches(playlistId)) playlistId else "37i9dQZF1DWYkaDif7Ztb6"
    }
    val embedUrl = "https://open.spotify.com/embed/playlist/$safeId?utm_source=generator&theme=0"
    val webViewRef = remember { arrayOfNulls<WebView>(1) }

    DisposableEffect(safeId) {
        onDispose {
            webViewRef[0]?.apply {
                stopLoading()
                loadUrl("about:blank")
                destroy()
            }
            webViewRef[0] = null
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ForestGreenDeep,
        modifier = modifier
            .fillMaxWidth()
            .height(152.dp)
    ) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    setBackgroundColor(android.graphics.Color.parseColor("#0E261B"))
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val host = request?.url?.host.orEmpty().lowercase()
                            return !host.contains("spotify")
                        }
                    }
                    loadUrl(embedUrl)
                    webViewRef[0] = this
                }
            },
            update = { wv ->
                if (wv.url != embedUrl) wv.loadUrl(embedUrl)
            }
        )
    }
}

@Composable
fun MiniAudioPlayerBar(
    audioState: AudioPlayerState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = audioState.currentTrack
    val isSpotify = audioState.activeSource == com.example.data.AudioSource.SPOTIFY_FALLBACK
    if (track == null && !isSpotify) return
    val progress = if (audioState.durationMs > 0L) {
        (audioState.positionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(onClick = onOpenPlayer),
        shape = RoundedCornerShape(14.dp),
        color = ForestGreenDeep,
        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f)),
        shadowElevation = 6.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSpotify) Color(0xFF1DB954).copy(alpha = 0.25f) else ForestGreen),
                    contentAlignment = Alignment.Center
                ) {
                    if (audioState.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = WarmGold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = if (isSpotify) Color(0xFF1DB954) else WarmGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isSpotify) {
                            track?.title ?: "Spotify Fallback Playlist"
                        } else {
                            track?.title.orEmpty()
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = IvoryBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isSpotify) {
                            "SPOTIFY FALLBACK • Tap to control"
                        } else {
                            audioState.errorMessage ?: "FREE AUDIO • ${track?.artist.orEmpty()}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSpotify) Color(0xFF6CE296) else if (audioState.errorMessage != null) WarmGold else Ivory.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (audioState.isPlaying) "Pause audio" else "Play audio",
                        tint = WarmGold
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next track",
                        tint = IvoryBright
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close audio player",
                        tint = Ivory.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (!isSpotify && audioState.durationMs > 0L) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = WarmGold,
                    trackColor = ForestGreen
                )
            }
        }
    }
}

fun formatDurationMs(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%d:%02d".format(mins, secs)
}
