package com.healthmonitor.data.export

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

/**
 * Result of filtering out records that already exist in the local database
 * before inserting imported XML data.
 */
data class DeduplicatedImportResult(
    val newBloodPressure: List<BloodPressureMeasurement>,
    val newBloodSugar: List<BloodSugarMeasurement>,
    val newMedications: List<Pair<Long, Medication>>,
    val existingMedicationIdMap: Map<Long, Long>,
    val newUricAcid: List<UricAcidMeasurement>,
    val newIntakes: List<MedicationIntake>,
    val skippedCount: Int,
    val newWeight: List<WeightMeasurement> = emptyList(),
    val newTemperature: List<BodyTemperatureMeasurement> = emptyList(),
    val newBloodOxygen: List<BloodOxygenMeasurement> = emptyList(),
    val newCholesterol: List<CholesterolMeasurement> = emptyList(),
    val newCycleRecords: List<CycleRecord> = emptyList()
)

object HealthDataDeduplicator {

    fun deduplicate(
        importData: ImportData,
        existingBp: List<BloodPressureMeasurement>,
        existingSugar: List<BloodSugarMeasurement>,
        existingMeds: List<Medication>,
        existingUricAcid: List<UricAcidMeasurement>,
        existingIntakes: List<MedicationIntake>,
        existingWeight: List<WeightMeasurement> = emptyList(),
        existingTemperature: List<BodyTemperatureMeasurement> = emptyList(),
        existingBloodOxygen: List<BloodOxygenMeasurement> = emptyList(),
        existingCholesterol: List<CholesterolMeasurement> = emptyList(),
        existingCycleRecords: List<CycleRecord> = emptyList()
    ): DeduplicatedImportResult {
        val bpKeys = existingBp.map { Triple(it.timestamp, it.systolic, it.diastolic) }.toHashSet()
        val newBp = importData.bloodPressure.filter { bpKeys.add(Triple(it.timestamp, it.systolic, it.diastolic)) }

        val sugarKeys = existingSugar.map { it.timestamp to it.glucoseLevel }.toHashSet()
        val newSugar = importData.bloodSugar.filter { sugarKeys.add(it.timestamp to it.glucoseLevel) }

        val uricKeys = existingUricAcid.map { it.timestamp to it.uricAcidLevel }.toHashSet()
        val newUric = importData.uricAcid.filter { uricKeys.add(it.timestamp to it.uricAcidLevel) }

        val weightKeys = existingWeight.map { it.timestamp to it.weightKg }.toHashSet()
        val newWeight = importData.weight.filter { weightKeys.add(it.timestamp to it.weightKg) }

        val temperatureKeys = existingTemperature.map { it.timestamp to it.temperatureC }.toHashSet()
        val newTemperature = importData.temperature.filter {
            temperatureKeys.add(it.timestamp to it.temperatureC)
        }

        val oxygenKeys = existingBloodOxygen.map { it.timestamp to it.spo2Percent }.toHashSet()
        val newOxygen = importData.bloodOxygen.filter {
            oxygenKeys.add(it.timestamp to it.spo2Percent)
        }

        val cholesterolKeys = existingCholesterol.map { it.timestamp to it.totalCholesterol }.toHashSet()
        val newCholesterol = importData.cholesterol.filter {
            cholesterolKeys.add(it.timestamp to it.totalCholesterol)
        }

        val cycleKeys = existingCycleRecords.map { it.startEpochDay }.toHashSet()
        val newCycleRecords = importData.cycleRecords.filter { cycleKeys.add(it.startEpochDay) }

        val existingMedByKey = existingMeds.associateBy { it.name.trim().lowercase() to it.dosage.trim().lowercase() }
        val existingMedIdMap = mutableMapOf<Long, Long>()
        val seenNewMedKeys = mutableSetOf<Pair<String, String>>()
        val newMeds = mutableListOf<Pair<Long, Medication>>()

        for ((index, med) in importData.medications.withIndex()) {
            val origId = importData.medicationOriginalIds.getOrNull(index) ?: med.id
            val key = med.name.trim().lowercase() to med.dosage.trim().lowercase()
            val match = existingMedByKey[key]
            if (match != null) {
                existingMedIdMap[origId] = match.id
            } else if (seenNewMedKeys.add(key)) {
                newMeds.add(origId to med)
            }
        }

        val intakeKeys = existingIntakes.map {
            Triple(it.medicationName.trim().lowercase(), it.dosage.trim().lowercase(), it.scheduledTime)
        }.toHashSet()
        val newIntakes = importData.intakes.filter {
            intakeKeys.add(Triple(it.medicationName.trim().lowercase(), it.dosage.trim().lowercase(), it.scheduledTime))
        }

        val totalImported = importData.bloodPressure.size +
            importData.bloodSugar.size +
            importData.medications.size +
            importData.uricAcid.size +
            importData.intakes.size +
            importData.weight.size +
            importData.temperature.size +
            importData.bloodOxygen.size +
            importData.cholesterol.size +
            importData.cycleRecords.size
        val totalKept = newBp.size + newSugar.size + newMeds.size + newUric.size + newIntakes.size +
            newWeight.size + newTemperature.size + newOxygen.size + newCholesterol.size +
            newCycleRecords.size

        return DeduplicatedImportResult(
            newBloodPressure = newBp,
            newBloodSugar = newSugar,
            newMedications = newMeds,
            existingMedicationIdMap = existingMedIdMap,
            newUricAcid = newUric,
            newIntakes = newIntakes,
            skippedCount = totalImported - totalKept,
            newWeight = newWeight,
            newTemperature = newTemperature,
            newBloodOxygen = newOxygen,
            newCholesterol = newCholesterol,
            newCycleRecords = newCycleRecords
        )
    }
}
