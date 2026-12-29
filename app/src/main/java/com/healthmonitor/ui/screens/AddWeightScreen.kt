package com.healthmonitor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWeightScreen(
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AddWeightViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val lastHeightCm by viewModel.lastHeightCm.collectAsState()

    var weightKg by remember { mutableStateOf("") }
    var heightCm by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    LaunchedEffect(lastHeightCm) {
        if (heightCm.isBlank() && lastHeightCm > 0.0) {
            heightCm = if (lastHeightCm % 1.0 == 0.0) lastHeightCm.toInt().toString() else lastHeightCm.toString()
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(uiState) {
        if (uiState is AddWeightViewModel.UiState.Saved) {
            com.healthmonitor.widget.HealthSummaryWidgetProvider.refreshAll(context)
            onSaveClick()
        }
    }

    val parsedWeight = weightKg.replace(',', '.').toDoubleOrNull()
    val parsedHeight = heightCm.replace(',', '.').toDoubleOrNull() ?: 0.0
    val liveBmi = if (parsedWeight != null && parsedWeight > 0 && parsedHeight > 0) {
        parsedWeight / ((parsedHeight / 100.0) * (parsedHeight / 100.0))
    } else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.weight_title)) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = weightKg,
                onValueChange = { weightKg = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                label = { Text(stringResource(R.string.weight_kg_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = heightCm,
                onValueChange = { heightCm = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                label = { Text(stringResource(R.string.weight_height_cm_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (liveBmi > 0.0) {
                Text(
                    text = stringResource(R.string.weight_bmi_label, String.format(Locale.US, "%.1f", liveBmi)),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.weight_note_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            if (uiState is AddWeightViewModel.UiState.Error) {
                Text(
                    text = (uiState as AddWeightViewModel.UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(
                onClick = { viewModel.saveWeight(parsedWeight, parsedHeight, note) },
                enabled = parsedWeight != null && uiState !is AddWeightViewModel.UiState.Saved,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.common_save))
            }
        }
    }
}
