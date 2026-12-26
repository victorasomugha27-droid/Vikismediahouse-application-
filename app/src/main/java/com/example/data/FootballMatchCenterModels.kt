package com.example.data

/**
 * Domain models for the in-app Football & Basketball Match Center:
 * Google-style match summary (commentary, formations/lineups, boxscore stats, H2H/recent form),
 * league leaders (top scorers & top assists), club squad/records, and global transfer updates.
 */

data class MatchStatComparison(
    val label: String,
    val homeValue: String,
    val awayValue: String,
    val homeFraction: Float
)

data class LineupPlayer(
    val id: String,
    val name: String,
    val shortName: String,
    val jersey: String,
    val position: String,
    val positionAbbr: String,
    val isStarter: Boolean,
    val formationPlace: Int,
    val subbedIn: Boolean = false,
    val subbedOut: Boolean = false,
    val headshotUrl: String? = null,
    val statsLine: String = ""
)

data class TeamLineup(
    val teamId: String,
    val teamName: String,
    val teamAbbr: String,
    val isHome: Boolean,
    val formation: String,
    val colorHex: String,
    val starters: List<LineupPlayer>,
    val substitutes: List<LineupPlayer>
)

data class MatchCommentaryEntry(
    val sequence: Int,
    val clockDisplay: String,
    val text: String,
    val isKeyEvent: Boolean = false,
    val eventType: String = ""
)

data class RecentMeetingRow(
    val id: String,
    val dateLabel: String,
    val opponentOrMatchup: String,
    val score: String,
    val resultTag: String, // W / D / L
    val isHome: Boolean
)

data class MatchReportArticle(
    val headline: String,
    val description: String,
    val body: String,
    val byline: String,
    val imageUrl: String?
)

data class MatchDetailSummary(
    val matchId: String,
    val leagueCode: String,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val homeLineup: TeamLineup? = null,
    val awayLineup: TeamLineup? = null,
    val stats: List<MatchStatComparison> = emptyList(),
    val commentary: List<MatchCommentaryEntry> = emptyList(),
    val headToHead: List<RecentMeetingRow> = emptyList(),
    val homeRecentForm: List<RecentMeetingRow> = emptyList(),
    val awayRecentForm: List<RecentMeetingRow> = emptyList(),
    val report: MatchReportArticle? = null,
    val videoStreamUrl: String? = null,
    val youtubeHighlightId: String? = null,
    val youtubeHighlightTitle: String = "",
    val youtubeHighlightChannel: String = "",
    val dataNote: String = ""
)

data class LeagueLeaderEntry(
    val rank: Int,
    val athleteId: String,
    val name: String,
    val teamName: String,
    val teamAbbr: String,
    val teamId: String,
    val position: String,
    val headshotUrl: String? = null,
    val primaryValue: String,
    val detailLine: String,
    val category: String // "Goals", "Assists", "Points", etc.
)

data class LeagueLeadersState(
    val leagueCode: String,
    val leagueName: String,
    val sport: SportKind,
    val scorers: List<LeagueLeaderEntry> = emptyList(),
    val assists: List<LeagueLeaderEntry> = emptyList(),
    val extraCategoryLabel: String = "",
    val extraLeaders: List<LeagueLeaderEntry> = emptyList(),
    val note: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class ClubPlayerProfile(
    val id: String,
    val name: String,
    val jersey: String,
    val position: String,
    val age: String,
    val height: String,
    val weight: String,
    val nationality: String,
    val headshotUrl: String? = null
)

data class ClubRecordStat(
    val label: String,
    val value: String
)

data class ClubProfileState(
    val leagueCode: String,
    val teamId: String,
    val teamName: String,
    val teamAbbr: String = "",
    val logoUrl: String? = null,
    val standingSummary: String = "",
    val recordSummary: String = "",
    val venue: String = "",
    val records: List<ClubRecordStat> = emptyList(),
    val squad: List<ClubPlayerProfile> = emptyList(),
    val nextFixtureLabel: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class TransferNewsItem(
    val id: String,
    val title: String,
    val summary: String,
    val fullBody: String,
    val sourceName: String,
    val publishedLabel: String,
    val publishedEpochMs: Long,
    val imageUrl: String? = null,
    val tag: String = "Transfer Update"
)

sealed interface TransferNewsState {
    data object Loading : TransferNewsState
    data class Loaded(
        val items: List<TransferNewsItem>,
        val lastUpdatedMs: Long = 0L,
        val isRefreshing: Boolean = false
    ) : TransferNewsState
    data class Error(
        val message: String,
        val cachedItems: List<TransferNewsItem> = emptyList()
    ) : TransferNewsState
}
