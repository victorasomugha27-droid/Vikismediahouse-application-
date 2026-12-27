package com.example.data

import android.content.Context
import android.util.Xml
import androidx.core.text.HtmlCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * Fetches real, live football & basketball match center data from public ESPN endpoints
 * and global transfer news RSS feeds. Zero fabricated scores, players, or transfer rumors.
 * All content renders inside the app without external browser redirects.
 */
class FootballMatchCenterRepository(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val transfersCacheFile = File(context.applicationContext.filesDir, "transfers_cache.json")
    private val liveScoreRepository = LiveScoreRepository(client)
    private val youTubeHighlightsRepository = YouTubeHighlightsRepository(context, client)

    suspend fun fetchMatchSummary(match: SportyMatchItem): MatchDetailSummary = withContext(Dispatchers.IO) {
        val base = if (match.id.startsWith(LiveScoreRepository.ID_PREFIX)) {
            liveScoreRepository.fetchMatchDetail(match)
        } else {
            fetchEspnSummary(match)
        }
        // Automatically attach real YouTube highlights for finished Football & Basketball matches!
        val ytHighlight = if (match.status == MatchStatus.FINISHED && match.youtubeVideoId.isNullOrBlank()) {
            runCatching { youTubeHighlightsRepository.findHighlightForMatch(match) }.getOrNull()
        } else null

        if (ytHighlight != null) {
            base.copy(
                youtubeHighlightId = ytHighlight.videoId,
                youtubeHighlightTitle = ytHighlight.title,
                youtubeHighlightChannel = ytHighlight.channelName
            )
        } else base
    }

    private suspend fun fetchEspnSummary(match: SportyMatchItem): MatchDetailSummary {
        val rawEventId = match.id.substringAfter("${match.leagueCode}_").trim()
        val sportPath = if (match.sport == SportKind.BASKETBALL) "basketball" else "soccer"
        if (rawEventId.isEmpty() || !rawEventId.all { it.isDigit() }) {
            return MatchDetailSummary(
                matchId = match.id,
                leagueCode = match.leagueCode,
                dataNote = "Live commentary, lineups, and boxscore stats are synced for LiveScore & ESPN-tracked matches."
            )
        }
        val url = "https://site.api.espn.com/apis/site/v2/sports/$sportPath/${match.leagueCode}/summary?event=$rawEventId"
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return MatchDetailSummary(
                        matchId = match.id,
                        leagueCode = match.leagueCode,
                        errorMessage = "Detailed match report for ${match.leagueName} is not available yet."
                    )
                }
                val root = JSONObject(resp.body?.string().orEmpty())
                parseMatchSummary(root, match)
            }
        } catch (_: Exception) {
            MatchDetailSummary(
                matchId = match.id,
                leagueCode = match.leagueCode,
                errorMessage = "Could not load match details right now. Check your connection and retry."
            )
        }
    }

    private fun parseMatchSummary(root: JSONObject, match: SportyMatchItem): MatchDetailSummary {
        // 1. Lineups & Formations
        var homeLineup: TeamLineup? = null
        var awayLineup: TeamLineup? = null
        val rosters = root.optJSONArray("rosters")
        if (rosters != null) {
            for (i in 0 until rosters.length()) {
                val rObj = rosters.optJSONObject(i) ?: continue
                val homeAway = rObj.optString("homeAway")
                val teamObj = rObj.optJSONObject("team")
                val tId = teamObj?.optString("id").orEmpty()
                val tName = teamObj?.optString("displayName").orEmpty().ifBlank {
                    if (homeAway == "home") match.homeTeam else match.awayTeam
                }
                val tAbbr = teamObj?.optString("abbreviation").orEmpty().ifBlank {
                    if (homeAway == "home") match.homeAbbr else match.awayAbbr
                }
                val formation = rObj.optString("formation").takeIf { it.isNotBlank() && it != "null" } ?: ""
                val colorHex = teamObj?.optString("color").orEmpty()
                val rosterArr = rObj.optJSONArray("roster") ?: JSONArray()
                val starters = mutableListOf<LineupPlayer>()
                val subs = mutableListOf<LineupPlayer>()

                for (p in 0 until rosterArr.length()) {
                    val pObj = rosterArr.optJSONObject(p) ?: continue
                    val ath = pObj.optJSONObject("athlete") ?: continue
                    val pName = ath.optString("displayName", ath.optString("fullName")).trim()
                    if (pName.isEmpty()) continue
                    val posObj = pObj.optJSONObject("position") ?: ath.optJSONObject("position")
                    val posName = posObj?.optString("displayName", posObj.optString("name")).orEmpty()
                    val posAbbr = posObj?.optString("abbreviation").orEmpty()
                    val isStarter = pObj.optBoolean("starter", false)
                    val fp = pObj.optString("formationPlace").toIntOrNull() ?: (p + 1)
                    val headshot = ath.optJSONObject("headshot")?.optString("href")
                        ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                    val statLine = buildPlayerQuickStat(pObj.optJSONArray("stats"))
                    val player = LineupPlayer(
                        id = ath.optString("id", "${tId}_$p"),
                        name = pName,
                        shortName = ath.optString("shortName", pName),
                        jersey = pObj.optString("jersey", ""),
                        position = posName,
                        positionAbbr = posAbbr,
                        isStarter = isStarter,
                        formationPlace = fp,
                        subbedIn = pObj.optBoolean("subbedIn", false),
                        subbedOut = pObj.optBoolean("subbedOut", false),
                        headshotUrl = headshot,
                        statsLine = statLine
                    )
                    if (isStarter) starters.add(player) else subs.add(player)
                }

                val lineup = TeamLineup(
                    teamId = "${match.leagueCode}_$tId",
                    teamName = tName,
                    teamAbbr = tAbbr,
                    isHome = homeAway == "home",
                    formation = formation,
                    colorHex = colorHex,
                    starters = starters.sortedBy { it.formationPlace },
                    substitutes = subs
                )
                if (homeAway == "home") homeLineup = lineup else awayLineup = lineup
            }
        }

        // 2. Team Match Statistics (Possession, Shots, Corners, Fouls, Cards, etc.)
        val statsList = mutableListOf<MatchStatComparison>()
        val boxTeams = root.optJSONObject("boxscore")?.optJSONArray("teams")
        if (boxTeams != null && boxTeams.length() >= 2) {
            var homeStatsArr: JSONArray? = null
            var awayStatsArr: JSONArray? = null
            for (i in 0 until boxTeams.length()) {
                val t = boxTeams.optJSONObject(i) ?: continue
                val ha = t.optString("homeAway")
                if (ha == "home" || (ha.isEmpty() && i == 0)) {
                    homeStatsArr = t.optJSONArray("statistics")
                } else {
                    awayStatsArr = t.optJSONArray("statistics")
                }
            }
            if (homeStatsArr != null && awayStatsArr != null) {
                val awayMap = HashMap<String, Pair<String, String>>()
                for (i in 0 until awayStatsArr.length()) {
                    val s = awayStatsArr.optJSONObject(i) ?: continue
                    val key = s.optString("name")
                    if (key.isNotBlank()) awayMap[key] = s.optString("label", key) to s.optString("displayValue", "0")
                }
                val priority = listOf(
                    "possessionPct", "totalShots", "shotsOnTarget", "wonCorners",
                    "foulsCommitted", "offsides", "yellowCards", "redCards",
                    "fieldGoalPct", "threePointFieldGoalPct", "freeThrowPct", "totalRebounds", "assists", "turnovers"
                )
                val added = HashSet<String>()
                fun appendStat(name: String, label: String, homeVal: String, awayVal: String) {
                    if (!added.add(name)) return
                    val hNum = homeVal.replace("%", "").trim().toFloatOrNull() ?: 0f
                    val aNum = awayVal.replace("%", "").trim().toFloatOrNull() ?: 0f
                    val total = hNum + aNum
                    val frac = if (total > 0f) (hNum / total).coerceIn(0f, 1f) else 0.5f
                    statsList.add(MatchStatComparison(label, homeVal, awayVal, frac))
                }
                val homeMap = HashMap<String, Pair<String, String>>()
                for (i in 0 until homeStatsArr.length()) {
                    val s = homeStatsArr.optJSONObject(i) ?: continue
                    val key = s.optString("name")
                    if (key.isNotBlank()) homeMap[key] = s.optString("label", key) to s.optString("displayValue", "0")
                }
                priority.forEach { key ->
                    val h = homeMap[key]
                    val a = awayMap[key]
                    if (h != null && a != null) appendStat(key, h.first, h.second, a.second)
                }
                homeMap.forEach { (key, h) ->
                    val a = awayMap[key]
                    if (a != null && statsList.size < 14) appendStat(key, h.first, h.second, a.second)
                }
            }
        }

        // 3. Google-style Minute-by-Minute Written Commentary & Key Events
        val commentaryList = mutableListOf<MatchCommentaryEntry>()
        val commArr = root.optJSONArray("commentary")
        val keyArr = root.optJSONArray("keyEvents")
        val keyTexts = HashSet<String>()
        if (keyArr != null) {
            for (i in 0 until keyArr.length()) {
                val ke = keyArr.optJSONObject(i) ?: continue
                val txt = ke.optString("text").trim()
                if (txt.isNotEmpty()) keyTexts.add(txt.lowercase(Locale.US))
            }
        }
        if (commArr != null && commArr.length() > 0) {
            for (i in commArr.length() - 1 downTo 0) {
                val c = commArr.optJSONObject(i) ?: continue
                val txt = c.optString("text").trim()
                if (txt.isEmpty()) continue
                val clk = c.optJSONObject("time")?.optString("displayValue").orEmpty()
                val isKey = keyTexts.contains(txt.lowercase(Locale.US)) ||
                    txt.contains("Goal!", true) ||
                    txt.contains("yellow card", true) ||
                    txt.contains("red card", true) ||
                    txt.contains("Substitution", true)
                commentaryList.add(
                    MatchCommentaryEntry(
                        sequence = c.optInt("sequence", i),
                        clockDisplay = clk,
                        text = txt,
                        isKeyEvent = isKey
                    )
                )
            }
        } else if (keyArr != null && keyArr.length() > 0) {
            for (i in keyArr.length() - 1 downTo 0) {
                val ke = keyArr.optJSONObject(i) ?: continue
                val txt = ke.optString("text").trim()
                if (txt.isEmpty()) continue
                val clk = ke.optJSONObject("clock")?.optString("displayValue").orEmpty()
                val typeTxt = ke.optJSONObject("type")?.optString("text").orEmpty()
                commentaryList.add(
                    MatchCommentaryEntry(
                        sequence = i,
                        clockDisplay = clk,
                        text = txt,
                        isKeyEvent = true,
                        eventType = typeTxt
                    )
                )
            }
        }

        // 4. Head-to-Head & Last 5 Games Form
        val h2hRows = mutableListOf<RecentMeetingRow>()
        val h2hArr = root.optJSONArray("headToHeadGames")
        if (h2hArr != null) {
            for (g in 0 until h2hArr.length()) {
                val evs = h2hArr.optJSONObject(g)?.optJSONArray("events") ?: continue
                for (e in 0 until evs.length().coerceAtMost(8)) {
                    val ev = evs.optJSONObject(e) ?: continue
                    h2hRows.add(
                        RecentMeetingRow(
                            id = ev.optString("id", "h2h_${g}_$e"),
                            dateLabel = formatShortDate(ev.optString("gameDate")),
                            opponentOrMatchup = ev.optString("opponentName", ev.optString("atVs", "Meeting")),
                            score = ev.optString("score", "-"),
                            resultTag = ev.optString("gameResult", "").uppercase(Locale.US),
                            isHome = ev.optString("atVs").equals("vs", true)
                        )
                    )
                }
            }
        }
        val homeRecent = mutableListOf<RecentMeetingRow>()
        val awayRecent = mutableListOf<RecentMeetingRow>()
        val lfgArr = root.optJSONArray("lastFiveGames")
        if (lfgArr != null) {
            for (g in 0 until lfgArr.length()) {
                val grp = lfgArr.optJSONObject(g) ?: continue
                val tId = grp.optJSONObject("team")?.optString("id").orEmpty()
                val targetList = if (match.homeTeamId.endsWith("_$tId") || g == 0) homeRecent else awayRecent
                val evs = grp.optJSONArray("events") ?: continue
                for (e in 0 until evs.length().coerceAtMost(5)) {
                    val ev = evs.optJSONObject(e) ?: continue
                    val opp = ev.optJSONObject("opponent")?.optString("displayName")
                        ?: ev.optJSONObject("opponent")?.optString("abbreviation")
                        ?: ev.optString("atVs", "Opponent")
                    val atVs = ev.optString("atVs", "vs")
                    targetList.add(
                        RecentMeetingRow(
                            id = ev.optString("id", "lfg_${g}_$e"),
                            dateLabel = formatShortDate(ev.optString("gameDate")),
                            opponentOrMatchup = "$atVs $opp",
                            score = ev.optString("score", "-"),
                            resultTag = ev.optString("gameResult", "").uppercase(Locale.US),
                            isHome = atVs.equals("vs", true)
                        )
                    )
                }
            }
        }

        // 5. In-App Written Match Report (no external redirect)
        val artObj = root.optJSONObject("article")
        val report = if (artObj != null) {
            val headline = artObj.optString("headline").trim()
            val desc = artObj.optString("description").trim()
            val rawStory = artObj.optString("story").trim()
            val cleanBody = if (rawStory.isNotBlank()) {
                HtmlCompat.fromHtml(rawStory, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
                    .replace(Regex("\n{3,}"), "\n\n").trim()
            } else desc
            val img = artObj.optJSONArray("images")?.optJSONObject(0)?.optString("url")
                ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
            if (headline.isNotBlank() && cleanBody.isNotBlank()) {
                MatchReportArticle(
                    headline = headline,
                    description = desc,
                    body = cleanBody,
                    byline = artObj.optString("byline", "Sports Desk Report"),
                    imageUrl = img
                )
            } else null
        } else null

        // 6. Official video highlight URL if ESPN exposes a direct MP4/HLS
        var directVideo: String? = null
        val vids = root.optJSONArray("videos")
        if (vids != null && vids.length() > 0) {
            val links = vids.optJSONObject(0)?.optJSONObject("links")
            val source = links?.optJSONObject("source")
            val hls = source?.optJSONObject("HLS")?.optString("href")
            val mp4 = source?.optJSONObject("HD")?.optString("href")
                ?: source?.optString("href")
            directVideo = listOfNotNull(hls, mp4).firstOrNull { LiveNewsRepository.isSafeHttpUrl(it) }
        }

        val note = when {
            commentaryList.isEmpty() && homeLineup == null && statsList.isEmpty() ->
                "Lineups, written commentary, and match stats publish closer to kickoff."
            else -> "Live match data synced via ESPN Match Center • In-app view."
        }

        return MatchDetailSummary(
            matchId = match.id,
            leagueCode = match.leagueCode,
            homeLineup = homeLineup,
            awayLineup = awayLineup,
            stats = statsList,
            commentary = commentaryList,
            headToHead = h2hRows,
            homeRecentForm = homeRecent,
            awayRecentForm = awayRecent,
            report = report,
            videoStreamUrl = directVideo,
            dataNote = note
        )
    }

    suspend fun fetchLeagueLeaders(comp: CompetitionInfo): LeagueLeadersState = withContext(Dispatchers.IO) {
        try {
            if (comp.sport == SportKind.BASKETBALL) {
                fetchNbaLeaders(comp)
            } else {
                fetchSoccerLeaders(comp)
            }
        } catch (_: Exception) {
            LeagueLeadersState(
                leagueCode = comp.code,
                leagueName = comp.name,
                sport = comp.sport,
                errorMessage = "Player leaderboards for ${comp.shortName} could not be reached right now."
            )
        }
    }

    private fun fetchSoccerLeaders(comp: CompetitionInfo): LeagueLeadersState {
        val url = "https://site.web.api.espn.com/apis/site/v2/sports/soccer/${comp.code}/statistics"
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", USER_AGENT)
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                return LeagueLeadersState(
                    leagueCode = comp.code,
                    leagueName = comp.name,
                    sport = comp.sport,
                    note = "Top scorers & assists for ${comp.name} are not provided by the free public feed yet."
                )
            }
            val root = JSONObject(resp.body?.string().orEmpty())
            val statsArr = root.optJSONArray("stats") ?: JSONArray()
            val scorers = mutableListOf<LeagueLeaderEntry>()
            val assists = mutableListOf<LeagueLeaderEntry>()

            for (i in 0 until statsArr.length()) {
                val cat = statsArr.optJSONObject(i) ?: continue
                val name = cat.optString("name")
                val leaders = cat.optJSONArray("leaders") ?: continue
                val isGoals = name.contains("goal", true)
                val isAssists = name.contains("assist", true)
                if (!isGoals && !isAssists) continue
                val target = if (isGoals) scorers else assists

                for (j in 0 until leaders.length().coerceAtMost(25)) {
                    val l = leaders.optJSONObject(j) ?: continue
                    val ath = l.optJSONObject("athlete") ?: continue
                    val teamObj = ath.optJSONObject("team")
                    val fullName = ath.optString("displayName", ath.optString("fullName")).trim()
                    if (fullName.isEmpty()) continue
                    val valNum = l.optDouble("value", -1.0)
                    val primaryStr = if (valNum >= 0 && valNum == valNum.toLong().toDouble()) {
                        valNum.toLong().toString()
                    } else l.optString("shortDisplayValue", l.optString("displayValue", "-"))
                    val tId = teamObj?.optString("id").orEmpty()
                    val headshot = ath.optJSONObject("headshot")?.optString("href")
                        ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                    target.add(
                        LeagueLeaderEntry(
                            rank = j + 1,
                            athleteId = ath.optString("id", "${comp.code}_${name}_$j"),
                            name = fullName,
                            teamName = teamObj?.optString("displayName", "").orEmpty(),
                            teamAbbr = teamObj?.optString("abbreviation", "").orEmpty(),
                            teamId = if (tId.isNotBlank()) "${comp.code}_$tId" else "",
                            position = ath.optJSONObject("position")?.optString("abbreviation", "").orEmpty(),
                            headshotUrl = headshot,
                            primaryValue = primaryStr,
                            detailLine = l.optString("displayValue", ""),
                            category = if (isGoals) "Goals" else "Assists"
                        )
                    )
                }
            }
            val seasonName = root.optJSONObject("season")?.optString("displayName").orEmpty()
            // Enrich soccer leaders missing ESPN headshots with real TheSportsDB portraits
            val enrichedScorers = scorers.mapIndexed { idx, entry ->
                if (!entry.headshotUrl.isNullOrBlank() || idx >= 12) entry
                else entry.copy(headshotUrl = TheSportsDbClient.fetchPlayerPortrait(client, entry.name))
            }
            val enrichedAssists = assists.mapIndexed { idx, entry ->
                if (!entry.headshotUrl.isNullOrBlank() || idx >= 12) entry
                else entry.copy(headshotUrl = TheSportsDbClient.fetchPlayerPortrait(client, entry.name))
            }
            return LeagueLeadersState(
                leagueCode = comp.code,
                leagueName = comp.name,
                sport = comp.sport,
                scorers = enrichedScorers,
                assists = enrichedAssists,
                note = if (scorers.isEmpty() && assists.isEmpty()) {
                    "No official scorer or assist totals published for ${comp.name} right now."
                } else {
                    "Live stats via ESPN • Player portraits via ESPN & TheSportsDB (${seasonName.ifBlank { comp.shortName }})."
                }
            )
        }
    }

    private fun fetchNbaLeaders(comp: CompetitionInfo): LeagueLeadersState {
        fun queryBySort(sortKey: String, label: String, catIdx: Int, statIdx: Int): List<LeagueLeaderEntry> {
            val url = "https://site.web.api.espn.com/apis/common/v3/sports/basketball/nba/statistics/byathlete?limit=20&sort=$sortKey:desc"
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            return client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val root = JSONObject(resp.body?.string().orEmpty())
                val aths = root.optJSONArray("athletes") ?: return@use emptyList()
                buildList {
                    for (i in 0 until aths.length()) {
                        val row = aths.optJSONObject(i) ?: continue
                        val ath = row.optJSONObject("athlete") ?: continue
                        val cats = row.optJSONArray("categories") ?: JSONArray()
                        val totals = cats.optJSONObject(catIdx)?.optJSONArray("totals") ?: JSONArray()
                        val genTotals = cats.optJSONObject(0)?.optJSONArray("totals") ?: JSONArray()
                        val primary = totals.optString(statIdx, "-")
                        val gp = genTotals.optString(0, "-")
                        val teamAbbr = ath.optString("teamShortName", ath.optString("teamName", ""))
                        add(
                            LeagueLeaderEntry(
                                rank = i + 1,
                                athleteId = ath.optString("id", "nba_$i"),
                                name = ath.optString("displayName", "Player"),
                                teamName = ath.optString("teamName", teamAbbr),
                                teamAbbr = teamAbbr,
                                teamId = "nba_${ath.optString("teamId", "")}",
                                position = ath.optJSONObject("position")?.optString("abbreviation", "").orEmpty(),
                                headshotUrl = ath.optJSONObject("headshot")?.optString("href")
                                    ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                                primaryValue = primary,
                                detailLine = "GP: $gp • $label/G: $primary",
                                category = label
                            )
                        )
                    }
                }
            }
        }

        val pts = queryBySort("offensive.avgPoints", "PPG", catIdx = 1, statIdx = 0)
        val ast = queryBySort("general.gamesPlayed", "GP", catIdx = 0, statIdx = 0)
        val stl = queryBySort("defensive.avgSteals", "SPG", catIdx = 2, statIdx = 0)
        return LeagueLeadersState(
            leagueCode = comp.code,
            leagueName = comp.name,
            sport = comp.sport,
            scorers = pts,
            assists = stl,
            extraCategoryLabel = "Games Played",
            extraLeaders = ast,
            note = "Live NBA individual stat leaders via ESPN."
        )
    }

    suspend fun fetchClubProfile(
        comp: CompetitionInfo,
        compositeTeamId: String,
        fallbackName: String,
        fallbackLogo: String?
    ): ClubProfileState = withContext(Dispatchers.IO) {
        val rawTeamId = compositeTeamId.substringAfter("${comp.code}_").trim()
        if (rawTeamId.isEmpty() || !rawTeamId.all { it.isDigit() }) {
            return@withContext ClubProfileState(
                leagueCode = comp.code,
                teamId = compositeTeamId,
                teamName = fallbackName,
                logoUrl = fallbackLogo,
                errorMessage = "Full squad and club records are available for ESPN-tracked clubs."
            )
        }
        val sportPath = if (comp.sport == SportKind.BASKETBALL) "basketball" else "soccer"
        try {
            val (teamJson, rosterJson) = coroutineScope {
                val tDef = async {
                    getJson("https://site.api.espn.com/apis/site/v2/sports/$sportPath/${comp.code}/teams/$rawTeamId")
                }
                val rDef = async {
                    getJson("https://site.api.espn.com/apis/site/v2/sports/$sportPath/${comp.code}/teams/$rawTeamId/roster")
                }
                tDef.await() to rDef.await()
            }

            val tObj = teamJson?.optJSONObject("team")
            val name = tObj?.optString("displayName").orEmpty().ifBlank { fallbackName }
            val abbr = tObj?.optString("abbreviation").orEmpty()
            val logo = tObj?.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) } ?: fallbackLogo
            val standingSummary = tObj?.optString("standingSummary").orEmpty()
            val recItem = tObj?.optJSONObject("record")?.optJSONArray("items")?.optJSONObject(0)
            val recSummary = recItem?.optString("summary").orEmpty()
            val recordsList = mutableListOf<ClubRecordStat>()
            val statsArr = recItem?.optJSONArray("stats")
            if (statsArr != null) {
                val map = HashMap<String, String>()
                for (i in 0 until statsArr.length()) {
                    val s = statsArr.optJSONObject(i) ?: continue
                    val n = s.optString("name")
                    val d = s.optString("displayValue", s.optDouble("value", 0.0).toInt().toString())
                    if (n.isNotBlank()) map[n] = d
                }
                listOf(
                    "gamesPlayed" to "Played",
                    "wins" to "Wins",
                    "ties" to "Draws",
                    "losses" to "Losses",
                    "pointsFor" to "Goals / Pts For",
                    "pointsAgainst" to "Against",
                    "homeWins" to "Home Wins",
                    "awayWins" to "Away Wins"
                ).forEach { (k, label) ->
                    map[k]?.let { recordsList.add(ClubRecordStat(label, it)) }
                }
            }
            val nextEv = tObj?.optJSONArray("nextEvent")?.optJSONObject(0)
            val nextLabel = nextEv?.optString("name").orEmpty()
            val venue = nextEv?.optJSONArray("competitions")?.optJSONObject(0)
                ?.optJSONObject("venue")?.optString("fullName").orEmpty()

            val squadList = mutableListOf<ClubPlayerProfile>()
            val athletes = rosterJson?.optJSONArray("athletes")
            if (athletes != null) {
                for (i in 0 until athletes.length()) {
                    val a = athletes.optJSONObject(i) ?: continue
                    // Handle grouped roster (some leagues nest items inside athletes[])
                    val nested = a.optJSONArray("items")
                    if (nested != null) {
                        for (j in 0 until nested.length()) {
                            nested.optJSONObject(j)?.let { parseSquadPlayer(it, squadList) }
                        }
                    } else {
                        parseSquadPlayer(a, squadList)
                    }
                }
            }

            val needsPortraits = comp.sport == SportKind.FOOTBALL && squadList.any { it.headshotUrl.isNullOrBlank() }
            val finalSquad = if (needsPortraits) {
                val portraitMap = TheSportsDbClient.fetchTeamPortraits(client, name)
                if (portraitMap.isNotEmpty()) {
                    squadList.map { pl ->
                        if (!pl.headshotUrl.isNullOrBlank()) pl
                        else {
                            val exact = portraitMap[pl.name.lowercase(Locale.US)]
                            val lastMatch = if (exact == null) {
                                val lastName = pl.name.substringAfterLast(' ').lowercase(Locale.US)
                                if (lastName.length >= 4) portraitMap.entries.firstOrNull { it.key.endsWith(lastName) }?.value else null
                            } else null
                            pl.copy(headshotUrl = exact ?: lastMatch)
                        }
                    }
                } else squadList
            } else squadList

            ClubProfileState(
                leagueCode = comp.code,
                teamId = compositeTeamId,
                teamName = name,
                teamAbbr = abbr,
                logoUrl = logo,
                standingSummary = standingSummary,
                recordSummary = recSummary,
                venue = venue,
                records = recordsList,
                squad = finalSquad,
                nextFixtureLabel = nextLabel
            )
        } catch (_: Exception) {
            ClubProfileState(
                leagueCode = comp.code,
                teamId = compositeTeamId,
                teamName = fallbackName,
                logoUrl = fallbackLogo,
                errorMessage = "Could not load club profile right now."
            )
        }
    }

    private fun parseSquadPlayer(a: JSONObject, out: MutableList<ClubPlayerProfile>) {
        val fullName = a.optString("displayName", a.optString("fullName")).trim()
        if (fullName.isEmpty()) return
        out.add(
            ClubPlayerProfile(
                id = a.optString("id", "${fullName}_${out.size}"),
                name = fullName,
                jersey = a.optString("jersey", ""),
                position = a.optJSONObject("position")?.optString("displayName", "")
                    ?.ifBlank { a.optJSONObject("position")?.optString("abbreviation", "").orEmpty() }.orEmpty(),
                age = a.optInt("age", 0).takeIf { it > 0 }?.toString().orEmpty(),
                height = a.optString("displayHeight", ""),
                weight = a.optString("displayWeight", ""),
                nationality = a.optString("citizenship", a.optJSONObject("birthPlace")?.optString("country", "").orEmpty()),
                headshotUrl = a.optJSONObject("headshot")?.optString("href")
                    ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
            )
        )
    }

    suspend fun loadCachedTransfers(): List<TransferNewsItem> = withContext(Dispatchers.IO) {
        if (!transfersCacheFile.exists()) return@withContext emptyList()
        try {
            val arr = JSONArray(transfersCacheFile.readText())
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val title = o.optString("title").trim()
                if (title.isEmpty()) return@mapNotNull null
                TransferNewsItem(
                    id = o.optString("id"),
                    title = title,
                    summary = o.optString("summary"),
                    fullBody = o.optString("fullBody"),
                    sourceName = o.optString("sourceName"),
                    publishedLabel = o.optString("publishedLabel"),
                    publishedEpochMs = o.optLong("publishedEpochMs", 0L),
                    imageUrl = o.optString("imageUrl").takeIf { LiveNewsRepository.isSafeHttpUrl(it) },
                    tag = o.optString("tag", "Transfer Update")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun syncNpflNewsAndTransfers(): List<TransferNewsItem> = withContext(Dispatchers.IO) {
        val feeds = listOf(
            Triple("Vanguard NPFL", "https://www.vanguardngr.com/tag/npfl/feed/", "NPFL News"),
            Triple("Daily Post NPFL", "https://dailypost.ng/tag/npfl/feed/", "NPFL Transfer"),
            Triple("Daily Post Enyimba", "https://dailypost.ng/tag/enyimba/feed/", "Abia / Enyimba")
        )
        val combined = coroutineScope {
            feeds.map { (src, url, tag) -> async { fetchTransferRss(src, url, tag) } }
                .awaitAll()
                .flatten()
        }
        val seen = HashSet<String>()
        combined
            .filter { !it.imageUrl.isNullOrBlank() }
            .sortedByDescending { it.publishedEpochMs }
            .filter { item ->
                val norm = item.title.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), " ").trim()
                norm.length > 10 && seen.add(norm)
            }
            .take(40)
    }

    suspend fun syncNbaNews(): List<TransferNewsItem> = withContext(Dispatchers.IO) {
        val (espn, bbc) = coroutineScope {
            val eJob = async { fetchEspnNbaNews() }
            val bJob = async { fetchTransferRss("BBC Basketball", "https://feeds.bbci.co.uk/sport/basketball/rss.xml", "Basketball") }
            eJob.await() to bJob.await()
        }
        val seen = HashSet<String>()
        (espn + bbc)
            .filter { !it.imageUrl.isNullOrBlank() }
            .sortedByDescending { it.publishedEpochMs }
            .filter { item ->
                val norm = item.title.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), " ").trim()
                norm.length > 10 && seen.add(norm)
            }
            .take(40)
    }

    private fun fetchEspnNbaNews(): List<TransferNewsItem> {
        return try {
            val json = getJson("https://site.api.espn.com/apis/site/v2/sports/basketball/nba/news?limit=25") ?: return emptyList()
            val arr = json.optJSONArray("articles") ?: return emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val title = o.optString("headline").trim()
                    if (title.isEmpty()) continue
                    val desc = o.optString("description").trim()
                    val pubMs = parseIsoDate(o.optString("published"))
                    val img = o.optJSONArray("images")?.optJSONObject(0)?.optString("url")
                        ?.takeIf { LiveNewsRepository.isValidNewsPhotoUrl(it) } ?: continue
                    add(
                        TransferNewsItem(
                            id = "nba_tr_${o.optString("id", i.toString())}",
                            title = title,
                            summary = desc.ifBlank { "Latest NBA update via ESPN." },
                            fullBody = buildString {
                                if (desc.isNotBlank()) append(desc).append("\n\n")
                                append("Reported in-app from ESPN NBA News.\n\nCredit: ESPN")
                            },
                            sourceName = "ESPN NBA",
                            publishedLabel = LiveNewsRepository.formatRelativeDate(pubMs),
                            publishedEpochMs = pubMs,
                            imageUrl = img,
                            tag = "NBA Update"
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun syncTransferNews(): List<TransferNewsItem> = withContext(Dispatchers.IO) {
        val feeds = listOf(
            Triple("BBC Transfer Gossip", "https://feeds.bbci.co.uk/sport/football/gossip/rss.xml", "Transfer Gossip"),
            Triple("Sky Sports Football", "https://www.skysports.com/rss/12040", "Transfer & Club News"),
            Triple("Daily Post Transfers", "https://dailypost.ng/tag/transfer/feed/", "Transfer Update"),
            Triple("Daily Post NPFL", "https://dailypost.ng/tag/npfl/feed/", "NPFL Transfer")
        )
        val combined = coroutineScope {
            val rssJobs = feeds.map { (src, url, tag) -> async { fetchTransferRss(src, url, tag) } }
            val espnJob = async { fetchEspnSoccerNews() }
            val out = mutableListOf<TransferNewsItem>()
            rssJobs.awaitAll().forEach { out.addAll(it) }
            out.addAll(espnJob.await())
            out
        }
        val seen = HashSet<String>()
        val deduped = combined
            .sortedByDescending { it.publishedEpochMs }
            .filter { item ->
                val norm = item.title.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), " ").trim()
                norm.length > 10 && seen.add(norm)
            }
            .take(60)
        if (deduped.isNotEmpty()) {
            saveTransfersCache(deduped)
            deduped
        } else {
            loadCachedTransfers()
        }
    }

    private fun fetchEspnSoccerNews(): List<TransferNewsItem> {
        return try {
            val json = getJson("https://site.api.espn.com/apis/site/v2/sports/soccer/all/news?limit=25") ?: return emptyList()
            val arr = json.optJSONArray("articles") ?: return emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val title = o.optString("headline").trim()
                    if (title.isEmpty()) continue
                    val desc = o.optString("description").trim()
                    val pubMs = parseIsoDate(o.optString("published"))
                    val img = o.optJSONArray("images")?.optJSONObject(0)?.optString("url")
                        ?.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
                    val isTransfer = title.contains("transfer", true) || title.contains("sign", true) ||
                        title.contains("deal", true) || title.contains("bid", true) || title.contains("loan", true)
                    add(
                        TransferNewsItem(
                            id = "espn_tr_${o.optString("id", i.toString())}",
                            title = title,
                            summary = desc.ifBlank { "Global football update via ESPN." },
                            fullBody = buildString {
                                if (desc.isNotBlank()) append(desc).append("\n\n")
                                append("Reported in-app from ESPN Soccer News.\n\nCredit: ESPN")
                            },
                            sourceName = "ESPN Football",
                            publishedLabel = LiveNewsRepository.formatRelativeDate(pubMs),
                            publishedEpochMs = pubMs,
                            imageUrl = img,
                            tag = if (isTransfer) "Transfer Update" else "World Football"
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchTransferRss(sourceName: String, url: String, tag: String): List<TransferNewsItem> {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val xml = resp.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()
                val parser = Xml.newPullParser()
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                parser.setInput(StringReader(xml))
                val list = mutableListOf<TransferNewsItem>()
                var inItem = false
                var title = ""
                var desc = ""
                var pubDate = ""
                var imgUrl: String? = null
                var cur = ""
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT && list.size < 25) {
                    when (event) {
                        XmlPullParser.START_TAG -> {
                            cur = parser.name.orEmpty().lowercase(Locale.US)
                            if (cur == "item") {
                                inItem = true; title = ""; desc = ""; pubDate = ""; imgUrl = null
                            } else if (inItem && (cur == "media:thumbnail" || cur == "media:content" || cur == "enclosure")) {
                                val cand = parser.getAttributeValue(null, "url").orEmpty()
                                if (imgUrl == null && LiveNewsRepository.isSafeHttpUrl(cand)) imgUrl = cand
                            }
                        }
                        XmlPullParser.TEXT -> if (inItem) {
                            when (cur) {
                                "title" -> title += parser.text.orEmpty()
                                "description" -> if (desc.length < 1500) desc += parser.text.orEmpty()
                                "pubdate" -> if (pubDate.isBlank()) pubDate = parser.text.orEmpty().trim()
                            }
                        }
                        XmlPullParser.END_TAG -> {
                            if (parser.name.orEmpty().equals("item", true) && inItem) {
                                val cleanTitle = HtmlCompat.fromHtml(title, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()
                                val cleanDesc = HtmlCompat.fromHtml(desc, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
                                    .replace(Regex("\\s+"), " ").trim()
                                if (cleanTitle.isNotEmpty()) {
                                    val pubMs = parseIsoDate(pubDate)
                                    val idHash = MessageDigest.getInstance("SHA-256")
                                        .digest(cleanTitle.toByteArray()).take(6).joinToString("") { "%02x".format(it) }
                                    list.add(
                                        TransferNewsItem(
                                            id = "tr_$idHash",
                                            title = cleanTitle,
                                            summary = cleanDesc.take(260).ifBlank { "Live transfer market update from $sourceName." },
                                            fullBody = buildString {
                                                if (cleanDesc.isNotBlank()) append(cleanDesc).append("\n\n")
                                                append("Read inside Viki’s Media House Sports Hub.\n\nCredit: ").append(sourceName)
                                            },
                                            sourceName = sourceName,
                                            publishedLabel = LiveNewsRepository.formatRelativeDate(pubMs),
                                            publishedEpochMs = pubMs,
                                            imageUrl = imgUrl,
                                            tag = tag
                                        )
                                    )
                                }
                                inItem = false
                            }
                            cur = ""
                        }
                    }
                    event = parser.next()
                }
                list
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveTransfersCache(items: List<TransferNewsItem>) {
        try {
            val arr = JSONArray()
            items.forEach { t ->
                arr.put(
                    JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("summary", t.summary)
                        put("fullBody", t.fullBody)
                        put("sourceName", t.sourceName)
                        put("publishedLabel", t.publishedLabel)
                        put("publishedEpochMs", t.publishedEpochMs)
                        put("imageUrl", t.imageUrl ?: "")
                        put("tag", t.tag)
                    }
                )
            }
            transfersCacheFile.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    private fun getJson(url: String): JSONObject? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) null else JSONObject(resp.body?.string().orEmpty())
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun buildPlayerQuickStat(stats: JSONArray?): String {
        if (stats == null || stats.length() == 0) return ""
        val parts = mutableListOf<String>()
        for (i in 0 until stats.length()) {
            val s = stats.optJSONObject(i) ?: continue
            val name = s.optString("shortDisplayName", s.optString("abbreviation", "")).uppercase(Locale.US)
            val valStr = s.optString("displayValue", "")
            if (name in setOf("G", "A", "SH", "SOG", "FC", "YC", "RC", "SV", "PTS", "REB", "AST") &&
                valStr.isNotBlank() && valStr != "0"
            ) {
                parts.add("$valStr $name")
            }
        }
        return parts.take(3).joinToString(" • ")
    }

    private fun formatShortDate(raw: String): String {
        val ms = parseIsoDate(raw)
        if (ms <= 0L) return ""
        return SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(ms))
    }

    private fun parseIsoDate(raw: String): Long {
        if (raw.isBlank()) return 0L
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz"
        )
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (pattern.endsWith("'Z'")) sdf.timeZone = TimeZone.getTimeZone("UTC")
                val d = sdf.parse(raw.trim())
                if (d != null) return d.time
            } catch (_: Exception) {
            }
        }
        return 0L
    }

    companion object {
        private const val USER_AGENT = "VikisMediaHouseApp/5.0 (https://vikis-media-house-2cf.pages.dev)"
    }
}
