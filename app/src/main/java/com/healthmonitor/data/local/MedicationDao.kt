package com.healthmonitor.data.local

import androidx.room.*
import com.healthmonitor.data.model.Medication
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {

    @Query("SELECT * FROM medications ORDER BY name ASC")
    fun getAllMedications(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE id = :id")
    suspend fun getMedicationById(id: Long): Medication?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medication: Medication): Long

    @Update
    suspend fun update(medication: Medication)

    @Delete
    suspend fun delete(medication: Medication)

    @Query("SELECT * FROM medications WHERE stockQuantity < minStockThreshold")
    fun getLowStockMedications(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE stockQuantity < minStockThreshold OR (julianday('now') - julianday(datetime(lastPurchaseDate/1000, 'unixepoch')) >= purchaseIntervalDays - 5)")
    fun getMedicationsNeedingPurchase(): Flow<List<Medication>>
}
