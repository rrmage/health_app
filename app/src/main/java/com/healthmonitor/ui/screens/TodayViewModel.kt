package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.MedicationDao
import com.healthmonitor.data.local.MedicationIntakeDao
import com.healthmonitor.data.model.MedicationIntake
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TodayViewModel(
    private val medicationDao: MedicationDao,
    private val intakeDao: MedicationIntakeDao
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
                intakeDao.getTodayIntakes().collect { intakes ->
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
                intakeDao.update(updatedIntake)

                // Decrease medication stock when marked as taken
                if (updatedIntake.isTaken) {
                    val medication = medicationDao.getMedicationById(intake.medicationId)
                    medication?.let {
                        val updatedMed = it.copy(stockQuantity = (it.stockQuantity - 1).coerceAtLeast(0))
                        medicationDao.update(updatedMed)
                    }
                } else {
                    // Increase stock if unchecked (undo)
                    val medication = medicationDao.getMedicationById(intake.medicationId)
                    medication?.let {
                        val updatedMed = it.copy(stockQuantity = it.stockQuantity + 1)
                        medicationDao.update(updatedMed)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to update: ${e.message}")
            }
        }
    }
}
