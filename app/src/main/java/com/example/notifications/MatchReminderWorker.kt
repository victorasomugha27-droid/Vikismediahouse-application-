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
 * Local kickoff reminder worker scheduled via WorkManager (no exact alarm permission required).
 * Posts a Sports alert notification 15 minutes before the selected fixture starts.
 */
class MatchReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val matchId = inputData.getString(KEY_MATCH_ID) ?: return Result.success()
        val matchTitle = inputData.getString(KEY_MATCH_TITLE) ?: "Match Kickoff"
        val league = inputData.getString(KEY_LEAGUE) ?: "Sports Hub"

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
            notificationId = (matchId.hashCode() and 0x0FFFFFFF) + 4000,
            title = "Kickoff Soon • $league",
            body = "$matchTitle starts shortly. Tap to open live scores, lineups, and predictions.",
            channelId = VikisNotificationHelper.CHANNEL_SPORTS,
            targetRoute = "sporty_tv"
        )
        return Result.success()
    }

    companion object {
        private const val KEY_MATCH_ID = "match_id"
        private const val KEY_MATCH_TITLE = "match_title"
        private const val KEY_LEAGUE = "league"
        private const val LEAD_TIME_MS = 15L * 60L * 1000L

        private fun workName(matchId: String): String = "match_reminder_$matchId"

        fun schedule(
            context: Context,
            matchId: String,
            homeTeam: String,
            awayTeam: String,
            leagueName: String,
            kickoffUtcMs: Long
        ) {
            val now = System.currentTimeMillis()
            val triggerAt = kickoffUtcMs - LEAD_TIME_MS
            val delayMs = (triggerAt - now).coerceAtLeast(5_000L)

            val data = Data.Builder()
                .putString(KEY_MATCH_ID, matchId)
                .putString(KEY_MATCH_TITLE, "$homeTeam vs $awayTeam")
                .putString(KEY_LEAGUE, leagueName)
                .build()

            val request = OneTimeWorkRequestBuilder<MatchReminderWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag("match_reminders")
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(workName(matchId), ExistingWorkPolicy.REPLACE, request)
        }

        fun cancel(context: Context, matchId: String) {
            WorkManager.getInstance(context.applicationContext)
                .cancelUniqueWork(workName(matchId))
        }
    }
}
