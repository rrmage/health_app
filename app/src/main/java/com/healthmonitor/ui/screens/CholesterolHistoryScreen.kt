package com.healthmonitor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.ui.components.MetricLineChartCard
import com.healthmonitor.ui.components.MetricPoint
import com.healthmonitor.ui.utils.DateUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CholesterolHistoryScreen(
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: CholesterolHistoryViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var measurementToDelete by remember { mutableStateOf<CholesterolMeasurement?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.cholesterol_history_title)) },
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
                is CholesterolHistoryViewModel.UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is CholesterolHistoryViewModel.UiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp)
                    )
                }
                is CholesterolHistoryViewModel.UiState.Success -> {
                    if (state.measurements.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.WaterDrop,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                stringResource(R.string.cholesterol_no_data),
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
                                    .map { MetricPoint(timestamp = it.timestamp, value = it.totalCholesterol) }
                                MetricLineChartCard(
                                    points = points,
                                    unit = stringResource(R.string.cholesterol_unit),
                                    normalMin = 2.0,
                                    normalMax = 5.2
                                )
                            }
                            items(state.measurements, key = { it.id }) { item ->
                                CholesterolMeasurementCard(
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
                    "${String.format(Locale.US, "%.1f", item.totalCholesterol)} ${stringResource(R.string.cholesterol_unit)} • " +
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
private fun CholesterolMeasurementCard(
    measurement: CholesterolMeasurement,
    onDeleteClick: () -> Unit
) {
    val isHigh = measurement.totalCholesterol > 5.2
    val ldlText = if (measurement.ldl > 0.0) {
        stringResource(R.string.cholesterol_ldl_short, String.format(Locale.US, "%.1f", measurement.ldl))
    } else null
    val hdlText = if (measurement.hdl > 0.0) {
        stringResource(R.string.cholesterol_hdl_short, String.format(Locale.US, "%.1f", measurement.hdl))
    } else null
    val tgText = if (measurement.triglycerides > 0.0) {
        stringResource(R.string.cholesterol_tg_short, String.format(Locale.US, "%.1f", measurement.triglycerides))
    } else null
    val fractions = listOfNotNull(ldlText, hdlText, tgText)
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
                    text = "${String.format(Locale.US, "%.1f", measurement.totalCholesterol)} ${stringResource(R.string.cholesterol_unit)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isHigh) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                if (fractions.isNotEmpty()) {
                    Text(
                        text = fractions.joinToString(" • "),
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
