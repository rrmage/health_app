package com.healthmonitor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.ui.components.MetricLineChartCard
import com.healthmonitor.ui.components.MetricPoint
import com.healthmonitor.ui.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloodOxygenHistoryScreen(
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: BloodOxygenHistoryViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var measurementToDelete by remember { mutableStateOf<BloodOxygenMeasurement?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.oxygen_history_title)) },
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
                is BloodOxygenHistoryViewModel.UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is BloodOxygenHistoryViewModel.UiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp)
                    )
                }
                is BloodOxygenHistoryViewModel.UiState.Success -> {
                    if (state.measurements.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Air,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                stringResource(R.string.oxygen_no_data),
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
                                    .map { MetricPoint(timestamp = it.timestamp, value = it.spo2Percent.toDouble()) }
                                MetricLineChartCard(
                                    points = points,
                                    unit = stringResource(R.string.oxygen_unit),
                                    normalMin = 95.0,
                                    normalMax = 100.0
                                )
                            }
                            items(state.measurements, key = { it.id }) { item ->
                                BloodOxygenMeasurementCard(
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
        val pulseSuffix = if (item.pulse > 0) " • ${item.pulse} bpm" else ""
        AlertDialog(
            onDismissRequest = { measurementToDelete = null },
            title = { Text(stringResource(R.string.common_delete)) },
            text = {
                Text(
                    "${item.spo2Percent}%$pulseSuffix • ${DateUtils.formatShortDateTime(item.timestamp)}"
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
private fun BloodOxygenMeasurementCard(
    measurement: BloodOxygenMeasurement,
    onDeleteClick: () -> Unit
) {
    val isLow = measurement.spo2Percent < 95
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
                    text = "${measurement.spo2Percent}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                if (measurement.pulse > 0) {
                    Text(
                        text = "${measurement.pulse} bpm",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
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
