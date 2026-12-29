package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class AppSettings(
    @PrimaryKey
    val id: Int = 0,
    val bpReminderEnabled: Boolean = true,
    val bpReminderTimes: List<String> = listOf("08:00"),
    val bpMeasurementsPerDay: Int = 1,
    val lowStockAlertEnabled: Boolean = true,
    val purchaseReminderEnabled: Boolean = true,
    val themeMode: String = "SYSTEM",
    val backgroundMode: String = "GRADIENT_BLUE_PURPLE",
    val languageCode: String = "system",
    val notificationSoundUri: String = "default",
    val sugarReminderEnabled: Boolean = true,
    val sugarReminderTimes: List<String> = listOf("08:00"),
    val sugarMeasurementsPerDay: Int = 1,
    val cycleTrackerEnabled: Boolean = false
)
