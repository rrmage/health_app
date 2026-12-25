package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_intake")
data class MedicationIntake(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicationId: Long,
    val medicationName: String,
    val dosage: String,
    val scheduledTime: Long,      // Когда должно быть принято
    val takenTime: Long?,         // Когда фактически принято (null если не принято)
    val isTaken: Boolean = false,
    val note: String = ""
)
