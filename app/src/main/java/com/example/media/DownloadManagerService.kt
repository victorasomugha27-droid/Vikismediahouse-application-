package com.example.media

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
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
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

enum class DownloadMediaKind(val label: String) {
    VIDEO("Video"),
    AUDIO("Audio"),
    IMAGE("Image"),
    DOCUMENT("File")
}

enum class DownloadStatus(val label: String) {
    QUEUED("Queued"),
    DOWNLOADING("Downloading"),
    PAUSED("Paused"),
    COMPLETED("Saved"),
    FAILED("Failed")
}

data class DownloadItem(
    val id: String,
    val title: String,
    val sourceUrl: String,
    val fileName: String,
    val localPath: String,
    val mimeType: String,
    val mediaKind: DownloadMediaKind,
    val qualityLabel: String = "",
    val totalBytes: Long = -1L,
    val downloadedBytes: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val errorMessage: String? = null,
    val createdAtMs: Long = System.currentTimeMillis(),
    val exportedToGallery: Boolean = false
) {
    val progressFraction: Float
        get() = if (totalBytes > 0L) {
            (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
        } else 0f
}

/**
 * Built-in resumable Download Manager powered by OkHttp Range requests.
 * Zero broad storage permissions required: saves into app-managed Downloads directory
 * with optional one-tap MediaStore export to the device Gallery / Downloads folder.
 */
class DownloadManagerService(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val downloadsDir: File = (
        appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(appContext.filesDir, "downloads")
        ).apply { mkdirs() }
    private val registryFile = File(appContext.filesDir, "downloads_registry.json")

    private val prefs = appContext.getSharedPreferences("vikis_downloads_prefs", Context.MODE_PRIVATE)
    private val _autoExportToPhone = MutableStateFlow(prefs.getBoolean(KEY_AUTO_EXPORT_TO_PHONE, true))
    val autoExportToPhone: StateFlow<Boolean> = _autoExportToPhone.asStateFlow()

    private val _downloads = MutableStateFlow<List<DownloadItem>>(emptyList())
    val downloads: StateFlow<List<DownloadItem>> = _downloads.asStateFlow()

    private val activeJobs = ConcurrentHashMap<String, Job>()

    init {
        loadRegistry()
    }

    fun setAutoExportToPhone(enabled: Boolean) {
        _autoExportToPhone.value = enabled
        prefs.edit().putBoolean(KEY_AUTO_EXPORT_TO_PHONE, enabled).apply()
    }

    fun enqueueDownload(
        title: String,
        url: String,
        mimeType: String,
        qualityLabel: String = "",
        preferredFileName: String? = null
    ): DownloadItem {
        val safeTitle = title.trim().ifBlank { "Media Download" }
        val kind = detectMediaKind(mimeType, url)
        val ext = guessExtension(mimeType, url, kind)
        val cleanBase = sanitizeFileName(preferredFileName ?: safeTitle).take(48).ifBlank { "media" }
        val fileName = if (cleanBase.endsWith(".$ext", true)) cleanBase else "${cleanBase}_${System.currentTimeMillis() % 10000}.$ext"
        val destFile = File(downloadsDir, fileName)

        val item = DownloadItem(
            id = "dl_${UUID.randomUUID().toString().take(8)}",
            title = safeTitle,
            sourceUrl = url.trim(),
            fileName = fileName,
            localPath = destFile.absolutePath,
            mimeType = mimeType.ifBlank { defaultMimeForKind(kind) },
            mediaKind = kind,
            qualityLabel = qualityLabel,
            status = DownloadStatus.QUEUED
        )
        _downloads.update { listOf(item) + it }
        persistRegistry()
        startDownload(item.id)
        return item
    }

    fun pauseDownload(id: String) {
        activeJobs.remove(id)?.cancel()
        updateItem(id) { it.copy(status = DownloadStatus.PAUSED, speedBytesPerSec = 0L) }
    }

    fun resumeDownload(id: String) {
        val existing = _downloads.value.firstOrNull { it.id == id } ?: return
        if (existing.status == DownloadStatus.COMPLETED) return
        startDownload(id)
    }

    fun retryDownload(id: String) {
        val existing = _downloads.value.firstOrNull { it.id == id } ?: return
        updateItem(id) { it.copy(errorMessage = null, status = DownloadStatus.QUEUED) }
        if (existing.status == DownloadStatus.COMPLETED) return
        startDownload(id)
    }

    fun deleteDownload(id: String) {
        activeJobs.remove(id)?.cancel()
        val item = _downloads.value.firstOrNull { it.id == id }
        if (item != null) {
            runCatching { File(item.localPath).delete() }
        }
        _downloads.update { list -> list.filterNot { it.id == id } }
        persistRegistry()
    }

    suspend fun exportToDeviceMediaStore(id: String): Result<String> = withContext(Dispatchers.IO) {
        val item = _downloads.value.firstOrNull { it.id == id }
            ?: return@withContext Result.failure(IllegalArgumentException("Download not found."))
        val sourceFile = File(item.localPath)
        if (!sourceFile.exists() || sourceFile.length() == 0L) {
            return@withContext Result.failure(IllegalStateException("Downloaded file is missing on disk."))
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return@withContext Result.success("Saved inside app storage (${item.fileName}).")
        }
        return@withContext try {
            val collection = when (item.mediaKind) {
                DownloadMediaKind.VIDEO -> MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                DownloadMediaKind.AUDIO -> MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                DownloadMediaKind.IMAGE -> MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                DownloadMediaKind.DOCUMENT -> MediaStore.Downloads.EXTERNAL_CONTENT_URI
            }
            val relPath = when (item.mediaKind) {
                DownloadMediaKind.VIDEO -> "${Environment.DIRECTORY_MOVIES}/VikisMedia"
                DownloadMediaKind.AUDIO -> "${Environment.DIRECTORY_MUSIC}/VikisMedia"
                DownloadMediaKind.IMAGE -> "${Environment.DIRECTORY_PICTURES}/VikisMedia"
                DownloadMediaKind.DOCUMENT -> "${Environment.DIRECTORY_DOWNLOADS}/VikisMedia"
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, item.fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, item.mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relPath)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val resolver = appContext.contentResolver
            val uri = resolver.insert(collection, values)
                ?: return@withContext Result.failure(IllegalStateException("Could not create MediaStore entry."))
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(sourceFile).use { input -> input.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            updateItem(id) { it.copy(exportedToGallery = true) }
            Result.success("Saved to device $relPath/${item.fileName}")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun startDownload(id: String) {
        if (activeJobs.containsKey(id)) return
        val job = scope.launch {
            val initial = _downloads.value.firstOrNull { it.id == id } ?: return@launch
            val destFile = File(initial.localPath)
            destFile.parentFile?.mkdirs()

            var existingBytes = if (destFile.exists()) destFile.length() else 0L
            updateItem(id) {
                it.copy(
                    status = DownloadStatus.DOWNLOADING,
                    downloadedBytes = existingBytes,
                    errorMessage = null
                )
            }

            try {
                val reqBuilder = Request.Builder()
                    .url(initial.sourceUrl)
                    .header("User-Agent", USER_AGENT)
                if (existingBytes > 0L) {
                    reqBuilder.header("Range", "bytes=$existingBytes-")
                }

                client.newCall(reqBuilder.build()).execute().use { resp ->
                    if (!resp.isSuccessful && resp.code != 206) {
                        throw IllegalStateException("Server returned HTTP ${resp.code}.")
                    }
                    val body = resp.body ?: throw IllegalStateException("Empty response body.")
                    val isResumed = resp.code == 206 && existingBytes > 0L
                    if (!isResumed) {
                        existingBytes = 0L
                    }

                    val contentLength = body.contentLength()
                    val totalBytes = when {
                        isResumed && contentLength > 0L -> existingBytes + contentLength
                        contentLength > 0L -> contentLength
                        else -> initial.totalBytes
                    }
                    val detectedMime = resp.header("Content-Type")?.substringBefore(";")?.trim()
                        ?.takeIf { it.isNotBlank() && it != "application/octet-stream" }
                        ?: initial.mimeType

                    updateItem(id) {
                        it.copy(
                            totalBytes = totalBytes,
                            downloadedBytes = existingBytes,
                            mimeType = detectedMime
                        )
                    }

                    val buffer = ByteArray(16 * 1024)
                    var written = existingBytes
                    var lastEmitMs = System.currentTimeMillis()
                    var bytesSinceEmit = 0L

                    body.byteStream().use { input ->
                        FileOutputStream(destFile, isResumed).use { output ->
                            while (isActive) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                written += read
                                bytesSinceEmit += read

                                val now = System.currentTimeMillis()
                                val elapsed = now - lastEmitMs
                                if (elapsed >= 350L) {
                                    val speed = ((bytesSinceEmit * 1000L) / elapsed.coerceAtLeast(1L))
                                    lastEmitMs = now
                                    bytesSinceEmit = 0L
                                    updateItem(id, persist = false) {
                                        it.copy(
                                            downloadedBytes = written,
                                            totalBytes = totalBytes,
                                            speedBytesPerSec = speed,
                                            status = DownloadStatus.DOWNLOADING
                                        )
                                    }
                                }
                            }
                            output.flush()
                        }
                    }

                    updateItem(id) {
                        it.copy(
                            downloadedBytes = written,
                            totalBytes = if (totalBytes > 0L) totalBytes else written,
                            speedBytesPerSec = 0L,
                            status = DownloadStatus.COMPLETED,
                            errorMessage = null
                        )
                    }
                    if (_autoExportToPhone.value) {
                        exportToDeviceMediaStore(id)
                    }
                }
            } catch (ce: CancellationException) {
                // Pause/cancel handled by caller state update
                throw ce
            } catch (e: Exception) {
                updateItem(id) {
                    it.copy(
                        status = DownloadStatus.FAILED,
                        speedBytesPerSec = 0L,
                        errorMessage = e.localizedMessage ?: "Download interrupted. Tap Retry to resume."
                    )
                }
            } finally {
                activeJobs.remove(id)
            }
        }
        activeJobs[id] = job
    }

    private fun updateItem(
        id: String,
        persist: Boolean = true,
        transform: (DownloadItem) -> DownloadItem
    ) {
        _downloads.update { list ->
            list.map { if (it.id == id) transform(it) else it }
        }
        if (persist) persistRegistry()
    }

    private fun loadRegistry() {
        if (!registryFile.exists()) return
        try {
            val arr = JSONArray(registryFile.readText())
            val items = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val rawStatus = o.optString("status", DownloadStatus.PAUSED.name)
                    val status = runCatching { DownloadStatus.valueOf(rawStatus) }
                        .getOrDefault(DownloadStatus.PAUSED)
                        .let { if (it == DownloadStatus.DOWNLOADING || it == DownloadStatus.QUEUED) DownloadStatus.PAUSED else it }
                    val kind = runCatching { DownloadMediaKind.valueOf(o.optString("mediaKind", "DOCUMENT")) }
                        .getOrDefault(DownloadMediaKind.DOCUMENT)
                    add(
                        DownloadItem(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            sourceUrl = o.optString("sourceUrl"),
                            fileName = o.optString("fileName"),
                            localPath = o.optString("localPath"),
                            mimeType = o.optString("mimeType"),
                            mediaKind = kind,
                            qualityLabel = o.optString("qualityLabel"),
                            totalBytes = o.optLong("totalBytes", -1L),
                            downloadedBytes = o.optLong("downloadedBytes", 0L),
                            status = status,
                            errorMessage = o.optString("errorMessage").takeIf { it.isNotBlank() },
                            createdAtMs = o.optLong("createdAtMs", 0L),
                            exportedToGallery = o.optBoolean("exportedToGallery", false)
                        )
                    )
                }
            }
            _downloads.value = items
        } catch (_: Exception) {
        }
    }

    private fun persistRegistry() {
        scope.launch {
            try {
                val arr = JSONArray()
                _downloads.value.forEach { d ->
                    arr.put(
                        JSONObject().apply {
                            put("id", d.id)
                            put("title", d.title)
                            put("sourceUrl", d.sourceUrl)
                            put("fileName", d.fileName)
                            put("localPath", d.localPath)
                            put("mimeType", d.mimeType)
                            put("mediaKind", d.mediaKind.name)
                            put("qualityLabel", d.qualityLabel)
                            put("totalBytes", d.totalBytes)
                            put("downloadedBytes", d.downloadedBytes)
                            put("status", d.status.name)
                            put("errorMessage", d.errorMessage ?: "")
                            put("createdAtMs", d.createdAtMs)
                            put("exportedToGallery", d.exportedToGallery)
                        }
                    )
                }
                registryFile.writeText(arr.toString())
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) VikisMediaHouse/6.0"
        private const val KEY_AUTO_EXPORT_TO_PHONE = "auto_export_to_phone"

        fun detectMediaKind(mimeType: String, url: String): DownloadMediaKind {
            val m = mimeType.lowercase(Locale.US)
            val u = url.lowercase(Locale.US).substringBefore("?")
            return when {
                m.startsWith("video/") || u.endsWith(".mp4") || u.endsWith(".m4v") || u.endsWith(".webm") || u.endsWith(".mov") || u.endsWith(".mkv") -> DownloadMediaKind.VIDEO
                m.startsWith("audio/") || u.endsWith(".mp3") || u.endsWith(".m4a") || u.endsWith(".wav") || u.endsWith(".ogg") || u.endsWith(".aac") -> DownloadMediaKind.AUDIO
                m.startsWith("image/") || u.endsWith(".jpg") || u.endsWith(".jpeg") || u.endsWith(".png") || u.endsWith(".webp") || u.endsWith(".gif") -> DownloadMediaKind.IMAGE
                else -> DownloadMediaKind.DOCUMENT
            }
        }

        private fun defaultMimeForKind(kind: DownloadMediaKind): String = when (kind) {
            DownloadMediaKind.VIDEO -> "video/mp4"
            DownloadMediaKind.AUDIO -> "audio/mpeg"
            DownloadMediaKind.IMAGE -> "image/jpeg"
            DownloadMediaKind.DOCUMENT -> "application/octet-stream"
        }

        private fun guessExtension(mimeType: String, url: String, kind: DownloadMediaKind): String {
            val cleanUrl = url.lowercase(Locale.US).substringBefore("?").substringBefore("#")
            val fromUrl = cleanUrl.substringAfterLast(".", "").takeIf { it.length in 2..5 && it.all(Char::isLetterOrDigit) }
            if (fromUrl != null) return fromUrl
            val m = mimeType.lowercase(Locale.US)
            return when {
                m.contains("mp4") -> "mp4"
                m.contains("webm") -> "webm"
                m.contains("quicktime") -> "mov"
                m.contains("mpeg") || m.contains("mp3") -> "mp3"
                m.contains("m4a") -> "m4a"
                m.contains("png") -> "png"
                m.contains("webp") -> "webp"
                m.contains("gif") -> "gif"
                m.contains("jpeg") || m.contains("jpg") -> "jpg"
                m.contains("pdf") -> "pdf"
                else -> when (kind) {
                    DownloadMediaKind.VIDEO -> "mp4"
                    DownloadMediaKind.AUDIO -> "mp3"
                    DownloadMediaKind.IMAGE -> "jpg"
                    DownloadMediaKind.DOCUMENT -> "bin"
                }
            }
        }

        private fun sanitizeFileName(raw: String): String {
            return raw.replace(Regex("[^a-zA-Z0-9._-]+"), "_").trim('_')
        }

        fun formatBytes(bytes: Long): String {
            if (bytes < 0L) return "Unknown size"
            if (bytes < 1024L) return "$bytes B"
            val kb = bytes / 1024.0
            if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
            val mb = kb / 1024.0
            if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
            return String.format(Locale.US, "%.2f GB", mb / 1024.0)
        }
    }
}
