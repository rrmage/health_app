package com.healthmonitor.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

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
    val forecast = viewModel.forecast
    val openCycleStartEpochDay = viewModel.openCycleStartEpochDay

    val daysInMonth = selectedYearMonth.lengthOfMonth()
    val firstDayOfMonth = LocalDate.of(selectedYearMonth.year, selectedYearMonth.month, 1)
    val firstDayWeekDay = firstDayOfMonth.dayOfWeek.value

    Column(
        modifier = Modifier.fillMaxSize()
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
            modifier = Modifier.padding(16.dp)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
                        text = selectedYearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) +
                            " ",
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(
                        onClick = { viewModel.nextMonth() }
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }

                Spacer(Modifier.height(16.dp))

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

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(daysInMonth) { dayIndex ->
                        val day = dayIndex + 1
                        val isToday = LocalDate.of(selectedYearMonth.year, selectedYearMonth.month, day) == LocalDate.now()
                        val dayRecords = viewModel.getRecordsForDay(day)
                        val isCycleDay = viewModel.isDayInCycle(day)
                        val isPredicted = viewModel.isDayPredicted(day)

                        item {
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isPredicted) CycleColor.copy(alpha = 0.15f)
                                    else if (isCycleDay) CycleColor.copy(alpha = 0.25f)
                                    else if (isToday) MaterialTheme.colorScheme.surfaceVariant
                                    else MaterialTheme.colorScheme.background
                                )
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = day.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    dayRecords.forEach { cr ->
                                        Box(
                                            modifier = Modifier.size(6.dp)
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
                        enabled = openCycleStartEpochDay == null
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.cycle_action_start_today))
                    }
                    Button(
                        onClick = { viewModel.endCycleToday() },
                        enabled = openCycleStartEpochDay != null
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
            }
        }
    }
}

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


