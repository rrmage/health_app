package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    data class UiState(
        val lastMeasurement: BloodPressureMeasurement? = null,
        val lastSugarMeasurement: BloodSugarMeasurement? = null,
        val lastUricAcidMeasurement: UricAcidMeasurement? = null,
        val lastWeightMeasurement: WeightMeasurement? = null,
        val lastTemperatureMeasurement: BodyTemperatureMeasurement? = null,
        val lastBloodOxygenMeasurement: BloodOxygenMeasurement? = null,
        val lastCholesterolMeasurement: CholesterolMeasurement? = null,
        val lowStockMedications: List<Medication> = emptyList(),
        val purchaseNeededMedications: List<Medication> = emptyList()
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    val cycleTrackerEnabled: StateFlow<Boolean> =
        repository.getCycleTrackerEnabled().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            false
        )

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            launch {
                repository.getAllBloodPressureMeasurements().collect { measurements ->
                    _uiState.value = _uiState.value.copy(
                        lastMeasurement = measurements.firstOrNull()
                    )
                }
            }
            launch {
                repository.getAllBloodSugarMeasurements().collect { measurements ->
                    _uiState.value = _uiState.value.copy(
                        lastSugarMeasurement = measurements.firstOrNull()
                    )
                }
            }
            launch {
                repository.getAllUricAcidMeasurements().collect { measurements ->
                    _uiState.value = _uiState.value.copy(
                        lastUricAcidMeasurement = measurements.firstOrNull()
                    )
                }
            }
            launch {
                repository.getAllWeightMeasurements().collect { measurements ->
                    _uiState.value = _uiState.value.copy(
                        lastWeightMeasurement = measurements.firstOrNull()
                    )
                }
            }
            launch {
                repository.getAllBodyTemperatureMeasurements().collect { measurements ->
                    _uiState.value = _uiState.value.copy(
                        lastTemperatureMeasurement = measurements.firstOrNull()
                    )
                }
            }
            launch {
                repository.getAllBloodOxygenMeasurements().collect { measurements ->
                    _uiState.value = _uiState.value.copy(
                        lastBloodOxygenMeasurement = measurements.firstOrNull()
                    )
                }
            }
            launch {
                repository.getAllCholesterolMeasurements().collect { measurements ->
                    _uiState.value = _uiState.value.copy(
                        lastCholesterolMeasurement = measurements.firstOrNull()
                    )
                }
            }
            launch {
                repository.getLowStockMedications().collect { meds ->
                    _uiState.value = _uiState.value.copy(
                        lowStockMedications = meds
                    )
                }
            }
            launch {
                repository.getMedicationsNeedingPurchase().collect { meds ->
                    _uiState.value = _uiState.value.copy(
                        purchaseNeededMedications = meds
                    )
                }
            }
        }
    }
}
