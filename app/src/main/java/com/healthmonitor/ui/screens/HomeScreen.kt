package com.healthmonitor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import com.healthmonitor.ui.theme.BloodOxygenColor
import com.healthmonitor.ui.theme.BloodPressureColor
import com.healthmonitor.ui.theme.BloodSugarColor
import com.healthmonitor.ui.theme.CholesterolColor
import com.healthmonitor.ui.theme.CycleColor
import com.healthmonitor.ui.theme.SuccessColor
import com.healthmonitor.ui.theme.TemperatureColor
import com.healthmonitor.ui.theme.UricAcidColor
import com.healthmonitor.ui.theme.WarningColor
import com.healthmonitor.ui.theme.WeightColor
import com.healthmonitor.ui.utils.DateUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToToday: () -> Unit,
    onNavigateToBloodPressure: () -> Unit,
    onNavigateToBloodSugar: () -> Unit,
    onNavigateToMedications: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToUricAcid: () -> Unit,
    onNavigateToWeight: () -> Unit,
    onNavigateToTemperature: () -> Unit,
    onNavigateToBloodOxygen: () -> Unit,
    onNavigateToCholesterol: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    viewModel: HomeViewModel,
    onNavigateToCycleTracker: () -> Unit = {},
    onAddBpClick: () -> Unit = {},
    onAddSugarClick: () -> Unit = {},
    onAddUricAcidClick: () -> Unit = {},
    onAddWeightClick: () -> Unit = {},
    onAddTemperatureClick: () -> Unit = {},
    onAddBloodOxygenClick: () -> Unit = {},
    onAddCholesterolClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val cycleTrackerEnabled by viewModel.cycleTrackerEnabled.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = DateUtils.formatDateHeader(System.currentTimeMillis()),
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
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_home), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToToday,
                    icon = { Icon(Icons.Default.Today, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_today), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToBloodPressure,
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    label = { Text(stringResource(R.string.home_label_bp), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToMedications,
                    icon = { Icon(Icons.Default.Medication, contentDescription = null) },
                    label = { Text(stringResource(R.string.home_label_meds), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToSettings,
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_settings), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                MetricsGridSection(
                    lastBp = uiState.lastMeasurement,
                    lastSugar = uiState.lastSugarMeasurement,
                    lastUricAcid = uiState.lastUricAcidMeasurement,
                    lastWeight = uiState.lastWeightMeasurement,
                    lastTemperature = uiState.lastTemperatureMeasurement,
                    lastBloodOxygen = uiState.lastBloodOxygenMeasurement,
                    lastCholesterol = uiState.lastCholesterolMeasurement,
                    onBpClick = onNavigateToBloodPressure,
                    onSugarClick = onNavigateToBloodSugar,
                    onUricAcidClick = onNavigateToUricAcid,
                    onWeightClick = onNavigateToWeight,
                    onTemperatureClick = onNavigateToTemperature,
                    onBloodOxygenClick = onNavigateToBloodOxygen,
                    onCholesterolClick = onNavigateToCholesterol,
                    onAddBpClick = onAddBpClick,
                    onAddSugarClick = onAddSugarClick,
                    onAddUricAcidClick = onAddUricAcidClick,
                    onAddWeightClick = onAddWeightClick,
                    onAddTemperatureClick = onAddTemperatureClick,
                    onAddBloodOxygenClick = onAddBloodOxygenClick,
                    onAddCholesterolClick = onAddCholesterolClick
                )
            }

            item {
                AnalyticsEntryCard(onClick = onNavigateToAnalytics)
            }

            if (cycleTrackerEnabled) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CycleColor.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .clickable(onClick = onNavigateToCycleTracker),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = CycleColor
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.home_cycle_tracker_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.home_cycle_tracker_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                MedicationsSummaryCard(
                    lowStockCount = uiState.lowStockMedications.size,
                    onTodayClick = onNavigateToToday,
                    onMedsClick = onNavigateToMedications
                )
            }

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
private fun MetricsGridSection(
    lastBp: BloodPressureMeasurement?,
    lastSugar: BloodSugarMeasurement?,
    lastUricAcid: UricAcidMeasurement?,
    lastWeight: WeightMeasurement?,
    lastTemperature: BodyTemperatureMeasurement?,
    lastBloodOxygen: BloodOxygenMeasurement?,
    lastCholesterol: CholesterolMeasurement?,
    onBpClick: () -> Unit,
    onSugarClick: () -> Unit,
    onUricAcidClick: () -> Unit,
    onWeightClick: () -> Unit,
    onTemperatureClick: () -> Unit,
    onBloodOxygenClick: () -> Unit,
    onCholesterolClick: () -> Unit,
    onAddBpClick: () -> Unit = {},
    onAddSugarClick: () -> Unit = {},
    onAddUricAcidClick: () -> Unit = {},
    onAddWeightClick: () -> Unit = {},
    onAddTemperatureClick: () -> Unit = {},
    onAddBloodOxygenClick: () -> Unit = {},
    onAddCholesterolClick: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.home_quick_stats),
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val bpStatusColor = when {
                lastBp == null -> null
                lastBp.systolic < 130 && lastBp.diastolic < 85 -> SuccessColor
                lastBp.systolic < 140 && lastBp.diastolic < 90 -> WarningColor
                else -> BloodPressureColor
            }
                MetricTileCard(
                    title = stringResource(R.string.home_last_bp),
                    value = if (lastBp != null) "${lastBp.systolic}/${lastBp.diastolic}" else "—",
                    subtitle = if (lastBp != null) "mmHg • ${lastBp.pulse} bpm" else stringResource(R.string.home_no_measurements),
                    dateText = lastBp?.let { DateUtils.formatShortDate(it.timestamp) },
                    icon = Icons.Default.Favorite,
                    accentColor = BloodPressureColor,
                    statusColor = bpStatusColor,
                    onClick = onBpClick,
                    onAddClick = onAddBpClick,
                    modifier = Modifier.weight(1f)
                )

            val sugarStatusColor = when {
                lastSugar == null -> null
                lastSugar.glucoseLevel in 3.9..6.1 -> SuccessColor
                lastSugar.glucoseLevel in 6.1..7.8 -> WarningColor
                else -> BloodPressureColor
            }
            val sugarTypeLabel = lastSugar?.let {
                when (it.measurementType) {
                    "fasting" -> stringResource(R.string.bs_fasting)
                    "before_meal" -> stringResource(R.string.bs_before_meal)
                    "after_meal" -> stringResource(R.string.bs_after_meal)
                    "random" -> stringResource(R.string.bs_random)
                    else -> it.measurementType
                }
            }
                MetricTileCard(
                    title = stringResource(R.string.home_last_sugar),
                    value = if (lastSugar != null) String.format(Locale.US, "%.1f", lastSugar.glucoseLevel) else "—",
                    subtitle = if (lastSugar != null) "${stringResource(R.string.bs_glucose_unit)} • $sugarTypeLabel" else stringResource(R.string.home_no_measurements),
                    dateText = lastSugar?.let { DateUtils.formatShortDate(it.timestamp) },
                    icon = Icons.Default.Bloodtype,
                    accentColor = BloodSugarColor,
                    statusColor = sugarStatusColor,
                    onClick = onSugarClick,
                    onAddClick = onAddSugarClick,
                    modifier = Modifier.weight(1f)
                )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val uaUnit = if (lastUricAcid != null && lastUricAcid.uricAcidLevel > 20.0) "µmol/L" else "mg/dL"
            val uaStatusColor = when {
                lastUricAcid == null -> null
                lastUricAcid.uricAcidLevel > 20.0 -> if (lastUricAcid.uricAcidLevel <= 420.0) SuccessColor else WarningColor
                else -> if (lastUricAcid.uricAcidLevel <= 7.0) SuccessColor else WarningColor
            }
            MetricTileCard(
                title = stringResource(R.string.ua_last),
                value = if (lastUricAcid != null) String.format(Locale.US, "%.1f", lastUricAcid.uricAcidLevel) else "—",
                subtitle = if (lastUricAcid != null) uaUnit else stringResource(R.string.home_no_measurements),
                dateText = lastUricAcid?.let { DateUtils.formatShortDate(it.timestamp) },
                icon = Icons.Default.Science,
                accentColor = UricAcidColor,
                statusColor = uaStatusColor,
                onClick = onUricAcidClick,
                onAddClick = onAddUricAcidClick,
                modifier = Modifier.weight(1f)
            )

            val bmiStatusColor = when {
                lastWeight == null || lastWeight.bmi <= 0.0 -> null
                lastWeight.bmi in 18.5..24.9 -> SuccessColor
                lastWeight.bmi in 25.0..29.9 -> WarningColor
                else -> BloodPressureColor
            }
            MetricTileCard(
                title = stringResource(R.string.weight_last),
                value = if (lastWeight != null) "${String.format(Locale.US, "%.1f", lastWeight.weightKg)} kg" else "—",
                subtitle = when {
                    lastWeight == null -> stringResource(R.string.home_no_measurements)
                    lastWeight.bmi > 0.0 -> stringResource(R.string.weight_bmi_label, String.format(Locale.US, "%.1f", lastWeight.bmi))
                    else -> stringResource(R.string.weight_title)
                },
                dateText = lastWeight?.let { DateUtils.formatShortDate(it.timestamp) },
                icon = Icons.Default.MonitorWeight,
                accentColor = WeightColor,
                statusColor = bmiStatusColor,
                onClick = onWeightClick,
                onAddClick = onAddWeightClick,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val temperatureStatusColor = when {
                lastTemperature == null -> null
                lastTemperature.temperatureC in 36.0..37.3 -> SuccessColor
                lastTemperature.temperatureC in 37.3..38.0 -> WarningColor
                else -> BloodPressureColor
            }
            MetricTileCard(
                title = stringResource(R.string.temperature_last),
                value = if (lastTemperature != null) {
                    "${String.format(Locale.US, "%.1f", lastTemperature.temperatureC)} ${stringResource(R.string.temperature_unit)}"
                } else "—",
                subtitle = if (lastTemperature != null) {
                    stringResource(R.string.temperature_normal_range)
                } else stringResource(R.string.home_no_measurements),
                dateText = lastTemperature?.let { DateUtils.formatShortDate(it.timestamp) },
                icon = Icons.Default.Thermostat,
                accentColor = TemperatureColor,
                statusColor = temperatureStatusColor,
                onClick = onTemperatureClick,
                onAddClick = onAddTemperatureClick,
                modifier = Modifier.weight(1f)
            )

            val oxygenStatusColor = when {
                lastBloodOxygen == null -> null
                lastBloodOxygen.spo2Percent >= 95 -> SuccessColor
                lastBloodOxygen.spo2Percent >= 90 -> WarningColor
                else -> BloodPressureColor
            }
            MetricTileCard(
                title = stringResource(R.string.oxygen_last),
                value = if (lastBloodOxygen != null) "${lastBloodOxygen.spo2Percent}%" else "—",
                subtitle = if (lastBloodOxygen != null) {
                    if (lastBloodOxygen.pulse > 0) {
                        "${lastBloodOxygen.pulse} bpm • ${stringResource(R.string.oxygen_normal_range)}"
                    } else {
                        stringResource(R.string.oxygen_normal_range)
                    }
                } else stringResource(R.string.home_no_measurements),
                dateText = lastBloodOxygen?.let { DateUtils.formatShortDate(it.timestamp) },
                icon = Icons.Default.Air,
                accentColor = BloodOxygenColor,
                statusColor = oxygenStatusColor,
                onClick = onBloodOxygenClick,
                onAddClick = onAddBloodOxygenClick,
                modifier = Modifier.weight(1f)
            )
        }

        val cholesterolStatusColor = when {
            lastCholesterol == null -> null
            lastCholesterol.totalCholesterol <= 5.2 -> SuccessColor
            lastCholesterol.totalCholesterol <= 6.2 -> WarningColor
            else -> BloodPressureColor
        }
        val cholesterolLdl = lastCholesterol?.let { if (it.ldl > 0.0) stringResource(R.string.cholesterol_ldl_short, String.format(Locale.US, "%.1f", it.ldl)) else null }
        val cholesterolHdl = lastCholesterol?.let { if (it.hdl > 0.0) stringResource(R.string.cholesterol_hdl_short, String.format(Locale.US, "%.1f", it.hdl)) else null }
        val cholesterolSubtitle = when {
            lastCholesterol == null -> stringResource(R.string.home_no_measurements)
            cholesterolLdl != null || cholesterolHdl != null -> listOfNotNull(cholesterolLdl, cholesterolHdl).joinToString(" • ")
            else -> stringResource(R.string.cholesterol_normal_range)
        }
        MetricTileCard(
            title = stringResource(R.string.cholesterol_last),
            value = if (lastCholesterol != null) {
                "${String.format(Locale.US, "%.1f", lastCholesterol.totalCholesterol)} ${stringResource(R.string.cholesterol_unit)}"
            } else "—",
            subtitle = cholesterolSubtitle,
            dateText = lastCholesterol?.let { DateUtils.formatShortDate(it.timestamp) },
            icon = Icons.Default.WaterDrop,
            accentColor = CholesterolColor,
            statusColor = cholesterolStatusColor,
            onClick = onCholesterolClick,
            onAddClick = onAddCholesterolClick
        )
    }
}

@Composable
private fun MetricTileCard(
    title: String,
    value: String,
    subtitle: String,
    dateText: String?,
    icon: ImageVector,
    accentColor: Color,
    statusColor: Color?,
    onClick: () -> Unit,
    onAddClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                if (statusColor != null) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                }
                IconButton(
                    onClick = onAddClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (dateText != null) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AnalyticsEntryCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Insights,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_analytics_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.home_analytics_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun MedicationsSummaryCard(
    lowStockCount: Int,
    onTodayClick: () -> Unit,
    onMedsClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_quick_actions),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (lowStockCount == 0) {
                        stringResource(R.string.home_all_meds_ok)
                    } else {
                        "$lowStockCount ${stringResource(R.string.home_low_stock)}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (lowStockCount == 0) SuccessColor else MaterialTheme.colorScheme.error
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(onClick = onTodayClick, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Today, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.nav_today), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(onClick = onMedsClick, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Medication, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.home_label_meds), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun AlertCard(title: String, message: String, medications: List<Medication>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            }
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            medications.forEach { med ->
                Text(
                    "• ${med.name} (${med.stockQuantity} ${stringResource(R.string.med_remaining)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}
