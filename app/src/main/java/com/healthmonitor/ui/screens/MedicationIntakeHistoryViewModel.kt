package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.MedicationIntakeDao
import com.healthmonitor.data.model.MedicationIntake
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MedicationIntakeHistoryViewModel(
    private val medicationIntakeDao: MedicationIntakeDao
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(val intakes: List<MedicationIntake>) : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadAllIntakes()
    }

    private fun loadAllIntakes() {
        viewModelScope.launch {
            try {
                medicationIntakeDao.getAllIntakes().collect { intakes ->
                    _uiState.value = UiState.Success(intakes)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to load history: ${e.message}")
            }
        }
    }

    fun searchByDateRange(startDate: Long, endDate: Long) {
        viewModelScope.launch {
            try {
                medicationIntakeDao.getIntakesByDateRange(startDate, endDate).collect { intakes ->
                    _uiState.value = UiState.Success(intakes)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Search failed: ${e.message}")
            }
        }
    }

    fun toggleIntake(intake: MedicationIntake) {
        viewModelScope.launch {
            val updated = intake.copy(
                isTaken = !intake.isTaken,
                takenTime = if (!intake.isTaken) System.currentTimeMillis() else null
            )
            medicationIntakeDao.update(updated)
        }
    }

    fun deleteIntake(intake: MedicationIntake) {
        viewModelScope.launch {
            medicationIntakeDao.delete(intake)
        }
    }

    fun deleteBeforeDate(beforeDate: Long) {
        viewModelScope.launch {
            medicationIntakeDao.deleteOld(beforeDate)
        }
    }

    fun resetSearch() {
        loadAllIntakes()
    }
}
