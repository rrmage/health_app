package com.healthmonitor.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.MedicationDao
import com.healthmonitor.data.model.Medication
import com.healthmonitor.worker.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddEditMedicationViewModel(
    private val medicationDao: MedicationDao
) : ViewModel() {

    sealed class UiState {
        object Idle : UiState()
        data class Loaded(val medication: Medication) : UiState()
        object Saved : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    var context: Context? = null

    fun loadMedication(id: Long) {
        viewModelScope.launch {
            try {
                val medication = medicationDao.getMedicationById(id)
                if (medication != null) {
                    _uiState.value = UiState.Loaded(medication)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to load medication: ${e.message}")
            }
        }
    }

    fun saveMedication(
        id: Long,
        name: String,
        dosage: String,
        timesPerDay: Int,
        stockQuantity: Int,
        minStockThreshold: Int,
        purchaseIntervalDays: Int,
        reminderTimes: List<String>,
        reminderEnabled: Boolean
    ) {
        viewModelScope.launch {
            try {
                val medication = Medication(
                    id = id,
                    name = name,
                    dosage = dosage,
                    timesPerDay = timesPerDay,
                    stockQuantity = stockQuantity,
                    minStockThreshold = minStockThreshold,
                    lastPurchaseDate = if (id == 0L) System.currentTimeMillis() else {
                        medicationDao.getMedicationById(id)?.lastPurchaseDate ?: System.currentTimeMillis()
                    },
                    purchaseIntervalDays = purchaseIntervalDays,
                    reminderEnabled = reminderEnabled,
                    reminderTimes = if (reminderEnabled) reminderTimes else emptyList()
                )
                medicationDao.insert(medication)

                // Schedule alarm immediately after saving
                context?.let { ctx ->
                    if (reminderEnabled && reminderTimes.isNotEmpty()) {
                        AlarmScheduler.scheduleMedicationAlarm(ctx, medication)
                        android.util.Log.d("AddEditMedicationViewModel", "Alarm scheduled for ${medication.name}")
                    } else {
                        AlarmScheduler.cancelMedicationAlarm(ctx, medication.id)
                        android.util.Log.d("AddEditMedicationViewModel", "Alarm cancelled for ${medication.name}")
                    }
                }

                _uiState.value = UiState.Saved
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save: ${e.message}")
            }
        }
    }
}
