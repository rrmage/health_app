package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.MedicationIntake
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
class MedicationIntakeHistoryViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(val intakes: List<MedicationIntake>, val isRefreshing: Boolean = false) : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var loadJob: kotlinx.coroutines.Job? = null

    init {
        loadAllIntakes()
    }

    private fun loadAllIntakes() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch(CoroutineStart.LAZY) {
            try {
                repository.getAllMedicationIntakes().collect { intakes ->
                    if (isActive) {
                        val current = _uiState.value
                        val refreshing = current is UiState.Success && current.isRefreshing
                        _uiState.value = UiState.Success(intakes, isRefreshing = refreshing)
                    }
                }
            } catch (e: Exception) {
                if (isActive) {
                    _uiState.value = UiState.Error("Failed to load history: ${e.message}")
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
                intakes = if (current is UiState.Success) current.intakes else emptyList(),
                isRefreshing = true
            )

            kotlinx.coroutines.delay(TimeUnit.MILLISECONDS, 400)

            loadAllIntakes()
        }
    }

    fun searchByDateRange(startDate: Long, endDate: Long) {
        viewModelScope.launch {
            try {
                repository.getMedicationIntakesByDateRange(startDate, endDate).collect { intakes ->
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
            repository.updateMedicationIntake(updated)
        }
    }

    fun deleteIntake(intake: MedicationIntake) {
        viewModelScope.launch {
            repository.deleteMedicationIntake(intake)
        }
    }

    fun deleteBeforeDate(beforeDate: Long) {
        viewModelScope.launch {
            repository.deleteOldMedicationIntakes(beforeDate)
        }
    }

    fun resetSearch() {
        loadAllIntakes()
    }
}
