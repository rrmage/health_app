package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val dosage: String,
    val timesPerDay: Int,
    val stockQuantity: Int,
    val minStockThreshold: Int,
    val lastPurchaseDate: Long,
    val purchaseIntervalDays: Int,
    val reminderEnabled: Boolean = true,
    val reminderTimes: List<String> = emptyList() // Список времён (до timesPerDay)
)
