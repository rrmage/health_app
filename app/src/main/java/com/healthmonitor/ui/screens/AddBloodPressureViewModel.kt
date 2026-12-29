package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.ui.utils.ValidationResult
import com.healthmonitor.ui.utils.Validator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddBloodPressureViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Idle : UiState()
        object Saved : UiState()
        object Success : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    /** Validates input before saving. Returns the first error, or Success if all valid. */
    fun validate(systolic: Int, diastolic: Int, pulse: Int): ValidationResult {
        return Validator.combine(
            Validator.intRange(systolic, 1, 250, "Systolic"),
            Validator.intRange(diastolic, 1, 150, "Diastolic"),
            Validator.intRange(pulse, 1, 200, "Pulse")
        )
    }

    fun saveMeasurement(systolic: Int, diastolic: Int, pulse: Int, note: String, medicationNote: String, timestamp: Long) {
        val validation = validate(systolic, diastolic, pulse)
        if (!validation.isValid) {
            _uiState.value = UiState.Error(validation.errorMessage)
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
                repository.insertBloodPressureMeasurement(measurement)
                _uiState.value = UiState.Saved
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save: ${e.message}")
            }
        }
    }
}
