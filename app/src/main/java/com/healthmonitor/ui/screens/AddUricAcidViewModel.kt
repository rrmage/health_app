package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.ui.utils.ValidationResult
import com.healthmonitor.ui.utils.Validator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddUricAcidViewModel @Inject constructor(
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
    fun validate(uricAcidLevel: Double): ValidationResult {
        return Validator.doubleRange(uricAcidLevel, 0.1, 2000.0, "Uric acid level")
    }

    fun saveMeasurement(uricAcidLevel: Double, note: String, timestamp: Long) {
        val validation = validate(uricAcidLevel)
        if (!validation.isValid) {
            _uiState.value = UiState.Error(validation.errorMessage)
            return
        }

        viewModelScope.launch {
            try {
                val measurement = UricAcidMeasurement(
                    uricAcidLevel = uricAcidLevel,
                    timestamp = timestamp,
                    note = note.trim()
                )
                repository.insertUricAcidMeasurement(measurement)
                _uiState.value = UiState.Saved
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save: ${e.message}")
            }
        }
    }
}
