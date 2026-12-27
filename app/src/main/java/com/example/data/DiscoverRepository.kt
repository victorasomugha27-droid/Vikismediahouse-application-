package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class DiscoverSourceType(val label: String) {
    LIVE_MATCH("Live Match"),
    FILM("Free Film"),
    TRAILER("Trailer"),
    AUDIO("Audio")
}

data class DiscoverMediaItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String?,
    val qualityBadge: String,
    val sourceType: DiscoverSourceType,
    val sourceName: String,
    val videoSource: VideoSource? = null,
    val downloadUrl: String? = null,
    val downloadMimeType: String = "video/mp4",
    val isDownloadable: Boolean = false
)

data class DiscoverSearchResult(
    val items: List<DiscoverMediaItem>,
    val note: String
)

/**
 * Zero-API-key media discovery repository powered by open public sources:
 * 1. Internet Archive Creative Commons movies (direct MP4 stream + download)
 * 2. iTunes Search API official movie trailers & song previews (direct playable M4V/M4A)
 */
class DiscoverRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    suspend fun discover(query: String): DiscoverSearchResult = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        val effectiveQuery = cleanQuery.ifBlank { "africa documentary short film" }

        val (archiveItems, trailerItems) = coroutineScope {
            val archiveJob = async {
                fetchInternetArchiveMovies(effectiveQuery)
            }
            val trailerJob = async {
                fetchItunesTrailersAndAudio(cleanQuery.ifBlank { "nollywood action" })
            }
            archiveJob.await() to trailerJob.await()
        }

        val combined = buildList {
            addAll(archiveItems)
            addAll(trailerItems)
        }.distinctBy { it.id }

        val note = if (combined.isNotEmpty()) {
            "Showing ${combined.size} items from public Internet Archive CC films & official trailers — no API key required."
        } else {
            "No public items matched \"$cleanQuery\". Try keywords like documentary, action, or music."
        }
        DiscoverSearchResult(
            items = combined,
            note = note
        )
    }

    private suspend fun fetchInternetArchiveMovies(query: String): List<DiscoverMediaItem> = coroutineScope {
        val identifiers = try {
            val encoded = URLEncoder.encode(
                "mediatype:movies AND ($query) AND -subject:porn",
                "UTF-8"
            )
            val url = "https://archive.org/advancedsearch.php?q=$encoded&fl[]=identifier&fl[]=title&fl[]=description&fl[]=downloads&sort[]=downloads+desc&rows=8&page=1&output=json"
            val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) emptyList()
                else {
                    val docs = JSONObject(resp.body?.string().orEmpty())
                        .optJSONObject("response")
                        ?.optJSONArray("docs") ?: return@use emptyList()
                    (0 until docs.length()).mapNotNull { idx ->
                        val doc = docs.optJSONObject(idx) ?: return@mapNotNull null
                        val id = doc.optString("identifier").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                        val title = doc.optString("title", id).trim()
                        val desc = doc.opt("description")?.toString()?.replace(Regex("<[^>]+>"), " ")
                            ?.replace(Regex("\\s+"), " ")?.trim().orEmpty()
                        Triple(id, title, desc.take(180))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }

        identifiers.take(6).map { (id, title, desc) ->
            async {
                resolveArchiveMp4(id, title, desc)
            }
        }.awaitAll().filterNotNull()
    }

    private fun resolveArchiveMp4(identifier: String, title: String, desc: String): DiscoverMediaItem? {
        return try {
            val metaUrl = "https://archive.org/metadata/$identifier"
            val req = Request.Builder().url(metaUrl).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val root = JSONObject(resp.body?.string().orEmpty())
                val files = root.optJSONArray("files") ?: return null
                var mp4Name: String? = null
                var bestSize = Long.MAX_VALUE
                for (i in 0 until files.length()) {
                    val f = files.optJSONObject(i) ?: continue
                    val name = f.optString("name")
                    if (name.endsWith(".mp4", true) && !name.contains("ia.mp4", true)) {
                        val size = f.optLong("size", Long.MAX_VALUE)
                        // Pick a mobile-friendly MP4 file under ~120MB first if multiple exist
                        if (size in 1..120_000_000L && size < bestSize) {
                            mp4Name = name
                            bestSize = size
                        } else if (mp4Name == null) {
                            mp4Name = name
                        }
                    }
                }
                val selectedFile = mp4Name ?: return null
                val encodedFile = URLEncoder.encode(selectedFile, "UTF-8").replace("+", "%20")
                val directUrl = "https://archive.org/download/$identifier/$encodedFile"
                val thumbUrl = "https://archive.org/services/img/$identifier"
                DiscoverMediaItem(
                    id = "ia_$identifier",
                    title = title,
                    subtitle = desc.ifBlank { "Open-access film stream & direct download via Internet Archive." },
                    thumbnailUrl = thumbUrl,
                    qualityBadge = "MP4",
                    sourceType = DiscoverSourceType.FILM,
                    sourceName = "Internet Archive",
                    videoSource = VideoSource.DirectStream(
                        url = directUrl,
                        title = title,
                        subtitle = "Internet Archive • Direct MP4",
                        isLive = false
                    ),
                    downloadUrl = directUrl,
                    downloadMimeType = "video/mp4",
                    isDownloadable = true
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchItunesTrailersAndAudio(term: String): List<DiscoverMediaItem> {
        val out = mutableListOf<DiscoverMediaItem>()
        val encoded = try {
            URLEncoder.encode(term, "UTF-8")
        } catch (_: Exception) {
            return emptyList()
        }
        // Trailers
        runCatching {
            val req = Request.Builder()
                .url("https://itunes.apple.com/search?term=$encoded&country=US&media=movie&entity=movie&limit=8")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val arr = JSONObject(resp.body?.string().orEmpty()).optJSONArray("results")
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val o = arr.optJSONObject(i) ?: continue
                            val preview = o.optString("previewUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) } ?: continue
                            val title = o.optString("trackName").ifBlank { continue }
                            val art = o.optString("artworkUrl100").replace("100x100", "400x400")
                                .takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                            val genre = o.optString("primaryGenreName", "Trailer")
                            out.add(
                                DiscoverMediaItem(
                                    id = "itunes_mv_${o.optLong("trackId", i.toLong())}",
                                    title = "$title — Official Trailer",
                                    subtitle = o.optString("shortDescription").ifBlank { "$genre preview trailer" },
                                    thumbnailUrl = art,
                                    qualityBadge = "HD TRAILER",
                                    sourceType = DiscoverSourceType.TRAILER,
                                    sourceName = "iTunes Trailers",
                                    videoSource = VideoSource.DirectStream(preview, title, "$genre • Trailer", false),
                                    downloadUrl = preview,
                                    downloadMimeType = "video/mp4",
                                    isDownloadable = true
                                )
                            )
                        }
                    }
                }
            }
        }
        // Audio Previews
        runCatching {
            val req = Request.Builder()
                .url("https://itunes.apple.com/search?term=$encoded&country=NG&media=music&entity=song&limit=6")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val arr = JSONObject(resp.body?.string().orEmpty()).optJSONArray("results")
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val o = arr.optJSONObject(i) ?: continue
                            val preview = o.optString("previewUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) } ?: continue
                            val title = o.optString("trackName").ifBlank { continue }
                            val artist = o.optString("artistName", "Artist")
                            val art = o.optString("artworkUrl100").replace("100x100", "400x400")
                                .takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                            out.add(
                                DiscoverMediaItem(
                                    id = "itunes_sg_${o.optLong("trackId", i.toLong())}",
                                    title = title,
                                    subtitle = "$artist • ${o.optString("collectionName", "Single")}",
                                    thumbnailUrl = art,
                                    qualityBadge = "M4A AUDIO",
                                    sourceType = DiscoverSourceType.AUDIO,
                                    sourceName = "iTunes Music",
                                    videoSource = VideoSource.DirectStream(preview, title, artist, false),
                                    downloadUrl = preview,
                                    downloadMimeType = "audio/mp4",
                                    isDownloadable = true
                                )
                            )
                        }
                    }
                }
            }
        }
        return out
    }

    private fun isRealKey(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.isNotBlank() && !trimmed.startsWith("MY_", ignoreCase = true)
    }

    companion object {
        private const val USER_AGENT = "VikisMediaHouseApp/6.0 (https://vikis-media-house-2cf.pages.dev)"
    }
}

object YouTubeIdExtractor {
    private val patterns = listOf(
        Regex("""(?:youtube\.com/watch\?v=|youtu\.be/|youtube\.com/embed/|youtube\.com/shorts/)([A-Za-z0-9_-]{11})""")
    )

    fun extractVideoId(url: String): String? {
        for (p in patterns) {
            val m = p.find(url)
            if (m != null) return m.groupValues.getOrNull(1)
        }
        return null
    }
}
