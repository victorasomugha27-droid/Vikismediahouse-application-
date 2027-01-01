package com.example.data

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

enum class OfflineSaveStatus(val label: String) {
    SAVING("Saving…"),
    READY("Available Offline"),
    METADATA_ONLY("Details Saved Offline"),
    FAILED("Download Failed")
}

data class OfflineArticleRecord(
    val id: String,
    val title: String,
    val summary: String,
    val fullBody: String,
    val category: String,
    val sourceName: String,
    val sourceUrl: String,
    val authorName: String,
    val authorRole: String,
    val publishedLabel: String,
    val publishedEpochMs: Long,
    val readTime: String,
    val imageCredit: String,
    val regionScope: String,
    val kindName: String,
    val remoteImageUrl: String? = null,
    val localImagePath: String? = null,
    val savedAtMs: Long = System.currentTimeMillis(),
    val sizeBytes: Long = 0L,
    val status: OfflineSaveStatus = OfflineSaveStatus.READY
) {
    val hasLocalImage: Boolean
        get() = !localImagePath.isNullOrBlank() && File(localImagePath).let { it.exists() && it.length() > 0L }

    fun toNewsroomArticle(): NewsroomArticle {
        val localImg = localImagePath?.takeIf { hasLocalImage }?.let { "file://$it" }
        val kind = runCatching { ArticleKind.valueOf(kindName) }.getOrDefault(ArticleKind.REPORTED_NEWS)
        return NewsroomArticle(
            id = id,
            title = title,
            summary = summary,
            fullBody = fullBody.ifBlank { summary },
            category = category,
            sourceName = sourceName,
            sourceUrl = sourceUrl,
            imageUrl = localImg ?: remoteImageUrl,
            imageCredit = imageCredit,
            authorName = authorName,
            authorRole = authorRole,
            publishedLabel = publishedLabel,
            publishedEpochMs = publishedEpochMs,
            readTime = readTime,
            isLiveFetched = true,
            kind = kind,
            regionScope = regionScope
        )
    }
}

data class OfflineMovieRecord(
    val id: String,
    val title: String,
    val subtitle: String,
    val summary: String,
    val category: String,
    val durationOrSlot: String,
    val director: String,
    val releaseDateLabel: String,
    val badge: String,
    val remotePosterUrl: String? = null,
    val localPosterPath: String? = null,
    val fallbackResId: Int? = null,
    val remoteStreamUrl: String? = null,
    val youtubeVideoId: String? = null,
    val localVideoPath: String? = null,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = -1L,
    val savedAtMs: Long = System.currentTimeMillis(),
    val status: OfflineSaveStatus = OfflineSaveStatus.SAVING,
    val errorMessage: String? = null
) {
    val hasLocalVideo: Boolean
        get() = !localVideoPath.isNullOrBlank() && File(localVideoPath).let { it.exists() && it.length() > 0L }

    val hasLocalPoster: Boolean
        get() = !localPosterPath.isNullOrBlank() && File(localPosterPath).let { it.exists() && it.length() > 0L }

    val displayPosterUrl: String?
        get() = if (hasLocalPoster) "file://$localPosterPath" else remotePosterUrl

    val localVideoUri: String?
        get() = localVideoPath?.takeIf { hasLocalVideo }?.let { "file://$it" }

    val progressFraction: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val effectiveSizeBytes: Long
        get() {
            val videoLen = localVideoPath?.let { File(it).takeIf(File::exists)?.length() ?: 0L } ?: 0L
            val posterLen = localPosterPath?.let { File(it).takeIf(File::exists)?.length() ?: 0L } ?: 0L
            return videoLen + posterLen
        }
}

data class OfflineLibraryState(
    val articles: List<OfflineArticleRecord> = emptyList(),
    val movies: List<OfflineMovieRecord> = emptyList()
) {
    val articleIds: Set<String> get() = articles.map { it.id }.toSet()
    val movieIds: Set<String> get() = movies.map { it.id }.toSet()
    val totalCount: Int get() = articles.size + movies.size
    val totalStorageBytes: Long
        get() = articles.sumOf { it.sizeBytes } + movies.sumOf { it.effectiveSizeBytes }
}

/**
 * App-private offline cache and download store for bookmarked news articles and movies.
 * Zero broad storage permissions required: files live strictly in context.filesDir/offline_bookmarks/.
 *
 * - Articles save full text + publisher image locally so they open instantaneously without internet.
 * - Movies/trailers with direct MP4/M4V/WEBM/MOV URLs download locally for offline ExoPlayer playback.
 * - YouTube embeds and HLS live feeds cannot be downloaded directly; their poster + synopsis are saved
 *   offline with a clear METADATA_ONLY status.
 */
class OfflineBookmarkStore(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val rootDir = File(appContext.filesDir, "offline_bookmarks").apply { mkdirs() }
    private val articlesDir = File(rootDir, "articles").apply { mkdirs() }
    private val moviesDir = File(rootDir, "movies").apply { mkdirs() }
    private val indexFile = File(rootDir, "offline_index.json")

    private val _state = MutableStateFlow(OfflineLibraryState())
    val state: StateFlow<OfflineLibraryState> = _state.asStateFlow()

    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val indexWriteLock = Any()

    init {
        loadIndex()
    }

    fun isArticleSavedOffline(id: String): Boolean = _state.value.articles.any { it.id == id }

    fun isMovieSavedOffline(id: String): Boolean = _state.value.movies.any { it.id == id }

    fun saveArticleOffline(article: NewsroomArticle) {
        val initialBody = article.fullBody.ifBlank { article.summary }
        val initial = OfflineArticleRecord(
            id = article.id,
            title = article.title,
            summary = article.summary,
            fullBody = initialBody,
            category = article.category,
            sourceName = article.sourceName,
            sourceUrl = article.sourceUrl,
            authorName = article.authorName,
            authorRole = article.authorRole,
            publishedLabel = article.publishedLabel,
            publishedEpochMs = article.publishedEpochMs,
            readTime = article.readTime,
            imageCredit = article.imageCredit,
            regionScope = article.regionScope,
            kindName = article.kind.name,
            remoteImageUrl = article.imageUrl,
            localImagePath = null,
            savedAtMs = System.currentTimeMillis(),
            sizeBytes = initialBody.toByteArray(Charsets.UTF_8).size.toLong(),
            status = OfflineSaveStatus.SAVING
        )
        upsertArticle(initial)

        activeJobs["art_${article.id}"]?.cancel()
        val job = scope.launch {
            try {
                // Best-effort full-text enrichment if summary/body is brief
                val enrichedBody = if (initialBody.length < 260 && LiveNewsRepository.isSafeHttpUrl(article.sourceUrl)) {
                    fetchReadableBody(article.sourceUrl) ?: initialBody
                } else {
                    initialBody
                }

                // Best-effort local image caching (text stays READY even if image fails)
                val imgPath = article.imageUrl?.takeIf { LiveNewsRepository.isValidNewsPhotoUrl(it) }?.let { validUrl ->
                    val target = File(articlesDir, "img_${hashKey(article.id)}.jpg")
                    downloadSmallFile(validUrl, target, MAX_IMAGE_BYTES)
                }

                val textBytes = (article.title + "\n" + enrichedBody).toByteArray(Charsets.UTF_8).size.toLong()
                val imgBytes = imgPath?.let { File(it).takeIf(File::exists)?.length() ?: 0L } ?: 0L

                val completed = initial.copy(
                    fullBody = enrichedBody,
                    localImagePath = imgPath,
                    sizeBytes = textBytes + imgBytes,
                    status = OfflineSaveStatus.READY
                )
                upsertArticle(completed)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                upsertArticle(initial.copy(status = OfflineSaveStatus.READY))
            } finally {
                activeJobs.remove("art_${article.id}")
            }
        }
        activeJobs["art_${article.id}"] = job
    }

    fun removeArticle(articleId: String) {
        activeJobs.remove("art_$articleId")?.cancel()
        val existing = _state.value.articles.firstOrNull { it.id == articleId }
        existing?.localImagePath?.let { path -> runCatching { File(path).delete() } }
        _state.update { s -> s.copy(articles = s.articles.filterNot { it.id == articleId }) }
        persistIndexAsync()
    }

    fun saveMovieOffline(
        id: String,
        title: String,
        subtitle: String,
        summary: String,
        category: String,
        durationOrSlot: String = "",
        director: String = "",
        releaseDateLabel: String = "",
        badge: String = "",
        posterUrl: String? = null,
        fallbackResId: Int? = null,
        streamUrl: String? = null,
        youtubeVideoId: String? = null
    ) {
        val canDownloadDirect = isDirectDownloadableVideo(streamUrl)
        val initial = OfflineMovieRecord(
            id = id,
            title = title,
            subtitle = subtitle,
            summary = summary.ifBlank { subtitle },
            category = category,
            durationOrSlot = durationOrSlot,
            director = director,
            releaseDateLabel = releaseDateLabel,
            badge = badge,
            remotePosterUrl = posterUrl,
            localPosterPath = null,
            fallbackResId = fallbackResId,
            remoteStreamUrl = streamUrl,
            youtubeVideoId = youtubeVideoId,
            localVideoPath = null,
            savedAtMs = System.currentTimeMillis(),
            status = OfflineSaveStatus.SAVING,
            errorMessage = null
        )
        upsertMovie(initial)

        activeJobs["mov_$id"]?.cancel()
        val job = scope.launch {
            try {
                // 1) Cache poster image locally for offline browsing
                val posterPath = posterUrl?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }?.let { validUrl ->
                    val targetPoster = File(moviesDir, "poster_${hashKey(id)}.jpg")
                    downloadSmallFile(validUrl, targetPoster, MAX_IMAGE_BYTES)
                }

                if (!canDownloadDirect || streamUrl.isNullOrBlank()) {
                    val note = when {
                        !youtubeVideoId.isNullOrBlank() -> "Poster & synopsis saved offline. YouTube streams require internet."
                        !streamUrl.isNullOrBlank() -> "Poster & synopsis saved offline. Adaptive live streams require internet."
                        else -> "Poster & synopsis saved offline."
                    }
                    upsertMovie(
                        initial.copy(
                            localPosterPath = posterPath,
                            status = OfflineSaveStatus.METADATA_ONLY,
                            errorMessage = note
                        )
                    )
                    return@launch
                }

                // 2) Download direct MP4/M4V/WEBM/MOV file for offline ExoPlayer playback
                val ext = guessVideoExtension(streamUrl)
                val destVideo = File(moviesDir, "mov_${hashKey(id)}.$ext")
                upsertMovie(initial.copy(localPosterPath = posterPath, status = OfflineSaveStatus.SAVING))

                val result = downloadVideoWithProgress(id, streamUrl, destVideo)
                if (result.isSuccess) {
                    val size = destVideo.length()
                    upsertMovie(
                        initial.copy(
                            localPosterPath = posterPath,
                            localVideoPath = destVideo.absolutePath,
                            downloadedBytes = size,
                            totalBytes = size,
                            status = OfflineSaveStatus.READY,
                            errorMessage = null
                        )
                    )
                } else {
                    val err = result.exceptionOrNull()?.localizedMessage ?: "Video download interrupted."
                    upsertMovie(
                        initial.copy(
                            localPosterPath = posterPath,
                            localVideoPath = null,
                            status = OfflineSaveStatus.FAILED,
                            errorMessage = err
                        )
                    )
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                upsertMovie(
                    initial.copy(
                        status = OfflineSaveStatus.FAILED,
                        errorMessage = e.localizedMessage ?: "Could not save movie offline."
                    )
                )
            } finally {
                activeJobs.remove("mov_$id")
            }
        }
        activeJobs["mov_$id"] = job
    }

    fun retryMovie(movieId: String) {
        val m = _state.value.movies.firstOrNull { it.id == movieId } ?: return
        saveMovieOffline(
            id = m.id,
            title = m.title,
            subtitle = m.subtitle,
            summary = m.summary,
            category = m.category,
            durationOrSlot = m.durationOrSlot,
            director = m.director,
            releaseDateLabel = m.releaseDateLabel,
            badge = m.badge,
            posterUrl = m.remotePosterUrl,
            fallbackResId = m.fallbackResId,
            streamUrl = m.remoteStreamUrl,
            youtubeVideoId = m.youtubeVideoId
        )
    }

    fun removeMovie(movieId: String) {
        activeJobs.remove("mov_$movieId")?.cancel()
        val existing = _state.value.movies.firstOrNull { it.id == movieId }
        existing?.localPosterPath?.let { path -> runCatching { File(path).delete() } }
        existing?.localVideoPath?.let { path -> runCatching { File(path).delete() } }
        _state.update { s -> s.copy(movies = s.movies.filterNot { it.id == movieId }) }
        persistIndexAsync()
    }

    fun removeByMediaId(mediaId: String) {
        if (_state.value.articles.any { it.id == mediaId }) removeArticle(mediaId)
        if (_state.value.movies.any { it.id == mediaId }) removeMovie(mediaId)
    }

    fun clearAll() {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
        runCatching { articlesDir.deleteRecursively(); articlesDir.mkdirs() }
        runCatching { moviesDir.deleteRecursively(); moviesDir.mkdirs() }
        _state.value = OfflineLibraryState()
        persistIndexAsync()
    }

    private fun upsertArticle(record: OfflineArticleRecord) {
        _state.update { s ->
            val rest = s.articles.filterNot { it.id == record.id }
            s.copy(articles = listOf(record) + rest)
        }
        persistIndexAsync()
    }

    private fun upsertMovie(record: OfflineMovieRecord, persist: Boolean = true) {
        _state.update { s ->
            val rest = s.movies.filterNot { it.id == record.id }
            val updated = (listOf(record) + rest).sortedByDescending { it.savedAtMs }
            s.copy(movies = updated)
        }
        if (persist) persistIndexAsync()
    }

    private suspend fun downloadSmallFile(url: String, target: File, maxBytes: Long): String? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val body = resp.body ?: return@runCatching null
                val len = body.contentLength()
                if (len > maxBytes) return@runCatching null
                var total = 0L
                val buf = ByteArray(8 * 1024)
                FileOutputStream(target).use { out ->
                    body.byteStream().use { input ->
                        while (true) {
                            val r = input.read(buf)
                            if (r == -1) break
                            total += r
                            if (total > maxBytes) {
                                out.close()
                                target.delete()
                                return@runCatching null
                            }
                            out.write(buf, 0, r)
                        }
                        out.flush()
                    }
                }
                if (target.exists() && target.length() > 0L) target.absolutePath else null
            }
        }.getOrNull()
    }

    private suspend fun downloadVideoWithProgress(
        movieId: String,
        url: String,
        target: File
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("Server returned HTTP ${resp.code}."))
                }
                val body = resp.body ?: return@withContext Result.failure(IllegalStateException("Empty video response."))
                val contentLength = body.contentLength()
                if (contentLength > MAX_VIDEO_BYTES) {
                    return@withContext Result.failure(
                        IllegalStateException("Video exceeds 250 MB offline limit.")
                    )
                }

                val buf = ByteArray(16 * 1024)
                var written = 0L
                var lastUpdateMs = 0L

                val tempFile = File(target.parentFile, "${target.name}.part")
                FileOutputStream(tempFile).use { out ->
                    body.byteStream().use { input ->
                        while (isActive) {
                            val read = input.read(buf)
                            if (read == -1) break
                            written += read
                            if (written > MAX_VIDEO_BYTES) {
                                out.close()
                                tempFile.delete()
                                return@withContext Result.failure(
                                    IllegalStateException("Video exceeds 250 MB offline limit.")
                                )
                            }
                            out.write(buf, 0, read)
                            val now = System.currentTimeMillis()
                            if (now - lastUpdateMs >= 300L) {
                                lastUpdateMs = now
                                val cur = _state.value.movies.firstOrNull { it.id == movieId }
                                if (cur != null) {
                                    upsertMovie(
                                        cur.copy(
                                            downloadedBytes = written,
                                            totalBytes = contentLength,
                                            status = OfflineSaveStatus.SAVING
                                        ),
                                        persist = false
                                    )
                                }
                            }
                        }
                        out.flush()
                    }
                }
                if (tempFile.exists() && tempFile.length() > 0L) {
                    if (target.exists()) target.delete()
                    tempFile.renameTo(target)
                    Result.success(Unit)
                } else {
                    tempFile.delete()
                    Result.failure(IllegalStateException("Downloaded file was empty."))
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun fetchReadableBody(sourceUrl: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(sourceUrl)
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val ctype = resp.header("Content-Type").orEmpty().lowercase(Locale.US)
                if (!ctype.contains("html") && !ctype.contains("text")) return@runCatching null
                val raw = resp.body?.byteStream()?.use { input ->
                    val buf = ByteArray(160 * 1024)
                    var readTotal = 0
                    val sb = StringBuilder()
                    while (readTotal < buf.size) {
                        val r = input.read(buf, 0, minOf(8192, buf.size - readTotal))
                        if (r <= 0) break
                        sb.append(String(buf, 0, r, Charsets.UTF_8))
                        readTotal += r
                    }
                    sb.toString()
                } ?: return@runCatching null

                val stripped = raw
                    .replace(Regex("(?is)<(script|style|noscript|nav|header|footer|aside).*?</\\1>"), " ")
                val pMatches = Regex("(?is)<p[^>]*>(.*?)</p>").findAll(stripped)
                    .map { m ->
                        decodeBasicEntities(
                            m.groupValues[1].replace(Regex("<[^>]+>"), " ")
                                .replace(Regex("\\s+"), " ")
                                .trim()
                        )
                    }
                    .filter { it.length >= 60 && !it.contains("cookie", ignoreCase = true) && !it.contains("subscribe to", ignoreCase = true) }
                    .distinct()
                    .take(12)
                    .toList()

                if (pMatches.size >= 2) pMatches.joinToString("\n\n") else null
            }
        }.getOrNull()
    }

    private fun decodeBasicEntities(s: String): String = s
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&nbsp;", " ")
        .replace("&#8217;", "'")
        .replace("&#8216;", "'")
        .replace("&#8220;", "\"")
        .replace("&#8221;", "\"")
        .replace("&#8211;", "–")
        .replace("&#8212;", "—")

    private fun loadIndex() {
        if (!indexFile.exists()) return
        try {
            val root = JSONObject(indexFile.readText())
            val artsArr = root.optJSONArray("articles") ?: JSONArray()
            val articles = buildList {
                for (i in 0 until artsArr.length()) {
                    val o = artsArr.optJSONObject(i) ?: continue
                    val rawStatus = o.optString("status", OfflineSaveStatus.READY.name)
                    val status = runCatching { OfflineSaveStatus.valueOf(rawStatus) }
                        .getOrDefault(OfflineSaveStatus.READY)
                        .let { if (it == OfflineSaveStatus.SAVING) OfflineSaveStatus.READY else it }
                    add(
                        OfflineArticleRecord(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            summary = o.optString("summary"),
                            fullBody = o.optString("fullBody"),
                            category = o.optString("category"),
                            sourceName = o.optString("sourceName"),
                            sourceUrl = o.optString("sourceUrl"),
                            authorName = o.optString("authorName"),
                            authorRole = o.optString("authorRole"),
                            publishedLabel = o.optString("publishedLabel"),
                            publishedEpochMs = o.optLong("publishedEpochMs", 0L),
                            readTime = o.optString("readTime"),
                            imageCredit = o.optString("imageCredit"),
                            regionScope = o.optString("regionScope"),
                            kindName = o.optString("kindName", ArticleKind.REPORTED_NEWS.name),
                            remoteImageUrl = o.optString("remoteImageUrl").takeIf { it.isNotBlank() },
                            localImagePath = o.optString("localImagePath").takeIf { it.isNotBlank() },
                            savedAtMs = o.optLong("savedAtMs", 0L),
                            sizeBytes = o.optLong("sizeBytes", 0L),
                            status = status
                        )
                    )
                }
            }.sortedByDescending { it.savedAtMs }

            val movsArr = root.optJSONArray("movies") ?: JSONArray()
            val movies = buildList {
                for (i in 0 until movsArr.length()) {
                    val o = movsArr.optJSONObject(i) ?: continue
                    val localVid = o.optString("localVideoPath").takeIf { it.isNotBlank() }
                    val rawStatus = o.optString("status", OfflineSaveStatus.METADATA_ONLY.name)
                    var status = runCatching { OfflineSaveStatus.valueOf(rawStatus) }
                        .getOrDefault(OfflineSaveStatus.METADATA_ONLY)
                    if (status == OfflineSaveStatus.SAVING) {
                        status = if (localVid != null && File(localVid).exists()) {
                            OfflineSaveStatus.READY
                        } else {
                            OfflineSaveStatus.FAILED
                        }
                    }
                    if (status == OfflineSaveStatus.READY && (localVid == null || !File(localVid).exists())) {
                        status = OfflineSaveStatus.FAILED
                    }
                    add(
                        OfflineMovieRecord(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            subtitle = o.optString("subtitle"),
                            summary = o.optString("summary"),
                            category = o.optString("category"),
                            durationOrSlot = o.optString("durationOrSlot"),
                            director = o.optString("director"),
                            releaseDateLabel = o.optString("releaseDateLabel"),
                            badge = o.optString("badge"),
                            remotePosterUrl = o.optString("remotePosterUrl").takeIf { it.isNotBlank() },
                            localPosterPath = o.optString("localPosterPath").takeIf { it.isNotBlank() },
                            fallbackResId = o.optInt("fallbackResId", 0).takeIf { it != 0 },
                            remoteStreamUrl = o.optString("remoteStreamUrl").takeIf { it.isNotBlank() },
                            youtubeVideoId = o.optString("youtubeVideoId").takeIf { it.isNotBlank() },
                            localVideoPath = localVid,
                            downloadedBytes = o.optLong("downloadedBytes", 0L),
                            totalBytes = o.optLong("totalBytes", -1L),
                            savedAtMs = o.optLong("savedAtMs", 0L),
                            status = status,
                            errorMessage = o.optString("errorMessage").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }.sortedByDescending { it.savedAtMs }

            _state.value = OfflineLibraryState(articles = articles, movies = movies)
        } catch (_: Exception) {
        }
    }

    private fun persistIndexAsync() {
        val snapshot = _state.value
        scope.launch {
            synchronized(indexWriteLock) {
                try {
                    val artsArr = JSONArray()
                    snapshot.articles.forEach { a ->
                        artsArr.put(
                            JSONObject().apply {
                                put("id", a.id)
                                put("title", a.title)
                                put("summary", a.summary)
                                put("fullBody", a.fullBody)
                                put("category", a.category)
                                put("sourceName", a.sourceName)
                                put("sourceUrl", a.sourceUrl)
                                put("authorName", a.authorName)
                                put("authorRole", a.authorRole)
                                put("publishedLabel", a.publishedLabel)
                                put("publishedEpochMs", a.publishedEpochMs)
                                put("readTime", a.readTime)
                                put("imageCredit", a.imageCredit)
                                put("regionScope", a.regionScope)
                                put("kindName", a.kindName)
                                put("remoteImageUrl", a.remoteImageUrl ?: "")
                                put("localImagePath", a.localImagePath ?: "")
                                put("savedAtMs", a.savedAtMs)
                                put("sizeBytes", a.sizeBytes)
                                put("status", a.status.name)
                            }
                        )
                    }
                    val movsArr = JSONArray()
                    snapshot.movies.forEach { m ->
                        movsArr.put(
                            JSONObject().apply {
                                put("id", m.id)
                                put("title", m.title)
                                put("subtitle", m.subtitle)
                                put("summary", m.summary)
                                put("category", m.category)
                                put("durationOrSlot", m.durationOrSlot)
                                put("director", m.director)
                                put("releaseDateLabel", m.releaseDateLabel)
                                put("badge", m.badge)
                                put("remotePosterUrl", m.remotePosterUrl ?: "")
                                put("localPosterPath", m.localPosterPath ?: "")
                                put("fallbackResId", m.fallbackResId ?: 0)
                                put("remoteStreamUrl", m.remoteStreamUrl ?: "")
                                put("youtubeVideoId", m.youtubeVideoId ?: "")
                                put("localVideoPath", m.localVideoPath ?: "")
                                put("downloadedBytes", m.downloadedBytes)
                                put("totalBytes", m.totalBytes)
                                put("savedAtMs", m.savedAtMs)
                                put("status", m.status.name)
                                put("errorMessage", m.errorMessage ?: "")
                            }
                        )
                    }
                    val root = JSONObject().apply {
                        put("articles", artsArr)
                        put("movies", movsArr)
                    }
                    indexFile.writeText(root.toString())
                } catch (_: Exception) {
                }
            }
        }
    }

    companion object {
        private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) VikisMediaHouse/7.0"
        private const val MAX_IMAGE_BYTES = 8L * 1024L * 1024L
        private const val MAX_VIDEO_BYTES = 250L * 1024L * 1024L

        fun isDirectDownloadableVideo(url: String?): Boolean {
            if (url.isNullOrBlank() || !LiveNewsRepository.isSafeHttpUrl(url)) return false
            val clean = url.lowercase(Locale.US).substringBefore("?").substringBefore("#")
            if (clean.endsWith(".m3u8") || clean.endsWith(".mpd")) return false
            return clean.endsWith(".mp4") || clean.endsWith(".m4v") ||
                clean.endsWith(".mov") || clean.endsWith(".webm")
        }

        private fun guessVideoExtension(url: String): String {
            val clean = url.lowercase(Locale.US).substringBefore("?").substringBefore("#")
            return when {
                clean.endsWith(".m4v") -> "m4v"
                clean.endsWith(".mov") -> "mov"
                clean.endsWith(".webm") -> "webm"
                else -> "mp4"
            }
        }

        private fun hashKey(raw: String): String {
            val md = MessageDigest.getInstance("SHA-256")
            return md.digest(raw.toByteArray(Charsets.UTF_8))
                .take(12)
                .joinToString("") { "%02x".format(it) }
        }
    }
}
