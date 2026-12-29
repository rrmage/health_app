package com.healthmonitor.ui.screens

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.AppSettings
import com.healthmonitor.worker.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.healthmonitor.ui.theme.ThemeMode
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    // --- Form state (moved from SettingsScreen composable) ---
    var bpReminderEnabled by mutableStateOf(true)
        private set
    var bpReminderTimes by mutableStateOf(listOf("08:00"))
        private set
    var bpMeasurementsPerDay by mutableStateOf("1")
        private set
    var lowStockAlertEnabled by mutableStateOf(true)
        private set
    var purchaseReminderEnabled by mutableStateOf(true)
        private set
    var themeMode by mutableStateOf(ThemeMode.SYSTEM)
        private set
    var backgroundMode by mutableStateOf("GRADIENT_BLUE_PURPLE")
        private set
    var languageCode by mutableStateOf("system")
        private set
    var notificationSoundUri by mutableStateOf("default")
        private set
    var sugarReminderEnabled by mutableStateOf(true)
        private set
    var sugarMeasurementsPerDay by mutableStateOf("1")
        private set
    var sugarReminderTimes by mutableStateOf(listOf("08:00"))
        private set
    // --- Cycle Tracker (StateFlow to observe repo changes in Compose) ---
    private val _cycleTrackerEnabled = MutableStateFlow(false)
    val cycleTrackerEnabled: StateFlow<Boolean> = _cycleTrackerEnabled.asStateFlow()

    fun updateBpReminderEnabled(value: Boolean) { bpReminderEnabled = value }
    fun updateBpReminderTimes(times: List<String>) { bpReminderTimes = times }
    fun updateBpMeasurementsPerDay(value: String) { bpMeasurementsPerDay = value }
    fun updateLowStockAlertEnabled(value: Boolean) { lowStockAlertEnabled = value }
    fun updatePurchaseReminderEnabled(value: Boolean) { purchaseReminderEnabled = value }
    fun updateThemeMode(value: ThemeMode) { themeMode = value }
    fun updateBackgroundMode(value: String) { backgroundMode = value }
    fun updateLanguageCode(value: String) { languageCode = value }
    fun updateNotificationSoundUri(value: String) { notificationSoundUri = value }
    fun updateSugarReminderEnabled(value: Boolean) { sugarReminderEnabled = value }
    fun updateSugarMeasurementsPerDay(value: String) { sugarMeasurementsPerDay = value }
    fun updateSugarReminderTimes(times: List<String>) { sugarReminderTimes = times }
    fun updateCycleTrackerEnabled(value: Boolean) {
        _cycleTrackerEnabled.value = value
        viewModelScope.launch {
            repository.setCycleTrackerEnabled(value)
        }
    }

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
                repository.getSettings().collect { settings ->
                    if (settings != null) {
                        applySettingsToForm(settings)
                        _uiState.value = UiState.Loaded(settings)
                    } else {
                        val defaultSettings = AppSettings()
                        repository.insertSettings(defaultSettings)
                        applySettingsToForm(defaultSettings)
                        _uiState.value = UiState.Loaded(defaultSettings)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to load settings: ${e.message}")
            }
        }
    }

    private fun applySettingsToForm(settings: AppSettings) {
        bpReminderEnabled = settings.bpReminderEnabled
        bpReminderTimes = if (settings.bpReminderTimes.isNotEmpty()) settings.bpReminderTimes else listOf("08:00")
        bpMeasurementsPerDay = settings.bpMeasurementsPerDay.toString()
        lowStockAlertEnabled = settings.lowStockAlertEnabled
        purchaseReminderEnabled = settings.purchaseReminderEnabled
        themeMode = runCatching { ThemeMode.valueOf(settings.themeMode) }.getOrDefault(ThemeMode.SYSTEM)
        backgroundMode = settings.backgroundMode
        languageCode = settings.languageCode
        notificationSoundUri = settings.notificationSoundUri
        sugarReminderEnabled = settings.sugarReminderEnabled
        sugarReminderTimes = if (settings.sugarReminderTimes.isNotEmpty()) settings.sugarReminderTimes else listOf("08:00")
        sugarMeasurementsPerDay = settings.sugarMeasurementsPerDay.toString()
        _cycleTrackerEnabled.value = settings.cycleTrackerEnabled
    }

    fun saveSettings(context: Context) {
        viewModelScope.launch {
            try {
                val currentSettings = repository.getSettingsSync()
                val settings = currentSettings?.copy(
                    bpReminderEnabled = bpReminderEnabled,
                    bpReminderTimes = if (bpReminderEnabled) bpReminderTimes else emptyList(),
                    bpMeasurementsPerDay = bpMeasurementsPerDay.toIntOrNull() ?: 1,
                    lowStockAlertEnabled = lowStockAlertEnabled,
                    purchaseReminderEnabled = purchaseReminderEnabled,
                    themeMode = themeMode.name,
                    backgroundMode = backgroundMode,
                    languageCode = languageCode,
                    notificationSoundUri = notificationSoundUri,
                    sugarReminderEnabled = sugarReminderEnabled,
                    sugarReminderTimes = if (sugarReminderEnabled) sugarReminderTimes else emptyList(),
                    sugarMeasurementsPerDay = sugarMeasurementsPerDay.toIntOrNull() ?: 1,
                    cycleTrackerEnabled = _cycleTrackerEnabled.value
                ) ?: AppSettings(
                    bpReminderEnabled = bpReminderEnabled,
                    bpReminderTimes = if (bpReminderEnabled) bpReminderTimes else emptyList(),
                    bpMeasurementsPerDay = bpMeasurementsPerDay.toIntOrNull() ?: 1,
                    lowStockAlertEnabled = lowStockAlertEnabled,
                    purchaseReminderEnabled = purchaseReminderEnabled,
                    themeMode = themeMode.name,
                    backgroundMode = backgroundMode,
                    languageCode = languageCode,
                    notificationSoundUri = notificationSoundUri,
                    sugarReminderEnabled = sugarReminderEnabled,
                    sugarReminderTimes = if (sugarReminderEnabled) sugarReminderTimes else emptyList(),
                    sugarMeasurementsPerDay = sugarMeasurementsPerDay.toIntOrNull() ?: 1,
                    cycleTrackerEnabled = _cycleTrackerEnabled.value
                )
                if (currentSettings != null) {
                    repository.updateSettings(settings)
                } else {
                    repository.insertSettings(settings)
                }

                // Reschedule BP and Sugar alarms with a distinct alarm id per time slot
                AlarmScheduler.cancelBloodPressureAlarms(context)
                AlarmScheduler.cancelBloodSugarAlarms(context)

                if (bpReminderEnabled) {
                    bpReminderTimes.take(AlarmScheduler.MAX_DAILY_REMINDERS).forEachIndexed { index, time ->
                        AlarmScheduler.scheduleBloodPressureAlarm(
                            context,
                            time,
                            AlarmScheduler.BP_ALARM_BASE_ID + index
                        )
                    }
                }

                if (sugarReminderEnabled) {
                    sugarReminderTimes.take(AlarmScheduler.MAX_DAILY_REMINDERS).forEachIndexed { index, time ->
                        AlarmScheduler.scheduleBloodSugarAlarm(
                            context,
                            time,
                            AlarmScheduler.SUGAR_ALARM_BASE_ID + index
                        )
                    }
                }

                _uiState.value = UiState.Saved
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to save settings: ${e.message}")
            }
        }
    }
}



