package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.BrandCatalog
import com.example.data.NewsroomArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Generates high-contrast branded 1080x1350 editorial PNG share cards for WhatsApp Status,
 * Instagram, X, and direct chat sharing via FileProvider (zero storage permissions).
 */
object BrandShareCardGenerator {

    suspend fun shareArticleAsImage(context: Context, article: NewsroomArticle): Result<Unit> {
        return try {
            val file = withContext(Dispatchers.IO) {
                val bitmap = renderCardBitmap(article)
                val shareDir = File(context.cacheDir, "shares").apply { mkdirs() }
                // Clean old share images
                shareDir.listFiles()?.filter { it.lastModified() < System.currentTimeMillis() - 3600_000L }
                    ?.forEach { it.delete() }
                val outFile = File(shareDir, "vikis_story_${System.currentTimeMillis()}.png")
                FileOutputStream(outFile).use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
                }
                bitmap.recycle()
                outFile
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val caption = buildString {
                append(article.title)
                if (article.sourceName.isNotBlank()) append("\n\nSource: ${article.sourceName}")
                append("\nShared via Viki’s Media House")
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share branded story card"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun renderCardBitmap(article: NewsroomArticle): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val forestDark = Color.parseColor("#0A2D1F")
        val forestMid = Color.parseColor("#114B34")
        val warmGold = Color.parseColor("#D4AF37")
        val ivory = Color.parseColor("#F8F6F0")
        val softText = Color.parseColor("#DCE4DF")

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                forestMid, forestDark, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Gold editorial frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = warmGold
            strokeWidth = 6f
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 36f, 36f, framePaint)

        // Top brand accent strip
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = warmGold
            textSize = 36f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText(BrandCatalog.BRAND_NAME.uppercase(), 96f, 136f, brandPaint)

        val sloganPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = softText
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("Abia State • Nigeria • Sports • World Desk", 96f, 178f, sloganPaint)

        // Divider line
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(110, 212, 175, 55)
            strokeWidth = 3f
        }
        canvas.drawLine(96f, 212f, width - 96f, 212f, linePaint)

        // Category pill
        val pillLabel = "${article.category.ifBlank { "NEWS" }.uppercase()}  •  ${article.kind.label.uppercase()}"
        val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = forestDark
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val pillWidth = pillTextPaint.measureText(pillLabel) + 56f
        val pillRect = RectF(96f, 268f, 96f + pillWidth, 326f)
        val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = warmGold }
        canvas.drawRoundRect(pillRect, 29f, 29f, pillBgPaint)
        canvas.drawText(pillLabel, 124f, 306f, pillTextPaint)

        // Headline
        val headlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ivory
            textSize = 62f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val contentWidth = width - 192
        val headlineLayout = StaticLayout.Builder
            .obtain(article.title.take(180), 0, article.title.take(180).length, headlinePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(10f, 1.05f)
            .setMaxLines(5)
            .build()
        canvas.save()
        canvas.translate(96f, 390f)
        headlineLayout.draw(canvas)
        canvas.restore()

        val summaryTop = 390f + headlineLayout.height + 52f
        canvas.drawLine(96f, summaryTop - 22f, 260f, summaryTop - 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = warmGold
            strokeWidth = 6f
        })

        // Summary snippet
        val snippet = article.summary.ifBlank { article.fullBody }.take(340)
        if (snippet.isNotBlank()) {
            val summaryPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = softText
                textSize = 36f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val summaryLayout = StaticLayout.Builder
                .obtain(snippet, 0, snippet.length, summaryPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(10f, 1.1f)
                .setMaxLines(6)
                .build()
            canvas.save()
            canvas.translate(96f, summaryTop)
            summaryLayout.draw(canvas)
            canvas.restore()
        }

        // Bottom attribution footer
        canvas.drawLine(96f, height - 190f, width - 96f, height - 190f, linePaint)
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = warmGold
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val sourceLine = buildString {
            append("Source: ")
            append(article.sourceName.ifBlank { "Viki’s Newsroom" })
            if (article.publishedLabel.isNotBlank()) append("  •  ").append(article.publishedLabel)
        }
        canvas.drawText(sourceLine.take(64), 96f, height - 138f, metaPaint)

        val ctaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = softText
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("Read full story, Igbo & Pidgin summaries inside Viki’s Media House", 96f, height - 96f, ctaPaint)

        return bitmap
    }
}
