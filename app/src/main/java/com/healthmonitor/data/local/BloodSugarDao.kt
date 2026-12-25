package com.healthmonitor.data.local

import androidx.room.*
import com.healthmonitor.data.model.BloodSugarMeasurement
import kotlinx.coroutines.flow.Flow

@Dao
interface BloodSugarDao {

    @Query("SELECT * FROM blood_sugar_measurements ORDER BY timestamp DESC")
    fun getAllMeasurements(): Flow<List<BloodSugarMeasurement>>

    @Query("SELECT * FROM blood_sugar_measurements WHERE timestamp >= :startDate AND timestamp < :endDate ORDER BY timestamp DESC")
    fun getMeasurementsByDateRange(startDate: Long, endDate: Long): Flow<List<BloodSugarMeasurement>>

    @Query("SELECT * FROM blood_sugar_measurements WHERE id = :id")
    suspend fun getMeasurementById(id: Long): BloodSugarMeasurement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: BloodSugarMeasurement): Long

    @Delete
    suspend fun delete(measurement: BloodSugarMeasurement)

    @Query("DELETE FROM blood_sugar_measurements WHERE timestamp < :beforeDate")
    suspend fun deleteBeforeDate(beforeDate: Long)

    @Query("SELECT * FROM blood_sugar_measurements WHERE timestamp >= :startDate AND timestamp < :endDate ORDER BY timestamp DESC")
    suspend fun getMeasurementsByDateRangeSync(startDate: Long, endDate: Long): List<BloodSugarMeasurement>
}
