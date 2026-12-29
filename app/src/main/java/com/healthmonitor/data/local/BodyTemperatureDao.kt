package com.healthmonitor.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyTemperatureDao {
    @Query("SELECT * FROM body_temperature_measurements ORDER BY timestamp DESC")
    fun getAllMeasurements(): Flow<List<BodyTemperatureMeasurement>>

    @Query("SELECT * FROM body_temperature_measurements WHERE id = :id")
    suspend fun getMeasurementById(id: Long): BodyTemperatureMeasurement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: BodyTemperatureMeasurement): Long

    @Update
    suspend fun update(measurement: BodyTemperatureMeasurement)

    @Delete
    suspend fun delete(measurement: BodyTemperatureMeasurement)
}
