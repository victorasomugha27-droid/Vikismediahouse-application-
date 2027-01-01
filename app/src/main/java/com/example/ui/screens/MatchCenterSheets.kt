package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClubProfileState
import com.example.data.FollowTargetType
import com.example.data.LineupPlayer
import com.example.data.MatchDetailSummary
import com.example.data.MatchPick
import com.example.data.MatchPredictionTally
import com.example.data.MatchStatus
import com.example.data.RecentMeetingRow
import com.example.data.SportKind
import com.example.data.SportyMatchItem
import com.example.data.SportyTvRepository
import com.example.data.TeamLineup
import com.example.data.VideoSource
import com.example.ui.components.InAppVideoPlayer
import com.example.ui.components.SmartEditorialImage
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.SportsArenaNavy
import com.example.ui.theme.SportsLiveRed
import com.example.ui.theme.SportsPitchGreen
import com.example.ui.theme.SportsSoftSurface
import com.example.ui.theme.WarmGold

/**
 * Google-style Match Detail Sheet — 100% in-app (zero external redirect links).
 * Tabs: Commentary | Lineups (pitch formation!) | Stats | H2H & Form | Report & Video
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RichMatchDetailSheet(
    match: SportyMatchItem,
    summary: MatchDetailSummary?,
    isHomeFollowed: Boolean,
    isAwayFollowed: Boolean,
    isLeagueFollowed: Boolean,
    onToggleFollow: (String, FollowTargetType, SportKind, String, String, String?, Boolean) -> Unit,
    onOpenClubProfile: (teamId: String, teamName: String, logoUrl: String?) -> Unit,
    onWatchFullscreen: (VideoSource) -> Unit,
    isReminded: Boolean = false,
    onToggleReminder: () -> Unit = {},
    matchPrediction: MatchPredictionTally? = null,
    onSubmitPrediction: (MatchPick) -> Unit = {},
    onDismiss: () -> Unit
) {
    var innerTab by remember(match.id) { mutableIntStateOf(0) }
    val innerTabs = listOf("Commentary", "Lineups", "Stats", "H2H & Form", "Report")

    val videoSource: VideoSource? = remember(match, summary?.videoStreamUrl, summary?.youtubeHighlightId) {
        val summaryStreamUrl = summary?.videoStreamUrl?.takeIf { it.isNotBlank() }
        val summaryYoutubeId = summary?.youtubeHighlightId?.takeIf { it.isNotBlank() }
        when {
            !match.streamUrl.isNullOrBlank() -> VideoSource.DirectStream(
                url = match.streamUrl,
                title = "${match.homeTeam} vs ${match.awayTeam}",
                subtitle = "${match.leagueName} • ${match.statusDetail}",
                isLive = match.status == MatchStatus.LIVE
            )
            summaryStreamUrl != null -> VideoSource.DirectStream(
                url = summaryStreamUrl,
                title = "${match.homeTeam} vs ${match.awayTeam}",
                subtitle = "Official Match Highlights",
                isLive = false
            )
            !match.youtubeVideoId.isNullOrBlank() -> VideoSource.YouTube(
                videoId = match.youtubeVideoId,
                title = match.highlightLabel ?: "${match.homeTeam} vs ${match.awayTeam}",
                subtitle = match.leagueName,
                isLive = match.status == MatchStatus.LIVE
            )
            summaryYoutubeId != null && summary != null -> VideoSource.YouTube(
                videoId = summaryYoutubeId,
                title = summary.youtubeHighlightTitle.ifBlank { "${match.homeTeam} vs ${match.awayTeam} Highlights" },
                subtitle = buildString {
                    if (summary.youtubeHighlightChannel.isNotBlank()) append(summary.youtubeHighlightChannel).append(" • ")
                    append("In-App YouTube Highlights")
                },
                isLive = false
            )
            else -> null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Scoreboard Arena Header (tap either club badge to view Squad & Records!)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SportsArenaNavy,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(match.leagueName, style = MaterialTheme.typography.labelMedium, color = WarmGold, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (match.status == MatchStatus.LIVE) SportsLiveRed else Color.White.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (match.status == MatchStatus.LIVE && match.displayClock.isNotBlank()) {
                                    "LIVE ${match.displayClock}"
                                } else match.statusDetail.ifBlank { match.status.label }.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = IvoryBright,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenClubProfile(match.homeTeamId, match.homeTeam, match.homeLogoUrl) }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            SmartEditorialImage(
                                imageUrl = match.homeLogoUrl,
                                fallbackResId = R.drawable.img_sports_arena,
                                contentDescription = match.homeTeam,
                                isLogo = true,
                                logoPadding = 5.dp,
                                modifier = Modifier.size(72.dp).clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(match.homeTeam, style = MaterialTheme.typography.labelMedium, color = IvoryBright, textAlign = TextAlign.Center, maxLines = 2)
                            if (match.homeRecord.isNotBlank()) {
                                Text(match.homeRecord, style = MaterialTheme.typography.labelSmall, color = WarmGold.copy(alpha = 0.85f))
                            }
                            Text("View squad", style = MaterialTheme.typography.labelSmall, color = Ivory.copy(alpha = 0.65f), fontSize = 10.sp)
                        }
                        Text(
                            text = if (match.status == MatchStatus.UPCOMING) "VS" else "${match.homeScore}  :  ${match.awayScore}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenClubProfile(match.awayTeamId, match.awayTeam, match.awayLogoUrl) }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            SmartEditorialImage(
                                imageUrl = match.awayLogoUrl,
                                fallbackResId = R.drawable.img_sports_arena,
                                contentDescription = match.awayTeam,
                                isLogo = true,
                                logoPadding = 5.dp,
                                modifier = Modifier.size(72.dp).clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(match.awayTeam, style = MaterialTheme.typography.labelMedium, color = IvoryBright, textAlign = TextAlign.Center, maxLines = 2)
                            if (match.awayRecord.isNotBlank()) {
                                Text(match.awayRecord, style = MaterialTheme.typography.labelSmall, color = WarmGold.copy(alpha = 0.85f))
                            }
                            Text("View squad", style = MaterialTheme.typography.labelSmall, color = Ivory.copy(alpha = 0.65f), fontSize = 10.sp)
                        }
                    }
                    Text(
                        text = SportyTvRepository.formatLocalDateTime(match.kickoffUtcMs) +
                            if (match.venue.isNotBlank()) " • ${match.venue}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = Ivory.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Follow Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onToggleFollow(match.homeTeamId.ifBlank { match.homeAbbr }, FollowTargetType.TEAM, match.sport, match.homeTeam, match.leagueName, match.homeLogoUrl, isHomeFollowed) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (isHomeFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(match.homeAbbr.ifBlank { "Home" }, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onToggleFollow(match.awayTeamId.ifBlank { match.awayAbbr }, FollowTargetType.TEAM, match.sport, match.awayTeam, match.leagueName, match.awayLogoUrl, isAwayFollowed) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (isAwayFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(match.awayAbbr.ifBlank { "Away" }, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onToggleFollow(match.leagueCode, FollowTargetType.LEAGUE, match.sport, match.leagueName, match.regionGroup, null, isLeagueFollowed) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (isLeagueFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("League", maxLines = 1)
                }
            }

            // Kickoff Reminder (Upcoming fixtures)
            if (match.status == MatchStatus.UPCOMING) {
                OutlinedButton(
                    onClick = onToggleReminder,
                    border = BorderStroke(1.dp, if (isReminded) WarmGold else SportsArenaNavy.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = if (isReminded) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                        contentDescription = null,
                        tint = if (isReminded) WarmGold else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isReminded) "Kickoff Reminder Set (15 min before)" else "Remind Me Before Kickoff"
                    )
                }
            }

            // Community Match Prediction Bar (Home / Draw / Away)
            if (match.status != MatchStatus.FINISHED) {
                val options = if (match.sport == SportKind.BASKETBALL) {
                    listOf(MatchPick.HOME, MatchPick.AWAY)
                } else {
                    listOf(MatchPick.HOME, MatchPick.DRAW, MatchPick.AWAY)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Who wins?",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${matchPrediction?.totalVotes ?: 0} predictions",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            options.forEach { pick ->
                                val isMine = matchPrediction?.myPick == pick
                                val pct = matchPrediction?.percentFor(pick) ?: 0
                                val label = when (pick) {
                                    MatchPick.HOME -> match.homeAbbr.ifBlank { "Home" }
                                    MatchPick.DRAW -> "Draw"
                                    MatchPick.AWAY -> match.awayAbbr.ifBlank { "Away" }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isMine) SportsArenaNavy else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        width = if (isMine) 1.5.dp else 1.dp,
                                        color = if (isMine) WarmGold else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onSubmitPrediction(pick) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMine) WarmGold else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        if ((matchPrediction?.totalVotes ?: 0) > 0) {
                                            Text(
                                                text = "$pct%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isMine) IvoryBright else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Match Center Inner Tabs
            ScrollableTabRow(
                selectedTabIndex = innerTab,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = SportsArenaNavy,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[innerTab]),
                        color = WarmGold,
                        height = 3.dp
                    )
                }
            ) {
                innerTabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = innerTab == idx,
                        onClick = { innerTab = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (innerTab == idx) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (summary == null || summary.isLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = SportsArenaNavy)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Loading live match commentary, formations & stats...", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    when (innerTab) {
                        0 -> CommentarySection(match, summary)
                        1 -> LineupsAndFormationsSection(summary, onOpenClubProfile)
                        2 -> MatchStatsSection(match, summary)
                        3 -> HeadToHeadAndFormSection(match, summary)
                        else -> ReportAndHighlightsSection(match, summary, videoSource, onWatchFullscreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentarySection(match: SportyMatchItem, summary: MatchDetailSummary) {
    if (summary.commentary.isNotEmpty()) {
        Text(
            text = "LIVE WRITTEN COMMENTARY (${summary.commentary.size})",
            style = MaterialTheme.typography.labelMedium,
            color = SportsArenaNavy,
            fontWeight = FontWeight.Bold
        )
        summary.commentary.forEach { entry ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (entry.isKeyEvent) SportsSoftSurface else MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (entry.isKeyEvent) WarmGold.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (entry.isKeyEvent) SportsArenaNavy else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.width(48.dp)
                    ) {
                        Text(
                            text = entry.clockDisplay.ifBlank { "•" },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (entry.isKeyEvent) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = entry.text,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (entry.isKeyEvent) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    } else if (match.keyEvents.isNotEmpty()) {
        Text("KEY MATCH EVENTS", style = MaterialTheme.typography.labelMedium, color = SportsArenaNavy, fontWeight = FontWeight.Bold)
        match.keyEvents.forEach { ev ->
            Surface(shape = RoundedCornerShape(10.dp), color = SportsSoftSurface, modifier = Modifier.fillMaxWidth()) {
                Text("• $ev", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
            }
        }
    } else {
        InfoNoticeBox(
            summary.errorMessage ?: "Minute-by-minute written commentary updates automatically once kickoff approaches."
        )
    }
}

@Composable
private fun LineupsAndFormationsSection(
    summary: MatchDetailSummary,
    onOpenClubProfile: (String, String, String?) -> Unit
) {
    val home = summary.homeLineup
    val away = summary.awayLineup
    var selectedSide by remember { mutableIntStateOf(0) } // 0=Home, 1=Away

    if ((home == null || home.starters.isEmpty()) && (away == null || away.starters.isEmpty())) {
        InfoNoticeBox("Starting XI formations and lineups publish roughly 60 minutes before kickoff.")
        return
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (home != null) {
            OutlinedButton(
                onClick = { selectedSide = 0 },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${home.teamAbbr}" + if (home.formation.isNotBlank()) " (${home.formation})" else "",
                    fontWeight = if (selectedSide == 0) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
        if (away != null) {
            OutlinedButton(
                onClick = { selectedSide = 1 },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${away.teamAbbr}" + if (away.formation.isNotBlank()) " (${away.formation})" else "",
                    fontWeight = if (selectedSide == 1) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }

    val active = if (selectedSide == 0) home ?: away else away ?: home
    active?.let { lineup ->
        // Visual Tactical Pitch Formation Board
        TacticalFormationPitch(lineup = lineup)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STARTING XI • ${lineup.formation.ifBlank { "Lineup" }}",
                style = MaterialTheme.typography.labelMedium,
                color = SportsArenaNavy,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Club squad →",
                style = MaterialTheme.typography.labelSmall,
                color = SportsPitchGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onOpenClubProfile(lineup.teamId, lineup.teamName, null) }
            )
        }
        lineup.starters.forEach { p -> PlayerRowCard(p) }

        if (lineup.substitutes.isNotEmpty()) {
            Text(
                text = "SUBSTITUTES (${lineup.substitutes.size})",
                style = MaterialTheme.typography.labelMedium,
                color = SportsArenaNavy,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )
            lineup.substitutes.forEach { p -> PlayerRowCard(p) }
        }
    }
}

@Composable
private fun TacticalFormationPitch(lineup: TeamLineup) {
    val lines = remember(lineup.formation, lineup.starters) {
        val parsed = lineup.formation.split("-").mapNotNull { it.trim().toIntOrNull() }.filter { it > 0 }
        val starters = lineup.starters
        if (parsed.isNotEmpty() && starters.size >= 1 + parsed.sum()) {
            buildList {
                add(listOf(starters.first()))
                var idx = 1
                for (count in parsed) {
                    val end = (idx + count).coerceAtMost(starters.size)
                    add(starters.subList(idx, end))
                    idx = end
                }
            }
        } else {
            starters.chunked(3).take(4)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SportsPitchGreen)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = Stroke(width = 3f)
            val lineColor = Color.White.copy(alpha = 0.35f)
            drawRect(color = lineColor, topLeft = Offset(12f, 12f), size = Size(size.width - 24f, size.height - 24f), style = stroke)
            drawLine(color = lineColor, start = Offset(12f, size.height / 2f), end = Offset(size.width - 12f, size.height / 2f), strokeWidth = 3f)
            drawCircle(color = lineColor, radius = size.minDimension * 0.14f, center = Offset(size.width / 2f, size.height / 2f), style = stroke)
            drawRect(
                color = lineColor,
                topLeft = Offset(size.width * 0.25f, 12f),
                size = Size(size.width * 0.5f, size.height * 0.18f),
                style = stroke
            )
            drawRect(
                color = lineColor,
                topLeft = Offset(size.width * 0.25f, size.height * 0.82f - 12f),
                size = Size(size.width * 0.5f, size.height * 0.18f),
                style = stroke
            )
        }
        Column(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            lines.forEach { rowPlayers ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowPlayers.forEach { p ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(66.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = SportsArenaNavy,
                                border = BorderStroke(1.5.dp, WarmGold),
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = p.jersey.ifBlank { p.positionAbbr.take(2) },
                                        color = IvoryBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = p.shortName.substringAfter(". ").ifBlank { p.shortName },
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerRowCard(p: LineupPlayer) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = SportsArenaNavy,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(p.jersey.ifBlank { "-" }, color = WarmGold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(p.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = listOf(p.position, if (p.subbedIn) "Sub In" else "", if (p.subbedOut) "Sub Out" else "")
                    .filter { it.isNotBlank() }.joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (p.statsLine.isNotBlank()) {
            Text(p.statsLine, style = MaterialTheme.typography.labelSmall, color = SportsPitchGreen, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MatchStatsSection(match: SportyMatchItem, summary: MatchDetailSummary) {
    if (summary.stats.isEmpty()) {
        InfoNoticeBox("Team match statistics (possession, shots, corners, fouls, cards) appear once live play begins.")
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(match.homeTeam, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SportsArenaNavy)
        Text(match.awayTeam, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SportsPitchGreen)
    }
    summary.stats.forEach { st ->
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(st.homeValue, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SportsArenaNavy)
                Text(st.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(st.awayValue, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SportsPitchGreen)
            }
            LinearProgressIndicator(
                progress = { st.homeFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = SportsArenaNavy,
                trackColor = SportsPitchGreen.copy(alpha = 0.55f)
            )
        }
    }
}

@Composable
private fun HeadToHeadAndFormSection(match: SportyMatchItem, summary: MatchDetailSummary) {
    if (summary.headToHead.isNotEmpty()) {
        Text("HEAD-TO-HEAD MEETINGS", style = MaterialTheme.typography.labelMedium, color = SportsArenaNavy, fontWeight = FontWeight.Bold)
        summary.headToHead.forEach { r -> RecentMeetingItemRow(r) }
    }
    if (summary.homeRecentForm.isNotEmpty()) {
        Text("${match.homeTeam.uppercase()} — LAST 5", style = MaterialTheme.typography.labelMedium, color = SportsArenaNavy, fontWeight = FontWeight.Bold)
        summary.homeRecentForm.forEach { r -> RecentMeetingItemRow(r) }
    }
    if (summary.awayRecentForm.isNotEmpty()) {
        Text("${match.awayTeam.uppercase()} — LAST 5", style = MaterialTheme.typography.labelMedium, color = SportsArenaNavy, fontWeight = FontWeight.Bold)
        summary.awayRecentForm.forEach { r -> RecentMeetingItemRow(r) }
    }
    if (summary.headToHead.isEmpty() && summary.homeRecentForm.isEmpty() && summary.awayRecentForm.isEmpty()) {
        InfoNoticeBox("Head-to-head and recent form history are not published by the free feed for this fixture yet.")
    }
}

@Composable
private fun RecentMeetingItemRow(r: RecentMeetingRow) {
    val badgeColor = when (r.resultTag) {
        "W" -> SportsPitchGreen
        "L" -> SportsLiveRed
        "D" -> Color(0xFFB8860B)
        else -> SportsArenaNavy
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SportsSoftSurface, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (r.dateLabel.isNotBlank()) {
            Text(r.dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(50.dp))
        }
        Text(r.opponentOrMatchup, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Text(r.score, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SportsArenaNavy, modifier = Modifier.padding(horizontal = 8.dp))
        if (r.resultTag.isNotBlank()) {
            Surface(shape = CircleShape, color = badgeColor, modifier = Modifier.size(22.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(r.resultTag.take(1), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ReportAndHighlightsSection(
    match: SportyMatchItem,
    summary: MatchDetailSummary,
    videoSource: VideoSource?,
    onWatchFullscreen: (VideoSource) -> Unit
) {
    if (videoSource != null) {
        val label = if (videoSource is VideoSource.YouTube) {
            "YOUTUBE MATCH HIGHLIGHTS (IN-APP)"
        } else {
            "IN-APP HIGHLIGHTS & BROADCAST"
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = SportsArenaNavy, fontWeight = FontWeight.Bold)
        InAppVideoPlayer(source = videoSource)
        if (videoSource is VideoSource.YouTube) {
            Text(
                text = "${videoSource.title} • ${videoSource.subtitle}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Button(
            onClick = { onWatchFullscreen(videoSource) },
            colors = ButtonDefaults.buttonColors(containerColor = SportsArenaNavy),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Open Fullscreen Player")
        }
    } else {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SportsSoftSurface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = SportsArenaNavy, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (match.status == MatchStatus.FINISHED) "No YouTube Highlights Found Yet" else "Live Stream Not Linked",
                        style = MaterialTheme.typography.titleSmall,
                        color = SportsArenaNavy
                    )
                    Text(
                        text = if (match.status == MatchStatus.FINISHED) {
                            "No YouTube highlight found for this finished match yet. All match commentary, stats, lineups, and reports remain right here in the app."
                        } else {
                            "YouTube highlights are searched automatically once a match finishes. Live commentary, stats, and lineups stay inside the app."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    summary.report?.let { report ->
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        if (!report.imageUrl.isNullOrBlank()) {
            SmartEditorialImage(
                imageUrl = report.imageUrl,
                fallbackResId = R.drawable.img_sports_arena,
                contentDescription = report.headline,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Text("Photo: ESPN Sports Desk", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(report.headline, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SportsArenaNavy)
        if (report.byline.isNotBlank()) {
            Text(report.byline, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(report.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    } ?: if (match.matchSummaryNote.isNotBlank()) {
        Text(match.matchSummaryNote, style = MaterialTheme.typography.bodyMedium)
    } else Unit
}

/**
 * Club Profile Modal Sheet — Club Record, Venue, Next Fixture, Full Squad Roster (100% in-app).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubProfileSheet(
    state: ClubProfileState,
    isFollowed: Boolean,
    sport: SportKind,
    onToggleFollow: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SportsArenaNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmartEditorialImage(
                        imageUrl = state.logoUrl,
                        fallbackResId = R.drawable.img_sports_arena,
                        contentDescription = state.teamName,
                        isLogo = true,
                        logoPadding = 5.dp,
                        modifier = Modifier.size(72.dp).clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.teamName, style = MaterialTheme.typography.titleLarge, color = IvoryBright, fontWeight = FontWeight.Bold)
                        if (state.standingSummary.isNotBlank()) {
                            Text(state.standingSummary, style = MaterialTheme.typography.labelMedium, color = WarmGold)
                        }
                        if (state.recordSummary.isNotBlank()) {
                            Text("Record: ${state.recordSummary}", style = MaterialTheme.typography.labelSmall, color = Ivory.copy(alpha = 0.85f))
                        }
                    }
                    OutlinedButton(onClick = onToggleFollow) {
                        Icon(if (isFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null, tint = if (isFollowed) SportsLiveRed else WarmGold, modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (state.isLoading) {
                Row(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = SportsArenaNavy)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Loading club records & squad players...", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                if (state.venue.isNotBlank() || state.nextFixtureLabel.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SportsSoftSurface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (state.venue.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Stadium, contentDescription = null, tint = SportsArenaNavy, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(state.venue, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                }
                            }
                            if (state.nextFixtureLabel.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = SportsPitchGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Next: ${state.nextFixtureLabel}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                if (state.records.isNotEmpty()) {
                    Text("CLUB RECORDS (${sport.label.uppercase()})", style = MaterialTheme.typography.labelMedium, color = SportsArenaNavy, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.records.take(4).forEach { rec ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(rec.value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SportsArenaNavy)
                                    Text(rec.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                    if (state.records.size > 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.records.drop(4).take(4).forEach { rec ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(rec.value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SportsPitchGreen)
                                        Text(rec.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }

                if (state.squad.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Groups, contentDescription = null, tint = SportsArenaNavy, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SQUAD PLAYERS (${state.squad.size})", style = MaterialTheme.typography.labelMedium, color = SportsArenaNavy, fontWeight = FontWeight.Bold)
                    }
                    state.squad.forEach { pl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!pl.headshotUrl.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SportsSoftSurface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    SmartEditorialImage(
                                        imageUrl = pl.headshotUrl,
                                        fallbackResId = R.drawable.img_sports_arena,
                                        contentDescription = pl.name,
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                                    )
                                }
                            } else {
                                Surface(shape = RoundedCornerShape(10.dp), color = SportsSoftSurface, modifier = Modifier.size(48.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = SportsArenaNavy, modifier = Modifier.size(24.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pl.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val meta = listOf(
                                    pl.position,
                                    pl.nationality,
                                    if (pl.age.isNotBlank()) "Age ${pl.age}" else "",
                                    pl.height
                                ).filter { it.isNotBlank() }.joinToString(" • ")
                                if (meta.isNotBlank()) {
                                    Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (pl.jersey.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(6.dp), color = SportsArenaNavy) {
                                    Text("#${pl.jersey}", color = WarmGold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                                }
                            }
                        }
                    }
                } else if (!state.errorMessage.isNullOrBlank()) {
                    InfoNoticeBox(state.errorMessage)
                } else {
                    InfoNoticeBox("The full squad roster for ${state.teamName} is not currently published by the free public feed. Standings, venue, and fixtures remain live above.")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun InfoNoticeBox(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SportsSoftSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp)
        )
    }
}
