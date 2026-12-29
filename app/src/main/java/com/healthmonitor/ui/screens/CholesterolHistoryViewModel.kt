package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.repository.HealthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CholesterolHistoryViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(val measurements: List<CholesterolMeasurement>) : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadMeasurements()
    }

    private fun loadMeasurements() {
        viewModelScope.launch {
            try {
                repository.getAllCholesterolMeasurements().collect { measurements ->
                    _uiState.value = UiState.Success(measurements)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Failed to load cholesterol measurements")
            }
        }
    }

    fun deleteMeasurement(measurement: CholesterolMeasurement) {
        viewModelScope.launch {
            repository.deleteCholesterolMeasurement(measurement)
        }
    }
}
