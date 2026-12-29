package com.healthmonitor.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.healthmonitor.data.model.WeightMeasurement
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightMeasurementDao {
    @Query("SELECT * FROM weight_measurements ORDER BY timestamp DESC")
    fun getAllMeasurements(): Flow<List<WeightMeasurement>>

    @Query("SELECT * FROM weight_measurements WHERE id = :id")
    suspend fun getMeasurementById(id: Long): WeightMeasurement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: WeightMeasurement): Long

    @Update
    suspend fun update(measurement: WeightMeasurement)

    @Delete
    suspend fun delete(measurement: WeightMeasurement)
}
