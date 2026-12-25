package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.BloodPressureDao
import com.healthmonitor.data.model.BloodPressureMeasurement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BloodPressureHistoryViewModel(
    private val bloodPressureDao: BloodPressureDao
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(val measurements: List<BloodPressureMeasurement>) : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadAllMeasurements()
    }

    private fun loadAllMeasurements() {
        viewModelScope.launch {
            try {
                bloodPressureDao.getAllMeasurements().collect { measurements ->
                    _uiState.value = UiState.Success(measurements)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to load measurements: ${e.message}")
            }
        }
    }

    fun searchByDateRange(startDate: Long, endDate: Long) {
        viewModelScope.launch {
            try {
                val measurements = bloodPressureDao.getMeasurementsByDateRangeSync(startDate, endDate)
                _uiState.value = UiState.Success(measurements)
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Search failed: ${e.message}")
            }
        }
    }

    fun deleteMeasurement(measurement: BloodPressureMeasurement) {
        viewModelScope.launch {
            bloodPressureDao.delete(measurement)
        }
    }

    fun deleteBeforeDate(beforeDate: Long) {
        viewModelScope.launch {
            bloodPressureDao.deleteBeforeDate(beforeDate)
        }
    }
}
