package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.BloodPressureDao
import com.healthmonitor.data.local.BloodSugarDao
import com.healthmonitor.data.local.MedicationDao
import com.healthmonitor.data.local.UricAcidDao
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.UricAcidMeasurement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val bloodPressureDao: BloodPressureDao,
    private val medicationDao: MedicationDao,
    private val bloodSugarDao: BloodSugarDao,
    private val uricAcidDao: UricAcidDao
) : ViewModel() {

    data class UiState(
        val lastMeasurement: BloodPressureMeasurement? = null,
        val lastSugarMeasurement: BloodSugarMeasurement? = null,
        val lastUricAcidMeasurement: UricAcidMeasurement? = null,
        val lowStockMedications: List<Medication> = emptyList(),
        val purchaseNeededMedications: List<Medication> = emptyList()
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            launch {
                bloodPressureDao.getAllMeasurements().collect { measurements ->
                    _uiState.value = _uiState.value.copy(
                        lastMeasurement = measurements.firstOrNull()
                    )
                }
            }
            launch {
                bloodSugarDao.getAllMeasurements().collect { measurements ->
                    _uiState.value = _uiState.value.copy(
                        lastSugarMeasurement = measurements.firstOrNull()
                    )
                }
            }
            launch {
                uricAcidDao.getAllMeasurements().collect { measurements ->
                    _uiState.value = _uiState.value.copy(
                        lastUricAcidMeasurement = measurements.firstOrNull()
                    )
                }
            }
            launch {
                medicationDao.getLowStockMedications().collect { meds ->
                    _uiState.value = _uiState.value.copy(
                        lowStockMedications = meds
                    )
                }
            }
            launch {
                medicationDao.getMedicationsNeedingPurchase().collect { meds ->
                    _uiState.value = _uiState.value.copy(
                        purchaseNeededMedications = meds
                    )
                }
            }
        }
    }
}
