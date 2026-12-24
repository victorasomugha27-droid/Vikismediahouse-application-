package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Xml
import androidx.core.text.HtmlCompat
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

private data class RssSource(
    val name: String,
    val url: String,
    val category: String,
    val fallbackResId: Int,
    val maxItems: Int = 12
)

data class CachedNewsResult(
    val articles: List<NewsroomArticle>,
    val lastUpdatedMs: Long
)

class LiveNewsRepository(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    private val cacheFile = File(context.applicationContext.filesDir, CACHE_FILENAME)

    private val rssSources = listOf(
        RssSource(
            name = "Google News Abia",
            url = "https://news.google.com/rss/search?q=Abia+State&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Abia State",
            fallbackResId = R.drawable.img_abia_newsroom,
            maxItems = 15
        ),
        RssSource(
            name = "Channels TV",
            url = "https://www.channelstv.com/feed/",
            category = "Nigeria",
            fallbackResId = R.drawable.img_lagos_skyline,
            maxItems = 10
        ),
        RssSource(
            name = "Premium Times",
            url = "https://www.premiumtimesng.com/feed",
            category = "Nigeria",
            fallbackResId = R.drawable.img_news_desk,
            maxItems = 12
        ),
        RssSource(
            name = "Punch News",
            url = "https://punchng.com/feed/",
            category = "Nigeria",
            fallbackResId = R.drawable.img_lagos_skyline,
            maxItems = 12
        ),
        RssSource(
            name = "Vanguard News",
            url = "https://www.vanguardngr.com/feed/",
            category = "Nigeria",
            fallbackResId = R.drawable.img_news_desk,
            maxItems = 12
        ),
        RssSource(
            name = "Google News Entertainment",
            url = "https://news.google.com/rss/search?q=Nigeria+entertainment+Afrobeats+Nollywood&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Entertainment",
            fallbackResId = R.drawable.img_afrobeats_stage,
            maxItems = 12
        ),
        RssSource(
            name = "BBC Sport Football",
            url = "https://feeds.bbci.co.uk/sport/football/rss.xml",
            category = "Sports",
            fallbackResId = R.drawable.img_sports_arena,
            maxItems = 14
        ),
        RssSource(
            name = "BBC Africa",
            url = "https://feeds.bbci.co.uk/news/world/africa/rss.xml",
            category = "World",
            fallbackResId = R.drawable.img_world_summit,
            maxItems = 14
        )
    )

    suspend fun loadCached(): CachedNewsResult = withContext(Dispatchers.IO) {
        if (!cacheFile.exists()) {
            return@withContext CachedNewsResult(
                articles = BrandCatalog.editorialNewsUpdates,
                lastUpdatedMs = 0L
            )
        }
        try {
            val root = JSONObject(cacheFile.readText())
            val updatedAt = root.optLong("lastUpdatedMs", 0L)
            val arr = root.optJSONArray("articles") ?: JSONArray()
            val list = ArrayList<NewsroomArticle>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val title = obj.optString("title").trim()
                val sourceUrl = obj.optString("sourceUrl").trim()
                if (title.isEmpty() || !isSafeHttpUrl(sourceUrl)) continue
                val category = obj.optString("category", "Nigeria")
                val epochMs = obj.optLong("publishedEpochMs", 0L)
                list.add(
                    NewsroomArticle(
                        id = obj.optString("id").ifBlank { stableId(sourceUrl, title) },
                        title = title,
                        summary = obj.optString("summary"),
                        fullBody = obj.optString("fullBody"),
                        category = category,
                        sourceName = obj.optString("sourceName"),
                        sourceUrl = sourceUrl,
                        imageResId = fallbackDrawableForCategory(category),
                        imageUrl = obj.optString("imageUrl").takeIf { isSafeHttpUrl(it) },
                        imageIsLogo = obj.optBoolean("imageIsLogo", false),
                        publishedLabel = obj.optString("publishedLabel"),
                        publishedEpochMs = epochMs,
                        readTime = obj.optString("readTime"),
                        isLiveFetched = obj.optBoolean("isLiveFetched", true)
                    )
                )
            }
            if (list.isEmpty()) {
                CachedNewsResult(BrandCatalog.editorialNewsUpdates, updatedAt)
            } else {
                CachedNewsResult(mergeDeduplicateAndSort(list, BrandCatalog.editorialNewsUpdates), updatedAt)
            }
        } catch (_: Exception) {
            CachedNewsResult(BrandCatalog.editorialNewsUpdates, 0L)
        }
    }

    suspend fun syncLatestNews(): CachedNewsResult = withContext(Dispatchers.IO) {
        val fetched = coroutineScope {
            val rssJobs = rssSources.map { src ->
                async { fetchRssSource(src) }
            }
            val siteJob = async { fetchOptionalPublicJson() }
            val newsApiJob = async { fetchOptionalNewsApi() }

            val combined = mutableListOf<NewsroomArticle>()
            rssJobs.awaitAll().forEach { combined.addAll(it) }
            combined.addAll(siteJob.await())
            combined.addAll(newsApiJob.await())
            combined
        }

        val nowMs = System.currentTimeMillis()
        if (fetched.isNotEmpty()) {
            val merged = mergeDeduplicateAndSort(fetched, BrandCatalog.editorialNewsUpdates)
            saveCache(merged, nowMs)
            CachedNewsResult(merged, nowMs)
        } else {
            val existing = loadCached()
            if (existing.lastUpdatedMs > 0L) {
                existing
            } else {
                throw IllegalStateException("No news feeds could be reached right now. Showing saved archive.")
            }
        }
    }

    private fun fetchRssSource(source: RssSource): List<NewsroomArticle> {
        return try {
            val req = Request.Builder()
                .url(source.url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/rss+xml, application/xml, text/xml;q=0.9, */*;q=0.8")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val xml = resp.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()
                parseRssXml(xml, source)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchOptionalPublicJson(): List<NewsroomArticle> {
        return try {
            val req = Request.Builder()
                .url("${BrandCatalog.PUBLIC_SITE_URL}/api/news.json")
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                val ct = resp.header("Content-Type").orEmpty()
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful || !ct.contains("json", true) || body.isBlank()) {
                    return emptyList()
                }
                val arr = if (body.trimStart().startsWith("[")) {
                    JSONArray(body)
                } else {
                    JSONObject(body).optJSONArray("articles") ?: JSONArray()
                }
                buildList {
                    for (i in 0 until arr.length().coerceAtMost(25)) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val title = obj.optString("title").trim()
                        val url = obj.optString("url", BrandCatalog.PUBLIC_SITE_URL).trim()
                        if (title.isEmpty() || !isSafeHttpUrl(url)) continue
                        val category = obj.optString("category", "Abia State").trim().ifEmpty { "Abia State" }
                        val summary = stripHtml(obj.optString("summary", obj.optString("excerpt", "")))
                        val pubMs = parseDateToEpoch(obj.optString("publishedAt", obj.optString("pubDate", "")))
                        add(
                            NewsroomArticle(
                                id = obj.optString("id").ifBlank { stableId(url, title) },
                                title = title,
                                summary = summary,
                                fullBody = "$summary\n\nCredit: Viki’s Media House".trim(),
                                category = category,
                                sourceName = "Viki’s Media House",
                                sourceUrl = url,
                                imageResId = fallbackDrawableForCategory(category),
                                imageUrl = obj.optString("imageUrl").takeIf { isSafeHttpUrl(it) },
                                publishedLabel = formatRelativeDate(pubMs),
                                publishedEpochMs = pubMs,
                                isLiveFetched = true
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchOptionalNewsApi(): List<NewsroomArticle> {
        val key = BuildConfig.NEWS_API_KEY.trim()
        if (key.isEmpty() || key.startsWith("MY_")) return emptyList()
        return try {
            val apiUrl = Uri.Builder()
                .scheme("https")
                .authority("newsapi.org")
                .appendPath("v2")
                .appendPath("top-headlines")
                .appendQueryParameter("country", "ng")
                .appendQueryParameter("pageSize", "15")
                .appendQueryParameter("apiKey", key)
                .build()
                .toString()
            val req = Request.Builder()
                .url(apiUrl)
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val raw = resp.body?.string().orEmpty()
                val arr = JSONObject(raw).optJSONArray("articles") ?: return emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val title = obj.optString("title").trim()
                        val url = obj.optString("url").trim()
                        if (title.isEmpty() || title == "[Removed]" || !isSafeHttpUrl(url)) continue
                        val sourceObj = obj.optJSONObject("source")
                        val srcName = sourceObj?.optString("name")?.takeIf { it.isNotBlank() } ?: "NewsAPI"
                        val desc = stripHtml(obj.optString("description", ""))
                        val pubMs = parseDateToEpoch(obj.optString("publishedAt", ""))
                        val imgUrl = obj.optString("urlToImage").takeIf { isSafeHttpUrl(it) }
                        add(
                            NewsroomArticle(
                                id = stableId(url, title),
                                title = title,
                                summary = desc,
                                fullBody = buildString {
                                    if (desc.isNotBlank()) append(desc).append("\n\n")
                                    append("Read the complete report from $srcName using the Original Source button below.\n\n")
                                    append("Credit: $srcName")
                                },
                                category = "Nigeria",
                                sourceName = srcName,
                                sourceUrl = url,
                                imageResId = R.drawable.img_lagos_skyline,
                                imageUrl = imgUrl,
                                publishedLabel = formatRelativeDate(pubMs),
                                publishedEpochMs = pubMs,
                                isLiveFetched = true
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseRssXml(xml: String, source: RssSource): List<NewsroomArticle> {
        val articles = mutableListOf<NewsroomArticle>()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        var inItem = false
        var title = ""
        var link = ""
        var guid = ""
        var desc = ""
        var pubDate = ""
        var imageUrl: String? = null
        var itemSourceName = source.name
        var currentTag = ""

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && articles.size < source.maxItems) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name.orEmpty().lowercase(Locale.US)
                    if (currentTag == "item" || currentTag == "entry") {
                        inItem = true
                        title = ""
                        link = ""
                        guid = ""
                        desc = ""
                        pubDate = ""
                        imageUrl = null
                        itemSourceName = source.name
                    } else if (inItem) {
                        when (currentTag) {
                            "media:thumbnail", "media:content", "enclosure" -> {
                                val candidate = parser.getAttributeValue(null, "url").orEmpty()
                                val typeAttr = parser.getAttributeValue(null, "type").orEmpty()
                                if (imageUrl == null && isSafeHttpUrl(candidate) &&
                                    (currentTag != "enclosure" || typeAttr.startsWith("image/"))
                                ) {
                                    imageUrl = candidate
                                }
                            }
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href").orEmpty()
                                if (href.isNotBlank() && isSafeHttpUrl(href)) {
                                    link = href
                                }
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inItem) {
                        val txt = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> if (title.isBlank()) title += txt else title += txt
                            "link" -> if (link.isBlank()) link = txt.trim()
                            "guid", "id" -> if (guid.isBlank()) guid = txt.trim()
                            "description", "summary", "content:encoded" -> if (desc.length < 1500) desc += txt
                            "pubdate", "published", "updated" -> if (pubDate.isBlank()) pubDate = txt.trim()
                            "source" -> if (txt.isNotBlank()) itemSourceName = txt.trim()
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.orEmpty().lowercase(Locale.US)
                    if ((tag == "item" || tag == "entry") && inItem) {
                        val cleanTitle = stripHtml(title).replace(Regex("\\s+-\\s+${Regex.escape(itemSourceName)}$"), "").trim()
                        val cleanLink = link.trim().ifBlank { guid.trim() }
                        if (cleanTitle.isNotBlank() && isSafeHttpUrl(cleanLink)) {
                            if (imageUrl == null) {
                                imageUrl = extractFirstImageUrl(desc)
                            }
                            // Filter out tiny generic feed logos if we already have high-res category artwork
                            val cleanedImg = imageUrl?.takeUnless {
                                val lower = it.lowercase(Locale.US)
                                lower.contains("logo") || lower.contains("icon")
                            }
                            val plainDesc = stripHtml(desc)
                                .replace(Regex("\\s+"), " ")
                                .take(420)
                                .trim()
                            val epochMs = parseDateToEpoch(pubDate)
                            val displaySource = itemSourceName.ifBlank { source.name }
                            val body = buildString {
                                if (plainDesc.isNotBlank() && !plainDesc.equals(cleanTitle, true)) {
                                    append(plainDesc).append("\n\n")
                                }
                                append("Open the original report below for the full article.\n\n")
                                append("Credit: ").append(displaySource)
                            }
                            articles.add(
                                NewsroomArticle(
                                    id = stableId(cleanLink, cleanTitle),
                                    title = cleanTitle,
                                    summary = plainDesc.ifBlank { "Latest ${source.category.lowercase(Locale.US)} update from $displaySource." },
                                    fullBody = body,
                                    category = source.category,
                                    sourceName = displaySource,
                                    sourceUrl = cleanLink,
                                    imageResId = source.fallbackResId,
                                    imageUrl = cleanedImg,
                                    publishedLabel = formatRelativeDate(epochMs),
                                    publishedEpochMs = epochMs,
                                    isLiveFetched = true
                                )
                            )
                        }
                        inItem = false
                    }
                    currentTag = ""
                }
            }
            event = parser.next()
        }
        return articles
    }

    private fun saveCache(articles: List<NewsroomArticle>, timestampMs: Long) {
        try {
            val arr = JSONArray()
            articles.take(MAX_CACHED_ARTICLES).forEach { art ->
                arr.put(
                    JSONObject().apply {
                        put("id", art.id)
                        put("title", art.title)
                        put("summary", art.summary)
                        put("fullBody", art.fullBody)
                        put("category", art.category)
                        put("sourceName", art.sourceName)
                        put("sourceUrl", art.sourceUrl)
                        put("imageUrl", art.imageUrl ?: "")
                        put("imageIsLogo", art.imageIsLogo)
                        put("publishedLabel", art.publishedLabel)
                        put("publishedEpochMs", art.publishedEpochMs)
                        put("readTime", art.readTime)
                        put("isLiveFetched", art.isLiveFetched)
                    }
                )
            }
            val root = JSONObject().apply {
                put("lastUpdatedMs", timestampMs)
                put("articles", arr)
            }
            cacheFile.writeText(root.toString())
        } catch (_: Exception) {
            // Keep app running even if disk write fails
        }
    }

    companion object {
        private const val CACHE_FILENAME = "news_cache.json"
        private const val MAX_CACHED_ARTICLES = 110
        private const val USER_AGENT = "VikisMediaHouseApp/4.0 (https://vikis-media-house-2cf.pages.dev)"

        fun mergeDeduplicateAndSort(
            primary: List<NewsroomArticle>,
            fallbackArchive: List<NewsroomArticle>
        ): List<NewsroomArticle> {
            val seenIds = HashSet<String>()
            val seenUrls = HashSet<String>()
            val seenTitles = HashSet<String>()
            val out = ArrayList<NewsroomArticle>(primary.size + fallbackArchive.size)

            fun tryAdd(article: NewsroomArticle) {
                val normUrl = article.sourceUrl.trim().lowercase(Locale.US).substringBefore("?")
                val normTitle = article.title.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), " ")
                if (seenIds.contains(article.id)) return
                if (normUrl.isNotBlank() && article.isLiveFetched && seenUrls.contains(normUrl)) return
                if (normTitle.length > 18 && seenTitles.contains(normTitle)) return
                seenIds.add(article.id)
                if (normUrl.isNotBlank() && article.isLiveFetched) seenUrls.add(normUrl)
                if (normTitle.length > 18) seenTitles.add(normTitle)
                out.add(article)
            }

            primary.forEach(::tryAdd)
            fallbackArchive.forEach(::tryAdd)

            return out.sortedWith(
                compareByDescending<NewsroomArticle> { it.publishedEpochMs }
                    .thenByDescending { it.isLiveFetched }
            )
        }

        fun isSafeHttpUrl(url: String?): Boolean {
            if (url.isNullOrBlank()) return false
            val lower = url.trim().lowercase(Locale.US)
            return lower.startsWith("https://") || lower.startsWith("http://")
        }

        private fun stableId(url: String, title: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest("${url.trim()}|${title.trim()}".toByteArray(Charsets.UTF_8))
            return "live_" + digest.take(8).joinToString("") { "%02x".format(it) }
        }

        private fun stripHtml(raw: String): String {
            if (raw.isBlank()) return ""
            return HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()
        }

        private fun extractFirstImageUrl(html: String): String? {
            val match = Regex("""<img[^>]+src=["'](https?://[^"']+)["']""", RegexOption.IGNORE_CASE)
                .find(html)
            return match?.groupValues?.getOrNull(1)?.takeIf { isSafeHttpUrl(it) }
        }

        private fun parseDateToEpoch(raw: String): Long {
            if (raw.isBlank()) return 0L
            val formats = listOf(
                "EEE, dd MMM yyyy HH:mm:ss Z",
                "EEE, dd MMM yyyy HH:mm:ss zzz",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
            )
            for (pattern in formats) {
                try {
                    val sdf = SimpleDateFormat(pattern, Locale.US)
                    if (pattern.endsWith("'Z'")) {
                        sdf.timeZone = TimeZone.getTimeZone("UTC")
                    }
                    val parsed = sdf.parse(raw.trim())
                    if (parsed != null) return parsed.time
                } catch (_: Exception) {
                }
            }
            return 0L
        }

        fun formatRelativeDate(epochMs: Long): String {
            if (epochMs <= 0L) return "Recent"
            val diffMin = ((System.currentTimeMillis() - epochMs) / 60_000L).coerceAtLeast(0L)
            return when {
                diffMin < 1 -> "Just now"
                diffMin < 60 -> "${diffMin}m ago"
                diffMin < 1440 -> "${diffMin / 60}h ago"
                else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(epochMs))
            }
        }

        fun formatTimestampShort(epochMs: Long): String {
            if (epochMs <= 0L) return "Not synced yet"
            val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
            return fmt.format(Date(epochMs))
        }

        fun fallbackDrawableForCategory(category: String): Int {
            return when (category.lowercase(Locale.US)) {
                "abia state" -> R.drawable.img_abia_newsroom
                "entertainment" -> R.drawable.img_afrobeats_stage
                "sports" -> R.drawable.img_sports_arena
                "world" -> R.drawable.img_world_summit
                else -> R.drawable.img_lagos_skyline
            }
        }
    }
}
