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
fun AddCholesterolScreen(
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AddCholesterolViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var total by remember { mutableStateOf("") }
    var ldl by remember { mutableStateOf("") }
    var hdl by remember { mutableStateOf("") }
    var triglycerides by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableStateOf(Calendar.getInstance()) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is AddCholesterolViewModel.UiState.Saved) {
            HealthSummaryWidgetProvider.refreshAll(context)
            onSaveClick()
        }
    }

    val decimalFilter: (String) -> String = { input ->
        input.filter { c -> c.isDigit() || c == '.' || c == ',' }
    }
    val parsedTotal = total.replace(',', '.').toDoubleOrNull()
    val parsedLdl = ldl.replace(',', '.').toDoubleOrNull()
    val parsedHdl = hdl.replace(',', '.').toDoubleOrNull()
    val parsedTriglycerides = triglycerides.replace(',', '.').toDoubleOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.cholesterol_add)) },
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
                value = total,
                onValueChange = { total = decimalFilter(it) },
                label = { Text(stringResource(R.string.cholesterol_total_label)) },
                placeholder = { Text(stringResource(R.string.cholesterol_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                supportingText = { Text(stringResource(R.string.cholesterol_normal_range)) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ldl,
                onValueChange = { ldl = decimalFilter(it) },
                label = { Text(stringResource(R.string.cholesterol_ldl_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = hdl,
                onValueChange = { hdl = decimalFilter(it) },
                label = { Text(stringResource(R.string.cholesterol_hdl_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = triglycerides,
                onValueChange = { triglycerides = decimalFilter(it) },
                label = { Text(stringResource(R.string.cholesterol_triglycerides_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
                label = { Text(stringResource(R.string.cholesterol_note_label)) },
                placeholder = { Text(stringResource(R.string.cholesterol_note_hint)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            if (uiState is AddCholesterolViewModel.UiState.Error) {
                Text(
                    text = (uiState as AddCholesterolViewModel.UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    viewModel.saveMeasurement(
                        parsedTotal,
                        parsedLdl,
                        parsedHdl,
                        parsedTriglycerides,
                        note,
                        selectedDateTime.timeInMillis
                    )
                },
                enabled = parsedTotal != null && uiState !is AddCholesterolViewModel.UiState.Saved,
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
