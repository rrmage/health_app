package com.healthmonitor.data.repository

import com.healthmonitor.data.model.AppSettings
import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.model.CycleRecord
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.MedicationIntake
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import kotlinx.coroutines.flow.Flow

interface HealthRepository {

    // Blood Pressure
    fun getAllBloodPressureMeasurements(): Flow<List<BloodPressureMeasurement>>
    suspend fun getBloodPressureMeasurementById(id: Long): BloodPressureMeasurement?
    suspend fun insertBloodPressureMeasurement(measurement: BloodPressureMeasurement): Long
    suspend fun deleteBloodPressureMeasurement(measurement: BloodPressureMeasurement)
    suspend fun deleteBloodPressureBeforeDate(beforeDate: Long)
    suspend fun getBloodPressureMeasurementsByDateRange(startDate: Long, endDate: Long): List<BloodPressureMeasurement>

    // Blood Sugar
    fun getAllBloodSugarMeasurements(): Flow<List<BloodSugarMeasurement>>
    suspend fun getBloodSugarMeasurementById(id: Long): BloodSugarMeasurement?
    suspend fun insertBloodSugarMeasurement(measurement: BloodSugarMeasurement): Long
    suspend fun deleteBloodSugarMeasurement(measurement: BloodSugarMeasurement)
    suspend fun deleteBloodSugarBeforeDate(beforeDate: Long)
    suspend fun getBloodSugarMeasurementsByDateRange(startDate: Long, endDate: Long): List<BloodSugarMeasurement>

    // Uric Acid
    fun getAllUricAcidMeasurements(): Flow<List<UricAcidMeasurement>>
    suspend fun getUricAcidMeasurementById(id: Long): UricAcidMeasurement?
    suspend fun insertUricAcidMeasurement(measurement: UricAcidMeasurement): Long
    suspend fun deleteUricAcidMeasurement(measurement: UricAcidMeasurement)
    suspend fun deleteUricAcidBeforeDate(beforeDate: Long)
    suspend fun getUricAcidMeasurementsByDateRange(startDate: Long, endDate: Long): List<UricAcidMeasurement>

    // Weight
    fun getAllWeightMeasurements(): Flow<List<WeightMeasurement>>
    suspend fun insertWeightMeasurement(measurement: WeightMeasurement): Long
    suspend fun deleteWeightMeasurement(measurement: WeightMeasurement)

    // Body Temperature
    fun getAllBodyTemperatureMeasurements(): Flow<List<BodyTemperatureMeasurement>>
    suspend fun insertBodyTemperatureMeasurement(measurement: BodyTemperatureMeasurement): Long
    suspend fun deleteBodyTemperatureMeasurement(measurement: BodyTemperatureMeasurement)

    // Blood Oxygen (SpO2)
    fun getAllBloodOxygenMeasurements(): Flow<List<BloodOxygenMeasurement>>
    suspend fun insertBloodOxygenMeasurement(measurement: BloodOxygenMeasurement): Long
    suspend fun deleteBloodOxygenMeasurement(measurement: BloodOxygenMeasurement)

    // Cholesterol
    fun getAllCholesterolMeasurements(): Flow<List<CholesterolMeasurement>>
    suspend fun insertCholesterolMeasurement(measurement: CholesterolMeasurement): Long
    suspend fun deleteCholesterolMeasurement(measurement: CholesterolMeasurement)

    // Cycle
    fun getAllCycleRecords(): Flow<List<CycleRecord>>
    suspend fun getCycleRecordById(id: Long): CycleRecord?
    suspend fun insertCycleRecord(record: CycleRecord): Long
    suspend fun updateCycleRecord(record: CycleRecord)
    suspend fun deleteCycleRecord(record: CycleRecord)
    suspend fun deleteCycleRecordsBeforeEpochDay(beforeEpochDay: Long)
    suspend fun getCycleRecordsInRangeSync(fromDay: Long, toDay: Long): List<CycleRecord>
    suspend fun getLatestOpenCycleRecord(): CycleRecord?

    // Medications
    fun getAllMedications(): Flow<List<Medication>>
    suspend fun getMedicationById(id: Long): Medication?
    suspend fun insertMedication(medication: Medication): Long
    suspend fun updateMedication(medication: Medication)
    suspend fun deleteMedication(medication: Medication)
    fun getLowStockMedications(): Flow<List<Medication>>
    fun getMedicationsNeedingPurchase(): Flow<List<Medication>>

    // Medication Intake
    fun getTodayMedicationIntakes(): Flow<List<MedicationIntake>>
    fun getPendingIntakes(medicationId: Long): Flow<List<MedicationIntake>>
    suspend fun getMedicationIntakeById(id: Long): MedicationIntake?
    suspend fun insertMedicationIntake(intake: MedicationIntake): Long
    suspend fun updateMedicationIntake(intake: MedicationIntake)
    suspend fun deleteMedicationIntake(intake: MedicationIntake)
    suspend fun deleteOldMedicationIntakes(beforeTimestamp: Long)
    fun getAllMedicationIntakes(): Flow<List<MedicationIntake>>
    fun getMedicationIntakesByDateRange(startDate: Long, endDate: Long): Flow<List<MedicationIntake>>
    suspend fun getMedicationIntakesByDateRangeSync(startDate: Long, endDate: Long): List<MedicationIntake>
    suspend fun getAllMedicationIntakesSync(): List<MedicationIntake>

    // Settings
    fun getSettings(): Flow<AppSettings?>
    suspend fun getSettingsSync(): AppSettings?
    suspend fun insertSettings(settings: AppSettings)
    suspend fun updateSettings(settings: AppSettings)

    // Cycle tracker setting
    fun getCycleTrackerEnabled(): Flow<Boolean>
    suspend fun setCycleTrackerEnabled(enabled: Boolean)
}