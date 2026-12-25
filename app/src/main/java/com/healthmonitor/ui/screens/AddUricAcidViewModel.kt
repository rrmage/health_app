package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.UricAcidDao
import com.healthmonitor.data.model.UricAcidMeasurement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddUricAcidViewModel(
    private val uricAcidDao: UricAcidDao
) : ViewModel() {

    sealed class UiState {
        object Success : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Success)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun saveMeasurement(uricAcidLevel: Double, note: String, timestamp: Long) {
        if (uricAcidLevel <= 0 || uricAcidLevel > 2000.0) {
            _uiState.value = UiState.Error("Please enter a valid uric acid level")
            return
        }

        viewModelScope.launch {
            try {
                val measurement = UricAcidMeasurement(
                    uricAcidLevel = uricAcidLevel,
                    timestamp = timestamp,
                    note = note
                )
                uricAcidDao.insert(measurement)
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save: ${e.message}")
            }
        }
    }
}
