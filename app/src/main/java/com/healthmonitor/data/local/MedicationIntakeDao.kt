package com.healthmonitor.data.local

import androidx.room.*
import com.healthmonitor.data.model.MedicationIntake
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationIntakeDao {

    @Query("SELECT * FROM medication_intake WHERE date(scheduledTime/1000, 'unixepoch') = date('now') ORDER BY scheduledTime ASC")
    fun getTodayIntakes(): Flow<List<MedicationIntake>>

    @Query("SELECT * FROM medication_intake WHERE medicationId = :medicationId AND isTaken = 0 ORDER BY scheduledTime ASC")
    fun getPendingIntakes(medicationId: Long): Flow<List<MedicationIntake>>

    @Query("SELECT * FROM medication_intake WHERE id = :id")
    suspend fun getIntakeById(id: Long): MedicationIntake?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(intake: MedicationIntake): Long

    @Update
    suspend fun update(intake: MedicationIntake)

    @Delete
    suspend fun delete(intake: MedicationIntake)

    @Query("DELETE FROM medication_intake WHERE scheduledTime < :beforeTimestamp")
    suspend fun deleteOld(beforeTimestamp: Long)

    @Query("SELECT * FROM medication_intake ORDER BY scheduledTime DESC")
    fun getAllIntakes(): Flow<List<MedicationIntake>>

    @Query("SELECT * FROM medication_intake WHERE scheduledTime >= :startDate AND scheduledTime < :endDate ORDER BY scheduledTime DESC")
    fun getIntakesByDateRange(startDate: Long, endDate: Long): Flow<List<MedicationIntake>>

    @Query("SELECT * FROM medication_intake WHERE scheduledTime >= :startDate AND scheduledTime < :endDate ORDER BY scheduledTime DESC")
    suspend fun getIntakesByDateRangeSync(startDate: Long, endDate: Long): List<MedicationIntake>

    @Query("SELECT * FROM medication_intake ORDER BY scheduledTime DESC")
    suspend fun getAllIntakesSync(): List<MedicationIntake>
}
