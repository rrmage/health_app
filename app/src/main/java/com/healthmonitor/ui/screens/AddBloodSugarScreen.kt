package com.healthmonitor.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.ui.components.DateTimePickerDialog
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBloodSugarScreen(
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AddBloodSugarViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var glucoseLevel by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("fasting") }
    var note by remember { mutableStateOf("") }
    var medicationNote by remember { mutableStateOf("") }
    var foodNote by remember { mutableStateOf("") }
    var breadUnits by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableStateOf(Calendar.getInstance()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val measurementTypes = listOf(
        "fasting" to stringResource(R.string.bs_fasting),
        "before_meal" to stringResource(R.string.bs_before_meal),
        "after_meal" to stringResource(R.string.bs_after_meal),
        "random" to stringResource(R.string.bs_random)
    )

    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(uiState) {
        if (uiState is AddBloodSugarViewModel.UiState.Saved) {
            com.healthmonitor.widget.HealthSummaryWidgetProvider.refreshAll(context)
            onSaveClick()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.bs_add)) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) } },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.saveMeasurement(
                                glucoseLevel.toDoubleOrNull() ?: 0.0,
                                selectedType,
                                note,
                                medicationNote,
                                foodNote,
                                breadUnits.toDoubleOrNull() ?: 0.0,
                                selectedDateTime.timeInMillis
                            )
                        },
                        enabled = glucoseLevel.isNotEmpty() && uiState !is AddBloodSugarViewModel.UiState.Saved
                    ) { Icon(Icons.Default.Save, contentDescription = stringResource(R.string.common_save)) }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = glucoseLevel,
                onValueChange = { glucoseLevel = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text(stringResource(R.string.bs_glucose_level)) },
                placeholder = { Text(stringResource(R.string.bs_glucose_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text(stringResource(R.string.bs_normal_range)) }
            )

            Text(stringResource(R.string.bs_measurement_type), style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                measurementTypes.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (type, label) ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Divider()
            Text(stringResource(R.string.bs_add_medications_food), style = MaterialTheme.typography.titleMedium)
            
            OutlinedTextField(
                value = medicationNote,
                onValueChange = { medicationNote = it },
                label = { Text(stringResource(R.string.bs_add_tablets_insulin)) },
                placeholder = { Text(stringResource(R.string.bs_add_tablets_insulin_hint)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            OutlinedTextField(
                value = foodNote,
                onValueChange = { foodNote = it },
                label = { Text(stringResource(R.string.bs_add_food_eaten)) },
                placeholder = { Text(stringResource(R.string.bs_add_food_eaten_hint)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            OutlinedTextField(
                value = breadUnits,
                onValueChange = { breadUnits = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text(stringResource(R.string.bs_add_bread_units)) },
                placeholder = { Text(stringResource(R.string.bs_add_bread_units_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text(stringResource(R.string.bs_add_carbohydrate_units)) }
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Event, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(stringResource(R.string.bp_measurement_time), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Text(
                        SimpleDateFormat("MMMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(selectedDateTime.timeInMillis)),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(stringResource(R.string.common_tap_to_change), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.bs_note)) },
                placeholder = { Text(stringResource(R.string.bs_note_hint)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            if (uiState is AddBloodSugarViewModel.UiState.Error) {
                Text((uiState as AddBloodSugarViewModel.UiState.Error).message, color = MaterialTheme.colorScheme.error)
            }
        }
    }
    
    if (showDatePicker) {
        DateTimePickerDialog(
            initialDateTime = selectedDateTime,
            onDateTimeSelected = { selectedDateTime = it; showDatePicker = false },
            onDismiss = { showDatePicker = false }
        )
    }
}
