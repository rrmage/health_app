package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppSettingsViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _backgroundMode = MutableStateFlow("GRADIENT_BLUE_PURPLE")
    val backgroundMode: StateFlow<String> = _backgroundMode.asStateFlow()

    private val _languageCode = MutableStateFlow("system")
    val languageCode: StateFlow<String> = _languageCode.asStateFlow()

    private val _notificationSoundUri = MutableStateFlow("default")
    val notificationSoundUri: StateFlow<String> = _notificationSoundUri.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            try {
                var settings = repository.getSettingsSync()
                if (settings == null) {
                    repository.insertSettings(com.healthmonitor.data.model.AppSettings())
                    settings = repository.getSettingsSync()
                }

                if (settings != null) {
                    _themeMode.value = runCatching { ThemeMode.valueOf(settings.themeMode) }.getOrDefault(ThemeMode.SYSTEM)
                    _backgroundMode.value = settings.backgroundMode
                    _languageCode.value = if (settings.languageCode == "system") getSystemLanguageCode() else settings.languageCode
                    _notificationSoundUri.value = settings.notificationSoundUri
                }

                repository.getSettings().collect { s ->
                    s?.let {
                        _themeMode.value = runCatching { ThemeMode.valueOf(it.themeMode) }.getOrDefault(ThemeMode.SYSTEM)
                        _backgroundMode.value = it.backgroundMode
                        _languageCode.value = if (it.languageCode == "system") getSystemLanguageCode() else it.languageCode
                        _notificationSoundUri.value = it.notificationSoundUri
                    }
                }
            } catch (e: Exception) {
                _themeMode.value = ThemeMode.SYSTEM
                _backgroundMode.value = "GRADIENT_BLUE_PURPLE"
                _languageCode.value = getSystemLanguageCode()
            }
        }
    }

    private fun getSystemLanguageCode(): String {
        val systemLang = java.util.Locale.getDefault().language
        return when {
            systemLang.startsWith("ru") -> "ru"
            systemLang.startsWith("uk") -> "uk"
            systemLang.startsWith("zh") -> "zh"
            systemLang.startsWith("ko") -> "ko"
            else -> "en"
        }
    }
}