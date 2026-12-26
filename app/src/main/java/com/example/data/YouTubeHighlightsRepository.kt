package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class YouTubeHighlightResult(
    val videoId: String,
    val title: String,
    val channelName: String
)

/**
 * Finds real YouTube highlight videos for finished Football and Basketball matches
 * with zero API keys required and caches results on disk for instant replay inside
 * the app's embedded InAppVideoPlayer (zero external redirects).
 */
class YouTubeHighlightsRepository(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    private val cacheFile = File(context.applicationContext.filesDir, "yt_highlights_cache.json")
    private val memoryCache = ConcurrentHashMap<String, YouTubeHighlightResult>()

    init {
        loadCacheSync()
    }

    suspend fun findHighlightForMatch(match: SportyMatchItem): YouTubeHighlightResult? =
        withContext(Dispatchers.IO) {
            if (match.status != MatchStatus.FINISHED) return@withContext null
            memoryCache[match.id]?.let { return@withContext it }

            val query = buildString {
                append(match.homeTeam).append(" vs ").append(match.awayTeam)
                if (match.sport == SportKind.BASKETBALL) {
                    append(" full game highlights NBA")
                } else {
                    append(" highlights ")
                    if (match.homeScore.isNotBlank() && match.awayScore.isNotBlank()) {
                        append(match.homeScore).append("-").append(match.awayScore)
                    }
                }
            }.trim()

            val result = searchYouTube(query)
                ?: searchYouTube("${match.homeTeam} ${match.awayTeam} highlights")

            if (result != null) {
                memoryCache[match.id] = result
                persistCache()
            }
            result
        }

    private fun searchYouTube(query: String): YouTubeHighlightResult? {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val req = Request.Builder()
                .url("https://www.youtube.com/results?search_query=$encoded")
                .header("User-Agent", USER_AGENT)
                .header("Accept-Language", "en-US,en;q=0.9")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val html = resp.body?.string().orEmpty()
                if (html.isBlank()) return null

                val matchRegex = Regex(
                    """"videoRenderer":\{"videoId":"([A-Za-z0-9_-]{11})".*?"title":\{"runs":\[\{"text":"([^"\\]*(?:\\.[^"\\]*)*)"\}"""
                )
                val channelRegex = Regex(
                    """"ownerText":\{"runs":\[\{"text":"([^"\\]*(?:\\.[^"\\]*)*)"\}"""
                )

                val m = matchRegex.find(html) ?: return null
                val videoId = m.groupValues[1]
                if (videoId.length != 11) return null
                val title = unescapeJsonString(m.groupValues[2])
                val snippetAfter = html.substring(m.range.first, (m.range.first + 1800).coerceAtMost(html.length))
                val channel = channelRegex.find(snippetAfter)?.groupValues?.getOrNull(1)
                    ?.let(::unescapeJsonString)
                    ?.ifBlank { "YouTube Sports" }
                    ?: "YouTube Sports"

                YouTubeHighlightResult(videoId = videoId, title = title, channelName = channel)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun unescapeJsonString(raw: String): String {
        return try {
            JSONObject("{\"t\":\"$raw\"}").optString("t", raw)
        } catch (_: Exception) {
            raw.replace("\\u0026", "&").replace("\\\"", "\"")
        }
    }

    private fun loadCacheSync() {
        if (!cacheFile.exists()) return
        try {
            val root = JSONObject(cacheFile.readText())
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val o = root.optJSONObject(k) ?: continue
                val vid = o.optString("videoId")
                if (vid.length == 11) {
                    memoryCache[k] = YouTubeHighlightResult(
                        videoId = vid,
                        title = o.optString("title"),
                        channelName = o.optString("channelName", "YouTube")
                    )
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun persistCache() {
        try {
            val root = JSONObject()
            var count = 0
            for ((k, v) in memoryCache) {
                if (count >= 150) break
                root.put(
                    k,
                    JSONObject().apply {
                        put("videoId", v.videoId)
                        put("title", v.title)
                        put("channelName", v.channelName)
                    }
                )
                count++
            }
            cacheFile.writeText(root.toString())
        } catch (_: Exception) {
        }
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
    }
}
