package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * A rewritten Viki's Media House editorial story that preserves full attribution
 * to the original writer/author, outlet, original headline, exact publication date, and time.
 */
data class EditorialRewriteItem(
    val id: String,
    val originalArticleId: String,
    val originalTitle: String,
    val originalAuthor: String,
    val originalSource: String,
    val originalSourceUrl: String,
    val originalPublishedEpochMs: Long,
    val originalPublishedDateTime: String,
    val rewrittenTitle: String,
    val rewrittenSummary: String,
    val rewrittenBody: String,
    val category: String,
    val regionScope: String,
    val deskByline: String = "Viki’s Editorial Desk",
    val imageUrl: String? = null,
    val imageCredit: String = "",
    val rewrittenAtMs: Long = System.currentTimeMillis()
) {
    fun toNewsroomArticle(): NewsroomArticle {
        val attributionFooter = buildString {
            append("\n\n—\n")
            append("Original Reference\n")
            append("Headline: ").append(originalTitle).append("\n")
            append("Writer / Author: ").append(originalAuthor.ifBlank { originalSource }).append("\n")
            append("Source: ").append(originalSource).append("\n")
            append("Published: ").append(originalPublishedDateTime)
        }
        return NewsroomArticle(
            id = id,
            title = rewrittenTitle,
            summary = rewrittenSummary,
            fullBody = rewrittenBody.trim() + attributionFooter,
            category = category,
            sourceName = "$deskByline • Ref: $originalSource",
            sourceUrl = originalSourceUrl,
            imageResId = null,
            imageUrl = imageUrl,
            imageSource = originalSource,
            imageCredit = if (!imageUrl.isNullOrBlank()) {
                imageCredit.ifBlank { "Photo: $originalSource" }
            } else "",
            authorName = "$deskByline (Original: ${originalAuthor.ifBlank { originalSource }})",
            authorRole = "Viki’s Desk Editorial",
            publishedLabel = LiveNewsRepository.formatFullDateTime(originalPublishedEpochMs),
            publishedEpochMs = originalPublishedEpochMs.takeIf { it > 0L } ?: rewrittenAtMs,
            readTime = "Editorial",
            isLiveFetched = false,
            kind = ArticleKind.EDITORIAL,
            isDemoSlot = false,
            regionScope = regionScope
        )
    }
}

/**
 * Local persistent store for Viki's Media House editorial news selection & rewriting desk.
 * Zero external API keys or redirects required.
 */
class EditorialDeskRepository(context: Context) {
    private val file = File(context.applicationContext.filesDir, "vikis_editorial_rewrites.json")
    private val _rewrites = MutableStateFlow<List<EditorialRewriteItem>>(emptyList())
    val rewrites: StateFlow<List<EditorialRewriteItem>> = _rewrites.asStateFlow()

    suspend fun load(): List<EditorialRewriteItem> = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext emptyList()
        val parsed = runCatching {
            val arr = JSONArray(file.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val origTitle = o.optString("originalTitle").trim()
                    val newTitle = o.optString("rewrittenTitle").trim()
                    if (origTitle.isBlank() || newTitle.isBlank()) continue
                    add(
                        EditorialRewriteItem(
                            id = o.optString("id"),
                            originalArticleId = o.optString("originalArticleId"),
                            originalTitle = origTitle,
                            originalAuthor = o.optString("originalAuthor"),
                            originalSource = o.optString("originalSource"),
                            originalSourceUrl = o.optString("originalSourceUrl"),
                            originalPublishedEpochMs = o.optLong("originalPublishedEpochMs", 0L),
                            originalPublishedDateTime = o.optString("originalPublishedDateTime"),
                            rewrittenTitle = newTitle,
                            rewrittenSummary = o.optString("rewrittenSummary"),
                            rewrittenBody = o.optString("rewrittenBody"),
                            category = o.optString("category", "Current Affairs"),
                            regionScope = o.optString("regionScope", "Nigeria"),
                            deskByline = o.optString("deskByline", "Viki’s Editorial Desk"),
                            imageUrl = o.optString("imageUrl").takeIf { LiveNewsRepository.isValidNewsPhotoUrl(it) },
                            imageCredit = o.optString("imageCredit"),
                            rewrittenAtMs = o.optLong("rewrittenAtMs", System.currentTimeMillis())
                        )
                    )
                }
            }.sortedByDescending { it.rewrittenAtMs }
        }.getOrDefault(emptyList())
        _rewrites.value = parsed
        parsed
    }

    suspend fun publishRewrite(item: EditorialRewriteItem): Result<EditorialRewriteItem> = withContext(Dispatchers.IO) {
        runCatching {
            val saved = item.copy(
                id = item.id.ifBlank { "vikis_ed_${UUID.randomUUID().toString().take(8)}" },
                rewrittenAtMs = System.currentTimeMillis()
            )
            _rewrites.update { current ->
                (listOf(saved) + current.filterNot { it.id == saved.id || it.originalArticleId == saved.originalArticleId })
                    .sortedByDescending { it.rewrittenAtMs }
            }
            persist()
            saved
        }
    }

    suspend fun deleteRewrite(id: String) = withContext(Dispatchers.IO) {
        _rewrites.update { current -> current.filterNot { it.id == id } }
        persist()
    }

    private fun persist() {
        runCatching {
            val arr = JSONArray()
            _rewrites.value.forEach { r ->
                arr.put(
                    JSONObject().apply {
                        put("id", r.id)
                        put("originalArticleId", r.originalArticleId)
                        put("originalTitle", r.originalTitle)
                        put("originalAuthor", r.originalAuthor)
                        put("originalSource", r.originalSource)
                        put("originalSourceUrl", r.originalSourceUrl)
                        put("originalPublishedEpochMs", r.originalPublishedEpochMs)
                        put("originalPublishedDateTime", r.originalPublishedDateTime)
                        put("rewrittenTitle", r.rewrittenTitle)
                        put("rewrittenSummary", r.rewrittenSummary)
                        put("rewrittenBody", r.rewrittenBody)
                        put("category", r.category)
                        put("regionScope", r.regionScope)
                        put("deskByline", r.deskByline)
                        put("imageUrl", r.imageUrl ?: "")
                        put("imageCredit", r.imageCredit)
                        put("rewrittenAtMs", r.rewrittenAtMs)
                    }
                )
            }
            file.writeText(arr.toString())
        }
    }

    companion object {
        /**
         * Builds a clean Viki's Media House editorial draft from any selected story
         * while strictly keeping the original writer, outlet, headline, date, and time intact.
         */
        fun generateRewriteDraft(article: NewsroomArticle): Triple<String, String, String> {
            val exactDateTime = LiveNewsRepository.formatFullDateTime(article.publishedEpochMs)
            val sourceName = article.sourceName.ifBlank { "Verified News Desk" }
            val authorName = article.authorName.ifBlank { sourceName }
            val cleanBaseTitle = article.title
                .replace(Regex("\\s*[|\\-]\\s*(Punch|BBC|CNN|Al Jazeera|Sky Sports|Arise|Vanguard|Daily Post|ESPN).*$", RegexOption.IGNORE_CASE), "")
                .trim()
            val draftHeadline = when {
                cleanBaseTitle.startsWith("Viki’s Brief:", ignoreCase = true) -> cleanBaseTitle
                else -> "Viki’s Brief: $cleanBaseTitle"
            }
            val leadFact = article.summary.ifBlank { article.title }.trim()
            val draftSummary = "Curated for Viki’s Media House from $sourceName ($exactDateTime): $leadFact"
            val draftBody = buildString {
                append("Viki’s Media House Editorial Desk presents this verified ").append(article.category.lowercase()).append(" update first reported on ").append(exactDateTime).append(".\n\n")
                append(leadFact).append("\n\n")
                append("Why It Matters: Readers following ").append(article.regionScope.ifBlank { "our coverage" }).append(" can track verified developments directly inside Viki’s Media House without leaving the app.\n\n")
                append("Attribution: Written originally by ").append(authorName).append(" for ").append(sourceName).append(".")
            }
            return Triple(draftHeadline, draftSummary, draftBody)
        }
    }
}
