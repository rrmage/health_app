package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.model.WeightMeasurement
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.ui.utils.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddWeightViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Idle : UiState()
        object Saved : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _lastHeightCm = MutableStateFlow(0.0)
    val lastHeightCm: StateFlow<Double> = _lastHeightCm.asStateFlow()

    init {
        viewModelScope.launch {
            val latest = repository.getAllWeightMeasurements().firstOrNull()?.firstOrNull { it.heightCm > 0.0 }
            if (latest != null) {
                _lastHeightCm.value = latest.heightCm
            }
        }
    }

    fun validate(weightKg: Double?, heightCm: Double?): ValidationResult {
        if (weightKg == null || weightKg < 1.0 || weightKg > 500.0) {
            return ValidationResult(false, "Weight must be between 1 and 500 kg")
        }
        if (heightCm != null && heightCm != 0.0 && (heightCm < 30.0 || heightCm > 260.0)) {
            return ValidationResult(false, "Height must be between 30 and 260 cm")
        }
        return ValidationResult(true)
    }

    fun saveWeight(weightKg: Double?, heightCm: Double?, note: String) {
        val validation = validate(weightKg, heightCm)
        if (!validation.isValid) {
            _uiState.value = UiState.Error(validation.errorMessage)
            return
        }

        viewModelScope.launch {
            try {
                val measurement = WeightMeasurement(
                    weightKg = weightKg!!,
                    heightCm = heightCm ?: 0.0,
                    timestamp = System.currentTimeMillis(),
                    note = note.trim()
                )
                repository.insertWeightMeasurement(measurement)
                _uiState.value = UiState.Saved
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save: ${e.message}")
            }
        }
    }
}
