package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BrandCatalog
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.SocialMediaFollowCard
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.WarmGold

const val VIKIS_WEB_APP_URL = "https://vikis-media-house-2cf.pages.dev"

private data class MoreMenuItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String? = null,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun MoreHubScreen(
    unreadCount: Int,
    onNavigateSporty: () -> Unit,
    onNavigateMovies: () -> Unit,
    onNavigateMarketplace: () -> Unit,
    onNavigateServices: () -> Unit,
    onNavigateJobs: () -> Unit,
    onNavigateRadioAds: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateAccount: () -> Unit,
    onNavigateRadio: () -> Unit,
    modifier: Modifier = Modifier,
    themeModeLabel: String = "System",
    onToggleTheme: (() -> Unit)? = null,
    onNavigateDiscover: (() -> Unit)? = null,
    onNavigateDownloader: (() -> Unit)? = null,
    onNavigateAudio: (() -> Unit)? = null,
    onNavigateAiDesk: (() -> Unit)? = null,
    onNavigateSearch: (() -> Unit)? = null,
    offlineSavedCount: Int = 0,
    onNavigateOfflineLibrary: (() -> Unit)? = null,
    dataSaverEnabled: Boolean = false,
    onToggleDataSaver: (() -> Unit)? = null,
    onNavigateCommunity: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var showIosGuide by remember { mutableStateOf(false) }
    var showPrivacySheet by remember { mutableStateOf(false) }
    val items = buildList {
        if (onToggleTheme != null) {
            add(
                MoreMenuItem(
                    id = "theme_toggle",
                    title = "Appearance: $themeModeLabel",
                    subtitle = "Tap to toggle between Light Mode and Dark Mode",
                    icon = Icons.Filled.DarkMode,
                    onClick = onToggleTheme
                )
            )
        }
        if (onToggleDataSaver != null) {
            add(
                MoreMenuItem(
                    id = "data_saver_toggle",
                    title = "Data Saver: ${if (dataSaverEnabled) "On" else "Off"}",
                    subtitle = "Always ask before loading heavy photos or videos",
                    badge = if (dataSaverEnabled) "ON" else null,
                    icon = Icons.Filled.DataSaverOn,
                    onClick = onToggleDataSaver
                )
            )
        }
        if (onNavigateOfflineLibrary != null) {
            add(
                MoreMenuItem(
                    id = "offline_library",
                    title = "Offline Saved News & Movies",
                    subtitle = "Read saved articles & watch downloaded trailers without internet",
                    badge = if (offlineSavedCount > 0) "$offlineSavedCount" else null,
                    icon = Icons.Filled.CloudDone,
                    onClick = onNavigateOfflineLibrary
                )
            )
        }
        if (onNavigateCommunity != null) {
            add(
                MoreMenuItem(
                    id = "community",
                    title = "Community Polls & News Tips",
                    subtitle = "Vote in reader polls or send a local news tip with photo",
                    icon = Icons.Filled.HowToVote,
                    onClick = onNavigateCommunity
                )
            )
        }
        if (onNavigateSearch != null) {
            add(
                MoreMenuItem(
                    id = "global_search",
                    title = "Global Search & Filters",
                    subtitle = "Search and filter news stories, movies & music lounge tracks",
                    icon = Icons.Filled.Search,
                    onClick = onNavigateSearch
                )
            )
        }
        if (onNavigateAiDesk != null) {
            add(
                MoreMenuItem(
                    id = "ai_desk",
                    title = "AI Research & Doc Analyzer",
                    subtitle = "Live Google Search grounding, PDF/Word/Excel/Slides analyzer & cloud sync",
                    icon = Icons.Filled.AutoAwesome,
                    onClick = onNavigateAiDesk
                )
            )
        }
        if (onNavigateAudio != null) {
            add(
                MoreMenuItem(
                    id = "audio_music",
                    title = "Music Lounge & Free Audio",
                    subtitle = "In-app audio player with Spotify fallback & latest releases",
                    icon = Icons.Filled.LibraryMusic,
                    onClick = onNavigateAudio
                )
            )
        }
        if (onNavigateDiscover != null) {
            add(
                MoreMenuItem(
                    id = "discover",
                    title = "Discover & Watch Hub",
                    subtitle = "In-app live games, trailers, films & open downloads",
                    icon = Icons.Filled.Explore,
                    onClick = onNavigateDiscover
                )
            )
        }
        if (onNavigateDownloader != null) {
            add(
                MoreMenuItem(
                    id = "downloader",
                    title = "Media Downloader & Library",
                    subtitle = "Paste links, choose quality & manage offline downloads",
                    icon = Icons.Filled.Download,
                    onClick = onNavigateDownloader
                )
            )
        }
        add(
            MoreMenuItem(
                id = "marketplace",
                title = "Marketplace",
                subtitle = "Shop goods from UgoJuli Shoe Hub & Janey Royal Collections",
                icon = Icons.Filled.Storefront,
                onClick = onNavigateMarketplace
            )
        )
        add(MoreMenuItem(
            id = "services",
            title = "Service Place",
            subtitle = "${BrandCatalog.marketplaceOfferings.size} filming, PR, jingles, digital & local business services",
            icon = Icons.Filled.Campaign,
            onClick = onNavigateServices
        ))
        add(MoreMenuItem(
            id = "jobs",
            title = "Job Offers",
            subtitle = "Media, broadcast, newsroom, tech, sales & creative roles",
            icon = Icons.Filled.Work,
            onClick = onNavigateJobs
        ))
        add(MoreMenuItem(
            id = "radio_ads",
            title = "Radio Advert (Don FM 103.7 & Ikoro 93.3 FM)",
            subtitle = "Book jingles, live mentions, Igbo notices & combo packages",
            icon = Icons.Filled.Podcasts,
            onClick = onNavigateRadioAds
        ))
        add(MoreMenuItem(
            id = "sporty_tv",
            title = "Sports Hub",
            subtitle = "Live Football & NBA scores, fixtures, tables & highlights",
            icon = Icons.Filled.SportsSoccer,
            onClick = onNavigateSporty
        ))
        add(MoreMenuItem(
            id = "movies",
            title = "Movies & News Videos",
            subtitle = "${BrandCatalog.moviesAndVideos.size} news briefings, documentaries & short films",
            icon = Icons.Filled.Movie,
            onClick = onNavigateMovies
        ))
        add(MoreMenuItem(
            id = "radio",
            title = "Radio Stations",
            subtitle = "Live talk, trade updates & cultural shows",
            icon = Icons.Filled.Podcasts,
            onClick = onNavigateRadio
        ))
        add(MoreMenuItem(
            id = "notifications",
            title = "Notifications & Preferences",
            subtitle = "In-app alerts inbox and category toggles",
            badge = if (unreadCount > 0) "$unreadCount" else null,
            icon = Icons.Filled.Notifications,
            onClick = onNavigateNotifications
        ))
        add(MoreMenuItem(
            id = "account",
            title = "Account & Membership",
            subtitle = "1-month trial, ₦2,000/mo plan, saved items & status",
            icon = Icons.Filled.AccountCircle,
            onClick = onNavigateAccount
        ))
        add(MoreMenuItem(
            id = "ios_web_access",
            title = "iOS / iPhone & Web Access",
            subtitle = "Add Viki’s Media House to iPhone/iPad Home Screen via Safari",
            icon = Icons.Filled.PhoneIphone,
            onClick = { showIosGuide = true }
        ))
        add(MoreMenuItem(
            id = "privacy_policy",
            title = "Privacy Policy & Terms",
            subtitle = "Permissions, data handling, AI notices & account deletion",
            icon = Icons.Filled.PrivacyTip,
            onClick = { showPrivacySheet = true }
        ))
        add(
            MoreMenuItem(
                id = "whatsapp",
                title = "WhatsApp Support Desk",
                subtitle = "Direct subscription & payment enquiries (+234 901 713 4610)",
                icon = Icons.Filled.Chat,
                onClick = {
                    openExternalUrl(
                        context,
                        BrandCatalog.buildWhatsAppUrl("Hello Viki's Media House, I have an enquiry.")
                    )
                }
            )
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = BrandCatalog.BRAND_NAME,
                title = "More Desks & Settings",
                subtitle = BrandCatalog.SLOGAN
            )
        }
        items(items, key = { it.id }) { entry ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = entry.onClick)
                    .testTag("more_item_${entry.id}"),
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
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = ForestGreen
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = entry.icon,
                                contentDescription = null,
                                tint = WarmGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = entry.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (entry.badge != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = WarmGold,
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(
                                text = entry.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            SocialMediaFollowCard(
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }

    if (showIosGuide) {
        IosWebAccessSheet(onDismiss = { showIosGuide = false })
    }
    if (showPrivacySheet) {
        PrivacyPolicySheet(onDismiss = { showPrivacySheet = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IosWebAccessSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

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
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ForestGreen,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.PhoneIphone, contentDescription = null, tint = WarmGold, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "iOS / iPhone & iPad Access",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Install Viki’s Media House on Apple devices",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Important: Android .apk files cannot install on iPhone or iPad. A native App Store / TestFlight .ipa build requires a Mac with Xcode. iOS users can install the live web app right from Safari in seconds:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ForestGreen.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("HOW TO INSTALL ON IPHONE / IPAD", style = MaterialTheme.typography.labelSmall, color = ForestGreen, fontWeight = FontWeight.Bold)
                    Text("1. Open Safari on your iPhone or iPad and visit:\n   $VIKIS_WEB_APP_URL", style = MaterialTheme.typography.bodyMedium)
                    Text("2. Tap the Share button (square with upward arrow) at the bottom of Safari.", style = MaterialTheme.typography.bodyMedium)
                    Text("3. Scroll down and tap \"Add to Home Screen\".", style = MaterialTheme.typography.bodyMedium)
                    Text("4. Tap \"Add\" — Viki’s Media House now launches from your iPhone Home Screen.", style = MaterialTheme.typography.bodyMedium)
                }
            }

            HorizontalDivider()

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(VIKIS_WEB_APP_URL))
                        copied = true
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (copied) "Copied!" else "Copy Link", maxLines = 1)
                }
                Button(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Viki’s Media House (iPhone & Web App)")
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Open Viki’s Media House on iPhone/iPad in Safari and tap Share → Add to Home Screen: $VIKIS_WEB_APP_URL"
                            )
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(send, "Share iOS Web App Link"))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = IvoryBright),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Link", maxLines = 1)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
