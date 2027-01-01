package com.example.data

import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class LocalCity(
    val id: String,
    val name: String,
    val stateLabel: String,
    val lat: Double,
    val lon: Double
)

data class CityWeatherState(
    val city: LocalCity,
    val tempC: Double,
    val humidityPct: Int,
    val windKmh: Double,
    val conditionLabel: String,
    val fetchedAtMs: Long = System.currentTimeMillis()
)

data class NairaFxState(
    val usdToNgn: Double,
    val gbpToNgn: Double,
    val eurToNgn: Double,
    val updatedLabel: String,
    val fetchedAtMs: Long = System.currentTimeMillis()
)

data class LocalPulseSnapshot(
    val weather: CityWeatherState? = null,
    val fx: NairaFxState? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class RadioShowSlot(
    val id: String,
    val title: String,
    val host: String,
    val station: String,
    val startHourWat: Int,
    val startMinuteWat: Int = 0,
    val durationMinutes: Int = 60
) {
    /** Computes milliseconds until the next start time in Africa/Lagos (WAT, UTC+1). */
    fun nextStartEpochMs(nowMs: Long = System.currentTimeMillis()): Long {
        val tz = TimeZone.getTimeZone("Africa/Lagos")
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, startHourWat)
            set(Calendar.MINUTE, startMinuteWat)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMs) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun formatCountdown(nowMs: Long = System.currentTimeMillis()): String {
        val diffMin = ((nextStartEpochMs(nowMs) - nowMs) / 60_000L).coerceAtLeast(1L)
        val hours = diffMin / 60L
        val mins = diffMin % 60L
        return if (hours > 0) "Starts in ${hours}h ${mins}m" else "Starts in ${mins}m"
    }

    val watTimeLabel: String
        get() {
            val h12 = when {
                startHourWat == 0 -> 12
                startHourWat > 12 -> startHourWat - 12
                else -> startHourWat
            }
            val amPm = if (startHourWat < 12) "AM" else "PM"
            val min = startMinuteWat.toString().padStart(2, '0')
            return "$h12:$min $amPm WAT"
        }
}

object LocalPulseCatalog {
    val cities = listOf(
        LocalCity("aba", "Aba", "Abia State", 5.1066, 7.3667),
        LocalCity("umuahia", "Umuahia", "Abia State", 5.5249, 7.4946),
        LocalCity("lagos", "Lagos", "Lagos State", 6.5244, 3.3792),
        LocalCity("abuja", "Abuja", "FCT", 9.0579, 7.4951)
    )

    val upcomingShows = listOf(
        RadioShowSlot("show_morning_pulse", "Morning Abia & Nigeria Pulse", "Viki News Desk", "Viki’s Radio Live", 7, 0, 90),
        RadioShowSlot("show_aba_trade", "Aba Market & Business Hour", "Chidi & Ada", "Viki’s Global Pulse", 11, 0, 60),
        RadioShowSlot("show_sports_drive", "NPFL & European Match Drive", "Sports Desk", "Viki’s Radio Live", 16, 0, 60),
        RadioShowSlot("show_highlife_night", "Highlife & Afrobeats Lounge", "DJ Nneka", "Night Drive Beat Blender", 20, 0, 120)
    )
}

/**
 * Fetches real live local utilities using free keyless public APIs:
 * - Open-Meteo for live Abia / Nigerian city weather
 * - ExchangeRate-API (open.er-api.com) for live USD/GBP/EUR to NGN rates
 * - Radio-Browser.info for verified online HTTPS Nigerian radio stations
 */
class LocalPulseRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    suspend fun fetchWeather(city: LocalCity): Result<CityWeatherState> = withContext(Dispatchers.IO) {
        try {
            val url = "https://api.open-meteo.com/v1/forecast?latitude=${city.lat}&longitude=${city.lon}" +
                "&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m"
            val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext Result.failure(IllegalStateException("Weather HTTP ${resp.code}"))
                val root = JSONObject(resp.body?.string().orEmpty())
                val cur = root.getJSONObject("current")
                val code = cur.optInt("weather_code", 0)
                Result.success(
                    CityWeatherState(
                        city = city,
                        tempC = cur.optDouble("temperature_2m", 0.0),
                        humidityPct = cur.optInt("relative_humidity_2m", 0),
                        windKmh = cur.optDouble("wind_speed_10m", 0.0),
                        conditionLabel = weatherCodeToLabel(code)
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchNairaFx(): Result<NairaFxState> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("https://open.er-api.com/v6/latest/USD")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext Result.failure(IllegalStateException("FX HTTP ${resp.code}"))
                val root = JSONObject(resp.body?.string().orEmpty())
                val rates = root.getJSONObject("rates")
                val ngnPerUsd = rates.optDouble("NGN", 0.0)
                val gbpPerUsd = rates.optDouble("GBP", 0.0)
                val eurPerUsd = rates.optDouble("EUR", 0.0)
                if (ngnPerUsd <= 0.0) return@withContext Result.failure(IllegalStateException("NGN rate unavailable"))
                val ngnPerGbp = if (gbpPerUsd > 0.0) ngnPerUsd / gbpPerUsd else 0.0
                val ngnPerEur = if (eurPerUsd > 0.0) ngnPerUsd / eurPerUsd else 0.0
                val updated = root.optString("time_last_update_utc", "").take(16)
                Result.success(
                    NairaFxState(
                        usdToNgn = ngnPerUsd,
                        gbpToNgn = ngnPerGbp,
                        eurToNgn = ngnPerEur,
                        updatedLabel = updated.ifBlank { "Live FX" }
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetches live HTTPS Nigerian radio stations from the public Radio-Browser directory.
     * Filters strictly to verified-online HTTPS streams compatible with Android's default network policy.
     */
    suspend fun fetchLiveNigerianRadioStations(): List<MediaChannelItem> = withContext(Dispatchers.IO) {
        val mirrors = listOf(
            "https://de1.api.radio-browser.info/json/stations/bycountrycodeexact/NG?order=clickcount&reverse=true&hidebroken=true&limit=30",
            "https://at1.api.radio-browser.info/json/stations/bycountrycodeexact/NG?order=clickcount&reverse=true&hidebroken=true&limit=30"
        )
        for (url in mirrors) {
            val result = runCatching {
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", USER_AGENT)
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use emptyList()
                    val arr = JSONArray(resp.body?.string().orEmpty())
                    val out = mutableListOf<MediaChannelItem>()
                    val seenUrls = mutableSetOf<String>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val ok = obj.optInt("lastcheckok", 0) == 1
                        val resolved = obj.optString("url_resolved").trim()
                        if (!ok || !resolved.startsWith("https://")) continue
                        if (!seenUrls.add(resolved.lowercase())) continue
                        val name = obj.optString("name").trim().take(60)
                        if (name.length < 2) continue
                        val state = obj.optString("state").trim().ifBlank { "Nigeria" }
                        val tags = obj.optString("tags").trim().split(",").firstOrNull { it.isNotBlank() }
                            ?.replaceFirstChar { it.uppercase() } ?: "Nigeria FM"
                        val codec = obj.optString("codec").trim().ifBlank { "MP3" }
                        val bitrate = obj.optInt("bitrate", 0)
                        val quality = if (bitrate > 0) "$codec ${bitrate}k" else codec
                        out.add(
                            MediaChannelItem(
                                id = "ng_radio_${obj.optString("stationuuid").take(24).ifBlank { i.toString() }}",
                                type = MediaType.RADIO,
                                title = name,
                                subtitle = "$state • Live Nigerian broadcast ($quality)",
                                scheduleOrTag = "LIVE NG • $quality",
                                category = tags.take(20),
                                streamUrl = resolved,
                                imageResId = R.drawable.img_music_lounge,
                                durationOrSlot = "Nigeria Live"
                            )
                        )
                        if (out.size >= 12) break
                    }
                    out
                }
            }.getOrDefault(emptyList())
            if (result.isNotEmpty()) return@withContext result
        }
        emptyList()
    }

    private fun weatherCodeToLabel(code: Int): String = when (code) {
        0 -> "Clear sky"
        1, 2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55, 56, 57 -> "Light drizzle"
        61, 63, 65, 66, 67 -> "Rain"
        80, 81, 82 -> "Rain showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Mixed conditions"
    }

    private companion object {
        const val USER_AGENT = "VikisMediaHouse/25.0 (Android)"
    }
}
