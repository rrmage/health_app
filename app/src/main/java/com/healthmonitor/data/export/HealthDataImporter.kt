package com.healthmonitor.data.export

import org.kxml2.io.KXmlParser
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.MedicationIntake
import com.healthmonitor.data.model.UricAcidMeasurement
import org.xmlpull.v1.XmlPullParser
import java.io.Reader
import java.text.SimpleDateFormat
import java.util.*

data class ValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList(),
    val warnings: List<String> = emptyList()
)

data class ImportData(
    val bloodPressure: List<BloodPressureMeasurement>,
    val bloodSugar: List<BloodSugarMeasurement>,
    val medications: List<Medication>,
    /**
     * Original IDs from the exported XML, parallel to [medications].
     * Needed to re-map [MedicationIntake.medicationId] after Room re-assigns IDs.
     */
    val medicationOriginalIds: List<Long>,
    val uricAcid: List<UricAcidMeasurement>,
    val intakes: List<MedicationIntake>
)

class HealthDataImporter {

    private val errors = mutableListOf<String>()
    private val warnings = mutableListOf<String>()

    fun import(reader: Reader): ImportData {
        errors.clear()
        warnings.clear()

        val parser = KXmlParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(reader)
        parser.nextTag()

        val bloodPressure = mutableListOf<BloodPressureMeasurement>()
        val bloodSugar = mutableListOf<BloodSugarMeasurement>()
        val medications = mutableListOf<Medication>()
        val medicationOriginalIds = mutableListOf<Long>()
        val uricAcid = mutableListOf<UricAcidMeasurement>()
        val intakes = mutableListOf<MedicationIntake>()

        readHealthData(parser, bloodPressure, bloodSugar, medications, medicationOriginalIds, uricAcid, intakes)

        return ImportData(bloodPressure, bloodSugar, medications, medicationOriginalIds, uricAcid, intakes)
    }

    fun validate(reader: Reader): ValidationResult {
        errors.clear()
        warnings.clear()

        try {
            val parser = KXmlParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(reader)
            parser.nextTag()

            // Check root element
            val rootElement = parser.name
            if (rootElement != "HealthData") {
                errors.add("Invalid root element: expected 'HealthData', found '$rootElement'")
                return ValidationResult(false, errors, warnings)
            }

            // Check version
            val version = parser.getAttributeValue(null, "version")
            if (version != "1.0" && version != "1.1") {
                warnings.add("Unknown version: $version (expected 1.0 or 1.1)")
            }

            // Validate structure
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.END_TAG && parser.name == "HealthData") {
                    break
                }
                if (parser.eventType != XmlPullParser.START_TAG) continue

                when (parser.name) {
                    "BloodPressureMeasurements" -> validateBloodPressure(parser)
                    "BloodSugarMeasurements" -> validateBloodSugar(parser)
                    "Medications" -> validateMedications(parser)
                    "UricAcidMeasurements" -> validateUricAcid(parser)
                    "MedicationIntakes" -> validateIntakes(parser)
                    else -> skip(parser)
                }
            }

            return ValidationResult(errors.isEmpty(), errors, warnings)
        } catch (e: Exception) {
            errors.add("Parse error: ${e.message}")
            return ValidationResult(false, errors, warnings)
        }
    }

    private fun readHealthData(
        parser: XmlPullParser,
        bloodPressure: MutableList<BloodPressureMeasurement>,
        bloodSugar: MutableList<BloodSugarMeasurement>,
        medications: MutableList<Medication>,
        medicationOriginalIds: MutableList<Long>,
        uricAcid: MutableList<UricAcidMeasurement>,
        intakes: MutableList<MedicationIntake>
    ) {
        parser.require(XmlPullParser.START_TAG, null, "HealthData")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.END_TAG && parser.name == "HealthData") {
                break
            }
            if (parser.eventType != XmlPullParser.START_TAG) continue

            when (parser.name) {
                "BloodPressureMeasurements" -> readBloodPressure(parser, bloodPressure)
                "BloodSugarMeasurements" -> readBloodSugar(parser, bloodSugar)
                "Medications" -> readMedications(parser, medications, medicationOriginalIds)
                "UricAcidMeasurements" -> readUricAcid(parser, uricAcid)
                "MedicationIntakes" -> readIntakes(parser, intakes)
                else -> skip(parser)
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "HealthData")
    }

    private fun readBloodPressure(parser: XmlPullParser, list: MutableList<BloodPressureMeasurement>) {
        parser.require(XmlPullParser.START_TAG, null, "BloodPressureMeasurements")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Measurement") {
                list.add(readBloodPressureMeasurement(parser))
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "BloodPressureMeasurements") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "BloodPressureMeasurements")
    }

    private fun readBloodPressureMeasurement(parser: XmlPullParser): BloodPressureMeasurement {
        parser.require(XmlPullParser.START_TAG, null, "Measurement")

        var systolic = 0
        var diastolic = 0
        var pulse = 0
        var timestamp = 0L
        var note = ""
        var medicationNote = ""

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "Systolic" -> systolic = readIntTag(parser)
                    "Diastolic" -> diastolic = readIntTag(parser)
                    "Pulse" -> pulse = readIntTag(parser)
                    "Timestamp" -> timestamp = readLongTag(parser)
                    "Note" -> note = readStringTag(parser)
                    "MedicationNote" -> medicationNote = readStringTag(parser)
                    else -> skip(parser)
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Measurement") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "Measurement")

        // Validate
        if (systolic <= 0 || systolic > 300) {
            warnings.add("Invalid systolic value: $systolic")
            systolic = systolic.coerceIn(1, 300)
        }
        if (diastolic <= 0 || diastolic > 200) {
            warnings.add("Invalid diastolic value: $diastolic")
            diastolic = diastolic.coerceIn(1, 200)
        }
        if (pulse <= 0 || pulse > 250) {
            warnings.add("Invalid pulse value: $pulse")
            pulse = pulse.coerceIn(1, 250)
        }

        return BloodPressureMeasurement(
            systolic = systolic,
            diastolic = diastolic,
            pulse = pulse,
            timestamp = timestamp,
            note = note,
            medicationNote = medicationNote
        )
    }

    private fun readBloodSugar(parser: XmlPullParser, list: MutableList<BloodSugarMeasurement>) {
        parser.require(XmlPullParser.START_TAG, null, "BloodSugarMeasurements")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Measurement") {
                list.add(readBloodSugarMeasurement(parser))
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "BloodSugarMeasurements") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "BloodSugarMeasurements")
    }

    private fun readBloodSugarMeasurement(parser: XmlPullParser): BloodSugarMeasurement {
        parser.require(XmlPullParser.START_TAG, null, "Measurement")

        var glucoseLevel = 0.0
        var measurementType = "fasting"
        var timestamp = 0L
        var note = ""
        var medicationNote = ""
        var foodNote = ""
        var breadUnits = 0.0

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "GlucoseLevel" -> glucoseLevel = readDoubleTag(parser)
                    "MeasurementType" -> measurementType = readStringTag(parser)
                    "Timestamp" -> timestamp = readLongTag(parser)
                    "Note" -> note = readStringTag(parser)
                    "MedicationNote" -> medicationNote = readStringTag(parser)
                    "FoodNote" -> foodNote = readStringTag(parser)
                    "BreadUnits" -> breadUnits = readDoubleTag(parser)
                    else -> skip(parser)
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Measurement") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "Measurement")

        // Validate
        if (glucoseLevel <= 0 || glucoseLevel > 50) {
            warnings.add("Invalid glucose level: $glucoseLevel")
            glucoseLevel = glucoseLevel.coerceIn(0.1, 50.0)
        }
        if (measurementType !in listOf("fasting", "before_meal", "after_meal", "random")) {
            warnings.add("Invalid measurement type: $measurementType")
            measurementType = "fasting"
        }
        if (breadUnits < 0 || breadUnits > 20) {
            warnings.add("Invalid bread units: $breadUnits")
            breadUnits = breadUnits.coerceIn(0.0, 20.0)
        }

        return BloodSugarMeasurement(
            glucoseLevel = glucoseLevel,
            measurementType = measurementType,
            timestamp = timestamp,
            note = note,
            medicationNote = medicationNote,
            foodNote = foodNote,
            breadUnits = breadUnits
        )
    }

    private fun readMedications(
        parser: XmlPullParser,
        list: MutableList<Medication>,
        originalIds: MutableList<Long>
    ) {
        parser.require(XmlPullParser.START_TAG, null, "Medications")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Medication") {
                val med = readMedication(parser)
                list.add(med)
                originalIds.add(med.id)
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Medications") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "Medications")
    }

    private fun readMedication(parser: XmlPullParser): Medication {
        parser.require(XmlPullParser.START_TAG, null, "Medication")

        var id = 0L
        var name = ""
        var dosage = ""
        var timesPerDay = 1
        var stockQuantity = 0
        var minStockThreshold = 5
        var lastPurchaseDate = 0L
        var purchaseIntervalDays = 30
        var reminderEnabled = true
        var reminderTimes = emptyList<String>()

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "Id" -> id = readLongTag(parser)
                    "Name" -> name = readStringTag(parser)
                    "Dosage" -> dosage = readStringTag(parser)
                    "TimesPerDay" -> timesPerDay = readIntTag(parser)
                    "StockQuantity" -> stockQuantity = readIntTag(parser)
                    "MinStockThreshold" -> minStockThreshold = readIntTag(parser)
                    "LastPurchaseDate" -> lastPurchaseDate = readLongTag(parser)
                    "PurchaseIntervalDays" -> purchaseIntervalDays = readIntTag(parser)
                    "ReminderEnabled" -> reminderEnabled = readStringTag(parser).toBoolean()
                    "ReminderTimes" -> reminderTimes = readStringTag(parser).split("|").filter { it.isNotEmpty() }
                    else -> skip(parser)
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Medication") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "Medication")

        // Validate
        if (name.isBlank()) {
            warnings.add("Medication with empty name, skipping")
            name = "Unknown"
        }
        if (timesPerDay <= 0 || timesPerDay > 10) {
            warnings.add("Invalid times per day for $name: $timesPerDay")
            timesPerDay = timesPerDay.coerceIn(1, 10)
        }
        if (stockQuantity < 0) {
            warnings.add("Invalid stock quantity for $name: $stockQuantity")
            stockQuantity = 0
        }

        return Medication(
            id = id,
            name = name,
            dosage = dosage,
            timesPerDay = timesPerDay,
            stockQuantity = stockQuantity,
            minStockThreshold = minStockThreshold,
            lastPurchaseDate = lastPurchaseDate,
            purchaseIntervalDays = purchaseIntervalDays,
            reminderEnabled = reminderEnabled,
            reminderTimes = reminderTimes
        )
    }

    private fun validateBloodPressure(parser: XmlPullParser) {
        parser.require(XmlPullParser.START_TAG, null, "BloodPressureMeasurements")
        var count = 0

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Measurement") {
                count++
                // Skip to end of measurement
                var depth = 1
                while (depth > 0) {
                    parser.next()
                    if (parser.eventType == XmlPullParser.START_TAG) depth++
                    if (parser.eventType == XmlPullParser.END_TAG) depth--
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "BloodPressureMeasurements") {
                break
            }
        }

        warnings.add("Found $count blood pressure measurements")
        parser.require(XmlPullParser.END_TAG, null, "BloodPressureMeasurements")
    }

    private fun validateBloodSugar(parser: XmlPullParser) {
        parser.require(XmlPullParser.START_TAG, null, "BloodSugarMeasurements")
        var count = 0

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Measurement") {
                count++
                var depth = 1
                while (depth > 0) {
                    parser.next()
                    if (parser.eventType == XmlPullParser.START_TAG) depth++
                    if (parser.eventType == XmlPullParser.END_TAG) depth--
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "BloodSugarMeasurements") {
                break
            }
        }

        warnings.add("Found $count blood sugar measurements")
        parser.require(XmlPullParser.END_TAG, null, "BloodSugarMeasurements")
    }

    private fun validateMedications(parser: XmlPullParser) {
        parser.require(XmlPullParser.START_TAG, null, "Medications")
        var count = 0

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Medication") {
                count++
                var depth = 1
                while (depth > 0) {
                    parser.next()
                    if (parser.eventType == XmlPullParser.START_TAG) depth++
                    if (parser.eventType == XmlPullParser.END_TAG) depth--
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Medications") {
                break
            }
        }

        warnings.add("Found $count medications")
        parser.require(XmlPullParser.END_TAG, null, "Medications")
    }

    private fun readIntTag(parser: XmlPullParser): Int {
        parser.require(XmlPullParser.START_TAG, null, parser.name)
        val value = readText(parser).toIntOrNull() ?: 0
        parser.require(XmlPullParser.END_TAG, null, parser.name)
        return value
    }

    private fun readLongTag(parser: XmlPullParser): Long {
        parser.require(XmlPullParser.START_TAG, null, parser.name)
        val value = readText(parser).toLongOrNull() ?: 0L
        parser.require(XmlPullParser.END_TAG, null, parser.name)
        return value
    }

    private fun readDoubleTag(parser: XmlPullParser): Double {
        parser.require(XmlPullParser.START_TAG, null, parser.name)
        val value = readText(parser).toDoubleOrNull() ?: 0.0
        parser.require(XmlPullParser.END_TAG, null, parser.name)
        return value
    }

    private fun readStringTag(parser: XmlPullParser): String {
        parser.require(XmlPullParser.START_TAG, null, parser.name)
        val value = readText(parser)
        parser.require(XmlPullParser.END_TAG, null, parser.name)
        return value
    }

    private fun readText(parser: XmlPullParser): String {
        var result = ""
        if (parser.next() == XmlPullParser.TEXT) {
            result = parser.text
            parser.nextTag()
        }
        return result
    }

    private fun validateUricAcid(parser: XmlPullParser) {
        parser.require(XmlPullParser.START_TAG, null, "UricAcidMeasurements")
        var count = 0

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Measurement") {
                count++
                var depth = 1
                while (depth > 0) {
                    parser.next()
                    if (parser.eventType == XmlPullParser.START_TAG) depth++
                    if (parser.eventType == XmlPullParser.END_TAG) depth--
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "UricAcidMeasurements") {
                break
            }
        }

        warnings.add("Found $count uric acid measurements")
        parser.require(XmlPullParser.END_TAG, null, "UricAcidMeasurements")
    }

    private fun validateIntakes(parser: XmlPullParser) {
        parser.require(XmlPullParser.START_TAG, null, "MedicationIntakes")
        var count = 0

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Intake") {
                count++
                var depth = 1
                while (depth > 0) {
                    parser.next()
                    if (parser.eventType == XmlPullParser.START_TAG) depth++
                    if (parser.eventType == XmlPullParser.END_TAG) depth--
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "MedicationIntakes") {
                break
            }
        }

        warnings.add("Found $count medication intake logs")
        parser.require(XmlPullParser.END_TAG, null, "MedicationIntakes")
    }

    private fun readUricAcid(parser: XmlPullParser, list: MutableList<UricAcidMeasurement>) {
        parser.require(XmlPullParser.START_TAG, null, "UricAcidMeasurements")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Measurement") {
                list.add(readUricAcidMeasurement(parser))
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "UricAcidMeasurements") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "UricAcidMeasurements")
    }

    private fun readUricAcidMeasurement(parser: XmlPullParser): UricAcidMeasurement {
        parser.require(XmlPullParser.START_TAG, null, "Measurement")

        var uricAcidLevel = 0.0
        var timestamp = 0L
        var note = ""

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "UricAcidLevel" -> uricAcidLevel = readDoubleTag(parser)
                    "Timestamp" -> timestamp = readLongTag(parser)
                    "Note" -> note = readStringTag(parser)
                    else -> skip(parser)
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Measurement") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "Measurement")

        if (uricAcidLevel <= 0 || uricAcidLevel > 2000) {
            warnings.add("Invalid uric acid level: $uricAcidLevel")
            uricAcidLevel = uricAcidLevel.coerceIn(0.1, 2000.0)
        }

        return UricAcidMeasurement(
            uricAcidLevel = uricAcidLevel,
            timestamp = timestamp,
            note = note
        )
    }

    private fun readIntakes(parser: XmlPullParser, list: MutableList<MedicationIntake>) {
        parser.require(XmlPullParser.START_TAG, null, "MedicationIntakes")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Intake") {
                list.add(readIntakeRecord(parser))
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "MedicationIntakes") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "MedicationIntakes")
    }

    private fun readIntakeRecord(parser: XmlPullParser): MedicationIntake {
        parser.require(XmlPullParser.START_TAG, null, "Intake")

        var medicationId = 0L
        var medicationName = ""
        var dosage = ""
        var scheduledTime = 0L
        var takenTime: Long? = null
        var isTaken = false
        var note = ""

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "MedicationId" -> medicationId = readLongTag(parser)
                    "MedicationName" -> medicationName = readStringTag(parser)
                    "Dosage" -> dosage = readStringTag(parser)
                    "ScheduledTime" -> scheduledTime = readLongTag(parser)
                    "TakenTime" -> {
                        val s = readStringTag(parser)
                        takenTime = if (s == "null" || s.isEmpty()) null else s.toLongOrNull()
                    }
                    "IsTaken" -> isTaken = readStringTag(parser).toBoolean()
                    "Note" -> note = readStringTag(parser)
                    else -> skip(parser)
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Intake") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "Intake")

        return MedicationIntake(
            medicationId = medicationId,
            medicationName = medicationName,
            dosage = dosage,
            scheduledTime = scheduledTime,
            takenTime = takenTime,
            isTaken = isTaken,
            note = note
        )
    }

    private fun skip(parser: XmlPullParser) {
        if (parser.eventType != XmlPullParser.START_TAG) return
        var depth = 1
        while (depth != 0) {
            when (parser.next()) {
                XmlPullParser.END_TAG -> depth--
                XmlPullParser.START_TAG -> depth++
            }
        }
    }

    fun getLastError(): String {
        return errors.joinToString("\n")
    }
}
