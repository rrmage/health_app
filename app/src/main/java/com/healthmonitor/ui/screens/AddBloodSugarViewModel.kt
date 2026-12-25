package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.BloodSugarDao
import com.healthmonitor.data.model.BloodSugarMeasurement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddBloodSugarViewModel(
    private val bloodSugarDao: BloodSugarDao
) : ViewModel() {

    sealed class UiState {
        object Success : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Success)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun saveMeasurement(glucoseLevel: Double, measurementType: String, note: String, medicationNote: String, foodNote: String, breadUnits: Double, timestamp: Long) {
        if (glucoseLevel <= 0 || glucoseLevel > 50) {
            _uiState.value = UiState.Error("Please enter valid glucose level")
            return
        }

        viewModelScope.launch {
            try {
                val measurement = BloodSugarMeasurement(
                    glucoseLevel = glucoseLevel,
                    measurementType = measurementType,
                    timestamp = timestamp,
                    note = note,
                    medicationNote = medicationNote,
                    foodNote = foodNote,
                    breadUnits = breadUnits
                )
                bloodSugarDao.insert(measurement)
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save: ${e.message}")
            }
        }
    }
}
