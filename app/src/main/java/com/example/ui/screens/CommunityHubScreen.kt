package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BrandCatalog
import com.example.data.CommunityPoll
import com.example.data.CommunityPollsCatalog
import com.example.data.EditorialTipQueueItem
import com.example.data.NewsTipRecord
import com.example.data.PollVoteTally
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.ReportContentDialog
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.StatusLiveGreen
import com.example.ui.theme.WarmGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val TIP_CATEGORIES = listOf(
    "Breaking News",
    "Abia State",
    "Roads & Traffic",
    "Community",
    "Sports",
    "Business",
    "Entertainment"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommunityHubScreen(
    initialTab: Int = 0,
    pollTallies: Map<String, PollVoteTally>,
    newsTips: List<NewsTipRecord>,
    isActionLoading: Boolean,
    onVotePoll: (pollId: String, optionIndex: Int) -> Unit,
    onSubmitNewsTip: (
        headline: String,
        location: String,
        category: String,
        details: String,
        contactPhone: String?,
        photoFileName: String?,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteNewsTip: (tipId: String) -> Unit,
    editorialQueue: List<EditorialTipQueueItem> = emptyList(),
    onUpdateQueueStatus: (tipId: String, newStatus: String) -> Unit = { _, _ -> },
    currentUserId: String? = null,
    blockedUserIds: Set<String> = emptySet(),
    onBlockUser: (userId: String, displayName: String) -> Unit = { _, _ -> },
    onReportTip: (tipId: String, reportedUserId: String, reason: String, snippet: String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var reportingTip by remember { mutableStateOf<EditorialTipQueueItem?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = WarmGold,
                    height = 3.dp
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Polls") },
                icon = { Icon(Icons.Filled.HowToVote, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("community_tab_polls")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("News Tip") },
                icon = { Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("community_tab_tips")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Desk Queue") },
                icon = { Icon(Icons.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("community_tab_queue")
            )
        }

        when (selectedTab) {
            0 -> PollsTabContent(
                polls = CommunityPollsCatalog.activePolls,
                tallies = pollTallies,
                onVotePoll = onVotePoll,
                onJumpToTips = { selectedTab = 1 }
            )
            1 -> NewsTipTabContent(
                newsTips = newsTips,
                isActionLoading = isActionLoading,
                onSubmitNewsTip = onSubmitNewsTip,
                onDeleteNewsTip = onDeleteNewsTip
            )
            else -> EditorialQueueTabContent(
                queueItems = editorialQueue.filterNot { it.userId in blockedUserIds },
                currentUserId = currentUserId,
                onUpdateStatus = onUpdateQueueStatus,
                onBlockUser = onBlockUser,
                onReportTip = { tip -> reportingTip = tip }
            )
        }
    }

    reportingTip?.let { target ->
        ReportContentDialog(
            title = "Report News Tip",
            previewText = "${target.headline} — ${target.details}",
            onDismiss = { reportingTip = null },
            onSubmit = { reason ->
                onReportTip(target.id, target.userId, reason, target.headline)
                reportingTip = null
            }
        )
    }
}

@Composable
private fun EditorialQueueTabContent(
    queueItems: List<EditorialTipQueueItem>,
    currentUserId: String?,
    onUpdateStatus: (tipId: String, newStatus: String) -> Unit,
    onBlockUser: (userId: String, displayName: String) -> Unit,
    onReportTip: (EditorialTipQueueItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Newsroom Moderation",
                title = "Editorial Tip Queue",
                subtitle = "Review submitted citizen news tips and approve stories ready for verification."
            )
        }
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Preview desk queue: in production, approval permissions should be locked to editor accounts via Firebase Auth custom claims.",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        if (queueItems.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No tips in the editorial queue yet. Submit one from the News Tip tab to see it appear here for review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(queueItems, key = { it.id }) { item ->
                val statusColor = when (item.status) {
                    "APPROVED" -> StatusLiveGreen
                    "REJECTED" -> MaterialTheme.colorScheme.error
                    else -> WarmGold
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().testTag("queue_item_${item.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = statusColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = item.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "${item.category} • ${item.location}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = item.headline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = item.details,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = buildString {
                                append("Submitted by ${item.authorName}")
                                if (item.hasPhoto) append(" • Has photo")
                                item.reviewedBy?.let { append(" • Reviewed by $it") }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onUpdateStatus(item.id, "APPROVED") },
                                enabled = item.status != "APPROVED",
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier.weight(1f).testTag("queue_approve_${item.id}")
                            ) {
                                Text("Approve")
                            }
                            OutlinedButton(
                                onClick = { onUpdateStatus(item.id, "REJECTED") },
                                enabled = item.status != "REJECTED",
                                modifier = Modifier.weight(1f).testTag("queue_reject_${item.id}")
                            ) {
                                Text("Reject")
                            }
                            if (currentUserId == null || item.userId != currentUserId) {
                                IconButton(
                                    onClick = { onReportTip(item) },
                                    modifier = Modifier.testTag("queue_report_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Flag,
                                        contentDescription = "Report news tip",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onBlockUser(item.userId, item.authorName) },
                                    modifier = Modifier.testTag("queue_block_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Block,
                                        contentDescription = "Block submitter",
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
    }
}

@Composable
private fun PollsTabContent(
    polls: List<CommunityPoll>,
    tallies: Map<String, PollVoteTally>,
    onVotePoll: (String, Int) -> Unit,
    onJumpToTips: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Reader Voice",
                title = "Community Polls",
                subtitle = "Vote live on Abia, Nigeria, sports & radio topics. Your vote syncs securely."
            )
        }
        items(polls, key = { it.id }) { poll ->
            val tally = tallies[poll.id] ?: PollVoteTally(pollId = poll.id)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("poll_card_${poll.id}"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ForestGreen.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = poll.topic.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = if (tally.totalVotes == 1) "1 vote" else "${tally.totalVotes} votes",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = poll.question,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    poll.options.forEachIndexed { idx, label ->
                        val isSelected = tally.myOptionIndex == idx
                        val pct = tally.percentFor(idx)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onVotePoll(poll.id, idx) }
                                .testTag("poll_${poll.id}_opt_$idx"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) ForestGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) ForestGreen else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Your vote",
                                                tint = ForestGreen,
                                                modifier = Modifier
                                                    .padding(end = 6.dp)
                                                    .size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (tally.myOptionIndex != null) {
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (tally.myOptionIndex != null) {
                                    LinearProgressIndicator(
                                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                                        color = if (isSelected) ForestGreen else WarmGold,
                                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }
                    if (tally.myOptionIndex == null) {
                        Text(
                            text = "Tap an option to vote and reveal live results.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onJumpToTips),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = ForestGreenDeep)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoCamera,
                        contentDescription = null,
                        tint = WarmGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Spotted news in your area?",
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Send a photo & quick tip straight to Viki’s Newsroom desk.",
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryBright.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewsTipTabContent(
    newsTips: List<NewsTipRecord>,
    isActionLoading: Boolean,
    onSubmitNewsTip: (
        headline: String,
        location: String,
        category: String,
        details: String,
        contactPhone: String?,
        photoFileName: String?,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteNewsTip: (tipId: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var headline by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TIP_CATEGORIES.first()) }
    var details by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var attachedFileName by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker (Play Store compliant, no broad storage permissions)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    runCatching {
                        val tipsDir = File(context.filesDir, "news_tips").apply { mkdirs() }
                        val fileName = "tip_${System.currentTimeMillis()}.jpg"
                        val dest = File(tipsDir, fileName)
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            val raw = BitmapFactory.decodeStream(input) ?: return@runCatching null
                            val maxDim = 1024
                            val ratio = minOf(maxDim.toFloat() / raw.width, maxDim.toFloat() / raw.height, 1f)
                            val scaled = Bitmap.createScaledBitmap(
                                raw,
                                (raw.width * ratio).toInt().coerceAtLeast(1),
                                (raw.height * ratio).toInt().coerceAtLeast(1),
                                true
                            )
                            FileOutputStream(dest).use { out ->
                                scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
                            }
                            fileName to scaled
                        }
                    }.getOrNull()
                }
                if (saved != null) {
                    attachedFileName = saved.first
                    attachedBitmap = saved.second
                } else {
                    formError = "Could not attach that photo. Please try another image."
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Citizen Reporting",
                title = "Send a News Tip",
                subtitle = "Report an event, traffic issue, or community story from Abia State or anywhere in Nigeria."
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = headline,
                        onValueChange = {
                            headline = it
                            formError = null
                        },
                        label = { Text("Headline or topic *") },
                        placeholder = { Text("e.g., Flooding on Aba-Owerri Road") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tip_headline_input")
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = {
                            location = it
                            formError = null
                        },
                        label = { Text("Location / LGA / City *") },
                        placeholder = { Text("e.g., Aba North, Umuahia, Enugu") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tip_location_input")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TIP_CATEGORIES.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ForestGreen,
                                        selectedLabelColor = WarmGold
                                    )
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = details,
                        onValueChange = {
                            details = it
                            formError = null
                        },
                        label = { Text("What happened? *") },
                        placeholder = { Text("Share key facts, time, and what editors should verify…") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tip_details_input")
                    )
                    OutlinedTextField(
                        value = contactPhone,
                        onValueChange = { contactPhone = it },
                        label = { Text("Optional phone or WhatsApp") },
                        placeholder = { Text("Only if editors may follow up") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (attachedBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            Image(
                                bitmap = attachedBitmap!!.asImageBitmap(),
                                contentDescription = "Attached news tip photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            IconButton(
                                onClick = {
                                    attachedBitmap = null
                                    attachedFileName = null
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .background(ForestGreenDeep.copy(alpha = 0.78f), RoundedCornerShape(50))
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove photo", tint = IvoryBright)
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tip_attach_photo_button")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (attachedBitmap == null) "Attach Photo (Private Photo Picker)" else "Change Attached Photo")
                    }
                    Text(
                        text = "Tip metadata syncs privately to Viki’s editorial desk. Attached photos stay saved on this device unless shared via WhatsApp.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!formError.isNullOrBlank()) {
                        Text(
                            text = formError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                when {
                                    headline.trim().length < 5 -> formError = "Please enter a brief headline (at least 5 characters)."
                                    location.trim().length < 2 -> formError = "Please add the location or city."
                                    details.trim().length < 10 -> formError = "Please share a few more details about what happened."
                                    else -> {
                                        onSubmitNewsTip(
                                            headline.trim(),
                                            location.trim(),
                                            selectedCategory,
                                            details.trim(),
                                            contactPhone.trim().ifEmpty { null },
                                            attachedFileName
                                        ) {
                                            headline = ""
                                            location = ""
                                            details = ""
                                            contactPhone = ""
                                            attachedBitmap = null
                                            attachedFileName = null
                                        }
                                    }
                                }
                            },
                            enabled = !isActionLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = IvoryBright),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tip_submit_button")
                        ) {
                            if (isActionLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = IvoryBright
                                )
                            } else {
                                Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Submit Tip")
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                val msg = buildString {
                                    append("News Tip for Viki's Media House\n")
                                    append("Category: ").append(selectedCategory).append("\n")
                                    if (headline.isNotBlank()) append("Headline: ").append(headline.trim()).append("\n")
                                    if (location.isNotBlank()) append("Location: ").append(location.trim()).append("\n")
                                    if (details.isNotBlank()) append("Details: ").append(details.trim())
                                }
                                openExternalUrl(context, BrandCatalog.buildWhatsAppUrl(msg))
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Send via WhatsApp", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp")
                        }
                    }
                }
            }
        }

        if (newsTips.isNotEmpty()) {
            item {
                Text(
                    text = "Your Submitted Tips (${newsTips.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(newsTips, key = { it.id }) { tip ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = StatusLiveGreen.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = tip.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StatusLiveGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (tip.hasPhoto) {
                                    Text(
                                        text = "• Photo attached",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                            Text(
                                text = tip.headline,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${tip.location} — ${tip.details}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(top = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                            Text(
                                text = "Status: Pending Editorial Review",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteNewsTip(tip.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete news tip",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
