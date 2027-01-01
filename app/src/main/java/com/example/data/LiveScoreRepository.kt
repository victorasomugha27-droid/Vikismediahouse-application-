package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * Integrates live football scores, daily fixtures, club badges, incidents/commentary,
 * tactical lineups, and match statistics from LiveScore.com's public JSON API.
 *
 * Strictly zero external redirect URLs — everything renders inside the app.
 */
class LiveScoreRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    suspend fun fetchLiveAndUpcomingFixtures(defaultStreamUrl: String? = null): List<SportyMatchItem> =
        withContext(Dispatchers.IO) {
            val todayCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            val formatter = DATE_FMT.get() ?: SimpleDateFormat("yyyyMMdd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val todayStr = formatter.format(todayCal.time)
            val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val tomorrowStr = formatter.format(tomorrowCal.time)

            val (liveSoccer, todaySoccer, tomSoccer, liveBasket, todayBasket) = coroutineScope {
                val lsLive = async { getJson("$BASE_API/live/soccer/0?MD=1")?.optJSONArray("Stages") }
                val lsToday = async { getJson("$BASE_API/date/soccer/$todayStr/0?MD=1")?.optJSONArray("Stages") }
                val lsTom = async { getJson("$BASE_API/date/soccer/$tomorrowStr/0?MD=1")?.optJSONArray("Stages") }
                val bbLive = async { getJson("$BASE_API/live/basketball/0?MD=1")?.optJSONArray("Stages") }
                val bbToday = async { getJson("$BASE_API/date/basketball/$todayStr/0?MD=1")?.optJSONArray("Stages") }
                listOf(lsLive.await(), lsToday.await(), lsTom.await(), bbLive.await(), bbToday.await())
            }

            val byId = LinkedHashMap<String, SportyMatchItem>()
            parseStages(liveSoccer, defaultStreamUrl, forceLive = true, sport = SportKind.FOOTBALL).forEach { byId[it.id] = it }
            parseStages(liveBasket, defaultStreamUrl, forceLive = true, sport = SportKind.BASKETBALL).forEach { byId[it.id] = it }
            parseStages(todaySoccer, defaultStreamUrl, forceLive = false, sport = SportKind.FOOTBALL).forEach { item ->
                byId.putIfAbsent(item.id, item)
            }
            parseStages(todayBasket, defaultStreamUrl, forceLive = false, sport = SportKind.BASKETBALL).forEach { item ->
                byId.putIfAbsent(item.id, item)
            }
            parseStages(tomSoccer, defaultStreamUrl, forceLive = false, sport = SportKind.FOOTBALL).take(80).forEach { item ->
                byId.putIfAbsent(item.id, item)
            }
            byId.values.toList()
        }

    private fun parseStages(
        stages: JSONArray?,
        defaultStreamUrl: String?,
        forceLive: Boolean,
        sport: SportKind = SportKind.FOOTBALL
    ): List<SportyMatchItem> {
        if (stages == null || stages.length() == 0) return emptyList()
        val results = mutableListOf<SportyMatchItem>()

        for (i in 0 until stages.length()) {
            val stage = stages.optJSONObject(i) ?: continue
            val countryName = stage.optString("Cnm").trim()
            val stageName = stage.optString("Snm").trim()
            val stageCode = stage.optString("Scd").ifBlank { stage.optString("Sid", if (sport == SportKind.BASKETBALL) "basket" else "soccer") }
            if (stageName.isBlank()) continue

            val fullLeagueName = if (countryName.isNotBlank() && !stageName.contains(countryName, true)) {
                "$countryName • $stageName"
            } else {
                stageName
            }
            val regionGroup = if (sport == SportKind.BASKETBALL) "Basketball" else mapRegionGroup(countryName, stageName)
            val isSporty = isSportyFeatured(countryName, stageName)
            val mappedLeagueCode = mapToKnownLeagueCode(countryName, stageName, stageCode, sport)

            val events = stage.optJSONArray("Events") ?: continue
            for (j in 0 until events.length()) {
                val ev = events.optJSONObject(j) ?: continue
                val eid = ev.optString("Eid").trim()
                if (eid.isBlank()) continue

                val t1 = ev.optJSONArray("T1")?.optJSONObject(0) ?: continue
                val t2 = ev.optJSONArray("T2")?.optJSONObject(0) ?: continue
                val homeName = t1.optString("Nm").trim()
                val awayName = t2.optString("Nm").trim()
                if (homeName.isBlank() || awayName.isBlank()) continue

                val homeAbbr = t1.optString("Abr").ifBlank { homeName.take(3).uppercase(Locale.US) }
                val awayAbbr = t2.optString("Abr").ifBlank { awayName.take(3).uppercase(Locale.US) }
                val homeBadge = buildBadgeUrl(t1.optString("Img"))
                val awayBadge = buildBadgeUrl(t2.optString("Img"))

                val epsRaw = ev.optString("Eps").trim()
                val esid = ev.optInt("Esid", 0)
                val status = parseStatus(epsRaw, esid, forceLive)
                val tr1 = ev.optString("Tr1").trim()
                val tr2 = ev.optString("Tr2").trim()
                val trh1 = ev.optString("Trh1").trim()
                val trh2 = ev.optString("Trh2").trim()
                val roundInfo = ev.optString("ErnInf").trim()

                val kickoffMs = parseEsdUtc(ev.optLong("Esd", 0L))
                val htLabel = if (trh1.isNotBlank() && trh2.isNotBlank()) "HT $trh1-$trh2" else ""
                val displayClock = when (status) {
                    MatchStatus.LIVE -> epsRaw.ifBlank { "LIVE" }
                    else -> ""
                }
                val statusDetail = when {
                    epsRaw.equals("NS", true) -> if (roundInfo.isNotBlank()) "Round $roundInfo" else "Scheduled"
                    epsRaw.equals("FT", true) -> if (htLabel.isNotBlank()) "FT ($htLabel)" else "Full Time"
                    epsRaw.equals("HT", true) -> "Half Time"
                    epsRaw.equals("AET", true) -> "After Extra Time"
                    epsRaw.equals("AP", true) -> "After Penalties"
                    epsRaw.equals("Postp.", true) -> "Postponed"
                    epsRaw.equals("Canc.", true) -> "Cancelled"
                    epsRaw.isNotBlank() -> if (htLabel.isNotBlank()) "$epsRaw ($htLabel)" else epsRaw
                    else -> status.label
                }

                val summaryNote = buildList {
                    if (countryName.isNotBlank()) add(countryName)
                    if (roundInfo.isNotBlank()) add("Matchday $roundInfo")
                    if (htLabel.isNotBlank()) add(htLabel)
                    add("LiveScore Data")
                }.joinToString(" • ")

                val isMarquee = status == MatchStatus.LIVE || isMarqueeLeague(countryName, stageName)

                results.add(
                    SportyMatchItem(
                        id = "$ID_PREFIX$eid",
                        leagueCode = mappedLeagueCode,
                        leagueName = fullLeagueName,
                        sport = sport,
                        regionGroup = regionGroup,
                        homeTeamId = "ls_team_${t1.optString("ID", homeAbbr)}",
                        homeTeam = homeName,
                        homeAbbr = homeAbbr,
                        homeScore = if (status == MatchStatus.UPCOMING && tr1.isBlank()) "0" else tr1.ifBlank { "0" },
                        homeLogoUrl = homeBadge,
                        homeRecord = homeAbbr,
                        awayTeamId = "ls_team_${t2.optString("ID", awayAbbr)}",
                        awayTeam = awayName,
                        awayAbbr = awayAbbr,
                        awayScore = if (status == MatchStatus.UPCOMING && tr2.isBlank()) "0" else tr2.ifBlank { "0" },
                        awayLogoUrl = awayBadge,
                        awayRecord = awayAbbr,
                        kickoffUtcMs = kickoffMs,
                        status = status,
                        statusDetail = statusDetail,
                        displayClock = displayClock,
                        venue = if (roundInfo.isNotBlank()) "Round $roundInfo • $countryName" else countryName,
                        broadcastInfo = if (isSporty) "Sporty TV • LiveScore" else "LiveScore Center",
                        matchSummaryNote = summaryNote,
                        keyEvents = listOfNotNull(
                            htLabel.takeIf { it.isNotBlank() }?.let { "Halftime Score: $it" },
                            roundInfo.takeIf { it.isNotBlank() }?.let { "Competition Round: $it" }
                        ),
                        isTopGame = isMarquee,
                        isSportyTvLeague = isSporty,
                        streamUrl = if (isSporty) defaultStreamUrl else null
                    )
                )
            }
        }
        return results
    }

    suspend fun fetchMatchDetail(match: SportyMatchItem): MatchDetailSummary = withContext(Dispatchers.IO) {
        val eid = match.id.removePrefix(ID_PREFIX).trim()
        if (eid.isBlank() || !eid.all { it.isDigit() }) {
            return@withContext MatchDetailSummary(
                matchId = match.id,
                leagueCode = match.leagueCode,
                dataNote = "Match details are loading from LiveScore."
            )
        }

        val (sbJson, incJson, luJson, statJson) = coroutineScope {
            val sb = async { getJson("$BASE_API/scoreboard/soccer/$eid?MD=1") }
            val inc = async { getJson("$BASE_API/incidents/soccer/$eid?MD=1") }
            val lu = async { getJson("$BASE_API/lineups/soccer/$eid?MD=1") }
            val st = async { getJson("$BASE_API/statistics/soccer/$eid?MD=1") }
            listOf(sb.await(), inc.await(), lu.await(), st.await())
        }

        val commentary = parseIncidents(incJson, match)
        val (homeLineup, awayLineup) = parseLineups(luJson, match)
        val stats = parseStatistics(statJson)
        val report = buildLiveScoreReport(sbJson, incJson, statJson, match)

        val note = when {
            commentary.isEmpty() && homeLineup == null && stats.isEmpty() ->
                "Lineups, live incidents, and match statistics publish closer to kickoff."
            else -> "Synced in-app via LiveScore.com Match Center • Zero external redirects."
        }

        MatchDetailSummary(
            matchId = match.id,
            leagueCode = match.leagueCode,
            homeLineup = homeLineup,
            awayLineup = awayLineup,
            stats = stats,
            commentary = commentary,
            report = report,
            dataNote = note
        )
    }

    private fun parseIncidents(incJson: JSONObject?, match: SportyMatchItem): List<MatchCommentaryEntry> {
        val incsObj = incJson?.optJSONObject("Incs") ?: return emptyList()
        val entries = mutableListOf<MatchCommentaryEntry>()
        val halfKeys = listOf("4", "3", "2", "1")
        var seq = 0

        for (half in halfKeys) {
            val arr = incsObj.optJSONArray(half) ?: continue
            val halfLabel = when (half) {
                "1" -> "1st Half"
                "2" -> "2nd Half"
                "3" -> "Extra Time"
                "4" -> "Penalties"
                else -> ""
            }
            for (i in arr.length() - 1 downTo 0) {
                val item = arr.optJSONObject(i) ?: continue
                val min = item.optInt("Min", -1)
                val minEx = item.optInt("MinEx", 0)
                val clock = if (min >= 0) {
                    if (minEx > 0) "$min+$minEx'" else "$min'"
                } else halfLabel
                val nm = item.optInt("Nm", 0)
                val teamName = when (nm) {
                    1 -> match.homeTeam
                    2 -> match.awayTeam
                    else -> ""
                }
                val scArr = item.optJSONArray("Sc")
                val scoreTag = if (scArr != null && scArr.length() >= 2) {
                    " [${scArr.optInt(0)}-${scArr.optInt(1)}]"
                } else ""

                val subIncs = item.optJSONArray("Incs")
                if (subIncs != null && subIncs.length() > 0) {
                    var scorer = ""
                    var assist = ""
                    var eventLabel = "Event"
                    var itCode = 0
                    for (s in 0 until subIncs.length()) {
                        val sub = subIncs.optJSONObject(s) ?: continue
                        val pName = sub.optString("Pn").ifBlank {
                            listOf(sub.optString("Fn"), sub.optString("Ln")).filter { it.isNotBlank() }.joinToString(" ")
                        }
                        val subIt = sub.optInt("IT", 0)
                        if (subIt == 63) {
                            assist = pName
                        } else {
                            itCode = subIt
                            scorer = pName
                            eventLabel = incidentLabel(subIt)
                        }
                    }
                    val text = buildString {
                        append(eventLabel)
                        if (scorer.isNotBlank()) append(": ").append(scorer)
                        if (teamName.isNotBlank()) append(" ($teamName)")
                        if (assist.isNotBlank()) append(" • Assist: ").append(assist)
                        append(scoreTag)
                    }
                    entries.add(
                        MatchCommentaryEntry(
                            sequence = seq++,
                            clockDisplay = clock,
                            text = text,
                            isKeyEvent = itCode in setOf(36, 37, 39, 43, 44, 45, 62),
                            eventType = eventLabel
                        )
                    )
                } else {
                    val itCode = item.optInt("IT", 0)
                    val label = incidentLabel(itCode)
                    val pName = item.optString("Pn").ifBlank {
                        listOf(item.optString("Fn"), item.optString("Ln")).filter { it.isNotBlank() }.joinToString(" ")
                    }
                    val text = buildString {
                        append(label)
                        if (pName.isNotBlank()) append(": ").append(pName)
                        if (teamName.isNotBlank()) append(" ($teamName)")
                        append(scoreTag)
                    }
                    entries.add(
                        MatchCommentaryEntry(
                            sequence = seq++,
                            clockDisplay = clock,
                            text = text,
                            isKeyEvent = itCode in setOf(36, 37, 39, 43, 44, 45, 62),
                            eventType = label
                        )
                    )
                }
            }
        }
        return entries
    }

    private fun parseLineups(luJson: JSONObject?, match: SportyMatchItem): Pair<TeamLineup?, TeamLineup?> {
        val luArr = luJson?.optJSONArray("Lu") ?: return null to null
        val subsArr = luJson.optJSONArray("Subs") ?: JSONArray()
        var home: TeamLineup? = null
        var away: TeamLineup? = null

        for (i in 0 until luArr.length()) {
            val teamLu = luArr.optJSONObject(i) ?: continue
            val tnb = teamLu.optInt("Tnb", i + 1)
            val isHome = tnb == 1
            val ps = teamLu.optJSONArray("Ps") ?: JSONArray()
            val starters = mutableListOf<LineupPlayer>()
            val substitutes = mutableListOf<LineupPlayer>()
            val lineCounts = linkedMapOf<Int, Int>()

            for (p in 0 until ps.length()) {
                val po = ps.optJSONObject(p) ?: continue
                val first = po.optString("Fn").trim()
                val last = po.optString("Ln").trim()
                val fullName = listOf(first, last).filter { it.isNotBlank() }.joinToString(" ")
                    .ifBlank { po.optString("Snm", "Player") }
                val shortName = if (last.isNotBlank()) last else fullName
                val posCode = po.optInt("Pos", 0)
                val posName = po.optString("Pon").ifBlank { positionName(posCode) }
                val jersey = po.optString("Snu", po.optInt("Snu", 0).takeIf { it > 0 }?.toString().orEmpty())
                val fpStr = po.optString("Fp")
                val rowIdx = fpStr.substringBefore(":").toIntOrNull() ?: posCode
                if (rowIdx in 2..5) {
                    lineCounts[rowIdx] = (lineCounts[rowIdx] ?: 0) + 1
                }
                val imgFile = po.optString("imageUrl").trim()
                val headshot = if (imgFile.isNotBlank() && imgFile != "null") {
                    "$BADGE_BASE$imgFile"
                } else null

                val player = LineupPlayer(
                    id = po.optString("Pid", "${tnb}_$p"),
                    name = fullName,
                    shortName = shortName,
                    jersey = jersey,
                    position = posName,
                    positionAbbr = posAbbr(posName),
                    isStarter = true,
                    formationPlace = rowIdx * 10 + p,
                    headshotUrl = headshot
                )
                starters.add(player)
            }

            // Collect substitutes from top-level Subs[] if matched by Tnb
            for (s in 0 until subsArr.length()) {
                val subObj = subsArr.optJSONObject(s) ?: continue
                if (subObj.optInt("Tnb", -1) != tnb) continue
                val sPs = subObj.optJSONArray("Ps") ?: JSONArray()
                for (k in 0 until sPs.length()) {
                    val po = sPs.optJSONObject(k) ?: continue
                    val fullName = listOf(po.optString("Fn"), po.optString("Ln")).filter { it.isNotBlank() }.joinToString(" ")
                        .ifBlank { po.optString("Snm", "Substitute") }
                    val posName = po.optString("Pon").ifBlank { positionName(po.optInt("Pos", 0)) }
                    substitutes.add(
                        LineupPlayer(
                            id = po.optString("Pid", "sub_${tnb}_$k"),
                            name = fullName,
                            shortName = po.optString("Ln").ifBlank { fullName },
                            jersey = po.optString("Snu", ""),
                            position = posName,
                            positionAbbr = posAbbr(posName),
                            isStarter = false,
                            formationPlace = 100 + k
                        )
                    )
                }
            }

            val formationStr = lineCounts.entries
                .sortedBy { it.key }
                .map { it.value.toString() }
                .joinToString("-")

            val lineup = TeamLineup(
                teamId = if (isHome) match.homeTeamId else match.awayTeamId,
                teamName = if (isHome) match.homeTeam else match.awayTeam,
                teamAbbr = if (isHome) match.homeAbbr else match.awayAbbr,
                isHome = isHome,
                formation = formationStr,
                colorHex = "",
                starters = starters.sortedBy { it.formationPlace },
                substitutes = substitutes
            )
            if (isHome) home = lineup else away = lineup
        }
        return home to away
    }

    private fun parseStatistics(statJson: JSONObject?): List<MatchStatComparison> {
        val statArr = statJson?.optJSONArray("Stat") ?: return emptyList()
        if (statArr.length() < 2) return emptyList()
        val homeObj = (0 until statArr.length()).mapNotNull { statArr.optJSONObject(it) }.firstOrNull { it.optInt("Tnb") == 1 }
            ?: statArr.optJSONObject(0) ?: return emptyList()
        val awayObj = (0 until statArr.length()).mapNotNull { statArr.optJSONObject(it) }.firstOrNull { it.optInt("Tnb") == 2 }
            ?: statArr.optJSONObject(1) ?: return emptyList()

        val defs = listOf(
            Triple("Pss", "Possession", true),
            Triple("Shon", "Shots on Target", false),
            Triple("Shof", "Shots off Target", false),
            Triple("Shbl", "Blocked Shots", false),
            Triple("Cos", "Corners", false),
            Triple("Fls", "Fouls Committed", false),
            Triple("Ofs", "Offsides", false),
            Triple("Gks", "Goalkeeper Saves", false),
            Triple("Ycs", "Yellow Cards", false),
            Triple("Rcs", "Red Cards", false),
            Triple("Ths", "Throw-ins", false)
        )

        return defs.mapNotNull { (key, label, isPct) ->
            if (!homeObj.has(key) && !awayObj.has(key)) return@mapNotNull null
            val h = homeObj.optInt(key, 0)
            val a = awayObj.optInt(key, 0)
            val total = (h + a).toFloat()
            val frac = if (total > 0f) (h / total).coerceIn(0f, 1f) else 0.5f
            MatchStatComparison(
                label = label,
                homeValue = if (isPct) "$h%" else h.toString(),
                awayValue = if (isPct) "$a%" else a.toString(),
                homeFraction = frac
            )
        }
    }

    private fun buildLiveScoreReport(
        sbJson: JSONObject?,
        incJson: JSONObject?,
        statJson: JSONObject?,
        match: SportyMatchItem
    ): MatchReportArticle {
        val venueName = sbJson?.optJSONObject("Venue")?.optString("Vnm").orEmpty()
            .ifBlank { sbJson?.optJSONObject("Venue")?.optString("Nm").orEmpty() }
        val tr1 = incJson?.optString("Tr1").orEmpty().ifBlank { match.homeScore }
        val tr2 = incJson?.optString("Tr2").orEmpty().ifBlank { match.awayScore }
        val trh1 = incJson?.optString("Trh1").orEmpty()
        val trh2 = incJson?.optString("Trh2").orEmpty()
        val statArr = statJson?.optJSONArray("Stat")
        val hPss = statArr?.optJSONObject(0)?.optInt("Pss", -1) ?: -1
        val aPss = statArr?.optJSONObject(1)?.optInt("Pss", -1) ?: -1

        val body = buildString {
            append("${match.homeTeam} vs ${match.awayTeam} in ${match.leagueName}.")
            if (match.status != MatchStatus.UPCOMING) {
                append("\n\nCurrent / Final Score: ${match.homeTeam} $tr1 - $tr2 ${match.awayTeam} (${match.statusDetail}).")
            } else {
                append("\n\nKickoff: ${SportyTvRepository.formatLocalDateTime(match.kickoffUtcMs)}.")
            }
            if (trh1.isNotBlank() && trh2.isNotBlank()) {
                append("\nHalf-time Score: $trh1 - $trh2.")
            }
            if (venueName.isNotBlank()) {
                append("\nVenue: $venueName.")
            }
            if (hPss >= 0 && aPss >= 0) {
                append("\nPossession: ${match.homeAbbr} $hPss% vs ${match.awayAbbr} $aPss%.")
            }
            append("\n\nAll match data, clubs, badges, lineups, and statistics are synced in-app with no external redirects.")
            append("\n\nCredit: LiveScore.com Public Match Data")
        }

        return MatchReportArticle(
            headline = if (match.status == MatchStatus.UPCOMING) {
                "${match.homeTeam} vs ${match.awayTeam} — Match Preview"
            } else {
                "${match.homeTeam} $tr1-$tr2 ${match.awayTeam} — Live Match Summary"
            },
            description = "${match.leagueName} • ${match.statusDetail}",
            body = body,
            byline = "LiveScore Match Desk • Viki’s Sports Hub",
            imageUrl = null
        )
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

    private fun buildBadgeUrl(img: String?): String? {
        val clean = img?.trim().orEmpty()
        if (clean.isBlank() || clean == "null") return null
        val url = if (clean.startsWith("http")) clean else "$BADGE_BASE$clean"
        return url.takeIf { LiveNewsRepository.isSafeHttpUrl(it) }
    }

    private fun parseEsdUtc(esd: Long): Long {
        if (esd <= 0L) return 0L
        return try {
            val sdf = SimpleDateFormat("yyyyMMddHHmmss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(esd.toString())?.time ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    private fun parseStatus(eps: String, esid: Int, forceLive: Boolean): MatchStatus {
        val u = eps.uppercase(Locale.US)
        return when {
            u in setOf("FT", "AET", "AP", "AWD", "WO", "ABAN.", "CANC.", "FINAL") -> MatchStatus.FINISHED
            u == "NS" || u == "POSTP." || u == "TBA" -> MatchStatus.UPCOMING
            u == "HT" || u in setOf("Q1", "Q2", "Q3", "Q4", "OT", "1Q", "2Q", "3Q", "4Q") || u.contains("'") || esid == 3 || esid == 4 || forceLive -> MatchStatus.LIVE
            esid == 6 -> MatchStatus.FINISHED
            else -> MatchStatus.UPCOMING
        }
    }

    private fun mapRegionGroup(country: String, stage: String): String {
        val c = "$country $stage".lowercase(Locale.US)
        return when {
            c.contains("nigeria") || c.contains("caf") || c.contains("afcon") || c.contains("africa") ||
                c.contains("egypt") || c.contains("ghana") || c.contains("south africa") || c.contains("morocco") ->
                "Nigeria & Africa"
            c.contains("saudi") -> "Saudi Arabia"
            c.contains("england") || c.contains("spain") || c.contains("italy") || c.contains("germany") ||
                c.contains("france") || c.contains("belgium") || c.contains("portugal") || c.contains("netherlands") ||
                c.contains("scotland") || c.contains("champions league") || c.contains("europa") || c.contains("turkey") ->
                "Europe"
            else -> "World"
        }
    }

    private fun isMarqueeLeague(country: String, stage: String): Boolean {
        val s = "$country $stage".lowercase(Locale.US)
        return s.contains("premier league") || s.contains("champions league") || s.contains("la liga") ||
            s.contains("serie a") || s.contains("bundesliga") || s.contains("ligue 1") ||
            s.contains("npfl") || s.contains("nigeria") || s.contains("saudi pro") || s.contains("nba")
    }

    private fun isSportyFeatured(country: String, stage: String): Boolean {
        val s = "$country $stage".lowercase(Locale.US)
        return s.contains("nigeria") || s.contains("npfl") || s.contains("belgium") ||
            s.contains("j1 league") || s.contains("japan") || s.contains("a-league")
    }

    private fun mapToKnownLeagueCode(country: String, stage: String, fallback: String, sport: SportKind): String {
        val c = country.lowercase(Locale.US)
        val s = stage.lowercase(Locale.US)
        if (sport == SportKind.BASKETBALL) {
            return if (c.contains("nba") || s.contains("nba")) "nba" else "ls_bb_$fallback"
        }
        return when {
            c.contains("england") && s == "premier league" -> "eng.1"
            c.contains("england") && s == "championship" -> "eng.2"
            c.contains("england") && s.contains("fa cup") -> "eng.fa"
            c.contains("spain") && s.contains("laliga") -> "esp.1"
            c.contains("italy") && s == "serie a" -> "ita.1"
            c.contains("germany") && s == "bundesliga" -> "ger.1"
            c.contains("france") && s == "ligue 1" -> "fra.1"
            c.contains("nigeria") && (s.contains("npfl") || s.contains("premier")) -> "nga.1"
            c.contains("saudi") && s.contains("pro league") -> "ksa.1"
            c.contains("belgium") && s.contains("pro league") -> "bel.1"
            c.contains("portugal") && s.contains("primeira") -> "por.1"
            c.contains("netherlands") && s.contains("eredivisie") -> "ned.1"
            c.contains("scotland") && s.contains("premiership") -> "sco.1"
            c.contains("turkey") && s.contains("super lig") -> "tur.1"
            c.contains("brazil") && s.contains("serie a") -> "bra.1"
            c.contains("argentina") -> "arg.1"
            c.contains("mexico") && s.contains("liga mx") -> "mex.1"
            c.contains("usa") && s.contains("mls") -> "usa.1"
            c.contains("japan") && s.contains("j1") -> "jpn.1"
            c.contains("australia") && s.contains("a-league") && !s.contains("women") -> "aus.1"
            s.contains("champions league") && !c.contains("caf") -> "uefa.champions"
            s.contains("europa league") -> "uefa.europa"
            s.contains("conference league") -> "uefa.europa.conf"
            else -> "ls_$fallback"
        }
    }

    private fun incidentLabel(code: Int): String = when (code) {
        36 -> "Goal"
        37 -> "Penalty Goal"
        39 -> "Own Goal"
        43 -> "Yellow Card"
        44 -> "Second Yellow / Red Card"
        45 -> "Red Card"
        62 -> "Missed Penalty"
        63 -> "Assist"
        else -> "Match Event"
    }

    private fun positionName(pos: Int): String = when (pos) {
        1 -> "Goalkeeper"
        2 -> "Defender"
        3 -> "Midfielder"
        4 -> "Forward"
        else -> "Player"
    }

    private fun posAbbr(name: String): String = when {
        name.contains("goal", true) -> "GK"
        name.contains("def", true) -> "DEF"
        name.contains("mid", true) -> "MID"
        name.contains("for", true) || name.contains("strik", true) || name.contains("wing", true) -> "FWD"
        else -> name.take(3).uppercase(Locale.US)
    }

    companion object {
        const val ID_PREFIX = "ls_"
        private const val BASE_API = "https://prod-public-api.livescore.com/v1/api/app"
        private const val BADGE_BASE = "https://lsm-static-prod.livescore.com/high/"
        private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        private val DATE_FMT = ThreadLocal.withInitial {
            SimpleDateFormat("yyyyMMdd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
        }
    }
}
