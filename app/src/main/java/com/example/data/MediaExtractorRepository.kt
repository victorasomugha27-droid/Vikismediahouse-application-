package com.example.data

import com.example.BuildConfig
import com.example.media.DownloadManagerService
import com.example.media.DownloadMediaKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

data class ExtractedMediaOption(
    val id: String,
    val label: String,
    val qualityBadge: String,
    val url: String,
    val mimeType: String,
    val mediaKind: DownloadMediaKind,
    val estimatedSizeBytes: Long = -1L
)

data class MediaExtractionResult(
    val title: String,
    val sourceUrl: String,
    val thumbnailUrl: String?,
    val options: List<ExtractedMediaOption>,
    val extractorUsed: String,
    val note: String = ""
)

sealed interface ExtractionUiState {
    data object Idle : ExtractionUiState
    data object Extracting : ExtractionUiState
    data class Success(val result: MediaExtractionResult) : ExtractionUiState
    data class Error(val message: String, val needsBackendHint: Boolean = false) : ExtractionUiState
}

/**
 * Clean native media extraction engine (SaveFrom / Cobalt-compatible contract).
 * Resolution order:
 * 1. Optional user-configured backend endpoint (BuildConfig.MEDIA_EXTRACTOR_URL, Cobalt/yt-dlp JSON).
 * 2. Direct media URL detection (HEAD / MIME type / Content-Length inspection).
 * 3. Public HTML OpenGraph / <video> / <audio> / og:image tag parsing (zero ads or pop-ups).
 * Never circumvents DRM or scrapes protected sites illegally.
 */
class MediaExtractorRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    val isBackendConfigured: Boolean
        get() {
            val raw = BuildConfig.MEDIA_EXTRACTOR_URL.trim()
            return LiveNewsRepository.isSafeHttpUrl(raw) && !raw.contains("MY_MEDIA_EXTRACTOR", true)
        }

    suspend fun extract(rawUrl: String): Result<MediaExtractionResult> = withContext(Dispatchers.IO) {
        val url = rawUrl.trim()
        if (!LiveNewsRepository.isSafeHttpUrl(url)) {
            return@withContext Result.failure(IllegalArgumentException("Please paste a valid http:// or https:// media link."))
        }

        // 1. Try configured Cobalt / yt-dlp compatible backend endpoint first
        if (isBackendConfigured) {
            val backendResult = tryBackendExtractor(url)
            if (backendResult != null && backendResult.options.isNotEmpty()) {
                return@withContext Result.success(backendResult)
            }
        }

        // 2. Check if URL itself points directly to a downloadable media file
        val directResult = tryDirectMediaHead(url)
        if (directResult != null && directResult.options.isNotEmpty()) {
            return@withContext Result.success(directResult)
        }

        // 3. Parse clean public HTML OpenGraph / <video> / <audio> / og:image tags
        val ogResult = tryOpenGraphExtraction(url)
        if (ogResult != null && ogResult.options.isNotEmpty()) {
            return@withContext Result.success(ogResult)
        }

        val hint = if (isBackendConfigured) {
            "No downloadable media stream was detected at that link. The site may restrict direct downloads or use DRM protection."
        } else {
            "Direct media was not exposed on this page. Paste a direct MP4/MP3/JPG link, an open-access page with og:video/og:image tags, or configure MEDIA_EXTRACTOR_URL in AI Studio Secrets (Cobalt / yt-dlp compatible API) for full platform extraction."
        }
        Result.failure(IllegalStateException(hint))
    }

    private fun tryBackendExtractor(targetUrl: String): MediaExtractionResult? {
        return try {
            val endpoint = BuildConfig.MEDIA_EXTRACTOR_URL.trim()
            val payload = JSONObject().apply {
                put("url", targetUrl)
                put("videoQuality", "720")
                put("filenameStyle", "pretty")
            }.toString()
            val req = Request.Builder()
                .url(endpoint)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val json = JSONObject(resp.body?.string().orEmpty())
                val status = json.optString("status").lowercase(Locale.US)
                val title = json.optString("filename", json.optString("title", "Extracted Media"))
                    .substringBeforeLast(".")
                    .ifBlank { "Extracted Media" }
                val options = mutableListOf<ExtractedMediaOption>()
                var thumb: String? = null

                when (status) {
                    "redirect", "tunnel", "stream" -> {
                        val u = json.optString("url").takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                        if (u != null) {
                            val mime = if (u.contains(".mp3", true) || u.contains(".m4a", true)) "audio/mpeg" else "video/mp4"
                            options.add(
                                ExtractedMediaOption(
                                    id = "be_main",
                                    label = if (mime.startsWith("audio")) "Audio Track (MP3/M4A)" else "Video Stream (MP4 HD)",
                                    qualityBadge = if (mime.startsWith("audio")) "AUDIO" else "HD MP4",
                                    url = u,
                                    mimeType = mime,
                                    mediaKind = DownloadManagerService.detectMediaKind(mime, u)
                                )
                            )
                        }
                    }
                    "picker" -> {
                        val arr = json.optJSONArray("picker")
                        if (arr != null) {
                            for (i in 0 until arr.length()) {
                                val item = arr.optJSONObject(i) ?: continue
                                val u = item.optString("url").takeIf { LiveNewsRepository.isSafeHttpUrl(it) } ?: continue
                                val type = item.optString("type", "video")
                                if (thumb == null) {
                                    thumb = item.optString("thumb").takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                                }
                                val kind = when (type.lowercase(Locale.US)) {
                                    "photo", "image" -> DownloadMediaKind.IMAGE
                                    "audio" -> DownloadMediaKind.AUDIO
                                    else -> DownloadMediaKind.VIDEO
                                }
                                val mime = when (kind) {
                                    DownloadMediaKind.IMAGE -> "image/jpeg"
                                    DownloadMediaKind.AUDIO -> "audio/mpeg"
                                    else -> "video/mp4"
                                }
                                options.add(
                                    ExtractedMediaOption(
                                        id = "be_pick_$i",
                                        label = "${type.replaceFirstChar { it.uppercase() }} Option ${i + 1}",
                                        qualityBadge = when (kind) {
                                            DownloadMediaKind.IMAGE -> "ORIGINAL IMG"
                                            DownloadMediaKind.AUDIO -> "MP3 AUDIO"
                                            else -> "MP4 VIDEO"
                                        },
                                        url = u,
                                        mimeType = mime,
                                        mediaKind = kind
                                    )
                                )
                            }
                        }
                    }
                }
                if (options.isEmpty()) return null
                MediaExtractionResult(
                    title = title,
                    sourceUrl = targetUrl,
                    thumbnailUrl = thumb,
                    options = options,
                    extractorUsed = "Backend Extractor",
                    note = "Direct links extracted cleanly via your configured media extractor."
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun tryDirectMediaHead(url: String): MediaExtractionResult? {
        return try {
            val req = Request.Builder()
                .url(url)
                .head()
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val mime = resp.header("Content-Type")?.substringBefore(";")?.trim()?.lowercase(Locale.US).orEmpty()
                val isMediaMime = mime.startsWith("video/") || mime.startsWith("audio/") || mime.startsWith("image/") || mime == "application/pdf"
                val lowerUrl = url.lowercase(Locale.US).substringBefore("?")
                val isMediaExt = listOf(".mp4", ".m4v", ".webm", ".mov", ".mp3", ".m4a", ".wav", ".ogg", ".jpg", ".jpeg", ".png", ".webp", ".gif", ".pdf")
                    .any { lowerUrl.endsWith(it) }
                if (!isMediaMime && !isMediaExt) return null

                val resolvedMime = when {
                    isMediaMime -> mime
                    lowerUrl.endsWith(".mp3") -> "audio/mpeg"
                    lowerUrl.endsWith(".m4a") -> "audio/mp4"
                    lowerUrl.endsWith(".png") -> "image/png"
                    lowerUrl.endsWith(".webp") -> "image/webp"
                    lowerUrl.endsWith(".jpg") || lowerUrl.endsWith(".jpeg") -> "image/jpeg"
                    lowerUrl.endsWith(".pdf") -> "application/pdf"
                    else -> "video/mp4"
                }
                val kind = DownloadManagerService.detectMediaKind(resolvedMime, url)
                val size = resp.header("Content-Length")?.toLongOrNull() ?: -1L
                val fileName = url.substringBefore("?").substringAfterLast("/").ifBlank { "Media File" }
                MediaExtractionResult(
                    title = fileName,
                    sourceUrl = url,
                    thumbnailUrl = if (kind == DownloadMediaKind.IMAGE) url else null,
                    options = listOf(
                        ExtractedMediaOption(
                            id = "direct_0",
                            label = "Original ${kind.label} (${resolvedMime.substringAfter("/").uppercase(Locale.US)})",
                            qualityBadge = "ORIGINAL",
                            url = url,
                            mimeType = resolvedMime,
                            mediaKind = kind,
                            estimatedSizeBytes = size
                        )
                    ),
                    extractorUsed = "Direct Media Detector",
                    note = "Direct file link ready for resumable download."
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun tryOpenGraphExtraction(url: String): MediaExtractionResult? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val ct = resp.header("Content-Type").orEmpty().lowercase(Locale.US)
                if (!ct.contains("html")) return null
                val html = resp.body?.string()?.take(250_000).orEmpty()
                if (html.isBlank()) return null

                fun metaValue(vararg keys: String): String? {
                    for (k in keys) {
                        val r1 = Regex("""<meta[^>]+(?:property|name)=["']${Regex.escape(k)}["'][^>]+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
                        val r2 = Regex("""<meta[^>]+content=["']([^"']+)["'][^>]+(?:property|name)=["']${Regex.escape(k)}["']""", RegexOption.IGNORE_CASE)
                        val hit = (r1.find(html) ?: r2.find(html))?.groupValues?.getOrNull(1)?.trim()
                        if (!hit.isNullOrBlank()) return hit
                    }
                    return null
                }

                val pageTitle = metaValue("og:title", "twitter:title")
                    ?: Regex("""<title[^>]*>([^<]+)</title>""", RegexOption.IGNORE_CASE).find(html)?.groupValues?.getOrNull(1)?.trim()
                    ?: "Web Media"
                val ogImage = metaValue("og:image:secure_url", "og:image", "twitter:image")
                    ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                val ogVideo = metaValue("og:video:secure_url", "og:video:url", "og:video", "twitter:player:stream")
                    ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                val ogAudio = metaValue("og:audio:secure_url", "og:audio")
                    ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }

                val options = mutableListOf<ExtractedMediaOption>()
                val seenUrls = HashSet<String>()

                fun addOpt(label: String, badge: String, mediaUrl: String, mime: String, kind: DownloadMediaKind) {
                    if (LiveNewsRepository.isSafeHttpUrl(mediaUrl) && seenUrls.add(mediaUrl)) {
                        options.add(
                            ExtractedMediaOption(
                                id = "og_${options.size}",
                                label = label,
                                qualityBadge = badge,
                                url = mediaUrl,
                                mimeType = mime,
                                mediaKind = kind
                            )
                        )
                    }
                }

                if (ogVideo != null && !ogVideo.contains("youtube.com", true) && !ogVideo.contains("embed", true)) {
                    addOpt("Embedded Video (MP4)", "HD MP4", ogVideo, "video/mp4", DownloadMediaKind.VIDEO)
                }
                Regex("""<(?:video|source)[^>]+src=["'](https?://[^"']+\.(?:mp4|webm|mov|m4v)(?:\?[^"']*)?)["']""", RegexOption.IGNORE_CASE)
                    .findAll(html).take(4).forEachIndexed { idx, m ->
                        addOpt("Video Stream ${idx + 1} (MP4)", "MP4", m.groupValues[1], "video/mp4", DownloadMediaKind.VIDEO)
                    }
                if (ogAudio != null) {
                    addOpt("Embedded Audio", "AUDIO", ogAudio, "audio/mpeg", DownloadMediaKind.AUDIO)
                }
                Regex("""<(?:audio|source)[^>]+src=["'](https?://[^"']+\.(?:mp3|m4a|wav|ogg)(?:\?[^"']*)?)["']""", RegexOption.IGNORE_CASE)
                    .findAll(html).take(3).forEachIndexed { idx, m ->
                        addOpt("Audio Track ${idx + 1}", "AUDIO", m.groupValues[1], "audio/mpeg", DownloadMediaKind.AUDIO)
                    }
                if (ogImage != null) {
                    addOpt("Cover / Original Image", "IMAGE", ogImage, "image/jpeg", DownloadMediaKind.IMAGE)
                }

                if (options.isEmpty()) return null
                MediaExtractionResult(
                    title = pageTitle.take(80),
                    sourceUrl = url,
                    thumbnailUrl = ogImage,
                    options = options,
                    extractorUsed = "Clean Page Parser",
                    note = "Ads and scripts stripped — direct media URLs extracted natively."
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) VikisMediaHouse/6.0"
    }
}
