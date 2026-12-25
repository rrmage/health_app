package com.healthmonitor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.healthmonitor.R
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.Medication
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToToday: () -> Unit,
    onNavigateToBloodPressure: () -> Unit,
    onNavigateToBloodSugar: () -> Unit,
    onNavigateToMedications: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToUricAcid: () -> Unit,
    viewModel: HomeViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.app_name))
                        Text(
                            text = dateFormat.format(Date()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true, onClick = { },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_home)) }
                )
                NavigationBarItem(
                    selected = false, onClick = onNavigateToToday,
                    icon = { Icon(Icons.Default.Today, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_today)) }
                )
                NavigationBarItem(
                    selected = false, onClick = onNavigateToBloodPressure,
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    label = { Text("BP") }
                )
                NavigationBarItem(
                    selected = false, onClick = onNavigateToBloodSugar,
                    icon = { Icon(Icons.Default.Bloodtype, contentDescription = null) },
                    label = { Text("Sugar") }
                )
                NavigationBarItem(
                    selected = false, onClick = onNavigateToMedications,
                    icon = { Icon(Icons.Default.Medication, contentDescription = null) },
                    label = { Text("Meds") }
                )
                NavigationBarItem(
                    selected = false, onClick = onNavigateToSettings,
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_settings)) }
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { QuickStatsCard(uiState.lastMeasurement, uiState.lastSugarMeasurement, uiState.lastUricAcidMeasurement, uiState.lowStockMedications) }
            item { LogoCard() }
            item { QuickActionsCard(onNavigateToToday, onNavigateToBloodPressure, onNavigateToBloodSugar, onNavigateToMedications, onNavigateToUricAcid) }
            if (uiState.lowStockMedications.isNotEmpty()) {
                item {
                    AlertCard(
                        stringResource(R.string.home_low_stock_alert),
                        "${uiState.lowStockMedications.size} ${stringResource(R.string.home_medications)}",
                        uiState.lowStockMedications
                    )
                }
            }
            if (uiState.purchaseNeededMedications.isNotEmpty()) {
                item {
                    AlertCard(
                        stringResource(R.string.home_purchase_needed),
                        stringResource(R.string.home_purchase_needed),
                        uiState.purchaseNeededMedications
                    )
                }
            }
        }
    }
}

@Composable
fun QuickStatsCard(
    lastMeasurement: BloodPressureMeasurement?,
    lastSugarMeasurement: com.healthmonitor.data.model.BloodSugarMeasurement?,
    lastUricAcidMeasurement: com.healthmonitor.data.model.UricAcidMeasurement?,
    lowStockMeds: List<Medication>
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.home_quick_stats), style = MaterialTheme.typography.titleMedium)
            
            // Last Blood Pressure
            if (lastMeasurement != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(stringResource(R.string.home_last_bp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${lastMeasurement.systolic}/${lastMeasurement.diastolic} mmHg", style = MaterialTheme.typography.headlineSmall)
                        Text("${stringResource(R.string.home_pulse)}: ${lastMeasurement.pulse} bpm", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(lastMeasurement.timestamp)))
                }
            } else {
                Text(stringResource(R.string.home_no_measurements), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // Last Blood Sugar
            if (lastSugarMeasurement != null) {
                Divider()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Last Blood Sugar", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${lastSugarMeasurement.glucoseLevel} ${stringResource(R.string.bs_glucose_unit)}", style = MaterialTheme.typography.headlineSmall)
                        val typeLabel = when (lastSugarMeasurement.measurementType) {
                            "fasting" -> stringResource(R.string.bs_fasting)
                            "before_meal" -> stringResource(R.string.bs_before_meal)
                            "after_meal" -> stringResource(R.string.bs_after_meal)
                            "random" -> stringResource(R.string.bs_random)
                            else -> lastSugarMeasurement.measurementType
                        }
                        Text(typeLabel, style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(lastSugarMeasurement.timestamp)))
                }
            }

            // Last Uric Acid
            if (lastUricAcidMeasurement != null) {
                Divider()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(stringResource(R.string.ua_last), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val level = lastUricAcidMeasurement.uricAcidLevel
                        val unit = if (level > 20.0) "µmol/L" else "mg/dL"
                        Text("$level $unit", style = MaterialTheme.typography.headlineSmall)
                    }
                    Text(SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(lastUricAcidMeasurement.timestamp)))
                }
            }
            
            Divider()
            val stockText = if (lowStockMeds.isEmpty()) stringResource(R.string.home_medications) else "${lowStockMeds.size} ${stringResource(R.string.home_low_stock)}"
            Text(stockText, color = if (lowStockMeds.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun AlertCard(title: String, message: String, medications: List<Medication>) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            }
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            medications.forEach { med ->
                Text("• ${med.name} (${med.stockQuantity} ${stringResource(R.string.med_remaining)})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
fun LogoCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.splash_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .fillMaxHeight(0.8f)
                    .fillMaxWidth(0.5f),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
fun QuickActionsCard(
    onTodayClick: () -> Unit,
    onBpClick: () -> Unit,
    onSugarClick: () -> Unit,
    onMedsClick: () -> Unit,
    onUricAcidClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.home_quick_actions), style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onTodayClick, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Today, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Today")
                }
                Button(onClick = onMedsClick, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Medication, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Meds")
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onBpClick, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("BP")
                }
                Button(onClick = onSugarClick, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Bloodtype, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sugar")
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onUricAcidClick, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ua_quick_action))
                }
            }
        }
    }
}
