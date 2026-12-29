package com.healthmonitor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.data.analytics.AnalyticsPeriod
import com.healthmonitor.data.analytics.HealthAlert
import com.healthmonitor.data.analytics.HealthAlertType
import com.healthmonitor.data.analytics.HealthDigest
import com.healthmonitor.ui.theme.WarningColor
import java.util.Locale

private fun f1(value: Double): String = String.format(Locale.US, "%.1f", value)
private fun f0(value: Double): String = String.format(Locale.US, "%.0f", value)

private fun signed(value: Double): String {
    val normalized = if (kotlin.math.abs(value) < 0.05) 0.0 else value
    return if (normalized == 0.0) "0.0" else String.format(Locale.US, "%+.1f", normalized)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    onBackClick: () -> Unit,
    viewModel: AnalyticsViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val period by viewModel.period.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.analytics_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = period == AnalyticsPeriod.WEEK,
                    onClick = { viewModel.setPeriod(AnalyticsPeriod.WEEK) },
                    label = { Text(stringResource(R.string.analytics_period_week)) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = period == AnalyticsPeriod.MONTH,
                    onClick = { viewModel.setPeriod(AnalyticsPeriod.MONTH) },
                    label = { Text(stringResource(R.string.analytics_period_month)) },
                    modifier = Modifier.weight(1f)
                )
            }

            when (val state = uiState) {
                is AnalyticsViewModel.UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is AnalyticsViewModel.UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.analytics_error, state.message),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                is AnalyticsViewModel.UiState.Success -> {
                    AnalyticsContent(state = state, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Composable
private fun AnalyticsContent(
    state: AnalyticsViewModel.UiState.Success,
    modifier: Modifier = Modifier
) {
    val digest = state.digest
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.analytics_total_measurements, digest.totalMeasurements),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (state.alerts.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.analytics_alerts_title),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(state.alerts, key = { it.type }) { alert ->
                AnalyticsAlertCard(alert)
            }
        }

        item { BloodPressureDigestCard(digest) }
        item { WeightDigestCard(digest) }
        item { OtherMetricsDigestCard(digest) }

        item {
            Text(
                text = stringResource(R.string.analytics_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AnalyticsAlertCard(alert: HealthAlert) {
    val isDanger = alert.severity == HealthAlert.Severity.DANGER
    val container = if (isDanger) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        WarningColor.copy(alpha = 0.16f)
    }
    val contentColor = if (isDanger) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = if (isDanger) contentColor else WarningColor
            )
            Text(
                text = alertMessage(alert),
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }
}

@Composable
private fun alertMessage(alert: HealthAlert): String = when (alert.type) {
    HealthAlertType.BP_HIGH_CONSECUTIVE -> stringResource(
        R.string.analytics_alert_bp_high, f1(alert.value), f1(alert.secondaryValue)
    )
    HealthAlertType.SUGAR_HIGH_CONSECUTIVE -> stringResource(
        R.string.analytics_alert_sugar_high, alert.count, f1(alert.value)
    )
    HealthAlertType.FEVER -> stringResource(R.string.analytics_alert_fever, f1(alert.value))
    HealthAlertType.LOW_SPO2 -> stringResource(R.string.analytics_alert_low_spo2, alert.value.toInt())
    HealthAlertType.WEIGHT_CHANGE -> stringResource(
        R.string.analytics_alert_weight_change, signed(alert.value)
    )
    HealthAlertType.CHOLESTEROL_HIGH -> stringResource(
        R.string.analytics_alert_cholesterol, f1(alert.value)
    )
    HealthAlertType.URIC_ACID_HIGH -> {
        val unit = if (alert.value > 20.0) {
            stringResource(R.string.pdf_unit_micromol)
        } else {
            stringResource(R.string.pdf_unit_mgdl)
        }
        stringResource(R.string.analytics_alert_uric, f1(alert.value), unit)
    }
}

@Composable
private fun AnalyticsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun BloodPressureDigestCard(digest: HealthDigest) {
    AnalyticsCard(title = stringResource(R.string.analytics_section_bp)) {
        val bp = digest.bp
        if (bp == null) {
            Text(
                text = stringResource(R.string.analytics_no_data),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = stringResource(R.string.analytics_bp_avg, f1(bp.avgSystolic), f1(bp.avgDiastolic)),
                style = MaterialTheme.typography.bodyLarge
            )
            val prevSys = digest.bpPreviousAvgSystolic
            val prevDia = digest.bpPreviousAvgDiastolic
            if (prevSys != null && prevDia != null) {
                Text(
                    text = stringResource(
                        R.string.analytics_bp_delta,
                        signed(bp.avgSystolic - prevSys),
                        signed(bp.avgDiastolic - prevDia)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = stringResource(R.string.analytics_bp_pulse, f0(bp.avgPulse)),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.analytics_bp_normal, bp.normalPercent),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.analytics_bp_count, bp.count),
                style = MaterialTheme.typography.bodyMedium
            )
            if (bp.morningCount > 0 && bp.morningAvgSystolic != null && bp.morningAvgDiastolic != null) {
                Text(
                    text = stringResource(
                        R.string.analytics_bp_morning,
                        f1(bp.morningAvgSystolic),
                        f1(bp.morningAvgDiastolic)
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (bp.eveningCount > 0 && bp.eveningAvgSystolic != null && bp.eveningAvgDiastolic != null) {
                Text(
                    text = stringResource(
                        R.string.analytics_bp_evening,
                        f1(bp.eveningAvgSystolic),
                        f1(bp.eveningAvgDiastolic)
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun WeightDigestCard(digest: HealthDigest) {
    AnalyticsCard(title = stringResource(R.string.analytics_section_weight)) {
        val latest = digest.weightLatestKg
        if (latest == null) {
            Text(
                text = stringResource(R.string.analytics_no_data),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = stringResource(R.string.analytics_weight_latest, f1(latest)),
                style = MaterialTheme.typography.bodyLarge
            )
            digest.weightPeriodChangeKg?.let { change ->
                Text(
                    text = stringResource(R.string.analytics_weight_period, signed(change)),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            digest.weight30dChangeKg?.let { change ->
                Text(
                    text = stringResource(R.string.analytics_weight_30d, signed(change)),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun OtherMetricsDigestCard(digest: HealthDigest) {
    val hasAny = digest.sugarAvg != null || digest.uricAcidAvg != null ||
        digest.temperatureAvg != null || digest.spo2Avg != null ||
        digest.cholesterolLatestTotal != null
    AnalyticsCard(title = stringResource(R.string.analytics_section_other)) {
        if (!hasAny) {
            Text(
                text = stringResource(R.string.analytics_no_data),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            digest.sugarAvg?.let { avg ->
                Text(
                    text = stringResource(R.string.analytics_sugar_avg, f1(avg)),
                    style = MaterialTheme.typography.bodyMedium
                )
                digest.sugarPreviousAvg?.let { prev ->
                    Text(
                        text = stringResource(R.string.analytics_sugar_delta, signed(avg - prev)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            digest.uricAcidAvg?.let { avg ->
                val unit = if (avg > 20.0) {
                    stringResource(R.string.pdf_unit_micromol)
                } else {
                    stringResource(R.string.pdf_unit_mgdl)
                }
                Text(
                    text = stringResource(R.string.analytics_uric_avg, f1(avg), unit),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            digest.temperatureAvg?.let { avg ->
                digest.temperatureMax?.let { max ->
                    Text(
                        text = stringResource(R.string.analytics_temperature_avg, f1(avg), f1(max)),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            digest.spo2Avg?.let { avg ->
                digest.spo2Min?.let { min ->
                    Text(
                        text = stringResource(R.string.analytics_spo2_avg, f1(avg), min),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            digest.cholesterolLatestTotal?.let { total ->
                Text(
                    text = stringResource(R.string.analytics_cholesterol_latest, f1(total)),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
