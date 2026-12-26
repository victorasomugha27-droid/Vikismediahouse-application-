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
    val maxItems: Int = 18
)

data class CachedNewsResult(
    val articles: List<NewsroomArticle>,
    val lastUpdatedMs: Long,
    val realStoryCount: Int = 0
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
        // Abia State (Local & Recent — 50+ target)
        RssSource(
            name = "Google News Abia (7d)",
            url = "https://news.google.com/rss/search?q=Abia+State+when:7d&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Abia State",
            fallbackResId = R.drawable.img_abia_newsroom,
            maxItems = 60
        ),
        RssSource(
            name = "Google News Aba & Umuahia",
            url = "https://news.google.com/rss/search?q=Aba+OR+Umuahia+OR+Abia+government+infrastructure&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Abia State",
            fallbackResId = R.drawable.img_aba_commerce,
            maxItems = 50
        ),
        // Current Affairs (Nigeria Today, Africa & World — 50+ target)
        RssSource(
            name = "Google News Nigeria Today",
            url = "https://news.google.com/rss/search?q=Nigeria+news+when:1d&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Current Affairs",
            fallbackResId = R.drawable.img_lagos_skyline,
            maxItems = 60
        ),
        RssSource(
            name = "Channels TV",
            url = "https://www.channelstv.com/feed/",
            category = "Current Affairs",
            fallbackResId = R.drawable.img_lagos_skyline,
            maxItems = 45
        ),
        RssSource(
            name = "Premium Times",
            url = "https://www.premiumtimesng.com/feed",
            category = "Current Affairs",
            fallbackResId = R.drawable.img_news_desk,
            maxItems = 45
        ),
        RssSource(
            name = "Punch News",
            url = "https://punchng.com/feed/",
            category = "Current Affairs",
            fallbackResId = R.drawable.img_lagos_skyline,
            maxItems = 45
        ),
        RssSource(
            name = "Vanguard News",
            url = "https://www.vanguardngr.com/feed/",
            category = "Current Affairs",
            fallbackResId = R.drawable.img_news_desk,
            maxItems = 45
        ),
        RssSource(
            name = "BBC Africa",
            url = "https://feeds.bbci.co.uk/news/world/africa/rss.xml",
            category = "Current Affairs",
            fallbackResId = R.drawable.img_world_summit,
            maxItems = 45
        ),
        RssSource(
            name = "BBC World",
            url = "https://feeds.bbci.co.uk/news/world/rss.xml",
            category = "Current Affairs",
            fallbackResId = R.drawable.img_world_summit,
            maxItems = 45
        ),
        // Business (50+ target)
        RssSource(
            name = "Google News Business Today",
            url = "https://news.google.com/rss/search?q=business+economy+finance+when:2d&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Business",
            fallbackResId = R.drawable.img_aba_commerce,
            maxItems = 60
        ),
        RssSource(
            name = "BBC Business",
            url = "https://feeds.bbci.co.uk/news/business/rss.xml",
            category = "Business",
            fallbackResId = R.drawable.img_aba_commerce,
            maxItems = 45
        ),
        RssSource(
            name = "Google News Nigeria Business",
            url = "https://news.google.com/rss/search?q=Nigeria+economy+CBN+naira+markets+OR+banking&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Business",
            fallbackResId = R.drawable.img_lagos_skyline,
            maxItems = 50
        ),
        // Technology (50+ target)
        RssSource(
            name = "Google News Tech Today",
            url = "https://news.google.com/rss/search?q=technology+AI+apps+gadgets+when:2d&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Technology",
            fallbackResId = R.drawable.img_tech_office,
            maxItems = 60
        ),
        RssSource(
            name = "BBC Technology",
            url = "https://feeds.bbci.co.uk/news/technology/rss.xml",
            category = "Technology",
            fallbackResId = R.drawable.img_tech_office,
            maxItems = 45
        ),
        RssSource(
            name = "Google News Africa Tech",
            url = "https://news.google.com/rss/search?q=Nigeria+OR+Africa+technology+startups+AI+fintech&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Technology",
            fallbackResId = R.drawable.img_tech_office,
            maxItems = 45
        ),
        RssSource(
            name = "The Verge Tech",
            url = "https://www.theverge.com/rss/index.xml",
            category = "Technology",
            fallbackResId = R.drawable.img_tech_office,
            maxItems = 40
        ),
        // Entertainment (Music, Afrobeats, Nollywood & Films — 50+ target)
        RssSource(
            name = "Google News Music & Film",
            url = "https://news.google.com/rss/search?q=music+OR+movie+OR+film+OR+Afrobeats+when:3d&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Entertainment",
            fallbackResId = R.drawable.img_afrobeats_stage,
            maxItems = 60
        ),
        RssSource(
            name = "Google News Nollywood & Cinema",
            url = "https://news.google.com/rss/search?q=Nollywood+OR+celebrity+OR+cinema+OR+album&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Entertainment",
            fallbackResId = R.drawable.img_cinema_reel,
            maxItems = 55
        ),
        RssSource(
            name = "BBC Entertainment",
            url = "https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml",
            category = "Entertainment",
            fallbackResId = R.drawable.img_cinema_reel,
            maxItems = 45
        ),
        // Lifestyle (Health, Fashion, Travel, Food, Education — 50+ target)
        RssSource(
            name = "Google News Lifestyle Today",
            url = "https://news.google.com/rss/search?q=lifestyle+health+fashion+travel+food+when:3d&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Lifestyle",
            fallbackResId = R.drawable.img_market_textile,
            maxItems = 60
        ),
        RssSource(
            name = "BBC Health",
            url = "https://feeds.bbci.co.uk/news/health/rss.xml",
            category = "Lifestyle",
            fallbackResId = R.drawable.img_clinic_modern,
            maxItems = 45
        ),
        RssSource(
            name = "Google News Health & Education",
            url = "https://news.google.com/rss/search?q=education+OR+university+OR+health+OR+nutrition+Africa&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Lifestyle",
            fallbackResId = R.drawable.img_school_campus,
            maxItems = 50
        ),
        // Sports (Football, NBA & Global — 50+ target)
        RssSource(
            name = "Google News Sports Today",
            url = "https://news.google.com/rss/search?q=football+Premier+League+NBA+when:1d&hl=en-NG&gl=NG&ceid=NG:en",
            category = "Sports",
            fallbackResId = R.drawable.img_sports_arena,
            maxItems = 60
        ),
        RssSource(
            name = "BBC Sport Football",
            url = "https://feeds.bbci.co.uk/sport/football/rss.xml",
            category = "Sports",
            fallbackResId = R.drawable.img_sports_arena,
            maxItems = 45
        ),
        RssSource(
            name = "BBC Sport Basketball",
            url = "https://feeds.bbci.co.uk/sport/basketball/rss.xml",
            category = "Sports",
            fallbackResId = R.drawable.img_sports_arena,
            maxItems = 35
        ),
        RssSource(
            name = "ESPN NBA News",
            url = "https://www.espn.com/espn/rss/nba/news",
            category = "Sports",
            fallbackResId = R.drawable.img_sports_arena,
            maxItems = 35
        ),
        RssSource(
            name = "Sky Sports Football",
            url = "https://www.skysports.com/rss/12040",
            category = "Sports",
            fallbackResId = R.drawable.img_sports_arena,
            maxItems = 40
        )
    )

    private fun baseEditorialArchive(): List<NewsroomArticle> {
        val enrichedCurated = BrandCatalog.editorialNewsUpdates.map { art ->
            art.copy(
                imageSource = art.imageSource.ifBlank { art.sourceName.ifBlank { "Viki’s Media Archive" } },
                imageCredit = art.imageCredit.ifBlank {
                    when {
                        !art.imageUrl.isNullOrBlank() && art.imageUrl.contains("wikimedia", true) ->
                            "Photo: Wikimedia Commons (Editorial reference)"
                        art.sourceName.isNotBlank() -> "Photo: ${art.sourceName} / Desk Archive"
                        else -> "Photo: Viki’s Media House Archive"
                    }
                },
                authorName = art.authorName.ifBlank { "Viki’s News Desk" },
                authorRole = art.authorRole.ifBlank { "Reported News" },
                kind = if (art.isEditorialPreview) ArticleKind.REPORTED_NEWS else art.kind
            )
        }
        return EditorialArticlesCatalog.originalEditorials + enrichedCurated
    }

    suspend fun loadCached(): CachedNewsResult = withContext(Dispatchers.IO) {
        val archive = baseEditorialArchive()
        if (!cacheFile.exists()) {
            return@withContext CachedNewsResult(
                articles = archive,
                lastUpdatedMs = 0L,
                realStoryCount = archive.size
            )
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
                if (title.isEmpty() || !isSafeHttpUrl(sourceUrl)) continue
                val category = obj.optString("category", "Current Affairs")
                val epochMs = obj.optLong("publishedEpochMs", 0L)
                val sourceName = obj.optString("sourceName")
                val kind = runCatching {
                    ArticleKind.valueOf(obj.optString("kind", ArticleKind.REPORTED_NEWS.name))
                }.getOrDefault(ArticleKind.REPORTED_NEWS)
                if (kind == ArticleKind.DEMO_SLOT) continue
                list.add(
                    NewsroomArticle(
                        id = obj.optString("id").ifBlank { stableId(sourceUrl, title) },
                        title = title,
                        summary = obj.optString("summary"),
                        fullBody = obj.optString("fullBody"),
                        category = category,
                        sourceName = sourceName,
                        sourceUrl = sourceUrl,
                        imageResId = smartDrawableForStory(category, title, sourceName),
                        imageUrl = obj.optString("imageUrl").takeIf { isSafeHttpUrl(it) },
                        imageIsLogo = obj.optBoolean("imageIsLogo", false),
                        imageSource = obj.optString("imageSource", sourceName),
                        imageCredit = obj.optString("imageCredit", if (sourceName.isNotBlank()) "Photo: $sourceName" else "Photo: Viki’s Media Archive"),
                        authorName = obj.optString("authorName", sourceName.ifBlank { "Staff Reporter" }),
                        authorRole = obj.optString("authorRole", kind.label),
                        publishedLabel = obj.optString("publishedLabel"),
                        publishedEpochMs = epochMs,
                        readTime = obj.optString("readTime"),
                        isLiveFetched = obj.optBoolean("isLiveFetched", true),
                        kind = kind,
                        isDemoSlot = false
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
        val archive = baseEditorialArchive()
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
            val mergedReal = mergeDeduplicateAndSort(fetched, archive)
            saveCache(mergedReal, nowMs)
            CachedNewsResult(mergedReal, nowMs, mergedReal.size)
        } else {
            val existing = loadCached()
            if (existing.lastUpdatedMs > 0L) {
                existing
            } else {
                CachedNewsResult(archive, 0L, archive.size)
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
                    for (i in 0 until arr.length().coerceAtMost(40)) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val title = obj.optString("title").trim()
                        val url = obj.optString("url", BrandCatalog.PUBLIC_SITE_URL).trim()
                        if (title.isEmpty() || !isSafeHttpUrl(url)) continue
                        val category = obj.optString("category", "Abia State").trim().ifEmpty { "Abia State" }
                        val summary = stripHtml(obj.optString("summary", obj.optString("excerpt", "")))
                        val pubMs = parseDateToEpoch(obj.optString("publishedAt", obj.optString("pubDate", "")))
                        val imgUrl = obj.optString("imageUrl").takeIf { isSafeHttpUrl(it) }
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
                                imageResId = fallbackDrawableForCategory(category),
                                imageUrl = imgUrl,
                                imageSource = "Viki’s Media House",
                                imageCredit = if (imgUrl != null) "Photo: Viki’s Media House" else "Photo: Viki’s Media Archive",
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
                .appendQueryParameter("pageSize", "30")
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
                        val author = obj.optString("author").takeIf { it.isNotBlank() && it != "null" } ?: srcName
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
                                category = "Current Affairs",
                                sourceName = srcName,
                                sourceUrl = url,
                                imageResId = R.drawable.img_lagos_skyline,
                                imageUrl = imgUrl,
                                imageSource = srcName,
                                imageCredit = if (imgUrl != null) "Photo: $srcName" else "Illustrative Desk Image • Viki’s Media Archive",
                                authorName = author,
                                authorRole = "Reported News",
                                publishedLabel = formatRelativeDate(pubMs),
                                publishedEpochMs = pubMs,
                                readTime = "3 min read",
                                isLiveFetched = true,
                                kind = ArticleKind.REPORTED_NEWS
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
                        title = ""
                        link = ""
                        guid = ""
                        desc = ""
                        pubDate = ""
                        author = ""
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
                            "title" -> title += txt
                            "link" -> if (link.isBlank()) link = txt.trim()
                            "guid", "id" -> if (guid.isBlank()) guid = txt.trim()
                            "description", "summary", "content:encoded" -> if (desc.length < 1500) desc += txt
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
                        if (cleanTitle.isNotBlank() && isSafeHttpUrl(cleanLink)) {
                            if (imageUrl == null) {
                                imageUrl = extractFirstImageUrl(desc)
                            }
                            val cleanedImg = imageUrl?.takeUnless {
                                val lower = it.lowercase(Locale.US)
                                lower.contains("logo") || lower.contains("icon") || lower.contains("1x1")
                            }
                            val plainDesc = stripHtml(desc)
                                .replace(Regex("\\s+"), " ")
                                .take(420)
                                .trim()
                            val epochMs = parseDateToEpoch(pubDate)
                            val displaySource = itemSourceName.ifBlank { source.name }
                            val cleanAuthor = stripHtml(author).take(80).ifBlank { displaySource }
                            val imgCreditText = if (cleanedImg != null) {
                                "Photo: $displaySource"
                            } else {
                                "Illustrative Desk Image • Viki’s Media Archive"
                            }
                            val lowerTitle = cleanTitle.lowercase(Locale.US)
                            val detectedKind = when {
                                lowerTitle.startsWith("opinion:") || lowerTitle.startsWith("comment:") -> ArticleKind.OPINION
                                lowerTitle.startsWith("editorial:") -> ArticleKind.EDITORIAL
                                else -> ArticleKind.REPORTED_NEWS
                            }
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
                                    imageResId = smartDrawableForStory(source.category, cleanTitle, displaySource),
                                    imageUrl = cleanedImg,
                                    imageSource = if (cleanedImg != null) displaySource else "Viki’s Media Archive",
                                    imageCredit = imgCreditText,
                                    authorName = cleanAuthor,
                                    authorRole = detectedKind.label,
                                    publishedLabel = formatRelativeDate(epochMs),
                                    publishedEpochMs = epochMs,
                                    readTime = "3 min read",
                                    isLiveFetched = true,
                                    kind = detectedKind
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
                        put("isDemoSlot", art.isDemoSlot)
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
        private const val MAX_CACHED_ARTICLES = 800
        private const val USER_AGENT = "VikisMediaHouseApp/5.0 (https://vikis-media-house-2cf.pages.dev)"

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
                if (article.isDemoSlot) return
                val normUrl = article.sourceUrl.trim().lowercase(Locale.US).substringBefore("?")
                val normTitle = article.title.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), " ")
                if (seenIds.contains(article.id)) return
                if (normUrl.isNotBlank() && article.isLiveFetched && seenUrls.contains(normUrl)) return
                if (normTitle.length > 18 && seenTitles.contains(normTitle)) return
                seenIds.add(article.id)
                if (normUrl.isNotBlank() && article.isLiveFetched) seenUrls.add(normUrl)
                if (normTitle.length > 18) seenTitles.add(normTitle)

                val candidateImg = article.imageUrl?.takeIf { isSafeHttpUrl(it) }
                val normImg = candidateImg?.lowercase(Locale.US)?.substringBefore("?")
                val finalImgUrl = if (normImg != null && seenImages.add(normImg)) {
                    candidateImg
                } else {
                    null
                }
                val smartRes = smartDrawableForStory(article.category, article.title, article.sourceName, out.size)
                val finalCredit = if (finalImgUrl != null) {
                    article.imageCredit.ifBlank { "Photo: ${article.sourceName.ifBlank { "Press Source" }}" }
                } else {
                    "Related Desk Image • Viki’s Media Archive"
                }
                out.add(
                    article.copy(
                        imageUrl = finalImgUrl,
                        imageResId = smartRes,
                        imageCredit = finalCredit
                    )
                )
            }

            primary.forEach(::tryAdd)
            fallbackArchive.forEach(::tryAdd)

            return out.sortedWith(
                compareByDescending<NewsroomArticle> { it.kind == ArticleKind.EDITORIAL || it.kind == ArticleKind.OPINION }
                    .thenByDescending { it.publishedEpochMs }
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

        fun smartDrawableForStory(
            category: String,
            title: String,
            sourceName: String = "",
            salt: Int = 0
        ): Int {
            val text = "$title $sourceName".lowercase(Locale.US)
            return when {
                text.containsAny("court", "judge", "tribunal", "supreme", "senate", "law", "police", "efcc", "arrest", "verdict") ->
                    R.drawable.img_court_building
                text.containsAny("power", "grid", "solar", "electricity", "oil", "gas", "petrol", "fuel", "refinery", "energy") ->
                    R.drawable.img_energy_grid
                text.containsAny("health", "hospital", "clinic", "doctor", "disease", "vaccine", "medical", "cancer", "nhs") ->
                    R.drawable.img_clinic_modern
                text.containsAny("school", "university", "student", "education", "exam", "jamb", "waec", "campus", "teacher") ->
                    R.drawable.img_school_campus
                text.containsAny("road", "bridge", "highway", "construction", "contract", "housing", "infrastructure") ->
                    R.drawable.img_road_construction
                text.containsAny("airport", "flight", "airline", "rail", "train", "port", "shipping", "transit", "bus") ->
                    R.drawable.img_transit_hub
                text.containsAny("farm", "agric", "cassava", "rice", "harvest", "food", "grain", "cocoa", "maize") ->
                    R.drawable.img_farming_harvest
                text.containsAny("climate", "flood", "rain", "weather", "drought", "environment", "carbon") ->
                    R.drawable.img_climate_earth
                text.containsAny("concert", "tour", "festival", "crowd", "ticket", "arena show") ->
                    R.drawable.img_concert_crowd
                text.containsAny("afrobeats", "album", "song", "grammy", "wizkid", "burna", "davido", "music", "singer") ->
                    R.drawable.img_afrobeats_stage
                text.containsAny("award", "red carpet", "oscar", "gala", "fashion", "premiere") ->
                    R.drawable.img_red_carpet
                text.containsAny("movie", "film", "nollywood", "cinema", "netflix", "series", "actor", "director") ->
                    if (salt % 2 == 0) R.drawable.img_film_set else R.drawable.img_cinema_reel
                text.containsAny("football", "soccer", "premier league", "arsenal", "chelsea", "madrid", "barca", "goal", "nba", "transfer", "coach", "striker", "match", "league", "super eagles", "npfl", "afcon") ->
                    R.drawable.img_sports_arena
                text.containsAny("abia", "umuahia", "aba", "ariaria", "otti") ->
                    if (salt % 2 == 0) R.drawable.img_abia_newsroom else R.drawable.img_aba_commerce
                text.containsAny("lagos", "abuja", "cbn", "naira", "bank", "inflation", "tax") ->
                    R.drawable.img_lagos_skyline
                text.containsAny("summit", "un ", "treaty", "g20", "diplomat", "president", "election", "trump", "europe", "china", "russia", "ukraine", "middle east") ->
                    R.drawable.img_world_summit
                else -> {
                    val pool = when (EditorialArticlesCatalog.mapToBeatCategory(category)) {
                        "Business" -> listOf(R.drawable.img_aba_commerce, R.drawable.img_lagos_skyline, R.drawable.img_market_textile, R.drawable.img_energy_grid)
                        "Technology" -> listOf(R.drawable.img_tech_office, R.drawable.img_hero_studio, R.drawable.img_transit_hub)
                        "Entertainment" -> listOf(R.drawable.img_afrobeats_stage, R.drawable.img_cinema_reel, R.drawable.img_concert_crowd, R.drawable.img_film_set, R.drawable.img_red_carpet)
                        "Lifestyle" -> listOf(R.drawable.img_market_textile, R.drawable.img_clinic_modern, R.drawable.img_school_campus, R.drawable.img_farming_harvest)
                        "Sports" -> listOf(R.drawable.img_sports_arena)
                        else -> if (category.equals("Abia State", ignoreCase = true)) {
                            listOf(R.drawable.img_abia_newsroom, R.drawable.img_aba_commerce, R.drawable.img_road_construction)
                        } else {
                            listOf(R.drawable.img_news_desk, R.drawable.img_world_summit, R.drawable.img_lagos_skyline, R.drawable.img_court_building)
                        }
                    }
                    pool[kotlin.math.abs(salt) % pool.size]
                }
            }
        }

        private fun String.containsAny(vararg keywords: String): Boolean = keywords.any { this.contains(it) }

        fun fallbackDrawableForCategory(category: String): Int = smartDrawableForStory(category, "", "", 0)
    }
}
