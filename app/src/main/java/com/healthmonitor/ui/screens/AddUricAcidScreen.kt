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
fun AddUricAcidScreen(
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AddUricAcidViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var uricAcidLevel by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableStateOf(Calendar.getInstance()) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is AddUricAcidViewModel.UiState.Saved) {
            onSaveClick()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ua_add)) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) } },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.saveMeasurement(
                                uricAcidLevel.toDoubleOrNull() ?: 0.0,
                                note,
                                selectedDateTime.timeInMillis
                            )
                        },
                        enabled = uricAcidLevel.isNotEmpty() && uiState !is AddUricAcidViewModel.UiState.Saved
                    ) { Icon(Icons.Default.Save, contentDescription = stringResource(R.string.common_save)) }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uricAcidLevel,
                onValueChange = { uricAcidLevel = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text(stringResource(R.string.ua_level)) },
                placeholder = { Text(stringResource(R.string.ua_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text(stringResource(R.string.ua_normal_range)) }
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Event, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(stringResource(R.string.common_time), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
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
                label = { Text(stringResource(R.string.ua_note)) },
                placeholder = { Text(stringResource(R.string.ua_note_hint)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            if (uiState is AddUricAcidViewModel.UiState.Error) {
                Text((uiState as AddUricAcidViewModel.UiState.Error).message, color = MaterialTheme.colorScheme.error)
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
