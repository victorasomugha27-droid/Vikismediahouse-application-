package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import com.example.ai.NewsSummaryLanguage
import com.example.data.ArticleComment
import com.example.data.ArticleKind
import com.example.data.ArticleReaction
import com.example.utils.BrandShareCardGenerator
import kotlinx.coroutines.launch
import com.example.data.EditorialArticlesCatalog
import com.example.data.EditorialRewriteItem
import com.example.data.LiveNewsRepository
import com.example.data.MediaBookmark
import com.example.data.NewsroomArticle
import com.example.data.NewsroomFeedState
import com.example.data.ReadingHistoryEntry
import com.example.ui.components.ArticleReaderControlsBar
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.ReportContentDialog
import com.example.ui.components.SkeletonMediaCard
import com.example.ui.components.SmartEditorialImage
import com.example.ui.components.rememberArticleTts
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.SportsBadgeBlue
import com.example.ui.theme.SportsEditorialGold
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusLiveGreen
import com.example.ui.theme.WarmGold

private const val NEWS_PAGE_SIZE = 25
private val LOCATION_SCOPES = listOf("All", "Abia State", "Nigeria", "International")
private val CATEGORY_TABS = listOf(
    "Trending",
    "Viki’s Desk",
    "Politics",
    "Economy",
    "Business",
    "Entertainment",
    "Sports",
    "Lifestyle",
    "Editorials"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsroomScreen(
    newsroomState: NewsroomFeedState,
    bookmarks: List<MediaBookmark>,
    editorialRewrites: List<EditorialRewriteItem> = emptyList(),
    onPublishRewrite: (EditorialRewriteItem) -> Unit = {},
    onRefresh: () -> Unit,
    onToggleArticleBookmark: (NewsroomArticle, Boolean) -> Unit,
    offlineArticleIds: Set<String> = emptySet(),
    onOpenOfflineLibrary: () -> Unit = {},
    languageSummaries: Map<String, String> = emptyMap(),
    summaryLoadingKey: String? = null,
    summaryError: String? = null,
    onRequestLanguageSummary: (NewsroomArticle, NewsSummaryLanguage) -> Unit = { _, _ -> },
    myArticleReactions: Map<String, ArticleReaction> = emptyMap(),
    onToggleReaction: (String, ArticleReaction) -> Unit = { _, _ -> },
    onOpenCommunity: () -> Unit = {},
    articleComments: List<ArticleComment> = emptyList(),
    currentUserId: String? = null,
    onLoadArticleComments: (String) -> Unit = {},
    onClearArticleComments: () -> Unit = {},
    onPostArticleComment: (articleId: String, body: String) -> Unit = { _, _ -> },
    onDeleteArticleComment: (articleId: String, commentId: String) -> Unit = { _, _ -> },
    blockedUserIds: Set<String> = emptySet(),
    onBlockUser: (userId: String, displayName: String) -> Unit = { _, _ -> },
    onReportComment: (commentId: String, reportedUserId: String, reason: String, snippet: String) -> Unit = { _, _, _, _ -> },
    readingHistory: List<ReadingHistoryEntry> = emptyList(),
    onRecordArticleRead: (NewsroomArticle) -> Unit = {},
    onClearReadingHistory: () -> Unit = {},
    globalReaderTextScale: Float = 1.0f,
    onReaderTextScaleChange: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedRegion by remember { mutableStateOf("All") }
    var selectedTab by remember { mutableStateOf("Trending") }
    var searchQuery by remember { mutableStateOf("") }
    var visibleCount by remember(selectedRegion, selectedTab, searchQuery) { mutableIntStateOf(NEWS_PAGE_SIZE) }
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.mediaId }.toSet() }
    var readingArticle by remember { mutableStateOf<NewsroomArticle?>(null) }
    var rewritingArticle by remember { mutableStateOf<NewsroomArticle?>(null) }
    var reportingComment by remember { mutableStateOf<ArticleComment?>(null) }
    var readerTextScale by remember(globalReaderTextScale) { mutableFloatStateOf(globalReaderTextScale) }
    val articleTts = rememberArticleTts()
    val listState = rememberLazyListState()
    val openArticle: (NewsroomArticle) -> Unit = { art ->
        readingArticle = art
        onRecordArticleRead(art)
    }

    val shareArticle: (NewsroomArticle) -> Unit = { article ->
        val shareText = buildString {
            append(article.title)
            if (article.kind == ArticleKind.EDITORIAL || article.kind == ArticleKind.OPINION) {
                append(" [${article.kind.label}]")
            }
            if (article.summary.isNotBlank()) append("\n\n").append(article.summary)
            if (article.sourceName.isNotBlank()) append("\n\nSource: ").append(article.sourceName)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, article.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "Share story")) }
    }

    val rawArticles = when (newsroomState) {
        is NewsroomFeedState.Loaded -> newsroomState.articles
        is NewsroomFeedState.Error -> newsroomState.cachedArticles
        NewsroomFeedState.Loading -> emptyList()
    }
    val lastUpdatedMs = when (newsroomState) {
        is NewsroomFeedState.Loaded -> newsroomState.lastUpdatedMs
        is NewsroomFeedState.Error -> newsroomState.lastUpdatedMs
        NewsroomFeedState.Loading -> 0L
    }
    val isRefreshing = (newsroomState as? NewsroomFeedState.Loaded)?.isRefreshing == true

    val deskArticles = remember(editorialRewrites) {
        editorialRewrites.map { it.toNewsroomArticle() }
    }
    val allArticles = remember(rawArticles, deskArticles) {
        deskArticles + rawArticles.filter { !it.isDemoSlot && it.kind != ArticleKind.DEMO_SLOT }
    }

    val filteredArticles = remember(selectedRegion, selectedTab, searchQuery, allArticles, deskArticles) {
        val q = searchQuery.trim().lowercase()
        val base = if (selectedTab == "Viki’s Desk") deskArticles else allArticles
        base.filter { art ->
            val region = art.regionScope.ifBlank {
                LiveNewsRepository.inferRegionScope(art.title, art.category, art.sourceName)
            }
            val matchesRegion = selectedRegion == "All" || region.equals(selectedRegion, ignoreCase = true)
            val matchesTab = when (selectedTab) {
                "Trending", "Viki’s Desk" -> true
                "Editorials" -> art.kind == ArticleKind.EDITORIAL || art.kind == ArticleKind.OPINION
                "Politics" -> art.category.equals("Politics", true) ||
                    art.title.contains("politic", true) || art.title.contains("governor", true) ||
                    art.title.contains("senate", true) || art.title.contains("election", true) ||
                    art.title.contains("president", true) || art.title.contains("tinubu", true) ||
                    art.title.contains("assembly", true) || art.title.contains("minister", true)
                "Economy" -> art.category.equals("Economy", true) ||
                    art.title.contains("econom", true) || art.title.contains("inflation", true) ||
                    art.title.contains("naira", true) || art.title.contains("cbn", true) ||
                    art.title.contains("tariff", true) || art.title.contains("gdp", true) ||
                    art.title.contains("interest rate", true) || art.title.contains("budget", true)
                else -> EditorialArticlesCatalog.matchesFilterTab(art, selectedTab)
            }
            val matchesQuery = q.isEmpty() ||
                art.title.lowercase().contains(q) ||
                art.summary.lowercase().contains(q) ||
                art.authorName.lowercase().contains(q) ||
                art.sourceName.lowercase().contains(q) ||
                art.category.lowercase().contains(q) ||
                region.lowercase().contains(q)
            matchesRegion && matchesTab && matchesQuery
        }
    }

    val pagedArticles = remember(filteredArticles, visibleCount) {
        filteredArticles.take(visibleCount)
    }
    val leadStory = remember(pagedArticles, searchQuery, selectedTab, selectedRegion) {
        if (searchQuery.isBlank() && selectedTab == "Trending" && selectedRegion == "All") {
            pagedArticles.firstOrNull { LiveNewsRepository.isValidNewsPhotoUrl(it.imageUrl) }
        } else null
    }
    val gridArticles = remember(pagedArticles, leadStory) {
        if (leadStory != null) pagedArticles.filter { it.id != leadStory.id } else pagedArticles
    }

    // Infinite scroll auto-pagination when user nears the bottom of the feed
    val shouldLoadMore by remember(filteredArticles.size, visibleCount) {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 6 && lastVisible >= totalItems - 4 && visibleCount < filteredArticles.size
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            visibleCount = (visibleCount + NEWS_PAGE_SIZE).coerceAtMost(filteredArticles.size)
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 680.dp

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        EditorialSectionHeader(
                            eyebrow = "Independent Journalism",
                            title = "Newsroom",
                            subtitle = if (lastUpdatedMs > 0L) {
                                "Updated ${LiveNewsRepository.formatTimestampShort(lastUpdatedMs)} • Auto-syncs every 15 min"
                            } else {
                                "Current affairs, business, tech, entertainment, lifestyle & sports."
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ForestGreen.copy(alpha = 0.1f),
                                modifier = Modifier
                                    .clickable(onClick = onOpenOfflineLibrary)
                                    .testTag("newsroom_open_offline_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDone,
                                        contentDescription = "Offline saved",
                                        tint = ForestGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (offlineArticleIds.isNotEmpty()) "Offline (${offlineArticleIds.size})" else "Offline",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForestGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier.testTag("refresh_newsroom_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Refresh newsroom",
                                    tint = ForestGreen
                                )
                            }
                        }
                    }
                }

                // Recently Read compact strip (on-device reading history)
                if (readingHistory.isNotEmpty() && searchQuery.isBlank()) {
                    item(key = "recently_read_strip") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.History,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Recently Read (${readingHistory.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                TextButton(
                                    onClick = onClearReadingHistory,
                                    modifier = Modifier.testTag("clear_reading_history_button")
                                ) {
                                    Text("Clear", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(readingHistory.take(8), key = { "hist_${it.articleId}" }) { entry ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .width(210.dp)
                                            .clickable {
                                                allArticles.firstOrNull { it.id == entry.articleId }?.let(openArticle)
                                            }
                                            .testTag("history_chip_${entry.articleId}")
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = entry.category.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ForestGreen,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = entry.title,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Clean section label strip (no numeric news counts shown)
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Sections & Verified Sources • Punch, Arise, CNN, Al Jazeera, Sky Sports, BBC, Premier League, ESPN & YouTube News",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }

                // Search Bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search headlines, authors, sources or beats...") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("news_search_input")
                    )
                }

                if (newsroomState is NewsroomFeedState.Error) {
                    item {
                        OfflineStatusBanner(
                            message = newsroomState.message,
                            onRetry = onRefresh
                        )
                    }
                }

                // Location Scope Filter Bar
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LOCATION_SCOPES) { region ->
                            FilterChip(
                                selected = selectedRegion == region,
                                onClick = { selectedRegion = region },
                                leadingIcon = if (region != "All") {
                                    { Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                } else null,
                                label = { Text(region) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreenDeep,
                                    selectedLabelColor = WarmGold,
                                    selectedLeadingIconColor = WarmGold
                                ),
                                modifier = Modifier.testTag("news_region_${region.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                // Category Filter Bar
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CATEGORY_TABS) { tab ->
                            FilterChip(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                label = { Text(tab) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (tab == "Editorials" || tab == "Viki’s Desk") SportsEditorialGold else ForestGreen,
                                    selectedLabelColor = if (tab == "Editorials" || tab == "Viki’s Desk") Color.White else WarmGold
                                ),
                                modifier = Modifier.testTag("news_tab_${tab.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                if (newsroomState is NewsroomFeedState.Loading && rawArticles.isEmpty()) {
                    items(4) { SkeletonMediaCard() }
                }

                if (filteredArticles.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = if (selectedTab == "Viki’s Desk") "No desk rewrites yet" else "No matching stories",
                            message = when {
                                selectedTab == "Viki’s Desk" ->
                                    "Tap the Rewrite button on any news story to select, rewrite, and publish it for Viki’s Media House with full author & source attribution."
                                searchQuery.isNotBlank() ->
                                    "No stories matched \"$searchQuery\". Clear your search or switch sections."
                                else ->
                                    "No stories found in $selectedTab right now. Tap refresh or choose another section."
                            },
                            icon = Icons.Filled.Public
                        )
                    }
                } else {
                    // Featured lead story
                    leadStory?.let { lead ->
                        item(key = "lead_${lead.id}") {
                            EditorialStoryCard(
                                article = lead,
                                isSaved = bookmarkedIds.contains(lead.id),
                                isOfflineReady = offlineArticleIds.contains(lead.id),
                                isLead = true,
                                onOpen = { openArticle(lead) },
                                onToggleSave = { onToggleArticleBookmark(lead, bookmarkedIds.contains(lead.id)) },
                                onShare = { shareArticle(lead) },
                                onRewrite = { rewritingArticle = lead }
                            )
                        }
                    }

                    if (isWide) {
                        val rows = gridArticles.chunked(2)
                        items(rows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                pair.forEach { article ->
                                    EditorialStoryCard(
                                        article = article,
                                        isSaved = bookmarkedIds.contains(article.id),
                                        isOfflineReady = offlineArticleIds.contains(article.id),
                                        isLead = false,
                                        onOpen = { openArticle(article) },
                                        onToggleSave = { onToggleArticleBookmark(article, bookmarkedIds.contains(article.id)) },
                                        onShare = { shareArticle(article) },
                                        onRewrite = { rewritingArticle = article },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(gridArticles, key = { it.id }) { article ->
                            EditorialStoryCard(
                                article = article,
                                isSaved = bookmarkedIds.contains(article.id),
                                isOfflineReady = offlineArticleIds.contains(article.id),
                                isLead = false,
                                onOpen = { openArticle(article) },
                                onToggleSave = { onToggleArticleBookmark(article, bookmarkedIds.contains(article.id)) },
                                onShare = { shareArticle(article) },
                                onRewrite = { rewritingArticle = article }
                            )
                        }
                    }

                    // Pagination footer (no numeric counts displayed)
                    if (visibleCount < filteredArticles.size) {
                        item {
                            OutlinedButton(
                                onClick = { visibleCount += NEWS_PAGE_SIZE },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("news_load_more_button")
                            ) {
                                Text("Load More Stories")
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Viki’s Media House • Original writers, outlets, exact dates & times are preserved on every report.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }
            }
        }
    }

    readingArticle?.let { article ->
        val isSaved = bookmarkedIds.contains(article.id)
        val bodyParagraphs = remember(article.id, article.fullBody, article.summary) {
            val sourceText = article.fullBody.ifBlank { article.summary }
            sourceText.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
        }
        ModalBottomSheet(
            onDismissRequest = {
                articleTts.stop()
                readingArticle = null
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (LiveNewsRepository.isValidNewsPhotoUrl(article.imageUrl)) {
                    SmartEditorialImage(
                        imageUrl = article.imageUrl,
                        fallbackResId = null,
                        contentDescription = article.title,
                        isLogo = article.imageIsLogo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(228.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    if (article.imageCredit.isNotBlank()) {
                        Text(
                            text = article.imageCredit,
                            style = MaterialTheme.typography.labelSmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArticleKindBadge(article.kind)
                    Text(
                        text = listOfNotNull(
                            article.category,
                            LiveNewsRepository.formatFullDateTime(article.publishedEpochMs)
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                // Author & publication line
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "By ${article.authorName.ifBlank { article.sourceName.ifBlank { "Newsroom Staff" } }}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = listOfNotNull(
                                article.authorRole.takeIf { it.isNotBlank() },
                                article.sourceName.takeIf { it.isNotBlank() }
                            ).distinct().joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                var selectedSummaryLang by remember(article.id) { mutableStateOf<NewsSummaryLanguage?>(null) }
                val activeSummaryKey = selectedSummaryLang?.let { "${article.id}_${it.name}" }
                val activeSummaryText = activeSummaryKey?.let { languageSummaries[it] }
                val isSummaryLoading = activeSummaryKey != null && summaryLoadingKey == activeSummaryKey

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Translate,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Quick Summary (English • Igbo • Pidgin)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NewsSummaryLanguage.entries, key = { it.name }) { lang ->
                                val selected = selectedSummaryLang == lang
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        articleTts.stop()
                                        if (selected) {
                                            selectedSummaryLang = null
                                        } else {
                                            selectedSummaryLang = lang
                                            onRequestLanguageSummary(article, lang)
                                        }
                                    },
                                    label = { Text(lang.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ForestGreen,
                                        selectedLabelColor = WarmGold
                                    ),
                                    modifier = Modifier.testTag("summary_lang_${lang.name.lowercase()}")
                                )
                            }
                        }
                        if (selectedSummaryLang != null) {
                            when {
                                isSummaryLoading -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = ForestGreen
                                        )
                                        Text(
                                            text = "Generating ${selectedSummaryLang?.label} summary…",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                !activeSummaryText.isNullOrBlank() -> {
                                    Text(
                                        text = activeSummaryText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = MaterialTheme.typography.bodyMedium.fontSize * readerTextScale,
                                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * readerTextScale
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                !summaryError.isNullOrBlank() -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = summaryError,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = {
                                                selectedSummaryLang?.let { onRequestLanguageSummary(article, it) }
                                            }
                                        ) {
                                            Text("Retry")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val speechPayload = if (!activeSummaryText.isNullOrBlank()) {
                    "${article.title}. $activeSummaryText"
                } else {
                    "${article.title}. ${bodyParagraphs.joinToString(" ")}"
                }

                ArticleReaderControlsBar(
                    articleId = article.id,
                    fullSpeechText = speechPayload,
                    ttsState = articleTts,
                    textScale = readerTextScale,
                    onTextScaleChange = {
                        readerTextScale = it
                        onReaderTextScaleChange(it)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                bodyParagraphs.forEach { paragraph ->
                    val isCredit = paragraph.startsWith("Credit:", ignoreCase = true)
                    val baseStyle = if (isCredit) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyLarge
                    Text(
                        text = paragraph,
                        style = baseStyle.copy(
                            fontSize = baseStyle.fontSize * readerTextScale,
                            lineHeight = baseStyle.lineHeight * readerTextScale
                        ),
                        fontStyle = if (isCredit) FontStyle.Italic else FontStyle.Normal,
                        color = if (isCredit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val safeReactionKey = article.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
                val myReaction = myArticleReactions[safeReactionKey]
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "React to this story",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = {
                            readingArticle = null
                            onOpenCommunity()
                        }) {
                            Text("Polls & Tips", color = ForestGreen)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ArticleReaction.entries, key = { it.name }) { reaction ->
                            val selected = myReaction == reaction
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleReaction(article.id, reaction) },
                                label = { Text(reaction.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreen,
                                    selectedLabelColor = WarmGold
                                ),
                                modifier = Modifier.testTag("reaction_${reaction.name.lowercase()}")
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onToggleArticleBookmark(article, isSaved) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.CloudDone else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = if (isSaved) StatusLiveGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isSaved) "Saved Offline" else "Save Offline", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { shareArticle(article) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share", maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            BrandShareCardGenerator.shareArticleAsImage(context, article)
                        }
                    },
                    border = BorderStroke(1.dp, ForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reader_share_card_button")
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Branded Card (WhatsApp / IG)", color = ForestGreen)
                }
                OutlinedButton(
                    onClick = {
                        val target = article
                        readingArticle = null
                        rewritingArticle = target
                    },
                    border = BorderStroke(1.dp, SportsEditorialGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reader_rewrite_button")
                ) {
                    Icon(Icons.Filled.EditNote, contentDescription = null, tint = SportsEditorialGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rewrite for Viki’s Media House", color = SportsEditorialGold)
                }
                // Reader Comments Section (Firestore live feed)
                LaunchedEffect(article.id) {
                    onLoadArticleComments(article.id)
                }
                var commentDraft by remember(article.id) { mutableStateOf("") }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Reader Comments (${articleComments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        placeholder = { Text("Add a respectful comment…") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("article_comment_input")
                    )
                    IconButton(
                        onClick = {
                            if (commentDraft.trim().length >= 2) {
                                onPostArticleComment(article.id, commentDraft.trim())
                                commentDraft = ""
                            }
                        },
                        modifier = Modifier.testTag("article_comment_send_button")
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = "Post comment", tint = ForestGreen)
                    }
                }
                val visibleComments = remember(articleComments, blockedUserIds) {
                    articleComments.filterNot { it.userId in blockedUserIds }
                }
                if (visibleComments.isEmpty()) {
                    Text(
                        text = "Be the first reader to comment on this story.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        visibleComments.forEach { c ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = c.authorName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = c.body,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    if (currentUserId != null && c.userId == currentUserId) {
                                        IconButton(
                                            onClick = { onDeleteArticleComment(article.id, c.id) },
                                            modifier = Modifier.testTag("comment_delete_${c.id}")
                                        ) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete comment", modifier = Modifier.size(18.dp))
                                        }
                                    } else {
                                        IconButton(
                                            onClick = { reportingComment = c },
                                            modifier = Modifier.testTag("comment_report_${c.id}")
                                        ) {
                                            Icon(
                                                Icons.Filled.Flag,
                                                contentDescription = "Report comment",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onBlockUser(c.userId, c.authorName) },
                                            modifier = Modifier.testTag("comment_block_${c.id}")
                                        ) {
                                            Icon(
                                                Icons.Filled.Block,
                                                contentDescription = "Block user",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (article.sourceName.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "In-app reader • Original attribution: ${article.sourceName}" +
                                if (article.regionScope.isNotBlank()) " (${article.regionScope})" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
    rewritingArticle?.let { target ->
        EditorialRewriteSheet(
            article = target,
            onPublish = { item ->
                onPublishRewrite(item)
                selectedTab = "Viki’s Desk"
            },
            onDismiss = { rewritingArticle = null }
        )
    }
    reportingComment?.let { target ->
        ReportContentDialog(
            title = "Report Comment",
            previewText = target.body,
            onDismiss = { reportingComment = null },
            onSubmit = { reason ->
                onReportComment(target.id, target.userId, reason, target.body)
                reportingComment = null
            }
        )
    }
}

@Composable
private fun EditorialStoryCard(
    article: NewsroomArticle,
    isSaved: Boolean,
    isOfflineReady: Boolean = false,
    isLead: Boolean,
    onOpen: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    onRewrite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("news_card_${article.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (article.isDemoSlot) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        border = BorderStroke(
            width = if (article.kind == ArticleKind.EDITORIAL || article.kind == ArticleKind.OPINION) 1.4.dp else 1.dp,
            color = when (article.kind) {
                ArticleKind.EDITORIAL, ArticleKind.OPINION -> SportsEditorialGold.copy(alpha = 0.7f)
                ArticleKind.DEMO_SLOT -> StatusAmber.copy(alpha = 0.45f)
                ArticleKind.REPORTED_NEWS -> MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column {
            val hasPhoto = LiveNewsRepository.isValidNewsPhotoUrl(article.imageUrl)
            if (hasPhoto) {
                // Pure verified publisher photograph — zero overlay labels, zero illustrative placeholders
                SmartEditorialImage(
                    imageUrl = article.imageUrl,
                    fallbackResId = null,
                    contentDescription = article.title,
                    isLogo = article.imageIsLogo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isLead) 232.dp else 178.dp)
                )
            }
            Column(
                modifier = Modifier.padding(
                    start = 14.dp,
                    top = if (hasPhoto) 8.dp else 14.dp,
                    bottom = 12.dp,
                    end = 6.dp
                )
            ) {
                if (hasPhoto && article.imageCredit.isNotBlank()) {
                    Text(
                        text = article.imageCredit,
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    ArticleKindBadge(article.kind)
                    if (isOfflineReady) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = StatusLiveGreen.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "OFFLINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusLiveGreen,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = listOfNotNull(
                            article.category,
                            article.publishedLabel.takeIf { it.isNotBlank() }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = article.title,
                    style = if (isLead) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (isLead) 3 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 10.dp)
                )
                if (article.summary.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = article.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (isLead) 3 else 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = article.authorName.ifBlank { article.sourceName.ifBlank { "Newsroom Staff" } },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (article.sourceName.isNotBlank()) {
                            Text(
                                text = article.sourceName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onRewrite,
                        modifier = Modifier.testTag("rewrite_${article.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = "Rewrite for Viki’s Desk",
                            tint = SportsEditorialGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share story",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("bookmark_${article.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove bookmark" else "Save article",
                            tint = if (isSaved) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArticleKindBadge(kind: ArticleKind) {
    val (bg, fg) = when (kind) {
        ArticleKind.EDITORIAL -> SportsEditorialGold to Color.White
        ArticleKind.OPINION -> SportsBadgeBlue to Color.White
        ArticleKind.DEMO_SLOT -> StatusAmber.copy(alpha = 0.2f) to StatusAmber
        ArticleKind.REPORTED_NEWS -> ForestGreen.copy(alpha = 0.12f) to ForestGreen
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = kind.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun NewsMetricChip(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
