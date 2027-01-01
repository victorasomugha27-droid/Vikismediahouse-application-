package com.example.data

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "vikis_theme_prefs")

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromRaw(raw: String?): AppThemeMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

val DAILY_DIGEST_TOPICS = listOf(
    "Abia State",
    "Nigeria",
    "International",
    "Politics",
    "Economy",
    "Business",
    "Technology",
    "Sports",
    "Entertainment",
    "Lifestyle"
)

val DEFAULT_FAVORITE_TOPICS = setOf("Abia State", "Nigeria", "Sports")

/**
 * CompositionLocal letting images and video players anywhere in the app respect Data Saver mode
 * and always prompt the user before loading heavy remote media.
 */
val LocalDataSaverEnabled = compositionLocalOf { false }

/**
 * Persists user preferences for theme, Data Saver mode, onboarding completion,
 * and Daily Digest favorite topics via Jetpack DataStore.
 */
class ThemePreferences(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val dataSaverKey = booleanPreferencesKey("data_saver_enabled")
    private val onboardingDoneKey = booleanPreferencesKey("onboarding_completed")
    private val favoriteTopicsKey = stringSetPreferencesKey("favorite_topics")
    private val remindedMatchesKey = stringSetPreferencesKey("reminded_match_ids")
    private val remindedShowsKey = stringSetPreferencesKey("reminded_show_ids")
    private val wifiOnlySyncKey = booleanPreferencesKey("wifi_only_sync_enabled")
    private val quietHoursEnabledKey = booleanPreferencesKey("quiet_hours_enabled")
    private val quietStartHourKey = intPreferencesKey("quiet_start_hour")
    private val quietEndHourKey = intPreferencesKey("quiet_end_hour")
    private val readerTextScaleKey = floatPreferencesKey("reader_text_scale")

    val themeMode: Flow<AppThemeMode> = context.applicationContext.themeDataStore.data.map { prefs ->
        AppThemeMode.fromRaw(prefs[themeKey])
    }

    val dataSaverEnabled: Flow<Boolean> = context.applicationContext.themeDataStore.data.map { prefs ->
        prefs[dataSaverKey] ?: false
    }

    val onboardingCompleted: Flow<Boolean> = context.applicationContext.themeDataStore.data.map { prefs ->
        prefs[onboardingDoneKey] ?: false
    }

    val favoriteTopics: Flow<Set<String>> = context.applicationContext.themeDataStore.data.map { prefs ->
        prefs[favoriteTopicsKey]?.takeIf { it.isNotEmpty() } ?: DEFAULT_FAVORITE_TOPICS
    }

    val remindedMatchIds: Flow<Set<String>> = context.applicationContext.themeDataStore.data.map { prefs ->
        prefs[remindedMatchesKey] ?: emptySet()
    }

    val remindedShowIds: Flow<Set<String>> = context.applicationContext.themeDataStore.data.map { prefs ->
        prefs[remindedShowsKey] ?: emptySet()
    }

    val wifiOnlySync: Flow<Boolean> = context.applicationContext.themeDataStore.data.map { prefs ->
        prefs[wifiOnlySyncKey] ?: true
    }

    val quietHoursEnabled: Flow<Boolean> = context.applicationContext.themeDataStore.data.map { prefs ->
        prefs[quietHoursEnabledKey] ?: false
    }

    val quietStartHour: Flow<Int> = context.applicationContext.themeDataStore.data.map { prefs ->
        prefs[quietStartHourKey] ?: 22
    }

    val quietEndHour: Flow<Int> = context.applicationContext.themeDataStore.data.map { prefs ->
        prefs[quietEndHourKey] ?: 7
    }

    val readerTextScale: Flow<Float> = context.applicationContext.themeDataStore.data.map { prefs ->
        (prefs[readerTextScaleKey] ?: 1.0f).coerceIn(0.85f, 1.55f)
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.applicationContext.themeDataStore.edit { prefs ->
            prefs[themeKey] = mode.name
        }
    }

    suspend fun setDataSaverEnabled(enabled: Boolean) {
        context.applicationContext.themeDataStore.edit { prefs ->
            prefs[dataSaverKey] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.applicationContext.themeDataStore.edit { prefs ->
            prefs[onboardingDoneKey] = completed
        }
    }

    suspend fun setFavoriteTopics(topics: Set<String>) {
        context.applicationContext.themeDataStore.edit { prefs ->
            prefs[favoriteTopicsKey] = if (topics.isEmpty()) DEFAULT_FAVORITE_TOPICS else topics
        }
    }

    suspend fun setMatchReminded(matchId: String, reminded: Boolean) {
        context.applicationContext.themeDataStore.edit { prefs ->
            val current = prefs[remindedMatchesKey] ?: emptySet()
            prefs[remindedMatchesKey] = if (reminded) current + matchId else current - matchId
        }
    }

    suspend fun setShowReminded(showId: String, reminded: Boolean) {
        context.applicationContext.themeDataStore.edit { prefs ->
            val current = prefs[remindedShowsKey] ?: emptySet()
            prefs[remindedShowsKey] = if (reminded) current + showId else current - showId
        }
    }

    suspend fun setWifiOnlySync(enabled: Boolean) {
        context.applicationContext.themeDataStore.edit { prefs ->
            prefs[wifiOnlySyncKey] = enabled
        }
    }

    suspend fun setQuietHours(enabled: Boolean, startHour: Int, endHour: Int) {
        context.applicationContext.themeDataStore.edit { prefs ->
            prefs[quietHoursEnabledKey] = enabled
            prefs[quietStartHourKey] = startHour.coerceIn(0, 23)
            prefs[quietEndHourKey] = endHour.coerceIn(0, 23)
        }
    }

    suspend fun setReaderTextScale(scale: Float) {
        context.applicationContext.themeDataStore.edit { prefs ->
            prefs[readerTextScaleKey] = scale.coerceIn(0.85f, 1.55f)
        }
    }

    suspend fun clearAllLocalPrefs() {
        context.applicationContext.themeDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
