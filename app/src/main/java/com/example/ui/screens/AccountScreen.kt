package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BlockedUserRecord
import com.example.data.BrandCatalog
import com.example.data.EnquiryCategory
import com.example.data.MediaBookmark
import com.example.data.MembershipStatus
import com.example.data.ServiceEnquiry
import com.example.data.UiState
import com.example.data.UserFollow
import com.example.data.UserProfile
import com.example.ui.components.BrandEmblem
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SocialMediaFollowCard
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.SportsLiveRed
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusLiveGreen
import com.example.ui.theme.WarmGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun AccountScreen(
    profileState: UiState<UserProfile?>,
    bookmarks: List<MediaBookmark>,
    follows: List<UserFollow>,
    enquiries: List<ServiceEnquiry>,
    unreadCount: Int,
    isActionLoading: Boolean,
    onStartTrial: () -> Unit,
    onLogPaymentEnquiry: () -> Unit,
    onSaveProfileSettings: (
        displayName: String,
        bio: String,
        homeRegion: String,
        prefTvAlerts: Boolean,
        prefNewsAlerts: Boolean,
        prefRadioAlerts: Boolean,
        prefMembershipAlerts: Boolean,
        prefSportsAlerts: Boolean
    ) -> Unit,
    onBuildBackupJson: () -> String,
    onRemoveBookmark: (String) -> Unit,
    onUnfollow: (UserFollow) -> Unit,
    onSignOut: () -> Unit,
    offlineSavedCount: Int = 0,
    onOpenOfflineLibrary: () -> Unit = {},
    onOpenPaystackCheckout: () -> Unit = {},
    wifiOnlySync: Boolean = true,
    onToggleWifiOnlySync: (Boolean) -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    blockedUsers: List<BlockedUserRecord> = emptyList(),
    onUnblockUser: (String) -> Unit = {},
    globalReaderTextScale: Float = 1.0f,
    onReaderTextScaleChange: (Float) -> Unit = {},
    readingHistoryCount: Int = 0,
    onClearReadingHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile = (profileState as? UiState.Success)?.data
    val status = MembershipStatus.fromRaw(profile?.membershipStatus)

    val avatarFile = remember(context) {
        File(File(context.filesDir, "uploads").apply { mkdirs() }, "profile_avatar.jpg")
    }
    var localAvatarBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var storageMessage by remember { mutableStateOf<String?>(null) }
    var backupMessage by remember { mutableStateOf<String?>(null) }
    var showPrivacySheet by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(avatarFile.absolutePath) {
        localAvatarBitmap = withContext(Dispatchers.IO) {
            if (avatarFile.exists()) runCatching { BitmapFactory.decodeFile(avatarFile.absolutePath) }.getOrNull()
            else null
        }
    }

    // Zero-permission Android Photo Picker for profile photo uploads
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            val raw = BitmapFactory.decodeStream(input) ?: return@runCatching null
                            val maxDim = 512
                            val ratio = minOf(maxDim.toFloat() / raw.width, maxDim.toFloat() / raw.height, 1f)
                            val scaled = Bitmap.createScaledBitmap(
                                raw,
                                (raw.width * ratio).toInt().coerceAtLeast(1),
                                (raw.height * ratio).toInt().coerceAtLeast(1),
                                true
                            )
                            FileOutputStream(avatarFile).use { out ->
                                scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
                            }
                            scaled
                        }
                    }.getOrNull()
                }
                if (saved != null) {
                    localAvatarBitmap = saved
                    storageMessage = "Saved locally in private app storage. Enable Firebase Storage (storage.rules) for cross-device cloud upload."
                } else {
                    storageMessage = "Could not process selected photo."
                }
            }
        }
    }

    // Portable JSON Backup via Storage Access Framework
    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val json = onBuildBackupJson()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                        true
                    }.getOrDefault(false)
                }
                backupMessage = if (ok) {
                    "Account backup exported successfully."
                } else {
                    "Unable to write backup file."
                }
            }
        }
    }

    var editName by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var editBio by remember(profile?.bio) { mutableStateOf(profile?.bio.orEmpty()) }
    var editRegion by remember(profile?.homeRegion) { mutableStateOf(profile?.homeRegion.orEmpty()) }
    var prefNews by remember(profile?.prefNewsAlerts) { mutableStateOf(profile?.prefNewsAlerts ?: true) }
    var prefSports by remember(profile?.prefSportsAlerts) { mutableStateOf(profile?.prefSportsAlerts ?: true) }
    var prefTv by remember(profile?.prefTvAlerts) { mutableStateOf(profile?.prefTvAlerts ?: true) }
    var prefRadio by remember(profile?.prefRadioAlerts) { mutableStateOf(profile?.prefRadioAlerts ?: true) }
    var prefMember by remember(profile?.prefMembershipAlerts) { mutableStateOf(profile?.prefMembershipAlerts ?: true) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Member Profile",
                title = "Account & Settings",
                subtitle = "Manage your profile, avatar, followed sports, backups, and membership."
            )
        }

        // Profile Summary + Local Avatar Picker
        item {
            when (profileState) {
                is UiState.Loading -> LoadingStateCard("Loading profile...")
                is UiState.Error -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = profileState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    val bmp = localAvatarBitmap
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Profile photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        BrandEmblem(size = 64.dp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile?.displayName ?: "Viki Member",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!profile?.email.isNullOrBlank()) {
                                        Text(
                                            text = profile?.email.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!profile?.homeRegion.isNullOrBlank()) {
                                        Text(
                                            text = profile?.homeRegion.orEmpty(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = status.label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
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
                                    .testTag("pick_profile_photo_button")
                            ) {
                                Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Upload Profile Photo (Photo Picker)")
                            }
                            storageMessage?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Member Activity Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MemberStatCard(bookmarks.size.toString(), "Saved", Modifier.weight(1f))
                MemberStatCard(follows.size.toString(), "Follows", Modifier.weight(1f))
                MemberStatCard(enquiries.size.toString(), "Enquiries", Modifier.weight(1f))
                MemberStatCard(unreadCount.toString(), "Alerts", Modifier.weight(1f))
            }
        }

        // Profile Settings Editor (synced to Firestore)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Profile & Alert Settings", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                    )
                    OutlinedTextField(
                        value = editRegion,
                        onValueChange = { editRegion = it },
                        label = { Text("City / Region (optional)") },
                        placeholder = { Text("e.g., Umuahia, Abia State") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text("Short Bio or Desk Interest (optional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AlertToggleRow("Newsroom & Editorial Alerts", prefNews) { prefNews = it }
                    AlertToggleRow("Sports & Followed Teams Alerts", prefSports) { prefSports = it }
                    AlertToggleRow("Viki’s TV Live Alerts", prefTv) { prefTv = it }
                    AlertToggleRow("Radio & Music Lounge Alerts", prefRadio) { prefRadio = it }
                    AlertToggleRow("Membership & Trial Reminders", prefMember) { prefMember = it }
                    AlertToggleRow("Wi-Fi Only Background News Sync", wifiOnlySync) { onToggleWifiOnlySync(it) }
                    Button(
                        onClick = {
                            onSaveProfileSettings(
                                editName,
                                editBio,
                                editRegion,
                                prefTv,
                                prefNews,
                                prefRadio,
                                prefMember,
                                prefSports
                            )
                        },
                        enabled = !isActionLoading && editName.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_profile_settings_button")
                    ) {
                        Text("Save Profile Settings")
                    }
                }
            }
        }

        // Reading Comfort & History Card (persisted DataStore font size + local reading history)
        item(key = "reading_comfort_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reading_comfort_card"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.FormatSize,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reading Comfort & History", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Article text size",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(globalReaderTextScale * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = globalReaderTextScale.coerceIn(0.85f, 1.55f),
                        onValueChange = onReaderTextScaleChange,
                        valueRange = 0.85f..1.55f,
                        steps = 6,
                        colors = SliderDefaults.colors(
                            thumbColor = WarmGold,
                            activeTrackColor = ForestGreen
                        ),
                        modifier = Modifier.testTag("account_reader_text_scale_slider")
                    )
                    Text(
                        text = "Preview: Trusted journalism from Abia State & Nigeria.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = MaterialTheme.typography.bodyMedium.fontSize * globalReaderTextScale
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedButton(
                        onClick = onClearReadingHistory,
                        enabled = readingHistoryCount > 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("account_clear_history_button")
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (readingHistoryCount > 0) "Clear Reading History ($readingHistoryCount)"
                            else "Reading History Empty"
                        )
                    }
                }
            }
        }

        // Blocked Users Management (Play Store UGC Safety)
        item(key = "blocked_users_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("blocked_users_card"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Blocked Users (${blockedUsers.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    if (blockedUsers.isEmpty()) {
                        Text(
                            text = "You haven’t blocked anyone. Block controls appear on comments, radio shoutouts, and editorial queue items.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        blockedUsers.forEach { record ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = record.displayName.ifBlank { "Member" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { onUnblockUser(record.blockedUserId) },
                                    modifier = Modifier.testTag("unblock_user_${record.blockedUserId}")
                                ) {
                                    Text("Unblock")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Security, Recovery & Portable JSON Backup
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Backups & Account Recovery", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Export a JSON backup of your profile, saved stories, followed teams, and enquiries directly to your device or cloud drive.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            backupLauncher.launch("vikis-media-backup.json")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("export_backup_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export My Data Backup (JSON)")
                    }
                    backupMessage?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = StatusLiveGreen)
                    }
                    OutlinedButton(
                        onClick = { openExternalUrl(context, "https://accounts.google.com/signin/recovery") },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.LockReset, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Google Account / Password Recovery")
                    }
                }
            }
        }

        // Membership & Honest Payment Verification Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = ForestGreen)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(ForestGreenDeep, ForestGreen, ForestGreenSoft)))
                        .padding(18.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = WarmGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "VIKI’S PREMIUM MEMBERSHIP",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmGold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "1-Month Free Trial • Then ₦2,000 / month",
                            style = MaterialTheme.typography.headlineSmall,
                            color = IvoryBright
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Current state: ${status.label}",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = Ivory.copy(alpha = 0.8f),
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Payment is never claimed as confirmed inside this app until an actual payment provider webhook (e.g., Paystack or Flutterwave) verifies the transaction.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Ivory.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        if (status == MembershipStatus.FREE && profile?.trialStartedAt == null) {
                            Button(
                                onClick = onStartTrial,
                                enabled = !isActionLoading,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmGold,
                                    contentColor = ForestGreenDeep
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("account_start_trial_button")
                            ) {
                                Text("Start 1-Month Free Trial")
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Button(
                            onClick = onOpenPaystackCheckout,
                            enabled = !isActionLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold,
                                contentColor = ForestGreenDeep
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("account_open_paystack_button")
                        ) {
                            Icon(Icons.Filled.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Paystack Checkout (₦2,000 / mo)")
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                onLogPaymentEnquiry()
                                val emailNote = profile?.email?.let { " ($it)" }.orEmpty()
                                val msg = "Hello Viki's Media House, I want to subscribe to Premium Membership at ₦2,000/month after the 1-month free trial. Account: ${profile?.displayName ?: "Member"}$emailNote. Please share verified payment instructions."
                                openExternalUrl(context, BrandCatalog.buildWhatsAppUrl(msg))
                            },
                            enabled = !isActionLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IvoryBright,
                                contentColor = ForestGreenDeep
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("account_subscribe_whatsapp_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Subscribe — WhatsApp Enquiry")
                        }
                    }
                }
            }
        }

        // Followed Sports Teams & Leagues
        if (follows.isNotEmpty()) {
            item {
                Text(
                    text = "Followed Teams & Leagues (${follows.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(follows, key = { "acct_flw_${it.id}" }) { f ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${f.sport} • ${f.targetType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                            Text(f.name, style = MaterialTheme.typography.titleSmall)
                            if (f.subtitle.isNotBlank()) {
                                Text(f.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { onUnfollow(f) }) {
                            Icon(Icons.Filled.Favorite, contentDescription = "Unfollow", tint = SportsLiveRed)
                        }
                    }
                }
            }
        }

        // Offline Saved Library Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_offline_library_card"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.35f))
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
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = WarmGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Offline Saved Library ($offlineSavedCount)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Read cached news & watch downloaded trailers without internet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = onOpenOfflineLibrary) {
                        Text("Open")
                    }
                }
            }
        }

        // Saved Bookmarks
        item {
            Text(
                text = "Saved Items (${bookmarks.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (bookmarks.isEmpty()) {
            item {
                Text(
                    text = "No saved stories, channels, or products yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(bookmarks, key = { it.id }) { bm ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bm.mediaType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                            Text(bm.title, style = MaterialTheme.typography.titleSmall)
                            Text(bm.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onRemoveBookmark(bm.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove saved item", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Recent Payment & Service Enquiries
        if (enquiries.isNotEmpty()) {
            item {
                Text(
                    text = "Enquiry History (${enquiries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(enquiries.take(5), key = { it.id }) { enq ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${EnquiryCategory.fromRaw(enq.category).label.uppercase()} • UNVERIFIED / PENDING",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(enq.title, style = MaterialTheme.typography.titleSmall)
                        Text(enq.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Setup & Integration Status
        item {
            EditorialSectionHeader(
                eyebrow = "Transparency",
                title = "Setup & Integration Status",
                subtitle = "Active features vs. optional provider keys or console setup."
            )
        }
        items(BrandCatalog.setupChecklist, key = { it.title }) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = if (item.isConfigured) Icons.Filled.CheckCircle else Icons.Filled.HourglassTop,
                        contentDescription = null,
                        tint = if (item.isConfigured) StatusLiveGreen else StatusAmber,
                        modifier = Modifier.padding(top = 2.dp).size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Text(
                                text = item.statusLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.isConfigured) StatusLiveGreen else StatusAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Official Social Media Channels
        item {
            SocialMediaFollowCard(
                title = "Connect With Viki’s Media House"
            )
        }

        // Privacy Policy & Legal
        item {
            OutlinedButton(
                onClick = { showPrivacySheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("privacy_policy_button")
            ) {
                Icon(Icons.Filled.PrivacyTip, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Privacy Policy & Terms")
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }
        }

        // Delete Account & Data (Play Store Compliance)
        item {
            Button(
                onClick = { showDeleteConfirmDialog = true },
                enabled = !isActionLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("delete_account_button")
            ) {
                Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete Account & Data")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showPrivacySheet) {
        PrivacyPolicySheet(onDismiss = { showPrivacySheet = false })
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Delete Account & Data?") },
            text = {
                Text(
                    "This permanently removes your profile, saved bookmarks, followed teams, notifications, enquiries, saved AI briefings, article reactions, news tips, and offline copies. This action cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AlertToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun MemberStatCard(
    count: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
