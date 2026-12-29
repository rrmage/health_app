package com.healthmonitor.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.healthmonitor.data.model.CholesterolMeasurement
import kotlinx.coroutines.flow.Flow

@Dao
interface CholesterolDao {
    @Query("SELECT * FROM cholesterol_measurements ORDER BY timestamp DESC")
    fun getAllMeasurements(): Flow<List<CholesterolMeasurement>>

    @Query("SELECT * FROM cholesterol_measurements WHERE id = :id")
    suspend fun getMeasurementById(id: Long): CholesterolMeasurement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: CholesterolMeasurement): Long

    @Update
    suspend fun update(measurement: CholesterolMeasurement)

    @Delete
    suspend fun delete(measurement: CholesterolMeasurement)
}
