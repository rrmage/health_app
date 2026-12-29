package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "body_temperature_measurements")
data class BodyTemperatureMeasurement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val temperatureC: Double,
    val timestamp: Long,
    val note: String = ""
)
