package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blood_oxygen_measurements")
data class BloodOxygenMeasurement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val spo2Percent: Int,
    val pulse: Int = 0,
    val timestamp: Long,
    val note: String = ""
)
