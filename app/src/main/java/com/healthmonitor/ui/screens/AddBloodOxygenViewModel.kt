package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.ui.utils.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddBloodOxygenViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Idle : UiState()
        object Saved : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun validate(spo2Percent: Int?, pulse: Int?): ValidationResult {
        if (spo2Percent == null || spo2Percent < 50 || spo2Percent > 100) {
            return ValidationResult(false, "SpO2 must be between 50 and 100%")
        }
        if (pulse != null && pulse != 0 && (pulse < 30 || pulse > 250)) {
            return ValidationResult(false, "Pulse must be between 30 and 250 bpm")
        }
        return ValidationResult(true)
    }

    fun saveMeasurement(spo2Percent: Int?, pulse: Int?, note: String, timestamp: Long) {
        val validation = validate(spo2Percent, pulse)
        if (!validation.isValid) {
            _uiState.value = UiState.Error(validation.errorMessage)
            return
        }

        viewModelScope.launch {
            try {
                repository.insertBloodOxygenMeasurement(
                    BloodOxygenMeasurement(
                        spo2Percent = spo2Percent!!,
                        pulse = pulse ?: 0,
                        timestamp = timestamp,
                        note = note.trim()
                    )
                )
                _uiState.value = UiState.Saved
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save: ${e.message}")
            }
        }
    }
}
