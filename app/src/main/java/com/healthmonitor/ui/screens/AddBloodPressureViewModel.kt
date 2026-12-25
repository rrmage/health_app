package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.BloodPressureDao
import com.healthmonitor.data.model.BloodPressureMeasurement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddBloodPressureViewModel(
    private val bloodPressureDao: BloodPressureDao
) : ViewModel() {

    sealed class UiState {
        object Success : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Success)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun saveMeasurement(systolic: Int, diastolic: Int, pulse: Int, note: String, medicationNote: String, timestamp: Long) {
        if (systolic <= 0 || diastolic <= 0 || pulse <= 0) {
            _uiState.value = UiState.Error("Please enter valid values")
            return
        }
        if (systolic > 250 || diastolic > 150 || pulse > 200) {
            _uiState.value = UiState.Error("Please enter realistic values")
            return
        }

        viewModelScope.launch {
            try {
                val measurement = BloodPressureMeasurement(
                    systolic = systolic,
                    diastolic = diastolic,
                    pulse = pulse,
                    timestamp = timestamp,
                    note = note,
                    medicationNote = medicationNote
                )
                bloodPressureDao.insert(measurement)
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save: ${e.message}")
            }
        }
    }
}
