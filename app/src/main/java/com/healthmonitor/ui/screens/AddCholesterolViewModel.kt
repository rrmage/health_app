package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.ui.utils.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddCholesterolViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Idle : UiState()
        object Saved : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun validate(
        totalCholesterol: Double?,
        ldl: Double?,
        hdl: Double?,
        triglycerides: Double?
    ): ValidationResult {
        if (totalCholesterol == null || totalCholesterol < 0.5 || totalCholesterol > 20.0) {
            return ValidationResult(false, "Total cholesterol must be between 0.5 and 20.0 mmol/L")
        }
        val fractions = listOf(ldl, hdl, triglycerides)
        if (fractions.any { it != null && (it < 0.0 || it > 20.0) }) {
            return ValidationResult(false, "Cholesterol values must be between 0 and 20.0 mmol/L")
        }
        return ValidationResult(true)
    }

    fun saveMeasurement(
        totalCholesterol: Double?,
        ldl: Double?,
        hdl: Double?,
        triglycerides: Double?,
        note: String,
        timestamp: Long
    ) {
        val validation = validate(totalCholesterol, ldl, hdl, triglycerides)
        if (!validation.isValid) {
            _uiState.value = UiState.Error(validation.errorMessage)
            return
        }

        viewModelScope.launch {
            try {
                repository.insertCholesterolMeasurement(
                    CholesterolMeasurement(
                        totalCholesterol = totalCholesterol!!,
                        ldl = ldl ?: 0.0,
                        hdl = hdl ?: 0.0,
                        triglycerides = triglycerides ?: 0.0,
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
