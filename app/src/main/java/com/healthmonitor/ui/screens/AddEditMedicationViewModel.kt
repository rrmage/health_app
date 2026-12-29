package com.healthmonitor.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.Medication
import com.healthmonitor.ui.utils.ValidationResult
import com.healthmonitor.ui.utils.Validator
import com.healthmonitor.worker.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditMedicationViewModel @Inject constructor(
    private val repository: HealthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    sealed class UiState {
        object Idle : UiState()
        data class Loaded(val medication: Medication) : UiState()
        object Saved : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun loadMedication(id: Long) {
        viewModelScope.launch {
            try {
                val medication = repository.getMedicationById(id)
                if (medication != null) {
                    _uiState.value = UiState.Loaded(medication)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to load medication: ${e.message}")
            }
        }
    }

    /** Validates medication input before saving. Returns the first error, or Success if all valid. */
    fun validate(
        name: String,
        dosage: String,
        timesPerDay: Int,
        stockQuantity: Int,
        minStockThreshold: Int,
        purchaseIntervalDays: Int
    ): ValidationResult {
        return Validator.combine(
            Validator.notBlank(name, "Name"),
            Validator.notBlank(dosage, "Dosage"),
            Validator.intRange(timesPerDay, 1, 24, "Times per day"),
            Validator.intRange(stockQuantity, 0, 10000, "Stock quantity"),
            Validator.intRange(minStockThreshold, 0, 10000, "Minimum stock threshold"),
            Validator.intRange(purchaseIntervalDays, 1, 365, "Purchase interval days")
        )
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
        reminderEnabled: Boolean,
        scheduleType: String = "daily",
        scheduleDaysOfWeek: String = "",
        courseDays: Int = 0
    ) {
        val validation = validate(name, dosage, timesPerDay, stockQuantity, minStockThreshold, purchaseIntervalDays)
        if (!validation.isValid) {
            _uiState.value = UiState.Error(validation.errorMessage)
            return
        }
        if (scheduleType == "weekly" && scheduleDaysOfWeek
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .none { it in 1..7 }
        ) {
            _uiState.value = UiState.Error("Select at least one day of the week")
            return
        }
        if (scheduleType == "course" && courseDays !in 1..365) {
            _uiState.value = UiState.Error("Course duration must be between 1 and 365 days")
            return
        }
        if (reminderEnabled && reminderTimes.any { !AlarmScheduler.isValidTime(it) }) {
            _uiState.value = UiState.Error("Reminder times must use HH:mm format")
            return
        }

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
                        repository.getMedicationById(id)?.lastPurchaseDate ?: System.currentTimeMillis()
                    },
                    purchaseIntervalDays = purchaseIntervalDays,
                    reminderEnabled = reminderEnabled,
                    reminderTimes = if (reminderEnabled) reminderTimes else emptyList(),
                    scheduleType = scheduleType,
                    scheduleDaysOfWeek = if (scheduleType == "weekly") scheduleDaysOfWeek else "",
                    courseDays = if (scheduleType == "course") courseDays else 0
                )
                // Room assigns a generated id for new medications; use it for the alarm
                // and intake records instead of the transient id = 0.
                val savedId = repository.insertMedication(medication).let { insertedId ->
                    if (insertedId > 0L) insertedId else id
                }
                val savedMedication = medication.copy(id = savedId)

                // Schedule (or cancel, when reminders are disabled) alarms for the saved id.
                AlarmScheduler.scheduleMedicationAlarm(context, savedMedication)

                _uiState.value = UiState.Saved
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save: ${e.message}")
            }
        }
    }
}
