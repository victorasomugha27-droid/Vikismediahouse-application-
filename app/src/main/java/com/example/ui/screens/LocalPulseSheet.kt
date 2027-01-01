package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FuelPriceReport
import com.example.data.LocalCity
import com.example.data.LocalPulseCatalog
import com.example.data.LocalPulseSnapshot
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold
import java.text.NumberFormat
import java.util.Locale

/**
 * Live local utilities sheet showing Open-Meteo weather (Abia/Nigeria cities),
 * ExchangeRate-API Naira FX rates, and crowd-reported fuel station prices from Firestore.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalPulseSheet(
    snapshot: LocalPulseSnapshot,
    selectedCity: LocalCity,
    fuelReports: List<FuelPriceReport>,
    currentUserId: String?,
    isSignedIn: Boolean,
    onSelectCity: (LocalCity) -> Unit,
    onRefresh: () -> Unit,
    onSubmitFuelReport: (city: String, stationName: String, pmsPrice: Int, dieselPrice: Int?) -> Unit,
    onDeleteFuelReport: (String) -> Unit,
    onRequireSignIn: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showFuelForm by remember { mutableStateOf(false) }
    var stationName by remember { mutableStateOf("") }
    var pmsText by remember { mutableStateOf("") }
    var dieselText by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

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
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Abia & Nigeria Local Pulse",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live weather, Naira FX rates & community fuel prices",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("local_pulse_refresh_button")
                ) {
                    if (snapshot.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh local pulse")
                    }
                }
            }

            // City selector chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LocalPulseCatalog.cities, key = { it.id }) { city ->
                    FilterChip(
                        selected = city.id == selectedCity.id,
                        onClick = { onSelectCity(city) },
                        label = { Text(city.name) },
                        modifier = Modifier.testTag("pulse_city_${city.id}")
                    )
                }
            }

            // Live Weather Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                val weather = snapshot.weather
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(WarmGold.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cloud,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedCity.name}, ${selectedCity.stateLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmGold
                        )
                        if (weather != null && weather.city.id == selectedCity.id) {
                            Text(
                                text = "${"%.1f".format(Locale.US, weather.tempC)}°C • ${weather.conditionLabel}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = androidx.compose.ui.graphics.Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.WaterDrop, null, tint = WarmGold, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${weather.humidityPct}% humidity", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Air, null, tint = WarmGold, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${"%.0f".format(Locale.US, weather.windKmh)} km/h", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f))
                                }
                            }
                        } else {
                            Text(
                                text = if (snapshot.isLoading) "Loading live forecast..." else "Weather unavailable offline",
                                style = MaterialTheme.typography.bodyMedium,
                                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // Live Naira FX Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CurrencyExchange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Live Naira FX Rates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    val fx = snapshot.fx
                    if (fx != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            FxRatePill("USD / NGN", formatRate(fx.usdToNgn), Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            FxRatePill("GBP / NGN", formatRate(fx.gbpToNgn), Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            FxRatePill("EUR / NGN", formatRate(fx.eurToNgn), Modifier.weight(1f))
                        }
                        Text(
                            text = "Mid-market reference via ExchangeRate-API • ${fx.updatedLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = if (snapshot.isLoading) "Fetching live FX rates..." else "Unable to reach ExchangeRate-API right now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider()

            // Crowd-Reported Fuel Tracker
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.LocalGasStation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("Fuel Price Tracker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Community-reported pump prices (unverified)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Button(
                    onClick = {
                        if (!isSignedIn) onRequireSignIn() else showFuelForm = !showFuelForm
                    },
                    modifier = Modifier.testTag("fuel_toggle_form_button")
                ) {
                    Text(if (showFuelForm) "Hide" else "Report")
                }
            }

            if (showFuelForm) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = stationName,
                            onValueChange = { stationName = it; formError = null },
                            label = { Text("Station name & road (${selectedCity.name})") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("fuel_station_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = pmsText,
                                onValueChange = { pmsText = it.filter { c -> c.isDigit() }; formError = null },
                                label = { Text("PMS ₦/L") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("fuel_pms_input")
                            )
                            OutlinedTextField(
                                value = dieselText,
                                onValueChange = { dieselText = it.filter { c -> c.isDigit() } },
                                label = { Text("Diesel (opt)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("fuel_diesel_input")
                            )
                        }
                        formError?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        Button(
                            onClick = {
                                val pms = pmsText.toIntOrNull()
                                val diesel = dieselText.toIntOrNull()?.takeIf { it in 200..6000 }
                                when {
                                    stationName.trim().length < 2 -> formError = "Enter a filling station name."
                                    pms == null || pms !in 200..5000 -> formError = "Enter a valid PMS price (₦200–₦5,000)."
                                    else -> {
                                        onSubmitFuelReport(selectedCity.name, stationName.trim(), pms, diesel)
                                        stationName = ""
                                        pmsText = ""
                                        dieselText = ""
                                        showFuelForm = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            modifier = Modifier.fillMaxWidth().testTag("fuel_submit_button")
                        ) {
                            Text("Submit Pump Price")
                        }
                    }
                }
            }

            if (fuelReports.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No pump prices reported yet. Tap Report to share what you saw today in ${selectedCity.name}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    fuelReports.forEach { report ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${report.stationName} • ${report.city}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    val dieselPart = report.dieselPriceNgn?.let { " • Diesel ₦$it/L" }.orEmpty()
                                    Text(
                                        text = "PMS ₦${report.pmsPriceNgn}/L$dieselPart",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "By ${report.reporterName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (currentUserId != null && report.userId == currentUserId) {
                                    IconButton(
                                        onClick = { onDeleteFuelReport(report.id) },
                                        modifier = Modifier.testTag("fuel_delete_${report.id}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete your report")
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

@Composable
private fun FxRatePill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

private fun formatRate(rate: Double): String {
    val fmt = NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 0 }
    return "₦${fmt.format(rate)}"
}
