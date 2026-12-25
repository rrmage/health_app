package com.healthmonitor.ui.screens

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
import com.healthmonitor.data.model.Medication
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationsScreen(
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    onEditClick: (Medication) -> Unit,
    viewModel: MedicationsViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.med_title)) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) } }
            )
        },
        floatingActionButton = { FloatingActionButton(onClick = onAddClick) { Icon(Icons.Default.Add, contentDescription = stringResource(R.string.common_add)) } }
    ) { paddingValues ->
        when (val state = uiState) {
            is MedicationsViewModel.UiState.Loading -> {
                Box(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            is MedicationsViewModel.UiState.Success -> {
                if (state.medications.isEmpty()) {
                    Box(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Medication, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(16.dp))
                            Text(stringResource(R.string.med_no_data), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    LazyColumn(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.medications, key = { it.id }) { medication ->
                            MedicationCard(medication, { onEditClick(medication) }, { viewModel.deleteMedication(medication) })
                        }
                    }
                }
            }
            is MedicationsViewModel.UiState.Error -> {
                Box(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentAlignment = Alignment.Center) { Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
fun MedicationCard(medication: Medication, onEditClick: () -> Unit, onDeleteClick: () -> Unit) {
    val isLowStock = medication.stockQuantity < medication.minStockThreshold
    val daysSincePurchase = ((System.currentTimeMillis() - medication.lastPurchaseDate) / (1000 * 60 * 60 * 24)).toInt()
    val daysUntilPurchaseNeeded = medication.purchaseIntervalDays - daysSincePurchase

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (isLowStock) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(medication.name, style = MaterialTheme.typography.titleMedium, color = if (isLowStock) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                Row {
                    IconButton(onClick = onEditClick) { Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.common_edit)) }
                    IconButton(onClick = onDeleteClick) { Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.common_delete)) }
                }
            }
            Text("${stringResource(R.string.med_dosage)}: ${medication.dosage} • ${medication.timesPerDay}x/${stringResource(R.string.settings_measurements_per_day)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(stringResource(R.string.med_in_stock), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${medication.stockQuantity} ${stringResource(R.string.med_remaining)}", style = MaterialTheme.typography.bodyLarge, color = if (isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.med_purchase_in), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(if (daysUntilPurchaseNeeded > 0) "$daysUntilPurchaseNeeded ${stringResource(R.string.bp_days)}" else stringResource(R.string.med_time_to_buy), style = MaterialTheme.typography.bodyLarge, color = if (daysUntilPurchaseNeeded <= 7 && daysUntilPurchaseNeeded > 0) MaterialTheme.colorScheme.error else if (daysUntilPurchaseNeeded <= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (medication.reminderTimes.isNotEmpty()) {
                val timesText = medication.reminderTimes.joinToString(", ")
                Text("${stringResource(R.string.med_reminders)}: $timesText", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
