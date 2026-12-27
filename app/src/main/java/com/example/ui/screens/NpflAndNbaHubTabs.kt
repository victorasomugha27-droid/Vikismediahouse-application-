package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CompetitionInfo
import com.example.data.FollowTargetType
import com.example.data.LeagueStandingRow
import com.example.data.LeagueTableState
import com.example.data.LeagueTeamSummary
import com.example.data.LiveNewsRepository
import com.example.data.MatchStatus
import com.example.data.SportKind
import com.example.data.SportyMatchItem
import com.example.data.SportyTvRepository
import com.example.data.TransferNewsItem
import com.example.data.TransferNewsState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SmartEditorialImage
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.SportsArenaNavy
import com.example.ui.theme.SportsArenaSlate
import com.example.ui.theme.SportsCourtOrange
import com.example.ui.theme.SportsLiveRed
import com.example.ui.theme.SportsPitchGreen
import com.example.ui.theme.SportsSoftSurface
import com.example.ui.theme.WarmGold

/**
 * Dedicated NPFL Hub (Nigeria Premier Football League — Abia Warriors, Enyimba & all 20 clubs).
 * Displays live 20-team standings, clubs directory, fixtures/results, and real-photo news & transfers.
 * Zero external redirects — everything reads and plays inside the app.
 */
@Composable
fun NpflHubTabContent(
    tableState: LeagueTableState?,
    teams: List<LeagueTeamSummary>,
    matches: List<SportyMatchItem>,
    newsState: TransferNewsState,
    followedIds: Set<String>,
    onOpenClub: (CompetitionInfo, String, String, String?) -> Unit,
    onToggleFollowTeam: (CompetitionInfo, String, String, String?, Boolean) -> Unit,
    onOpenMatch: (SportyMatchItem) -> Unit
) {
    val npflComp = remember { SportyTvRepository.COMPETITIONS.first { it.code == "nga.1" } }
    var sectionIdx by remember { mutableIntStateOf(0) } // 0=Table, 1=Clubs, 2=Fixtures, 3=News & Transfers
    var selectedArticle by remember { mutableStateOf<TransferNewsItem?>(null) }

    val npflMatches = remember(matches) {
        matches.filter { it.leagueCode == "nga.1" || it.leagueName.contains("NPFL", true) || it.leagueName.contains("Nigeria", true) }
    }
    val newsItems = when (newsState) {
        is TransferNewsState.Loaded -> newsState.items
        is TransferNewsState.Error -> newsState.cachedItems
        TransferNewsState.Loading -> emptyList()
    }
    val sections = listOf(
        "Table (${tableState?.rows?.size ?: 0})",
        "Clubs (${teams.size})",
        "Fixtures (${npflMatches.size})",
        "News & Transfers"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SportsPitchGreen),
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(SportsPitchGreen, SportsArenaNavy)))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "NIGERIA PREMIER FOOTBALL LEAGUE",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "NPFL Hub — Abia & Nigeria",
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live 20-club table featuring Abia Warriors & Enyimba, fixtures, results, and verified-photo news & transfers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Ivory.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections.indices.toList()) { idx ->
                    FilterChip(
                        selected = sectionIdx == idx,
                        onClick = { sectionIdx = idx },
                        label = { Text(sections[idx]) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SportsArenaNavy,
                            selectedLabelColor = WarmGold
                        ),
                        modifier = Modifier.testTag("npfl_section_$idx")
                    )
                }
            }
        }

        when (sectionIdx) {
            0 -> {
                if (tableState == null || tableState.isLoading) {
                    item { LoadingStateCard("Loading live 20-team NPFL standings...") }
                } else if (!tableState.errorMessage.isNullOrBlank() && tableState.rows.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "NPFL table unavailable",
                            message = tableState.errorMessage,
                            icon = Icons.Filled.EmojiEvents
                        )
                    }
                } else if (tableState.rows.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Standings updating",
                            message = tableState.note.ifBlank { "Pull down to sync the latest NPFL table." },
                            icon = Icons.Filled.EmojiEvents
                        )
                    }
                } else {
                    item {
                        LeaguePointsBarChart(
                            rows = tableState.rows,
                            sport = SportKind.FOOTBALL,
                            onSelectClub = { row ->
                                onOpenClub(npflComp, row.teamId, row.teamName, row.logoUrl)
                            }
                        )
                    }
                    item {
                        FootballStandingsCard(
                            title = "NPFL Live Table (${tableState.rows.size} Clubs)",
                            rows = tableState.rows,
                            followedIds = followedIds,
                            highlightKeywords = listOf("abia", "enyimba"),
                            onOpenClub = { row -> onOpenClub(npflComp, row.teamId, row.teamName, row.logoUrl) },
                            onToggleFollow = { row, followed ->
                                onToggleFollowTeam(npflComp, row.teamId, row.teamName, row.logoUrl, followed)
                            }
                        )
                    }
                    if (tableState.note.isNotBlank()) {
                        item {
                            Text(tableState.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            1 -> {
                if (teams.isEmpty()) {
                    item { LoadingStateCard("Loading all 20 NPFL clubs...") }
                } else {
                    items(teams.chunked(2), key = { r -> "npfl_c_" + r.joinToString("_") { it.teamId } }) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { team ->
                                val isAbia = team.name.contains("Abia", true) || team.name.contains("Enyimba", true)
                                val followed = followedIds.contains(team.teamId)
                                LeagueTeamGridCard(
                                    team = team,
                                    isHighlighted = isAbia,
                                    isFollowed = followed,
                                    onClick = { onOpenClub(npflComp, team.teamId, team.name, team.logoUrl) },
                                    onToggleFollow = {
                                        onToggleFollowTeam(npflComp, team.teamId, team.name, team.logoUrl, followed)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            2 -> {
                if (npflMatches.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No NPFL fixtures in current window",
                            message = "Upcoming and recent Nigeria Premier Football League fixtures appear automatically as matchdays are published.",
                            icon = Icons.Filled.Schedule
                        )
                    }
                } else {
                    items(npflMatches, key = { "npfl_m_${it.id}" }) { m ->
                        CompactFixtureRowCard(
                            match = m,
                            onClick = { onOpenMatch(m) }
                        )
                    }
                }
            }

            3 -> {
                when {
                    newsState is TransferNewsState.Loading && newsItems.isEmpty() -> {
                        item { LoadingStateCard("Loading verified NPFL news & transfer updates...") }
                    }
                    newsItems.isEmpty() -> {
                        item {
                            EmptyStateCard(
                                title = "No NPFL news loaded yet",
                                message = (newsState as? TransferNewsState.Error)?.message
                                    ?: "Pull down to refresh Vanguard NPFL, Daily Post NPFL & Enyimba updates.",
                                icon = Icons.Filled.Newspaper
                            )
                        }
                    }
                    else -> {
                        items(newsItems, key = { "npfl_n_${it.id}" }) { item ->
                            HubNewsPhotoCard(
                                item = item,
                                accentColor = SportsPitchGreen,
                                onClick = { selectedArticle = item }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedArticle?.let { article ->
        HubArticleReaderSheet(article = article, onDismiss = { selectedArticle = null })
    }
}

/**
 * Dedicated NBA Hub — Eastern Conference (15), Western Conference (15), all 30 teams,
 * NBA fixtures/results with auto YouTube highlights, and verified-photo NBA news.
 */
@Composable
fun NbaHubTabContent(
    tableState: LeagueTableState?,
    teams: List<LeagueTeamSummary>,
    matches: List<SportyMatchItem>,
    newsState: TransferNewsState,
    followedIds: Set<String>,
    onOpenClub: (CompetitionInfo, String, String, String?) -> Unit,
    onToggleFollowTeam: (CompetitionInfo, String, String, String?, Boolean) -> Unit,
    onOpenMatch: (SportyMatchItem) -> Unit
) {
    val nbaComp = remember { SportyTvRepository.COMPETITIONS.first { it.code == "nba" } }
    var sectionIdx by remember { mutableIntStateOf(0) } // 0=East, 1=West, 2=Teams, 3=Fixtures, 4=News
    var selectedArticle by remember { mutableStateOf<TransferNewsItem?>(null) }

    val eastRows = remember(tableState?.rows) {
        tableState?.rows.orEmpty().filter { it.groupLabel.contains("East", true) }
    }
    val westRows = remember(tableState?.rows) {
        tableState?.rows.orEmpty().filter { it.groupLabel.contains("West", true) }
    }
    val nbaMatches = remember(matches) {
        matches.filter { it.sport == SportKind.BASKETBALL || it.leagueCode == "nba" }
    }
    val newsItems = when (newsState) {
        is TransferNewsState.Loaded -> newsState.items
        is TransferNewsState.Error -> newsState.cachedItems
        TransferNewsState.Loading -> emptyList()
    }
    val sections = listOf(
        "Eastern (${eastRows.size})",
        "Western (${westRows.size})",
        "Teams (${teams.size})",
        "Fixtures (${nbaMatches.size})",
        "NBA News"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SportsCourtOrange),
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(SportsArenaNavy, SportsCourtOrange)))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SportsBasketball, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "NATIONAL BASKETBALL ASSOCIATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "NBA Conferences & Teams",
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live Eastern & Western Conference standings, all 30 teams with rosters, fixtures, highlights & verified-photo news.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Ivory.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections.indices.toList()) { idx ->
                    FilterChip(
                        selected = sectionIdx == idx,
                        onClick = { sectionIdx = idx },
                        label = { Text(sections[idx]) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (idx <= 1) SportsCourtOrange else SportsArenaNavy,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("nba_section_$idx")
                    )
                }
            }
        }

        when (sectionIdx) {
            0, 1 -> {
                val confRows = if (sectionIdx == 0) eastRows else westRows
                val confTitle = if (sectionIdx == 0) "Eastern Conference" else "Western Conference"
                if (tableState == null || tableState.isLoading) {
                    item { LoadingStateCard("Loading live $confTitle standings...") }
                } else if (confRows.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "$confTitle standings unavailable",
                            message = tableState.errorMessage ?: "Pull down to refresh live NBA conference standings.",
                            icon = Icons.Filled.SportsBasketball
                        )
                    }
                } else {
                    item {
                        LeaguePointsBarChart(
                            rows = confRows,
                            sport = SportKind.BASKETBALL,
                            onSelectClub = { row -> onOpenClub(nbaComp, row.teamId, row.teamName, row.logoUrl) }
                        )
                    }
                    item {
                        NbaConferenceStandingsCard(
                            title = "$confTitle (${confRows.size} Teams)",
                            rows = confRows,
                            followedIds = followedIds,
                            onOpenClub = { row -> onOpenClub(nbaComp, row.teamId, row.teamName, row.logoUrl) },
                            onToggleFollow = { row, followed ->
                                onToggleFollowTeam(nbaComp, row.teamId, row.teamName, row.logoUrl, followed)
                            }
                        )
                    }
                }
            }

            2 -> {
                if (teams.isEmpty()) {
                    item { LoadingStateCard("Loading all 30 NBA teams...") }
                } else {
                    items(teams.chunked(2), key = { r -> "nba_t_" + r.joinToString("_") { it.teamId } }) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { team ->
                                val followed = followedIds.contains(team.teamId)
                                LeagueTeamGridCard(
                                    team = team,
                                    isHighlighted = false,
                                    isFollowed = followed,
                                    onClick = { onOpenClub(nbaComp, team.teamId, team.name, team.logoUrl) },
                                    onToggleFollow = {
                                        onToggleFollowTeam(nbaComp, team.teamId, team.name, team.logoUrl, followed)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            3 -> {
                if (nbaMatches.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No NBA games in current schedule",
                            message = "Upcoming, live, and finished NBA games appear automatically when tips are scheduled.",
                            icon = Icons.Filled.Schedule
                        )
                    }
                } else {
                    items(nbaMatches, key = { "nba_m_${it.id}" }) { m ->
                        CompactFixtureRowCard(
                            match = m,
                            onClick = { onOpenMatch(m) }
                        )
                    }
                }
            }

            4 -> {
                when {
                    newsState is TransferNewsState.Loading && newsItems.isEmpty() -> {
                        item { LoadingStateCard("Loading verified NBA news from ESPN & BBC...") }
                    }
                    newsItems.isEmpty() -> {
                        item {
                            EmptyStateCard(
                                title = "No NBA news loaded yet",
                                message = (newsState as? TransferNewsState.Error)?.message
                                    ?: "Pull down to refresh ESPN NBA & BBC Basketball news.",
                                icon = Icons.Filled.Newspaper
                            )
                        }
                    }
                    else -> {
                        items(newsItems, key = { "nba_n_${it.id}" }) { item ->
                            HubNewsPhotoCard(
                                item = item,
                                accentColor = SportsCourtOrange,
                                onClick = { selectedArticle = item }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedArticle?.let { article ->
        HubArticleReaderSheet(article = article, onDismiss = { selectedArticle = null })
    }
}

@Composable
private fun FootballStandingsCard(
    title: String,
    rows: List<LeagueStandingRow>,
    followedIds: Set<String>,
    highlightKeywords: List<String>,
    onOpenClub: (LeagueStandingRow) -> Unit,
    onToggleFollow: (LeagueStandingRow, Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SportsSoftSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                Text("Club", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("P", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                Text("W", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                Text("GD", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(32.dp))
                Text("Pts", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                Spacer(modifier = Modifier.width(36.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            rows.forEach { row ->
                val followed = followedIds.contains(row.teamId)
                val highlighted = highlightKeywords.any { row.teamName.contains(it, ignoreCase = true) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (highlighted) WarmGold.copy(alpha = 0.14f) else Color.Transparent, RoundedCornerShape(6.dp))
                        .clickable { onOpenClub(row) }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(row.rank.toString(), style = MaterialTheme.typography.labelSmall, fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.width(24.dp))
                    if (!row.logoUrl.isNullOrBlank()) {
                        SmartEditorialImage(
                            imageUrl = row.logoUrl,
                            fallbackResId = null,
                            contentDescription = row.teamName,
                            isLogo = true,
                            logoPadding = 2.dp,
                            modifier = Modifier.size(36.dp).clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = row.teamName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(row.played, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                    Text(row.wins, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                    Text(row.goalDiffOrPct, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(32.dp))
                    Text(row.pointsOrGb, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SportsArenaNavy, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                    IconButton(onClick = { onToggleFollow(row, followed) }) {
                        Icon(
                            imageVector = if (followed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Follow ${row.teamName}",
                            tint = if (followed) SportsLiveRed else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            }
        }
    }
}

@Composable
private fun NbaConferenceStandingsCard(
    title: String,
    rows: List<LeagueStandingRow>,
    followedIds: Set<String>,
    onOpenClub: (LeagueStandingRow) -> Unit,
    onToggleFollow: (LeagueStandingRow, Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SportsSoftSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp))
                Text("Team", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("W", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                Text("L", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                Text("PCT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(38.dp))
                Text("GB", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                Text("DIFF", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            rows.forEach { row ->
                val followed = followedIds.contains(row.teamId)
                val isPlayoff = row.rank <= 6
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isPlayoff) SportsPitchGreen.copy(alpha = 0.06f) else Color.Transparent, RoundedCornerShape(6.dp))
                        .clickable { onOpenClub(row) }
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(row.rank.toString(), style = MaterialTheme.typography.labelSmall, fontWeight = if (isPlayoff) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.width(22.dp))
                    if (!row.logoUrl.isNullOrBlank()) {
                        SmartEditorialImage(
                            imageUrl = row.logoUrl,
                            fallbackResId = null,
                            contentDescription = row.teamName,
                            isLogo = true,
                            logoPadding = 2.dp,
                            modifier = Modifier.size(36.dp).clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = row.teamAbbr.ifBlank { row.teamName },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onToggleFollow(row, followed) }) {
                        Icon(
                            imageVector = if (followed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Follow ${row.teamName}",
                            tint = if (followed) SportsLiveRed else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(row.wins, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                    Text(row.losses, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
                    Text(row.goalDiffOrPct, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(38.dp))
                    Text(row.pointsOrGb, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                    Text(row.played, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SportsArenaNavy, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            }
            Text(
                text = "Tap any team to open its full roster, venue & records. Top 6 shaded for playoff seeds.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun LeagueTeamGridCard(
    team: LeagueTeamSummary,
    isHighlighted: Boolean,
    isFollowed: Boolean,
    onClick: () -> Unit,
    onToggleFollow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) WarmGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, if (isHighlighted) WarmGold else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                if (!team.logoUrl.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(68.dp)
                    ) {
                        SmartEditorialImage(
                            imageUrl = team.logoUrl,
                            fallbackResId = null,
                            contentDescription = team.name,
                            isLogo = true,
                            logoPadding = 5.dp,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    }
                } else {
                    Surface(shape = CircleShape, color = SportsArenaNavy, modifier = Modifier.size(68.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Groups, contentDescription = null, tint = WarmGold, modifier = Modifier.size(28.dp))
                        }
                    }
                }
                IconButton(onClick = onToggleFollow) {
                    Icon(
                        imageVector = if (isFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Follow ${team.name}",
                        tint = if (isFollowed) SportsLiveRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = team.name,
                style = MaterialTheme.typography.titleSmall,
                color = SportsArenaNavy,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isHighlighted) "${team.abbr} • Abia State" else team.location.ifBlank { team.abbr },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactFixtureRowCard(
    match: SportyMatchItem,
    onClick: () -> Unit
) {
    val badgeBg = when (match.status) {
        MatchStatus.LIVE -> SportsLiveRed
        MatchStatus.UPCOMING -> if (match.sport == SportKind.BASKETBALL) SportsCourtOrange else SportsPitchGreen
        MatchStatus.FINISHED -> SportsArenaSlate
    }
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, if (match.status == MatchStatus.LIVE) SportsLiveRed else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = SportyTvRepository.formatLocalDateTime(match.kickoffUtcMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                    Text(
                        text = if (match.status == MatchStatus.LIVE && match.displayClock.isNotBlank()) "LIVE ${match.displayClock}" else match.status.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    if (!match.homeLogoUrl.isNullOrBlank()) {
                        SmartEditorialImage(
                            imageUrl = match.homeLogoUrl,
                            fallbackResId = null,
                            contentDescription = match.homeTeam,
                            isLogo = true,
                            logoPadding = 3.dp,
                            modifier = Modifier.size(48.dp).clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(match.homeTeam, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    text = if (match.status == MatchStatus.UPCOMING) "vs" else "${match.homeScore} - ${match.awayScore}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SportsArenaNavy,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                    Text(match.awayTeam, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    if (!match.awayLogoUrl.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        SmartEditorialImage(
                            imageUrl = match.awayLogoUrl,
                            fallbackResId = null,
                            contentDescription = match.awayTeam,
                            isLogo = true,
                            logoPadding = 3.dp,
                            modifier = Modifier.size(48.dp).clip(CircleShape)
                        )
                    }
                }
            }
            if (match.status == MatchStatus.FINISHED) {
                Text(
                    text = "Tap for Match Report, Stats & YouTube Highlights",
                    style = MaterialTheme.typography.labelSmall,
                    color = SportsPitchGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HubNewsPhotoCard(
    item: TransferNewsItem,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            if (!item.imageUrl.isNullOrBlank()) {
                SmartEditorialImage(
                    imageUrl = item.imageUrl,
                    fallbackResId = null,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxWidth().height(176.dp)
                )
            }
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(item.tag.uppercase(), style = MaterialTheme.typography.labelSmall, color = accentColor, fontWeight = FontWeight.Bold)
                    Text(item.publishedLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(item.title, style = MaterialTheme.typography.titleMedium, color = SportsArenaNavy, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(item.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Text("Source & Photo: ${item.sourceName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HubArticleReaderSheet(
    article: TransferNewsItem,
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
            if (!article.imageUrl.isNullOrBlank()) {
                SmartEditorialImage(
                    imageUrl = article.imageUrl,
                    fallbackResId = null,
                    contentDescription = article.title,
                    modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(14.dp))
                )
                Text(
                    text = "Photo: ${article.sourceName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(article.tag.uppercase(), style = MaterialTheme.typography.labelSmall, color = SportsPitchGreen, fontWeight = FontWeight.Bold)
            Text(article.title, style = MaterialTheme.typography.headlineSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold)
            Text("${article.sourceName} • ${article.publishedLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider()
            Text(article.fullBody.ifBlank { article.summary }, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
