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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BrandCatalog
import com.example.data.CartItem
import com.example.data.OrderRecord
import com.example.ui.components.SmartEditorialImage
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ForestGreen
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale

/**
 * Marketplace shopping cart & Firestore order history bottom sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceCartSheet(
    cartItems: List<CartItem>,
    orders: List<OrderRecord>,
    defaultCustomerName: String,
    isSignedIn: Boolean,
    onUpdateQty: (lineKey: String, delta: Int) -> Unit,
    onRemoveItem: (lineKey: String) -> Unit,
    onPlaceOrder: (name: String, phone: String, address: String, paymentMethod: String) -> Unit,
    onDeleteOrder: (orderId: String) -> Unit,
    onRequireSignIn: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var copiedOrderId by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableIntStateOf(if (cartItems.isEmpty() && orders.isNotEmpty()) 1 else 0) }
    var customerName by remember(defaultCustomerName) { mutableStateOf(defaultCustomerName) }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("WHATSAPP") }
    var formError by remember { mutableStateOf<String?>(null) }

    val totalNgn = cartItems.sumOf { it.subtotalNgn }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Bag & Orders",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            SecondaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Cart (${cartItems.sumOf { it.quantity }})") },
                    icon = { Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("cart_sheet_tab_cart")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("My Orders (${orders.size})") },
                    icon = { Icon(Icons.Default.ReceiptLong, null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("cart_sheet_tab_orders")
                )
            }

            if (selectedTab == 0) {
                if (cartItems.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCart, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
                            Text("Your cart is empty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Browse partner goods and tap Add to Cart to checkout or save an order.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    cartItems.forEach { item ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SmartEditorialImage(
                                    imageUrl = item.product.imageUrl,
                                    fallbackResId = com.example.R.drawable.img_market_textile,
                                    contentDescription = item.product.name,
                                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.product.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sizeLabel = item.selectedSize?.let { " • EU $it" }.orEmpty()
                                    Text(
                                        text = "${formatNgn(item.product.priceNgn)}$sizeLabel",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onUpdateQty(item.lineKey, -1) },
                                            modifier = Modifier.testTag("cart_dec_${item.lineKey}")
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease quantity")
                                        }
                                        Text("${item.quantity}", fontWeight = FontWeight.Bold)
                                        IconButton(
                                            onClick = { onUpdateQty(item.lineKey, 1) },
                                            modifier = Modifier.testTag("cart_inc_${item.lineKey}")
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase quantity")
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { onRemoveItem(item.lineKey) },
                                    modifier = Modifier.testTag("cart_remove_${item.lineKey}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove item")
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Estimated Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(formatNgn(totalNgn), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    HorizontalDivider()

                    Text("Checkout Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it; formError = null },
                        label = { Text("Full name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_name_input")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it; formError = null },
                        label = { Text("Phone / WhatsApp number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input")
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it; formError = null },
                        label = { Text("Delivery address & city") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                    )

                    Text("Preferred Payment Method", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("WHATSAPP" to "WhatsApp", "BANK_TRANSFER" to "Transfer", "PAYSTACK" to "Paystack").forEach { (code, label) ->
                            FilterChip(
                                selected = paymentMethod == code,
                                onClick = { paymentMethod = code },
                                label = { Text(label) },
                                modifier = Modifier.testTag("checkout_method_$code")
                            )
                        }
                    }

                    Text(
                        text = "Orders are saved as Pending Confirmation. Payment is finalized directly with the partner store or verified gateway.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    formError?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    Button(
                        onClick = {
                            if (!isSignedIn) {
                                onRequireSignIn()
                                return@Button
                            }
                            when {
                                customerName.trim().length < 2 -> formError = "Enter your full name."
                                phone.trim().length < 7 -> formError = "Enter a valid phone number."
                                address.trim().length < 5 -> formError = "Enter your delivery address."
                                else -> {
                                    onPlaceOrder(customerName.trim(), phone.trim(), address.trim(), paymentMethod)
                                    selectedTab = 1
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.fillMaxWidth().testTag("checkout_place_order_button")
                    ) {
                        Text("Place Order • ${formatNgn(totalNgn)}")
                    }
                }
            } else {
                if (orders.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isSignedIn) "No saved orders yet. Add goods to your cart to place an order." else "Sign in with Google to view your saved order history.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    orders.forEach { order ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${formatNgn(order.totalNgn)} • ${order.itemCount} item(s)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = order.status.replace("_", " "),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "${order.customerName} • ${order.phone} • ${order.paymentMethod.replace("_", " ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = order.deliveryAddress,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                // Order tracking timeline
                                val refCode = "VMH-${order.id.take(6).uppercase()}"
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Default.CheckCircle, null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                                            Text("Saved", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                                        }
                                        Text("→", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "Confirming",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text("→", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "Dispatch",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ref: $refCode",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(refCode))
                                            copiedOrderId = order.id
                                        },
                                        modifier = Modifier.testTag("order_copy_ref_${order.id}")
                                    ) {
                                        Icon(
                                            Icons.Default.ContentCopy,
                                            contentDescription = "Copy order reference",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                if (copiedOrderId == order.id) {
                                    Text(
                                        text = "Order reference copied.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForestGreen
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val plainMsg = "Hi ${BrandCatalog.BRAND_NAME}, following up on my order ($refCode):\n${order.itemsSummary}\nTotal: ${formatNgn(order.totalNgn)}\nName: ${order.customerName}\nPhone: ${order.phone}\nAddress: ${order.deliveryAddress}\nPayment: ${order.paymentMethod.replace("_", " ")}"
                                            openExternalUrl(context, BrandCatalog.buildWhatsAppUrl(plainMsg))
                                        },
                                        modifier = Modifier.weight(1f).testTag("order_whatsapp_${order.id}")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Confirm on WhatsApp")
                                    }
                                    IconButton(
                                        onClick = { onDeleteOrder(order.id) },
                                        modifier = Modifier.testTag("order_delete_${order.id}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete order")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatNgn(amount: Long): String {
    val fmt = NumberFormat.getNumberInstance(Locale.US)
    return "₦${fmt.format(amount)}"
}
