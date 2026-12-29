package com.healthmonitor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.ui.components.DateTimePickerDialog
import com.healthmonitor.widget.HealthSummaryWidgetProvider
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBloodOxygenScreen(
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AddBloodOxygenViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var spo2 by remember { mutableStateOf("") }
    var pulse by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableStateOf(Calendar.getInstance()) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is AddBloodOxygenViewModel.UiState.Saved) {
            HealthSummaryWidgetProvider.refreshAll(context)
            onSaveClick()
        }
    }

    val parsedSpo2 = spo2.toIntOrNull()
    val parsedPulse = pulse.toIntOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.oxygen_add)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = spo2,
                onValueChange = { input -> spo2 = input.filter { it.isDigit() }.take(3) },
                label = { Text(stringResource(R.string.oxygen_level_label)) },
                placeholder = { Text(stringResource(R.string.oxygen_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                supportingText = { Text(stringResource(R.string.oxygen_normal_range)) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = pulse,
                onValueChange = { input -> pulse = input.filter { it.isDigit() }.take(3) },
                label = { Text(stringResource(R.string.oxygen_pulse_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            DateTimeCard(
                dateTimeMillis = selectedDateTime.timeInMillis,
                onClick = { showDatePicker = true }
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.oxygen_note_label)) },
                placeholder = { Text(stringResource(R.string.oxygen_note_hint)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            if (uiState is AddBloodOxygenViewModel.UiState.Error) {
                Text(
                    text = (uiState as AddBloodOxygenViewModel.UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    viewModel.saveMeasurement(parsedSpo2, parsedPulse, note, selectedDateTime.timeInMillis)
                },
                enabled = parsedSpo2 != null && uiState !is AddBloodOxygenViewModel.UiState.Saved,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.common_save))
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
