package com.example.ui.screens

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.LiveNewsRepository
import com.example.ui.theme.ForestGreen
import java.io.ByteArrayInputStream
import java.net.URLEncoder
import java.util.Locale

private const val SAVEFROM_HOME_URL = "https://en1.savefrom.net/"

private val BLOCKED_AD_HOSTS = listOf(
    "doubleclick.net",
    "googlesyndication.com",
    "googleadservices.com",
    "popads.net",
    "popcash.net",
    "propellerads.com",
    "adsterra",
    "adskeeper",
    "mgid.com",
    "outbrain.com",
    "taboola.com",
    "exoclick",
    "trafficjunky",
    "onclickalgo",
    "realsrv.com",
    "pushwoosh",
    "onesignal",
    "notifpush",
    "yandex.ru/ads",
    "adnxs.com"
)

private val ALLOWED_SAVEFROM_HOSTS = listOf(
    "savefrom.net",
    "sf-helper.com",
    "sfrom.net",
    "ssyoutube.com"
)

private fun isAllowedSaveFromHost(host: String): Boolean {
    val h = host.lowercase(Locale.US)
    return ALLOWED_SAVEFROM_HOSTS.any { h == it || h.endsWith(".$it") }
}

private fun isDirectDownloadCandidate(url: String, mimeType: String? = null): Boolean {
    val lower = url.lowercase(Locale.US).substringBefore("?")
    val mime = mimeType.orEmpty().lowercase(Locale.US)
    return lower.endsWith(".mp4") ||
        lower.endsWith(".webm") ||
        lower.endsWith(".m4v") ||
        lower.endsWith(".mkv") ||
        lower.endsWith(".mp3") ||
        lower.endsWith(".m4a") ||
        lower.endsWith(".ogg") ||
        lower.endsWith(".wav") ||
        lower.endsWith(".jpg") ||
        lower.endsWith(".jpeg") ||
        lower.endsWith(".png") ||
        lower.endsWith(".webp") ||
        lower.contains("googlevideo.com/videoplayback") ||
        lower.contains("download=1") ||
        lower.contains("dl=1") ||
        mime.startsWith("video/") ||
        mime.startsWith("audio/") ||
        mime.startsWith("image/")
}

private fun buildSaveFromTargetUrl(rawInput: String): String {
    val trimmed = rawInput.trim()
    if (!LiveNewsRepository.isSafeHttpUrl(trimmed)) return SAVEFROM_HOME_URL
    return "https://en1.savefrom.net/1-youtube-video-downloader-4/?url=" +
        URLEncoder.encode(trimmed, "UTF-8")
}

/**
 * Sandboxed SaveFrom.net WebView helper:
 * - Zero external browser redirects
 * - Pop-up windows blocked (onCreateWindow = false)
 * - Known ad/pop-under hosts blocked in shouldInterceptRequest
 * - Lightweight CSS injection removes intrusive banner clutter
 * - Intercepts direct media download links and hands them straight to DownloadManagerService
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SaveFromEmbeddedPane(
    initialUrl: String,
    onInterceptDownload: (title: String, url: String, mimeType: String, quality: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var interceptedNotice by remember { mutableStateOf<String?>(null) }
    val startUrl = remember(initialUrl) { buildSaveFromTargetUrl(initialUrl) }

    Column(modifier = modifier.fillMaxSize()) {
        // Compact toolbar with shield badge, back, paste-link-to-SaveFrom, reload
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SaveFrom.net • Pop-ups Blocked",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = interceptedNotice ?: "Downloads route into My Downloads",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { webViewRef?.goBack() },
                    enabled = canGoBack,
                    modifier = Modifier.testTag("savefrom_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back inside SaveFrom")
                }
                IconButton(
                    onClick = {
                        val pasted = clipboard.getText()?.text?.trim().orEmpty()
                        if (LiveNewsRepository.isSafeHttpUrl(pasted)) {
                            interceptedNotice = "Loaded link into SaveFrom.net"
                            webViewRef?.loadUrl(buildSaveFromTargetUrl(pasted))
                        }
                    },
                    modifier = Modifier.testTag("savefrom_paste_button")
                ) {
                    Icon(Icons.Filled.ContentPaste, contentDescription = "Paste link into SaveFrom")
                }
                IconButton(
                    onClick = { webViewRef?.reload() },
                    modifier = Modifier.testTag("savefrom_reload_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reload SaveFrom")
                }
            }
        }

        if (progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = ForestGreen
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier.fillMaxSize().testTag("savefrom_webview"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.setSupportMultipleWindows(false)
                        settings.javaScriptCanOpenWindowsAutomatically = false
                        settings.mediaPlaybackRequiresUserGesture = true
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.userAgentString =
                            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

                        setDownloadListener { url, _, contentDisposition, mimeType, _ ->
                            if (LiveNewsRepository.isSafeHttpUrl(url)) {
                                val guessedTitle = extractFileNameFromDisposition(contentDisposition, url)
                                val safeMime = mimeType?.takeIf { it.isNotBlank() } ?: guessMime(url)
                                val badge = when {
                                    safeMime.startsWith("audio/") -> "AUDIO"
                                    safeMime.startsWith("image/") -> "IMAGE"
                                    else -> "VIDEO"
                                }
                                interceptedNotice = "Queued: $guessedTitle"
                                onInterceptDownload(guessedTitle, url, safeMime, badge)
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                            }

                            override fun onCreateWindow(
                                view: WebView?,
                                isDialog: Boolean,
                                isUserGesture: Boolean,
                                resultMsg: android.os.Message?
                            ): Boolean {
                                // Strictly block pop-up ad tabs
                                return false
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val host = request?.url?.host.orEmpty().lowercase(Locale.US)
                                val full = request?.url?.toString().orEmpty().lowercase(Locale.US)
                                if (BLOCKED_AD_HOSTS.any { host.contains(it) || full.contains(it) }) {
                                    return WebResourceResponse(
                                        "text/plain",
                                        "UTF-8",
                                        ByteArrayInputStream(ByteArray(0))
                                    )
                                }
                                return super.shouldInterceptRequest(view, request)
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri = request?.url ?: return true
                                val target = uri.toString()
                                val host = uri.host.orEmpty()
                                // Intercept direct media downloads right into our built-in Download Manager
                                if (isDirectDownloadCandidate(target)) {
                                    val title = extractFileNameFromDisposition(null, target)
                                    val mime = guessMime(target)
                                    interceptedNotice = "Queued: $title"
                                    onInterceptDownload(title, target, mime, if (mime.startsWith("audio/")) "AUDIO" else "VIDEO")
                                    return true
                                }
                                // Keep navigation strictly inside SaveFrom hosts — zero external redirects or ad hijacks
                                return !isAllowedSaveFromHost(host)
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                canGoBack = view?.canGoBack() == true
                                view?.evaluateJavascript(AD_CLEANUP_JS, null)
                            }
                        }

                        loadUrl(startUrl)
                        webViewRef = this
                    }
                },
                update = { view ->
                    webViewRef = view
                }
            )
        }

        Surface(
            shape = RoundedCornerShape(0.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Tip: Use SaveFrom.net only for media you own or have permission to save. Tapped downloads go straight into your My Downloads tab.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

private fun extractFileNameFromDisposition(disposition: String?, url: String): String {
    if (!disposition.isNullOrBlank()) {
        val m = Regex("""filename\*?=(?:UTF-8'')?["']?([^"';]+)""", RegexOption.IGNORE_CASE).find(disposition)
        val raw = m?.groupValues?.getOrNull(1)?.trim()
        if (!raw.isNullOrBlank()) {
            return Uri.decode(raw).substringBeforeLast(".").take(48).ifBlank { "SaveFrom Download" }
        }
    }
    val seg = Uri.parse(url).lastPathSegment.orEmpty().substringBeforeLast(".").trim()
    return seg.take(48).ifBlank { "SaveFrom Media" }
}

private fun guessMime(url: String): String {
    val l = url.lowercase(Locale.US).substringBefore("?")
    return when {
        l.endsWith(".mp3") -> "audio/mpeg"
        l.endsWith(".m4a") -> "audio/mp4"
        l.endsWith(".ogg") -> "audio/ogg"
        l.endsWith(".wav") -> "audio/wav"
        l.endsWith(".webm") -> "video/webm"
        l.endsWith(".png") -> "image/png"
        l.endsWith(".jpg") || l.endsWith(".jpeg") -> "image/jpeg"
        l.endsWith(".webp") -> "image/webp"
        else -> "video/mp4"
    }
}

private const val AD_CLEANUP_JS = """
(function() {
  try {
    var style = document.createElement('style');
    style.innerHTML = 'iframe[src*="ads"], .adsbygoogle, .sf-banner, .sf-ads, .banner, .promo, .extension-promo, .sf-helper-banner, [id*="popup"], [class*="popup"], [class*="overlay-ad"], [class*="ad-container"] { display: none !important; visibility: hidden !important; height: 0 !important; }';
    document.head.appendChild(style);
    window.open = function() { return null; };
  } catch (e) {}
})();
"""
