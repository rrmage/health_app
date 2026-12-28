package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.MedicationIntake
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(val intakes: List<MedicationIntake>) : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadTodayIntakes()
    }

    private fun loadTodayIntakes() {
        viewModelScope.launch {
            try {
                repository.getTodayMedicationIntakes().collect { intakes ->
                    _uiState.value = UiState.Success(intakes)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to load: ${e.message}")
            }
        }
    }

    fun toggleTaken(intake: MedicationIntake) {
        viewModelScope.launch {
            try {
                val updatedIntake = intake.copy(
                    isTaken = !intake.isTaken,
                    takenTime = if (!intake.isTaken) System.currentTimeMillis() else null
                )
                repository.updateMedicationIntake(updatedIntake)

                // Decrease medication stock when marked as taken
                if (updatedIntake.isTaken) {
                    val medication = repository.getMedicationById(intake.medicationId)
                    medication?.let {
                        val updatedMed = it.copy(stockQuantity = (it.stockQuantity - 1).coerceAtLeast(0))
                        repository.updateMedication(updatedMed)
                    }
                } else {
                    // Increase stock if unchecked (undo)
                    val medication = repository.getMedicationById(intake.medicationId)
                    medication?.let {
                        val updatedMed = it.copy(stockQuantity = it.stockQuantity + 1)
                        repository.updateMedication(updatedMed)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to update: ${e.message}")
            }
        }
    }
}
