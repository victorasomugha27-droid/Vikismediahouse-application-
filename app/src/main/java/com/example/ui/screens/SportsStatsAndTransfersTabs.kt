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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CompetitionInfo
import com.example.data.LeagueLeaderEntry
import com.example.data.LeagueLeadersState
import com.example.data.LeagueStandingRow
import com.example.data.SportKind
import com.example.data.SportyTvRepository
import com.example.data.TransferNewsItem
import com.example.data.TransferNewsState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SmartEditorialImage
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.SportsArenaNavy
import com.example.ui.theme.SportsPitchGreen
import com.example.ui.theme.SportsSoftSurface
import com.example.ui.theme.WarmGold

/**
 * Clean visual points / wins chart displayed inside the League Tables tab.
 */
@Composable
fun LeaguePointsBarChart(
    rows: List<LeagueStandingRow>,
    sport: SportKind,
    onSelectClub: (LeagueStandingRow) -> Unit
) {
    val topRows = remember(rows) { rows.take(8) }
    val maxMetric = remember(topRows, sport) {
        topRows.maxOfOrNull { r ->
            if (sport == SportKind.BASKETBALL) r.wins.toFloatOrNull() ?: 1f
            else r.pointsOrGb.toFloatOrNull() ?: 1f
        }?.coerceAtLeast(1f) ?: 1f
    }
    if (topRows.isEmpty()) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.BarChart, contentDescription = null, tint = SportsArenaNavy, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (sport == SportKind.BASKETBALL) "TOP TEAMS CHART (WINS)" else "LEAGUE CHART (POINTS)",
                    style = MaterialTheme.typography.labelMedium,
                    color = SportsArenaNavy,
                    fontWeight = FontWeight.Bold
                )
            }
            topRows.forEach { r ->
                val valNum = if (sport == SportKind.BASKETBALL) r.wins.toFloatOrNull() ?: 0f else r.pointsOrGb.toFloatOrNull() ?: 0f
                val frac = (valNum / maxMetric).coerceIn(0.04f, 1f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectClub(r) }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = r.teamAbbr.ifBlank { r.teamName.take(3).uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SportsArenaNavy,
                        modifier = Modifier.width(42.dp)
                    )
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = when {
                            r.rank <= 4 -> SportsPitchGreen
                            r.rank <= 6 -> SportsArenaNavy
                            else -> WarmGold
                        },
                        trackColor = SportsSoftSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (sport == SportKind.BASKETBALL) "${r.wins}W" else "${r.pointsOrGb} pts",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SportsArenaNavy,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(44.dp)
                    )
                }
            }
        }
    }
}

/**
 * Top Scorers, Top Assists & Individual Player Stats Tab inside Sports Hub.
 */
@Composable
fun LeadersTabContent(
    selectedComp: CompetitionInfo,
    leadersState: LeagueLeadersState?,
    onSelectComp: (CompetitionInfo) -> Unit,
    onOpenClub: (teamId: String, teamName: String) -> Unit
) {
    var boardIdx by remember(selectedComp.code) { mutableIntStateOf(0) } // 0=Scorers, 1=Assists
    val availableComps = remember {
        SportyTvRepository.COMPETITIONS.filter {
            it.code in setOf("eng.1", "esp.1", "ita.1", "ger.1", "fra.1", "uefa.champions", "uefa.europa", "ksa.1", "usa.1", "nba")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableComps, key = { it.code }) { comp ->
                    FilterChip(
                        selected = selectedComp.code == comp.code,
                        onClick = { onSelectComp(comp) },
                        label = { Text(comp.shortName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SportsArenaNavy,
                            selectedLabelColor = WarmGold
                        ),
                        modifier = Modifier.testTag("leaders_comp_${comp.code}")
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val firstLabel = if (selectedComp.sport == SportKind.BASKETBALL) "Top Scorers (PPG)" else "Top Scorers"
                val secondLabel = if (selectedComp.sport == SportKind.BASKETBALL) "Steals (SPG)" else "Top Assists"
                FilterChip(
                    selected = boardIdx == 0,
                    onClick = { boardIdx = 0 },
                    label = { Text(firstLabel) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SportsPitchGreen,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = boardIdx == 1,
                    onClick = { boardIdx = 1 },
                    label = { Text(secondLabel) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SportsPitchGreen,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        if (leadersState == null || leadersState.isLoading) {
            item { LoadingStateCard("Loading ${selectedComp.shortName} player stats & leaderboards...") }
        } else if (!leadersState.errorMessage.isNullOrBlank()) {
            item {
                EmptyStateCard(
                    title = "Stats temporarily unavailable",
                    message = leadersState.errorMessage,
                    icon = Icons.Filled.EmojiEvents
                )
            }
        } else {
            val activeList = if (boardIdx == 0) leadersState.scorers else leadersState.assists
            if (activeList.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No leaderboard published",
                        message = leadersState.note.ifBlank { "No individual player totals are available for ${selectedComp.name} yet." },
                        icon = Icons.Filled.EmojiEvents
                    )
                }
            } else {
                items(activeList, key = { "${boardIdx}_${it.athleteId}_${it.rank}" }) { entry ->
                    LeaderRowCard(
                        entry = entry,
                        onOpenClub = { if (entry.teamId.isNotBlank()) onOpenClub(entry.teamId, entry.teamName) }
                    )
                }
                if (leadersState.note.isNotBlank()) {
                    item {
                        Text(leadersState.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderRowCard(
    entry: LeagueLeaderEntry,
    onOpenClub: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenClub),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (entry.rank <= 3) WarmGold else SportsSoftSurface,
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = entry.rank.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SportsArenaNavy
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (!entry.headshotUrl.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SportsSoftSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(52.dp)
                ) {
                    SmartEditorialImage(
                        imageUrl = entry.headshotUrl,
                        fallbackResId = R.drawable.img_sports_arena,
                        contentDescription = entry.name,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                    )
                }
            } else {
                Surface(shape = RoundedCornerShape(10.dp), color = SportsSoftSurface, modifier = Modifier.size(52.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = SportsArenaNavy, modifier = Modifier.size(26.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = listOf(entry.teamName.ifBlank { entry.teamAbbr }, entry.position).filter { it.isNotBlank() }.joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = SportsPitchGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (entry.detailLine.isNotBlank()) {
                    Text(entry.detailLine, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            Surface(shape = RoundedCornerShape(8.dp), color = SportsArenaNavy) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(entry.primaryValue, style = MaterialTheme.typography.titleSmall, color = WarmGold, fontWeight = FontWeight.Bold)
                    Text(entry.category, style = MaterialTheme.typography.labelSmall, color = IvoryBright)
                }
            }
        }
    }
}

/**
 * Global Transfer News & Football Updates Tab — 100% in-app reader, zero external redirects.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransfersTabContent(
    state: TransferNewsState
) {
    var readingItem by remember { mutableStateOf<TransferNewsItem?>(null) }

    val itemsList = when (state) {
        is TransferNewsState.Loaded -> state.items
        is TransferNewsState.Error -> state.cachedItems
        TransferNewsState.Loading -> emptyList()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = SportsPitchGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WORLD TRANSFER DESK", style = MaterialTheme.typography.labelSmall, color = SportsPitchGreen, fontWeight = FontWeight.Bold)
                }
                Text("Transfer News & Rumors", style = MaterialTheme.typography.headlineSmall, color = SportsArenaNavy)
                Text("Live updates across Europe, Saudi Arabia, Nigeria & world football — read completely in-app.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (state is TransferNewsState.Loading && itemsList.isEmpty()) {
            item { LoadingStateCard("Syncing global transfer news...") }
        } else if (itemsList.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Transfer desk quiet right now",
                    message = "Pull down to refresh global transfer updates.",
                    icon = Icons.Filled.SwapHoriz
                )
            }
        } else {
            items(itemsList, key = { it.id }) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { readingItem = item },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        if (!item.imageUrl.isNullOrBlank()) {
                            SmartEditorialImage(
                                imageUrl = item.imageUrl,
                                fallbackResId = R.drawable.img_sports_arena,
                                contentDescription = item.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            )
                            Text(
                                text = "Photo: ${item.sourceName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 12.dp, top = 6.dp)
                            )
                        }
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${item.tag.uppercase()} • ${item.publishedLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SportsPitchGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SportsArenaNavy, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(item.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            Text("Credit: ${item.sourceName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    readingItem?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { readingItem = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!item.imageUrl.isNullOrBlank()) {
                    SmartEditorialImage(
                        imageUrl = item.imageUrl,
                        fallbackResId = R.drawable.img_sports_arena,
                        contentDescription = item.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Text("Photo: ${item.sourceName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("${item.tag.uppercase()} • ${item.publishedLabel}", style = MaterialTheme.typography.labelSmall, color = SportsPitchGreen, fontWeight = FontWeight.Bold)
                Text(item.title, style = MaterialTheme.typography.headlineSmall, color = SportsArenaNavy)
                Text(item.fullBody, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
