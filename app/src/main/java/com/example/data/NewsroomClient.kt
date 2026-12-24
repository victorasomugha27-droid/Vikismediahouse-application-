package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class NewsroomClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()
) {
    /**
     * Checks the public newsroom website without modifying or interfering with it,
     * and probes for an optional structured JSON feed at `/api/news.json`.
     * Never fabricates breaking headlines if no structured API is published yet.
     */
    suspend fun fetchPublicNewsroom(): NewsroomFeedState = withContext(Dispatchers.IO) {
        val baseUrl = BrandCatalog.PUBLIC_SITE_URL
        try {
            val apiRequest = Request.Builder()
                .url("$baseUrl/api/news.json")
                .header("Accept", "application/json")
                .build()

            client.newCall(apiRequest).execute().use { response ->
                val contentType = response.header("Content-Type").orEmpty()
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful && contentType.contains("json", ignoreCase = true) && body.isNotBlank()) {
                    val parsed = parseNewsJson(body, baseUrl)
                    return@withContext NewsroomFeedState.Loaded(
                        siteReachable = true,
                        endpointNote = "Connected to live JSON newsroom feed.",
                        articles = parsed
                    )
                }
            }

            // Fallback: verify reachability of the public website itself (read-only HEAD/GET)
            val siteRequest = Request.Builder()
                .url(baseUrl)
                .get()
                .build()
            val reachable = client.newCall(siteRequest).execute().use { it.isSuccessful }
            NewsroomFeedState.Loaded(
                siteReachable = reachable,
                endpointNote = if (reachable) {
                    "Public website is online. No structured /api/news.json feed detected yet — open the newsroom directly below."
                } else {
                    "Public website did not return an OK response right now. Tap Retry or open in your browser."
                },
                articles = emptyList()
            )
        } catch (e: Exception) {
            NewsroomFeedState.Error(
                e.localizedMessage ?: "Unable to reach the Abia State Newsroom on this network."
            )
        }
    }

    private fun parseNewsJson(raw: String, fallbackUrl: String): List<NewsroomArticle> {
        val array = when {
            raw.trimStart().startsWith("[") -> JSONArray(raw)
            else -> JSONObject(raw).optJSONArray("articles") ?: JSONArray()
        }
        val items = mutableListOf<NewsroomArticle>()
        for (i in 0 until array.length().coerceAtMost(25)) {
            val obj = array.optJSONObject(i) ?: continue
            val title = obj.optString("title").trim()
            if (title.isEmpty()) continue
            val summary = obj.optString("summary", obj.optString("excerpt", "")).trim()
            val category = obj.optString("category", "Governance").trim().ifEmpty { "Governance" }
            val url = obj.optString("url", fallbackUrl).trim().ifEmpty { fallbackUrl }
            val id = obj.optString("id", "news_$i").trim().ifEmpty { "news_$i" }
            items.add(
                NewsroomArticle(
                    id = id,
                    title = title,
                    summary = summary,
                    category = category,
                    sourceUrl = url
                )
            )
        }
        return items
    }
}
