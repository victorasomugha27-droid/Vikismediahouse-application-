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
    val maxItems: Int = 35,
    val defaultRegion: String = "",
    val allowTextOnly: Boolean = false
)

data class CachedNewsResult(
    val articles: List<NewsroomArticle>,
    val lastUpdatedMs: Long,
    val realStoryCount: Int = 0
)

/**
 * Multi-tier news aggregator (up to 1,000 cached stories/day):
 * - Direct-image RSS/JSON feeds carry verified publisher photographs (zero illustrative placeholders).
 * - Google News RSS regional/category queries expand Abia State, Nigeria & International coverage
 *   with clean text-only cards when a feed item does not include a direct image URL.
 */
class LiveNewsRepository(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val cacheFile = File(context.applicationContext.filesDir, CACHE_FILENAME)

    private val rssSources = listOf(
        // Abia State (Real publisher photos!)
        RssSource("Vanguard Abia", "https://www.vanguardngr.com/tag/abia-state/feed/", "Abia State", 30),
        RssSource("Daily Post Abia", "https://dailypost.ng/tag/abia/feed/", "Abia State", 30),
        RssSource("Daily Post Enyimba", "https://dailypost.ng/tag/enyimba/feed/", "Abia State", 25),

        // Current Affairs — Nigeria, Africa & International
        RssSource("Punch News", "https://punchng.com/feed/", "Current Affairs", 35),
        RssSource("Punch Metro", "https://punchng.com/topics/metro-plus/feed/", "Current Affairs", 35),
        RssSource("Arise News", "https://www.arise.tv/feed/", "Current Affairs", 35, "Nigeria", true),
        RssSource("Vanguard News", "https://www.vanguardngr.com/feed/", "Current Affairs", 30),
        RssSource("Daily Post Nigeria", "https://dailypost.ng/feed/", "Current Affairs", 30),
        RssSource("Channels TV", "https://www.channelstv.com/feed/", "Current Affairs", 25),
        RssSource("Premium Times", "https://www.premiumtimesng.com/feed", "Current Affairs", 25),
        RssSource("BBC News Top", "https://feeds.bbci.co.uk/news/rss.xml", "Current Affairs", 35, "International"),
        RssSource("BBC Africa", "https://feeds.bbci.co.uk/news/world/africa/rss.xml", "Current Affairs", 40),
        RssSource("BBC World", "https://feeds.bbci.co.uk/news/world/rss.xml", "Current Affairs", 40),
        RssSource("Al Jazeera", "https://www.aljazeera.com/xml/rss/all.xml", "Current Affairs", 35, "International", true),
        RssSource("CNN World", "https://rss.cnn.com/rss/edition_world.rss", "Current Affairs", 30, "International", true),

        // Business
        RssSource("BBC Business", "https://feeds.bbci.co.uk/news/business/rss.xml", "Business", 50),
        RssSource("Punch Business", "https://punchng.com/topics/business/feed/", "Business", 35),
        RssSource("Vanguard Business", "https://www.vanguardngr.com/category/business/feed/", "Business", 30),
        RssSource("Daily Post Business", "https://dailypost.ng/business/feed/", "Business", 30),
        RssSource("Premium Times Business", "https://www.premiumtimesng.com/category/business/feed", "Business", 25),

        // Technology
        RssSource("BBC Technology", "https://feeds.bbci.co.uk/news/technology/rss.xml", "Technology", 35),
        RssSource("Punch Tech", "https://punchng.com/topics/technology/feed/", "Technology", 35),
        RssSource("Vanguard Tech", "https://www.vanguardngr.com/category/technology/feed/", "Technology", 30),
        RssSource("TechCabal", "https://techcabal.com/feed/", "Technology", 20),
        RssSource("The Verge", "https://www.theverge.com/rss/index.xml", "Technology", 20),

        // Entertainment (Afrobeats, Nollywood, Cinema, Celebrity)
        RssSource("BellaNaija", "https://www.bellanaija.com/feed/", "Entertainment", 50),
        RssSource("Punch Entertainment", "https://punchng.com/topics/entertainment/feed/", "Entertainment", 35),
        RssSource("Vanguard Entertainment", "https://www.vanguardngr.com/category/entertainment/feed/", "Entertainment", 30),
        RssSource("Daily Post Entertainment", "https://dailypost.ng/entertainment/feed/", "Entertainment", 30),
        RssSource("Premium Times Entertainment", "https://www.premiumtimesng.com/category/entertainment/feed", "Entertainment", 25),
        RssSource("BBC Entertainment", "https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml", "Entertainment", 35),

        // Lifestyle (Health, Wellness, Fashion, Culture)
        RssSource("BBC Health", "https://feeds.bbci.co.uk/news/health/rss.xml", "Lifestyle", 57),
        RssSource("Daily Post Health", "https://dailypost.ng/health/feed/", "Lifestyle", 25),

        // Sports (NPFL, Premier League, Transfers, Football, Basketball)
        RssSource("BBC Sport Football", "https://feeds.bbci.co.uk/sport/football/rss.xml", "Sports", 57),
        RssSource("BBC Sport Basketball", "https://feeds.bbci.co.uk/sport/basketball/rss.xml", "Sports", 25),
        RssSource("Sky Sports Football", "https://www.skysports.com/rss/12040", "Sports", 30),
        RssSource("Punch Sports", "https://punchng.com/topics/sports/feed/", "Sports", 35),
        RssSource("Vanguard Sports", "https://www.vanguardngr.com/category/sports/feed/", "Sports", 30),
        RssSource("Vanguard NPFL", "https://www.vanguardngr.com/tag/npfl/feed/", "Sports", 25),
        RssSource("Daily Post NPFL", "https://dailypost.ng/tag/npfl/feed/", "Sports", 25),
        RssSource("Daily Post Transfers", "https://dailypost.ng/tag/transfer/feed/", "Sports", 25, "Nigeria"),
        RssSource("Premium Times Sports", "https://www.premiumtimesng.com/category/sports/feed", "Sports", 25, "Nigeria"),

        // Google News RSS — Abia State (local depth, clean text-only cards when no image attached)
        RssSource("Google News • Abia", "https://news.google.com/rss/search?q=Abia+State+OR+Umuahia+OR+Aba+Nigeria&hl=en-NG&gl=NG&ceid=NG:en", "Abia State", 60, "Abia State", true),
        RssSource("Google News • Abia Sports", "https://news.google.com/rss/search?q=Enyimba+OR+%22Abia+Warriors%22+NPFL&hl=en-NG&gl=NG&ceid=NG:en", "Sports", 35, "Abia State", true),
        RssSource("Google News • Abia Politics", "https://news.google.com/rss/search?q=Abia+State+politics+OR+%22Alex+Otti%22+OR+Umuahia&hl=en-NG&gl=NG&ceid=NG:en", "Politics", 35, "Abia State", true),

        // Google News RSS — Nigeria multi-category
        RssSource("Google News • NG Politics", "https://news.google.com/rss/search?q=Nigeria+politics+government+assembly&hl=en-NG&gl=NG&ceid=NG:en", "Politics", 45, "Nigeria", true),
        RssSource("Google News • NG Economy", "https://news.google.com/rss/search?q=Nigeria+economy+CBN+inflation+naira&hl=en-NG&gl=NG&ceid=NG:en", "Economy", 45, "Nigeria", true),
        RssSource("Google News • NG Business", "https://news.google.com/rss/search?q=Nigeria+business+market+investment&hl=en-NG&gl=NG&ceid=NG:en", "Business", 40, "Nigeria", true),
        RssSource("Google News • NG Entertainment", "https://news.google.com/rss/search?q=Nigeria+Afrobeats+Nollywood+music+entertainment&hl=en-NG&gl=NG&ceid=NG:en", "Entertainment", 45, "Nigeria", true),
        RssSource("Google News • NG Sports", "https://news.google.com/rss/search?q=NPFL+OR+%22Super+Eagles%22+Nigeria+football&hl=en-NG&gl=NG&ceid=NG:en", "Sports", 45, "Nigeria", true),
        RssSource("Google News • NG Lifestyle", "https://news.google.com/rss/search?q=Nigeria+lifestyle+fashion+health+travel&hl=en-NG&gl=NG&ceid=NG:en", "Lifestyle", 35, "Nigeria", true),

        // Google News RSS — International multi-category
        RssSource("Google News • World Politics", "https://news.google.com/rss/search?q=world+politics+diplomacy+election&hl=en-US&gl=US&ceid=US:en", "Politics", 40, "International", true),
        RssSource("Google News • Global Economy", "https://news.google.com/rss/search?q=global+economy+markets+central+bank&hl=en-US&gl=US&ceid=US:en", "Economy", 40, "International", true),
        RssSource("Google News • World Sports", "https://news.google.com/rss/search?q=Champions+League+OR+Premier+League+OR+NBA+latest&hl=en-US&gl=US&ceid=US:en", "Sports", 45, "International", true),
        RssSource("Google News • Premier League", "https://news.google.com/rss/search?q=%22Premier+League%22+news+OR+site:premierleague.com&hl=en-GB&gl=GB&ceid=GB:en", "Sports", 40, "International", true),
        RssSource("Google News • YouTube News", "https://news.google.com/rss/search?q=CNN+OR+BBC+OR+Arise+OR+%22Al+Jazeera%22+OR+%22Sky+Sports%22+YouTube+news&hl=en-NG&gl=NG&ceid=NG:en", "Current Affairs", 30, "International", true),
        RssSource("Google News • Global Lifestyle", "https://news.google.com/rss/search?q=lifestyle+wellness+culture+travel+trends&hl=en-US&gl=US&ceid=US:en", "Lifestyle", 30, "International", true)
    )

    private fun realImageEditorialArchive(): List<NewsroomArticle> {
        return BrandCatalog.editorialNewsUpdates
            .filter { isSafeHttpUrl(it.imageUrl) }
            .map { art ->
                art.copy(
                    imageSource = art.imageSource.ifBlank { art.sourceName.ifBlank { "Press Source" } },
                    imageCredit = art.imageCredit.ifBlank {
                        when {
                            art.imageUrl?.contains("wikimedia", true) == true -> "Photo: Wikimedia Commons"
                            art.sourceName.isNotBlank() -> "Photo: ${art.sourceName}"
                            else -> "Photo: Press Source"
                        }
                    },
                    authorName = art.authorName.ifBlank { art.sourceName.ifBlank { "Viki’s Newsroom" } },
                    authorRole = art.authorRole.ifBlank { "Reported News" },
                    kind = ArticleKind.REPORTED_NEWS,
                    regionScope = art.regionScope.ifBlank { inferRegionScope(art.title, art.category, art.sourceName) }
                )
            }
    }

    suspend fun loadCached(): CachedNewsResult = withContext(Dispatchers.IO) {
        val archive = realImageEditorialArchive()
        if (!cacheFile.exists()) {
            return@withContext CachedNewsResult(archive, 0L, archive.size)
        }
        try {
            val root = JSONObject(cacheFile.readText())
            val updatedAt = root.optLong("lastUpdatedMs", 0L)
            val arr = root.optJSONArray("articles") ?: JSONArray()
            val list = ArrayList<NewsroomArticle>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                if (obj.optBoolean("isDemoSlot", false)) continue
                val title = obj.optString("title").trim()
                val sourceUrl = obj.optString("sourceUrl").trim()
                val imgUrl = obj.optString("imageUrl").trim().takeIf { isValidNewsPhotoUrl(it) }
                val sourceName = obj.optString("sourceName")
                val category = obj.optString("category", "Current Affairs")
                if (title.isEmpty() || !isSafeHttpUrl(sourceUrl)) continue
                val epochMs = obj.optLong("publishedEpochMs", 0L)
                val kind = runCatching {
                    ArticleKind.valueOf(obj.optString("kind", ArticleKind.REPORTED_NEWS.name))
                }.getOrDefault(ArticleKind.REPORTED_NEWS)
                if (kind == ArticleKind.DEMO_SLOT) continue
                val savedRegion = obj.optString("regionScope").trim()
                    .ifBlank { inferRegionScope(title, category, sourceName) }
                list.add(
                    NewsroomArticle(
                        id = obj.optString("id").ifBlank { stableId(sourceUrl, title) },
                        title = title,
                        summary = obj.optString("summary"),
                        fullBody = obj.optString("fullBody"),
                        category = category,
                        sourceName = sourceName,
                        sourceUrl = sourceUrl,
                        imageResId = null,
                        imageUrl = imgUrl,
                        imageIsLogo = obj.optBoolean("imageIsLogo", false),
                        imageSource = obj.optString("imageSource", sourceName),
                        imageCredit = if (imgUrl != null) obj.optString("imageCredit", "Photo: ${sourceName.ifBlank { "Publisher" }}") else "",
                        authorName = obj.optString("authorName", sourceName.ifBlank { "Staff Reporter" }),
                        authorRole = obj.optString("authorRole", kind.label),
                        publishedLabel = formatRelativeDate(epochMs),
                        publishedEpochMs = epochMs,
                        readTime = obj.optString("readTime", "3 min read"),
                        isLiveFetched = obj.optBoolean("isLiveFetched", true),
                        kind = kind,
                        isDemoSlot = false,
                        regionScope = savedRegion
                    )
                )
            }
            val merged = mergeDeduplicateAndSort(list, archive)
            CachedNewsResult(merged, updatedAt, merged.size)
        } catch (_: Exception) {
            CachedNewsResult(archive, 0L, archive.size)
        }
    }

    suspend fun syncLatestNews(): CachedNewsResult = withContext(Dispatchers.IO) {
        val archive = realImageEditorialArchive()
        val fetched = coroutineScope {
            val rssJobs = rssSources.map { src -> async { fetchRssSource(src) } }
            val espnSoccer = async { fetchEspnJsonNews("https://site.api.espn.com/apis/site/v2/sports/soccer/all/news?limit=35", "ESPN Football", "Sports") }
            val espnEpl = async { fetchEspnJsonNews("https://site.api.espn.com/apis/site/v2/sports/soccer/eng.1/news?limit=25", "ESPN Premier League", "Sports") }
            val espnNba = async { fetchEspnJsonNews("https://site.api.espn.com/apis/site/v2/sports/basketball/nba/news?limit=30", "ESPN NBA", "Sports") }
            val siteJob = async { fetchOptionalPublicJson() }
            val newsApiJob = async { fetchOptionalNewsApi() }

            val combined = mutableListOf<NewsroomArticle>()
            rssJobs.awaitAll().forEach { combined.addAll(it) }
            combined.addAll(espnSoccer.await())
            combined.addAll(espnEpl.await())
            combined.addAll(espnNba.await())
            combined.addAll(siteJob.await())
            combined.addAll(newsApiJob.await())
            combined
        }

        val nowMs = System.currentTimeMillis()
        if (fetched.isNotEmpty()) {
            val mergedReal = mergeDeduplicateAndSort(fetched, archive)
            saveCache(mergedReal, nowMs)
            CachedNewsResult(mergedReal, nowMs, mergedReal.size)
        } else {
            val existing = loadCached()
            if (existing.lastUpdatedMs > 0L) existing else CachedNewsResult(archive, 0L, archive.size)
        }
    }

    private fun fetchEspnJsonNews(url: String, sourceName: String, category: String): List<NewsroomArticle> {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val arr = JSONObject(resp.body?.string().orEmpty()).optJSONArray("articles") ?: return emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val title = o.optString("headline").trim()
                        val desc = stripHtml(o.optString("description")).trim()
                        val imgUrl = o.optJSONArray("images")?.optJSONObject(0)?.optString("url")
                            ?.takeIf { isValidNewsPhotoUrl(it) } ?: continue
                        val link = o.optJSONObject("links")?.optJSONObject("web")?.optString("href")
                            ?.takeIf { isSafeHttpUrl(it) } ?: BrandCatalog.PUBLIC_SITE_URL
                        val pubMs = parseDateToEpoch(o.optString("published"))
                        if (title.isBlank()) continue
                        add(
                            NewsroomArticle(
                                id = "espn_news_${o.optString("id", stableId(link, title))}",
                                title = title,
                                summary = desc.ifBlank { "Latest update from $sourceName." },
                                fullBody = buildString {
                                    if (desc.isNotBlank()) append(desc).append("\n\n")
                                    append("Read the complete report via $sourceName.\n\nCredit: $sourceName")
                                },
                                category = category,
                                sourceName = sourceName,
                                sourceUrl = link,
                                imageResId = null,
                                imageUrl = imgUrl,
                                imageSource = sourceName,
                                imageCredit = "Photo: $sourceName",
                                authorName = o.optString("byline").ifBlank { sourceName },
                                authorRole = "Reported News",
                                publishedLabel = formatRelativeDate(pubMs),
                                publishedEpochMs = pubMs,
                                readTime = "3 min read",
                                isLiveFetched = true,
                                kind = ArticleKind.REPORTED_NEWS,
                                regionScope = "International"
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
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
                if (!resp.isSuccessful || !ct.contains("json", true) || body.isBlank()) return emptyList()
                val arr = if (body.trimStart().startsWith("[")) JSONArray(body)
                else JSONObject(body).optJSONArray("articles") ?: JSONArray()
                buildList {
                    for (i in 0 until arr.length().coerceAtMost(50)) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val title = obj.optString("title").trim()
                        val url = obj.optString("url", BrandCatalog.PUBLIC_SITE_URL).trim()
                        val imgUrl = obj.optString("imageUrl").takeIf { isValidNewsPhotoUrl(it) } ?: continue
                        if (title.isEmpty() || !isSafeHttpUrl(url)) continue
                        val category = obj.optString("category", "Abia State").trim().ifEmpty { "Abia State" }
                        val summary = stripHtml(obj.optString("summary", obj.optString("excerpt", "")))
                        val pubMs = parseDateToEpoch(obj.optString("publishedAt", obj.optString("pubDate", "")))
                        val isEditorial = obj.optBoolean("isEditorial", false)
                        add(
                            NewsroomArticle(
                                id = obj.optString("id").ifBlank { stableId(url, title) },
                                title = title,
                                summary = summary,
                                fullBody = "$summary\n\nCredit: Viki’s Media House".trim(),
                                category = category,
                                sourceName = "Viki’s Media House",
                                sourceUrl = url,
                                imageResId = null,
                                imageUrl = imgUrl,
                                imageSource = "Viki’s Media House",
                                imageCredit = "Photo: Viki’s Media House",
                                authorName = obj.optString("author", "Viki’s Newsroom"),
                                authorRole = if (isEditorial) "Editorial" else "Reported News",
                                publishedLabel = formatRelativeDate(pubMs),
                                publishedEpochMs = pubMs,
                                readTime = "3 min read",
                                isLiveFetched = true,
                                kind = if (isEditorial) ArticleKind.EDITORIAL else ArticleKind.REPORTED_NEWS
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
                .appendQueryParameter("pageSize", "40")
                .appendQueryParameter("apiKey", key)
                .build()
                .toString()
            val req = Request.Builder().url(apiUrl).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val arr = JSONObject(resp.body?.string().orEmpty()).optJSONArray("articles") ?: return emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val title = obj.optString("title").trim()
                        val url = obj.optString("url").trim()
                        val imgUrl = obj.optString("urlToImage").takeIf { isValidNewsPhotoUrl(it) } ?: continue
                        if (title.isEmpty() || title == "[Removed]" || !isSafeHttpUrl(url)) continue
                        val srcName = obj.optJSONObject("source")?.optString("name")?.takeIf { it.isNotBlank() } ?: "NewsAPI"
                        val author = obj.optString("author").takeIf { it.isNotBlank() && it != "null" } ?: srcName
                        val desc = stripHtml(obj.optString("description", ""))
                        val pubMs = parseDateToEpoch(obj.optString("publishedAt", ""))
                        add(
                            NewsroomArticle(
                                id = stableId(url, title),
                                title = title,
                                summary = desc,
                                fullBody = buildString {
                                    if (desc.isNotBlank()) append(desc).append("\n\n")
                                    append("Read the complete report from $srcName below.\n\nCredit: $srcName")
                                },
                                category = "Current Affairs",
                                sourceName = srcName,
                                sourceUrl = url,
                                imageResId = null,
                                imageUrl = imgUrl,
                                imageSource = srcName,
                                imageCredit = "Photo: $srcName",
                                authorName = author,
                                authorRole = "Reported News",
                                publishedLabel = formatRelativeDate(pubMs),
                                publishedEpochMs = pubMs,
                                readTime = "3 min read",
                                isLiveFetched = true,
                                kind = ArticleKind.REPORTED_NEWS,
                                regionScope = inferRegionScope(title, "Current Affairs", srcName)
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
        var rawContent = ""
        var pubDate = ""
        var author = ""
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
                        title = ""; link = ""; guid = ""; desc = ""; rawContent = ""
                        pubDate = ""; author = ""; imageUrl = null; itemSourceName = source.name
                    } else if (inItem) {
                        when (currentTag) {
                            "media:thumbnail", "media:content", "enclosure" -> {
                                val candidate = parser.getAttributeValue(null, "url").orEmpty()
                                val typeAttr = parser.getAttributeValue(null, "type").orEmpty()
                                if (isValidNewsPhotoUrl(candidate) &&
                                    (currentTag != "enclosure" || typeAttr.isEmpty() || typeAttr.startsWith("image/"))
                                ) {
                                    // Prefer larger images over tiny thumbnails
                                    if (imageUrl == null || currentTag == "media:content") {
                                        imageUrl = candidate
                                    }
                                }
                            }
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href").orEmpty()
                                if (href.isNotBlank() && isSafeHttpUrl(href)) link = href
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inItem) {
                        val txt = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> title += txt
                            "link" -> if (link.isBlank()) link = txt.trim()
                            "guid", "id" -> if (guid.isBlank()) guid = txt.trim()
                            "description", "summary" -> if (desc.length < 2500) desc += txt
                            "content:encoded", "content" -> if (rawContent.length < 4000) rawContent += txt
                            "pubdate", "published", "updated" -> if (pubDate.isBlank()) pubDate = txt.trim()
                            "dc:creator", "author", "name" -> if (author.isBlank() && txt.isNotBlank()) author = txt.trim()
                            "source" -> if (txt.isNotBlank()) itemSourceName = txt.trim()
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.orEmpty().lowercase(Locale.US)
                    if ((tag == "item" || tag == "entry") && inItem) {
                        val cleanTitle = stripHtml(title).replace(Regex("\\s+-\\s+${Regex.escape(itemSourceName)}$"), "").trim()
                        val cleanLink = link.trim().ifBlank { guid.trim() }
                        val candidateImg = imageUrl
                            ?: extractFirstImageUrl(desc)
                            ?: extractFirstImageUrl(rawContent)
                        val verifiedImg = candidateImg?.takeIf { isValidNewsPhotoUrl(it) }

                        // Direct-image feeds require a real photo; Google News RSS allows clean text-only cards
                        if (cleanTitle.isNotBlank() && isSafeHttpUrl(cleanLink) && (verifiedImg != null || source.allowTextOnly)) {
                            val plainDesc = stripHtml(desc.ifBlank { rawContent })
                                .replace(Regex("\\s+"), " ")
                                .take(520)
                                .trim()
                            val epochMs = parseDateToEpoch(pubDate)
                            val displaySource = itemSourceName.ifBlank { source.name }
                            val cleanAuthor = stripHtml(author).take(80).ifBlank { displaySource }
                            val lowerTitle = cleanTitle.lowercase(Locale.US)
                            val detectedKind = when {
                                lowerTitle.startsWith("opinion:") || lowerTitle.startsWith("comment:") -> ArticleKind.OPINION
                                lowerTitle.startsWith("editorial:") -> ArticleKind.EDITORIAL
                                else -> ArticleKind.REPORTED_NEWS
                            }
                            val resolvedRegion = source.defaultRegion.ifBlank {
                                inferRegionScope(cleanTitle, source.category, displaySource)
                            }
                            val body = buildString {
                                if (plainDesc.isNotBlank() && !plainDesc.equals(cleanTitle, true)) {
                                    append(plainDesc).append("\n\n")
                                }
                                append("Reported by ").append(displaySource).append(".\n\n")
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
                                    imageResId = null,
                                    imageUrl = verifiedImg?.let { upgradeBbcOrThumbUrl(it) },
                                    imageSource = if (verifiedImg != null) displaySource else "",
                                    imageCredit = if (verifiedImg != null) "Photo: $displaySource" else "",
                                    authorName = cleanAuthor,
                                    authorRole = detectedKind.label,
                                    publishedLabel = formatRelativeDate(epochMs),
                                    publishedEpochMs = epochMs,
                                    readTime = "3 min read",
                                    isLiveFetched = true,
                                    kind = detectedKind,
                                    regionScope = resolvedRegion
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
                        put("imageSource", art.imageSource)
                        put("imageCredit", art.imageCredit)
                        put("authorName", art.authorName)
                        put("authorRole", art.authorRole)
                        put("publishedLabel", art.publishedLabel)
                        put("publishedEpochMs", art.publishedEpochMs)
                        put("readTime", art.readTime)
                        put("isLiveFetched", art.isLiveFetched)
                        put("kind", art.kind.name)
                        put("isDemoSlot", false)
                        put("regionScope", art.regionScope.ifBlank { inferRegionScope(art.title, art.category, art.sourceName) })
                    }
                )
            }
            cacheFile.writeText(
                JSONObject().apply {
                    put("lastUpdatedMs", timestampMs)
                    put("articles", arr)
                }.toString()
            )
        } catch (_: Exception) {
        }
    }

    companion object {
        private const val CACHE_FILENAME = "news_cache_v4_multi_tier.json"
        private const val MAX_CACHED_ARTICLES = 1000
        private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        fun inferRegionScope(title: String, category: String, sourceName: String): String {
            val hay = "$title $category $sourceName".lowercase(Locale.US)
            return when {
                hay.contains("abia") || hay.contains("umuahia") || hay.contains("aba ") ||
                    hay.contains("enyimba") || hay.contains("alex otti") || hay.contains("ikpeazu") ||
                    hay.contains("ohafia") || hay.contains("arochukwu") || hay.contains("ukwa") -> "Abia State"
                hay.contains("nigeria") || hay.contains("lagos") || hay.contains("abuja") ||
                    hay.contains("punch") || hay.contains("vanguard") || hay.contains("daily post") ||
                    hay.contains("channels tv") || hay.contains("premium times") || hay.contains("bellanaija") ||
                    hay.contains("techcabal") || hay.contains("npfl") || hay.contains("super eagles") ||
                    hay.contains("nollywood") || hay.contains("afrobeats") || hay.contains("naira") ||
                    hay.contains("cbn") -> "Nigeria"
                else -> "International"
            }
        }

        fun mergeDeduplicateAndSort(
            primary: List<NewsroomArticle>,
            fallbackArchive: List<NewsroomArticle>
        ): List<NewsroomArticle> {
            val seenIds = HashSet<String>()
            val seenUrls = HashSet<String>()
            val seenTitles = HashSet<String>()
            val seenImages = HashSet<String>()
            val out = ArrayList<NewsroomArticle>(primary.size + fallbackArchive.size)

            fun tryAdd(article: NewsroomArticle) {
                if (article.isDemoSlot || article.kind == ArticleKind.DEMO_SLOT) return
                val realImg = article.imageUrl?.takeIf { isValidNewsPhotoUrl(it) }
                val normUrl = article.sourceUrl.trim().lowercase(Locale.US).substringBefore("?")
                val normTitle = article.title.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), " ")

                if (seenIds.contains(article.id)) return
                if (normUrl.isNotBlank() && article.isLiveFetched && seenUrls.contains(normUrl)) return
                if (normTitle.length > 18 && seenTitles.contains(normTitle)) return
                if (realImg != null) {
                    val normImg = realImg.lowercase(Locale.US).substringBefore("?")
                    if (!seenImages.add(normImg)) return
                }

                seenIds.add(article.id)
                if (normUrl.isNotBlank() && article.isLiveFetched) seenUrls.add(normUrl)
                if (normTitle.length > 18) seenTitles.add(normTitle)

                val region = article.regionScope.ifBlank {
                    inferRegionScope(article.title, article.category, article.sourceName)
                }

                out.add(
                    article.copy(
                        imageUrl = realImg,
                        imageResId = null,
                        imageCredit = if (realImg != null) {
                            article.imageCredit.ifBlank { "Photo: ${article.sourceName.ifBlank { "Publisher" }}" }
                        } else "",
                        regionScope = region
                    )
                )
            }

            primary.forEach(::tryAdd)
            fallbackArchive.forEach(::tryAdd)

            return out.sortedWith(
                compareByDescending<NewsroomArticle> { it.publishedEpochMs }
                    .thenByDescending { it.imageUrl != null }
                    .thenByDescending { it.isLiveFetched }
            ).take(MAX_CACHED_ARTICLES)
        }

        fun isValidNewsPhotoUrl(url: String?): Boolean {
            if (!isSafeHttpUrl(url)) return false
            val lower = url!!.trim().lowercase(Locale.US)
            return !lower.contains("1x1") &&
                !lower.contains("pixel") &&
                !lower.contains("avatar") &&
                !lower.contains("favicon") &&
                !lower.contains("sprite") &&
                !lower.contains("emoji") &&
                !lower.endsWith(".svg") &&
                !lower.contains("default-share") &&
                !lower.contains("placeholder")
        }

        private fun upgradeBbcOrThumbUrl(url: String): String {
            return if (url.contains("ichef.bbci.co.uk", true)) {
                url.replace(Regex("/standard/\\d+/"), "/standard/640/")
                    .replace(Regex("/ace/standard/\\d+/"), "/ace/standard/640/")
            } else url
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
            return match?.groupValues?.getOrNull(1)?.takeIf { isValidNewsPhotoUrl(it) }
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
                    if (pattern.endsWith("'Z'")) sdf.timeZone = TimeZone.getTimeZone("UTC")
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
            return SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(epochMs))
        }

        fun formatFullDateTime(epochMs: Long): String {
            if (epochMs <= 0L) return "Date & time unavailable"
            return SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(epochMs))
        }

        fun smartDrawableForStory(
            category: String,
            title: String,
            sourceName: String = "",
            salt: Int = 0
        ): Int {
            // Kept solely for legacy callers outside Newsroom (e.g. non-news channels).
            return when (EditorialArticlesCatalog.mapToBeatCategory(category)) {
                "Sports" -> R.drawable.img_sports_arena
                "Entertainment" -> R.drawable.img_afrobeats_stage
                "Technology" -> R.drawable.img_tech_office
                "Business" -> R.drawable.img_aba_commerce
                else -> R.drawable.img_abia_newsroom
            }
        }

        fun fallbackDrawableForCategory(category: String): Int = smartDrawableForStory(category, "", "", 0)
    }
}
