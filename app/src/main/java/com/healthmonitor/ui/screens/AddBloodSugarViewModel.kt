package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.ui.utils.ValidationResult
import com.healthmonitor.ui.utils.Validator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddBloodSugarViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Idle : UiState()
        object Saved : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    /** Validates input before saving. Returns the first error, or Success if all valid. */
    fun validate(glucoseLevel: Double, breadUnits: Double): ValidationResult {
        return Validator.combine(
            Validator.doubleRange(glucoseLevel, 0.1, 50.0, "Glucose level"),
            Validator.doubleRange(breadUnits, 0.0, 20.0, "Bread units")
        )
    }

    fun saveMeasurement(glucoseLevel: Double, measurementType: String, note: String, medicationNote: String, foodNote: String, breadUnits: Double, timestamp: Long) {
        val validation = validate(glucoseLevel, breadUnits)
        if (!validation.isValid) {
            _uiState.value = UiState.Error(validation.errorMessage)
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
                repository.insertBloodSugarMeasurement(measurement)
                _uiState.value = UiState.Saved
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save: ${e.message}")
            }
        }
    }
}
