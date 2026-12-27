package com.example.data

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Zero-API-key client for TheSportsDB public v1 endpoints (key "123" — key "3" is deprecated).
 * Covers African & European standings, fixtures, and club info when ESPN does not publish a league
 * (e.g., Egyptian Premier League, Moroccan Botola Pro) or as a live fallback for NPFL.
 */
object TheSportsDbClient {
    private const val BASE_URL = "https://www.thesportsdb.com/api/v1/json/123"
    private const val USER_AGENT = "VikisMediaHouse/6.0 (Android)"

    data class SportsDbLeagueMapping(
        val leagueId: String,
        val leagueQueryName: String,
        val defaultSeason: String = "2026-2027"
    )

    private val leagueMappings = mapOf(
        "nga.1" to SportsDbLeagueMapping("4827", "Nigerian NPFL", "2026-2027"),
        "egy.1" to SportsDbLeagueMapping("4829", "Egyptian Premier League", "2026-2027"),
        "mar.1" to SportsDbLeagueMapping("4520", "Moroccan Championship", "2026-2027"),
        "eng.1" to SportsDbLeagueMapping("4328", "English Premier League", "2025-2026"),
        "esp.1" to SportsDbLeagueMapping("4335", "Spanish La Liga", "2025-2026"),
        "ita.1" to SportsDbLeagueMapping("4332", "Italian Serie A", "2025-2026"),
        "ger.1" to SportsDbLeagueMapping("4331", "German Bundesliga", "2025-2026"),
        "fra.1" to SportsDbLeagueMapping("4334", "French Ligue 1", "2025-2026")
    )

    fun hasLeague(code: String): Boolean = leagueMappings.containsKey(code)

    fun fetchStandings(client: OkHttpClient, comp: CompetitionInfo): LeagueTableState? {
        val mapping = leagueMappings[comp.code] ?: return null
        val seasonsToTry = listOf(mapping.defaultSeason, "2025-2026").distinct()
        for (season in seasonsToTry) {
            val rows = runCatching {
                val url = "$BASE_URL/lookuptable.php?l=${mapping.leagueId}&s=$season"
                val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use emptyList()
                    val body = resp.body?.string().orEmpty()
                    if (!body.trimStart().startsWith("{")) return@use emptyList()
                    parseTable(body, comp)
                }
            }.getOrDefault(emptyList())
            if (rows.isNotEmpty()) {
                return LeagueTableState(
                    leagueCode = comp.code,
                    leagueName = comp.name,
                    sport = comp.sport,
                    rows = rows,
                    note = "Live table via TheSportsDB public feed ($season • ${rows.size} clubs — no API key required)."
                )
            }
        }
        return null
    }

    fun fetchTeams(client: OkHttpClient, comp: CompetitionInfo): List<LeagueTeamSummary> {
        val mapping = leagueMappings[comp.code] ?: return emptyList()
        return runCatching {
            val encoded = URLEncoder.encode(mapping.leagueQueryName, "UTF-8")
            val url = "$BASE_URL/search_all_teams.php?l=$encoded"
            val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val body = resp.body?.string().orEmpty()
                if (!body.trimStart().startsWith("{")) return@use emptyList()
                val arr = JSONObject(body).optJSONArray("teams") ?: return@use emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val t = arr.optJSONObject(i) ?: continue
                        val rawId = t.optString("idTeam").ifBlank { continue }
                        val name = t.optString("strTeam").trim()
                        if (name.isBlank()) continue
                        val badge = t.optString("strBadge")
                            .takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                        val abbr = t.optString("strTeamShort").trim()
                            .ifBlank { name.take(3).uppercase(Locale.US) }
                        val stadium = t.optString("strStadium").trim()
                        val location = t.optString("strLocation").trim()
                            .ifBlank { stadium }
                            .ifBlank { comp.countryOrScope }
                        add(
                            LeagueTeamSummary(
                                teamId = "${comp.code}_tsdb_$rawId",
                                rawId = rawId,
                                name = name,
                                abbr = abbr,
                                location = location,
                                logoUrl = badge,
                                colorHex = "",
                                leagueCode = comp.code
                            )
                        )
                    }
                }.sortedBy { it.name }
            }
        }.getOrDefault(emptyList())
    }

    fun fetchNextAndPastMatches(
        client: OkHttpClient,
        comp: CompetitionInfo,
        defaultStreamUrl: String?
    ): List<SportyMatchItem> {
        val mapping = leagueMappings[comp.code] ?: return emptyList()
        val combined = mutableListOf<SportyMatchItem>()
        listOf("eventsnextleague.php", "eventspastleague.php").forEach { endpoint ->
            runCatching {
                val url = "$BASE_URL/$endpoint?id=${mapping.leagueId}"
                val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    val body = resp.body?.string().orEmpty()
                    if (!body.trimStart().startsWith("{")) return@use
                    val arr = JSONObject(body).optJSONArray("events") ?: return@use
                    for (i in 0 until arr.length()) {
                        val e = arr.optJSONObject(i) ?: continue
                        val id = e.optString("idEvent").ifBlank { continue }
                        val home = e.optString("strHomeTeam").trim()
                        val away = e.optString("strAwayTeam").trim()
                        if (home.isBlank() || away.isBlank()) continue
                        val hs = e.optString("intHomeScore").takeIf { it.isNotBlank() && it != "null" }.orEmpty()
                        val ascore = e.optString("intAwayScore").takeIf { it.isNotBlank() && it != "null" }.orEmpty()
                        val rawStatus = e.optString("strStatus").lowercase(Locale.US)
                        val status = when {
                            rawStatus.contains("live") || rawStatus.contains("half") || rawStatus.contains("'") -> MatchStatus.LIVE
                            hs.isNotBlank() && ascore.isNotBlank() -> MatchStatus.FINISHED
                            rawStatus.contains("ft") || rawStatus.contains("finished") -> MatchStatus.FINISHED
                            else -> MatchStatus.UPCOMING
                        }
                        val kickoffMs = parseSportsDbTimestamp(
                            e.optString("strTimestamp"),
                            e.optString("dateEvent"),
                            e.optString("strTime")
                        )
                        val videoId = YouTubeIdExtractor.extractVideoId(e.optString("strVideo"))
                        combined.add(
                            SportyMatchItem(
                                id = "tsdb_$id",
                                homeTeam = home,
                                awayTeam = away,
                                homeTeamId = "${comp.code}_tsdb_${e.optString("idHomeTeam")}",
                                awayTeamId = "${comp.code}_tsdb_${e.optString("idAwayTeam")}",
                                homeAbbr = home.take(3).uppercase(Locale.US),
                                awayAbbr = away.take(3).uppercase(Locale.US),
                                homeScore = hs,
                                awayScore = ascore,
                                homeLogoUrl = e.optString("strHomeTeamBadge").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                                awayLogoUrl = e.optString("strAwayTeamBadge").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                                leagueCode = comp.code,
                                leagueName = comp.name,
                                regionGroup = comp.regionGroup,
                                sport = comp.sport,
                                kickoffUtcMs = kickoffMs,
                                status = status,
                                statusDetail = when (status) {
                                    MatchStatus.FINISHED -> "FT"
                                    MatchStatus.LIVE -> e.optString("strStatus", "LIVE")
                                    MatchStatus.UPCOMING -> "Scheduled"
                                },
                                venue = e.optString("strVenue"),
                                streamUrl = defaultStreamUrl,
                                youtubeVideoId = videoId,
                                highlightLabel = if (videoId != null) "$home vs $away Highlights" else null,
                                broadcastInfo = "TheSportsDB Public Feed"
                            )
                        )
                    }
                }
            }
        }
        return combined
    }

    /**
     * Minimal verified NPFL clubs fallback used ONLY when both ESPN & TheSportsDB are unreachable
     * and no cached table exists locally. Never fabricates live scores.
     */
    fun fallbackNpflTeams(): List<LeagueTeamSummary> {
        val clubs = listOf(
            Triple("enyimba", "Enyimba FC", "ENY • Aba, Abia State"),
            Triple("abia_warriors", "Abia Warriors", "ABI • Umuahia, Abia State"),
            Triple("rivers_united", "Rivers United", "RIV • Port Harcourt"),
            Triple("rangers", "Rangers International", "RAN • Enugu"),
            Triple("remo_stars", "Remo Stars", "REM • Ikenne"),
            Triple("shooting_stars", "Shooting Stars SC", "3SC • Ibadan"),
            Triple("kano_pillars", "Kano Pillars", "KAN • Kano"),
            Triple("bendel", "Bendel Insurance", "BEN • Benin City"),
            Triple("ikorodu", "Ikorodu City", "IKC • Lagos"),
            Triple("plateau", "Plateau United", "PLA • Jos")
        )
        return clubs.map { (slug, name, meta) ->
            val parts = meta.split(" • ")
            LeagueTeamSummary(
                teamId = "nga.1_offline_$slug",
                rawId = slug,
                name = name,
                abbr = parts[0],
                location = parts.getOrElse(1) { "Nigeria" },
                logoUrl = null,
                colorHex = "",
                leagueCode = "nga.1"
            )
        }
    }

    private fun parseTable(rawJson: String, comp: CompetitionInfo): List<LeagueStandingRow> {
        val arr = JSONObject(rawJson).optJSONArray("table") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val r = arr.optJSONObject(i) ?: continue
                val teamName = r.optString("strTeam").trim()
                if (teamName.isBlank()) continue
                val rawDesc = r.optString("strDescription")
                val zoneColor = when {
                    rawDesc.contains("relegat", true) -> "#D32F2F"
                    rawDesc.contains("promotion", true) || rawDesc.contains("champions", true) -> "#1B5E20"
                    rawDesc.contains("confed", true) || rawDesc.contains("europa", true) -> "#1976D2"
                    else -> ""
                }
                val gd = r.optString("intGoalDifference", "0")
                val gdDisplay = if (gd.toIntOrNull()?.let { it > 0 } == true && !gd.startsWith("+")) "+$gd" else gd
                add(
                    LeagueStandingRow(
                        rank = r.optInt("intRank", i + 1),
                        teamId = "${comp.code}_tsdb_${r.optString("idTeam")}",
                        teamName = teamName,
                        teamAbbr = teamName.take(3).uppercase(Locale.US),
                        logoUrl = r.optString("strBadge").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                        played = r.optString("intPlayed", "0"),
                        wins = r.optString("intWin", "0"),
                        draws = r.optString("intDraw", "0"),
                        losses = r.optString("intLoss", "0"),
                        goalDiffOrPct = gdDisplay,
                        pointsOrGb = r.optString("intPoints", "0"),
                        groupLabel = r.optString("strGroup").ifBlank { comp.name },
                        goalsFor = r.optString("intGoalsFor", "0"),
                        goalsAgainst = r.optString("intGoalsAgainst", "0"),
                        form = r.optString("strForm").trim(),
                        zoneColorHex = zoneColor,
                        zoneLabel = rawDesc
                    )
                )
            }
        }
    }

    private fun parseSportsDbTimestamp(timestamp: String, date: String, time: String): Long {
        val candidates = listOfNotNull(
            timestamp.takeIf { it.isNotBlank() && it != "null" },
            if (date.isNotBlank()) "${date}T${time.ifBlank { "15:00:00" }}" else null
        )
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss"
        )
        for (raw in candidates) {
            for (p in patterns) {
                runCatching {
                    val sdf = SimpleDateFormat(p, Locale.US)
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                    return sdf.parse(raw.trim())?.time ?: 0L
                }
            }
        }
        return 0L
    }

    private val playerPortraitCache = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val teamPortraitsCache = java.util.concurrent.ConcurrentHashMap<String, Map<String, String>>()

    /**
     * Fetches a real player passport/portrait URL (strCutout preferred, else strThumb/strRender)
     * from TheSportsDB public API v1 (key "123") with in-memory caching.
     */
    fun fetchPlayerPortrait(client: OkHttpClient, playerName: String): String? {
        val clean = playerName.trim()
        if (clean.length < 3) return null
        val key = clean.lowercase(Locale.US)
        playerPortraitCache[key]?.let { return it.ifBlank { null } }

        val result = runCatching {
            val encoded = URLEncoder.encode(clean.replace(' ', '_'), "UTF-8")
            val url = "$BASE_URL/searchplayers.php?p=$encoded"
            val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string().orEmpty()
                if (!body.trimStart().startsWith("{")) return@use null
                val arr = JSONObject(body).optJSONArray("player") ?: return@use null
                val first = arr.optJSONObject(0) ?: return@use null
                val portrait = listOf(
                    first.optString("strCutout"),
                    first.optString("strThumb"),
                    first.optString("strRender")
                ).firstOrNull { LiveNewsRepository.isSafeHttpUrl(it) }
                portrait
            }
        }.getOrNull()

        playerPortraitCache[key] = result.orEmpty()
        return result
    }

    /**
     * Looks up a club on TheSportsDB and returns a lowercase-player-name -> portrait URL map
     * using lookup_all_players.php so soccer squads without ESPN headshots display real portraits.
     */
    fun fetchTeamPortraits(client: OkHttpClient, teamName: String): Map<String, String> {
        val clean = teamName.trim()
        if (clean.length < 3) return emptyMap()
        val key = clean.lowercase(Locale.US)
        teamPortraitsCache[key]?.let { return it }

        val map = runCatching {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val searchUrl = "$BASE_URL/searchteams.php?t=$encoded"
            val req = Request.Builder().url(searchUrl).header("User-Agent", USER_AGENT).build()
            val tsdbTeamId = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string().orEmpty()
                if (!body.trimStart().startsWith("{")) return@use null
                JSONObject(body).optJSONArray("teams")?.optJSONObject(0)?.optString("idTeam")
                    ?.takeIf { it.isNotBlank() && it != "null" }
            } ?: return@runCatching emptyMap()

            val rosterUrl = "$BASE_URL/lookup_all_players.php?id=$tsdbTeamId"
            val rReq = Request.Builder().url(rosterUrl).header("User-Agent", USER_AGENT).build()
            client.newCall(rReq).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyMap()
                val body = resp.body?.string().orEmpty()
                if (!body.trimStart().startsWith("{")) return@use emptyMap()
                val arr = JSONObject(body).optJSONArray("player") ?: return@use emptyMap()
                buildMap {
                    for (i in 0 until arr.length()) {
                        val p = arr.optJSONObject(i) ?: continue
                        val pName = p.optString("strPlayer").trim().lowercase(Locale.US)
                        if (pName.isBlank()) continue
                        val img = listOf(
                            p.optString("strCutout"),
                            p.optString("strThumb"),
                            p.optString("strRender")
                        ).firstOrNull { LiveNewsRepository.isSafeHttpUrl(it) } ?: continue
                        put(pName, img)
                        // Also cache individual lookup key
                        playerPortraitCache[pName] = img
                    }
                }
            }
        }.getOrDefault(emptyMap())

        if (map.isNotEmpty()) {
            teamPortraitsCache[key] = map
        }
        return map
    }
}
