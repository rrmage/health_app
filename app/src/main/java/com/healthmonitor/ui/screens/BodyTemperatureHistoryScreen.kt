package com.healthmonitor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.ui.components.MetricLineChartCard
import com.healthmonitor.ui.components.MetricPoint
import com.healthmonitor.ui.utils.DateUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BodyTemperatureHistoryScreen(
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: BodyTemperatureHistoryViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var measurementToDelete by remember { mutableStateOf<BodyTemperatureMeasurement?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.temperature_history_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.common_add))
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is BodyTemperatureHistoryViewModel.UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is BodyTemperatureHistoryViewModel.UiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp)
                    )
                }
                is BodyTemperatureHistoryViewModel.UiState.Success -> {
                    if (state.measurements.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Thermostat,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                stringResource(R.string.temperature_no_data),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                val points = state.measurements
                                    .sortedBy { it.timestamp }
                                    .takeLast(14)
                                    .map { MetricPoint(timestamp = it.timestamp, value = it.temperatureC) }
                                MetricLineChartCard(
                                    points = points,
                                    unit = stringResource(R.string.temperature_unit),
                                    normalMin = 36.0,
                                    normalMax = 37.3
                                )
                            }
                            items(state.measurements, key = { it.id }) { item ->
                                BodyTemperatureMeasurementCard(
                                    measurement = item,
                                    onDeleteClick = { measurementToDelete = item }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    measurementToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { measurementToDelete = null },
            title = { Text(stringResource(R.string.common_delete)) },
            text = {
                Text(
                    "${String.format(Locale.US, "%.1f", item.temperatureC)} ${stringResource(R.string.temperature_unit)} • " +
                        DateUtils.formatShortDateTime(item.timestamp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteMeasurement(item)
                        measurementToDelete = null
                    }
                ) { Text(stringResource(R.string.common_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { measurementToDelete = null }) {
                    Text(stringResource(R.string.settings_cancel))
                }
            }
        )
    }
}

@Composable
private fun BodyTemperatureMeasurementCard(
    measurement: BodyTemperatureMeasurement,
    onDeleteClick: () -> Unit
) {
    val isAbnormal = measurement.temperatureC < 36.0 || measurement.temperatureC > 37.3
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${String.format(Locale.US, "%.1f", measurement.temperatureC)} ${stringResource(R.string.temperature_unit)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isAbnormal) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = DateUtils.formatShortDateTime(measurement.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (measurement.note.isNotBlank()) {
                    Text(
                        text = measurement.note,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.common_delete))
            }
        }
    }
}
