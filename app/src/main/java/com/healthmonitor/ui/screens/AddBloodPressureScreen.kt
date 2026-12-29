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
fun AddBloodPressureScreen(
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AddBloodPressureViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var systolic by remember { mutableStateOf("") }
    var diastolic by remember { mutableStateOf("") }
    var pulse by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var medicationNote by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableStateOf(Calendar.getInstance()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(uiState) {
        if (uiState is AddBloodPressureViewModel.UiState.Saved) {
            com.healthmonitor.widget.HealthSummaryWidgetProvider.refreshAll(context)
            onSaveClick()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.bp_add)) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) } },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.saveMeasurement(
                                systolic.toIntOrNull() ?: 0,
                                diastolic.toIntOrNull() ?: 0,
                                pulse.toIntOrNull() ?: 0,
                                note,
                                medicationNote,
                                selectedDateTime.timeInMillis
                            )
                        },
                        enabled = systolic.isNotBlank() && diastolic.isNotBlank() && pulse.isNotBlank() &&
                            uiState !is AddBloodPressureViewModel.UiState.Saved
                    ) { Icon(Icons.Default.Save, contentDescription = stringResource(R.string.common_save)) }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(value = systolic, onValueChange = { systolic = it }, label = { Text(stringResource(R.string.bp_systolic)) }, placeholder = { Text("120") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = diastolic, onValueChange = { diastolic = it }, label = { Text(stringResource(R.string.bp_diastolic)) }, placeholder = { Text("80") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = pulse, onValueChange = { pulse = it }, label = { Text(stringResource(R.string.bp_pulse)) }, placeholder = { Text("72") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
            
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
            
            val morningLabel = stringResource(R.string.bp_preset_morning)
            val eveningLabel = stringResource(R.string.bp_preset_evening)
            val exerciseLabel = stringResource(R.string.bp_preset_after_exercise)
            val beforeBedLabel = stringResource(R.string.bp_preset_before_bed)
            val presets = listOf(morningLabel, eveningLabel, exerciseLabel, beforeBedLabel)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.bp_quick_presets_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.take(2).forEach { preset ->
                        FilterChip(
                            selected = note == preset,
                            onClick = { note = if (note == preset) "" else preset },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.drop(2).forEach { preset ->
                        FilterChip(
                            selected = note == preset,
                            onClick = { note = if (note == preset) "" else preset },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text(stringResource(R.string.bp_note)) }, placeholder = { Text(stringResource(R.string.bp_note_hint)) }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            OutlinedTextField(value = medicationNote, onValueChange = { medicationNote = it }, label = { Text(stringResource(R.string.bp_add_medication_taken)) }, placeholder = { Text(stringResource(R.string.bp_add_medication_taken_hint)) }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            
            if (uiState is AddBloodPressureViewModel.UiState.Error) {
                Text((uiState as AddBloodPressureViewModel.UiState.Error).message, color = MaterialTheme.colorScheme.error)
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
