package com.healthmonitor.ui.theme

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import java.util.Locale

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

data class LanguageOption(
    val code: String,
    val name: String,
    val nativeName: String
)

val LanguageOptions = listOf(
    LanguageOption("system", "System", "Системний"),
    LanguageOption("en", "English", "English"),
    LanguageOption("uk", "Ukrainian", "Українська"),
    LanguageOption("zh", "Chinese", "中文"),
    LanguageOption("ko", "Korean", "한국어"),
    LanguageOption("ru", "Russian", "Русский")
)

@Composable
fun HealthMonitorTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    backgroundMode: String = "GRADIENT_BLUE_PURPLE",
    languageCode: String = "system",
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    
    // Apply language
    SideEffect {
        if (languageCode != "system") {
            val locale = Locale(languageCode)
            Locale.setDefault(locale)
            val config = Configuration(context.resources.configuration)
            config.setLocale(locale)
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
        }
    }
    
    val systemDarkTheme = isSystemInDarkTheme()
    
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDarkTheme
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    
    val dynamicColor = themeMode == ThemeMode.SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    
    val colorScheme = when {
        dynamicColor && darkTheme -> dynamicDarkColorScheme(LocalContext.current)
        dynamicColor && !darkTheme -> dynamicLightColorScheme(LocalContext.current)
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    // Get background brush based on selection
    val backgroundBrush = getBackgroundBrush(backgroundMode)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun getBackgroundBrush(backgroundMode: String): Brush {
    val start = androidx.compose.ui.geometry.Offset(0f, 0f)
    val end = androidx.compose.ui.geometry.Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    
    return when (backgroundMode) {
        "GRADIENT_BLUE_PURPLE" -> Brush.linearGradient(
            colors = listOf(Color(0xFF1976D2), Color(0xFF7B1FA2)),
            start = start, end = end
        )
        "GRADIENT_GREEN_TEAL" -> Brush.linearGradient(
            colors = listOf(Color(0xFF388E3C), Color(0xFF00796B)),
            start = start, end = end
        )
        "GRADIENT_SUNSET" -> Brush.linearGradient(
            colors = listOf(Color(0xFFFF6B35), Color(0xFFF7C548)),
            start = start, end = end
        )
        "GRADIENT_OCEAN" -> Brush.linearGradient(
            colors = listOf(Color(0xFF006994), Color(0xFF40A4DF)),
            start = start, end = end
        )
        "GRADIENT_FOREST" -> Brush.linearGradient(
            colors = listOf(Color(0xFF2D5016), Color(0xFF8DB600)),
            start = start, end = end
        )
        "GRADIENT_BERRY" -> Brush.linearGradient(
            colors = listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)),
            start = start, end = end
        )
        "GRADIENT_FIRE" -> Brush.linearGradient(
            colors = listOf(Color(0xFFCB2D3E), Color(0xFFEF473A)),
            start = start, end = end
        )
        "GRADIENT_NIGHT" -> Brush.linearGradient(
            colors = listOf(Color(0xFF0F2027), Color(0xFF2C5364)),
            start = start, end = end
        )
        "SOLID_BLUE" -> Brush.verticalGradient(listOf(Color(0xFF1976D2), Color(0xFF1976D2)))
        "SOLID_GREEN" -> Brush.verticalGradient(listOf(Color(0xFF388E3C), Color(0xFF388E3C)))
        "SOLID_PURPLE" -> Brush.verticalGradient(listOf(Color(0xFF7B1FA2), Color(0xFF7B1FA2)))
        "SOLID_TEAL" -> Brush.verticalGradient(listOf(Color(0xFF00796B), Color(0xFF00796B)))
        else -> Brush.linearGradient(
            colors = listOf(Color(0xFF1976D2), Color(0xFF7B1FA2)),
            start = start, end = end
        )
    }
}
