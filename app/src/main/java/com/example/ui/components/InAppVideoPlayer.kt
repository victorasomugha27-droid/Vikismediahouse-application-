package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.OptIn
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import java.io.File
import androidx.media3.ui.PlayerView
import com.example.data.LiveNewsRepository
import com.example.data.LocalDataSaverEnabled
import com.example.data.VideoSource
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.WarmGold
import kotlinx.coroutines.delay

/**
 * Unified in-app video player supporting MP4, HLS (.m3u8), YouTube embeds, and supported
 * HTTPS embed URLs with true fullscreen toggle, immersive system bar handling, playback controls,
 * mute/volume, live indicator, and zero external redirects.
 */
@Composable
fun InAppVideoPlayer(
    source: VideoSource,
    modifier: Modifier = Modifier,
    autoFullscreen: Boolean = false,
    onExitFullscreen: (() -> Unit)? = null
) {
    val dataSaverEnabled = LocalDataSaverEnabled.current
    val isOfflineLocal = source is VideoSource.DirectStream && source.url.startsWith("file://")
    var userApprovedPlay by remember(source) { mutableStateOf(false) }
    var isFullscreen by remember(source) { mutableStateOf(autoFullscreen && (!dataSaverEnabled || isOfflineLocal)) }

    if (dataSaverEnabled && !isOfflineLocal && !userApprovedPlay) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ForestGreenDeep,
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .testTag("data_saver_video_prompt")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Data Saver video paused",
                    tint = WarmGold,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Video paused (Data Saver)",
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryBright,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Streaming video uses mobile data. Tap below only if you want to load it now.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Ivory.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { userApprovedPlay = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmGold,
                        contentColor = ForestGreenDeep
                    ),
                    modifier = Modifier.testTag("data_saver_load_video_button")
                ) {
                    Text("Tap to Load Video")
                }
            }
        }
    } else if (isFullscreen) {
        FullscreenVideoDialog(
            source = source,
            onDismiss = {
                isFullscreen = false
                onExitFullscreen?.invoke()
            }
        )
    } else {
        Column(modifier = modifier.fillMaxWidth()) {
            when (source) {
                is VideoSource.DirectStream -> DirectStreamVideoSurface(
                    url = source.url,
                    isLive = source.isLive,
                    isFullscreen = false,
                    onToggleFullscreen = { isFullscreen = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                is VideoSource.YouTube -> HardenedEmbedWebView(
                    videoSource = source,
                    isFullscreen = false,
                    onToggleFullscreen = { isFullscreen = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                is VideoSource.WebEmbed -> HardenedEmbedWebView(
                    videoSource = source,
                    isFullscreen = false,
                    onToggleFullscreen = { isFullscreen = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val isLive = when (source) {
                            is VideoSource.DirectStream -> source.isLive
                            is VideoSource.YouTube -> source.isLive
                            is VideoSource.WebEmbed -> source.isLive
                        }
                        if (isLive) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = AlertCrimson,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        } else if (source is VideoSource.DirectStream && source.url.startsWith("file://")) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = ForestGreen,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text(
                                    text = "OFFLINE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        val titleText = when (source) {
                            is VideoSource.DirectStream -> source.title
                            is VideoSource.YouTube -> source.title
                            is VideoSource.WebEmbed -> source.title
                        }
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val subtitleText = when (source) {
                        is VideoSource.DirectStream -> source.subtitle
                        is VideoSource.YouTube -> source.subtitle
                        is VideoSource.WebEmbed -> source.subtitle
                    }
                    if (subtitleText.isNotBlank()) {
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = { isFullscreen = true },
                    modifier = Modifier.testTag("video_fullscreen_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Fullscreen,
                        contentDescription = "Enter fullscreen",
                        tint = ForestGreen
                    )
                }
            }
        }
    }
}

@Composable
fun FullscreenVideoDialog(
    source: VideoSource,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    DisposableEffect(activity) {
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        val window = activity?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
            activity?.requestedOrientation = originalOrientation
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            when (source) {
                is VideoSource.DirectStream -> DirectStreamVideoSurface(
                    url = source.url,
                    isLive = source.isLive,
                    isFullscreen = true,
                    onToggleFullscreen = onDismiss,
                    modifier = Modifier.fillMaxSize()
                )
                is VideoSource.YouTube -> HardenedEmbedWebView(
                    videoSource = source,
                    isFullscreen = true,
                    onToggleFullscreen = onDismiss,
                    modifier = Modifier.fillMaxSize()
                )
                is VideoSource.WebEmbed -> HardenedEmbedWebView(
                    videoSource = source,
                    isFullscreen = true,
                    onToggleFullscreen = onDismiss,
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Top dismiss overlay inside fullscreen modal
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val title = when (source) {
                    is VideoSource.DirectStream -> source.title
                    is VideoSource.YouTube -> source.title
                    is VideoSource.WebEmbed -> source.title
                }
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("video_exit_fullscreen")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FullscreenExit,
                        contentDescription = "Exit fullscreen",
                        tint = WarmGold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close player",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun DirectStreamVideoSurface(
    url: String,
    isLive: Boolean,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val safeUrl = remember(url, context) {
        when {
            LiveNewsRepository.isSafeHttpUrl(url) -> url
            url.startsWith("file://") -> {
                runCatching {
                    val f = File(android.net.Uri.parse(url).path.orEmpty()).canonicalFile
                    val internalRoot = context.filesDir.canonicalPath
                    val externalRoot = context.getExternalFilesDir(null)?.canonicalPath
                    val insideApp = f.path.startsWith(internalRoot) ||
                        (externalRoot != null && f.path.startsWith(externalRoot))
                    if (insideApp && f.exists() && f.length() > 0L) url else null
                }.getOrNull()
            }
            else -> null
        }
    }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.85f) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var errorText by remember(url) { mutableStateOf<String?>(null) }
    var showControls by remember { mutableStateOf(true) }
    var retryTick by remember { mutableStateOf(0) }

    val exoPlayer = remember(context, safeUrl, retryTick) {
        if (safeUrl == null) {
            null
        } else {
            val httpFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("VikisMediaHouseApp/4.0")
                .setAllowCrossProtocolRedirects(true)
            val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
            ExoPlayer.Builder(context)
                .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
                .build()
                .apply {
                    volume = 0.85f
                    setMediaItem(MediaItem.fromUri(safeUrl))
                    prepare()
                    playWhenReady = true
                }
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                durationMs = exoPlayer?.duration?.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                isPlaying = false
                errorText = "This stream is currently unavailable or blocked on your network."
            }
        }
        exoPlayer?.addListener(listener)
        onDispose {
            exoPlayer?.removeListener(listener)
            exoPlayer?.release()
        }
    }

    LaunchedEffect(exoPlayer, isPlaying) {
        while (exoPlayer != null && isPlaying) {
            positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            durationMs = exoPlayer.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L
            delay(500L)
        }
    }

    Surface(
        shape = if (isFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(14.dp),
        color = ForestGreenDeep,
        modifier = modifier.clickable { showControls = !showControls }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (safeUrl == null || errorText != null) {
                StreamErrorFallback(
                    message = errorText ?: "Stream URL is invalid or not configured yet.",
                    onRetry = {
                        errorText = null
                        retryTick++
                    }
                )
            } else {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            player = exoPlayer
                        }
                    },
                    update = { pv -> pv.player = exoPlayer },
                    modifier = Modifier.fillMaxSize()
                )

                if (isBuffering) {
                    CircularProgressIndicator(
                        color = WarmGold,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(36.dp)
                    )
                }

                if (showControls) {
                    // Bottom control bar with play/pause, live badge/seek bar, volume/mute, fullscreen
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        if (!isLive && durationMs > 0L) {
                            Slider(
                                value = positionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                                onValueChange = {
                                    positionMs = it.toLong()
                                    exoPlayer?.seekTo(it.toLong())
                                },
                                valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = WarmGold,
                                    activeTrackColor = WarmGold,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.height(28.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    exoPlayer?.let {
                                        if (it.isPlaying) it.pause() else it.play()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause video" else "Play video",
                                    tint = Color.White
                                )
                            }
                            if (isLive) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = AlertCrimson
                                ) {
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "${formatDurationMs(positionMs)} / ${formatDurationMs(durationMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = {
                                    isMuted = !isMuted
                                    exoPlayer?.volume = if (isMuted) 0f else volume
                                }
                            ) {
                                Icon(
                                    imageVector = if (isMuted || volume == 0f) {
                                        Icons.AutoMirrored.Filled.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Filled.VolumeUp
                                    },
                                    contentDescription = if (isMuted) "Unmute" else "Mute",
                                    tint = Color.White
                                )
                            }
                            Slider(
                                value = if (isMuted) 0f else volume,
                                onValueChange = {
                                    volume = it
                                    isMuted = it == 0f
                                    exoPlayer?.volume = it
                                },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = WarmGold,
                                    activeTrackColor = WarmGold,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.width(80.dp)
                            )
                            IconButton(onClick = onToggleFullscreen) {
                                Icon(
                                    imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                    contentDescription = if (isFullscreen) "Exit fullscreen" else "Enter fullscreen",
                                    tint = WarmGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun HardenedEmbedWebView(
    videoSource: VideoSource,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeConfig = remember(videoSource) {
        when (videoSource) {
            is VideoSource.YouTube -> {
                val idOk = Regex("^[A-Za-z0-9_-]{6,20}$").matches(videoSource.videoId)
                if (!idOk) null else Triple(
                    "https://www.youtube-nocookie.com",
                    """
                    <!DOCTYPE html>
                    <html>
                    <head>
                      <meta name="viewport" content="width=device-width, initial-scale=1.0">
                      <style>
                        * { margin: 0; padding: 0; box-sizing: border-box; }
                        html, body { width: 100%; height: 100%; background: #0E261B; overflow: hidden; }
                        iframe { width: 100%; height: 100%; border: 0; }
                      </style>
                    </head>
                    <body>
                      <iframe
                        src="https://www.youtube-nocookie.com/embed/${videoSource.videoId}?rel=0&modestbranding=1&playsinline=1&fs=1"
                        title="Embedded video player"
                        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share; fullscreen"
                        allowfullscreen>
                      </iframe>
                    </body>
                    </html>
                    """.trimIndent(),
                    "youtube"
                )
            }
            is VideoSource.WebEmbed -> {
                if (!LiveNewsRepository.isSafeHttpUrl(videoSource.embedUrl)) null else Triple(
                    videoSource.embedUrl,
                    videoSource.embedUrl,
                    "url"
                )
            }
            is VideoSource.DirectStream -> null
        }
    }

    var webError by remember(videoSource) { mutableStateOf<String?>(null) }
    var retryTick by remember { mutableStateOf(0) }
    val webViewRef = remember { arrayOfNulls<WebView>(1) }

    DisposableEffect(videoSource, retryTick) {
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
        shape = if (isFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(14.dp),
        color = ForestGreenDeep,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (safeConfig == null || webError != null) {
                StreamErrorFallback(
                    message = webError ?: "This embedded stream cannot be played safely right now.",
                    onRetry = {
                        webError = null
                        retryTick++
                    }
                )
            } else {
                val (baseOrUrl, content, mode) = safeConfig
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
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            settings.userAgentString = settings.userAgentString + " VikisMediaHouse/4.0"
                            setBackgroundColor(android.graphics.Color.parseColor("#0E261B"))
                            webChromeClient = object : WebChromeClient() {
                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    // Keep user strictly inside our in-app fullscreen modal
                                    onToggleFullscreen()
                                    callback?.onCustomViewHidden()
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    // Keep playback strictly inside the app — block external redirects!
                                    val target = request?.url?.toString().orEmpty()
                                    val host = request?.url?.host.orEmpty().lowercase()
                                    val isAllowedEmbedHost = host.contains("youtube") ||
                                        host.contains("youtu.be") ||
                                        host.contains("googlevideo") ||
                                        host.contains("spotify") ||
                                        host.contains("sporty")
                                    return if (target.startsWith("https://") && isAllowedEmbedHost) {
                                        false
                                    } else {
                                        true
                                    }
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        webError = "Stream temporarily unavailable or blocked by network."
                                    }
                                }
                            }
                            tag = "$mode|$content|$retryTick"
                            if (mode == "youtube") {
                                loadDataWithBaseURL(baseOrUrl, content, "text/html", "UTF-8", null)
                            } else {
                                loadUrl(content)
                            }
                            webViewRef[0] = this
                        }
                    },
                    update = { wv ->
                        val nextTag = "$mode|$content|$retryTick"
                        if (wv.tag != nextTag) {
                            wv.tag = nextTag
                            if (mode == "youtube") {
                                wv.loadDataWithBaseURL(baseOrUrl, content, "text/html", "UTF-8", null)
                            } else {
                                wv.loadUrl(content)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Corner fullscreen trigger pill when embedded inline
            if (!isFullscreen && safeConfig != null && webError == null) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .clickable { onToggleFullscreen() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Fullscreen,
                            contentDescription = "Fullscreen",
                            tint = WarmGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamErrorFallback(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ForestGreenDeep)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = WarmGold,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = IvoryBright,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = ForestGreenDeep)
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Retry Stream")
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
