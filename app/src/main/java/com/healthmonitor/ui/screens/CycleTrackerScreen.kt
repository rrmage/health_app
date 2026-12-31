package com.healthmonitor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.healthmonitor.R
import com.healthmonitor.data.model.CycleRecord
import com.healthmonitor.data.local.CycleForecast
import com.healthmonitor.data.local.CycleForecastCalculator
import com.healthmonitor.data.local.ForecastConfidence
import com.healthmonitor.ui.theme.CycleColor
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
private fun ForecastItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleTrackerScreen(
    onBackClick: () -> Unit,
    viewModel: CycleTrackerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isLoading = viewModel.isLoading
    val selectedYearMonth = viewModel.selectedYearMonth
    val cycleRecords = viewModel.cycleRecords
    val allCycleRecords = viewModel.allCycleRecords
    val forecast = viewModel.forecast
    val openCycleStartEpochDay = viewModel.openCycleStartEpochDay

    // --- Edit dialog state ---
    var showEditDialog by remember { mutableStateOf(false) }
    var recordBeingEdited by remember { mutableStateOf<CycleRecord?>(null) }
    var editStartDate by remember { mutableStateOf<LocalDate?>(null) }
    var editEndDate by remember { mutableStateOf<LocalDate?>(null) }
    var editFlowIntensity by remember { mutableStateOf<String?>(null) }
    var editNotes by remember { mutableStateOf("") }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    fun closeEditDialog() {
        showEditDialog = false
        recordBeingEdited = null
        editStartDate = null
        editEndDate = null
        editFlowIntensity = null
        editNotes = ""
        showStartPicker = false
        showEndPicker = false
    }

    fun openEditDialog(record: CycleRecord?, clickedDate: LocalDate) {
        recordBeingEdited = record
        if (record != null) {
            editStartDate = LocalDate.ofEpochDay(record.startEpochDay)
            editEndDate = record.endEpochDay?.let { LocalDate.ofEpochDay(it) }
            editFlowIntensity = record.flowIntensity
            editNotes = record.notes ?: ""
        } else {
            editStartDate = clickedDate
            editEndDate = null
            editFlowIntensity = null
            editNotes = ""
        }
        showEditDialog = true
    }

    val daysInMonth = selectedYearMonth.lengthOfMonth()
    val firstDayOfMonth = LocalDate.of(selectedYearMonth.year, selectedYearMonth.month, 1)
    val firstDayWeekDay = firstDayOfMonth.dayOfWeek.value

    Column(
        modifier = Modifier.fillMaxSize()
            .padding(PaddingValues(16.dp))
    ) {
        TopAppBar(
            title = { Text(stringResource(R.string.cycle_tracker_title)) },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                }
            }
        )

        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = innerPadding.calculateStartPadding(LocalLayoutDirection.current),
                        top = 8.dp,
                        end = innerPadding.calculateEndPadding(LocalLayoutDirection.current),
                        bottom = innerPadding.calculateBottomPadding()
                    )
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.previousMonth() },
                        enabled = selectedYearMonth.isAfter(LocalDate.now().minusYears(2))
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = null)
                    }
                    Text(
                        text = "${selectedYearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${selectedYearMonth.year}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(
                        onClick = { viewModel.nextMonth() }
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    repeat(7) { i ->
                        val dayOfWeek = DayOfWeek.of(((firstDayWeekDay - 1 + i) % 7) + 1)
                        Text(
                            text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 4.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

val weeks = (daysInMonth + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (w in 0 until weeks) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (d in 0..6) {
                                val day = w * 7 + d + 1
                                if (day in 1..daysInMonth) {
                                    val clickedDate = LocalDate.of(selectedYearMonth.year, selectedYearMonth.month, day)
                                    val isToday = clickedDate == LocalDate.now()
                                    val dayRecords = viewModel.getRecordsForDay(day)
                                    val isCycleDay = viewModel.isDayInCycle(day)
                                    val isPredicted = viewModel.isDayPredicted(day)
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clickable {
                                                val existingRecord = cycleRecords.find { cr ->
                                                    cr.startEpochDay == clickedDate.toEpochDay() ||
                                                        (cr.endEpochDay != null && cr.endEpochDay == clickedDate.toEpochDay())
                                                }
                                                openEditDialog(existingRecord, clickedDate)
                                            },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isPredicted) CycleColor.copy(alpha = 0.15f)
                                            else if (isCycleDay) CycleColor.copy(alpha = 0.25f)
                                            else if (isToday) MaterialTheme.colorScheme.surfaceVariant
                                            else MaterialTheme.colorScheme.background
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = day.toString(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            dayRecords.forEach { cr ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .background(CycleColor, CircleShape)
                                                )
                                            }
                                            if (isPredicted && dayRecords.isEmpty()) {
                                                Text(
                                                    text = "•",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = CycleColor.copy(alpha = 0.5f)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.startCycleToday() },
                        enabled = openCycleStartEpochDay == null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.cycle_action_start_today))
                    }
                    Button(
                        onClick = { viewModel.endCycleToday() },
                        enabled = openCycleStartEpochDay != null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.cycle_action_end_today))
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (forecast != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.cycle_forecast_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = when (forecast.confidence) {
                                        ForecastConfidence.HIGH -> stringResource(R.string.cycle_confidence_high)
                                        ForecastConfidence.MEDIUM -> stringResource(R.string.cycle_confidence_medium)
                                        ForecastConfidence.LOW -> stringResource(R.string.cycle_confidence_low)
                                        else -> stringResource(R.string.cycle_confidence_low)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                ForecastItem(
                                    label = stringResource(R.string.cycle_forecast_next_start),
                                    value = forecast.nextPeriodStart.format(DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault()))
                                )
                                ForecastItem(
                                    label = stringResource(R.string.cycle_forecast_cycle_length),
                                    value = forecast.averageCycleDays.toString()
                                )
                                ForecastItem(
                                    label = stringResource(R.string.cycle_forecast_period_length),
                                    value = forecast.averagePeriodDays.toString()
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                ForecastItem(
                                    label = stringResource(R.string.cycle_forecast_ovulation),
                                    value = forecast.estimatedOvulationDay.format(DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault()))
                                )
                                ForecastItem(
                                    label = stringResource(R.string.cycle_forecast_fertile_window),
                                    value = forecast.fertileWindowStart.format(DateTimeFormatter.ofPattern("dd.MM", Locale.getDefault())) + " – " + forecast.fertileWindowEnd.format(DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault())))
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.cycle_forecast_disclaimer),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                                maxLines = 2
                            )
                        }
                    }
                }

                if (isLoading) {
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                // --- All records list ---
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.cycle_records_list_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${cycleRecords.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    if (allCycleRecords.isEmpty()) {
                        Text(
                            text = stringResource(R.string.cycle_records_list_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            allCycleRecords.forEachIndexed { index, record ->
                                RecordItem(
                                    record = record,
                                    onEdit = { openEditDialog(record, LocalDate.ofEpochDay(record.startEpochDay)) },
                                    onDelete = { viewModel.deleteCycleRecord(record) }
                                )
                                if (index < allCycleRecords.lastIndex) {
                                    Divider(modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Edit / Create dialog ---
    if (showEditDialog) {
        val start = editStartDate
        val end = editEndDate
        val endBeforeStart = end != null && start != null && end < start
        AlertDialog(
            onDismissRequest = { closeEditDialog() },
            title = {
                if (recordBeingEdited == null) {
                    Text(stringResource(R.string.cycle_dialog_new_record))
                } else {
                    Text(stringResource(R.string.cycle_dialog_edit_record))
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.cycle_dialog_start_date),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    Text(
                        text = editStartDate?.format(DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault())) ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { showStartPicker = true }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { editStartDate = editStartDate?.minusDays(1) }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = null)
                    }
                    IconButton(onClick = { editStartDate = editStartDate?.plusDays(1) }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.cycle_dialog_end_date),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    Text(
                        text = editEndDate?.format(DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault()))
                            ?: stringResource(R.string.cycle_dialog_open),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { showEndPicker = true }
                    )
                }
                if (editEndDate == null) {
                    TextButton(onClick = { showEndPicker = true }) {
                        Text(stringResource(R.string.cycle_action_set_end_date))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { editEndDate = editEndDate?.minusDays(1) }, enabled = editEndDate != null) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = null)
                    }
                    IconButton(onClick = { editEndDate = editEndDate?.plusDays(1) }, enabled = editEndDate != null) {
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
TextButton(onClick = { editEndDate = null }, enabled = editEndDate != null) {
    Text(stringResource(R.string.cycle_dialog_clear_end))
}
                }
                    // Flow intensity
                    Text(
                        text = stringResource(R.string.cycle_dialog_flow_intensity),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val intensities = listOf("LIGHT" to R.string.cycle_flow_light, "MEDIUM" to R.string.cycle_flow_medium, "HEAVY" to R.string.cycle_flow_heavy)
                        intensities.forEachIndexed { index, (value, stringRes) ->
                            val isSelected = editFlowIntensity == value
                            Button(
                                onClick = { editFlowIntensity = value },
                                enabled = true,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) CycleColor else MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Text(
                                    text = stringResource(stringRes),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            if (index < intensities.lastIndex) Spacer(Modifier.width(4.dp))
                        }
                    }

                    // Notes
                    OutlinedTextField(
                        value = editNotes,
                        onValueChange = { editNotes = it },
                        label = { Text(stringResource(R.string.cycle_dialog_notes)) },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Delete button (only when editing existing record)
                    if (recordBeingEdited != null) {
                        Button(
                            onClick = {
                                viewModel.deleteCycleRecord(recordBeingEdited!!)
                                closeEditDialog()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(stringResource(R.string.common_delete))
                        }
                    }

                    // Validation error
                    if (endBeforeStart) {
                        Text(
                            text = stringResource(R.string.cycle_dialog_error_end_before_start),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editStartDate != null && !endBeforeStart) {
                            val newRecord = CycleRecord(
                                id = recordBeingEdited?.id ?: 0,
                                startEpochDay = editStartDate!!.toEpochDay(),
                                endEpochDay = editEndDate?.toEpochDay(),
                                flowIntensity = editFlowIntensity,
                                symptoms = null,
                                notes = editNotes.takeIf { it.isNotEmpty() },
                                createdAt = recordBeingEdited?.createdAt ?: System.currentTimeMillis()
                            )
                            if (recordBeingEdited == null) {
                                viewModel.insertCycleRecord(newRecord)
                            } else {
                                viewModel.updateCycleRecord(newRecord)
                            }
                            closeEditDialog()
                        }
                    },
                    enabled = editStartDate != null && !endBeforeStart
                ) {
                    Text(stringResource(R.string.common_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { closeEditDialog() }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )

        if (showStartPicker) {
            val initial = editStartDate?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
            val state = rememberDatePickerState(initialSelectedDateMillis = initial)
            DatePickerDialog(
                onDismissRequest = { showStartPicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        state.selectedDateMillis?.let { ms ->
                            editStartDate = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()
                        }
                        showStartPicker = false
                    }) { Text(stringResource(R.string.common_save)) }
                },
                dismissButton = {
                    TextButton(onClick = { showStartPicker = false }) {
                        Text(stringResource(R.string.common_cancel))
                    }
                }
            ) {
                DatePicker(state = state)
            }
        }

        if (showEndPicker) {
            val initial = editEndDate?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
            val state = rememberDatePickerState(initialSelectedDateMillis = initial)
            DatePickerDialog(
                onDismissRequest = { showEndPicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        state.selectedDateMillis?.let { ms ->
                            editEndDate = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()
                        }
                        showEndPicker = false
                    }) { Text(stringResource(R.string.common_save)) }
                },
                dismissButton = {
                    TextButton(onClick = { showEndPicker = false }) {
                        Text(stringResource(R.string.common_cancel))
                    }
                }
            ) {
                DatePicker(state = state)
            }
        }
}
}

@Composable
private fun RecordItem(
    record: CycleRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val startDateText = LocalDate.ofEpochDay(record.startEpochDay)
            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault()))
        val endText = record.endEpochDay?.let {
            LocalDate.ofEpochDay(it)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault()))
        } ?: stringResource(R.string.cycle_dialog_open)
        Text(
            text = stringResource(R.string.cycle_record_range, startDateText, endText),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        val durationText = record.endEpochDay?.let {
            val days = it - record.startEpochDay + 1
            "$days ${stringResource(R.string.cycle_forecast_days)}"
        }
        val intensityText = when (record.flowIntensity) {
            "LIGHT" -> stringResource(R.string.cycle_flow_light)
            "MEDIUM" -> stringResource(R.string.cycle_flow_medium)
            "HEAVY" -> stringResource(R.string.cycle_flow_heavy)
            else -> record.flowIntensity
        }
        val detail = buildList {
            if (!durationText.isNullOrEmpty()) add(durationText)
            if (!intensityText.isNullOrEmpty()) add(intensityText)
        }
        if (detail.isNotEmpty()) {
            Text(
                text = detail.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (record.endEpochDay == null) {
                TextButton(onClick = onEdit) {
                    Text(stringResource(R.string.cycle_action_set_end_date))
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.common_edit))
            }
            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.common_delete))
            }
        }
    }
}

