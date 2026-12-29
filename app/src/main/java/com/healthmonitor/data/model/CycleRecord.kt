package com.healthmonitor.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cycle_records",
    indices = [Index(value = ["startEpochDay"])]
)
data class CycleRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startEpochDay: Long,
    val endEpochDay: Long? = null,
    val flowIntensity: String? = null,
    val symptoms: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)