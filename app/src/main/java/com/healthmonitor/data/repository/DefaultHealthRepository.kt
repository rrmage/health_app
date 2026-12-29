package com.healthmonitor.data.repository

import android.content.Context
import com.healthmonitor.data.local.AppDatabase
import com.healthmonitor.data.local.BloodOxygenDao
import com.healthmonitor.data.local.BloodPressureDao
import com.healthmonitor.data.local.BloodSugarDao
import com.healthmonitor.data.local.BodyTemperatureDao
import com.healthmonitor.data.local.CholesterolDao
import com.healthmonitor.data.local.CycleRecordDao
import com.healthmonitor.data.local.MedicationDao
import com.healthmonitor.data.local.MedicationIntakeDao
import com.healthmonitor.data.local.SettingsDao
import com.healthmonitor.data.local.UricAcidDao
import com.healthmonitor.data.local.WeightMeasurementDao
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
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DefaultHealthRepository @Inject constructor(
    private val bloodPressureDao: BloodPressureDao,
    private val bloodSugarDao: BloodSugarDao,
    private val uricAcidDao: UricAcidDao,
    private val weightMeasurementDao: WeightMeasurementDao,
    private val bodyTemperatureDao: BodyTemperatureDao,
    private val bloodOxygenDao: BloodOxygenDao,
    private val cholesterolDao: CholesterolDao,
    private val cycleRecordDao: CycleRecordDao,
    private val medicationDao: MedicationDao,
    private val medicationIntakeDao: MedicationIntakeDao,
    private val settingsDao: SettingsDao
) : HealthRepository {

    override fun getAllBloodPressureMeasurements(): Flow<List<BloodPressureMeasurement>> =
        bloodPressureDao.getAllMeasurements()

    override suspend fun getBloodPressureMeasurementById(id: Long): BloodPressureMeasurement? =
        bloodPressureDao.getMeasurementById(id)

    override suspend fun insertBloodPressureMeasurement(measurement: BloodPressureMeasurement): Long =
        bloodPressureDao.insert(measurement)

    override suspend fun deleteBloodPressureMeasurement(measurement: BloodPressureMeasurement) =
        bloodPressureDao.delete(measurement)

    override suspend fun deleteBloodPressureBeforeDate(beforeDate: Long) =
        bloodPressureDao.deleteBeforeDate(beforeDate)

    override suspend fun getBloodPressureMeasurementsByDateRange(startDate: Long, endDate: Long): List<BloodPressureMeasurement> =
        bloodPressureDao.getMeasurementsByDateRangeSync(startDate, endDate)

    override fun getAllBloodSugarMeasurements(): Flow<List<BloodSugarMeasurement>> =
        bloodSugarDao.getAllMeasurements()

    override suspend fun getBloodSugarMeasurementById(id: Long): BloodSugarMeasurement? =
        bloodSugarDao.getMeasurementById(id)

    override suspend fun insertBloodSugarMeasurement(measurement: BloodSugarMeasurement): Long =
        bloodSugarDao.insert(measurement)

    override suspend fun deleteBloodSugarMeasurement(measurement: BloodSugarMeasurement) =
        bloodSugarDao.delete(measurement)

    override suspend fun deleteBloodSugarBeforeDate(beforeDate: Long) =
        bloodSugarDao.deleteBeforeDate(beforeDate)

    override suspend fun getBloodSugarMeasurementsByDateRange(startDate: Long, endDate: Long): List<BloodSugarMeasurement> =
        bloodSugarDao.getMeasurementsByDateRangeSync(startDate, endDate)

    override fun getAllUricAcidMeasurements(): Flow<List<UricAcidMeasurement>> =
        uricAcidDao.getAllMeasurements()

    override suspend fun getUricAcidMeasurementById(id: Long): UricAcidMeasurement? =
        uricAcidDao.getMeasurementById(id)

    override suspend fun insertUricAcidMeasurement(measurement: UricAcidMeasurement): Long =
        uricAcidDao.insert(measurement)

    override suspend fun deleteUricAcidMeasurement(measurement: UricAcidMeasurement) =
        uricAcidDao.delete(measurement)

    override suspend fun deleteUricAcidBeforeDate(beforeDate: Long) =
        uricAcidDao.deleteBeforeDate(beforeDate)

    override suspend fun getUricAcidMeasurementsByDateRange(startDate: Long, endDate: Long): List<UricAcidMeasurement> =
        uricAcidDao.getMeasurementsByDateRangeSync(startDate, endDate)

    override fun getAllWeightMeasurements(): Flow<List<WeightMeasurement>> =
        weightMeasurementDao.getAllMeasurements()

    override suspend fun insertWeightMeasurement(measurement: WeightMeasurement): Long =
        weightMeasurementDao.insert(measurement)

    override suspend fun deleteWeightMeasurement(measurement: WeightMeasurement) =
        weightMeasurementDao.delete(measurement)

    override fun getAllBodyTemperatureMeasurements(): Flow<List<BodyTemperatureMeasurement>> =
        bodyTemperatureDao.getAllMeasurements()

    override suspend fun insertBodyTemperatureMeasurement(measurement: BodyTemperatureMeasurement): Long =
        bodyTemperatureDao.insert(measurement)

    override suspend fun deleteBodyTemperatureMeasurement(measurement: BodyTemperatureMeasurement) =
        bodyTemperatureDao.delete(measurement)

    override fun getAllBloodOxygenMeasurements(): Flow<List<BloodOxygenMeasurement>> =
        bloodOxygenDao.getAllMeasurements()

    override suspend fun insertBloodOxygenMeasurement(measurement: BloodOxygenMeasurement): Long =
        bloodOxygenDao.insert(measurement)

    override suspend fun deleteBloodOxygenMeasurement(measurement: BloodOxygenMeasurement) =
        bloodOxygenDao.delete(measurement)

    override fun getAllCholesterolMeasurements(): Flow<List<CholesterolMeasurement>> =
        cholesterolDao.getAllMeasurements()

    override suspend fun insertCholesterolMeasurement(measurement: CholesterolMeasurement): Long =
        cholesterolDao.insert(measurement)

    override suspend fun deleteCholesterolMeasurement(measurement: CholesterolMeasurement) =
        cholesterolDao.delete(measurement)

    override fun getAllCycleRecords(): Flow<List<CycleRecord>> =
        cycleRecordDao.getAll()

    override suspend fun getCycleRecordById(id: Long): CycleRecord? =
        cycleRecordDao.getById(id)

    override suspend fun insertCycleRecord(record: CycleRecord): Long =
        cycleRecordDao.insert(record)

    override suspend fun updateCycleRecord(record: CycleRecord) =
        cycleRecordDao.update(record)

    override suspend fun deleteCycleRecord(record: CycleRecord) =
        cycleRecordDao.delete(record)

    override suspend fun deleteCycleRecordsBeforeEpochDay(beforeEpochDay: Long) =
        cycleRecordDao.deleteBeforeEpochDay(beforeEpochDay)

    override suspend fun getCycleRecordsInRangeSync(fromDay: Long, toDay: Long): List<CycleRecord> =
        cycleRecordDao.getInRangeSync(fromDay, toDay)

    override suspend fun getLatestOpenCycleRecord(): CycleRecord? =
        cycleRecordDao.getLatestOpen()

    override fun getAllMedications(): Flow<List<Medication>> =
        medicationDao.getAllMedications()

    override suspend fun getMedicationById(id: Long): Medication? =
        medicationDao.getMedicationById(id)

    override suspend fun insertMedication(medication: Medication): Long =
        medicationDao.insert(medication)

    override suspend fun updateMedication(medication: Medication) =
        medicationDao.update(medication)

    override suspend fun deleteMedication(medication: Medication) =
        medicationDao.delete(medication)

    override fun getLowStockMedications(): Flow<List<Medication>> =
        medicationDao.getLowStockMedications()

    override fun getMedicationsNeedingPurchase(): Flow<List<Medication>> =
        medicationDao.getMedicationsNeedingPurchase()

    override fun getTodayMedicationIntakes(): Flow<List<MedicationIntake>> =
        medicationIntakeDao.getTodayIntakes()

    override fun getPendingIntakes(medicationId: Long): Flow<List<MedicationIntake>> =
        medicationIntakeDao.getPendingIntakes(medicationId)

    override suspend fun getMedicationIntakeById(id: Long): MedicationIntake? =
        medicationIntakeDao.getIntakeById(id)

    override suspend fun insertMedicationIntake(intake: MedicationIntake): Long =
        medicationIntakeDao.insert(intake)

    override suspend fun updateMedicationIntake(intake: MedicationIntake) =
        medicationIntakeDao.update(intake)

    override suspend fun deleteMedicationIntake(intake: MedicationIntake) =
        medicationIntakeDao.delete(intake)

    override suspend fun deleteOldMedicationIntakes(beforeTimestamp: Long) =
        medicationIntakeDao.deleteOld(beforeTimestamp)

    override fun getAllMedicationIntakes(): Flow<List<MedicationIntake>> =
        medicationIntakeDao.getAllIntakes()

    override fun getMedicationIntakesByDateRange(startDate: Long, endDate: Long): Flow<List<MedicationIntake>> =
        medicationIntakeDao.getIntakesByDateRange(startDate, endDate)

    override suspend fun getMedicationIntakesByDateRangeSync(startDate: Long, endDate: Long): List<MedicationIntake> =
        medicationIntakeDao.getIntakesByDateRangeSync(startDate, endDate)

    override suspend fun getAllMedicationIntakesSync(): List<MedicationIntake> =
        medicationIntakeDao.getAllIntakesSync()

    override fun getSettings(): Flow<AppSettings?> =
        settingsDao.getSettings()

    override suspend fun getSettingsSync(): AppSettings? =
        settingsDao.getSettingsSync()

    override suspend fun insertSettings(settings: AppSettings) =
        settingsDao.insert(settings)

    override suspend fun updateSettings(settings: AppSettings) =
        settingsDao.update(settings)

    override fun getCycleTrackerEnabled(): Flow<Boolean> =
        settingsDao.getSettings().map { it?.cycleTrackerEnabled ?: false }

    override suspend fun setCycleTrackerEnabled(enabled: Boolean) {
        val current = settingsDao.getSettingsSync() ?: AppSettings()
        settingsDao.insert(current.copy(cycleTrackerEnabled = enabled))
    }
}