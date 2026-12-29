package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Blood lipid panel values in mmol/L. Optional fractions are stored as 0.0 when not measured.
 */
@Entity(tableName = "cholesterol_measurements")
data class CholesterolMeasurement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val totalCholesterol: Double,
    val ldl: Double = 0.0,
    val hdl: Double = 0.0,
    val triglycerides: Double = 0.0,
    val timestamp: Long,
    val note: String = ""
)
