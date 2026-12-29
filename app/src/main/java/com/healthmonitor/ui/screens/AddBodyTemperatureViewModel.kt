package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.ui.utils.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddBodyTemperatureViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Idle : UiState()
        object Saved : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun validate(temperatureC: Double?): ValidationResult {
        if (temperatureC == null || temperatureC < 30.0 || temperatureC > 45.0) {
            return ValidationResult(false, "Temperature must be between 30.0 and 45.0 °C")
        }
        return ValidationResult(true)
    }

    fun saveMeasurement(temperatureC: Double?, note: String, timestamp: Long) {
        val validation = validate(temperatureC)
        if (!validation.isValid) {
            _uiState.value = UiState.Error(validation.errorMessage)
            return
        }

        viewModelScope.launch {
            try {
                repository.insertBodyTemperatureMeasurement(
                    BodyTemperatureMeasurement(
                        temperatureC = temperatureC!!,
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
