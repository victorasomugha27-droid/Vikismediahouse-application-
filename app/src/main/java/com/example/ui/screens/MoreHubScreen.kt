package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BrandCatalog
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold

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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val items = listOf(
        MoreMenuItem(
            id = "marketplace",
            title = "Marketplace",
            subtitle = "Shop goods from UgoJuli Shoe Hub & Janey Royal Collections",
            icon = Icons.Filled.Storefront,
            onClick = onNavigateMarketplace
        ),
        MoreMenuItem(
            id = "services",
            title = "Service Place",
            subtitle = "${BrandCatalog.marketplaceOfferings.size} filming, PR, jingles, digital & local business services",
            icon = Icons.Filled.Campaign,
            onClick = onNavigateServices
        ),
        MoreMenuItem(
            id = "jobs",
            title = "Job Offers",
            subtitle = "Media, broadcast, newsroom, tech, sales & creative roles",
            icon = Icons.Filled.Work,
            onClick = onNavigateJobs
        ),
        MoreMenuItem(
            id = "radio_ads",
            title = "Radio Advert (Don FM 103.7 & Ikoro 93.3 FM)",
            subtitle = "Book jingles, live mentions, Igbo notices & combo packages",
            icon = Icons.Filled.Podcasts,
            onClick = onNavigateRadioAds
        ),
        MoreMenuItem(
            id = "sporty_tv",
            title = "Sports Hub",
            subtitle = "Live Football & NBA scores, fixtures, tables & highlights",
            icon = Icons.Filled.SportsSoccer,
            onClick = onNavigateSporty
        ),
        MoreMenuItem(
            id = "movies",
            title = "Movies & News Videos",
            subtitle = "${BrandCatalog.moviesAndVideos.size} news briefings, documentaries & short films",
            icon = Icons.Filled.Movie,
            onClick = onNavigateMovies
        ),
        MoreMenuItem(
            id = "radio",
            title = "Radio Stations",
            subtitle = "Live talk, trade updates & cultural shows",
            icon = Icons.Filled.Podcasts,
            onClick = onNavigateRadio
        ),
        MoreMenuItem(
            id = "notifications",
            title = "Notifications & Preferences",
            subtitle = "In-app alerts inbox and category toggles",
            badge = if (unreadCount > 0) "$unreadCount" else null,
            icon = Icons.Filled.Notifications,
            onClick = onNavigateNotifications
        ),
        MoreMenuItem(
            id = "account",
            title = "Account & Membership",
            subtitle = "1-month trial, ₦2,000/mo plan, saved items & status",
            icon = Icons.Filled.AccountCircle,
            onClick = onNavigateAccount
        ),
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
    }
}
