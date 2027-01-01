package com.example.notifications

import android.util.Log
import com.example.BuildConfig
import com.example.data.NotificationCategory
import com.example.data.VikisRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Handles incoming Firebase Cloud Messaging (FCM) pushes for breaking news,
 * live broadcast reminders, and sports alerts, plus automatic token refresh syncing.
 */
class VikisMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token refreshed")
        FcmManager.saveCachedToken(applicationContext, token)

        val user = Firebase.auth.currentUser ?: return
        val deviceId = FcmManager.getOrCreateDeviceId(applicationContext)
        serviceScope.launch {
            runCatching {
                val repo = VikisRepository(applicationContext)
                repo.saveFcmDeviceToken(
                    deviceId = deviceId,
                    token = token,
                    appVersion = BuildConfig.VERSION_NAME
                )
            }.onFailure { err ->
                Log.w(TAG, "Could not sync refreshed FCM token for ${user.uid}", err)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val title = message.notification?.title
            ?.takeIf { it.isNotBlank() }
            ?: data["title"]?.takeIf { it.isNotBlank() }
            ?: "Viki’s Media House"
        val body = message.notification?.body
            ?.takeIf { it.isNotBlank() }
            ?: data["body"]?.takeIf { it.isNotBlank() }
            ?: data["message"]?.takeIf { it.isNotBlank() }
            ?: return

        val categoryHint = data["category"] ?: data["topic"] ?: message.from?.removePrefix("/topics/")
        val channelId = VikisNotificationHelper.resolveChannelId(categoryHint)
        val targetRoute = VikisNotificationHelper.resolveTargetRoute(data["route"], categoryHint)
        val notificationId = (message.messageId ?: "$title:$body").hashCode()

        VikisNotificationHelper.showNotification(
            context = applicationContext,
            notificationId = notificationId,
            title = title,
            body = body,
            channelId = channelId,
            targetRoute = targetRoute
        )

        // Mirror received push alert into the signed-in user's Firestore inbox
        if (Firebase.auth.currentUser != null) {
            val inboxCategory = when (channelId) {
                VikisNotificationHelper.CHANNEL_LIVE_BROADCASTS -> NotificationCategory.TV
                VikisNotificationHelper.CHANNEL_SPORTS -> NotificationCategory.SPORTS
                VikisNotificationHelper.CHANNEL_GENERAL -> {
                    when {
                        categoryHint.orEmpty().contains("radio", ignoreCase = true) ||
                            categoryHint.orEmpty().contains("music", ignoreCase = true) -> NotificationCategory.RADIO
                        categoryHint.orEmpty().contains("member", ignoreCase = true) -> NotificationCategory.MEMBERSHIP
                        else -> NotificationCategory.SYSTEM
                    }
                }
                else -> NotificationCategory.NEWS
            }
            val safeDocId = "fcm_${(message.messageId ?: System.currentTimeMillis().toString()).replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)}"
            serviceScope.launch {
                runCatching {
                    val repo = VikisRepository(applicationContext)
                    repo.recordIncomingNotification(
                        notificationId = safeDocId,
                        title = title,
                        body = body,
                        category = inboxCategory
                    )
                }.onFailure { err ->
                    Log.w(TAG, "Failed saving incoming push to Firestore inbox", err)
                }
            }
        }
    }

    private companion object {
        const val TAG = "VikisMessagingService"
    }
}
