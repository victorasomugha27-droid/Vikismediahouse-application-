package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Work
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BrandCatalog
import com.example.data.EnquiryCategory
import com.example.data.JobOfferItem
import com.example.data.JobsAndRadioAdsCatalog
import com.example.data.JobsLiveRepository
import com.example.data.LiveRemoteJob
import com.example.data.MediaBookmark
import com.example.data.RadioAdPackage
import com.example.data.RadioAdStation
import com.example.data.ServiceEnquiry
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.WarmGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobOffersTab(
    bookmarks: List<MediaBookmark>,
    enquiries: List<ServiceEnquiry>,
    isActionLoading: Boolean,
    onToggleJobBookmark: (JobOfferItem, Boolean) -> Unit,
    onSubmitEnquiry: (EnquiryCategory, String, String, String?, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedJob by remember { mutableStateOf<JobOfferItem?>(null) }
    var applyingJob by remember { mutableStateOf<JobOfferItem?>(null) }
    val liveJobsRepo = remember(context) { JobsLiveRepository(context) }
    var remoteJobs by remember { mutableStateOf<List<LiveRemoteJob>>(emptyList()) }

    LaunchedEffect(liveJobsRepo) {
        val cached = liveJobsRepo.loadCached()
        if (cached.isNotEmpty()) remoteJobs = cached
        val fresh = liveJobsRepo.syncLiveJobs()
        if (fresh.isNotEmpty()) remoteJobs = fresh
    }

    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.mediaId }.toSet() }
    val jobApplications = remember(enquiries) {
        enquiries.filter { it.category == EnquiryCategory.JOB_APPLICATION.name }
    }

    val filteredJobs = remember(selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        JobsAndRadioAdsCatalog.jobOffers.filter { job ->
            val matchCat = selectedCategory == "All" || job.category.equals(selectedCategory, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                job.title.lowercase().contains(q) ||
                job.company.lowercase().contains(q) ||
                job.location.lowercase().contains(q) ||
                job.summary.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Careers & Opportunities",
                title = "Job Offers",
                subtitle = "Media, radio, journalism, tech, creative & sales openings across Abia State and remote."
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Confirm active vacancy status directly with the Viki’s Media House desk before submitting personal ID documents.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search roles, locations, skills...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("jobs_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(JobsAndRadioAdsCatalog.jobCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen,
                            selectedLabelColor = WarmGold
                        ),
                        modifier = Modifier.testTag("jobs_cat_${cat.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        if (filteredJobs.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No matching jobs",
                    message = "Try clearing your search or choosing another category.",
                    icon = Icons.Filled.Work
                )
            }
        } else {
            items(filteredJobs, key = { it.id }) { job ->
                val isSaved = bookmarkedIds.contains(job.id)
                JobOfferCard(
                    job = job,
                    isSaved = isSaved,
                    onClick = { selectedJob = job },
                    onToggleSave = { onToggleJobBookmark(job, isSaved) },
                    onApply = { applyingJob = job }
                )
            }
        }

        // ZipRecruiter Direct Category Links
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Public, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ZIPRECRUITER LIVE JOB LINKS",
                        style = MaterialTheme.typography.labelMedium,
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Browse active vacancies directly on ZipRecruiter across tech, writing, media, design, sales & remote roles.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(JobsLiveRepository.zipRecruiterLinks, key = { it.id }) { zr ->
                        Card(
                            modifier = Modifier
                                .width(248.dp)
                                .clickable { openExternalUrl(context, zr.url) }
                                .testTag("ziprecruiter_card_${zr.id}"),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = ForestGreenDeep),
                            border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ZIPRECRUITER • ${zr.category.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmGold,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = "Open ZipRecruiter",
                                        tint = WarmGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(zr.title, style = MaterialTheme.typography.titleSmall, color = IvoryBright, maxLines = 2)
                                Text(zr.subtitle, style = MaterialTheme.typography.bodySmall, color = Ivory.copy(alpha = 0.8f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // Live Global Remote Jobs (Remotive public API)
        if (remoteJobs.isNotEmpty()) {
            item {
                EditorialSectionHeader(
                    eyebrow = "Live Feed • Remotive",
                    title = "Global Remote Openings",
                    subtitle = "${remoteJobs.size} verified remote listings synced live with direct apply links."
                )
            }
            val filteredRemote = remoteJobs.filter { rj ->
                val q = searchQuery.trim().lowercase()
                q.isEmpty() || rj.title.lowercase().contains(q) || rj.company.lowercase().contains(q) || rj.category.lowercase().contains(q)
            }.take(20)
            items(filteredRemote, key = { it.id }) { rj ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openExternalUrl(context, rj.url) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${rj.sourceName.uppercase()} • ${rj.category.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(rj.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${rj.company} • ${rj.location} • ${rj.jobType}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(rj.salary, style = MaterialTheme.typography.labelSmall, color = ForestGreen, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { openExternalUrl(context, rj.url) }) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Apply on ${rj.sourceName}", tint = ForestGreen)
                        }
                    }
                }
            }
        }

        if (jobApplications.isNotEmpty()) {
            item {
                Text(
                    text = "Your Submitted Applications (${jobApplications.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(jobApplications.take(5), key = { it.id }) { enq ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "APPLICATION • PENDING DESK REVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(enq.title, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(enq.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    selectedJob?.let { job ->
        val isSaved = bookmarkedIds.contains(job.id)
        ModalBottomSheet(
            onDismissRequest = { selectedJob = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = job.imageResId),
                    contentDescription = job.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Text(
                    text = "${job.category.uppercase()} • ${job.workType.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
                Text(job.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${job.company} • ${job.location}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "Pay: ${job.compensationNote}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ForestGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Text(job.summary, style = MaterialTheme.typography.bodyLarge)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Requirements", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                job.requirements.forEach { req ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(req, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        selectedJob = null
                        applyingJob = job
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Apply in App")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onToggleJobBookmark(job, isSaved) },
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
                    OutlinedButton(
                        onClick = {
                            val url = BrandCatalog.buildWhatsAppUrl(
                                "Hello Viki's Media House, I am applying for the role: ${job.title} (${job.location})."
                            )
                            openExternalUrl(context, url)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    applyingJob?.let { job ->
        var fullName by remember(job.id) { mutableStateOf("") }
        var phone by remember(job.id) { mutableStateOf("") }
        var pitch by remember(job.id) { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { applyingJob = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Apply: ${job.title}", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Your application is saved securely to your account for desk review.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it.take(80) },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.take(32) },
                    label = { Text("Phone / WhatsApp Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pitch,
                    onValueChange = { pitch = it.take(800) },
                    label = { Text("Experience summary & portfolio link") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val combinedDetails = buildString {
                            if (fullName.isNotBlank()) append("Applicant: ").append(fullName.trim()).append("\n")
                            append("Role: ").append(job.title).append(" (").append(job.location).append(")\n\n")
                            append(pitch.trim())
                        }.take(1000)
                        onSubmitEnquiry(
                            EnquiryCategory.JOB_APPLICATION,
                            "Job: ${job.title}".take(120),
                            combinedDetails,
                            phone.trim().ifBlank { null }
                        ) {
                            applyingJob = null
                        }
                    },
                    enabled = !isActionLoading && fullName.trim().length >= 2 && pitch.trim().length >= 4,
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Application")
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun JobOfferCard(
    job: JobOfferItem,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    onApply: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("job_card_${job.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ForestGreen,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Work, contentDescription = null, tint = WarmGold, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${job.category} • ${job.workType}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(job.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(job.company, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onToggleSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove saved job" else "Save job",
                        tint = if (isSaved) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(job.location, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(job.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = job.compensationNote,
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestGreen,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onApply,
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Apply")
                }
            }
        }
    }
}

@Composable
fun RadioAdvertsTab(
    enquiries: List<ServiceEnquiry>,
    isActionLoading: Boolean,
    onSubmitEnquiry: (EnquiryCategory, String, String, String?, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var selectedStationChoice by remember { mutableStateOf("Both Stations (103.7 + 93.3 FM)") }
    var selectedPackage by remember { mutableStateOf(JobsAndRadioAdsCatalog.radioAdPackages.first()) }
    var businessName by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var campaignBrief by remember { mutableStateOf("") }

    val stationOptions = listOf(
        "Don FM 103.7",
        "Ikoro 93.3 FM",
        "Both Stations (103.7 + 93.3 FM)"
    )

    val resolvedCategory = remember(selectedStationChoice, selectedPackage) {
        when {
            selectedPackage.enquiryCategory == EnquiryCategory.JINGLES_AUDIO -> EnquiryCategory.JINGLES_AUDIO
            selectedStationChoice.startsWith("Ikoro") -> EnquiryCategory.RADIO_ADVERT_IKORO
            else -> EnquiryCategory.RADIO_ADVERT_DONFM
        }
    }

    val radioAdEnquiries = remember(enquiries) {
        enquiries.filter {
            it.category == EnquiryCategory.RADIO_ADVERT_DONFM.name ||
                it.category == EnquiryCategory.RADIO_ADVERT_IKORO.name ||
                it.category == EnquiryCategory.JINGLES_AUDIO.name
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = ForestGreenDeep)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(ForestGreenDeep, ForestGreen)))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = WarmGold, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("RADIO ADVERT DESK", style = MaterialTheme.typography.labelMedium, color = WarmGold, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Advertise on Don FM 103.7 & Ikoro 93.3 FM",
                        style = MaterialTheme.typography.headlineSmall,
                        color = IvoryBright
                    )
                    Text(
                        text = "Reach Umuahia, Abia State & surrounding communities with commercial jingles, live presenter mentions, Igbo announcements, and sponsored shows. Rate cards and air-time slots are confirmed directly via our advert desk.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Ivory.copy(alpha = 0.88f)
                    )
                }
            }
        }

        // Verified Station Profiles
        items(JobsAndRadioAdsCatalog.radioPartnerStations, key = { it.id }) { station ->
            RadioPartnerStationCard(
                station = station,
                onSelectForBooking = {
                    selectedStationChoice = station.name
                },
                onOpenWhatsApp = {
                    val url = BrandCatalog.buildWhatsAppUrl(
                        "Hello Viki's Media House, I want to book a radio advert on ${station.name} (${station.city}). Please share your current rate card and available slots."
                    )
                    openExternalUrl(context, url)
                }
            )
        }

        // Ad Format Packages
        item {
            EditorialSectionHeader(
                eyebrow = "Ad Formats",
                title = "Radio Advert Packages",
                subtitle = "Select a format to prefill your booking enquiry below."
            )
        }
        items(JobsAndRadioAdsCatalog.radioAdPackages, key = { it.id }) { pkg ->
            val isSelected = selectedPackage.id == pkg.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedPackage = pkg
                        if (pkg.stationId == "ikoro_93_3_fm") {
                            selectedStationChoice = "Ikoro 93.3 FM"
                        }
                    }
                    .testTag("radio_pkg_${pkg.id}"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(
                    width = if (isSelected) 1.6.dp else 1.dp,
                    color = if (isSelected) ForestGreen else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${pkg.format.uppercase()} • ${pkg.durationOrFreq}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                        if (isSelected) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = ForestGreen, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(pkg.title, style = MaterialTheme.typography.titleMedium)
                    Text(pkg.audienceNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(pkg.priceNote, style = MaterialTheme.typography.labelMedium, color = ForestGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // In-App Radio Advert Booking Form
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Book Radio Advert Enquiry", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Selected package: ${selectedPackage.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(stationOptions) { st ->
                            FilterChip(
                                selected = selectedStationChoice == st,
                                onClick = { selectedStationChoice = st },
                                label = { Text(st) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreen,
                                    selectedLabelColor = WarmGold
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it.take(100) },
                        label = { Text("Business / Organization Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("radio_ad_business_input")
                    )
                    OutlinedTextField(
                        value = contactPhone,
                        onValueChange = { contactPhone = it.take(32) },
                        label = { Text("WhatsApp / Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = campaignBrief,
                        onValueChange = { campaignBrief = it.take(800) },
                        label = { Text("Ad message, preferred dates, English/Igbo notes") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("radio_ad_brief_input")
                    )
                    Button(
                        onClick = {
                            val titleText = "$selectedStationChoice: ${businessName.trim()}".take(120)
                            val detailText = buildString {
                                append("Station(s): ").append(selectedStationChoice).append("\n")
                                append("Package: ").append(selectedPackage.title).append("\n\n")
                                append(campaignBrief.trim())
                            }.take(1000)
                            onSubmitEnquiry(
                                resolvedCategory,
                                titleText,
                                detailText,
                                contactPhone.trim().ifBlank { null }
                            ) {
                                businessName = ""
                                contactPhone = ""
                                campaignBrief = ""
                            }
                        },
                        enabled = !isActionLoading && businessName.trim().length >= 2 && campaignBrief.trim().length >= 4,
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_radio_ad_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Radio Advert Enquiry")
                    }
                    OutlinedButton(
                        onClick = {
                            val msg = buildString {
                                append("Hello Viki's Media House Radio Advert Desk, I want to book an advert.\n")
                                append("Station: ").append(selectedStationChoice).append("\n")
                                append("Format: ").append(selectedPackage.title).append("\n")
                                if (businessName.isNotBlank()) append("Business: ").append(businessName.trim()).append("\n")
                                if (campaignBrief.isNotBlank()) append("Details: ").append(campaignBrief.trim())
                            }
                            openExternalUrl(context, BrandCatalog.buildWhatsAppUrl(msg))
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Directly on WhatsApp")
                    }
                }
            }
        }

        if (radioAdEnquiries.isNotEmpty()) {
            item {
                Text(
                    text = "Your Radio Advert Enquiries (${radioAdEnquiries.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(radioAdEnquiries.take(5), key = { it.id }) { enq ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${EnquiryCategory.fromRaw(enq.category).label.uppercase()} • PENDING CONFIRMATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(enq.title, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(enq.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun RadioPartnerStationCard(
    station: RadioAdStation,
    onSelectForBooking: () -> Unit,
    onOpenWhatsApp: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Image(
                painter = painterResource(id = station.imageResId),
                contentDescription = station.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            )
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Radio, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${station.frequency} • ${station.groupName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(station.name, style = MaterialTheme.typography.headlineSmall)
                Text(station.audienceFocus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(station.address, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onSelectForBooking, modifier = Modifier.weight(1f)) {
                        Text("Select Station")
                    }
                    Button(
                        onClick = onOpenWhatsApp,
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rate Card")
                    }
                }
            }
        }
    }
}
