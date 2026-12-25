package com.healthmonitor.data.local

import androidx.room.*
import com.healthmonitor.data.model.BloodPressureMeasurement
import kotlinx.coroutines.flow.Flow

@Dao
interface BloodPressureDao {

    @Query("SELECT * FROM blood_pressure_measurements ORDER BY timestamp DESC")
    fun getAllMeasurements(): Flow<List<BloodPressureMeasurement>>

    @Query("SELECT * FROM blood_pressure_measurements WHERE timestamp >= :startDate AND timestamp < :endDate ORDER BY timestamp DESC")
    fun getMeasurementsByDateRange(startDate: Long, endDate: Long): Flow<List<BloodPressureMeasurement>>

    @Query("SELECT * FROM blood_pressure_measurements WHERE id = :id")
    suspend fun getMeasurementById(id: Long): BloodPressureMeasurement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: BloodPressureMeasurement): Long

    @Delete
    suspend fun delete(measurement: BloodPressureMeasurement)

    @Query("DELETE FROM blood_pressure_measurements WHERE timestamp < :beforeDate")
    suspend fun deleteBeforeDate(beforeDate: Long)

    @Query("SELECT * FROM blood_pressure_measurements WHERE timestamp >= :startDate AND timestamp < :endDate ORDER BY timestamp DESC")
    suspend fun getMeasurementsByDateRangeSync(startDate: Long, endDate: Long): List<BloodPressureMeasurement>
}
