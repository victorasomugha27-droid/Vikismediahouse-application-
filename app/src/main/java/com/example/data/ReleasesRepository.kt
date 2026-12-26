package com.example.data

import android.content.Context
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit

data class FilmReleaseItem(
    val id: String,
    val title: String,
    val director: String,
    val genre: String,
    val releaseDateLabel: String,
    val summary: String,
    val posterUrl: String?,
    val trailerUrl: String?,
    val rank: Int,
    val priceLabel: String = ""
)

data class LiveReleasesState(
    val songs: List<SongUpdateItem> = emptyList(),
    val films: List<FilmReleaseItem> = emptyList(),
    val lastUpdatedMs: Long = 0L,
    val isRefreshing: Boolean = false
)

/**
 * Fetches live New Song Releases (Nigeria & Global charts with real playable M4A audio previews)
 * and New Film Releases (with high-res posters, synopses, release dates & playable M4V trailers)
 * from public Apple iTunes RSS endpoints — zero API keys and zero external redirects.
 */
class ReleasesRepository(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val songsCacheFile = File(context.applicationContext.filesDir, "live_songs_cache.json")
    private val filmsCacheFile = File(context.applicationContext.filesDir, "live_films_cache.json")

    suspend fun loadCached(): LiveReleasesState = withContext(Dispatchers.IO) {
        val songs = readSongsCache()
        val films = readFilmsCache()
        val ts = maxOf(
            if (songsCacheFile.exists()) songsCacheFile.lastModified() else 0L,
            if (filmsCacheFile.exists()) filmsCacheFile.lastModified() else 0L
        )
        LiveReleasesState(songs = songs, films = films, lastUpdatedMs = ts)
    }

    suspend fun syncReleases(): LiveReleasesState = withContext(Dispatchers.IO) {
        val (ngSongs, globalSongs, topFilms) = coroutineScope {
            val ngDef = async { fetchSongsFeed(NG_SONGS_URL, "Nigeria Chart") }
            val glDef = async { fetchSongsFeed(US_SONGS_URL, "Global Chart") }
            val filmDef = async { fetchFilmsFeed(US_MOVIES_URL) }
            Triple(ngDef.await(), glDef.await(), filmDef.await())
        }

        val seenSongs = HashSet<String>()
        val mergedSongs = (ngSongs + globalSongs).filter { song ->
            val key = "${song.title.lowercase(Locale.US)}|${song.artist.lowercase(Locale.US)}"
                .replace(Regex("[^a-z0-9|]+"), "")
            key.length > 3 && seenSongs.add(key)
        }

        val finalSongs = if (mergedSongs.isNotEmpty()) {
            saveSongsCache(mergedSongs)
            mergedSongs
        } else {
            readSongsCache()
        }

        val finalFilms = if (topFilms.isNotEmpty()) {
            saveFilmsCache(topFilms)
            topFilms
        } else {
            readFilmsCache()
        }

        LiveReleasesState(
            songs = finalSongs,
            films = finalFilms,
            lastUpdatedMs = System.currentTimeMillis(),
            isRefreshing = false
        )
    }

    private fun fetchSongsFeed(url: String, chartLabel: String): List<SongUpdateItem> {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val root = JSONObject(resp.body?.string().orEmpty())
                val entries = root.optJSONObject("feed")?.optJSONArray("entry") ?: return emptyList()
                buildList {
                    for (i in 0 until entries.length()) {
                        val e = entries.optJSONObject(i) ?: continue
                        val title = e.optJSONObject("im:name")?.optString("label")?.trim().orEmpty()
                        val artist = e.optJSONObject("im:artist")?.optString("label")?.trim().orEmpty()
                        if (title.isBlank() || artist.isBlank()) continue
                        val genre = e.optJSONObject("category")?.optJSONObject("attributes")?.optString("label")
                            ?.trim().orEmpty().ifBlank { "New Release" }
                        val releaseDate = e.optJSONObject("im:releaseDate")?.optJSONObject("attributes")
                            ?.optString("label").orEmpty()
                        val imgArr = e.optJSONArray("im:image")
                        val rawImg = if (imgArr != null && imgArr.length() > 0) {
                            imgArr.optJSONObject(imgArr.length() - 1)?.optString("label").orEmpty()
                        } else ""
                        val hiResImg = rawImg
                            .replace("170x170bb", "500x500bb")
                            .replace("60x60bb", "500x500bb")
                            .takeIf { LiveNewsRepository.isSafeHttpUrl(it) }

                        var previewUrl: String? = null
                        val links = e.optJSONArray("link")
                        if (links != null) {
                            for (l in 0 until links.length()) {
                                val attr = links.optJSONObject(l)?.optJSONObject("attributes") ?: continue
                                val type = attr.optString("type")
                                val href = attr.optString("href")
                                if (type.startsWith("audio/") && LiveNewsRepository.isSafeHttpUrl(href)) {
                                    previewUrl = href
                                    break
                                }
                            }
                        }

                        val rawId = e.optJSONObject("id")?.optJSONObject("attributes")?.optString("im:id")
                            ?.ifBlank { "${i}_$title" } ?: "${i}_$title"
                        add(
                            SongUpdateItem(
                                id = "rel_${chartLabel.take(2).lowercase(Locale.US)}_$rawId",
                                title = title,
                                artist = artist,
                                genre = genre,
                                duration = "Preview 0:30",
                                releaseLabel = "#${i + 1} $chartLabel",
                                mood = if (releaseDate.isNotBlank()) "Released $releaseDate" else chartLabel,
                                imageResId = R.drawable.img_afrobeats_stage,
                                imageUrl = hiResImg,
                                audioUrl = previewUrl
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchFilmsFeed(url: String): List<FilmReleaseItem> {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val root = JSONObject(resp.body?.string().orEmpty())
                val entries = root.optJSONObject("feed")?.optJSONArray("entry") ?: return emptyList()
                buildList {
                    for (i in 0 until entries.length()) {
                        val e = entries.optJSONObject(i) ?: continue
                        val title = e.optJSONObject("im:name")?.optString("label")?.trim().orEmpty()
                        if (title.isBlank()) continue
                        val director = e.optJSONObject("im:artist")?.optString("label")?.trim().orEmpty()
                            .ifBlank { "Feature Film" }
                        val genre = e.optJSONObject("category")?.optJSONObject("attributes")?.optString("label")
                            ?.trim().orEmpty().ifBlank { "Cinema" }
                        val releaseDate = e.optJSONObject("im:releaseDate")?.optJSONObject("attributes")
                            ?.optString("label").orEmpty().ifBlank { "New Release" }
                        val summary = e.optJSONObject("summary")?.optString("label")?.trim().orEmpty()
                            .ifBlank { "Now featured on the global cinema release chart." }
                        val priceLabel = e.optJSONObject("im:rentalPrice")?.optString("label").orEmpty()
                            .ifBlank { e.optJSONObject("im:price")?.optString("label").orEmpty() }

                        val imgArr = e.optJSONArray("im:image")
                        val rawImg = if (imgArr != null && imgArr.length() > 0) {
                            imgArr.optJSONObject(imgArr.length() - 1)?.optString("label").orEmpty()
                        } else ""
                        val hiResPoster = rawImg
                            .replace("115x170bb", "400x600bb")
                            .replace("113x170bb", "400x600bb")
                            .replace("60x60bb", "400x600bb")
                            .takeIf { LiveNewsRepository.isSafeHttpUrl(it) }

                        var trailerUrl: String? = null
                        val links = e.optJSONArray("link")
                        if (links != null) {
                            for (l in 0 until links.length()) {
                                val attr = links.optJSONObject(l)?.optJSONObject("attributes") ?: continue
                                val type = attr.optString("type")
                                val href = attr.optString("href")
                                if (type.startsWith("video/") && LiveNewsRepository.isSafeHttpUrl(href)) {
                                    trailerUrl = href
                                    break
                                }
                            }
                        }

                        val rawId = e.optJSONObject("id")?.optJSONObject("attributes")?.optString("im:id")
                            ?.ifBlank { "film_$i" } ?: "film_$i"
                        add(
                            FilmReleaseItem(
                                id = "film_rel_$rawId",
                                title = title,
                                director = director,
                                genre = genre,
                                releaseDateLabel = releaseDate,
                                summary = summary,
                                posterUrl = hiResPoster,
                                trailerUrl = trailerUrl,
                                rank = i + 1,
                                priceLabel = priceLabel
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveSongsCache(items: List<SongUpdateItem>) {
        try {
            val arr = JSONArray()
            items.forEach { s ->
                arr.put(
                    JSONObject().apply {
                        put("id", s.id)
                        put("title", s.title)
                        put("artist", s.artist)
                        put("genre", s.genre)
                        put("duration", s.duration)
                        put("releaseLabel", s.releaseLabel)
                        put("mood", s.mood)
                        put("imageUrl", s.imageUrl ?: "")
                        put("audioUrl", s.audioUrl ?: "")
                    }
                )
            }
            songsCacheFile.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    private fun readSongsCache(): List<SongUpdateItem> {
        if (!songsCacheFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(songsCacheFile.readText())
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val title = o.optString("title").trim()
                if (title.isBlank()) return@mapNotNull null
                SongUpdateItem(
                    id = o.optString("id"),
                    title = title,
                    artist = o.optString("artist"),
                    genre = o.optString("genre", "New Release"),
                    duration = o.optString("duration", "Preview 0:30"),
                    releaseLabel = o.optString("releaseLabel", "Chart Release"),
                    mood = o.optString("mood", ""),
                    imageResId = R.drawable.img_afrobeats_stage,
                    imageUrl = o.optString("imageUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                    audioUrl = o.optString("audioUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveFilmsCache(items: List<FilmReleaseItem>) {
        try {
            val arr = JSONArray()
            items.forEach { f ->
                arr.put(
                    JSONObject().apply {
                        put("id", f.id)
                        put("title", f.title)
                        put("director", f.director)
                        put("genre", f.genre)
                        put("releaseDateLabel", f.releaseDateLabel)
                        put("summary", f.summary)
                        put("posterUrl", f.posterUrl ?: "")
                        put("trailerUrl", f.trailerUrl ?: "")
                        put("rank", f.rank)
                        put("priceLabel", f.priceLabel)
                    }
                )
            }
            filmsCacheFile.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    private fun readFilmsCache(): List<FilmReleaseItem> {
        if (!filmsCacheFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(filmsCacheFile.readText())
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val title = o.optString("title").trim()
                if (title.isBlank()) return@mapNotNull null
                FilmReleaseItem(
                    id = o.optString("id"),
                    title = title,
                    director = o.optString("director"),
                    genre = o.optString("genre", "Cinema"),
                    releaseDateLabel = o.optString("releaseDateLabel", "New Release"),
                    summary = o.optString("summary"),
                    posterUrl = o.optString("posterUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                    trailerUrl = o.optString("trailerUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                    rank = o.optInt("rank", i + 1),
                    priceLabel = o.optString("priceLabel")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val NG_SONGS_URL = "https://itunes.apple.com/ng/rss/topsongs/limit=30/json"
        private const val US_SONGS_URL = "https://itunes.apple.com/us/rss/topsongs/limit=25/json"
        private const val US_MOVIES_URL = "https://itunes.apple.com/us/rss/topmovies/limit=25/json"
        private const val USER_AGENT = "VikisMediaHouseApp/5.0 (https://vikis-media-house-2cf.pages.dev)"
    }
}
