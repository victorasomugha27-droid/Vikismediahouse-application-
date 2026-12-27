package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompetitionInfo
import com.example.data.LeagueStandingRow
import com.example.data.LeagueTeamSummary
import com.example.data.MatchStatus
import com.example.data.SportKind
import com.example.data.SportyMatchItem
import com.example.data.SportyTvRepository
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SkeletonCompactRow
import com.example.ui.components.SmartEditorialImage
import com.example.ui.theme.SportsArenaNavy
import com.example.ui.theme.SportsLiveRed
import com.example.ui.theme.SportsPitchGreen
import com.example.ui.theme.SportsSoftSurface
import com.example.ui.theme.WarmGold

/**
 * Full-width scrollable Football standings card displaying:
 * Rank + Promotion/Relegation color bar | Club | P | W | D | L | GF | GA | GD | Pts | Form (W/D/L)
 */
@Composable
fun RichFootballStandingsTableCard(
    title: String,
    rows: List<LeagueStandingRow>,
    recentMatches: List<SportyMatchItem>,
    followedIds: Set<String>,
    onOpenClub: (LeagueStandingRow) -> Unit,
    onToggleFollow: (LeagueStandingRow, Boolean) -> Unit
) {
    val scrollState = rememberScrollState()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Swipe → for GF/GA/Form",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(modifier = Modifier.horizontalScroll(scrollState)) {
                Row(
                    modifier = Modifier
                        .background(SportsSoftSurface, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("#", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                    Text("Club", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, modifier = Modifier.width(184.dp))
                    Text("P", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                    Text("W", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                    Text("D", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                    Text("L", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                    Text("GF", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                    Text("GA", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                    Text("GD", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
                    Text("Pts", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
                    Text("Form", style = MaterialTheme.typography.labelSmall, color = SportsArenaNavy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(88.dp))
                    Spacer(modifier = Modifier.width(36.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
                rows.forEach { row ->
                    val followed = followedIds.contains(row.teamId)
                    val zoneColor = parseZoneColor(row.zoneColorHex, row.rank, rows.size)
                    val formStr = row.form.ifBlank { computeRecentForm(row.teamName, recentMatches) }

                    Row(
                        modifier = Modifier
                            .clickable { onOpenClub(row) }
                            .padding(horizontal = 4.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Promotion / Continental / Relegation color bar
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(zoneColor)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(row.rank.toString(), style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(24.dp))
                        Row(
                            modifier = Modifier.width(184.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!row.logoUrl.isNullOrBlank()) {
                                SmartEditorialImage(
                                    imageUrl = row.logoUrl,
                                    fallbackResId = null,
                                    contentDescription = row.teamName,
                                    isLogo = true,
                                    logoPadding = 2.dp,
                                    modifier = Modifier.size(38.dp).clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Text(
                                text = row.teamName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(row.played, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                        Text(row.wins, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                        Text(row.draws, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                        Text(row.losses, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                        Text(row.goalsFor, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                        Text(row.goalsAgainst, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                        Text(row.goalDiffOrPct, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
                        Text(row.pointsOrGb, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
                        Row(
                            modifier = Modifier.width(88.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally)
                        ) {
                            if (formStr.isBlank()) {
                                Text("-", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                formStr.takeLast(5).forEach { ch ->
                                    val c = when (ch.uppercaseChar()) {
                                        'W' -> SportsPitchGreen
                                        'L' -> SportsLiveRed
                                        else -> Color(0xFFB8860B)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(15.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(c),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(ch.uppercaseChar().toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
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

            // Legend for promotion/relegation colors
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(SportsPitchGreen, "Continental / Title")
                LegendDot(SportsLiveRed, "Relegation Zone")
                Text("Tap club for squad", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun parseZoneColor(hex: String, rank: Int, total: Int): Color {
    if (hex.startsWith("#") && hex.length >= 7) {
        return runCatching { Color(android.graphics.Color.parseColor(hex)) }
            .getOrDefault(Color.Transparent)
    }
    return when {
        total >= 12 && rank <= 3 -> SportsPitchGreen
        total >= 16 && rank > total - 3 -> SportsLiveRed
        else -> Color.Transparent
    }
}

private fun computeRecentForm(teamName: String, matches: List<SportyMatchItem>): String {
    if (teamName.isBlank()) return ""
    return matches
        .filter { it.status == MatchStatus.FINISHED && (it.homeTeam.equals(teamName, true) || it.awayTeam.equals(teamName, true)) }
        .sortedBy { it.kickoffUtcMs }
        .takeLast(5)
        .mapNotNull { m ->
            val hs = m.homeScore.toIntOrNull() ?: return@mapNotNull null
            val ascore = m.awayScore.toIntOrNull() ?: return@mapNotNull null
            val isHome = m.homeTeam.equals(teamName, true)
            when {
                hs == ascore -> 'D'
                (isHome && hs > ascore) || (!isHome && ascore > hs) -> 'W'
                else -> 'L'
            }
        }
        .joinToString("")
}

/**
 * League-scoped Clubs Directory tab showing crests, location/stadium, and one-tap Club Profile & Squad sheet.
 */
@Composable
fun ClubsDirectoryTabContent(
    selectedComp: CompetitionInfo,
    teams: List<LeagueTeamSummary>,
    isLoading: Boolean,
    followedIds: Set<String>,
    onSelectComp: (CompetitionInfo) -> Unit,
    onOpenClub: (CompetitionInfo, String, String, String?) -> Unit,
    onToggleFollow: (CompetitionInfo, LeagueTeamSummary, Boolean) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(teams, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) teams else teams.filter { it.name.lowercase().contains(q) || it.location.lowercase().contains(q) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SportyTvRepository.COMPETITIONS, key = { "clubs_${it.code}" }) { comp ->
                    FilterChip(
                        selected = comp.code == selectedComp.code,
                        onClick = { onSelectComp(comp) },
                        label = { Text(comp.shortName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SportsArenaNavy,
                            selectedLabelColor = WarmGold
                        )
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Filter ${selectedComp.shortName} clubs...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (isLoading && teams.isEmpty()) {
            items(6) { SkeletonCompactRow() }
        } else if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No clubs listed yet",
                    message = selectedComp.availabilityNote.ifBlank { "Club rosters for ${selectedComp.name} are not published by the free public feed right now." },
                    icon = Icons.Filled.EmojiEvents
                )
            }
        } else {
            items(filtered, key = { "cd_${it.teamId}" }) { team ->
                val followed = followedIds.contains(team.teamId)
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenClub(selectedComp, team.teamId, team.name, team.logoUrl) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!team.logoUrl.isNullOrBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.size(62.dp)
                            ) {
                                SmartEditorialImage(
                                    imageUrl = team.logoUrl,
                                    fallbackResId = null,
                                    contentDescription = team.name,
                                    isLogo = true,
                                    logoPadding = 4.dp,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            }
                        } else {
                            Surface(shape = CircleShape, color = SportsSoftSurface, modifier = Modifier.size(62.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Groups, contentDescription = null, tint = SportsArenaNavy, modifier = Modifier.size(26.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(team.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = listOf(team.abbr, team.location, "Tap for squad & stats")
                                    .filter { it.isNotBlank() }.joinToString(" • "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onToggleFollow(selectedComp, team, followed) }) {
                            Icon(
                                imageVector = if (followed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Follow ${team.name}",
                                tint = if (followed) SportsLiveRed else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
