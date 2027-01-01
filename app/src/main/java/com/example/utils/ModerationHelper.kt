package com.example.utils

import java.util.Calendar
import java.util.TimeZone

/**
 * Lightweight client-side UGC moderation helpers for Google Play compliance:
 * profanity filtering, standardized report reasons, and quiet-hours checks.
 */
object ModerationHelper {

    val REPORT_REASONS = listOf(
        "Harassment or bullying",
        "Hate speech or abuse",
        "Spam or scam link",
        "False or misleading info",
        "Inappropriate content"
    )

    private val BLOCKED_WORDS = setOf(
        "fuck", "fucking", "shit", "bitch", "asshole", "bastard", "dick", "pussy",
        "slut", "whore", "idiot", "moron", "retard", "scammer", "nigger", "faggot"
    )

    /**
     * Returns true if the text contains abusive or profane words using whole-word matching.
     */
    fun containsProfanity(text: String): Boolean {
        val tokens = text.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        return tokens.any { it in BLOCKED_WORDS }
    }

    /**
     * Checks whether the current local hour in Africa/Lagos (or device default) falls inside
     * the user's configured quiet-hours window (supports overnight ranges like 22 -> 7).
     */
    fun isWithinQuietHours(startHour: Int, endHour: Int, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (startHour == endHour) return false
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply { timeInMillis = nowMs }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return if (startHour < endHour) {
            hour in startHour until endHour
        } else {
            hour >= startHour || hour < endHour
        }
    }

    fun formatHourLabel(hour24: Int): String {
        val h = hour24.coerceIn(0, 23)
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        val period = if (h < 12) "AM" else "PM"
        return "$h12:00 $period"
    }
}
