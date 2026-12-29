package com.healthmonitor.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.healthmonitor.data.model.CycleRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleRecordDao {

    @Query("SELECT * FROM cycle_records ORDER BY startEpochDay DESC")
    fun getAll(): Flow<List<CycleRecord>>

    @Query("SELECT * FROM cycle_records ORDER BY startEpochDay DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<CycleRecord>

    @Query("""
        SELECT * FROM cycle_records 
        WHERE startEpochDay <= :toDay AND (endEpochDay IS NULL OR endEpochDay >= :fromDay)
        ORDER BY startEpochDay ASC
    """)
    fun getInRange(fromDay: Long, toDay: Long): Flow<List<CycleRecord>>

    @Query("SELECT * FROM cycle_records WHERE startEpochDay <= :toDay AND (endEpochDay IS NULL OR endEpochDay >= :fromDay) ORDER BY startEpochDay ASC")
    suspend fun getInRangeSync(fromDay: Long, toDay: Long): List<CycleRecord>

    @Query("SELECT * FROM cycle_records WHERE endEpochDay IS NULL ORDER BY startEpochDay DESC LIMIT 1")
    suspend fun getLatestOpen(): CycleRecord?

    @Query("SELECT * FROM cycle_records WHERE id = :id")
    suspend fun getById(id: Long): CycleRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: CycleRecord): Long

    @Update
    suspend fun update(record: CycleRecord)

    @Delete
    suspend fun delete(record: CycleRecord)

    @Query("DELETE FROM cycle_records WHERE startEpochDay < :beforeEpochDay")
    suspend fun deleteBeforeEpochDay(beforeEpochDay: Long)
}