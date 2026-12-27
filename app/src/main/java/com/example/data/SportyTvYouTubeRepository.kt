package com.example.data

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class SportyTvVideoItem(
    val videoId: String,
    val title: String,
    val publishedLabel: String,
    val publishedEpochMs: Long,
    val thumbnailUrl: String,
    val isLiveOrMatch: Boolean
)

/**
 * Fetches live football matches, shows, and highlights directly from SportyTV's official
 * YouTube channel Atom RSS feed (UCwu87p766uwEyzG1p8dEMlg) — zero API key required.
 * Playback stays 100% embedded inside the app.
 */
class SportyTvYouTubeRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    suspend fun fetchLatestVideos(): List<SportyTvVideoItem> = withContext(Dispatchers.IO) {
        val url = "https://www.youtube.com/feeds/videos.xml?channel_id=$SPORTY_TV_CHANNEL_ID"
        runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val xml = resp.body?.string().orEmpty()
                if (xml.isBlank()) return@use emptyList()
                parseAtomFeed(xml)
            }
        }.getOrDefault(emptyList())
    }

    private fun parseAtomFeed(xml: String): List<SportyTvVideoItem> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        val items = mutableListOf<SportyTvVideoItem>()
        var inEntry = false
        var tag = ""
        var videoId = ""
        var title = ""
        var published = ""
        var thumb = ""

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && items.size < 20) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    tag = parser.name.orEmpty().lowercase(Locale.US)
                    if (tag == "entry") {
                        inEntry = true
                        videoId = ""; title = ""; published = ""; thumb = ""
                    } else if (inEntry && tag == "media:thumbnail") {
                        val candidate = parser.getAttributeValue(null, "url").orEmpty()
                        if (LiveNewsRepository.isSafeHttpUrl(candidate)) thumb = candidate
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inEntry) {
                        val text = parser.text.orEmpty()
                        when (tag) {
                            "yt:videoid" -> if (videoId.isBlank()) videoId = text.trim()
                            "title" -> title += text
                            "published" -> if (published.isBlank()) published = text.trim()
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val endTag = parser.name.orEmpty().lowercase(Locale.US)
                    if (endTag == "entry" && inEntry) {
                        val cleanId = videoId.trim()
                        val cleanTitle = title.trim()
                        if (cleanId.isNotBlank() && cleanTitle.isNotBlank()) {
                            val epochMs = parseIsoDate(published)
                            val lower = cleanTitle.lowercase(Locale.US)
                            val isMatch = lower.contains("live") ||
                                lower.contains(" vs ") ||
                                lower.contains("match") ||
                                lower.contains("highlight") ||
                                lower.contains("serie a") ||
                                lower.contains("bundesliga") ||
                                lower.contains("laliga") ||
                                lower.contains("football") ||
                                lower.contains("goal")
                            items.add(
                                SportyTvVideoItem(
                                    videoId = cleanId,
                                    title = cleanTitle,
                                    publishedLabel = LiveNewsRepository.formatFullDateTime(epochMs),
                                    publishedEpochMs = epochMs,
                                    thumbnailUrl = thumb.ifBlank { "https://i.ytimg.com/vi/$cleanId/hqdefault.jpg" },
                                    isLiveOrMatch = isMatch
                                )
                            )
                        }
                        inEntry = false
                    }
                    tag = ""
                }
            }
            event = parser.next()
        }
        return items.sortedWith(
            compareByDescending<SportyTvVideoItem> { it.isLiveOrMatch }
                .thenByDescending { it.publishedEpochMs }
        )
    }

    private fun parseIsoDate(raw: String): Long {
        if (raw.isBlank()) return 0L
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        for (p in patterns) {
            runCatching {
                val sdf = SimpleDateFormat(p, Locale.US)
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                return sdf.parse(raw.trim())?.time ?: 0L
            }
        }
        return 0L
    }

    companion object {
        const val SPORTY_TV_CHANNEL_ID = "UCwu87p766uwEyzG1p8dEMlg"
        private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) VikisMediaHouse/6.0"
    }
}
