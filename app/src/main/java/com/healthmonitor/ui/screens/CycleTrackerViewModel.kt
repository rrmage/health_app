package com.healthmonitor.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.CycleForecast
import com.healthmonitor.data.local.CycleForecastCalculator
import com.healthmonitor.data.local.CycleRecordDao
import com.healthmonitor.data.local.ForecastConfidence
import com.healthmonitor.data.model.CycleRecord
import com.healthmonitor.data.repository.HealthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class CycleTrackerViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    // --- UI state ---
    var selectedYearMonth by mutableStateOf(LocalDate.now())
        private set
    var cycleRecords by mutableStateOf(emptyList<CycleRecord>())
        private set
    var allCycleRecords by mutableStateOf(emptyList<CycleRecord>())
        private set
    var forecast by mutableStateOf<CycleForecast?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    // --- Temp state for open cycle ---
    var openCycleStartEpochDay by mutableStateOf<Long?>(null)
        private set

    init {
        loadRecords()
        loadAllRecords()
        recomputeForecast()
    }

    fun loadRecords() {
        viewModelScope.launch {
            isLoading = true
            try {
                val records = repository.getCycleRecordsInRangeSync(
                    LocalDate.of(selectedYearMonth.year, selectedYearMonth.month, 1).toEpochDay(),
                    LocalDate.of(selectedYearMonth.year, selectedYearMonth.month, selectedYearMonth.lengthOfMonth()).toEpochDay()
                )
                cycleRecords = records.sortedBy { it.startEpochDay }

                // Find open cycle
                openCycleStartEpochDay = records
                    .filter { it.endEpochDay == null }
                    .maxByOrNull { it.startEpochDay }?.startEpochDay

                recomputeForecast()
            } finally {
                isLoading = false
            }
        }
    }

    fun loadAllRecords() {
        viewModelScope.launch {
            val records = repository.getCycleRecordsInRangeSync(
                0L,
                LocalDate.now().toEpochDay()
            )
            allCycleRecords = records.sortedByDescending { it.startEpochDay }
        }
    }

    fun recomputeForecast() {
        viewModelScope.launch {
            val allRecords = repository.getCycleRecordsInRangeSync(
                LocalDate.of(2000, 1, 1).toEpochDay(),
                LocalDate.now().toEpochDay()
            )
            val f = CycleForecastCalculator.calculate(allRecords)
            forecast = f
        }
    }

    fun previousMonth() {
        selectedYearMonth = selectedYearMonth.minusMonths(1)
        loadRecords()
    }

    fun nextMonth() {
        selectedYearMonth = selectedYearMonth.plusMonths(1)
        loadRecords()
    }

    fun getRecordsForDay(day: Int): List<CycleRecord> {
        val targetEpochDay = LocalDate.of(selectedYearMonth.year, selectedYearMonth.month, day).toEpochDay()
        return cycleRecords.filter { it.startEpochDay == targetEpochDay }
    }

    fun isDayInCycle(day: Int): Boolean {
        val target = LocalDate.of(selectedYearMonth.year, selectedYearMonth.month, day)
        return cycleRecords.any { cr ->
            val start = LocalDate.ofEpochDay(cr.startEpochDay)
            val end = cr.endEpochDay?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now()
            !target.isBefore(start) && !target.isAfter(end)
        }
    }

    fun isDayPredicted(day: Int): Boolean {
        val forecast = this.forecast ?: return false
        val target = LocalDate.of(selectedYearMonth.year, selectedYearMonth.month, day)
        return !target.isBefore(forecast.nextPeriodStart) && !target.isAfter(forecast.predictedPeriodEnd)
    }

    fun startCycleToday() {
        val today = LocalDate.now().toEpochDay()
        viewModelScope.launch {
            repository.insertCycleRecord(
                CycleRecord(startEpochDay = today, endEpochDay = null)
            )
            openCycleStartEpochDay = today
            loadRecords()
            loadAllRecords()
            recomputeForecast()
        }
    }

    fun endCycleToday() {
        val today = LocalDate.now().toEpochDay()
        openCycleStartEpochDay?.let { openStart ->
            viewModelScope.launch {
                val records = repository.getCycleRecordsInRangeSync(openStart, today)
                val openRecord = records.find { it.endEpochDay == null && it.startEpochDay == openStart }
                openRecord?.let { record ->
                    repository.updateCycleRecord(record.copy(endEpochDay = today))
                }
                openCycleStartEpochDay = null
                loadRecords()
                loadAllRecords()
                recomputeForecast()
            }
        }
    }

    fun updateCycleRecord(record: CycleRecord) {
        viewModelScope.launch {
            repository.updateCycleRecord(record)
            loadRecords()
            loadAllRecords()
            recomputeForecast()
        }
    }

    fun insertCycleRecord(record: CycleRecord) {
        viewModelScope.launch {
            repository.insertCycleRecord(record)
            loadRecords()
            loadAllRecords()
            recomputeForecast()
        }
    }

    fun deleteCycleRecord(record: CycleRecord) {
        viewModelScope.launch {
            repository.deleteCycleRecord(record)
            loadRecords()
            loadAllRecords()
            recomputeForecast()
        }
    }
}