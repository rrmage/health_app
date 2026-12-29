package com.healthmonitor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.ui.components.MetricLineChartCard
import com.healthmonitor.ui.components.MetricPoint
import com.healthmonitor.ui.components.PullToRefreshContainer
import com.healthmonitor.ui.utils.DateUtils
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UricAcidHistoryScreen(
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: UricAcidHistoryViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedMeasurement by remember { mutableStateOf<UricAcidMeasurement?>(null) }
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
                title = { Text(stringResource(R.string.ua_history_title)) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) } },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) { Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.bp_delete_old)) }
                }
            )
        },
        floatingActionButton = { FloatingActionButton(onClick = onAddClick) { Icon(Icons.Default.Add, contentDescription = stringResource(R.string.common_add)) } }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // Period Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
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

            when (val state = uiState) {
            is UricAcidHistoryViewModel.UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            is UricAcidHistoryViewModel.UiState.Success -> {
                val isRefreshing = state.isRefreshing
                if (state.measurements.isEmpty() && !isRefreshing) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(16.dp))
                            Text(stringResource(R.string.ua_no_data), color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                            item(key = "ua_stats_card") {
                                val firstLevel = state.measurements.firstOrNull()?.uricAcidLevel ?: 0.0
                                val isUmol = firstLevel > 20.0
                                MetricLineChartCard(
                                    points = state.measurements.map { MetricPoint(it.timestamp, it.uricAcidLevel) },
                                    unit = if (isUmol) "µmol/L" else "mg/dL",
                                    normalMin = if (isUmol) 200.0 else 3.4,
                                    normalMax = if (isUmol) 420.0 else 7.0
                                )
                            }
                            items(state.measurements, key = { it.id }) { measurement ->
                                UricAcidCard(measurement) { selectedMeasurement = measurement; showDeleteDialog = true }
                            }
                        }
                    }
                }
            }
            is UricAcidHistoryViewModel.UiState.Error -> {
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
fun UricAcidCard(measurement: UricAcidMeasurement, onDeleteClick: () -> Unit) {
    val level = measurement.uricAcidLevel
    val isHigh = if (level > 20.0) level > 430.0 else level > 7.2
    val uricAcidColor = if (isHigh) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val unit = if (level > 20.0) "µmol/L" else "mg/dL"

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "$level",
                        style = MaterialTheme.typography.headlineMedium,
                        color = uricAcidColor
                    )
                    Text(unit, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (measurement.note.isNotBlank()) {
                    Text(measurement.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(DateUtils.formatShortDateTime(measurement.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDeleteClick) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error) }
        }
    }
}
