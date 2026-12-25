package com.healthmonitor.data.local

import androidx.room.*
import com.healthmonitor.data.model.UricAcidMeasurement
import kotlinx.coroutines.flow.Flow

@Dao
interface UricAcidDao {

    @Query("SELECT * FROM uric_acid_measurements ORDER BY timestamp DESC")
    fun getAllMeasurements(): Flow<List<UricAcidMeasurement>>

    @Query("SELECT * FROM uric_acid_measurements WHERE timestamp >= :startDate AND timestamp < :endDate ORDER BY timestamp DESC")
    fun getMeasurementsByDateRange(startDate: Long, endDate: Long): Flow<List<UricAcidMeasurement>>

    @Query("SELECT * FROM uric_acid_measurements WHERE id = :id")
    suspend fun getMeasurementById(id: Long): UricAcidMeasurement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: UricAcidMeasurement): Long

    @Delete
    suspend fun delete(measurement: UricAcidMeasurement)

    @Query("DELETE FROM uric_acid_measurements WHERE timestamp < :beforeDate")
    suspend fun deleteBeforeDate(beforeDate: Long)

    @Query("SELECT * FROM uric_acid_measurements WHERE timestamp >= :startDate AND timestamp < :endDate ORDER BY timestamp DESC")
    suspend fun getMeasurementsByDateRangeSync(startDate: Long, endDate: Long): List<UricAcidMeasurement>
}
