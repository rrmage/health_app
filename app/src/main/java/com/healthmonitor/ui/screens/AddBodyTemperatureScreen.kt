package com.healthmonitor.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.ui.components.DateTimePickerDialog
import com.healthmonitor.widget.HealthSummaryWidgetProvider
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBodyTemperatureScreen(
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AddBodyTemperatureViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var temperature by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableStateOf(Calendar.getInstance()) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is AddBodyTemperatureViewModel.UiState.Saved) {
            HealthSummaryWidgetProvider.refreshAll(context)
            onSaveClick()
        }
    }

    val parsedTemperature = temperature.replace(',', '.').toDoubleOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.temperature_add)) },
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
                value = temperature,
                onValueChange = { input -> temperature = input.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                label = { Text(stringResource(R.string.temperature_level_label)) },
                placeholder = { Text(stringResource(R.string.temperature_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                supportingText = { Text(stringResource(R.string.temperature_normal_range)) },
                modifier = Modifier.fillMaxWidth()
            )

            DateTimeCard(
                dateTimeMillis = selectedDateTime.timeInMillis,
                onClick = { showDatePicker = true }
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.temperature_note_label)) },
                placeholder = { Text(stringResource(R.string.temperature_note_hint)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            if (uiState is AddBodyTemperatureViewModel.UiState.Error) {
                Text(
                    text = (uiState as AddBodyTemperatureViewModel.UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    viewModel.saveMeasurement(parsedTemperature, note, selectedDateTime.timeInMillis)
                },
                enabled = parsedTemperature != null && uiState !is AddBodyTemperatureViewModel.UiState.Saved,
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

@Composable
internal fun DateTimeCard(
    dateTimeMillis: Long,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Event, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(
                    stringResource(R.string.common_time),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                SimpleDateFormat("MMMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(dateTimeMillis)),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                stringResource(R.string.common_tap_to_change),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}
