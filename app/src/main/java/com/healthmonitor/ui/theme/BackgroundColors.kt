package com.healthmonitor.ui.theme

import androidx.compose.ui.graphics.Color

data class BackgroundOption(
    val id: String,
    val name: String,
    val isGradient: Boolean
)

val BackgroundOptions = listOf(
    BackgroundOption("SOLID_BLUE", "Solid Blue", false),
    BackgroundOption("SOLID_GREEN", "Solid Green", false),
    BackgroundOption("SOLID_PURPLE", "Solid Purple", false),
    BackgroundOption("SOLID_TEAL", "Solid Teal", false),
    BackgroundOption("GRADIENT_BLUE_PURPLE", "Blue→Purple", true),
    BackgroundOption("GRADIENT_GREEN_TEAL", "Green→Teal", true),
    BackgroundOption("GRADIENT_SUNSET", "Sunset", true),
    BackgroundOption("GRADIENT_OCEAN", "Ocean", true),
    BackgroundOption("GRADIENT_FOREST", "Forest", true),
    BackgroundOption("GRADIENT_BERRY", "Berry", true),
    BackgroundOption("GRADIENT_FIRE", "Fire", true),
    BackgroundOption("GRADIENT_NIGHT", "Night", true)
)
