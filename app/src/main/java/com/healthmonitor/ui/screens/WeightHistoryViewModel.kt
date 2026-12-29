package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.model.WeightMeasurement
import com.healthmonitor.data.repository.HealthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeightHistoryViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(val measurements: List<WeightMeasurement>) : UiState()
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
                repository.getAllWeightMeasurements().collect { measurements ->
                    _uiState.value = UiState.Success(measurements)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Failed to load weight measurements")
            }
        }
    }

    fun deleteMeasurement(measurement: WeightMeasurement) {
        viewModelScope.launch {
            repository.deleteWeightMeasurement(measurement)
        }
    }
}
