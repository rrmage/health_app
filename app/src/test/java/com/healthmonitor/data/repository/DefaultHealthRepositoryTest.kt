package com.healthmonitor.data.repository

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
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf

class DefaultHealthRepositoryTest {

    private lateinit var bloodPressureDao: BloodPressureDao
    private lateinit var bloodSugarDao: BloodSugarDao
    private lateinit var uricAcidDao: UricAcidDao
    private lateinit var medicationDao: MedicationDao
    private lateinit var medicationIntakeDao: MedicationIntakeDao
    private lateinit var settingsDao: SettingsDao
    private lateinit var weightMeasurementDao: WeightMeasurementDao
    private lateinit var bodyTemperatureDao: BodyTemperatureDao
    private lateinit var bloodOxygenDao: BloodOxygenDao
    private lateinit var cholesterolDao: CholesterolDao
    private lateinit var cycleRecordDao: CycleRecordDao
    private lateinit var repository: DefaultHealthRepository

    @Before
    fun setUp() {
        bloodPressureDao = mock()
        bloodSugarDao = mock()
        uricAcidDao = mock()
        medicationDao = mock()
        medicationIntakeDao = mock()
        settingsDao = mock()
        weightMeasurementDao = mock()
        bodyTemperatureDao = mock()
        bloodOxygenDao = mock()
        cholesterolDao = mock()
        cycleRecordDao = mock()

        repository = DefaultHealthRepository(
            bloodPressureDao = bloodPressureDao,
            bloodSugarDao = bloodSugarDao,
            uricAcidDao = uricAcidDao,
            weightMeasurementDao = weightMeasurementDao,
            bodyTemperatureDao = bodyTemperatureDao,
            bloodOxygenDao = bloodOxygenDao,
            cholesterolDao = cholesterolDao,
            cycleRecordDao = cycleRecordDao,
            medicationDao = medicationDao,
            medicationIntakeDao = medicationIntakeDao,
            settingsDao = settingsDao
        )
    }

    @Test
    fun `getAllBloodPressureMeasurements returns dao flow`() = runTest {
        val measurements = listOf(
            BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 72, timestamp = 1000L)
        )
        whenever(bloodPressureDao.getAllMeasurements()).thenReturn(flowOf(measurements))

        var collected: List<BloodPressureMeasurement>? = null
        runBlocking {
            repository.getAllBloodPressureMeasurements().first().also { collected = it }
        }

        assertEquals(1, collected?.size)
        assertEquals(120, collected?.first()?.systolic)
    }

    @Test
    fun `insertBloodPressureMeasurement delegates to dao`() = runTest {
        val measurement = BloodPressureMeasurement(systolic = 130, diastolic = 85, pulse = 75, timestamp = 2000L)
        whenever(bloodPressureDao.insert(measurement)).thenReturn(42L)

        val result = runBlocking { repository.insertBloodPressureMeasurement(measurement) }

        assertEquals(42L, result)
    }

    @Test
    fun `getAllMedications returns dao flow`() = runTest {
        val medications = listOf(
            Medication(name = "Aspirin", dosage = "100mg", timesPerDay = 1, stockQuantity = 30,
                minStockThreshold = 5, lastPurchaseDate = 1000L, purchaseIntervalDays = 30)
        )
        whenever(medicationDao.getAllMedications()).thenReturn(flowOf(medications))

        var collected: List<Medication>? = null
        runBlocking {
            repository.getAllMedications().first().also { collected = it }
        }

        assertEquals(1, collected?.size)
        assertEquals("Aspirin", collected?.first()?.name)
    }
    @Test
    fun `insertMedication delegates to dao`() = runTest {
        val medication = Medication(name = "Test", dosage = "10mg", timesPerDay = 2, stockQuantity = 10,
            minStockThreshold = 2, lastPurchaseDate = 1000L, purchaseIntervalDays = 30)
        whenever(medicationDao.insert(medication)).thenReturn(7L)

        val result = runBlocking { repository.insertMedication(medication) }

        assertEquals(7L, result)
    }

    @Test
    fun `deleteMedication delegates to dao`() = runTest {
        val medication = Medication(id = 1L, name = "Test", dosage = "10mg", timesPerDay = 1, stockQuantity = 10,
            minStockThreshold = 2, lastPurchaseDate = 1000L, purchaseIntervalDays = 30)

        runBlocking { repository.deleteMedication(medication) }

        org.mockito.kotlin.verify(medicationDao).delete(medication)
    }

    @Test
    fun `getLowStockMedications returns dao flow`() = runTest {
        val lowStock = listOf(
            Medication(name = "Low Med", dosage = "5mg", timesPerDay = 1, stockQuantity = 1,
                minStockThreshold = 5, lastPurchaseDate = 1000L, purchaseIntervalDays = 30)
        )
        whenever(medicationDao.getLowStockMedications()).thenReturn(flowOf(lowStock))

        var collected: List<Medication>? = null
        runBlocking {
            repository.getLowStockMedications().first().also { collected = it }
        }

        assertEquals(1, collected?.size)
        assertEquals("Low Med", collected?.first()?.name)
    }

    @Test
    fun `getSettings returns dao flow`() = runTest {
        val settings = AppSettings(id = 0, themeMode = "DARK")
        whenever(settingsDao.getSettings()).thenReturn(flowOf(settings))

        var collected: AppSettings? = null
        runBlocking {
            repository.getSettings().first().also { collected = it }
        }

        assertEquals("DARK", collected?.themeMode)
    }

    @Test
    fun `insertSettings delegates to dao`() = runTest {
        val settings = AppSettings(id = 0, languageCode = "uk")

        runBlocking { repository.insertSettings(settings) }

        org.mockito.kotlin.verify(settingsDao).insert(settings)
    }

    @Test
    fun `updateSettings delegates to dao`() = runTest {
        val settings = AppSettings(id = 0, backgroundMode = "GRADIENT_GREEN_TEAL")

        runBlocking { repository.updateSettings(settings) }

        org.mockito.kotlin.verify(settingsDao).update(settings)
    }

    @Test
    fun `getMedicationById returns null when not found`() = runTest {
        whenever(medicationDao.getMedicationById(999L)).thenReturn(null)

        val result = runBlocking { repository.getMedicationById(999L) }

        assertNull(result)
    }

    @Test
    fun `getMedicationsNeedingPurchase returns dao flow`() = runTest {
        val needingPurchase = listOf(
            Medication(name = "Buy Med", dosage = "10mg", timesPerDay = 1, stockQuantity = 0,
                minStockThreshold = 5, lastPurchaseDate = 1000L, purchaseIntervalDays = 1)
        )
        whenever(medicationDao.getMedicationsNeedingPurchase()).thenReturn(flowOf(needingPurchase))

        var collected: List<Medication>? = null
        runBlocking {
            repository.getMedicationsNeedingPurchase().first().also { collected = it }
        }

        assertEquals(1, collected?.size)
        assertEquals("Buy Med", collected?.first()?.name)
    }

    @Test
    fun `getTodayMedicationIntakes returns dao flow`() = runTest {
        val intakes = listOf(
            MedicationIntake(medicationId = 1L, medicationName = "Med", dosage = "10mg",
                scheduledTime = 1000L, takenTime = null, isTaken = false)
        )
        whenever(medicationIntakeDao.getTodayIntakes()).thenReturn(flowOf(intakes))

        var collected: List<MedicationIntake>? = null
        runBlocking {
            repository.getTodayMedicationIntakes().first().also { collected = it }
        }

        assertEquals(1, collected?.size)
        assertEquals("Med", collected?.first()?.medicationName)
    }

    @Test
    fun `getPendingIntakes returns dao flow`() = runTest {
        val pending = listOf(
            MedicationIntake(medicationId = 1L, medicationName = "Med", dosage = "10mg",
                scheduledTime = 1000L, takenTime = null, isTaken = false)
        )
        whenever(medicationIntakeDao.getPendingIntakes(1L)).thenReturn(flowOf(pending))

        var collected: List<MedicationIntake>? = null
        runBlocking {
            repository.getPendingIntakes(1L).first().also { collected = it }
        }

        assertEquals(1, collected?.size)
        assertFalse(collected?.first()?.isTaken ?: true)
    }

    @Test
    fun `deleteOldMedicationIntakes delegates to dao`() = runTest {
        runBlocking { repository.deleteOldMedicationIntakes(5000L) }

        org.mockito.kotlin.verify(medicationIntakeDao).deleteOld(5000L)
    }

    @Test
    fun `getSettingsSync returns settings`() = runTest {
        val settings = AppSettings(id = 0)
        whenever(settingsDao.getSettingsSync()).thenReturn(settings)

        val result = runBlocking { repository.getSettingsSync() }

        assertEquals(settings, result)
    }

    @Test
    fun `getAllMedicationIntakesSync returns list`() = runTest {
        val intakes = listOf(
            MedicationIntake(medicationId = 1L, medicationName = "Med", dosage = "10mg",
                scheduledTime = 1000L, takenTime = 1500L, isTaken = true)
        )
        whenever(medicationIntakeDao.getAllIntakesSync()).thenReturn(intakes)

        val result = runBlocking { repository.getAllMedicationIntakesSync() }

        assertEquals(1, result.size)
        assertTrue(result.first().isTaken)
    }

    @Test
    fun `body temperature methods delegate to dao`() = runTest {
        val measurement = BodyTemperatureMeasurement(temperatureC = 36.8, timestamp = 1000L, note = "Morning")
        whenever(bodyTemperatureDao.insert(measurement)).thenReturn(11L)
        whenever(bodyTemperatureDao.getAllMeasurements()).thenReturn(flowOf(listOf(measurement)))

        val id = runBlocking { repository.insertBodyTemperatureMeasurement(measurement) }
        val list = runBlocking { repository.getAllBodyTemperatureMeasurements().first() }
        runBlocking { repository.deleteBodyTemperatureMeasurement(measurement) }

        assertEquals(11L, id)
        assertEquals(1, list.size)
        assertEquals(36.8, list.first().temperatureC, 0.001)
        org.mockito.kotlin.verify(bodyTemperatureDao).delete(measurement)
    }

    @Test
    fun `blood oxygen methods delegate to dao`() = runTest {
        val measurement = BloodOxygenMeasurement(spo2Percent = 98, pulse = 72, timestamp = 1000L)
        whenever(bloodOxygenDao.insert(measurement)).thenReturn(12L)
        whenever(bloodOxygenDao.getAllMeasurements()).thenReturn(flowOf(listOf(measurement)))

        val id = runBlocking { repository.insertBloodOxygenMeasurement(measurement) }
        val list = runBlocking { repository.getAllBloodOxygenMeasurements().first() }
        runBlocking { repository.deleteBloodOxygenMeasurement(measurement) }

        assertEquals(12L, id)
        assertEquals(98, list.first().spo2Percent)
        assertEquals(72, list.first().pulse)
        org.mockito.kotlin.verify(bloodOxygenDao).delete(measurement)
    }

    @Test
    fun `cholesterol methods delegate to dao`() = runTest {
        val measurement = CholesterolMeasurement(totalCholesterol = 4.8, ldl = 2.9, hdl = 1.3, triglycerides = 1.1, timestamp = 1000L)
        whenever(cholesterolDao.insert(measurement)).thenReturn(13L)
        whenever(cholesterolDao.getAllMeasurements()).thenReturn(flowOf(listOf(measurement)))

        val id = runBlocking { repository.insertCholesterolMeasurement(measurement) }
        val list = runBlocking { repository.getAllCholesterolMeasurements().first() }
        runBlocking { repository.deleteCholesterolMeasurement(measurement) }

        assertEquals(13L, id)
        assertEquals(4.8, list.first().totalCholesterol, 0.001)
        assertEquals(2.9, list.first().ldl, 0.001)
        org.mockito.kotlin.verify(cholesterolDao).delete(measurement)
    }
}