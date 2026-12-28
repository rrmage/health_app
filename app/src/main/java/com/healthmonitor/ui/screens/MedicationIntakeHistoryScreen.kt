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
import com.healthmonitor.data.model.MedicationIntake
import com.healthmonitor.ui.components.DateTimePickerDialog
import com.healthmonitor.ui.components.PullToRefreshContainer
import com.healthmonitor.ui.utils.DateUtils
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationIntakeHistoryScreen(
    onBackClick: () -> Unit,
    viewModel: MedicationIntakeHistoryViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var startDateTime by remember { mutableStateOf<Calendar?>(null) }
    var endDateTime by remember { mutableStateOf<Calendar?>(null) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedIntake by remember { mutableStateOf<MedicationIntake?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.med_history_title)) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) } },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) { Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.bp_delete_old)) }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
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
                    Text(stringResource(R.string.med_search_by_date_time), style = MaterialTheme.typography.titleMedium)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Start Date Button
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
                                    text = startDateTime?.let { DateUtils.formatShortDateTime(it.timeInMillis) } ?: stringResource(R.string.common_select_date),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        // End Date Button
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
                                    text = endDateTime?.let { DateUtils.formatShortDateTime(it.timeInMillis) } ?: stringResource(R.string.common_select_date),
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
                                viewModel.resetSearch()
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
                is MedicationIntakeHistoryViewModel.UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                is MedicationIntakeHistoryViewModel.UiState.Success -> {
                    val isRefreshing = state.isRefreshing
                    if (state.intakes.isEmpty() && !isRefreshing) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(16.dp))
                                Text(stringResource(R.string.med_history_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                items(state.intakes, key = { it.id }) { intake ->
                                    MedicationIntakeCard(
                                        intake = intake,
                                        onToggleTaken = { viewModel.toggleIntake(intake) },
                                        onDeleteClick = { selectedIntake = intake; showDeleteDialog = true }
                                    )
                                }
                            }
                        }
                    }
                }
                is MedicationIntakeHistoryViewModel.UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }

    if (showDeleteDialog && selectedIntake != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false; selectedIntake = null },
            title = { Text(stringResource(R.string.bp_delete)) },
            text = { Text(stringResource(R.string.bp_delete_confirm)) },
            confirmButton = {
                TextButton(onClick = { selectedIntake?.let { viewModel.deleteIntake(it) }; showDeleteDialog = false; selectedIntake = null }) { Text(stringResource(R.string.bp_delete)) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false; selectedIntake = null }) { Text(stringResource(R.string.settings_cancel)) } }
        )
    } else if (showDeleteDialog) {
        DeleteOldRecordsDialog(
            onDismiss = { showDeleteDialog = false },
            onDeleteBefore = { date -> viewModel.deleteBeforeDate(date); showDeleteDialog = false }
        )
    }

    if (showStartPicker) {
        DateTimePickerDialog(
            initialDateTime = startDateTime ?: Calendar.getInstance(),
            onDateTimeSelected = { startDateTime = it; showStartPicker = false },
            onDismiss = { showStartPicker = false }
        )
    }

    if (showEndPicker) {
        DateTimePickerDialog(
            initialDateTime = endDateTime ?: Calendar.getInstance(),
            onDateTimeSelected = { endDateTime = it; showEndPicker = false },
            onDismiss = { showEndPicker = false }
        )
    }
}

@Composable
fun MedicationIntakeCard(
    intake: MedicationIntake,
    onToggleTaken: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (intake.isTaken) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(intake.medicationName, style = MaterialTheme.typography.titleMedium)
                Text("${stringResource(R.string.med_dosage)}: ${intake.dosage}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                
                Spacer(Modifier.height(4.dp))
                
                Text(
                    text = "${stringResource(R.string.med_scheduled)}: ${DateUtils.formatShortDateTime(intake.scheduledTime)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                if (intake.isTaken && intake.takenTime != null) {
                    Text(
                        text = "${stringResource(R.string.med_taken)}: ${DateUtils.formatShortDateTime(intake.takenTime)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = stringResource(R.string.med_not_taken),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = intake.isTaken,
                    onCheckedChange = { onToggleTaken() }
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
