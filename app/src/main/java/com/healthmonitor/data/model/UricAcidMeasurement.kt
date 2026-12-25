package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "uric_acid_measurements")
data class UricAcidMeasurement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val uricAcidLevel: Double,
    val timestamp: Long,
    val note: String = ""
)
