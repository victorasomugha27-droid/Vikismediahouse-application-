package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NotificationCategory
import com.example.data.UiState
import com.example.data.UserNotification
import com.example.data.UserProfile
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<UserNotification>>,
    profile: UserProfile?,
    isActionLoading: Boolean,
    onLoadLatestDigest: () -> Unit,
    onToggleRead: (String, Boolean) -> Unit,
    onDeleteNotification: (String) -> Unit,
    onUpdatePreferences: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Alerts & Preferences",
                title = "Notifications",
                subtitle = "In-app inbox synced to your account. Remote push alerts require FCM setup."
            )
        }

        // Load Latest Editorial Digest Action
        item {
            androidx.compose.material3.OutlinedButton(
                onClick = onLoadLatestDigest,
                enabled = !isActionLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("load_digest_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.DoneAll,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Load Latest Editorial Updates")
            }
        }

        // Persisted Alert Preferences Card
        if (profile != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Alert Preferences",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        PreferenceSwitchRow(
                            label = "Viki’s TV Live Alerts",
                            checked = profile.prefTvAlerts,
                            onCheckedChange = {
                                onUpdatePreferences(it, profile.prefNewsAlerts, profile.prefRadioAlerts, profile.prefMembershipAlerts)
                            }
                        )
                        PreferenceSwitchRow(
                            label = "Abia State Newsroom",
                            checked = profile.prefNewsAlerts,
                            onCheckedChange = {
                                onUpdatePreferences(profile.prefTvAlerts, it, profile.prefRadioAlerts, profile.prefMembershipAlerts)
                            }
                        )
                        PreferenceSwitchRow(
                            label = "Radio & Music Lounge",
                            checked = profile.prefRadioAlerts,
                            onCheckedChange = {
                                onUpdatePreferences(profile.prefTvAlerts, profile.prefNewsAlerts, it, profile.prefMembershipAlerts)
                            }
                        )
                        PreferenceSwitchRow(
                            label = "Membership & Trial Updates",
                            checked = profile.prefMembershipAlerts,
                            onCheckedChange = {
                                onUpdatePreferences(profile.prefTvAlerts, profile.prefNewsAlerts, profile.prefRadioAlerts, it)
                            }
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Inbox",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        when (notificationsState) {
            is UiState.Loading -> {
                item { LoadingStateCard("Loading notifications...") }
            }
            is UiState.Error -> {
                item {
                    ErrorStateCard(
                        title = "Unable to sync inbox",
                        message = notificationsState.message
                    )
                }
            }
            is UiState.Success -> {
                val items = notificationsState.data
                if (items.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "You’re all caught up",
                            message = "Updates about your free trial, enquiries, and newsroom announcements will appear here.",
                            icon = Icons.Outlined.NotificationsOff
                        )
                    }
                } else {
                    items(items, key = { it.id }) { notif ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notification_card_${notif.id}"),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (notif.read) {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                }
                            ),
                            border = BorderStroke(
                                width = if (notif.read) 1.dp else 1.5.dp,
                                color = if (notif.read) MaterialTheme.colorScheme.outlineVariant else WarmGold
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (notif.read) MaterialTheme.colorScheme.surfaceVariant else ForestGreen
                                    ) {
                                        Text(
                                            text = NotificationCategory.fromRaw(notif.category).label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (notif.read) MaterialTheme.colorScheme.onSurfaceVariant else WarmGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (!notif.read) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "UNREAD",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    IconButton(
                                        onClick = { onToggleRead(notif.id, notif.read) },
                                        modifier = Modifier.testTag("toggle_read_${notif.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (notif.read) Icons.Filled.MarkEmailUnread else Icons.Filled.MarkEmailRead,
                                            contentDescription = if (notif.read) "Mark unread" else "Mark read",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteNotification(notif.id) },
                                        modifier = Modifier.testTag("delete_notif_${notif.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete notification",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = notif.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = notif.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DoneAll,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Synced privately with your account",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = WarmGold,
                checkedTrackColor = ForestGreen
            )
        )
    }
}
