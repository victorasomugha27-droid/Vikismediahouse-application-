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

data class CachedMatchesResult(
    val matches: List<SportyMatchItem>,
    val lastUpdatedMs: Long,
    val note: String
)

data class LeagueTeamSummary(
    val teamId: String,
    val rawId: String,
    val name: String,
    val abbr: String,
    val location: String,
    val logoUrl: String?,
    val colorHex: String,
    val leagueCode: String
)

class SportyTvRepository(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    private val cacheFile = File(context.applicationContext.filesDir, CACHE_FILENAME)
    private val tablesCacheDir = File(context.applicationContext.filesDir, "tables_cache").apply {
        mkdirs()
    }
    private val liveScoreRepository = LiveScoreRepository(client)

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
                val sport = runCatching {
                    SportKind.valueOf(obj.optString("sport", SportKind.FOOTBALL.name))
                }.getOrDefault(SportKind.FOOTBALL)
                val eventsArr = obj.optJSONArray("keyEvents")
                val events = if (eventsArr != null) {
                    (0 until eventsArr.length()).mapNotNull { eventsArr.optString(it).takeIf(String::isNotBlank) }
                } else emptyList()
                list.add(
                    SportyMatchItem(
                        id = obj.optString("id"),
                        leagueCode = obj.optString("leagueCode"),
                        leagueName = obj.optString("leagueName"),
                        sport = sport,
                        regionGroup = obj.optString("regionGroup", "Europe"),
                        homeTeamId = obj.optString("homeTeamId"),
                        homeTeam = obj.optString("homeTeam"),
                        homeAbbr = obj.optString("homeAbbr"),
                        homeScore = obj.optString("homeScore", "0"),
                        homeLogoUrl = obj.optString("homeLogoUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                        homeRecord = obj.optString("homeRecord"),
                        awayTeamId = obj.optString("awayTeamId"),
                        awayTeam = obj.optString("awayTeam"),
                        awayAbbr = obj.optString("awayAbbr"),
                        awayScore = obj.optString("awayScore", "0"),
                        awayLogoUrl = obj.optString("awayLogoUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                        awayRecord = obj.optString("awayRecord"),
                        kickoffUtcMs = obj.optLong("kickoffUtcMs", 0L),
                        status = status,
                        statusDetail = obj.optString("statusDetail"),
                        displayClock = obj.optString("displayClock"),
                        venue = obj.optString("venue"),
                        broadcastInfo = obj.optString("broadcastInfo"),
                        matchSummaryNote = obj.optString("matchSummaryNote"),
                        keyEvents = events,
                        isTopGame = obj.optBoolean("isTopGame", false),
                        isSportyTvLeague = obj.optBoolean("isSportyTvLeague", false),
                        streamUrl = obj.optString("streamUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                        youtubeVideoId = obj.optString("youtubeVideoId").takeIf { it.isNotBlank() },
                        highlightLabel = obj.optString("highlightLabel").takeIf { it.isNotBlank() }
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
            val espnJobs = COMPETITIONS.map { comp ->
                async { fetchEspnCompetition(comp, defaultStreamUrl) }
            }
            val liveScoreJob = async {
                runCatching { liveScoreRepository.fetchLiveAndUpcomingFixtures(defaultStreamUrl) }
                    .getOrDefault(emptyList())
            }
            val combined = mutableListOf<SportyMatchItem>()
            combined.addAll(customMatches)
            combined.addAll(liveScoreJob.await())
            espnJobs.awaitAll().forEach { combined.addAll(it) }
            combined
        }

        val now = System.currentTimeMillis()
        if (fetched.isNotEmpty()) {
            val sorted = sortMatches(mergeAndDeduplicateMatches(fetched))
            val note = buildString {
                append("LiveScore.com & ESPN schedules in local time (${TimeZone.getDefault().id}).")
                if (customMatches.isNotEmpty()) {
                    append(" Custom feed active.")
                }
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

    private fun mergeAndDeduplicateMatches(items: List<SportyMatchItem>): List<SportyMatchItem> {
        val byKey = LinkedHashMap<String, SportyMatchItem>()
        val dayFmt = SimpleDateFormat("yyyyMMdd", Locale.US)

        for (item in items) {
            val normH = item.homeTeam.lowercase(Locale.US)
                .replace(Regex("\\b(fc|afc|sc|cf|ac|ud|cd|club|the|united)\\b"), "")
                .replace(Regex("[^a-z0-9]+"), "")
            val normA = item.awayTeam.lowercase(Locale.US)
                .replace(Regex("\\b(fc|afc|sc|cf|ac|ud|cd|club|the|united)\\b"), "")
                .replace(Regex("[^a-z0-9]+"), "")
            val dayKey = if (item.kickoffUtcMs > 0L) dayFmt.format(Date(item.kickoffUtcMs)) else "0"
            val dedupKey = "${item.sport.name}|$normH|$normA|$dayKey"

            val existing = byKey[dedupKey]
            if (existing == null) {
                byKey[dedupKey] = item
            } else {
                // Keep richer item (prefer live status, club badges, and ESPN numeric IDs when both have badges)
                val preferNew = when {
                    item.status == MatchStatus.LIVE && existing.status != MatchStatus.LIVE -> true
                    existing.status == MatchStatus.LIVE && item.status != MatchStatus.LIVE -> false
                    !item.homeLogoUrl.isNullOrBlank() && existing.homeLogoUrl.isNullOrBlank() -> true
                    else -> false
                }
                if (preferNew) {
                    byKey[dedupKey] = item.copy(
                        homeLogoUrl = item.homeLogoUrl ?: existing.homeLogoUrl,
                        awayLogoUrl = item.awayLogoUrl ?: existing.awayLogoUrl
                    )
                } else {
                    byKey[dedupKey] = existing.copy(
                        homeLogoUrl = existing.homeLogoUrl ?: item.homeLogoUrl,
                        awayLogoUrl = existing.awayLogoUrl ?: item.awayLogoUrl
                    )
                }
            }
        }
        return byKey.values.toList()
    }

    suspend fun fetchTeams(comp: CompetitionInfo): List<LeagueTeamSummary> = withContext(Dispatchers.IO) {
        try {
            val url = "https://site.api.espn.com/apis/site/v2/sports/${comp.espnSportPath}/${comp.code}/teams?limit=40"
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val root = JSONObject(resp.body?.string().orEmpty())
                val arr = root.optJSONArray("sports")
                    ?.optJSONObject(0)
                    ?.optJSONArray("leagues")
                    ?.optJSONObject(0)
                    ?.optJSONArray("teams") ?: return@withContext emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val t = arr.optJSONObject(i)?.optJSONObject("team") ?: continue
                        val rawId = t.optString("id").ifBlank { continue }
                        val name = t.optString("displayName", t.optString("name")).trim()
                        if (name.isBlank()) continue
                        val logo = t.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                            ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                        add(
                            LeagueTeamSummary(
                                teamId = "${comp.code}_$rawId",
                                rawId = rawId,
                                name = name,
                                abbr = t.optString("abbreviation", name.take(3).uppercase(Locale.US)),
                                location = t.optString("location", comp.countryOrScope),
                                logoUrl = logo,
                                colorHex = t.optString("color"),
                                leagueCode = comp.code
                            )
                        )
                    }
                }.sortedBy { it.name }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchStandings(comp: CompetitionInfo): LeagueTableState = withContext(Dispatchers.IO) {
        if (!comp.supportsStandings) {
            return@withContext LeagueTableState(
                leagueCode = comp.code,
                leagueName = comp.name,
                sport = comp.sport,
                rows = emptyList(),
                note = comp.availabilityNote.ifBlank {
                    "Official standings for ${comp.name} are not provided by the free public feed."
                }
            )
        }
        val url = "https://site.api.espn.com/apis/v2/sports/${comp.espnSportPath}/${comp.code}/standings"
        try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext loadCachedStandings(comp)
                        ?: LeagueTableState(
                            leagueCode = comp.code,
                            leagueName = comp.name,
                            sport = comp.sport,
                            rows = emptyList(),
                            note = "Standings for ${comp.name} are currently unavailable from the public scoreboard feed."
                        )
                }
                val raw = resp.body?.string().orEmpty()
                val parsed = parseEspnStandings(raw, comp)
                if (parsed.isNotEmpty()) {
                    saveStandingsCache(comp.code, parsed)
                    LeagueTableState(
                        leagueCode = comp.code,
                        leagueName = comp.name,
                        sport = comp.sport,
                        rows = parsed,
                        note = if (comp.sport == SportKind.BASKETBALL) {
                            "Live NBA Eastern & Western Conference Standings (W / L / PCT / GB)."
                        } else {
                            "Live table synced via public ESPN standings (${parsed.size} teams)."
                        }
                    )
                } else {
                    loadCachedStandings(comp)
                        ?: LeagueTableState(
                            leagueCode = comp.code,
                            leagueName = comp.name,
                            sport = comp.sport,
                            rows = emptyList(),
                            note = comp.availabilityNote.ifBlank {
                                "No standings rows available for ${comp.name} right now."
                            }
                        )
                }
            }
        } catch (_: Exception) {
            loadCachedStandings(comp)
                ?: LeagueTableState(
                    leagueCode = comp.code,
                    leagueName = comp.name,
                    sport = comp.sport,
                    rows = emptyList(),
                    errorMessage = "Could not load ${comp.name} table. Check your connection and retry."
                )
        }
    }

    private fun parseEspnStandings(rawJson: String, comp: CompetitionInfo): List<LeagueStandingRow> {
        val root = JSONObject(rawJson)
        val rows = mutableListOf<LeagueStandingRow>()

        fun extractEntries(container: JSONObject, groupLabel: String) {
            val standingsObj = container.optJSONObject("standings") ?: return
            val entries = standingsObj.optJSONArray("entries") ?: return
            for (i in 0 until entries.length()) {
                val entry = entries.optJSONObject(i) ?: continue
                val team = entry.optJSONObject("team") ?: continue
                val teamId = team.optString("id").ifBlank { team.optString("abbreviation") }
                val teamName = team.optString("displayName", team.optString("name"))
                val abbr = team.optString("abbreviation", teamName.take(3).uppercase(Locale.US))
                val logo = team.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                    ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }

                val statsMap = HashMap<String, String>()
                val statsArr = entry.optJSONArray("stats")
                if (statsArr != null) {
                    for (s in 0 until statsArr.length()) {
                        val st = statsArr.optJSONObject(s) ?: continue
                        val name = st.optString("name")
                        val display = st.optString("displayValue", st.optString("value"))
                        if (name.isNotBlank()) statsMap[name] = display
                    }
                }

                if (comp.sport == SportKind.BASKETBALL) {
                    val rank = statsMap["playoffSeed"]?.toIntOrNull() ?: (i + 1)
                    rows.add(
                        LeagueStandingRow(
                            rank = rank,
                            teamId = "${comp.code}_$teamId",
                            teamName = teamName,
                            teamAbbr = abbr,
                            logoUrl = logo,
                            played = statsMap["differential"] ?: statsMap["gamesPlayed"] ?: "-",
                            wins = statsMap["wins"] ?: "0",
                            draws = "-",
                            losses = statsMap["losses"] ?: "0",
                            goalDiffOrPct = statsMap["winPercent"] ?: "-",
                            pointsOrGb = statsMap["gamesBehind"] ?: "-",
                            groupLabel = groupLabel
                        )
                    )
                } else {
                    val rank = statsMap["rank"]?.toIntOrNull() ?: (i + 1)
                    rows.add(
                        LeagueStandingRow(
                            rank = rank,
                            teamId = "${comp.code}_$teamId",
                            teamName = teamName,
                            teamAbbr = abbr,
                            logoUrl = logo,
                            played = statsMap["gamesPlayed"] ?: "0",
                            wins = statsMap["wins"] ?: "0",
                            draws = statsMap["ties"] ?: "0",
                            losses = statsMap["losses"] ?: "0",
                            goalDiffOrPct = statsMap["pointDifferential"] ?: "0",
                            pointsOrGb = statsMap["points"] ?: "0",
                            groupLabel = groupLabel
                        )
                    )
                }
            }
        }

        val children = root.optJSONArray("children")
        if (children != null && children.length() > 0) {
            for (c in 0 until children.length()) {
                val child = children.optJSONObject(c) ?: continue
                val label = child.optString("name", child.optString("shortName", ""))
                extractEntries(child, label)
            }
        } else {
            extractEntries(root, "")
        }

        return rows.sortedWith(compareBy<LeagueStandingRow> { it.groupLabel }.thenBy { it.rank })
    }

    private fun saveStandingsCache(code: String, rows: List<LeagueStandingRow>) {
        try {
            val arr = JSONArray()
            rows.forEach { r ->
                arr.put(
                    JSONObject().apply {
                        put("rank", r.rank)
                        put("teamId", r.teamId)
                        put("teamName", r.teamName)
                        put("teamAbbr", r.teamAbbr)
                        put("logoUrl", r.logoUrl ?: "")
                        put("played", r.played)
                        put("wins", r.wins)
                        put("draws", r.draws)
                        put("losses", r.losses)
                        put("goalDiffOrPct", r.goalDiffOrPct)
                        put("pointsOrGb", r.pointsOrGb)
                        put("groupLabel", r.groupLabel)
                    }
                )
            }
            File(tablesCacheDir, "${code.replace('.', '_')}.json").writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    private fun loadCachedStandings(comp: CompetitionInfo): LeagueTableState? {
        val f = File(tablesCacheDir, "${comp.code.replace('.', '_')}.json")
        if (!f.exists()) return null
        return try {
            val arr = JSONArray(f.readText())
            val list = (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                LeagueStandingRow(
                    rank = obj.optInt("rank", i + 1),
                    teamId = obj.optString("teamId"),
                    teamName = obj.optString("teamName"),
                    teamAbbr = obj.optString("teamAbbr"),
                    logoUrl = obj.optString("logoUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                    played = obj.optString("played"),
                    wins = obj.optString("wins"),
                    draws = obj.optString("draws"),
                    losses = obj.optString("losses"),
                    goalDiffOrPct = obj.optString("goalDiffOrPct"),
                    pointsOrGb = obj.optString("pointsOrGb"),
                    groupLabel = obj.optString("groupLabel")
                )
            }
            if (list.isEmpty()) null else LeagueTableState(
                leagueCode = comp.code,
                leagueName = comp.name,
                sport = comp.sport,
                rows = list,
                note = "Showing cached standings."
            )
        } catch (_: Exception) {
            null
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
                            statusStr.contains("FIN") || statusStr == "FT" || statusStr == "POST" || statusStr == "COMP" -> MatchStatus.FINISHED
                            else -> MatchStatus.UPCOMING
                        }
                        val sport = if (obj.optString("sport").equals("BASKETBALL", true)) {
                            SportKind.BASKETBALL
                        } else SportKind.FOOTBALL
                        val kickoff = parseIsoUtc(obj.optString("kickoffUtc", obj.optString("date", "")))
                        add(
                            SportyMatchItem(
                                id = obj.optString("id", "custom_${home}_${away}_$i"),
                                leagueCode = obj.optString("leagueCode", "sportytv"),
                                leagueName = obj.optString("league", "Sporty TV"),
                                sport = sport,
                                regionGroup = obj.optString("region", "Nigeria & Africa"),
                                homeTeamId = obj.optString("homeTeamId", home.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_")),
                                homeTeam = home,
                                homeAbbr = obj.optString("homeAbbr", home.take(3).uppercase(Locale.US)),
                                homeScore = obj.optString("homeScore", "0"),
                                homeLogoUrl = obj.optString("homeLogo").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                                awayTeamId = obj.optString("awayTeamId", away.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_")),
                                awayTeam = away,
                                awayAbbr = obj.optString("awayAbbr", away.take(3).uppercase(Locale.US)),
                                awayScore = obj.optString("awayScore", "0"),
                                awayLogoUrl = obj.optString("awayLogo").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                                kickoffUtcMs = kickoff,
                                status = status,
                                statusDetail = obj.optString("statusDetail", status.label),
                                displayClock = obj.optString("clock", ""),
                                venue = obj.optString("venue", ""),
                                broadcastInfo = obj.optString("broadcast", ""),
                                matchSummaryNote = obj.optString("summary", ""),
                                isTopGame = obj.optBoolean("isTopGame", true),
                                isSportyTvLeague = true,
                                streamUrl = obj.optString("streamUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) } ?: defaultStreamUrl,
                                youtubeVideoId = obj.optString("youtubeVideoId").takeIf { it.isNotBlank() },
                                highlightLabel = obj.optString("highlightLabel").takeIf { it.isNotBlank() }
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchEspnCompetition(comp: CompetitionInfo, defaultStreamUrl: String?): List<SportyMatchItem> {
        return try {
            val req = Request.Builder()
                .url("https://site.api.espn.com/apis/site/v2/sports/${comp.espnSportPath}/${comp.code}/scoreboard")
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
                    ?.takeIf { it.isNotBlank() } ?: comp.name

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
                        val compObj = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
                        val venue = compObj.optJSONObject("venue")?.optString("fullName").orEmpty()

                        val broadcasts = compObj.optJSONArray("broadcasts")
                        val broadcastInfo = buildList {
                            if (broadcasts != null) {
                                for (b in 0 until broadcasts.length()) {
                                    val names = broadcasts.optJSONObject(b)?.optJSONArray("names") ?: continue
                                    for (n in 0 until names.length()) {
                                        names.optString(n).takeIf(String::isNotBlank)?.let(::add)
                                    }
                                }
                            }
                        }.distinct().take(3).joinToString(", ")

                        val headlines = compObj.optJSONArray("headlines")
                        val summaryNote = headlines?.optJSONObject(0)?.optString("shortLinkText")
                            ?.takeIf { it.isNotBlank() }
                            ?: headlines?.optJSONObject(0)?.optString("description").orEmpty()

                        val keyEvents = buildList {
                            val details = compObj.optJSONArray("details")
                            if (details != null) {
                                for (d in 0 until details.length().coerceAtMost(8)) {
                                    val det = details.optJSONObject(d) ?: continue
                                    val typeTxt = det.optJSONObject("type")?.optString("text").orEmpty()
                                    val clk = det.optJSONObject("clock")?.optString("displayValue").orEmpty()
                                    val athlete = det.optJSONArray("athletesInvolved")
                                        ?.optJSONObject(0)?.optString("shortName").orEmpty()
                                    val line = listOf(clk, athlete, typeTxt).filter { it.isNotBlank() }.joinToString(" • ")
                                    if (line.isNotBlank()) add(line)
                                }
                            }
                        }

                        val competitors = compObj.optJSONArray("competitors") ?: continue
                        var homeId = ""
                        var homeTeam = ""
                        var homeAbbr = ""
                        var homeScore = "0"
                        var homeLogo: String? = null
                        var homeRec = ""
                        var awayId = ""
                        var awayTeam = ""
                        var awayAbbr = ""
                        var awayScore = "0"
                        var awayLogo: String? = null
                        var awayRec = ""

                        for (j in 0 until competitors.length()) {
                            val c = competitors.optJSONObject(j) ?: continue
                            val teamObj = c.optJSONObject("team") ?: continue
                            val side = c.optString("homeAway")
                            val tId = teamObj.optString("id")
                            val name = teamObj.optString("displayName")
                            val abbr = teamObj.optString("abbreviation", name.take(3).uppercase(Locale.US))
                            val score = c.optString("score", "0")
                            val logo = teamObj.optString("logo").takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                            val rec = c.optJSONArray("records")?.optJSONObject(0)?.optString("summary").orEmpty()
                            if (side == "home") {
                                homeId = "${comp.code}_$tId"
                                homeTeam = name
                                homeAbbr = abbr
                                homeScore = score
                                homeLogo = logo
                                homeRec = rec
                            } else {
                                awayId = "${comp.code}_$tId"
                                awayTeam = name
                                awayAbbr = abbr
                                awayScore = score
                                awayLogo = logo
                                awayRec = rec
                            }
                        }

                        if (homeTeam.isBlank() || awayTeam.isBlank()) continue
                        val isMarquee = matchStatus == MatchStatus.LIVE ||
                            comp.code in setOf("uefa.champions", "eng.1", "esp.1", "ksa.1", "nba", "nga.1", "caf.nations")

                        add(
                            SportyMatchItem(
                                id = "${comp.code}_$id",
                                leagueCode = comp.code,
                                leagueName = leagueName,
                                sport = comp.sport,
                                regionGroup = comp.regionGroup,
                                homeTeamId = homeId,
                                homeTeam = homeTeam,
                                homeAbbr = homeAbbr,
                                homeScore = homeScore,
                                homeLogoUrl = homeLogo,
                                homeRecord = homeRec,
                                awayTeamId = awayId,
                                awayTeam = awayTeam,
                                awayAbbr = awayAbbr,
                                awayScore = awayScore,
                                awayLogoUrl = awayLogo,
                                awayRecord = awayRec,
                                kickoffUtcMs = kickoffMs,
                                status = matchStatus,
                                statusDetail = shortDetail.ifBlank { matchStatus.label },
                                displayClock = displayClock,
                                venue = venue,
                                broadcastInfo = broadcastInfo,
                                matchSummaryNote = summaryNote,
                                keyEvents = keyEvents,
                                isTopGame = isMarquee && i < 2,
                                isSportyTvLeague = comp.isSportyTvLeague,
                                streamUrl = if (comp.isSportyTvLeague) defaultStreamUrl else null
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
                        put("sport", m.sport.name)
                        put("regionGroup", m.regionGroup)
                        put("homeTeamId", m.homeTeamId)
                        put("homeTeam", m.homeTeam)
                        put("homeAbbr", m.homeAbbr)
                        put("homeScore", m.homeScore)
                        put("homeLogoUrl", m.homeLogoUrl ?: "")
                        put("homeRecord", m.homeRecord)
                        put("awayTeamId", m.awayTeamId)
                        put("awayTeam", m.awayTeam)
                        put("awayAbbr", m.awayAbbr)
                        put("awayScore", m.awayScore)
                        put("awayLogoUrl", m.awayLogoUrl ?: "")
                        put("awayRecord", m.awayRecord)
                        put("kickoffUtcMs", m.kickoffUtcMs)
                        put("status", m.status.name)
                        put("statusDetail", m.statusDetail)
                        put("displayClock", m.displayClock)
                        put("venue", m.venue)
                        put("broadcastInfo", m.broadcastInfo)
                        put("matchSummaryNote", m.matchSummaryNote)
                        put("keyEvents", JSONArray(m.keyEvents))
                        put("isTopGame", m.isTopGame)
                        put("isSportyTvLeague", m.isSportyTvLeague)
                        put("streamUrl", m.streamUrl ?: "")
                        put("youtubeVideoId", m.youtubeVideoId ?: "")
                        put("highlightLabel", m.highlightLabel ?: "")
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
        }
    }

    companion object {
        private const val CACHE_FILENAME = "sports_matches_cache.json"
        private const val USER_AGENT = "VikisMediaHouseApp/5.0 (https://vikis-media-house-2cf.pages.dev)"

        val COMPETITIONS: List<CompetitionInfo> = listOf(
            // Nigeria & Africa (ALL LIVE TABLES VERIFIED!)
            CompetitionInfo(
                code = "nga.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Nigeria Premier Football League (NPFL)",
                shortName = "NPFL",
                regionGroup = "Nigeria & Africa",
                countryOrScope = "Nigeria",
                isSportyTvLeague = true,
                supportsStandings = true
            ),
            CompetitionInfo(
                code = "caf.nations",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Africa Cup of Nations (AFCON)",
                shortName = "AFCON",
                regionGroup = "Nigeria & Africa",
                countryOrScope = "Africa",
                supportsStandings = true
            ),
            CompetitionInfo(
                code = "caf.champions",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "CAF Champions League",
                shortName = "CAF CL",
                regionGroup = "Nigeria & Africa",
                countryOrScope = "Africa",
                supportsStandings = true
            ),
            // Major European Leagues (ALL LIVE TABLES VERIFIED!)
            CompetitionInfo(
                code = "eng.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "English Premier League",
                shortName = "Premier League",
                regionGroup = "Europe",
                countryOrScope = "England"
            ),
            CompetitionInfo(
                code = "eng.2",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "EFL Championship",
                shortName = "Championship",
                regionGroup = "Europe",
                countryOrScope = "England"
            ),
            CompetitionInfo(
                code = "esp.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "La Liga",
                shortName = "La Liga",
                regionGroup = "Europe",
                countryOrScope = "Spain"
            ),
            CompetitionInfo(
                code = "ita.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Serie A",
                shortName = "Serie A",
                regionGroup = "Europe",
                countryOrScope = "Italy"
            ),
            CompetitionInfo(
                code = "ger.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Bundesliga",
                shortName = "Bundesliga",
                regionGroup = "Europe",
                countryOrScope = "Germany"
            ),
            CompetitionInfo(
                code = "fra.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Ligue 1",
                shortName = "Ligue 1",
                regionGroup = "Europe",
                countryOrScope = "France"
            ),
            CompetitionInfo(
                code = "uefa.champions",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "UEFA Champions League",
                shortName = "UCL",
                regionGroup = "Europe",
                countryOrScope = "Europe",
                supportsStandings = true
            ),
            CompetitionInfo(
                code = "uefa.europa",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "UEFA Europa League",
                shortName = "UEL",
                regionGroup = "Europe",
                countryOrScope = "Europe",
                supportsStandings = true
            ),
            CompetitionInfo(
                code = "bel.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Belgian Pro League",
                shortName = "Belgium",
                regionGroup = "Europe",
                countryOrScope = "Belgium • Sporty TV",
                isSportyTvLeague = true
            ),
            CompetitionInfo(
                code = "ned.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Dutch Eredivisie",
                shortName = "Eredivisie",
                regionGroup = "Europe",
                countryOrScope = "Netherlands"
            ),
            CompetitionInfo(
                code = "por.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Primeira Liga",
                shortName = "Portugal",
                regionGroup = "Europe",
                countryOrScope = "Portugal"
            ),
            CompetitionInfo(
                code = "tur.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Turkish Süper Lig",
                shortName = "Süper Lig",
                regionGroup = "Europe",
                countryOrScope = "Turkey"
            ),
            // Saudi Arabia
            CompetitionInfo(
                code = "ksa.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Saudi Pro League",
                shortName = "Saudi Pro",
                regionGroup = "Saudi Arabia",
                countryOrScope = "Saudi Arabia"
            ),
            // Basketball (Eastern & Western Conferences — 30 teams!)
            CompetitionInfo(
                code = "nba",
                espnSportPath = "basketball",
                sport = SportKind.BASKETBALL,
                name = "NBA (Eastern & Western Conferences)",
                shortName = "NBA",
                regionGroup = "Basketball",
                countryOrScope = "USA • Global",
                supportsStandings = true
            ),
            // Other Major Competitions
            CompetitionInfo(
                code = "jpn.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "J1 League",
                shortName = "J1 League",
                regionGroup = "World",
                countryOrScope = "Japan • Sporty TV",
                isSportyTvLeague = true
            ),
            CompetitionInfo(
                code = "usa.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Major League Soccer (MLS)",
                shortName = "MLS",
                regionGroup = "World",
                countryOrScope = "USA & Canada"
            )
        )

        private fun sortMatches(list: List<SportyMatchItem>): List<SportyMatchItem> {
            return list.sortedWith(
                compareBy<SportyMatchItem> {
                    when (it.status) {
                        MatchStatus.LIVE -> 0
                        MatchStatus.UPCOMING -> 1
                        MatchStatus.FINISHED -> 2
                    }
                }
                    .thenByDescending { it.isTopGame }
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
