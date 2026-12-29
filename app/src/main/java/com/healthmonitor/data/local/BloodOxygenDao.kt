package com.healthmonitor.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.healthmonitor.data.model.BloodOxygenMeasurement
import kotlinx.coroutines.flow.Flow

@Dao
interface BloodOxygenDao {
    @Query("SELECT * FROM blood_oxygen_measurements ORDER BY timestamp DESC")
    fun getAllMeasurements(): Flow<List<BloodOxygenMeasurement>>

    @Query("SELECT * FROM blood_oxygen_measurements WHERE id = :id")
    suspend fun getMeasurementById(id: Long): BloodOxygenMeasurement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: BloodOxygenMeasurement): Long

    @Update
    suspend fun update(measurement: BloodOxygenMeasurement)

    @Delete
    suspend fun delete(measurement: BloodOxygenMeasurement)
}
