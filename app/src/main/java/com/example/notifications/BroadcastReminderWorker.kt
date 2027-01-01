package com.example.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * WorkManager reminder worker for Live Radio show countdown alerts.
 * Fires 10 minutes before the selected broadcast slot in Africa/Lagos (WAT).
 */
class BroadcastReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val showId = inputData.getString(KEY_SHOW_ID) ?: return Result.success()
        val showTitle = inputData.getString(KEY_SHOW_TITLE) ?: "Live Broadcast"
        val station = inputData.getString(KEY_STATION) ?: "Viki’s Radio"

        val prefs = com.example.data.ThemePreferences(applicationContext)
        val quiet = kotlinx.coroutines.runBlocking {
            val enabled = prefs.quietHoursEnabled.first()
            if (!enabled) false
            else {
                val start = prefs.quietStartHour.first()
                val end = prefs.quietEndHour.first()
                com.example.utils.ModerationHelper.isWithinQuietHours(start, end)
            }
        }
        if (quiet) return Result.success()

        VikisNotificationHelper.showNotification(
            context = applicationContext,
            notificationId = (showId.hashCode() and 0x0FFFFFFF) + 6000,
            title = "Starting Soon • $station",
            body = "$showTitle goes on air shortly. Tap to tune in live.",
            channelId = VikisNotificationHelper.CHANNEL_LIVE_BROADCASTS,
            targetRoute = "audio_radio"
        )
        return Result.success()
    }

    companion object {
        private const val KEY_SHOW_ID = "show_id"
        private const val KEY_SHOW_TITLE = "show_title"
        private const val KEY_STATION = "station"
        private const val LEAD_TIME_MS = 10L * 60L * 1000L

        private fun workName(showId: String): String = "radio_show_reminder_$showId"

        fun schedule(
            context: Context,
            showId: String,
            showTitle: String,
            stationName: String,
            startEpochMs: Long
        ) {
            val now = System.currentTimeMillis()
            val delayMs = (startEpochMs - LEAD_TIME_MS - now).coerceAtLeast(5_000L)
            val data = Data.Builder()
                .putString(KEY_SHOW_ID, showId)
                .putString(KEY_SHOW_TITLE, showTitle)
                .putString(KEY_STATION, stationName)
                .build()
            val req = OneTimeWorkRequestBuilder<BroadcastReminderWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag("radio_reminders")
                .build()
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(workName(showId), ExistingWorkPolicy.REPLACE, req)
        }

        fun cancel(context: Context, showId: String) {
            WorkManager.getInstance(context.applicationContext)
                .cancelUniqueWork(workName(showId))
        }
    }
}
