package com.healthmonitor.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.local.SettingsDao
import com.healthmonitor.data.model.AppSettings
import com.healthmonitor.worker.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsDao: SettingsDao
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Loaded(val settings: AppSettings) : UiState()
        object Saved : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            try {
                settingsDao.getSettings().collect { settings ->
                    if (settings != null) {
                        _uiState.value = UiState.Loaded(settings)
                    } else {
                        val defaultSettings = AppSettings()
                        settingsDao.insert(defaultSettings)
                        _uiState.value = UiState.Loaded(defaultSettings)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to load settings: ${e.message}")
            }
        }
    }

    fun saveSettings(
        context: Context,
        bpReminderEnabled: Boolean,
        bpReminderTimes: List<String>,
        bpMeasurementsPerDay: Int,
        lowStockAlertEnabled: Boolean,
        purchaseReminderEnabled: Boolean,
        themeMode: String,
        backgroundMode: String,
        languageCode: String,
        notificationSoundUri: String,
        sugarReminderEnabled: Boolean,
        sugarReminderTimes: List<String>,
        sugarMeasurementsPerDay: Int
    ) {
        viewModelScope.launch {
            try {
                val currentSettings = settingsDao.getSettingsSync()
                val settings = currentSettings?.copy(
                    bpReminderEnabled = bpReminderEnabled,
                    bpReminderTimes = if (bpReminderEnabled) bpReminderTimes else emptyList(),
                    bpMeasurementsPerDay = bpMeasurementsPerDay,
                    lowStockAlertEnabled = lowStockAlertEnabled,
                    purchaseReminderEnabled = purchaseReminderEnabled,
                    themeMode = themeMode,
                    backgroundMode = backgroundMode,
                    languageCode = languageCode,
                    notificationSoundUri = notificationSoundUri,
                    sugarReminderEnabled = sugarReminderEnabled,
                    sugarReminderTimes = if (sugarReminderEnabled) sugarReminderTimes else emptyList(),
                    sugarMeasurementsPerDay = sugarMeasurementsPerDay
                ) ?: com.healthmonitor.data.model.AppSettings(
                    bpReminderEnabled = bpReminderEnabled,
                    bpReminderTimes = if (bpReminderEnabled) bpReminderTimes else emptyList(),
                    bpMeasurementsPerDay = bpMeasurementsPerDay,
                    lowStockAlertEnabled = lowStockAlertEnabled,
                    purchaseReminderEnabled = purchaseReminderEnabled,
                    themeMode = themeMode,
                    backgroundMode = backgroundMode,
                    languageCode = languageCode,
                    notificationSoundUri = notificationSoundUri,
                    sugarReminderEnabled = sugarReminderEnabled,
                    sugarReminderTimes = if (sugarReminderEnabled) sugarReminderTimes else emptyList(),
                    sugarMeasurementsPerDay = sugarMeasurementsPerDay
                )
                if (currentSettings != null) {
                    settingsDao.update(settings)
                } else {
                    settingsDao.insert(settings)
                }

                // Reschedule BP and Sugar alarms
                AlarmScheduler.cancelBloodPressureAlarm(context)
                AlarmScheduler.cancelBloodSugarAlarm(context)

                if (bpReminderEnabled) {
                    bpReminderTimes.forEach { time ->
                        AlarmScheduler.scheduleBloodPressureAlarm(context, time)
                    }
                }

                if (sugarReminderEnabled) {
                    sugarReminderTimes.forEach { time ->
                        AlarmScheduler.scheduleBloodSugarAlarm(context, time)
                    }
                }

                _uiState.value = UiState.Saved
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save settings: ${e.message}")
            }
        }
    }
}
