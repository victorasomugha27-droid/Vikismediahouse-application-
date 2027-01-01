package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.SearchOff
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BrandCatalog
import com.example.data.FilmReleaseItem
import com.example.data.LiveNewsRepository
import com.example.data.MediaBookmark
import com.example.data.MediaChannelItem
import com.example.data.MediaType
import com.example.data.NewsroomArticle
import com.example.data.NewsroomFeedState
import com.example.data.SongUpdateItem
import com.example.data.VideoSource
import com.example.media.AudioPlayerState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InAppVideoPlayer
import com.example.ui.components.SmartEditorialImage
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.WarmGold
import org.json.JSONArray
import java.util.Locale

enum class SearchScope(val label: String) {
    ALL("All"),
    NEWS("News"),
    MOVIES("Movies"),
    MUSIC("Music")
}

enum class SearchSort(val label: String) {
    RELEVANCE("Relevance"),
    NEWEST("Newest"),
    ALPHABETICAL("A–Z")
}

private sealed interface GlobalMovieEntry {
    val id: String
    val title: String
    val subtitle: String
    val genre: String
    val badge: String
    val imageUrl: String?
    val fallbackResId: Int?
    val summary: String
    val videoSource: VideoSource?

    data class LiveFilm(val film: FilmReleaseItem) : GlobalMovieEntry {
        override val id: String = film.id
        override val title: String = film.title
        override val subtitle: String = "${film.director} • ${film.releaseDateLabel}"
        override val genre: String = film.genre
        override val badge: String = "#${film.rank} Chart"
        override val imageUrl: String? = film.posterUrl
        override val fallbackResId: Int? = R.drawable.img_cinema_reel
        override val summary: String = film.summary
        override val videoSource: VideoSource? = film.trailerUrl?.let {
            VideoSource.DirectStream(url = it, title = film.title, subtitle = film.director, isLive = false)
        }
    }

    data class CuratedVideo(val item: MediaChannelItem) : GlobalMovieEntry {
        override val id: String = item.id
        override val title: String = item.title
        override val subtitle: String = item.durationOrSlot ?: item.scheduleOrTag
        override val genre: String = item.category
        override val badge: String = item.badge ?: "In-App"
        override val imageUrl: String? = item.imageUrl
        override val fallbackResId: Int? = item.imageResId ?: R.drawable.img_cinema_reel
        override val summary: String = item.subtitle
        override val videoSource: VideoSource? = when {
            !item.youtubeVideoId.isNullOrBlank() -> VideoSource.YouTube(
                videoId = item.youtubeVideoId,
                title = item.title,
                subtitle = item.category
            )
            !item.streamUrl.isNullOrBlank() -> VideoSource.DirectStream(
                url = item.streamUrl,
                title = item.title,
                subtitle = item.category
            )
            else -> null
        }
    }
}

private const val RECENT_SEARCH_PREFS = "vikis_global_search_prefs"
private const val KEY_RECENT_QUERIES = "recent_queries_json"
private const val MAX_RECENT_QUERIES = 8

private val SUGGESTED_TOPICS = listOf(
    "Abia State",
    "NPFL",
    "Afrobeats",
    "Nollywood",
    "NBA",
    "Gospel",
    "Politics",
    "Economy"
)

private val NEWS_FILTER_CHIPS = listOf(
    "All", "Abia State", "Nigeria", "International",
    "Politics", "Economy", "Business", "Sports", "Entertainment", "Lifestyle"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchScreen(
    newsroomState: NewsroomFeedState,
    liveFilms: List<FilmReleaseItem>,
    liveSongs: List<SongUpdateItem>,
    bookmarks: List<MediaBookmark>,
    audioState: AudioPlayerState,
    onPlayTrack: (SongUpdateItem, List<SongUpdateItem>) -> Unit,
    onToggleBookmark: (mediaId: String, type: MediaType, title: String, subtitle: String, currentlySaved: Boolean) -> Unit,
    onToggleArticleOffline: ((NewsroomArticle, Boolean) -> Unit)? = null,
    onToggleMovieOffline: ((MediaChannelItem, Boolean) -> Unit)? = null,
    onToggleFilmOffline: ((FilmReleaseItem, Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var query by rememberSaveable { mutableStateOf("") }
    var scope by rememberSaveable { mutableStateOf(SearchScope.ALL) }
    var sort by rememberSaveable { mutableStateOf(SearchSort.RELEVANCE) }
    var secondaryFilter by rememberSaveable { mutableStateOf("All") }
    var recentQueries by remember { mutableStateOf(loadRecentQueries(context)) }
    var readingArticle by remember { mutableStateOf<NewsroomArticle?>(null) }
    var viewingMovie by remember { mutableStateOf<GlobalMovieEntry?>(null) }

    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.mediaId }.toSet() }

    val allArticles = remember(newsroomState) {
        val raw = when (newsroomState) {
            is NewsroomFeedState.Loaded -> newsroomState.articles
            is NewsroomFeedState.Error -> newsroomState.cachedArticles
            NewsroomFeedState.Loading -> emptyList()
        }
        if (raw.isNotEmpty()) raw.filter { !it.isDemoSlot } else BrandCatalog.editorialNewsUpdates
    }

    val allMovies = remember(liveFilms) {
        val live = liveFilms.map { GlobalMovieEntry.LiveFilm(it) }
        val curated = BrandCatalog.moviesAndVideos.map { GlobalMovieEntry.CuratedVideo(it) }
        live + curated
    }

    val allSongs = remember(liveSongs) {
        val seen = HashSet<String>()
        (liveSongs + BrandCatalog.songUpdates).filter { song ->
            val key = "${song.title.lowercase(Locale.US)}|${song.artist.lowercase(Locale.US)}"
            seen.add(key)
        }
    }

    val secondaryOptions = remember(scope, allMovies, allSongs) {
        when (scope) {
            SearchScope.ALL -> emptyList()
            SearchScope.NEWS -> NEWS_FILTER_CHIPS
            SearchScope.MOVIES -> listOf("All") + allMovies.map { it.genre }.filter { it.isNotBlank() }.distinct().sorted().take(12)
            SearchScope.MUSIC -> listOf("All", "Live Charts") + allSongs.map { it.genre }.filter { it.isNotBlank() }.distinct().sorted().take(12)
        }
    }

    val cleanQuery = query.trim().lowercase(Locale.US)
    val tokens = remember(cleanQuery) {
        cleanQuery.split(Regex("\\s+")).filter { it.isNotBlank() }
    }

    val filteredNews = remember(allArticles, scope, secondaryFilter, tokens, sort) {
        if (scope != SearchScope.ALL && scope != SearchScope.NEWS) return@remember emptyList()
        allArticles.filter { article ->
            val filterMatch = when {
                scope != SearchScope.NEWS || secondaryFilter == "All" -> true
                secondaryFilter in listOf("Abia State", "Nigeria", "International") ->
                    article.regionScope.equals(secondaryFilter, ignoreCase = true) ||
                        article.category.contains(secondaryFilter, ignoreCase = true) ||
                        article.title.contains(secondaryFilter, ignoreCase = true)
                else -> article.category.contains(secondaryFilter, ignoreCase = true)
            }
            val queryMatch = tokens.isEmpty() || matchesAllTokens(
                tokens,
                article.title,
                article.summary,
                article.category,
                article.sourceName,
                article.authorName,
                article.regionScope
            )
            filterMatch && queryMatch
        }.let { list ->
            when (sort) {
                SearchSort.NEWEST -> list.sortedByDescending { it.publishedEpochMs }
                SearchSort.ALPHABETICAL -> list.sortedBy { it.title.lowercase(Locale.US) }
                SearchSort.RELEVANCE -> if (cleanQuery.isBlank()) list else list.sortedByDescending {
                    scoreMatch(cleanQuery, it.title, it.summary, it.category)
                }
            }
        }.take(if (scope == SearchScope.ALL) 12 else 60)
    }

    val filteredMovies = remember(allMovies, scope, secondaryFilter, tokens, sort) {
        if (scope != SearchScope.ALL && scope != SearchScope.MOVIES) return@remember emptyList()
        allMovies.filter { movie ->
            val filterMatch = scope != SearchScope.MOVIES || secondaryFilter == "All" ||
                movie.genre.equals(secondaryFilter, ignoreCase = true)
            val queryMatch = tokens.isEmpty() || matchesAllTokens(
                tokens,
                movie.title,
                movie.subtitle,
                movie.genre,
                movie.summary
            )
            filterMatch && queryMatch
        }.let { list ->
            when (sort) {
                SearchSort.ALPHABETICAL -> list.sortedBy { it.title.lowercase(Locale.US) }
                SearchSort.NEWEST -> list
                SearchSort.RELEVANCE -> if (cleanQuery.isBlank()) list else list.sortedByDescending {
                    scoreMatch(cleanQuery, it.title, it.summary, it.genre)
                }
            }
        }.take(if (scope == SearchScope.ALL) 8 else 50)
    }

    val filteredSongs = remember(allSongs, scope, secondaryFilter, tokens, sort) {
        if (scope != SearchScope.ALL && scope != SearchScope.MUSIC) return@remember emptyList()
        allSongs.filter { song ->
            val filterMatch = when {
                scope != SearchScope.MUSIC || secondaryFilter == "All" -> true
                secondaryFilter == "Live Charts" -> song.id.startsWith("rel_")
                else -> song.genre.equals(secondaryFilter, ignoreCase = true)
            }
            val queryMatch = tokens.isEmpty() || matchesAllTokens(
                tokens,
                song.title,
                song.artist,
                song.genre,
                song.mood,
                song.releaseLabel
            )
            filterMatch && queryMatch
        }.let { list ->
            when (sort) {
                SearchSort.ALPHABETICAL -> list.sortedBy { it.title.lowercase(Locale.US) }
                SearchSort.NEWEST -> list.sortedByDescending { it.id.startsWith("rel_") }
                SearchSort.RELEVANCE -> if (cleanQuery.isBlank()) list else list.sortedByDescending {
                    scoreMatch(cleanQuery, it.title, it.artist, it.genre)
                }
            }
        }.take(if (scope == SearchScope.ALL) 10 else 60)
    }

    val commitRecent: (String) -> Unit = { raw ->
        val trimmed = raw.trim()
        if (trimmed.length >= 2) {
            val updated = (listOf(trimmed) + recentQueries.filterNot { it.equals(trimmed, ignoreCase = true) })
                .take(MAX_RECENT_QUERIES)
            recentQueries = updated
            saveRecentQueries(context, updated)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Persistent Search & Filter Header
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search news, movies & music tracks…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { query = "" },
                                modifier = Modifier.testTag("global_search_clear")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            commitRecent(query)
                            focusManager.clearFocus()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_search_input")
                )

                // Scope Chips (No numeric counts for news shown!)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SearchScope.entries) { entry ->
                        FilterChip(
                            selected = scope == entry,
                            onClick = {
                                scope = entry
                                secondaryFilter = "All"
                            },
                            label = { Text(entry.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreen,
                                selectedLabelColor = IvoryBright
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("global_search_scope_${entry.name.lowercase()}")
                        )
                    }
                    items(SearchSort.entries) { option ->
                        FilterChip(
                            selected = sort == option,
                            onClick = { sort = option },
                            label = { Text("Sort: ${option.label}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmGold,
                                selectedLabelColor = ForestGreenDeep
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                // Dynamic Secondary Category / Genre Chips
                if (secondaryOptions.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(secondaryOptions) { option ->
                            FilterChip(
                                selected = secondaryFilter == option,
                                onClick = { secondaryFilter = option },
                                label = { Text(option) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreen.copy(alpha = 0.16f),
                                    selectedLabelColor = ForestGreen
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider()

        val hasResults = filteredNews.isNotEmpty() || filteredMovies.isNotEmpty() || filteredSongs.isNotEmpty()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quick Suggestions & Recent Searches when search field is empty
            if (cleanQuery.isBlank()) {
                if (recentQueries.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Searches",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = {
                                recentQueries = emptyList()
                                saveRecentQueries(context, emptyList())
                            }) {
                                Text("Clear")
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(recentQueries) { item ->
                                Surface(
                                    modifier = Modifier
                                        .clickable { query = item }
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(item, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Popular Topics",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SUGGESTED_TOPICS) { topic ->
                            Surface(
                                modifier = Modifier
                                    .clickable {
                                        query = topic
                                        commitRecent(topic)
                                    }
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(50),
                                color = ForestGreen.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f))
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(topic, style = MaterialTheme.typography.labelMedium, color = ForestGreen, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            if (!hasResults) {
                item {
                    EmptyStateCard(
                        title = "No matching results",
                        message = "Try another keyword or clear your filters to browse news, movies, and music lounge tracks.",
                        icon = Icons.Outlined.SearchOff,
                        actionLabel = "Reset Filters",
                        onAction = {
                            query = ""
                            scope = SearchScope.ALL
                            secondaryFilter = "All"
                            sort = SearchSort.RELEVANCE
                        }
                    )
                }
            }

            // News Results
            if (filteredNews.isNotEmpty()) {
                item {
                    SearchGroupHeader(icon = Icons.Filled.Newspaper, label = "Newsroom")
                }
                items(filteredNews, key = { "gs_n_${it.id}" }) { article ->
                    val saved = article.id in bookmarkedIds
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                commitRecent(query)
                                readingArticle = article
                            }
                            .testTag("global_search_news_${article.id}"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmartEditorialImage(
                                imageUrl = article.imageUrl,
                                fallbackResId = article.imageResId ?: R.drawable.img_news_desk,
                                contentDescription = article.title,
                                isLogo = article.imageIsLogo,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = listOfNotNull(
                                        article.regionScope.takeIf { it.isNotBlank() },
                                        article.category,
                                        LiveNewsRepository.formatRelativeDate(article.publishedEpochMs).takeIf { article.publishedEpochMs > 0L }
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = article.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (article.summary.isNotBlank()) {
                                    Text(
                                        text = article.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (onToggleArticleOffline != null) {
                                        onToggleArticleOffline(article, saved)
                                    } else {
                                        onToggleBookmark(
                                            article.id,
                                            MediaType.NEWS,
                                            article.title,
                                            article.summary.ifBlank { article.category },
                                            saved
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (saved) "Remove bookmark" else "Save story",
                                    tint = if (saved) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Movie & Video Results
            if (filteredMovies.isNotEmpty()) {
                item {
                    SearchGroupHeader(icon = Icons.Filled.Movie, label = "Movies & Videos")
                }
                items(filteredMovies, key = { "gs_m_${it.id}" }) { movie ->
                    val saved = movie.id in bookmarkedIds
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                commitRecent(query)
                                viewingMovie = movie
                            }
                            .testTag("global_search_movie_${movie.id}"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmartEditorialImage(
                                imageUrl = movie.imageUrl,
                                fallbackResId = movie.fallbackResId,
                                contentDescription = movie.title,
                                modifier = Modifier
                                    .size(width = 56.dp, height = 74.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${movie.genre} • ${movie.badge}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = movie.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = movie.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    when {
                                        movie is GlobalMovieEntry.LiveFilm && onToggleFilmOffline != null ->
                                            onToggleFilmOffline(movie.film, saved)
                                        movie is GlobalMovieEntry.CuratedVideo && onToggleMovieOffline != null ->
                                            onToggleMovieOffline(movie.item, saved)
                                        else -> onToggleBookmark(
                                            movie.id,
                                            MediaType.MOVIE,
                                            movie.title,
                                            movie.subtitle,
                                            saved
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (saved) "Remove bookmark" else "Save movie",
                                    tint = if (saved) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Music Lounge Results
            if (filteredSongs.isNotEmpty()) {
                item {
                    SearchGroupHeader(icon = Icons.Filled.MusicNote, label = "Music Lounge")
                }
                items(filteredSongs, key = { "gs_s_${it.id}" }) { song ->
                    val saved = song.id in bookmarkedIds
                    val isCurrent = audioState.currentTrack?.id == song.id
                    val isPlaying = isCurrent && audioState.isPlaying
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                commitRecent(query)
                                onPlayTrack(song, filteredSongs)
                            }
                            .testTag("global_search_music_${song.id}"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            }
                        ),
                        border = BorderStroke(
                            width = if (isCurrent) 1.5.dp else 1.dp,
                            color = if (isCurrent) WarmGold else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmartEditorialImage(
                                imageUrl = song.imageUrl,
                                fallbackResId = song.imageResId,
                                contentDescription = song.title,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isPlaying) {
                                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = "${song.genre} • ${song.releaseLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${song.artist} • ${song.duration}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onPlayTrack(song, filteredSongs) }) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause track" else "Play track",
                                    tint = ForestGreen
                                )
                            }
                            IconButton(
                                onClick = {
                                    onToggleBookmark(
                                        song.id,
                                        MediaType.MUSIC,
                                        song.title,
                                        "${song.artist} • ${song.genre}",
                                        saved
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (saved) "Remove bookmark" else "Save track",
                                    tint = if (saved) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // In-App News Reader Bottom Sheet (zero external browser redirect!)
    readingArticle?.let { article ->
        val saved = article.id in bookmarkedIds
        ModalBottomSheet(
            onDismissRequest = { readingArticle = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!article.imageUrl.isNullOrBlank() || article.imageResId != null) {
                    SmartEditorialImage(
                        imageUrl = article.imageUrl,
                        fallbackResId = article.imageResId,
                        contentDescription = article.title,
                        isLogo = article.imageIsLogo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                Text(
                    text = listOfNotNull(article.category, article.sourceName.takeIf { it.isNotBlank() }).joinToString(" • ").uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (article.publishedLabel.isNotBlank()) {
                    Text(
                        text = article.publishedLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = article.fullBody.ifBlank { article.summary },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (onToggleArticleOffline != null) {
                                onToggleArticleOffline(article, saved)
                            } else {
                                onToggleBookmark(
                                    article.id,
                                    MediaType.NEWS,
                                    article.title,
                                    article.summary.ifBlank { article.category },
                                    saved
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (saved) "Saved Offline" else "Save Offline")
                    }
                    OutlinedButton(
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, article.title)
                                putExtra(Intent.EXTRA_TEXT, "${article.title}\n\n${article.summary}\n— Via Viki’s Media House")
                            }
                            runCatching { context.startActivity(Intent.createChooser(send, "Share Story")) }
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // In-App Movie / Trailer Sheet
    viewingMovie?.let { movie ->
        val saved = movie.id in bookmarkedIds
        ModalBottomSheet(
            onDismissRequest = { viewingMovie = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                movie.videoSource?.let { source ->
                    InAppVideoPlayer(source = source, modifier = Modifier.fillMaxWidth())
                } ?: SmartEditorialImage(
                    imageUrl = movie.imageUrl,
                    fallbackResId = movie.fallbackResId,
                    contentDescription = movie.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Text(
                    text = "${movie.genre} • ${movie.badge}".uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(movie.title, style = MaterialTheme.typography.headlineSmall)
                Text(movie.subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(movie.summary, style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(
                    onClick = {
                        when {
                            movie is GlobalMovieEntry.LiveFilm && onToggleFilmOffline != null ->
                                onToggleFilmOffline(movie.film, saved)
                            movie is GlobalMovieEntry.CuratedVideo && onToggleMovieOffline != null ->
                                onToggleMovieOffline(movie.item, saved)
                            else -> onToggleBookmark(movie.id, MediaType.MOVIE, movie.title, movie.subtitle, saved)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (saved) "Saved Offline" else "Save Movie Offline")
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SearchGroupHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun matchesAllTokens(tokens: List<String>, vararg fields: String): Boolean {
    val haystack = fields.joinToString(" ").lowercase(Locale.US)
    return tokens.all { haystack.contains(it) }
}

private fun scoreMatch(query: String, title: String, secondary: String, category: String): Int {
    val t = title.lowercase(Locale.US)
    val s = secondary.lowercase(Locale.US)
    val c = category.lowercase(Locale.US)
    var score = 0
    if (t == query) score += 100
    if (t.startsWith(query)) score += 60
    if (t.contains(query)) score += 35
    if (c.contains(query)) score += 15
    if (s.contains(query)) score += 10
    return score
}

private fun loadRecentQueries(context: Context): List<String> {
    val raw = context.getSharedPreferences(RECENT_SEARCH_PREFS, Context.MODE_PRIVATE)
        .getString(KEY_RECENT_QUERIES, null) ?: return emptyList()
    return runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i).trim()
                if (s.isNotEmpty()) add(s)
            }
        }
    }.getOrDefault(emptyList())
}

private fun saveRecentQueries(context: Context, list: List<String>) {
    val arr = JSONArray()
    list.take(MAX_RECENT_QUERIES).forEach { arr.put(it) }
    context.getSharedPreferences(RECENT_SEARCH_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_RECENT_QUERIES, arr.toString())
        .apply()
}
