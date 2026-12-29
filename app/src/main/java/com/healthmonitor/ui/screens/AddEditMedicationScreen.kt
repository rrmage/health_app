package com.healthmonitor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.data.model.Medication

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMedicationScreen(
    medicationId: Long?,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AddEditMedicationViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var timesPerDay by remember { mutableStateOf("1") }
    var stockQuantity by remember { mutableStateOf("30") }
    var minStockThreshold by remember { mutableStateOf("5") }
    var purchaseIntervalDays by remember { mutableStateOf("30") }
    var reminderTimes by remember { mutableStateOf(listOf("08:00")) }
    var reminderEnabled by remember { mutableStateOf(true) }
    var scheduleType by remember { mutableStateOf("daily") }
    var selectedDaysOfWeek by remember { mutableStateOf(setOf<Int>()) }
    var courseDays by remember { mutableStateOf("7") }

    LaunchedEffect(Unit) {
        if (medicationId != null) viewModel.loadMedication(medicationId)
    }

    LaunchedEffect(uiState) {
        if (uiState is AddEditMedicationViewModel.UiState.Saved) {
            onSaveClick()
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is AddEditMedicationViewModel.UiState.Loaded && medicationId != null) {
            val med = (uiState as AddEditMedicationViewModel.UiState.Loaded).medication
            name = med.name; dosage = med.dosage; timesPerDay = med.timesPerDay.toString()
            stockQuantity = med.stockQuantity.toString(); minStockThreshold = med.minStockThreshold.toString()
            purchaseIntervalDays = med.purchaseIntervalDays.toString()
            reminderTimes = if (med.reminderTimes.isNotEmpty()) med.reminderTimes else listOf("08:00")
            reminderEnabled = med.reminderEnabled
            scheduleType = med.scheduleType.ifBlank { "daily" }
            selectedDaysOfWeek = med.scheduleDaysOfWeek
                .split(",")
                .mapNotNull { it.toIntOrNull() }
                .toSet()
            courseDays = if (med.courseDays > 0) med.courseDays.toString() else "7"
        }
    }

    LaunchedEffect(timesPerDay.toIntOrNull() ?: 1) {
        val count = timesPerDay.toIntOrNull() ?: 1
        if (reminderTimes.size < count) {
            reminderTimes = reminderTimes + List(count - reminderTimes.size) { "08:00" }
        } else if (reminderTimes.size > count) {
            reminderTimes = reminderTimes.take(count)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (medicationId == null) stringResource(R.string.med_add) else stringResource(R.string.med_edit)) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) } },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.saveMedication(
                                medicationId ?: 0, name, dosage,
                                timesPerDay.toIntOrNull() ?: 1,
                                stockQuantity.toIntOrNull() ?: 0,
                                minStockThreshold.toIntOrNull() ?: 5,
                                purchaseIntervalDays.toIntOrNull() ?: 30,
                                reminderTimes,
                                reminderEnabled,
                                scheduleType,
                                selectedDaysOfWeek.sorted().joinToString(","),
                                courseDays.toIntOrNull() ?: 0
                            )
                        },
                        enabled = name.isNotBlank() && dosage.isNotBlank() && uiState !is AddEditMedicationViewModel.UiState.Saved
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
                value = name, onValueChange = { name = it },
                label = { Text(stringResource(R.string.med_name)) },
                placeholder = { Text(stringResource(R.string.med_name_hint)) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = dosage, onValueChange = { dosage = it },
                label = { Text(stringResource(R.string.med_dosage)) },
                placeholder = { Text(stringResource(R.string.med_dosage_hint)) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = timesPerDay,
                onValueChange = { timesPerDay = it.filter { c -> c.isDigit() } },
                label = { Text(stringResource(R.string.med_times_per_day)) },
                placeholder = { Text("1") },
                supportingText = { Text(stringResource(R.string.settings_how_many)) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Divider()
            Text(stringResource(R.string.med_stock), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = stockQuantity, onValueChange = { stockQuantity = it.filter { c -> c.isDigit() } },
                label = { Text(stringResource(R.string.med_current_stock)) },
                placeholder = { Text("30") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = minStockThreshold, onValueChange = { minStockThreshold = it.filter { c -> c.isDigit() } },
                label = { Text(stringResource(R.string.med_low_threshold)) },
                placeholder = { Text("5") },
                supportingText = { Text(stringResource(R.string.med_alert_below)) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = purchaseIntervalDays, onValueChange = { purchaseIntervalDays = it.filter { c -> c.isDigit() } },
                label = { Text(stringResource(R.string.med_purchase_interval)) },
                placeholder = { Text("30") },
                supportingText = { Text(stringResource(R.string.med_reminder_when)) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Divider()
            Text(stringResource(R.string.med_schedule_title), style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = scheduleType == "daily",
                    onClick = { scheduleType = "daily" },
                    label = { Text(stringResource(R.string.med_schedule_daily), style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = scheduleType == "every_other_day",
                    onClick = { scheduleType = "every_other_day" },
                    label = { Text(stringResource(R.string.med_schedule_every_other_day), style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = scheduleType == "weekly",
                    onClick = { scheduleType = "weekly" },
                    label = { Text(stringResource(R.string.med_schedule_weekly), style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = scheduleType == "course",
                    onClick = { scheduleType = "course" },
                    label = { Text(stringResource(R.string.med_schedule_course), style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f)
                )
            }
            if (scheduleType == "weekly") {
                Text(stringResource(R.string.med_schedule_days_of_week), style = MaterialTheme.typography.bodyMedium)
                // Calendar.DAY_OF_WEEK: 1=Sun, 2=Mon, ..., 7=Sat
                val dayItems = listOf(
                    2 to R.string.day_mon,
                    3 to R.string.day_tue,
                    4 to R.string.day_wed,
                    5 to R.string.day_thu,
                    6 to R.string.day_fri,
                    7 to R.string.day_sat,
                    1 to R.string.day_sun
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    dayItems.forEach { (dow, labelRes) ->
                        val isSelected = selectedDaysOfWeek.contains(dow)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedDaysOfWeek = if (isSelected) selectedDaysOfWeek - dow else selectedDaysOfWeek + dow
                            },
                            label = { Text(stringResource(labelRes), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            if (scheduleType == "course") {
                OutlinedTextField(
                    value = courseDays,
                    onValueChange = { courseDays = it.filter { c -> c.isDigit() } },
                    label = { Text(stringResource(R.string.med_schedule_course_days)) },
                    placeholder = { Text("7") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            Divider()
            Text(stringResource(R.string.med_reminders), style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.med_enable_reminders))
                Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
            }
            if (reminderEnabled) {
                Text(stringResource(R.string.settings_set_times, reminderTimes.size), style = MaterialTheme.typography.bodyMedium)
                reminderTimes.forEachIndexed { index, time ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = time,
                            onValueChange = { newValue ->
                                reminderTimes = reminderTimes.toMutableList().apply {
                                    set(index, newValue)
                                }
                            },
                            label = { Text(stringResource(R.string.med_reminder_time, index + 1)) },
                            placeholder = { Text("08:00") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        if (reminderTimes.size > 1) {
                            IconButton(onClick = {
                                reminderTimes = reminderTimes.toMutableList().apply { removeAt(index) }
                            }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_remove))
                            }
                        }
                    }
                }
            }
            if (uiState is AddEditMedicationViewModel.UiState.Error) {
                Text((uiState as AddEditMedicationViewModel.UiState.Error).message, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
