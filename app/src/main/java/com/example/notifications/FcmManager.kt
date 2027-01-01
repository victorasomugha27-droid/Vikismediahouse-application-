package com.example.notifications

import android.content.Context
import android.util.Log
import com.example.data.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Manages Firebase Cloud Messaging topic subscriptions, registration tokens,
 * and a stable per-install device ID used when syncing tokens to Firestore.
 */
object FcmManager {
    private const val TAG = "FcmManager"
    private const val PREFS_NAME = "vikis_fcm_prefs"
    private const val KEY_DEVICE_ID = "fcm_device_id"
    private const val KEY_LAST_TOKEN = "fcm_last_token"

    const val TOPIC_BREAKING_NEWS = "breaking_news"
    const val TOPIC_LIVE_BROADCASTS = "live_broadcasts"
    const val TOPIC_SPORTS_ALERTS = "sports_alerts"
    const val TOPIC_RADIO_MUSIC = "radio_music"
    const val TOPIC_MEMBERSHIP = "membership_updates"

    fun getOrCreateDeviceId(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val created = "android_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        prefs.edit().putString(KEY_DEVICE_ID, created).apply()
        return created
    }

    fun getCachedToken(context: Context): String? {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_TOKEN, null)
            ?.takeIf { it.isNotBlank() }
    }

    fun saveCachedToken(context: Context, token: String) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_TOKEN, token)
            .apply()
    }

    suspend fun fetchToken(context: Context): Result<String> {
        return try {
            val token = Firebase.messaging.token.await()
            if (token.isNotBlank()) {
                saveCachedToken(context, token)
                Result.success(token)
            } else {
                Result.failure(IllegalStateException("FCM returned an empty registration token."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch FCM token", e)
            Result.failure(e)
        }
    }

    suspend fun setTopicSubscribed(topic: String, subscribed: Boolean): Result<Unit> {
        return try {
            if (subscribed) {
                Firebase.messaging.subscribeToTopic(topic).await()
            } else {
                Firebase.messaging.unsubscribeFromTopic(topic).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed updating FCM topic=$topic subscribed=$subscribed", e)
            Result.failure(e)
        }
    }

    fun activeTopicsFrom(
        prefTvAlerts: Boolean,
        prefNewsAlerts: Boolean,
        prefRadioAlerts: Boolean,
        prefMembershipAlerts: Boolean,
        prefSportsAlerts: Boolean
    ): List<String> = buildList {
        if (prefNewsAlerts) add(TOPIC_BREAKING_NEWS)
        if (prefTvAlerts) add(TOPIC_LIVE_BROADCASTS)
        if (prefSportsAlerts) add(TOPIC_SPORTS_ALERTS)
        if (prefRadioAlerts) add(TOPIC_RADIO_MUSIC)
        if (prefMembershipAlerts) add(TOPIC_MEMBERSHIP)
    }

    suspend fun syncTopicsFromProfile(profile: UserProfile): List<String> {
        return syncTopics(
            prefTvAlerts = profile.prefTvAlerts,
            prefNewsAlerts = profile.prefNewsAlerts,
            prefRadioAlerts = profile.prefRadioAlerts,
            prefMembershipAlerts = profile.prefMembershipAlerts,
            prefSportsAlerts = profile.prefSportsAlerts
        )
    }

    suspend fun syncTopics(
        prefTvAlerts: Boolean,
        prefNewsAlerts: Boolean,
        prefRadioAlerts: Boolean,
        prefMembershipAlerts: Boolean,
        prefSportsAlerts: Boolean
    ): List<String> {
        val pairs = listOf(
            TOPIC_BREAKING_NEWS to prefNewsAlerts,
            TOPIC_LIVE_BROADCASTS to prefTvAlerts,
            TOPIC_SPORTS_ALERTS to prefSportsAlerts,
            TOPIC_RADIO_MUSIC to prefRadioAlerts,
            TOPIC_MEMBERSHIP to prefMembershipAlerts
        )
        val subscribed = mutableListOf<String>()
        for ((topic, enabled) in pairs) {
            setTopicSubscribed(topic, enabled)
            if (enabled) subscribed.add(topic)
        }
        return subscribed
    }
}
