package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class ReadingHistoryEntry(
    val articleId: String,
    val title: String,
    val category: String,
    val sourceName: String,
    val readAtMs: Long
)

/**
 * Private on-device reading history (last 40 articles opened in the in-app reader).
 */
class ReadingHistoryStore(context: Context) {
    private val file = File(context.applicationContext.filesDir, "reading_history.json")
    private val _history = MutableStateFlow<List<ReadingHistoryEntry>>(emptyList())
    val history: StateFlow<List<ReadingHistoryEntry>> = _history.asStateFlow()

    suspend fun load() = withContext(Dispatchers.IO) {
        if (!file.exists()) {
            _history.value = emptyList()
            return@withContext
        }
        val parsed = runCatching {
            val arr = JSONArray(file.readText())
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("articleId")
                    val title = obj.optString("title")
                    if (id.isBlank() || title.isBlank()) continue
                    add(
                        ReadingHistoryEntry(
                            articleId = id,
                            title = title,
                            category = obj.optString("category", "News"),
                            sourceName = obj.optString("sourceName", ""),
                            readAtMs = obj.optLong("readAtMs", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
        _history.value = parsed.sortedByDescending { it.readAtMs }.take(MAX_ITEMS)
    }

    suspend fun recordRead(article: NewsroomArticle) = withContext(Dispatchers.IO) {
        val entry = ReadingHistoryEntry(
            articleId = article.id,
            title = article.title.take(140),
            category = article.category.ifBlank { "News" }.take(40),
            sourceName = article.sourceName.take(60),
            readAtMs = System.currentTimeMillis()
        )
        val updated = (listOf(entry) + _history.value.filterNot { it.articleId == entry.articleId })
            .take(MAX_ITEMS)
        _history.value = updated
        persist(updated)
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        _history.value = emptyList()
        runCatching { if (file.exists()) file.delete() }
    }

    private fun persist(items: List<ReadingHistoryEntry>) {
        runCatching {
            val arr = JSONArray()
            items.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("articleId", item.articleId)
                        put("title", item.title)
                        put("category", item.category)
                        put("sourceName", item.sourceName)
                        put("readAtMs", item.readAtMs)
                    }
                )
            }
            file.writeText(arr.toString())
        }
    }

    private companion object {
        const val MAX_ITEMS = 40
    }
}
