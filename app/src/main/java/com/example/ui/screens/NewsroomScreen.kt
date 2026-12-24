package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BrandCatalog
import com.example.data.LiveNewsRepository
import com.example.data.MediaBookmark
import com.example.data.NewsroomArticle
import com.example.data.NewsroomFeedState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SmartEditorialImage
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsroomScreen(
    newsroomState: NewsroomFeedState,
    bookmarks: List<MediaBookmark>,
    onRefresh: () -> Unit,
    onToggleArticleBookmark: (NewsroomArticle, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.mediaId }.toSet() }
    var readingArticle by remember { mutableStateOf<NewsroomArticle?>(null) }

    val liveArticles = when (newsroomState) {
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
    val allDisplayedArticles = remember(liveArticles) {
        if (liveArticles.isNotEmpty()) liveArticles else BrandCatalog.editorialNewsUpdates
    }
    val filteredArticles = remember(selectedCategory, allDisplayedArticles) {
        if (selectedCategory == "All") allDisplayedArticles
        else allDisplayedArticles.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EditorialSectionHeader(
                        eyebrow = "Journalism",
                        title = "Newsroom",
                        subtitle = if (lastUpdatedMs > 0L) {
                            "Last updated ${LiveNewsRepository.formatTimestampShort(lastUpdatedMs)} • Auto-syncs in background"
                        } else {
                            "Abia State, Nigeria, entertainment, sports, and world dispatches."
                        },
                        modifier = Modifier.weight(1f)
                    )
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

            if (newsroomState is NewsroomFeedState.Error) {
                item {
                    Text(
                        text = newsroomState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (newsroomState is NewsroomFeedState.Loading && liveArticles.isEmpty()) {
                item { LoadingStateCard("Checking for latest stories...") }
            }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BrandCatalog.newsCategories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen,
                            selectedLabelColor = WarmGold
                        )
                    )
                }
            }
        }

        if (filteredArticles.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No stories in $selectedCategory",
                    message = "Select 'All' to read every dispatch.",
                    icon = Icons.Filled.Public
                )
            }
        } else {
            items(filteredArticles, key = { it.id }) { article ->
                val saved = bookmarkedIds.contains(article.id)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { readingArticle = article }
                        .testTag("news_card_${article.id}"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        SmartEditorialImage(
                            imageUrl = article.imageUrl,
                            fallbackResId = article.imageResId ?: R.drawable.img_abia_newsroom,
                            contentDescription = article.title,
                            isLogo = article.imageIsLogo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(206.dp)
                        )
                        Column(
                            modifier = Modifier.padding(
                                start = 16.dp,
                                top = 12.dp,
                                bottom = 14.dp,
                                end = 6.dp
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = listOfNotNull(
                                        article.category,
                                        article.publishedLabel.takeIf { it.isNotBlank() }
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onToggleArticleBookmark(article, saved) },
                                    modifier = Modifier.testTag("bookmark_${article.id}")
                                ) {
                                    Icon(
                                        imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = if (saved) "Remove bookmark" else "Save article",
                                        tint = if (saved) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = article.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                            if (article.summary.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = article.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(end = 10.dp)
                                )
                            }
                        }
                    }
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
                SmartEditorialImage(
                    imageUrl = article.imageUrl,
                    fallbackResId = article.imageResId ?: R.drawable.img_abia_newsroom,
                    contentDescription = article.title,
                    isLogo = article.imageIsLogo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Text(
                    text = listOfNotNull(
                        article.category,
                        article.publishedLabel.takeIf { it.isNotBlank() }
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                bodyParagraphs.forEach { paragraph ->
                    val isCredit = paragraph.startsWith("Credit:", ignoreCase = true)
                    Text(
                        text = paragraph,
                        style = if (isCredit) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyLarge,
                        fontStyle = if (isCredit) FontStyle.Italic else FontStyle.Normal,
                        color = if (isCredit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onToggleArticleBookmark(article, isSaved) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isSaved) "Saved" else "Save")
                    }
                    Button(
                        onClick = { openExternalUrl(context, article.sourceUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (article.sourceName.isNotBlank()) "Original Source" else "Open Website",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
