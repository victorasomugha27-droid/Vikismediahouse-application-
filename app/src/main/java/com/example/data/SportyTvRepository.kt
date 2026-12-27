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
    private val appContext = context.applicationContext
    private val cacheFile = File(appContext.filesDir, CACHE_FILENAME)
    private val tablesCacheDir = File(appContext.filesDir, "tables_cache").apply {
        mkdirs()
    }
    private val teamsCacheDir = File(appContext.filesDir, "teams_cache").apply {
        mkdirs()
    }
    private val liveScoreRepository = LiveScoreRepository(client)
    @Volatile
    private var snapshotCache: JSONObject? = null

    private fun readSnapshot(): JSONObject? {
        snapshotCache?.let { return it }
        return synchronized(this) {
            snapshotCache ?: try {
                val raw = appContext.assets.open(SNAPSHOT_ASSET).bufferedReader().use { it.readText() }
                JSONObject(raw).also { snapshotCache = it }
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun parseMatchArray(arr: JSONArray): List<SportyMatchItem> {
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
        return sortMatches(list)
    }

    suspend fun loadCached(): CachedMatchesResult = withContext(Dispatchers.IO) {
        if (cacheFile.exists()) {
            try {
                val root = JSONObject(cacheFile.readText())
                val ts = root.optLong("lastUpdatedMs", 0L)
                val note = root.optString("note", "")
                val arr = root.optJSONArray("matches") ?: JSONArray()
                val parsed = parseMatchArray(arr)
                if (parsed.isNotEmpty()) {
                    return@withContext CachedMatchesResult(parsed, ts, note)
                }
            } catch (_: Exception) {
            }
        }
        // Instant verified LiveScore.com + ESPN snapshot so first frame is never blank
        val snap = readSnapshot()
        if (snap != null) {
            val arr = snap.optJSONArray("matches") ?: JSONArray()
            val parsed = parseMatchArray(arr)
            if (parsed.isNotEmpty()) {
                return@withContext CachedMatchesResult(
                    matches = parsed,
                    lastUpdatedMs = snap.optLong("lastUpdatedMs", 0L),
                    note = snap.optString("note", "Verified LiveScore & ESPN snapshot")
                )
            }
        }
        CachedMatchesResult(emptyList(), 0L, "")
    }

    suspend fun syncMatches(
        onPartial: ((CachedMatchesResult) -> Unit)? = null
    ): CachedMatchesResult = withContext(Dispatchers.IO) {
        val customUrl = BuildConfig.SPORTY_TV_SCHEDULE_URL.trim()
        val defaultStreamUrl = BuildConfig.SPORTY_TV_STREAM_URL.trim()
            .takeIf { LiveNewsRepository.isSafeHttpUrl(it) }

        val customMatches = if (LiveNewsRepository.isSafeHttpUrl(customUrl)) {
            fetchCustomSchedule(customUrl, defaultStreamUrl)
        } else {
            emptyList()
        }

        // Priority wave: LiveScore (soccer + NBA/basketball) + top global leagues + NPFL + NBA
        val priorityCodes = setOf("nba", "eng.1", "esp.1", "ita.1", "ger.1", "fra.1", "uefa.champions", "nga.1", "ksa.1")
        val priorityComps = COMPETITIONS.filter { it.code in priorityCodes }
        val secondaryComps = COMPETITIONS.filter { it.code !in priorityCodes }

        val accumulated = mutableListOf<SportyMatchItem>()
        accumulated.addAll(customMatches)

        val wave1 = coroutineScope {
            val liveScoreJob = async {
                runCatching { liveScoreRepository.fetchLiveAndUpcomingFixtures(defaultStreamUrl) }
                    .getOrDefault(emptyList())
            }
            val priorityJobs = priorityComps.map { comp ->
                async { fetchEspnCompetition(comp, defaultStreamUrl) }
            }
            buildList {
                addAll(liveScoreJob.await())
                priorityJobs.awaitAll().forEach { addAll(it) }
            }
        }
        accumulated.addAll(wave1)

        if (accumulated.isNotEmpty()) {
            val partialSorted = sortMatches(mergeAndDeduplicateMatches(accumulated))
            onPartial?.invoke(
                CachedMatchesResult(
                    matches = partialSorted,
                    lastUpdatedMs = System.currentTimeMillis(),
                    note = "LiveScore.com & ESPN synced — loading more world leagues..."
                )
            )
        }

        val wave2 = coroutineScope {
            val espnJobs = secondaryComps.map { comp ->
                async { fetchEspnCompetition(comp, defaultStreamUrl) }
            }
            val sportsDbExtraJobs = COMPETITIONS
                .filter { it.code in setOf("egy.1", "mar.1") }
                .map { comp ->
                    async {
                        runCatching {
                            TheSportsDbClient.fetchNextAndPastMatches(client, comp, defaultStreamUrl)
                        }.getOrDefault(emptyList())
                    }
                }
            buildList {
                espnJobs.awaitAll().forEach { addAll(it) }
                sportsDbExtraJobs.awaitAll().forEach { addAll(it) }
            }
        }
        accumulated.addAll(wave2)

        val now = System.currentTimeMillis()
        if (accumulated.isNotEmpty()) {
            val sorted = sortMatches(mergeAndDeduplicateMatches(accumulated))
            val note = buildString {
                append("LiveScore.com & ESPN worldwide schedules in local time (${TimeZone.getDefault().id}).")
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

    fun loadCachedTeams(comp: CompetitionInfo): List<LeagueTeamSummary> {
        val f = File(teamsCacheDir, "${comp.code.replace('.', '_')}.json")
        if (f.exists()) {
            runCatching { parseTeamsArray(JSONArray(f.readText()), comp.code) }
                .getOrNull()
                ?.takeIf { it.isNotEmpty() }
                ?.let { return it }
        }
        val snapArr = readSnapshot()?.optJSONObject("teams")?.optJSONArray(comp.code)
        if (snapArr != null) {
            val parsed = parseTeamsArray(snapArr, comp.code)
            if (parsed.isNotEmpty()) return parsed
        }
        return if (comp.code == "nga.1") TheSportsDbClient.fallbackNpflTeams() else emptyList()
    }

    private fun parseTeamsArray(arr: JSONArray, leagueCode: String): List<LeagueTeamSummary> {
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim()
                if (name.isBlank()) continue
                add(
                    LeagueTeamSummary(
                        teamId = obj.optString("teamId", "${leagueCode}_$i"),
                        rawId = obj.optString("rawId"),
                        name = name,
                        abbr = obj.optString("abbr", name.take(3).uppercase(Locale.US)),
                        location = obj.optString("location"),
                        logoUrl = obj.optString("logoUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                        colorHex = obj.optString("colorHex"),
                        leagueCode = obj.optString("leagueCode", leagueCode)
                    )
                )
            }
        }
    }

    private fun saveTeamsCache(code: String, teams: List<LeagueTeamSummary>) {
        try {
            val arr = JSONArray()
            teams.forEach { t ->
                arr.put(
                    JSONObject().apply {
                        put("teamId", t.teamId)
                        put("rawId", t.rawId)
                        put("name", t.name)
                        put("abbr", t.abbr)
                        put("location", t.location)
                        put("logoUrl", t.logoUrl ?: "")
                        put("colorHex", t.colorHex)
                        put("leagueCode", t.leagueCode)
                    }
                )
            }
            File(teamsCacheDir, "${code.replace('.', '_')}.json").writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    suspend fun fetchTeams(comp: CompetitionInfo): List<LeagueTeamSummary> = withContext(Dispatchers.IO) {
        val espnTeams = try {
            val url = "https://site.api.espn.com/apis/site/v2/sports/${comp.espnSportPath}/${comp.code}/teams?limit=64"
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) emptyList()
                else {
                    val root = JSONObject(resp.body?.string().orEmpty())
                    val arr = root.optJSONArray("sports")
                        ?.optJSONObject(0)
                        ?.optJSONArray("leagues")
                        ?.optJSONObject(0)
                        ?.optJSONArray("teams") ?: return@use emptyList()
                    buildList {
                        for (i in 0 until arr.length()) {
                            val t = arr.optJSONObject(i)?.optJSONObject("team") ?: continue
                            val rawId = t.optString("id").ifBlank { continue }
                            val name = t.optString("displayName", t.optString("name")).trim()
                            if (name.isBlank()) continue
                            val logo = (t.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                                ?: t.optString("logo"))
                                .takeIf { LiveNewsRepository.isSafeHttpUrl(it) && !it.contains("default-team-logo-500.png") }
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
            }
        } catch (_: Exception) {
            emptyList()
        }
        if (espnTeams.isNotEmpty()) {
            saveTeamsCache(comp.code, espnTeams)
            return@withContext espnTeams
        }
        val tsdbTeams = TheSportsDbClient.fetchTeams(client, comp)
        if (tsdbTeams.isNotEmpty()) {
            saveTeamsCache(comp.code, tsdbTeams)
            return@withContext tsdbTeams
        }
        loadCachedTeams(comp)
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
        // For Egypt PL & Morocco Botola Pro: optional API_FOOTBALL_KEY first, then zero-key TheSportsDB public feed
        if (comp.code in setOf("egy.1", "mar.1")) {
            val apiFootball = fetchApiFootballStandings(comp)
            if (apiFootball != null) {
                saveStandingsCache(comp.code, apiFootball.rows)
                return@withContext apiFootball
            }
            val tsdb = TheSportsDbClient.fetchStandings(client, comp)
            if (tsdb != null) {
                saveStandingsCache(comp.code, tsdb.rows)
                return@withContext tsdb
            }
            return@withContext loadCachedStandings(comp) ?: LeagueTableState(
                leagueCode = comp.code,
                leagueName = comp.name,
                sport = comp.sport,
                rows = emptyList(),
                note = "TheSportsDB public standings for ${comp.name} are temporarily rate-limited or unavailable. Pull to refresh, or optionally add API_FOOTBALL_KEY later."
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
                    val tsdbFallback = TheSportsDbClient.fetchStandings(client, comp)
                    if (tsdbFallback != null) {
                        saveStandingsCache(comp.code, tsdbFallback.rows)
                        return@withContext tsdbFallback
                    }
                    return@withContext loadCachedStandings(comp)
                        ?: LeagueTableState(
                            leagueCode = comp.code,
                            leagueName = comp.name,
                            sport = comp.sport,
                            rows = emptyList(),
                            note = "Standings for ${comp.name} are currently unavailable from public feeds."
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
                    val tsdbFallback = TheSportsDbClient.fetchStandings(client, comp)
                    if (tsdbFallback != null) {
                        saveStandingsCache(comp.code, tsdbFallback.rows)
                        tsdbFallback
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
            }
        } catch (_: Exception) {
            val tsdbFallback = TheSportsDbClient.fetchStandings(client, comp)
            if (tsdbFallback != null) {
                saveStandingsCache(comp.code, tsdbFallback.rows)
                tsdbFallback
            } else {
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
                    val noteObj = entry.optJSONObject("note")
                    val zoneColor = noteObj?.optString("color").orEmpty()
                    val zoneDesc = noteObj?.optString("description").orEmpty()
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
                            groupLabel = groupLabel,
                            goalsFor = statsMap["pointsFor"] ?: "0",
                            goalsAgainst = statsMap["pointsAgainst"] ?: "0",
                            form = statsMap["form"].orEmpty(),
                            zoneColorHex = zoneColor,
                            zoneLabel = zoneDesc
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
                        put("goalsFor", r.goalsFor)
                        put("goalsAgainst", r.goalsAgainst)
                        put("form", r.form)
                        put("zoneColorHex", r.zoneColorHex)
                        put("zoneLabel", r.zoneLabel)
                    }
                )
            }
            File(tablesCacheDir, "${code.replace('.', '_')}.json").writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    private fun fetchApiFootballStandings(comp: CompetitionInfo): LeagueTableState? {
        val key = BuildConfig.API_FOOTBALL_KEY.trim()
        if (key.isBlank() || key.startsWith("MY_", true)) return null
        val leagueId = when (comp.code) {
            "egy.1" -> 233
            "mar.1" -> 200
            "nga.1" -> 399
            "rsa.1" -> 288
            "caf.champions" -> 12
            "caf.confed" -> 20
            else -> return null
        }
        return try {
            val req = Request.Builder()
                .url("https://v3.football.api-sports.io/standings?league=$leagueId&season=2025")
                .header("x-apisports-key", key)
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val root = JSONObject(resp.body?.string().orEmpty())
                val standingsArr = root.optJSONArray("response")
                    ?.optJSONObject(0)
                    ?.optJSONObject("league")
                    ?.optJSONArray("standings")
                    ?.optJSONArray(0) ?: return null
                val rows = buildList {
                    for (i in 0 until standingsArr.length()) {
                        val s = standingsArr.optJSONObject(i) ?: continue
                        val team = s.optJSONObject("team") ?: continue
                        val all = s.optJSONObject("all") ?: continue
                        val goals = all.optJSONObject("goals")
                        val gf = goals?.optInt("for", 0) ?: 0
                        val ga = goals?.optInt("against", 0) ?: 0
                        val gd = s.optInt("goalsDiff", gf - ga)
                        add(
                            LeagueStandingRow(
                                rank = s.optInt("rank", i + 1),
                                teamId = "${comp.code}_${team.optInt("id")}",
                                teamName = team.optString("name"),
                                teamAbbr = team.optString("name").take(3).uppercase(Locale.US),
                                logoUrl = team.optString("logo").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                                played = all.optInt("played", 0).toString(),
                                wins = all.optInt("win", 0).toString(),
                                draws = all.optInt("draw", 0).toString(),
                                losses = all.optInt("lose", 0).toString(),
                                goalDiffOrPct = if (gd > 0) "+$gd" else gd.toString(),
                                pointsOrGb = s.optInt("points", 0).toString(),
                                goalsFor = gf.toString(),
                                goalsAgainst = ga.toString(),
                                form = s.optString("form"),
                                zoneLabel = s.optString("description")
                            )
                        )
                    }
                }
                if (rows.isEmpty()) null else LeagueTableState(
                    leagueCode = comp.code,
                    leagueName = comp.name,
                    sport = comp.sport,
                    rows = rows,
                    note = "Live standings via API-Football v3 (${rows.size} clubs)."
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    fun loadCachedStandings(comp: CompetitionInfo): LeagueTableState? {
        val f = File(tablesCacheDir, "${comp.code.replace('.', '_')}.json")
        if (f.exists()) {
            runCatching { parseStandingsCacheArray(JSONArray(f.readText())) }
                .getOrNull()
                ?.takeIf { it.isNotEmpty() }
                ?.let { list ->
                    return LeagueTableState(
                        leagueCode = comp.code,
                        leagueName = comp.name,
                        sport = comp.sport,
                        rows = list,
                        note = "Showing cached standings (${list.size} teams)."
                    )
                }
        }
        val snapArr = readSnapshot()?.optJSONObject("standings")?.optJSONArray(comp.code)
        if (snapArr != null) {
            val list = parseStandingsCacheArray(snapArr)
            if (list.isNotEmpty()) {
                return LeagueTableState(
                    leagueCode = comp.code,
                    leagueName = comp.name,
                    sport = comp.sport,
                    rows = list,
                    note = if (comp.sport == SportKind.BASKETBALL) {
                        "Verified NBA Eastern & Western Conference standings (W / L / PCT / GB)."
                    } else {
                        "Verified ESPN standings (${list.size} teams) — refreshing live..."
                    }
                )
            }
        }
        return null
    }

    private fun parseStandingsCacheArray(arr: JSONArray): List<LeagueStandingRow> {
        return (0 until arr.length()).mapNotNull { i ->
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
                groupLabel = obj.optString("groupLabel"),
                goalsFor = obj.optString("goalsFor", "0"),
                goalsAgainst = obj.optString("goalsAgainst", "0"),
                form = obj.optString("form", ""),
                zoneColorHex = obj.optString("zoneColorHex", ""),
                zoneLabel = obj.optString("zoneLabel", "")
            )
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
                            val logo = teamObj.optString("logo")
                                .ifBlank { teamObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty() }
                                .takeIf { LiveNewsRepository.isSafeHttpUrl(it) && !it.contains("default-team-logo-500.png") }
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
        private const val SNAPSHOT_ASSET = "sports_snapshot.json"
        private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        val COMPETITIONS: List<CompetitionInfo> = listOf(
            // Nigeria & Africa
            CompetitionInfo(
                code = "nga.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Nigeria Premier Football League (NPFL)",
                shortName = "NPFL",
                regionGroup = "Nigeria & Africa",
                countryOrScope = "Nigeria",
                isSportyTvLeague = true,
                supportsStandings = true,
                logoUrl = null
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
                supportsStandings = true,
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2391.png"
            ),
            CompetitionInfo(
                code = "caf.confed",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "CAF Confederation Cup",
                shortName = "CAF CC",
                regionGroup = "Nigeria & Africa",
                countryOrScope = "Africa",
                supportsStandings = true
            ),
            CompetitionInfo(
                code = "rsa.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "South African PSL",
                shortName = "SA PSL",
                regionGroup = "Nigeria & Africa",
                countryOrScope = "South Africa",
                supportsStandings = true
            ),
            CompetitionInfo(
                code = "egy.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Egyptian Premier League",
                shortName = "Egypt PL",
                regionGroup = "Nigeria & Africa",
                countryOrScope = "Egypt",
                supportsStandings = true,
                availabilityNote = "Powered by LiveScore & TheSportsDB public feeds."
            ),
            CompetitionInfo(
                code = "mar.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Moroccan Botola Pro",
                shortName = "Botola Pro",
                regionGroup = "Nigeria & Africa",
                countryOrScope = "Morocco",
                supportsStandings = true,
                availabilityNote = "Powered by LiveScore & TheSportsDB public feeds."
            ),
            // Major European Leagues
            CompetitionInfo(
                code = "eng.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "English Premier League",
                shortName = "Premier League",
                regionGroup = "Europe",
                countryOrScope = "England",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/23.png"
            ),
            CompetitionInfo(
                code = "eng.2",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "EFL Championship",
                shortName = "Championship",
                regionGroup = "Europe",
                countryOrScope = "England",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/24.png"
            ),
            CompetitionInfo(
                code = "eng.fa",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "FA Cup",
                shortName = "FA Cup",
                regionGroup = "Europe",
                countryOrScope = "England",
                supportsStandings = false,
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/40.png"
            ),
            CompetitionInfo(
                code = "esp.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "La Liga",
                shortName = "La Liga",
                regionGroup = "Europe",
                countryOrScope = "Spain",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/15.png"
            ),
            CompetitionInfo(
                code = "ita.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Serie A",
                shortName = "Serie A",
                regionGroup = "Europe",
                countryOrScope = "Italy",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/12.png"
            ),
            CompetitionInfo(
                code = "ger.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Bundesliga",
                shortName = "Bundesliga",
                regionGroup = "Europe",
                countryOrScope = "Germany",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/10.png"
            ),
            CompetitionInfo(
                code = "fra.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Ligue 1",
                shortName = "Ligue 1",
                regionGroup = "Europe",
                countryOrScope = "France",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/9.png"
            ),
            CompetitionInfo(
                code = "uefa.champions",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "UEFA Champions League",
                shortName = "UCL",
                regionGroup = "Europe",
                countryOrScope = "Europe",
                supportsStandings = true,
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2.png"
            ),
            CompetitionInfo(
                code = "uefa.europa",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "UEFA Europa League",
                shortName = "UEL",
                regionGroup = "Europe",
                countryOrScope = "Europe",
                supportsStandings = true,
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2310.png"
            ),
            CompetitionInfo(
                code = "uefa.europa.conf",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "UEFA Conference League",
                shortName = "UECL",
                regionGroup = "Europe",
                countryOrScope = "Europe",
                supportsStandings = true,
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/20296.png"
            ),
            CompetitionInfo(
                code = "bel.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Belgian Pro League",
                shortName = "Belgium",
                regionGroup = "Europe",
                countryOrScope = "Belgium • Sporty TV",
                isSportyTvLeague = true,
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/6.png"
            ),
            CompetitionInfo(
                code = "ned.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Dutch Eredivisie",
                shortName = "Eredivisie",
                regionGroup = "Europe",
                countryOrScope = "Netherlands",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/11.png"
            ),
            CompetitionInfo(
                code = "por.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Primeira Liga",
                shortName = "Portugal",
                regionGroup = "Europe",
                countryOrScope = "Portugal",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/14.png"
            ),
            CompetitionInfo(
                code = "tur.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Turkish Süper Lig",
                shortName = "Süper Lig",
                regionGroup = "Europe",
                countryOrScope = "Turkey",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/18.png"
            ),
            CompetitionInfo(
                code = "sco.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Scottish Premiership",
                shortName = "Scotland",
                regionGroup = "Europe",
                countryOrScope = "Scotland",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/45.png"
            ),
            // Saudi Arabia
            CompetitionInfo(
                code = "ksa.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Saudi Pro League",
                shortName = "Saudi Pro",
                regionGroup = "Saudi Arabia",
                countryOrScope = "Saudi Arabia",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2488.png"
            ),
            // Basketball (Eastern & Western Conferences — ALL 30 NBA teams!)
            CompetitionInfo(
                code = "nba",
                espnSportPath = "basketball",
                sport = SportKind.BASKETBALL,
                name = "NBA (Eastern & Western Conferences)",
                shortName = "NBA",
                regionGroup = "Basketball",
                countryOrScope = "USA • Global",
                supportsStandings = true,
                logoUrl = "https://a.espncdn.com/i/teamlogos/leagues/500/nba.png"
            ),
            // Worldwide Football
            CompetitionInfo(
                code = "usa.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Major League Soccer (MLS)",
                shortName = "MLS",
                regionGroup = "World",
                countryOrScope = "USA & Canada",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/19.png"
            ),
            CompetitionInfo(
                code = "mex.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Liga MX",
                shortName = "Liga MX",
                regionGroup = "World",
                countryOrScope = "Mexico",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/22.png"
            ),
            CompetitionInfo(
                code = "bra.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Brasileirão Série A",
                shortName = "Brazil A",
                regionGroup = "World",
                countryOrScope = "Brazil",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/85.png"
            ),
            CompetitionInfo(
                code = "arg.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "Argentine Liga Profesional",
                shortName = "Argentina",
                regionGroup = "World",
                countryOrScope = "Argentina",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/1.png"
            ),
            CompetitionInfo(
                code = "jpn.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "J1 League",
                shortName = "J1 League",
                regionGroup = "World",
                countryOrScope = "Japan • Sporty TV",
                isSportyTvLeague = true,
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2199.png"
            ),
            CompetitionInfo(
                code = "aus.1",
                espnSportPath = "soccer",
                sport = SportKind.FOOTBALL,
                name = "A-League Men",
                shortName = "A-League",
                regionGroup = "World",
                countryOrScope = "Australia",
                logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/1308.png"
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
