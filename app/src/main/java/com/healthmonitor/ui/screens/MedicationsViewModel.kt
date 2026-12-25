package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.MedicationDao
import com.healthmonitor.data.model.Medication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MedicationsViewModel(
    private val medicationDao: MedicationDao
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(val medications: List<Medication>) : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadMedications()
    }

    private fun loadMedications() {
        viewModelScope.launch {
            try {
                medicationDao.getAllMedications().collect { medications ->
                    _uiState.value = UiState.Success(medications)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to load medications: ${e.message}")
            }
        }
    }

    fun deleteMedication(medication: Medication) {
        viewModelScope.launch {
            medicationDao.delete(medication)
        }
    }
}
