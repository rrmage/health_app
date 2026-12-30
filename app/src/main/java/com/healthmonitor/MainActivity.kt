package com.healthmonitor

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.healthmonitor.security.AppLockPreferences
import com.healthmonitor.ui.navigation.AppNavGraph
import com.healthmonitor.ui.screens.AppLockScreen
import com.healthmonitor.ui.screens.AppSettingsViewModel
import com.healthmonitor.ui.theme.HealthMonitorTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var isUnlocked by mutableStateOf(false)
    private var pendingStartRoute by mutableStateOf<String?>(null)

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
        enableEdgeToEdge()

        isUnlocked = !AppLockPreferences.isLockEnabled(this)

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

        pendingStartRoute = intent?.getStringExtra("start_route")

        setContent {
            val appSettingsViewModel: AppSettingsViewModel = hiltViewModel()
            val themeMode by appSettingsViewModel.themeMode.collectAsState()
            val backgroundMode by appSettingsViewModel.backgroundMode.collectAsState()
            val languageCode by appSettingsViewModel.languageCode.collectAsState()

            HealthMonitorTheme(
                themeMode = themeMode,
                backgroundMode = backgroundMode,
                languageCode = languageCode
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isUnlocked && AppLockPreferences.isLockEnabled(this)) {
                        AppLockScreen(
                            onUnlocked = { isUnlocked = true },
                            onForgotPin = { isUnlocked = true }
                        )
                    } else {
                        val navController = rememberNavController()
                        LaunchedEffect(pendingStartRoute) {
                            val route = pendingStartRoute
                            if (!route.isNullOrBlank()) {
                                navController.navigate(route)
                                pendingStartRoute = null
                            }
                        }
                        AppNavGraph(
                            navController = navController
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val route = intent.getStringExtra("start_route")
        if (!route.isNullOrBlank()) {
            pendingStartRoute = route
        }
    }

    override fun onStop() {
        super.onStop()
        if (AppLockPreferences.isLockEnabled(this)) {
            isUnlocked = false
        }
    }
}
