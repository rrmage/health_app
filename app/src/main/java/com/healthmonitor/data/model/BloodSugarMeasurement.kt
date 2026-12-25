package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blood_sugar_measurements")
data class BloodSugarMeasurement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val glucoseLevel: Double,      // Уровень глюкозы (mg/dL или mmol/L)
    val measurementType: String = "fasting", // fasting, before_meal, after_meal, random
    val timestamp: Long,           // Unix timestamp в миллисекундах
    val note: String = "",
    val medicationNote: String = "",  // Какие таблетки/инсулин принимал
    val foodNote: String = "",        // Что ел (особенно хлебные единицы)
    val breadUnits: Double = 0.0      // Хлебные единицы
)
