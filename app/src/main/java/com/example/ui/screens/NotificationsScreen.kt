package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.NotificationCategory
import com.example.data.UiState
import com.example.data.UserNotification
import com.example.data.UserProfile
import com.example.notifications.FcmManager
import com.example.notifications.VikisNotificationHelper
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.WarmGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<UserNotification>>,
    profile: UserProfile?,
    isActionLoading: Boolean,
    onLoadLatestDigest: () -> Unit,
    onToggleRead: (String, Boolean) -> Unit,
    onDeleteNotification: (String) -> Unit,
    onUpdatePreferences: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    fcmToken: String? = null,
    fcmSyncedTopics: List<String> = emptyList(),
    isSyncingFcm: Boolean = false,
    fcmStatusNote: String? = null,
    onRefreshFcmToken: () -> Unit = {},
    quietHoursEnabled: Boolean = false,
    quietStartHour: Int = 22,
    quietEndHour: Int = 7,
    onUpdateQuietHours: (enabled: Boolean, startHour: Int, endHour: Int) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var hasPermission by remember {
        mutableStateOf(VikisNotificationHelper.hasNotificationPermission(context))
    }
    var copiedToken by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted || VikisNotificationHelper.hasNotificationPermission(context)
        if (hasPermission) {
            VikisNotificationHelper.createNotificationChannels(context)
            onRefreshFcmToken()
        }
    }

    LaunchedEffect(Unit) {
        hasPermission = VikisNotificationHelper.hasNotificationPermission(context)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Firebase Cloud Messaging",
                title = "Notifications & Reminders",
                subtitle = "Real-time breaking news alerts, live broadcast reminders, and your synced inbox."
            )
        }

        // Push Notification Permission & Live FCM Status Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = if (hasPermission) ForestGreen else MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (hasPermission) WarmGold.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (hasPermission) WarmGold else ForestGreen.copy(alpha = 0.12f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (hasPermission) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsOff,
                                    contentDescription = null,
                                    tint = if (hasPermission) ForestGreenDeep else ForestGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasPermission) "Push Alerts Active" else "Enable Push Alerts",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (hasPermission) IvoryBright else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (hasPermission) {
                                    "Connected to Firebase Cloud Messaging for breaking news & live broadcasts."
                                } else {
                                    "Allow Android notifications to receive breaking news and live broadcast reminders."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasPermission) IvoryBright.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!hasPermission) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        hasPermission = true
                                        onRefreshFcmToken()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ForestGreen,
                                    contentColor = IvoryBright
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("enable_push_notifications_button")
                            ) {
                                Text("Allow Notifications")
                            }
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    }
                                    runCatching { context.startActivity(intent) }
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Settings")
                            }
                        }
                    } else if (fcmSyncedTopics.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            fcmSyncedTopics.forEach { topic ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = WarmGold.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "#$topic",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmGold,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Load Latest Editorial Digest Action
        item {
            OutlinedButton(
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

        // Persisted Alert Preferences + FCM Topic Switches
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
                            text = "Push Topic Subscriptions",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Each toggle updates both your account and your Firebase Cloud Messaging topic.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        PreferenceSwitchRow(
                            label = "Breaking News Alerts",
                            subtitle = "Topic: ${FcmManager.TOPIC_BREAKING_NEWS}",
                            checked = profile.prefNewsAlerts,
                            onCheckedChange = {
                                onUpdatePreferences(profile.prefTvAlerts, it, profile.prefRadioAlerts, profile.prefMembershipAlerts, profile.prefSportsAlerts)
                            }
                        )
                        PreferenceSwitchRow(
                            label = "Live Broadcast Reminders (Viki’s TV)",
                            subtitle = "Topic: ${FcmManager.TOPIC_LIVE_BROADCASTS}",
                            checked = profile.prefTvAlerts,
                            onCheckedChange = {
                                onUpdatePreferences(it, profile.prefNewsAlerts, profile.prefRadioAlerts, profile.prefMembershipAlerts, profile.prefSportsAlerts)
                            }
                        )
                        PreferenceSwitchRow(
                            label = "Sports & Match Alerts (NPFL / NBA)",
                            subtitle = "Topic: ${FcmManager.TOPIC_SPORTS_ALERTS}",
                            checked = profile.prefSportsAlerts,
                            onCheckedChange = {
                                onUpdatePreferences(profile.prefTvAlerts, profile.prefNewsAlerts, profile.prefRadioAlerts, profile.prefMembershipAlerts, it)
                            }
                        )
                        PreferenceSwitchRow(
                            label = "Radio & Music Lounge",
                            subtitle = "Topic: ${FcmManager.TOPIC_RADIO_MUSIC}",
                            checked = profile.prefRadioAlerts,
                            onCheckedChange = {
                                onUpdatePreferences(profile.prefTvAlerts, profile.prefNewsAlerts, it, profile.prefMembershipAlerts, profile.prefSportsAlerts)
                            }
                        )
                        PreferenceSwitchRow(
                            label = "Membership & Trial Updates",
                            subtitle = "Topic: ${FcmManager.TOPIC_MEMBERSHIP}",
                            checked = profile.prefMembershipAlerts,
                            onCheckedChange = {
                                onUpdatePreferences(profile.prefTvAlerts, profile.prefNewsAlerts, profile.prefRadioAlerts, it, profile.prefSportsAlerts)
                            }
                        )
                    }
                }
            }
        }

        // Quiet Hours Card (silences match kickoff & radio show reminders overnight)
        item(key = "quiet_hours_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiet_hours_card"),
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bedtime,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Quiet Hours",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Pause kickoff & radio alerts while you rest.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = quietHoursEnabled,
                            onCheckedChange = { onUpdateQuietHours(it, quietStartHour, quietEndHour) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = WarmGold,
                                checkedTrackColor = ForestGreen
                            ),
                            modifier = Modifier.testTag("quiet_hours_switch")
                        )
                    }
                    if (quietHoursEnabled) {
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            QuietHourStepper(
                                label = "Starts",
                                hour24 = quietStartHour,
                                onDecrement = {
                                    onUpdateQuietHours(true, (quietStartHour + 23) % 24, quietEndHour)
                                },
                                onIncrement = {
                                    onUpdateQuietHours(true, (quietStartHour + 1) % 24, quietEndHour)
                                },
                                tagPrefix = "quiet_start",
                                modifier = Modifier.weight(1f)
                            )
                            QuietHourStepper(
                                label = "Ends",
                                hour24 = quietEndHour,
                                onDecrement = {
                                    onUpdateQuietHours(true, quietStartHour, (quietEndHour + 23) % 24)
                                },
                                onIncrement = {
                                    onUpdateQuietHours(true, quietStartHour, (quietEndHour + 1) % 24)
                                },
                                tagPrefix = "quiet_end",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = "Reminders scheduled between ${com.example.utils.ModerationHelper.formatHourLabel(quietStartHour)} and ${com.example.utils.ModerationHelper.formatHourLabel(quietEndHour)} will stay silent.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Device Token Registration Card (for targeted FCM testing / Firebase Console)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Device Push Registration",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isSyncingFcm) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = ForestGreen
                            )
                        }
                    }
                    Text(
                        text = if (!fcmToken.isNullOrBlank()) {
                            "Token: ${fcmToken.take(18)}…${fcmToken.takeLast(10)}"
                        } else {
                            "Waiting for FCM registration token..."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!fcmStatusNote.isNullOrBlank()) {
                        Text(
                            text = fcmStatusNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    HorizontalDivider()
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                fcmToken?.let {
                                    clipboard.setText(AnnotatedString(it))
                                    copiedToken = true
                                }
                            },
                            enabled = !fcmToken.isNullOrBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_fcm_token_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (copiedToken) "Copied!" else "Copy Token")
                        }
                        OutlinedButton(
                            onClick = {
                                copiedToken = false
                                onRefreshFcmToken()
                            },
                            enabled = !isSyncingFcm,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("refresh_fcm_token_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync Token")
                        }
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
                            message = "Breaking news pushes, live broadcast reminders, and account updates will appear here.",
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
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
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

@Composable
private fun QuietHourStepper(
    label: String,
    hour24: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.testTag("${tagPrefix}_dec")
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease $label hour", modifier = Modifier.size(18.dp))
                }
                Text(
                    text = com.example.utils.ModerationHelper.formatHourLabel(hour24),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.testTag("${tagPrefix}_inc")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase $label hour", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
