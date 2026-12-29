package com.healthmonitor.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.ui.components.BloodPressureStatsCard
import com.healthmonitor.ui.components.PullToRefreshContainer
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloodPressureHistoryScreen(
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: BloodPressureHistoryViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedMeasurement by remember { mutableStateOf<BloodPressureMeasurement?>(null) }
    var startDateTime by remember { mutableStateOf<Calendar?>(null) }
    var endDateTime by remember { mutableStateOf<Calendar?>(null) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var periodFilter by remember { mutableStateOf("all") } // "week" | "month" | "all"

    // Apply period filter when changed
    LaunchedEffect(periodFilter) {
        val now = Calendar.getInstance()
        val end = now.timeInMillis
        val start = when (periodFilter) {
            "week" -> {
                now.add(Calendar.DAY_OF_YEAR, -7)
                now.timeInMillis
            }
            "month" -> {
                now.add(Calendar.MONTH, -1)
                now.timeInMillis
            }
            else -> 0L
        }
        if (periodFilter != "all") {
            viewModel.searchByDateRange(start, end)
        } else {
            viewModel.searchByDateRange(0, Long.MAX_VALUE)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.bp_title)) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) } },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) { Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.bp_delete_old)) }
                }
            )
        },
        floatingActionButton = { FloatingActionButton(onClick = onAddClick) { Icon(Icons.Default.Add, contentDescription = stringResource(R.string.common_add)) } }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // Search Filters Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(stringResource(R.string.bp_search_by_date_time), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))

                    // Period Filter Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = periodFilter == "week",
                            onClick = { periodFilter = "week" },
                            label = { Text(stringResource(R.string.filter_week), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = periodFilter == "month",
                            onClick = { periodFilter = "month" },
                            label = { Text(stringResource(R.string.filter_month), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = periodFilter == "all",
                            onClick = { periodFilter = "all" },
                            label = { Text(stringResource(R.string.filter_all), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showStartPicker = true },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(stringResource(R.string.common_start), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = startDateTime?.let { com.healthmonitor.ui.utils.DateUtils.formatShortDateTime(it.timeInMillis) } ?: stringResource(R.string.common_select_date),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showEndPicker = true },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(stringResource(R.string.common_end), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = endDateTime?.let { com.healthmonitor.ui.utils.DateUtils.formatShortDateTime(it.timeInMillis) } ?: stringResource(R.string.common_select_date),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val start = startDateTime?.timeInMillis ?: 0L
                                val end = endDateTime?.timeInMillis ?: Long.MAX_VALUE
                                viewModel.searchByDateRange(start, end)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.common_search))
                        }

                        OutlinedButton(
                            onClick = {
                                startDateTime = null
                                endDateTime = null
                                viewModel.searchByDateRange(0, Long.MAX_VALUE)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.common_reset))
                        }
                    }
                }
            }

            // Results List
            when (val state = uiState) {
            is BloodPressureHistoryViewModel.UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            is BloodPressureHistoryViewModel.UiState.Success -> {
                val isRefreshing = state.isRefreshing
                if (state.measurements.isEmpty() && !isRefreshing) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.MonitorHeart, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(16.dp))
                            Text(stringResource(R.string.bp_no_data), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    PullToRefreshContainer(
                        isRefreshing = isRefreshing,
                        onRefresh = { viewModel.refresh() }
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item(key = "bp_stats_card") {
                                BloodPressureStatsCard(measurements = state.measurements)
                            }
                            items(state.measurements, key = { it.id }) { measurement ->
                                BloodPressureCard(measurement) { selectedMeasurement = measurement; showDeleteDialog = true }
                            }
                        }
                    }
                }
            }
            is BloodPressureHistoryViewModel.UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

    if (showDeleteDialog && selectedMeasurement != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false; selectedMeasurement = null },
            title = { Text(stringResource(R.string.bp_delete)) },
            text = { Text(stringResource(R.string.bp_delete_confirm)) },
            confirmButton = {
                TextButton(onClick = { selectedMeasurement?.let { viewModel.deleteMeasurement(it) }; showDeleteDialog = false; selectedMeasurement = null }) { Text(stringResource(R.string.bp_delete)) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false; selectedMeasurement = null }) { Text(stringResource(R.string.settings_cancel)) } }
        )
    } else if (showDeleteDialog) {
        DeleteOldRecordsDialog(
            onDismiss = { showDeleteDialog = false },
            onDeleteBefore = { date -> viewModel.deleteBeforeDate(date); showDeleteDialog = false }
        )
    }
}

@Composable
fun BloodPressureCard(measurement: BloodPressureMeasurement, onDeleteClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${measurement.systolic}/${measurement.diastolic}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = when { measurement.systolic > 140 || measurement.diastolic > 90 -> MaterialTheme.colorScheme.error
                            measurement.systolic < 90 || measurement.diastolic < 60 -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.primary }
                    )
                    Text("mmHg", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("${stringResource(R.string.bp_pulse)}: ${measurement.pulse} bpm", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (measurement.note.isNotBlank()) { Text(measurement.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                if (measurement.medicationNote.isNotBlank()) {
                    Text("Medication: ${measurement.medicationNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(com.healthmonitor.ui.utils.DateUtils.formatShortDateTime(measurement.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDeleteClick) { Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.common_delete), tint = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
fun DeleteOldRecordsDialog(onDismiss: () -> Unit, onDeleteBefore: (Long) -> Unit) {
    var days by remember { mutableStateOf("30") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.bp_delete_old)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.bp_delete_days))
                OutlinedTextField(value = days, onValueChange = { days = it.filter { c -> c.isDigit() } }, label = { Text(stringResource(R.string.bp_days)) }, placeholder = { Text("30") })
                Text(stringResource(R.string.bp_cannot_undo), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = { val d = days.toIntOrNull() ?: 30; val cutoff = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -d) }.timeInMillis; onDeleteBefore(cutoff) }) { Text(stringResource(R.string.bp_delete)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) } }
    )
}
