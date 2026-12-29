package com.healthmonitor.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.Medication
import com.healthmonitor.worker.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MedicationsViewModel @Inject constructor(
    private val repository: HealthRepository,
    @ApplicationContext private val context: Context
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
                repository.getAllMedications().collect { medications ->
                    _uiState.value = UiState.Success(medications)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to load medications: ${e.message}")
            }
        }
    }

    fun deleteMedication(medication: Medication) {
        viewModelScope.launch {
            repository.deleteMedication(medication)
            AlarmScheduler.cancelMedicationAlarm(context, medication.id)
        }
    }
}
