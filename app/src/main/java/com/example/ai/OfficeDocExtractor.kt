package com.example.ai

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

enum class SupportedDocFormat(val label: String, val extension: String) {
    PDF("PDF Document", "pdf"),
    DOCX("Word (.docx)", "docx"),
    XLSX("Excel (.xlsx)", "xlsx"),
    PPTX("PowerPoint (.pptx)", "pptx"),
    TEXT("Text / CSV", "txt")
}

data class LoadedDocument(
    val uriString: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val format: SupportedDocFormat,
    val pdfBytes: ByteArray? = null,
    val extractedText: String? = null,
    val pageOrSectionHint: String = ""
) {
    val sizeLabel: String
        get() = when {
            sizeBytes >= 1024 * 1024 -> String.format("%.1f MB", sizeBytes / (1024.0 * 1024.0))
            sizeBytes >= 1024 -> "${(sizeBytes / 1024L).coerceAtLeast(1)} KB"
            else -> "$sizeBytes B"
        }
}

/**
 * Pure-Kotlin, zero-dependency document reader for Storage Access Framework URIs.
 * PDFs are passed inline as binary application/pdf bytes (up to 18 MB).
 * Office Open XML (.docx, .xlsx, .pptx) are parsed locally into clean structured text
 * so Gemini receives 100% readable tables, headings, and slides without extra SDKs.
 */
object OfficeDocExtractor {
    const val MAX_FILE_BYTES = 18L * 1024L * 1024L // Stay comfortably under 20 MB inline limit
    private const val MAX_EXTRACTED_CHARS = 90_000
    private const val MAX_ZIP_ENTRY_BYTES = 8 * 1024 * 1024

    val SUPPORTED_MIME_TYPES = arrayOf(
        "application/pdf",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "text/plain",
        "text/csv",
        "text/markdown"
    )

    suspend fun loadFromUri(context: Context, uri: Uri): Result<LoadedDocument> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val mimeRaw = resolver.getType(uri).orEmpty().lowercase()
                var displayName = "document"
                var reportedSize = -1L

                resolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIdx >= 0) {
                            displayName = cursor.getString(nameIdx).orEmpty().ifBlank { "document" }
                        }
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            reportedSize = cursor.getLong(sizeIdx)
                        }
                    }
                }

                if (reportedSize > MAX_FILE_BYTES) {
                    throw IllegalArgumentException(
                        "File is too large (${reportedSize / (1024 * 1024)} MB). Please pick a file under 18 MB."
                    )
                }

                val rawBytes = resolver.openInputStream(uri)?.use { input ->
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(16 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_FILE_BYTES) {
                            throw IllegalArgumentException(
                                "File exceeds the 18 MB inline analysis limit. Please select a smaller document."
                            )
                        }
                        out.write(buf, 0, read)
                    }
                    out.toByteArray()
                } ?: throw IllegalStateException("Could not open the selected file.")

                val ext = displayName.substringAfterLast('.', "").lowercase()
                val format = when {
                    mimeRaw.contains("pdf") || ext == "pdf" -> SupportedDocFormat.PDF
                    mimeRaw.contains("wordprocessingml") || ext == "docx" -> SupportedDocFormat.DOCX
                    mimeRaw.contains("spreadsheetml") || ext == "xlsx" -> SupportedDocFormat.XLSX
                    mimeRaw.contains("presentationml") || ext == "pptx" -> SupportedDocFormat.PPTX
                    else -> SupportedDocFormat.TEXT
                }

                when (format) {
                    SupportedDocFormat.PDF -> {
                        val validPdf = rawBytes.size >= 4 &&
                            rawBytes[0] == '%'.code.toByte() &&
                            rawBytes[1] == 'P'.code.toByte()
                        if (!validPdf) {
                            throw IllegalArgumentException("The selected file does not look like a valid PDF.")
                        }
                        LoadedDocument(
                            uriString = uri.toString(),
                            displayName = displayName,
                            mimeType = "application/pdf",
                            sizeBytes = rawBytes.size.toLong(),
                            format = format,
                            pdfBytes = rawBytes,
                            pageOrSectionHint = "Direct PDF analysis"
                        )
                    }

                    SupportedDocFormat.DOCX -> {
                        val text = extractDocxText(rawBytes)
                        if (text.isBlank()) {
                            throw IllegalArgumentException("No readable text was found in this Word document.")
                        }
                        LoadedDocument(
                            uriString = uri.toString(),
                            displayName = displayName,
                            mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                            sizeBytes = rawBytes.size.toLong(),
                            format = format,
                            extractedText = text.take(MAX_EXTRACTED_CHARS),
                            pageOrSectionHint = "${text.length} chars extracted"
                        )
                    }

                    SupportedDocFormat.XLSX -> {
                        val (text, sheetCount) = extractXlsxText(rawBytes)
                        if (text.isBlank()) {
                            throw IllegalArgumentException("No readable rows were found in this Excel workbook.")
                        }
                        LoadedDocument(
                            uriString = uri.toString(),
                            displayName = displayName,
                            mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                            sizeBytes = rawBytes.size.toLong(),
                            format = format,
                            extractedText = text.take(MAX_EXTRACTED_CHARS),
                            pageOrSectionHint = "$sheetCount sheet${if (sheetCount == 1) "" else "s"} extracted"
                        )
                    }

                    SupportedDocFormat.PPTX -> {
                        val (text, slideCount) = extractPptxText(rawBytes)
                        if (text.isBlank()) {
                            throw IllegalArgumentException("No readable text was found in this PowerPoint deck.")
                        }
                        LoadedDocument(
                            uriString = uri.toString(),
                            displayName = displayName,
                            mimeType = "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                            sizeBytes = rawBytes.size.toLong(),
                            format = format,
                            extractedText = text.take(MAX_EXTRACTED_CHARS),
                            pageOrSectionHint = "$slideCount slide${if (slideCount == 1) "" else "s"} extracted"
                        )
                    }

                    SupportedDocFormat.TEXT -> {
                        val text = rawBytes.toString(Charsets.UTF_8).trim()
                        if (text.isBlank()) {
                            throw IllegalArgumentException("The selected text file is empty.")
                        }
                        LoadedDocument(
                            uriString = uri.toString(),
                            displayName = displayName,
                            mimeType = mimeRaw.ifBlank { "text/plain" },
                            sizeBytes = rawBytes.size.toLong(),
                            format = format,
                            extractedText = text.take(MAX_EXTRACTED_CHARS),
                            pageOrSectionHint = "${text.lines().size} lines"
                        )
                    }
                }
            }
        }

    private fun readZipEntries(zipBytes: ByteArray, filter: (String) -> Boolean): Map<String, ByteArray> {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                val name = entry.name
                if (!entry.isDirectory && filter(name)) {
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(8 * 1024)
                    var total = 0
                    while (true) {
                        val read = zis.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_ZIP_ENTRY_BYTES) break
                        out.write(buf, 0, read)
                    }
                    entries[name] = out.toByteArray()
                }
                zis.closeEntry()
            }
        }
        return entries
    }

    private fun extractDocxText(bytes: ByteArray): String {
        val parts = readZipEntries(bytes) { name ->
            name == "word/document.xml" || name.startsWith("word/header") || name.startsWith("word/footer")
        }
        val orderedKeys = parts.keys.sortedBy {
            when {
                it.startsWith("word/header") -> 0
                it == "word/document.xml" -> 1
                else -> 2
            }
        }
        val sb = StringBuilder()
        orderedKeys.forEach { key ->
            val xmlBytes = parts[key] ?: return@forEach
            parseGenericXmlText(xmlBytes, textTag = "t", breakTags = setOf("p", "br", "tr"), cellSepTag = "tc", out = sb)
            if (sb.length > MAX_EXTRACTED_CHARS) return sb.toString()
        }
        return sb.toString().trim()
    }

    private fun extractPptxText(bytes: ByteArray): Pair<String, Int> {
        val slides = readZipEntries(bytes) { name ->
            name.startsWith("ppt/slides/slide") && name.endsWith(".xml")
        }
        val sortedSlides = slides.keys.sortedBy { name ->
            name.removePrefix("ppt/slides/slide").removeSuffix(".xml").toIntOrNull() ?: Int.MAX_VALUE
        }
        val sb = StringBuilder()
        sortedSlides.forEachIndexed { idx, key ->
            sb.append("\n--- Slide ").append(idx + 1).append(" ---\n")
            val xmlBytes = slides[key] ?: return@forEachIndexed
            parseGenericXmlText(xmlBytes, textTag = "t", breakTags = setOf("p", "br", "tr"), cellSepTag = "tc", out = sb)
            if (sb.length > MAX_EXTRACTED_CHARS) return sb.toString().trim() to sortedSlides.size
        }
        return sb.toString().trim() to sortedSlides.size
    }

    private fun extractXlsxText(bytes: ByteArray): Pair<String, Int> {
        val entries = readZipEntries(bytes) { name ->
            name == "xl/sharedStrings.xml" ||
                name == "xl/workbook.xml" ||
                (name.startsWith("xl/worksheets/sheet") && name.endsWith(".xml"))
        }
        val sharedStrings = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) }.orEmpty()
        val sheetNames = entries["xl/workbook.xml"]?.let { parseSheetNames(it) }.orEmpty()
        val sheetKeys = entries.keys
            .filter { it.startsWith("xl/worksheets/sheet") && it.endsWith(".xml") }
            .sortedBy { it.removePrefix("xl/worksheets/sheet").removeSuffix(".xml").toIntOrNull() ?: Int.MAX_VALUE }

        val sb = StringBuilder()
        sheetKeys.forEachIndexed { idx, key ->
            val title = sheetNames.getOrNull(idx) ?: "Sheet ${idx + 1}"
            sb.append("\n=== Sheet: ").append(title).append(" ===\n")
            val sheetBytes = entries[key] ?: return@forEachIndexed
            parseWorksheetRows(sheetBytes, sharedStrings, sb)
            if (sb.length > MAX_EXTRACTED_CHARS) return sb.toString().trim() to sheetKeys.size
        }
        return sb.toString().trim() to sheetKeys.size
    }

    private fun parseSharedStrings(xmlBytes: ByteArray): List<String> {
        val result = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")
        var inSi = false
        var inT = false
        val current = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val local = localName(parser.name)
                    if (local == "si") {
                        inSi = true
                        current.setLength(0)
                    } else if (inSi && local == "t") {
                        inT = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inSi && inT) current.append(parser.text.orEmpty())
                }
                XmlPullParser.END_TAG -> {
                    val local = localName(parser.name)
                    if (local == "t") {
                        inT = false
                    } else if (local == "si") {
                        result.add(current.toString())
                        inSi = false
                    }
                }
            }
            event = parser.next()
        }
        return result
    }

    private fun parseSheetNames(xmlBytes: ByteArray): List<String> {
        val names = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && localName(parser.name) == "sheet") {
                val n = parser.getAttributeValue(null, "name")
                if (!n.isNullOrBlank()) names.add(n)
            }
            event = parser.next()
        }
        return names
    }

    private fun parseWorksheetRows(
        xmlBytes: ByteArray,
        sharedStrings: List<String>,
        out: StringBuilder
    ) {
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")
        var cellType = ""
        var inVal = false
        val cellVal = StringBuilder()
        val rowCells = mutableListOf<String>()
        var rowCount = 0

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && out.length < MAX_EXTRACTED_CHARS && rowCount < 450) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (localName(parser.name)) {
                        "row" -> rowCells.clear()
                        "c" -> {
                            cellType = parser.getAttributeValue(null, "t").orEmpty()
                            cellVal.setLength(0)
                        }
                        "v", "t" -> inVal = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inVal) cellVal.append(parser.text.orEmpty())
                }
                XmlPullParser.END_TAG -> {
                    when (localName(parser.name)) {
                        "v", "t" -> inVal = false
                        "c" -> {
                            val raw = cellVal.toString().trim()
                            val decoded = if (cellType == "s") {
                                raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) } ?: raw
                            } else {
                                raw
                            }
                            if (decoded.isNotEmpty()) rowCells.add(decoded)
                        }
                        "row" -> {
                            if (rowCells.isNotEmpty()) {
                                out.append(rowCells.joinToString(" | ")).append('\n')
                                rowCount++
                            }
                        }
                    }
                }
            }
            event = parser.next()
        }
    }

    private fun parseGenericXmlText(
        xmlBytes: ByteArray,
        textTag: String,
        breakTags: Set<String>,
        cellSepTag: String,
        out: StringBuilder
    ) {
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")
        var inText = false
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && out.length < MAX_EXTRACTED_CHARS) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    if (localName(parser.name) == textTag) inText = true
                }
                XmlPullParser.TEXT -> {
                    if (inText) out.append(parser.text.orEmpty())
                }
                XmlPullParser.END_TAG -> {
                    val local = localName(parser.name)
                    if (local == textTag) {
                        inText = false
                    } else if (local == cellSepTag) {
                        out.append(" | ")
                    } else if (local in breakTags) {
                        if (out.isNotEmpty() && out.last() != '\n') out.append('\n')
                    }
                }
            }
            event = parser.next()
        }
    }

    private fun localName(raw: String?): String =
        raw?.substringAfter(':').orEmpty()
}
