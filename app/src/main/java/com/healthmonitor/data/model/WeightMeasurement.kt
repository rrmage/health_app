package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weight_measurements")
data class WeightMeasurement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val weightKg: Double,
    val heightCm: Double = 0.0,
    val timestamp: Long,
    val note: String = ""
) {
    val bmi: Double
        get() = if (heightCm > 0) weightKg / ((heightCm / 100.0) * (heightCm / 100.0)) else 0.0
}
