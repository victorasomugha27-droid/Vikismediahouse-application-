package com.example.ai

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

data class GroundedSource(
    val title: String,
    val url: String
)

data class GroundedSearchResult(
    val query: String,
    val answer: String,
    val sources: List<GroundedSource>,
    val searchQueriesUsed: List<String>,
    val modelUsed: String
)

enum class DocAnalysisMode(val label: String, val recordType: String) {
    SUMMARY("Key Summary", "DOC_SUMMARY"),
    STRUCTURED("Extract Data", "DOC_EXTRACT"),
    QA("Ask Question", "DOC_QA")
}

data class StructuredDocData(
    val documentTitle: String,
    val documentType: String,
    val executiveSummary: String,
    val keyPoints: List<String>,
    val keyMetricsOrDates: List<String>,
    val actionItems: List<String>,
    val peopleOrOrganizations: List<String>
)

data class DocAnalysisResult(
    val mode: DocAnalysisMode,
    val fileName: String,
    val question: String,
    val answerText: String,
    val structuredData: StructuredDocData? = null,
    val modelUsed: String
)

/**
 * Firebase AI Logic (Gemini) repository for Viki's Media House.
 * Uses App Check attestation — zero embedded API keys.
 *
 * Models:
 * - Primary:  gemini-4-hydrogen (ThinkingLevel.LOW)
 * - Fallback: gemini-3.5-flash-lite (ThinkingLevel.MINIMAL) for transient errors only
 */
class VikisAiRepository {

    private val primarySearchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            tools = listOf(Tool.googleSearch()),
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = content {
                text(
                    "You are the live research desk for Viki's Media House. " +
                        "Use Google Search grounding to answer with accurate, up-to-date facts, dates, scores, " +
                        "and clear plain-language formatting. Organize answers with concise headings and bullet points. " +
                        "Never invent citations or URLs."
                )
            }
        )
    }

    private val fallbackSearchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            tools = listOf(Tool.googleSearch()),
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = content {
                text(
                    "You are the live research desk for Viki's Media House. " +
                        "Use Google Search grounding to provide concise, factual, up-to-date answers."
                )
            }
        )
    }

    private val primaryDocModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                maxOutputTokens = 3072
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = content {
                text(
                    "You are an expert document analyst for Viki's Media House. " +
                        "Answer strictly using information present in the provided document. " +
                        "Quote exact numbers, names, dates, and sections where relevant. " +
                        "If a detail is not in the document, explicitly say so."
                )
            }
        )
    }

    private val fallbackDocModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                maxOutputTokens = 3072
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = content {
                text(
                    "You are an expert document analyst. Answer strictly based on the attached file content."
                )
            }
        )
    }

    private val structuredSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "documentTitle" to Schema.string("Short title of the document"),
                "documentType" to Schema.string("Category such as Report, Contract, Invoice, Spreadsheet, Presentation, Article, or Other"),
                "executiveSummary" to Schema.string("2-4 sentence overview of the document"),
                "keyPoints" to Schema.array(Schema.string("Important fact, takeaway, or clause")),
                "keyMetricsOrDates" to Schema.array(Schema.string("Specific number, currency amount, percentage, KPI, or date found in the document")),
                "actionItems" to Schema.array(Schema.string("Action item, deadline, recommendation, or next step found in the document")),
                "peopleOrOrganizations" to Schema.array(Schema.string("Person, team, company, or agency mentioned"))
            )
        )
    }

    private val primaryStructuredDocModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = structuredSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = content {
                text(
                    "Extract structured information strictly from the attached document. " +
                        "Return clean JSON matching the requested schema. Never invent data."
                )
            }
        )
    }

    private val fallbackStructuredDocModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = structuredSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            }
        )
    }

    suspend fun searchWithGoogleGrounding(
        query: String,
        onPartialText: (String) -> Unit = {}
    ): Result<GroundedSearchResult> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Enter a search topic or question."))
        }
        try {
            val result = withTransientFailover(
                primaryCall = {
                    withTimeout(PRIMARY_TIMEOUT_MS) {
                        runGroundedStream(primarySearchModel, cleanQuery, PRIMARY_MODEL, onPartialText)
                    }
                },
                fallbackCall = {
                    withTimeout(FALLBACK_TIMEOUT_MS) {
                        runGroundedStream(fallbackSearchModel, cleanQuery, FALLBACK_MODEL, onPartialText)
                    }
                }
            )
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyErrorMessage(e), e))
        }
    }

    private suspend fun runGroundedStream(
        model: com.google.firebase.ai.GenerativeModel,
        query: String,
        modelName: String,
        onPartialText: (String) -> Unit
    ): GroundedSearchResult {
        val sb = StringBuilder()
        val seenUrls = linkedSetOf<String>()
        val sources = mutableListOf<GroundedSource>()
        val queriesUsed = linkedSetOf<String>()

        model.generateContentStream(query).collect { chunk ->
            val piece = chunk.text
            if (!piece.isNullOrEmpty()) {
                sb.append(piece)
                onPartialText(sb.toString())
            }
            val meta = chunk.candidates.firstOrNull()?.groundingMetadata
            if (meta != null) {
                meta.webSearchQueries.orEmpty().forEach { q ->
                    if (q.isNotBlank()) queriesUsed.add(q.trim())
                }
                meta.groundingChunks.orEmpty().forEach { gc ->
                    val web = gc.web
                    val url = web?.uri?.trim().orEmpty()
                    if (url.startsWith("http") && seenUrls.add(url)) {
                        val title = web?.title?.trim().orEmpty().ifBlank { url }
                        sources.add(GroundedSource(title = title, url = url))
                    }
                }
            }
        }

        val finalAnswer = sb.toString().trim()
        if (finalAnswer.isBlank()) {
            throw IllegalStateException("No answer was returned for that query. Try rephrasing it.")
        }
        return GroundedSearchResult(
            query = query,
            answer = finalAnswer,
            sources = sources,
            searchQueriesUsed = queriesUsed.toList(),
            modelUsed = modelName
        )
    }

    suspend fun analyzeDocument(
        doc: LoadedDocument,
        mode: DocAnalysisMode,
        question: String = "",
        onPartialText: (String) -> Unit = {}
    ): Result<DocAnalysisResult> = withContext(Dispatchers.IO) {
        val cleanQuestion = question.trim()
        if (mode == DocAnalysisMode.QA && cleanQuestion.length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Enter a question about the document."))
        }

        try {
            val res = when (mode) {
                DocAnalysisMode.STRUCTURED -> {
                    val prompt = buildDocumentContent(
                        doc,
                        "Analyze \"${doc.displayName}\" (${doc.format.label}) and extract all structured facts, metrics, dates, entities, and action items."
                    )
                    withTransientFailover(
                        primaryCall = {
                            withTimeout(PRIMARY_DOC_TIMEOUT_MS) {
                                val raw = primaryStructuredDocModel.generateContent(prompt).text.orEmpty()
                                parseStructuredResult(doc, raw, PRIMARY_MODEL)
                            }
                        },
                        fallbackCall = {
                            withTimeout(FALLBACK_TIMEOUT_MS) {
                                val raw = fallbackStructuredDocModel.generateContent(prompt).text.orEmpty()
                                parseStructuredResult(doc, raw, FALLBACK_MODEL)
                            }
                        }
                    )
                }

                DocAnalysisMode.SUMMARY, DocAnalysisMode.QA -> {
                    val instruction = if (mode == DocAnalysisMode.SUMMARY) {
                        "Provide a sharp, well-structured summary of \"${doc.displayName}\" (${doc.format.label}):\n" +
                            "1. Overview (2-3 sentences)\n" +
                            "2. Key Points (bullet list)\n" +
                            "3. Important Figures, Dates, or Names\n" +
                            "4. Risks, Gaps, or Action Items (if any)"
                    } else {
                        "Answer this question strictly using \"${doc.displayName}\":\n$cleanQuestion"
                    }
                    val prompt = buildDocumentContent(doc, instruction)
                    withTransientFailover(
                        primaryCall = {
                            withTimeout(PRIMARY_DOC_TIMEOUT_MS) {
                                streamDocText(primaryDocModel, prompt, doc, mode, cleanQuestion, PRIMARY_MODEL, onPartialText)
                            }
                        },
                        fallbackCall = {
                            withTimeout(FALLBACK_TIMEOUT_MS) {
                                streamDocText(fallbackDocModel, prompt, doc, mode, cleanQuestion, FALLBACK_MODEL, onPartialText)
                            }
                        }
                    )
                }
            }
            Result.success(res)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyErrorMessage(e), e))
        }
    }

    private suspend fun streamDocText(
        model: com.google.firebase.ai.GenerativeModel,
        promptContent: com.google.firebase.ai.type.Content,
        doc: LoadedDocument,
        mode: DocAnalysisMode,
        question: String,
        modelName: String,
        onPartialText: (String) -> Unit
    ): DocAnalysisResult {
        val sb = StringBuilder()
        model.generateContentStream(promptContent).collect { chunk ->
            val piece = chunk.text
            if (!piece.isNullOrEmpty()) {
                sb.append(piece)
                onPartialText(sb.toString())
            }
        }
        val text = sb.toString().trim()
        if (text.isBlank()) {
            throw IllegalStateException("The analyzer returned an empty response for this file.")
        }
        return DocAnalysisResult(
            mode = mode,
            fileName = doc.displayName,
            question = question,
            answerText = text,
            structuredData = null,
            modelUsed = modelName
        )
    }

    private fun buildDocumentContent(doc: LoadedDocument, promptText: String) = content {
        val pdfBytes = doc.pdfBytes
        if (doc.format == SupportedDocFormat.PDF && pdfBytes != null) {
            inlineData(pdfBytes, "application/pdf")
            text(promptText)
        } else {
            val extracted = doc.extractedText.orEmpty()
            text("FILE: ${doc.displayName} (${doc.format.label})\n--- BEGIN CONTENT ---\n$extracted\n--- END CONTENT ---\n\n$promptText")
        }
    }

    private fun parseStructuredResult(
        doc: LoadedDocument,
        rawJson: String,
        modelName: String
    ): DocAnalysisResult {
        val cleaned = rawJson.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val obj = JSONObject(cleaned)
        fun arr(key: String): List<String> {
            val a = obj.optJSONArray(key) ?: return emptyList()
            return buildList {
                for (i in 0 until a.length()) {
                    val v = a.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }
        val structured = StructuredDocData(
            documentTitle = obj.optString("documentTitle").ifBlank { doc.displayName },
            documentType = obj.optString("documentType").ifBlank { doc.format.label },
            executiveSummary = obj.optString("executiveSummary"),
            keyPoints = arr("keyPoints"),
            keyMetricsOrDates = arr("keyMetricsOrDates"),
            actionItems = arr("actionItems"),
            peopleOrOrganizations = arr("peopleOrOrganizations")
        )
        val formatted = buildString {
            appendLine("${structured.documentTitle} (${structured.documentType})")
            if (structured.executiveSummary.isNotBlank()) {
                appendLine()
                appendLine(structured.executiveSummary)
            }
            if (structured.keyPoints.isNotEmpty()) {
                appendLine()
                appendLine("Key Points:")
                structured.keyPoints.forEach { appendLine("• $it") }
            }
            if (structured.keyMetricsOrDates.isNotEmpty()) {
                appendLine()
                appendLine("Metrics & Dates:")
                structured.keyMetricsOrDates.forEach { appendLine("• $it") }
            }
            if (structured.actionItems.isNotEmpty()) {
                appendLine()
                appendLine("Action Items:")
                structured.actionItems.forEach { appendLine("• $it") }
            }
            if (structured.peopleOrOrganizations.isNotEmpty()) {
                appendLine()
                appendLine("People & Organizations:")
                appendLine(structured.peopleOrOrganizations.joinToString(", "))
            }
        }.trim()

        return DocAnalysisResult(
            mode = DocAnalysisMode.STRUCTURED,
            fileName = doc.displayName,
            question = "",
            answerText = formatted,
            structuredData = structured,
            modelUsed = modelName
        )
    }

    private suspend fun <T> withTransientFailover(
        primaryCall: suspend () -> T,
        fallbackCall: suspend () -> T
    ): T {
        return try {
            primaryCall()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientError(e)) throw e
            fallbackCall()
        }
    }

    private fun isTransientError(e: Exception): Boolean {
        if (e is kotlinx.coroutines.TimeoutCancellationException) return true
        val msg = e.message.orEmpty().lowercase()
        return msg.contains("503") ||
            msg.contains("504") ||
            msg.contains("429") ||
            msg.contains("unavailable") ||
            msg.contains("overloaded") ||
            msg.contains("resource exhausted") ||
            msg.contains("quota") ||
            msg.contains("deadline") ||
            msg.contains("timeout")
    }

    private fun friendlyErrorMessage(e: Exception): String {
        val msg = e.message.orEmpty()
        val low = msg.lowercase()
        return when {
            low.contains("403") || low.contains("app check") || low.contains("attestation") ->
                "App Check verification failed (403). Please reopen the app after Firebase provisioning finishes."
            low.contains("429") || low.contains("quota") || low.contains("resource exhausted") ->
                "Request limit reached briefly. Please wait a few seconds and try again."
            low.contains("timeout") || low.contains("deadline") ->
                "The request timed out. Try a shorter question or smaller document."
            msg.isNotBlank() -> msg
            else -> "Could not complete that request. Please try again."
        }
    }

    companion object {
        const val PRIMARY_MODEL = "gemini-4-hydrogen"
        const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val PRIMARY_DOC_TIMEOUT_MS = 40_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        fun serializeSources(sources: List<GroundedSource>): String {
            val arr = JSONArray()
            sources.take(15).forEach { src ->
                arr.put(JSONObject().apply {
                    put("title", src.title.take(140))
                    put("url", src.url.take(300))
                })
            }
            return arr.toString().take(3900)
        }

        fun deserializeSources(json: String?): List<GroundedSource> {
            if (json.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(json)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val url = o.optString("url").trim()
                        if (url.startsWith("http")) {
                            add(GroundedSource(o.optString("title").ifBlank { url }, url))
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
