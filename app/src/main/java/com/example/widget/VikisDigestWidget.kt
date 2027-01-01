package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

/**
 * Home-screen widget displaying the latest Viki's Media House headline and live/top match score.
 * Updated automatically whenever the Newsroom or Sports Hub refreshes.
 */
class VikisDigestWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val headline = prefs.getString(KEY_HEADLINE, DEFAULT_HEADLINE) ?: DEFAULT_HEADLINE
        val updated = prefs.getString(KEY_UPDATED, "Live Digest") ?: "Live Digest"
        val scoreLine = prefs.getString(KEY_SCORE, DEFAULT_SCORE) ?: DEFAULT_SCORE

        appWidgetIds.forEach { appWidgetId ->
            appWidgetManager.updateAppWidget(
                appWidgetId,
                buildRemoteViews(context, headline, updated, scoreLine)
            )
        }
    }

    companion object {
        private const val PREFS_NAME = "vikis_digest_widget_prefs"
        private const val KEY_HEADLINE = "latest_headline"
        private const val KEY_UPDATED = "latest_updated"
        private const val KEY_SCORE = "latest_score"

        private const val DEFAULT_HEADLINE = "Open Viki's Media for Abia, Nigeria & world stories"
        private const val DEFAULT_SCORE = "SPORTS • Tap to check live scores & tables"

        fun updateDigest(
            context: Context,
            headline: String? = null,
            updatedLabel: String? = null,
            scoreLine: String? = null
        ) {
            val appCtx = context.applicationContext
            val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val editor = prefs.edit()
            if (!headline.isNullOrBlank()) editor.putString(KEY_HEADLINE, headline.trim())
            if (!updatedLabel.isNullOrBlank()) editor.putString(KEY_UPDATED, updatedLabel.trim())
            if (!scoreLine.isNullOrBlank()) editor.putString(KEY_SCORE, scoreLine.trim())
            editor.apply()

            val finalHeadline = prefs.getString(KEY_HEADLINE, DEFAULT_HEADLINE) ?: DEFAULT_HEADLINE
            val finalUpdated = prefs.getString(KEY_UPDATED, "Live Digest") ?: "Live Digest"
            val finalScore = prefs.getString(KEY_SCORE, DEFAULT_SCORE) ?: DEFAULT_SCORE

            val manager = AppWidgetManager.getInstance(appCtx)
            val ids = manager.getAppWidgetIds(ComponentName(appCtx, VikisDigestWidget::class.java))
            if (ids.isNotEmpty()) {
                val views = buildRemoteViews(appCtx, finalHeadline, finalUpdated, finalScore)
                ids.forEach { manager.updateAppWidget(it, views) }
            }
        }

        private fun buildRemoteViews(
            context: Context,
            headline: String,
            updated: String,
            scoreLine: String
        ): RemoteViews {
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                9001,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            return RemoteViews(context.packageName, R.layout.widget_vikis_digest).apply {
                setTextViewText(R.id.widget_headline, headline)
                setTextViewText(R.id.widget_updated, updated)
                setTextViewText(R.id.widget_score_label, scoreLine)
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
        }
    }
}
