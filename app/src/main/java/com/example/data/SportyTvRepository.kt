package com.example.data

import android.content.Context
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

private data class LeagueFeed(
    val code: String,
    val label: String,
    val isSportyTvLeague: Boolean
)

data class CachedMatchesResult(
    val matches: List<SportyMatchItem>,
    val lastUpdatedMs: Long,
    val note: String
)

class SportyTvRepository(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    private val cacheFile = File(context.applicationContext.filesDir, CACHE_FILENAME)

    private val leagueFeeds = listOf(
        LeagueFeed("bel.1", "Belgian Pro League", isSportyTvLeague = true),
        LeagueFeed("jpn.1", "J1 League", isSportyTvLeague = true),
        LeagueFeed("eng.1", "Premier League", isSportyTvLeague = false),
        LeagueFeed("esp.1", "La Liga", isSportyTvLeague = false),
        LeagueFeed("ita.1", "Serie A", isSportyTvLeague = false),
        LeagueFeed("ger.1", "Bundesliga", isSportyTvLeague = false),
        LeagueFeed("fra.1", "Ligue 1", isSportyTvLeague = false),
        LeagueFeed("uefa.champions", "UEFA Champions League", isSportyTvLeague = false),
        LeagueFeed("caf.nations", "Africa Cup of Nations", isSportyTvLeague = false)
    )

    suspend fun loadCached(): CachedMatchesResult = withContext(Dispatchers.IO) {
        if (!cacheFile.exists()) {
            return@withContext CachedMatchesResult(emptyList(), 0L, "")
        }
        try {
            val root = JSONObject(cacheFile.readText())
            val ts = root.optLong("lastUpdatedMs", 0L)
            val note = root.optString("note", "")
            val arr = root.optJSONArray("matches") ?: JSONArray()
            val list = ArrayList<SportyMatchItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val status = runCatching {
                    MatchStatus.valueOf(obj.optString("status", MatchStatus.UPCOMING.name))
                }.getOrDefault(MatchStatus.UPCOMING)
                list.add(
                    SportyMatchItem(
                        id = obj.optString("id"),
                        leagueCode = obj.optString("leagueCode"),
                        leagueName = obj.optString("leagueName"),
                        homeTeam = obj.optString("homeTeam"),
                        homeAbbr = obj.optString("homeAbbr"),
                        homeScore = obj.optString("homeScore", "0"),
                        homeLogoUrl = obj.optString("homeLogoUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                        awayTeam = obj.optString("awayTeam"),
                        awayAbbr = obj.optString("awayAbbr"),
                        awayScore = obj.optString("awayScore", "0"),
                        awayLogoUrl = obj.optString("awayLogoUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                        kickoffUtcMs = obj.optLong("kickoffUtcMs", 0L),
                        status = status,
                        statusDetail = obj.optString("statusDetail"),
                        displayClock = obj.optString("displayClock"),
                        venue = obj.optString("venue"),
                        isSportyTvLeague = obj.optBoolean("isSportyTvLeague", false),
                        streamUrl = obj.optString("streamUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                        youtubeVideoId = obj.optString("youtubeVideoId").takeIf { it.isNotBlank() }
                    )
                )
            }
            CachedMatchesResult(sortMatches(list), ts, note)
        } catch (_: Exception) {
            CachedMatchesResult(emptyList(), 0L, "")
        }
    }

    suspend fun syncMatches(): CachedMatchesResult = withContext(Dispatchers.IO) {
        val customUrl = BuildConfig.SPORTY_TV_SCHEDULE_URL.trim()
        val defaultStreamUrl = BuildConfig.SPORTY_TV_STREAM_URL.trim()
            .takeIf { LiveNewsRepository.isSafeHttpUrl(it) }

        val customMatches = if (LiveNewsRepository.isSafeHttpUrl(customUrl)) {
            fetchCustomSchedule(customUrl, defaultStreamUrl)
        } else {
            emptyList()
        }

        val fetched = coroutineScope {
            val jobs = leagueFeeds.map { feed ->
                async { fetchEspnLeague(feed, defaultStreamUrl) }
            }
            val combined = mutableListOf<SportyMatchItem>()
            combined.addAll(customMatches)
            jobs.awaitAll().forEach { combined.addAll(it) }
            combined
        }

        val now = System.currentTimeMillis()
        if (fetched.isNotEmpty()) {
            val sorted = sortMatches(fetched.distinctBy { it.id })
            val note = if (customMatches.isNotEmpty()) {
                "Synced from configured Sporty TV feed and live football scoreboards."
            } else {
                "Live football schedules synced in your local timezone (${TimeZone.getDefault().id}). Starred leagues indicate competitions commonly carried on Sporty TV free-to-air."
            }
            saveCache(sorted, now, note)
            CachedMatchesResult(sorted, now, note)
        } else {
            val cached = loadCached()
            if (cached.matches.isNotEmpty()) {
                cached
            } else {
                throw IllegalStateException("Unable to load match schedules right now. Pull down or tap Retry to refresh.")
            }
        }
    }

    private fun fetchCustomSchedule(url: String, defaultStreamUrl: String?): List<SportyMatchItem> {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val raw = resp.body?.string().orEmpty()
                val arr = if (raw.trimStart().startsWith("[")) {
                    JSONArray(raw)
                } else {
                    JSONObject(raw).optJSONArray("matches") ?: JSONArray()
                }
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val home = obj.optString("homeTeam").trim()
                        val away = obj.optString("awayTeam").trim()
                        if (home.isEmpty() || away.isEmpty()) continue
                        val statusStr = obj.optString("status", "UPCOMING").uppercase(Locale.US)
                        val status = when {
                            statusStr.contains("LIVE") || statusStr == "IN" -> MatchStatus.LIVE
                            statusStr.contains("FIN") || statusStr == "FT" || statusStr == "POST" -> MatchStatus.FINISHED
                            else -> MatchStatus.UPCOMING
                        }
                        val kickoff = parseIsoUtc(obj.optString("kickoffUtc", obj.optString("date", "")))
                        add(
                            SportyMatchItem(
                                id = obj.optString("id", "custom_${home}_${away}_$i"),
                                leagueCode = "sportytv",
                                leagueName = obj.optString("league", "Sporty TV"),
                                homeTeam = home,
                                homeAbbr = obj.optString("homeAbbr", home.take(3).uppercase(Locale.US)),
                                homeScore = obj.optString("homeScore", "0"),
                                homeLogoUrl = obj.optString("homeLogo").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                                awayTeam = away,
                                awayAbbr = obj.optString("awayAbbr", away.take(3).uppercase(Locale.US)),
                                awayScore = obj.optString("awayScore", "0"),
                                awayLogoUrl = obj.optString("awayLogo").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                                kickoffUtcMs = kickoff,
                                status = status,
                                statusDetail = obj.optString("statusDetail", status.label),
                                displayClock = obj.optString("clock", ""),
                                venue = obj.optString("venue", ""),
                                isSportyTvLeague = true,
                                streamUrl = obj.optString("streamUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) } ?: defaultStreamUrl,
                                youtubeVideoId = obj.optString("youtubeVideoId").takeIf { it.isNotBlank() }
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchEspnLeague(feed: LeagueFeed, defaultStreamUrl: String?): List<SportyMatchItem> {
        return try {
            val req = Request.Builder()
                .url("https://site.api.espn.com/apis/site/v2/sports/soccer/${feed.code}/scoreboard")
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val root = JSONObject(resp.body?.string().orEmpty())
                val events = root.optJSONArray("events") ?: return emptyList()
                val leagueName = root.optJSONArray("leagues")
                    ?.optJSONObject(0)
                    ?.optString("name")
                    ?.takeIf { it.isNotBlank() } ?: feed.label

                buildList {
                    for (i in 0 until events.length()) {
                        val ev = events.optJSONObject(i) ?: continue
                        val id = ev.optString("id").ifBlank { continue }
                        val kickoffMs = parseIsoUtc(ev.optString("date"))
                        val statusObj = ev.optJSONObject("status")
                        val statusType = statusObj?.optJSONObject("type")
                        val state = statusType?.optString("state", "pre").orEmpty()
                        val matchStatus = when (state.lowercase(Locale.US)) {
                            "in" -> MatchStatus.LIVE
                            "post" -> MatchStatus.FINISHED
                            else -> MatchStatus.UPCOMING
                        }
                        val displayClock = statusObj?.optString("displayClock").orEmpty()
                        val shortDetail = statusType?.optString("shortDetail").orEmpty()
                        val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
                        val venue = comp.optJSONObject("venue")?.optString("fullName").orEmpty()
                        val competitors = comp.optJSONArray("competitors") ?: continue

                        var homeTeam = ""
                        var homeAbbr = ""
                        var homeScore = "0"
                        var homeLogo: String? = null
                        var awayTeam = ""
                        var awayAbbr = ""
                        var awayScore = "0"
                        var awayLogo: String? = null

                        for (j in 0 until competitors.length()) {
                            val c = competitors.optJSONObject(j) ?: continue
                            val teamObj = c.optJSONObject("team") ?: continue
                            val side = c.optString("homeAway")
                            val name = teamObj.optString("displayName")
                            val abbr = teamObj.optString("abbreviation", name.take(3).uppercase(Locale.US))
                            val score = c.optString("score", "0")
                            val logo = teamObj.optString("logo").takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                            if (side == "home") {
                                homeTeam = name
                                homeAbbr = abbr
                                homeScore = score
                                homeLogo = logo
                            } else {
                                awayTeam = name
                                awayAbbr = abbr
                                awayScore = score
                                awayLogo = logo
                            }
                        }

                        if (homeTeam.isBlank() || awayTeam.isBlank()) continue
                        add(
                            SportyMatchItem(
                                id = "${feed.code}_$id",
                                leagueCode = feed.code,
                                leagueName = leagueName,
                                homeTeam = homeTeam,
                                homeAbbr = homeAbbr,
                                homeScore = homeScore,
                                homeLogoUrl = homeLogo,
                                awayTeam = awayTeam,
                                awayAbbr = awayAbbr,
                                awayScore = awayScore,
                                awayLogoUrl = awayLogo,
                                kickoffUtcMs = kickoffMs,
                                status = matchStatus,
                                statusDetail = shortDetail.ifBlank { matchStatus.label },
                                displayClock = displayClock,
                                venue = venue,
                                isSportyTvLeague = feed.isSportyTvLeague,
                                streamUrl = if (feed.isSportyTvLeague) defaultStreamUrl else null
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCache(matches: List<SportyMatchItem>, timestampMs: Long, note: String) {
        try {
            val arr = JSONArray()
            matches.forEach { m ->
                arr.put(
                    JSONObject().apply {
                        put("id", m.id)
                        put("leagueCode", m.leagueCode)
                        put("leagueName", m.leagueName)
                        put("homeTeam", m.homeTeam)
                        put("homeAbbr", m.homeAbbr)
                        put("homeScore", m.homeScore)
                        put("homeLogoUrl", m.homeLogoUrl ?: "")
                        put("awayTeam", m.awayTeam)
                        put("awayAbbr", m.awayAbbr)
                        put("awayScore", m.awayScore)
                        put("awayLogoUrl", m.awayLogoUrl ?: "")
                        put("kickoffUtcMs", m.kickoffUtcMs)
                        put("status", m.status.name)
                        put("statusDetail", m.statusDetail)
                        put("displayClock", m.displayClock)
                        put("venue", m.venue)
                        put("isSportyTvLeague", m.isSportyTvLeague)
                        put("streamUrl", m.streamUrl ?: "")
                        put("youtubeVideoId", m.youtubeVideoId ?: "")
                    }
                )
            }
            val root = JSONObject().apply {
                put("lastUpdatedMs", timestampMs)
                put("note", note)
                put("matches", arr)
            }
            cacheFile.writeText(root.toString())
        } catch (_: Exception) {
            // Ignore cache write errors gracefully
        }
    }

    companion object {
        private const val CACHE_FILENAME = "sporty_matches_cache.json"
        private const val USER_AGENT = "VikisMediaHouseApp/4.0 (https://vikis-media-house-2cf.pages.dev)"

        private fun sortMatches(list: List<SportyMatchItem>): List<SportyMatchItem> {
            return list.sortedWith(
                compareBy<SportyMatchItem> {
                    when (it.status) {
                        MatchStatus.LIVE -> 0
                        MatchStatus.UPCOMING -> 1
                        MatchStatus.FINISHED -> 2
                    }
                }
                    .thenByDescending { it.isSportyTvLeague }
                    .thenBy { it.kickoffUtcMs }
            )
        }

        private fun parseIsoUtc(raw: String): Long {
            if (raw.isBlank()) return 0L
            val patterns = listOf(
                "yyyy-MM-dd'T'HH:mm'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ssXXX"
            )
            for (pattern in patterns) {
                try {
                    val sdf = SimpleDateFormat(pattern, Locale.US)
                    if (pattern.endsWith("'Z'")) {
                        sdf.timeZone = TimeZone.getTimeZone("UTC")
                    }
                    val d = sdf.parse(raw.trim())
                    if (d != null) return d.time
                } catch (_: Exception) {
                }
            }
            return 0L
        }

        fun formatLocalDateTime(utcMs: Long): String {
            if (utcMs <= 0L) return "Time TBA"
            val fmt = SimpleDateFormat("EEE, MMM d • h:mm a z", Locale.getDefault())
            fmt.timeZone = TimeZone.getDefault()
            return fmt.format(Date(utcMs))
        }

        fun isTodayLocal(utcMs: Long): Boolean {
            if (utcMs <= 0L) return false
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply { timeInMillis = utcMs }
            return now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
        }
    }
}
