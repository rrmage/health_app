package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.UricAcidDao
import com.healthmonitor.data.model.UricAcidMeasurement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UricAcidHistoryViewModel(
    private val uricAcidDao: UricAcidDao
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(val measurements: List<UricAcidMeasurement>) : UiState()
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
                uricAcidDao.getAllMeasurements().collect { measurements ->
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
                val measurements = uricAcidDao.getMeasurementsByDateRangeSync(startDate, endDate)
                _uiState.value = UiState.Success(measurements)
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Search failed: ${e.message}")
            }
        }
    }

    fun deleteMeasurement(measurement: UricAcidMeasurement) {
        viewModelScope.launch {
            uricAcidDao.delete(measurement)
        }
    }

    fun deleteBeforeDate(beforeDate: Long) {
        viewModelScope.launch {
            uricAcidDao.deleteBeforeDate(beforeDate)
        }
    }

    fun resetSearch() {
        loadAllMeasurements()
    }
}
