package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EditorialDeskRepository
import com.example.data.EditorialRewriteItem
import com.example.data.LiveNewsRepository
import com.example.data.NewsroomArticle
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SportsEditorialGold
import com.example.ui.theme.WarmGold

/**
 * In-app Editorial Selection & Rewriting Sheet for Viki's Media House.
 * Locks and preserves original writer/author, outlet name, original headline, exact date & time.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorialRewriteSheet(
    article: NewsroomArticle,
    onPublish: (EditorialRewriteItem) -> Unit,
    onDismiss: () -> Unit
) {
    val initialDraft = remember(article.id) { EditorialDeskRepository.generateRewriteDraft(article) }
    val exactDateTime = remember(article.publishedEpochMs) {
        LiveNewsRepository.formatFullDateTime(article.publishedEpochMs)
    }
    val originalAuthor = remember(article) {
        article.authorName.ifBlank { article.sourceName.ifBlank { "Staff Reporter" } }
    }
    val originalSource = remember(article) {
        article.sourceName.ifBlank { "Verified News Source" }
    }

    var headline by remember(article.id) { mutableStateOf(initialDraft.first) }
    var summary by remember(article.id) { mutableStateOf(initialDraft.second) }
    var body by remember(article.id) { mutableStateOf(initialDraft.third) }
    var deskByline by remember(article.id) { mutableStateOf("Viki’s Editorial Desk") }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.EditNote, contentDescription = null, tint = SportsEditorialGold, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "VIKI’S EDITORIAL DESK",
                        style = MaterialTheme.typography.labelSmall,
                        color = SportsEditorialGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Rewrite & Publish Story",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Preserved Original Source Reference Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "ORIGINAL REFERENCE (AUTO-ATTRIBUTED)",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Writer / Author: $originalAuthor",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Source: $originalSource",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Published: $exactDateTime",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    val regenerated = EditorialDeskRepository.generateRewriteDraft(article)
                    headline = regenerated.first
                    summary = regenerated.second
                    body = regenerated.third
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("editorial_auto_draft_button")
            ) {
                Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Auto-Draft Viki’s Rewrite")
            }

            OutlinedTextField(
                value = deskByline,
                onValueChange = { deskByline = it },
                label = { Text("Viki’s Desk / Editor Byline") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = headline,
                onValueChange = { headline = it },
                label = { Text("Rewritten Headline") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editorial_headline_input")
            )

            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Lead Summary") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Rewritten Story Body") },
                minLines = 5,
                maxLines = 10,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onPublish(
                            EditorialRewriteItem(
                                id = "",
                                originalArticleId = article.id,
                                originalTitle = article.title,
                                originalAuthor = originalAuthor,
                                originalSource = originalSource,
                                originalSourceUrl = article.sourceUrl,
                                originalPublishedEpochMs = article.publishedEpochMs,
                                originalPublishedDateTime = exactDateTime,
                                rewrittenTitle = headline.trim().ifBlank { article.title },
                                rewrittenSummary = summary.trim().ifBlank { article.summary },
                                rewrittenBody = body.trim().ifBlank { article.summary },
                                category = article.category,
                                regionScope = article.regionScope.ifBlank { "Nigeria" },
                                deskByline = deskByline.trim().ifBlank { "Viki’s Editorial Desk" },
                                imageUrl = article.imageUrl,
                                imageCredit = article.imageCredit
                            )
                        )
                        onDismiss()
                    },
                    enabled = headline.isNotBlank() && body.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SportsEditorialGold,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("editorial_publish_button")
                ) {
                    Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publish")
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
