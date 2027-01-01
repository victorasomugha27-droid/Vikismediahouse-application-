package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object VikisNotificationHelper {
    const val CHANNEL_BREAKING_NEWS = "vikis_breaking_news"
    const val CHANNEL_LIVE_BROADCASTS = "vikis_live_broadcasts"
    const val CHANNEL_SPORTS = "vikis_sports_alerts"
    const val CHANNEL_GENERAL = "vikis_general_updates"

    const val EXTRA_TARGET_ROUTE = "vikis_target_route"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val breakingNews = NotificationChannel(
            CHANNEL_BREAKING_NEWS,
            "Breaking News",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Urgent news dispatches from Abia State, Nigeria, and world desks."
            enableVibration(true)
            enableLights(true)
        }

        val liveBroadcasts = NotificationChannel(
            CHANNEL_LIVE_BROADCASTS,
            "Live Broadcast Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Reminders when Viki’s TV, radio shows, or live streams go on air."
            enableVibration(true)
            enableLights(true)
        }

        val sports = NotificationChannel(
            CHANNEL_SPORTS,
            "Sports & Match Alerts",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Kickoff reminders, NPFL updates, and NBA scores."
        }

        val general = NotificationChannel(
            CHANNEL_GENERAL,
            "Radio, Music & Account",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Music Lounge releases, membership updates, and general desk notices."
        }

        manager.createNotificationChannels(
            listOf(breakingNews, liveBroadcasts, sports, general)
        )
    }

    fun resolveChannelId(categoryOrTopic: String?): String {
        val norm = categoryOrTopic.orEmpty().trim().lowercase()
        return when {
            norm.contains("live") || norm.contains("broadcast") || norm == "tv" -> CHANNEL_LIVE_BROADCASTS
            norm.contains("sport") || norm.contains("match") || norm.contains("npfl") || norm.contains("nba") -> CHANNEL_SPORTS
            norm.contains("radio") || norm.contains("music") || norm.contains("membership") || norm.contains("system") -> CHANNEL_GENERAL
            else -> CHANNEL_BREAKING_NEWS
        }
    }

    fun resolveTargetRoute(explicitRoute: String?, categoryOrTopic: String?): String {
        val cleanRoute = explicitRoute?.trim()?.lowercase().orEmpty()
        if (cleanRoute in setOf("home", "news", "tv", "sporty_tv", "audio_radio", "audio_music", "notifications", "account")) {
            return cleanRoute
        }
        val norm = categoryOrTopic.orEmpty().trim().lowercase()
        return when {
            norm.contains("live") || norm.contains("broadcast") || norm == "tv" -> "tv"
            norm.contains("sport") || norm.contains("match") || norm.contains("npfl") || norm.contains("nba") -> "sporty_tv"
            norm.contains("radio") -> "audio_radio"
            norm.contains("music") -> "audio_music"
            norm.contains("membership") -> "account"
            norm.contains("news") || norm.contains("breaking") -> "news"
            else -> "notifications"
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        channelId: String,
        targetRoute: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannels(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, targetRoute)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_vikis_notification)
            .setColor(ContextCompat.getColor(context, R.color.forest_green))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId == CHANNEL_BREAKING_NEWS || channelId == CHANNEL_LIVE_BROADCASTS) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        }.getOrDefault(false)
    }
}
