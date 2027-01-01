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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold
import java.net.URLEncoder

/**
 * Paystack-ready checkout sheet for Viki’s Media House ₦2,000/month Premium Membership.
 * Strictly reads BuildConfig.PAYSTACK_PUBLIC_KEY (injected via AI Studio Secrets) and never
 * fabricates payment confirmation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaystackCheckoutSheet(
    defaultEmail: String,
    isSignedIn: Boolean,
    isTrialActive: Boolean,
    onStartFreeTrial: () -> Unit,
    onLogEnquiry: (note: String, phone: String?) -> Unit,
    onRequireSignIn: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var email by remember(defaultEmail) { mutableStateOf(defaultEmail) }
    var phone by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf("Card") }

    val paystackKey = BuildConfig.PAYSTACK_PUBLIC_KEY.trim()
    val isPaystackConfigured = paystackKey.startsWith("pk_") && paystackKey != "MY_PAYSTACK_PUBLIC_KEY"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = WarmGold,
                    modifier = Modifier.size(30.dp)
                )
                Column {
                    Text(
                        text = "Paystack Checkout",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Viki’s Premium Membership • ₦2,000 / month",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "₦2,000 / month",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = WarmGold
                    )
                    listOf(
                        "Priority Abia & Nigeria breaking news briefings",
                        "Unlimited Igbo, Pidgin & English AI summaries",
                        "Early access to movies, shows & studio drops",
                        "Member discounts across partner Marketplace deals"
                    ).forEach { perk ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = WarmGold, modifier = Modifier.size(16.dp))
                            Text(perk, style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
            }

            // Honest gateway configuration banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isPaystackConfigured) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Default.Info, null, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isPaystackConfigured) {
                            "Paystack public key detected. Final server-side verification is required before activating paid billing."
                        } else {
                            "Paystack checkout is in preview mode. To enable live ₦2,000/month billing, add PAYSTACK_PUBLIC_KEY in AI Studio Secrets and configure a server-side webhook for transaction verification."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Receipt email address") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth().testTag("paystack_email_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone / WhatsApp (optional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth().testTag("paystack_phone_input")
            )

            Text("Payment Channel", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "Card" to Icons.Default.CreditCard,
                    "Transfer" to Icons.Default.AccountBalance,
                    "USSD" to Icons.Default.PhoneAndroid
                ).forEach { (label, icon) ->
                    FilterChip(
                        selected = channel == label,
                        onClick = { channel = label },
                        label = { Text(label) },
                        leadingIcon = { Icon(icon, null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("paystack_channel_${label.lowercase()}")
                    )
                }
            }

            HorizontalDivider()

            Button(
                onClick = {
                    if (!isSignedIn) {
                        onRequireSignIn()
                        return@Button
                    }
                    val note = "Paystack ₦2,000/month membership request via $channel. Email: ${email.trim().ifBlank { "not provided" }}."
                    onLogEnquiry(note, phone.trim().ifBlank { null })
                    if (isPaystackConfigured) {
                        val ref = "vikis_${System.currentTimeMillis()}"
                        val checkoutUrl = "https://paystack.com/pay/vikis-media-house?email=${URLEncoder.encode(email.trim(), "UTF-8")}&reference=$ref"
                        openExternalUrl(context, checkoutUrl)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.fillMaxWidth().testTag("paystack_proceed_button")
            ) {
                Text(if (isPaystackConfigured) "Continue to Paystack (₦2,000/mo)" else "Request Verified Payment Link")
            }

            if (!isTrialActive) {
                OutlinedButton(
                    onClick = {
                        if (!isSignedIn) onRequireSignIn() else {
                            onStartFreeTrial()
                            onDismiss()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("paystack_start_trial_button")
                ) {
                    Text("Activate 1-Month Free Trial First")
                }
            }

            OutlinedButton(
                onClick = {
                    val text = URLEncoder.encode(
                        "Hello Viki’s Media House! I would like to activate the ₦2,000/month Premium Membership ($channel). Email: ${email.trim()}",
                        "UTF-8"
                    )
                    openExternalUrl(context, "https://wa.me/?text=$text")
                },
                modifier = Modifier.fillMaxWidth().testTag("paystack_whatsapp_button")
            ) {
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ask Billing Desk on WhatsApp")
            }

            Text(
                text = "Your account will never be charged inside this preview without a verified Paystack transaction.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
