package com.healthmonitor.ui.screens

import android.content.Context
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.healthmonitor.R
import com.healthmonitor.security.AppLockPreferences

@Composable
fun AppLockScreen(
    onUnlocked: () -> Unit,
    onForgotPin: () -> Unit = {}
) {
    val context = LocalContext.current
    var enteredPin by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val biometricEnabled = remember {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && AppLockPreferences.isBiometricEnabled(context)
    }

    fun triggerBiometric() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            showFrameworkBiometricPrompt(
                context = context,
                title = context.getString(R.string.lock_screen_title),
                subtitle = context.getString(R.string.lock_biometric_subtitle),
                cancelText = context.getString(R.string.settings_cancel),
                onSuccess = onUnlocked
            )
        }
    }

    fun triggerBiometricReset() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            showFrameworkBiometricPrompt(
                context = context,
                title = context.getString(R.string.lock_screen_title),
                subtitle = context.getString(R.string.lock_biometric_subtitle),
                cancelText = context.getString(R.string.settings_cancel),
                onSuccess = {
                    AppLockPreferences.clearPin(context)
                    onForgotPin()
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        if (biometricEnabled) {
            triggerBiometric()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.lock_screen_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (showError) {
                    stringResource(R.string.lock_wrong_pin)
                } else {
                    stringResource(R.string.lock_enter_pin)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (showError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { index ->
                    val filled = index < enteredPin.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (filled) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            if (biometricEnabled) {
                TextButton(onClick = {
                    triggerBiometricReset()
                }) {
                    Text(stringResource(R.string.lock_forgot_pin))
                }
                Spacer(Modifier.height(16.dp))
            }

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        row.forEach { digit ->
                            FilledTonalButton(
                                onClick = {
                                    if (enteredPin.length < 4) {
                                        showError = false
                                        val next = enteredPin + digit
                                        enteredPin = next
                                        if (next.length == 4) {
                                            if (AppLockPreferences.verifyPin(context, next)) {
                                                onUnlocked()
                                            } else {
                                                showError = true
                                                enteredPin = ""
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.size(68.dp),
                                shape = CircleShape
                            ) {
                                Text(digit, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (biometricEnabled) {
                        IconButton(
                            onClick = { triggerBiometric() },
                            modifier = Modifier.size(68.dp)
                        ) {
                            Icon(
                                Icons.Default.Fingerprint,
                                contentDescription = stringResource(R.string.lock_use_biometric),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.size(68.dp))
                    }

                    FilledTonalButton(
                        onClick = {
                            if (enteredPin.length < 4) {
                                showError = false
                                val next = enteredPin + "0"
                                enteredPin = next
                                if (next.length == 4) {
                                    if (AppLockPreferences.verifyPin(context, next)) {
                                        onUnlocked()
                                    } else {
                                        showError = true
                                        enteredPin = ""
                                    }
                                }
                            }
                        },
                        modifier = Modifier.size(68.dp),
                        shape = CircleShape
                    ) {
                        Text("0", style = MaterialTheme.typography.titleLarge)
                    }

                    IconButton(
                        onClick = {
                            if (enteredPin.isNotEmpty()) {
                                enteredPin = enteredPin.dropLast(1)
                                showError = false
                            }
                        },
                        modifier = Modifier.size(68.dp)
                    ) {
                        Icon(
                            Icons.Default.Backspace,
                            contentDescription = null
                        )
                    }
                }
            }
        }
    }
}

@androidx.annotation.RequiresApi(Build.VERSION_CODES.P)
private fun showFrameworkBiometricPrompt(
    context: Context,
    title: String,
    subtitle: String,
    cancelText: String,
    onSuccess: () -> Unit
) {
    try {
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt.Builder(context)
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButton(cancelText, executor) { _, _ -> }
            .build()

        prompt.authenticate(
            CancellationSignal(),
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onSuccess()
                }
            }
        )
    } catch (_: Exception) {
    }
}
