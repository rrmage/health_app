package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.BloodPressureMeasurement
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class BloodPressureHistoryViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(val measurements: List<BloodPressureMeasurement>, val isRefreshing: Boolean = false) : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var loadJob: kotlinx.coroutines.Job? = null

    init {
        loadAllMeasurements()
    }

    private fun loadAllMeasurements() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch(CoroutineStart.LAZY) {
            try {
                repository.getAllBloodPressureMeasurements().collect { measurements ->
                    if (isActive) {
                        val current = _uiState.value
                        val refreshing = current is UiState.Success && current.isRefreshing
                        _uiState.value = UiState.Success(measurements, isRefreshing = refreshing)
                    }
                }
            } catch (e: Exception) {
                if (isActive) {
                    _uiState.value = UiState.Error("Failed to load measurements: ${e.message}")
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val current = _uiState.value
            val alreadyRefreshing = current is UiState.Success && current.isRefreshing
            if (alreadyRefreshing) return@launch

            _uiState.value = UiState.Success(
                measurements = if (current is UiState.Success) current.measurements else emptyList(),
                isRefreshing = true
            )

            // Small delay so the user sees the loading indicator
            kotlinx.coroutines.delay(TimeUnit.MILLISECONDS, 400)

            loadAllMeasurements()
        }
    }

    fun searchByDateRange(startDate: Long, endDate: Long) {
        viewModelScope.launch {
            try {
                val measurements = repository.getBloodPressureMeasurementsByDateRange(startDate, endDate)
                _uiState.value = UiState.Success(measurements)
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Search failed: ${e.message}")
            }
        }
    }

    fun deleteMeasurement(measurement: BloodPressureMeasurement) {
        viewModelScope.launch {
            repository.deleteBloodPressureMeasurement(measurement)
        }
    }

    fun deleteBeforeDate(beforeDate: Long) {
        viewModelScope.launch {
            repository.deleteBloodPressureBeforeDate(beforeDate)
        }
    }
}
