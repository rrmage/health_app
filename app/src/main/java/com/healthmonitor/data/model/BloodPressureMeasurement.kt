package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blood_pressure_measurements")
data class BloodPressureMeasurement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val timestamp: Long,
    val note: String = "",
    val medicationNote: String = ""  // Что выпил после измерения
)
