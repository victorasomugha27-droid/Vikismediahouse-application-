package com.example.ui.screens

import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ai.DocAnalysisMode
import com.example.ai.DocAnalysisResult
import com.example.ai.GroundedSearchResult
import com.example.ai.GroundedSource
import com.example.ai.LoadedDocument
import com.example.ai.OfficeDocExtractor
import com.example.ai.SupportedDocFormat
import com.example.ai.VikisAiRepository
import com.example.data.AiRecord
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.WarmGold

sealed interface GroundedSearchUiState {
    data object Idle : GroundedSearchUiState
    data class Streaming(val query: String, val partialText: String) : GroundedSearchUiState
    data class Success(val result: GroundedSearchResult) : GroundedSearchUiState
    data class Error(val query: String, val message: String) : GroundedSearchUiState
}

sealed interface DocAnalysisUiState {
    data object Idle : DocAnalysisUiState
    data class LoadingFile(val fileName: String) : DocAnalysisUiState
    data class Analyzing(val mode: DocAnalysisMode, val partialText: String) : DocAnalysisUiState
    data class Success(val result: DocAnalysisResult) : DocAnalysisUiState
    data class Error(val message: String) : DocAnalysisUiState
}

private val QUICK_SEARCH_PROMPTS = listOf(
    "Latest NPFL table & Abia Warriors result",
    "NBA Eastern & Western standings today",
    "Breaking news from Abia State & Nigeria",
    "UEFA Champions League fixtures this week",
    "Afrobeats & Nollywood top releases today"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiDeskScreen(
    searchState: GroundedSearchUiState,
    selectedDocument: LoadedDocument?,
    docState: DocAnalysisUiState,
    savedRecords: List<AiRecord>,
    onRunSearch: (String) -> Unit,
    onSaveSearchResult: (GroundedSearchResult) -> Unit,
    onDocumentUriPicked: (Uri) -> Unit,
    onClearDocument: () -> Unit,
    onAnalyzeDocument: (DocAnalysisMode, String) -> Unit,
    onSaveDocResult: (DocAnalysisResult) -> Unit,
    onDeleteSavedRecord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var docQuestion by rememberSaveable { mutableStateOf("") }
    var docMode by rememberSaveable { mutableStateOf(DocAnalysisMode.SUMMARY) }
    var inAppSourceUrl by remember { mutableStateOf<GroundedSource?>(null) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onDocumentUriPicked(uri)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Brand Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(ForestGreenDeep, ForestGreen)))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmGold,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = ForestGreenDeep,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Research & Document Desk",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live Google Search grounding • PDF, Word, Excel & Slides • Cloud synced",
                        style = MaterialTheme.typography.labelSmall,
                        color = Ivory.copy(alpha = 0.85f),
                        maxLines = 2
                    )
                }
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = ForestGreen
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Live Search", maxLines = 1) },
                modifier = Modifier.testTag("ai_tab_search")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Doc Analyzer", maxLines = 1) },
                modifier = Modifier.testTag("ai_tab_docs")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = {
                    val label = if (savedRecords.isEmpty()) "Saved" else "Saved (${savedRecords.size})"
                    Text(label, maxLines = 1)
                },
                modifier = Modifier.testTag("ai_tab_saved")
            )
        }

        when (selectedTab) {
            0 -> LiveSearchTab(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                state = searchState,
                onSubmit = { q ->
                    searchQuery = q
                    onRunSearch(q)
                },
                onSave = onSaveSearchResult,
                onOpenSourceInApp = { inAppSourceUrl = it }
            )

            1 -> DocAnalyzerTab(
                document = selectedDocument,
                docState = docState,
                selectedMode = docMode,
                onModeChange = { docMode = it },
                question = docQuestion,
                onQuestionChange = { docQuestion = it },
                onPickDocument = { openDocLauncher.launch(OfficeDocExtractor.SUPPORTED_MIME_TYPES) },
                onClearDocument = onClearDocument,
                onAnalyze = { onAnalyzeDocument(docMode, docQuestion) },
                onSaveResult = onSaveDocResult
            )

            else -> SavedRecordsTab(
                records = savedRecords,
                onDelete = onDeleteSavedRecord,
                onOpenSourceInApp = { inAppSourceUrl = it }
            )
        }
    }

    inAppSourceUrl?.let { source ->
        ModalBottomSheet(
            onDismissRequest = { inAppSourceUrl = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Language, contentDescription = null, tint = ForestGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = source.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = source.url,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { inAppSourceUrl = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close source reader")
                    }
                }
                HorizontalDivider()
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = false
                            settings.domStorageEnabled = false
                            webViewClient = WebViewClient()
                            loadUrl(source.url)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 420.dp, max = 560.dp)
                )
            }
        }
    }
}

@Composable
private fun LiveSearchTab(
    query: String,
    onQueryChange: (String) -> Unit,
    state: GroundedSearchUiState,
    onSubmit: (String) -> Unit,
    onSave: (GroundedSearchResult) -> Unit,
    onOpenSourceInApp: (GroundedSource) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Ask with Live Google Search Grounding",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_search_input"),
                        placeholder = { Text("Ask about live scores, Abia news, prices, events…") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear query")
                                }
                            }
                        },
                        singleLine = false,
                        maxLines = 3
                    )
                    Button(
                        onClick = { onSubmit(query) },
                        enabled = query.trim().length >= 2 && state !is GroundedSearchUiState.Streaming,
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = IvoryBright),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_search_submit")
                    ) {
                        if (state is GroundedSearchUiState.Streaming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = WarmGold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Searching Google…")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Search & Verify Live")
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QUICK_SEARCH_PROMPTS) { prompt ->
                    Surface(
                        modifier = Modifier
                            .clickable { onSubmit(prompt) }
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(prompt, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }
        }

        when (state) {
            GroundedSearchUiState.Idle -> item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(alpha = 0.06f)),
                    border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Real-time facts with source citations",
                            style = MaterialTheme.typography.titleSmall,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Answers pull current information from Google Search and show clickable sources right inside the app — zero external browser redirects.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is GroundedSearchUiState.Streaming -> item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ForestGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Grounding answer via Google Search…",
                                style = MaterialTheme.typography.labelMedium,
                                color = ForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (state.partialText.isNotBlank()) {
                            Text(
                                text = state.partialText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            is GroundedSearchUiState.Error -> item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        OutlinedButton(onClick = { onSubmit(state.query) }) {
                            Text("Retry")
                        }
                    }
                }
            }

            is GroundedSearchUiState.Success -> {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "VERIFIED BRIEFING",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = WarmGold.copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = "${state.result.sources.size} sources",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForestGreenDeep,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = state.result.query,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.result.answer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            HorizontalDivider()
                            OutlinedButton(
                                onClick = { onSave(state.result) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ai_search_save_cloud")
                            ) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Save Briefing to Cloud Database")
                            }
                        }
                    }
                }

                if (state.result.sources.isNotEmpty()) {
                    item {
                        EditorialSectionHeader(
                            eyebrow = "Google Search Citations",
                            title = "Referenced Web Sources",
                            subtitle = "Tap any source to inspect it inside the app reader."
                        )
                    }
                    items(state.result.sources, key = { it.url }) { src ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSourceInApp(src) },
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Language, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(src.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(src.url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
private fun DocAnalyzerTab(
    document: LoadedDocument?,
    docState: DocAnalysisUiState,
    selectedMode: DocAnalysisMode,
    onModeChange: (DocAnalysisMode) -> Unit,
    question: String,
    onQuestionChange: (String) -> Unit,
    onPickDocument: () -> Unit,
    onClearDocument: () -> Unit,
    onAnalyze: () -> Unit,
    onSaveResult: (DocAnalysisResult) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Upload / File Picker Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val icon = when (document?.format) {
                            SupportedDocFormat.PDF -> Icons.Filled.PictureAsPdf
                            SupportedDocFormat.XLSX -> Icons.Filled.TableChart
                            SupportedDocFormat.PPTX -> Icons.Filled.Slideshow
                            SupportedDocFormat.DOCX -> Icons.Filled.Description
                            else -> Icons.Filled.UploadFile
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ForestGreen,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(icon, contentDescription = null, tint = WarmGold, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = document?.displayName ?: "Upload Document or File",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (document != null) {
                                    "${document.format.label} • ${document.sizeLabel} • ${document.pageOrSectionHint}"
                                } else {
                                    "Supports PDF, Word (.docx), Excel (.xlsx), PowerPoint (.pptx) & TXT up to 18 MB"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (document != null) {
                            IconButton(onClick = onClearDocument) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove file")
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPickDocument,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = IvoryBright),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_doc_pick_button")
                        ) {
                            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (document == null) "Choose File" else "Change File")
                        }
                    }
                }
            }
        }

        // Mode Chips + Question Field + Analyze CTA
        if (document != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DocAnalysisMode.entries) { mode ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = { onModeChange(mode) },
                                label = { Text(mode.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreen,
                                    selectedLabelColor = IvoryBright
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ai_doc_mode_${mode.name.lowercase()}")
                            )
                        }
                    }

                    if (selectedMode == DocAnalysisMode.QA) {
                        OutlinedTextField(
                            value = question,
                            onValueChange = onQuestionChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_doc_question_input"),
                            placeholder = { Text("Ask anything grounded in this document…") },
                            maxLines = 3
                        )
                    }

                    Button(
                        onClick = onAnalyze,
                        enabled = docState !is DocAnalysisUiState.Analyzing &&
                            docState !is DocAnalysisUiState.LoadingFile &&
                            (selectedMode != DocAnalysisMode.QA || question.trim().length >= 2),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = ForestGreenDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_doc_analyze_button")
                    ) {
                        if (docState is DocAnalysisUiState.Analyzing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ForestGreenDeep)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing ${document.format.extension.uppercase()}…")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                when (selectedMode) {
                                    DocAnalysisMode.SUMMARY -> "Summarize Key Points"
                                    DocAnalysisMode.STRUCTURED -> "Extract Structured Data"
                                    DocAnalysisMode.QA -> "Ask Document"
                                }
                            )
                        }
                    }
                }
            }
        }

        // Results / Progress / Error
        when (docState) {
            DocAnalysisUiState.Idle -> {
                if (document == null) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(alpha = 0.06f)),
                            border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Private zero-permission file picker", style = MaterialTheme.typography.titleSmall, color = ForestGreen, fontWeight = FontWeight.Bold)
                                Text(
                                    "Pick contracts, reports, budgets, school notes, spreadsheets, or slide decks using Android's built-in file picker. PDFs are sent directly and Office files (.docx, .xlsx, .pptx) are parsed locally before analysis.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            is DocAnalysisUiState.LoadingFile -> item {
                Card(shape = MaterialTheme.shapes.medium) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ForestGreen)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Reading ${docState.fileName}…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            is DocAnalysisUiState.Analyzing -> item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ForestGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Running ${docState.mode.label}…", style = MaterialTheme.typography.labelMedium, color = ForestGreen, fontWeight = FontWeight.Bold)
                        }
                        if (docState.partialText.isNotBlank()) {
                            Text(docState.partialText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            is DocAnalysisUiState.Error -> item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = docState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            is DocAnalysisUiState.Success -> item {
                val res = docState.result
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = res.mode.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = res.fileName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val structured = res.structuredData
                        if (structured != null) {
                            Text(structured.documentTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ForestGreen.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    structured.documentType,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (structured.executiveSummary.isNotBlank()) {
                                Text(structured.executiveSummary, style = MaterialTheme.typography.bodyMedium)
                            }
                            StructuredListBlock("Key Points", structured.keyPoints)
                            StructuredListBlock("Metrics, Amounts & Dates", structured.keyMetricsOrDates)
                            StructuredListBlock("Action Items", structured.actionItems)
                            StructuredListBlock("People & Organizations", structured.peopleOrOrganizations)
                        } else {
                            if (res.question.isNotBlank()) {
                                Text("Q: ${res.question}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                            }
                            Text(res.answerText, style = MaterialTheme.typography.bodyMedium)
                        }

                        HorizontalDivider()
                        OutlinedButton(
                            onClick = { onSaveResult(res) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ai_doc_save_cloud")
                        ) {
                            Icon(Icons.Filled.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Analysis to Cloud Database")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StructuredListBlock(title: String, items: List<String>) {
    if (items.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = ForestGreen, fontWeight = FontWeight.Bold)
        items.forEach { entry ->
            Text("• $entry", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun SavedRecordsTab(
    records: List<AiRecord>,
    onDelete: (String) -> Unit,
    onOpenSourceInApp: (GroundedSource) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Cloud Firestore Sync",
                title = "Saved Searches & Analyses",
                subtitle = "Backed up securely to your Google account across devices."
            )
        }

        if (records.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = "Nothing saved yet. Run a Live Search or analyze a PDF/Word/Excel/PowerPoint file, then tap Save to Cloud Database.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(records, key = { it.id }) { rec ->
                val sources = remember(rec.sourcesJson) { VikisAiRepository.deserializeSources(rec.sourcesJson) }
                var expanded by remember { mutableStateOf(false) }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ForestGreen.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = rec.recordType.replace('_', ' '),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(onClick = { onDelete(rec.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete saved record", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Text(rec.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (rec.promptOrFile.isNotBlank()) {
                            Text(rec.promptOrFile, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = rec.content,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = if (expanded) 120 else 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (expanded && sources.isNotEmpty()) {
                            HorizontalDivider()
                            sources.forEach { src ->
                                Text(
                                    text = "↗ ${src.title}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestGreen,
                                    modifier = Modifier
                                        .clickable { onOpenSourceInApp(src) }
                                        .padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
