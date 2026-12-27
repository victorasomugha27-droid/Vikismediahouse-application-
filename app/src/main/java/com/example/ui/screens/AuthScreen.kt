package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.google.firebase.FirebaseApp
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.data.BrandCatalog
import com.example.ui.components.BrandEmblem
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.Ivory
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.WarmGold

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val firebaseAvailable = remember(context) {
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
    }

    var authMode by remember { mutableIntStateOf(0) } // 0=Sign In, 1=Register, 2=Recover
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(firebaseAvailable) {
        if (!firebaseAvailable) {
            errorMessage = "Account sign-in is unavailable because Firebase is not configured in this APK."
            return@LaunchedEffect
        }
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { /* Wait for interactive Google Sign-In */ },
            scope = scope
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ForestGreenDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_studio),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ForestGreenDeep.copy(alpha = 0.35f),
                            0.28f to ForestGreenDeep.copy(alpha = 0.88f),
                            0.55f to ForestGreenDeep,
                            1.0f to ForestGreen
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            BrandEmblem(size = 82.dp)
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "NEWS & SPORTS PLATFORM",
                style = MaterialTheme.typography.labelMedium,
                color = WarmGold,
                letterSpacing = MaterialTheme.typography.labelMedium.letterSpacing
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = BrandCatalog.BRAND_NAME,
                style = MaterialTheme.typography.displayLarge,
                color = IvoryBright,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = BrandCatalog.SLOGAN,
                style = MaterialTheme.typography.headlineSmall,
                color = WarmGold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "News, Football & NBA scores, TV, Music, Radio, Marketplace, Services, Jobs & FM Radio Adverts in one app.",
                style = MaterialTheme.typography.bodyLarge,
                color = Ivory.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuthHighlightPill(Icons.Filled.Newspaper, "Live News", Modifier.weight(1f))
                AuthHighlightPill(Icons.Filled.SportsSoccer, "Live Sports", Modifier.weight(1f))
                AuthHighlightPill(Icons.Filled.SportsBasketball, "Market & Jobs", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(22.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = ForestGreen.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Sign In / Register / Recover Mode Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        listOf("Sign In", "Register", "Recover").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = authMode == idx,
                                onClick = {
                                    authMode = idx
                                    errorMessage = null
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ForestGreenDeep.copy(alpha = 0.6f),
                                    labelColor = Ivory.copy(alpha = 0.85f),
                                    selectedContainerColor = WarmGold,
                                    selectedLabelColor = ForestGreenDeep
                                ),
                                modifier = Modifier.testTag("auth_mode_$idx")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (authMode == 2) {
                        Icon(
                            imageVector = Icons.Filled.LockReset,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Account & Password Recovery",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryBright,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "This app authenticates via Google Sign-In so no separate password is stored here. Use Google Account Recovery to reset your password or recover access. Standalone email/password accounts can be enabled anytime in the Firebase Console.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Ivory.copy(alpha = 0.84f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { openExternalUrl(context, "https://accounts.google.com/signin/recovery") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold,
                                contentColor = ForestGreenDeep
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("open_google_recovery_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Google Account Recovery")
                        }
                    } else {
                        Text(
                            text = if (authMode == 1) {
                                "Create your free account instantly"
                            } else {
                                "1-Month Free Trial • Then ₦2,000 / month"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmGold,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (authMode == 1) {
                                "Tap Continue with Google below to register your Viki’s Media House profile, sync bookmarks, and follow football & NBA teams securely."
                            } else {
                                "Sign in securely with Google to sync your profile, followed teams, saved stories, enquiries, and backup settings across devices."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Ivory.copy(alpha = 0.84f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (errorMessage != null) {
                            Surface(
                                color = Color(0xFF5A1E1E),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFFAD2CE),
                                    modifier = Modifier.padding(12.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Button(
                            onClick = {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    }
                                )
                            },
                            enabled = !isLoading && firebaseAvailable,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold,
                                contentColor = ForestGreenDeep
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = ForestGreenDeep
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (authMode == 1) "Register with Google" else "Sign in with Google",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val url = BrandCatalog.buildWhatsAppUrl(
                                "Hello Viki's Media House, I have an enquiry about membership or account support."
                            )
                            openExternalUrl(context, url)
                        },
                        border = BorderStroke(1.dp, Ivory.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = IvoryBright),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("auth_whatsapp_button")
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WhatsApp Support • +234 901 713 4610")
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Standalone mobile app — separate from vikis-media-house-2cf.pages.dev",
                style = MaterialTheme.typography.labelSmall,
                color = Ivory.copy(alpha = 0.55f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AuthHighlightPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ForestGreen.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = IvoryBright,
                maxLines = 1
            )
        }
    }
}
