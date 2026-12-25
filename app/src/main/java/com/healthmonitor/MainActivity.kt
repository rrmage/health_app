package com.healthmonitor

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.rememberNavController
import com.healthmonitor.data.local.AppDatabase
import com.healthmonitor.ui.navigation.AppNavGraph
import com.healthmonitor.ui.theme.HealthMonitorTheme
import com.healthmonitor.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var database: AppDatabase
    private lateinit var appSettingsViewModel: AppSettingsViewModel

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            android.util.Log.d("MainActivity", "Notification permission granted")
        } else {
            android.util.Log.w("MainActivity", "Notification permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    android.util.Log.d("MainActivity", "Notification permission already granted")
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }

        database = AppDatabase.getDatabase(application)
        appSettingsViewModel = AppSettingsViewModel(database.settingsDao())

        setContent {
            val themeMode by appSettingsViewModel.themeMode.collectAsState()
            val backgroundMode by appSettingsViewModel.backgroundMode.collectAsState()
            val languageCode by appSettingsViewModel.languageCode.collectAsState()
            val notificationSoundUri by appSettingsViewModel.notificationSoundUri.collectAsState()

            HealthMonitorTheme(
                themeMode = themeMode,
                backgroundMode = backgroundMode,
                languageCode = languageCode
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavGraph(
                        navController = navController,
                        database = database
                    )
                }
            }
        }
    }
}

class AppSettingsViewModel(
    private val settingsDao: com.healthmonitor.data.local.SettingsDao
) : ViewModel() {

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _backgroundMode = MutableStateFlow("GRADIENT_BLUE_PURPLE")
    val backgroundMode: StateFlow<String> = _backgroundMode.asStateFlow()

    private val _languageCode = MutableStateFlow(getSystemLanguageCode())
    val languageCode: StateFlow<String> = _languageCode.asStateFlow()

    private val _notificationSoundUri = MutableStateFlow("default")
    val notificationSoundUri: StateFlow<String> = _notificationSoundUri.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            try {
                var settings = settingsDao.getSettingsSync()
                if (settings == null) {
                    settingsDao.insert(com.healthmonitor.data.model.AppSettings())
                    settings = settingsDao.getSettingsSync()
                }

                if (settings != null) {
                    _themeMode.value = runCatching { ThemeMode.valueOf(settings.themeMode) }.getOrDefault(ThemeMode.SYSTEM)
                    _backgroundMode.value = settings.backgroundMode
                    _languageCode.value = if (settings.languageCode == "system") getSystemLanguageCode() else settings.languageCode
                    _notificationSoundUri.value = settings.notificationSoundUri
                }

                settingsDao.getSettings().collect { s ->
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
