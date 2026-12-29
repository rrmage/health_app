package com.healthmonitor.data.export

import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.MedicationIntake
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthDataDeduplicatorTest {

    @Test
    fun `deduplicate skips existing records and keeps new ones`() {
        val existingBp = listOf(BloodPressureMeasurement(id = 1, systolic = 120, diastolic = 80, pulse = 70, timestamp = 1000L))
        val existingSugar = listOf(BloodSugarMeasurement(id = 1, glucoseLevel = 5.4, timestamp = 2000L))
        val existingMed = listOf(
            Medication(
                id = 99, name = "Aspirin", dosage = "100mg", timesPerDay = 1,
                stockQuantity = 20, minStockThreshold = 5, lastPurchaseDate = 100L, purchaseIntervalDays = 30
            )
        )
        val existingUric = listOf(UricAcidMeasurement(id = 1, uricAcidLevel = 320.0, timestamp = 3000L))
        val existingIntake = listOf(
            MedicationIntake(
                id = 1, medicationId = 99, medicationName = "Aspirin", dosage = "100mg",
                scheduledTime = 4000L, takenTime = null, isTaken = false
            )
        )

        val importData = ImportData(
            bloodPressure = listOf(
                BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 70, timestamp = 1000L), // dup
                BloodPressureMeasurement(systolic = 130, diastolic = 85, pulse = 75, timestamp = 1500L)  // new
            ),
            bloodSugar = listOf(
                BloodSugarMeasurement(glucoseLevel = 5.4, timestamp = 2000L) // dup
            ),
            medications = listOf(
                Medication(
                    id = 1, name = "aspirin", dosage = "100MG", timesPerDay = 1,
                    stockQuantity = 30, minStockThreshold = 5, lastPurchaseDate = 100L, purchaseIntervalDays = 30
                ) // dup -> should map 1L -> 99L
            ),
            medicationOriginalIds = listOf(1L),
            uricAcid = listOf(
                UricAcidMeasurement(uricAcidLevel = 320.0, timestamp = 3000L), // dup
                UricAcidMeasurement(uricAcidLevel = 360.0, timestamp = 3500L)  // new
            ),
            intakes = listOf(
                MedicationIntake(
                    medicationId = 1, medicationName = "Aspirin", dosage = "100mg",
                    scheduledTime = 4000L, takenTime = null, isTaken = false
                ), // dup
                MedicationIntake(
                    medicationId = 1, medicationName = "Aspirin", dosage = "100mg",
                    scheduledTime = 5000L, takenTime = null, isTaken = true
                )  // new
            )
        )

        val result = HealthDataDeduplicator.deduplicate(
            importData, existingBp, existingSugar, existingMed, existingUric, existingIntake
        )

        assertEquals(1, result.newBloodPressure.size)
        assertEquals(130, result.newBloodPressure.first().systolic)
        assertEquals(0, result.newBloodSugar.size)
        assertEquals(0, result.newMedications.size)
        assertEquals(99L, result.existingMedicationIdMap[1L])
        assertEquals(1, result.newUricAcid.size)
        assertEquals(1, result.newIntakes.size)
        assertEquals(5, result.skippedCount)
    }

    @Test
    fun `deduplicate filters existing weight records and keeps new ones`() {
        val existingWeight = listOf(
            WeightMeasurement(id = 1, weightKg = 70.0, heightCm = 175.0, timestamp = 1000L)
        )
        val importData = ImportData(
            bloodPressure = emptyList(),
            bloodSugar = emptyList(),
            medications = emptyList(),
            medicationOriginalIds = emptyList(),
            uricAcid = emptyList(),
            intakes = emptyList(),
            weight = listOf(
                WeightMeasurement(weightKg = 70.0, heightCm = 175.0, timestamp = 1000L), // dup
                WeightMeasurement(weightKg = 71.0, heightCm = 175.0, timestamp = 2000L)  // new
            )
        )

        val result = HealthDataDeduplicator.deduplicate(
            importData = importData,
            existingBp = emptyList(),
            existingSugar = emptyList(),
            existingMeds = emptyList(),
            existingUricAcid = emptyList(),
            existingIntakes = emptyList(),
            existingWeight = existingWeight
        )

        assertEquals(1, result.newWeight.size)
        assertEquals(71.0, result.newWeight.first().weightKg, 0.001)
        assertEquals(2000L, result.newWeight.first().timestamp)
        assertEquals(1, result.skippedCount)
    }
}
