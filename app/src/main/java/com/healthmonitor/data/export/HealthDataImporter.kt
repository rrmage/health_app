package com.healthmonitor.data.export

import org.kxml2.io.KXmlParser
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
    val intakes: List<MedicationIntake>,
    val weight: List<WeightMeasurement> = emptyList(),
    val temperature: List<BodyTemperatureMeasurement> = emptyList(),
    val bloodOxygen: List<BloodOxygenMeasurement> = emptyList(),
    val cholesterol: List<CholesterolMeasurement> = emptyList(),
    val cycleRecords: List<CycleRecord> = emptyList()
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
        val weight = mutableListOf<WeightMeasurement>()
        val temperature = mutableListOf<BodyTemperatureMeasurement>()
        val bloodOxygen = mutableListOf<BloodOxygenMeasurement>()
        val cholesterol = mutableListOf<CholesterolMeasurement>()
        val cycleRecords = mutableListOf<CycleRecord>()

        readHealthData(
            parser, bloodPressure, bloodSugar, medications, medicationOriginalIds,
            uricAcid, intakes, weight, temperature, bloodOxygen, cholesterol, cycleRecords
        )

        return ImportData(
            bloodPressure, bloodSugar, medications, medicationOriginalIds,
            uricAcid, intakes, weight, temperature, bloodOxygen, cholesterol, cycleRecords
        )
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
            if (version != "1.0" && version != "1.1" && version != "1.2") {
                warnings.add("Unknown version: $version (expected 1.0, 1.1 or 1.2)")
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
                    "WeightMeasurements" -> validateWeight(parser)
                    "BodyTemperatureMeasurements" -> validateBodyTemperature(parser)
                    "BloodOxygenMeasurements" -> validateBloodOxygen(parser)
                    "CholesterolMeasurements" -> validateCholesterol(parser)
                    "CycleRecords" -> validateCycleRecords(parser)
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
        intakes: MutableList<MedicationIntake>,
        weight: MutableList<WeightMeasurement>,
        temperature: MutableList<BodyTemperatureMeasurement>,
        bloodOxygen: MutableList<BloodOxygenMeasurement>,
        cholesterol: MutableList<CholesterolMeasurement>,
        cycleRecords: MutableList<CycleRecord>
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
                "WeightMeasurements" -> readWeight(parser, weight)
                "BodyTemperatureMeasurements" -> readBodyTemperature(parser, temperature)
                "BloodOxygenMeasurements" -> readBloodOxygen(parser, bloodOxygen)
                "CholesterolMeasurements" -> readCholesterol(parser, cholesterol)
                "CycleRecords" -> readCycleRecords(parser, cycleRecords)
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
        var scheduleType = "daily"
        var scheduleDaysOfWeek = ""
        var courseDays = 0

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
                    "ScheduleType" -> scheduleType = readStringTag(parser)
                    "ScheduleDaysOfWeek" -> scheduleDaysOfWeek = readStringTag(parser)
                    "CourseDays" -> courseDays = readIntTag(parser)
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
        if (timesPerDay <= 0 || timesPerDay > 24) {
            warnings.add("Invalid times per day for $name: $timesPerDay")
            timesPerDay = timesPerDay.coerceIn(1, 24)
        }
        if (stockQuantity < 0) {
            warnings.add("Invalid stock quantity for $name: $stockQuantity")
            stockQuantity = 0
        }
        if (scheduleType !in listOf("daily", "every_other_day", "weekly", "course")) {
            warnings.add("Invalid schedule type for $name: $scheduleType")
            scheduleType = "daily"
        }
        if (courseDays < 0) {
            warnings.add("Invalid course duration for $name: $courseDays")
            courseDays = 0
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
            reminderTimes = reminderTimes,
            scheduleType = scheduleType,
            scheduleDaysOfWeek = if (scheduleType == "weekly") {
                scheduleDaysOfWeek
                    .split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .filter { it in 1..7 }
                    .distinct()
                    .sorted()
                    .joinToString(",")
            } else "",
            courseDays = if (scheduleType == "course") courseDays else 0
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

    private fun validateWeight(parser: XmlPullParser) {
        parser.require(XmlPullParser.START_TAG, null, "WeightMeasurements")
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
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "WeightMeasurements") {
                break
            }
        }

        warnings.add("Found $count weight measurements")
        parser.require(XmlPullParser.END_TAG, null, "WeightMeasurements")
    }

    private fun readWeight(parser: XmlPullParser, list: MutableList<WeightMeasurement>) {
        parser.require(XmlPullParser.START_TAG, null, "WeightMeasurements")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Measurement") {
                list.add(readWeightMeasurement(parser))
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "WeightMeasurements") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "WeightMeasurements")
    }

    private fun readWeightMeasurement(parser: XmlPullParser): WeightMeasurement {
        parser.require(XmlPullParser.START_TAG, null, "Measurement")

        var weightKg = 0.0
        var heightCm = 0.0
        var timestamp = 0L
        var note = ""

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "WeightKg" -> weightKg = readDoubleTag(parser)
                    "HeightCm" -> heightCm = readDoubleTag(parser)
                    "Timestamp" -> timestamp = readLongTag(parser)
                    "Note" -> note = readStringTag(parser)
                    else -> skip(parser)
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Measurement") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "Measurement")

        if (weightKg <= 0.0 || weightKg > 500.0) {
            warnings.add("Invalid weight value: $weightKg")
            weightKg = weightKg.coerceIn(0.1, 500.0)
        }
        if (heightCm != 0.0 && (heightCm < 30.0 || heightCm > 260.0)) {
            warnings.add("Invalid height value: $heightCm")
            heightCm = 0.0
        }

        return WeightMeasurement(
            weightKg = weightKg,
            heightCm = heightCm,
            timestamp = timestamp,
            note = note
        )
    }

    private fun validateBodyTemperature(parser: XmlPullParser) {
        parser.require(XmlPullParser.START_TAG, null, "BodyTemperatureMeasurements")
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
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "BodyTemperatureMeasurements") {
                break
            }
        }

        warnings.add("Found $count body temperature measurements")
        parser.require(XmlPullParser.END_TAG, null, "BodyTemperatureMeasurements")
    }

    private fun validateBloodOxygen(parser: XmlPullParser) {
        parser.require(XmlPullParser.START_TAG, null, "BloodOxygenMeasurements")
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
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "BloodOxygenMeasurements") {
                break
            }
        }

        warnings.add("Found $count blood oxygen measurements")
        parser.require(XmlPullParser.END_TAG, null, "BloodOxygenMeasurements")
    }

    private fun validateCholesterol(parser: XmlPullParser) {
        parser.require(XmlPullParser.START_TAG, null, "CholesterolMeasurements")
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
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "CholesterolMeasurements") {
                break
            }
        }

        warnings.add("Found $count cholesterol measurements")
        parser.require(XmlPullParser.END_TAG, null, "CholesterolMeasurements")
    }

    private fun validateCycleRecords(parser: XmlPullParser) {
        parser.require(XmlPullParser.START_TAG, null, "CycleRecords")
        var count = 0

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "CycleRecord") {
                count++
                var depth = 1
                while (depth > 0) {
                    parser.next()
                    if (parser.eventType == XmlPullParser.START_TAG) depth++
                    if (parser.eventType == XmlPullParser.END_TAG) depth--
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "CycleRecords") {
                break
            }
        }

        warnings.add("Found $count cycle records")
        parser.require(XmlPullParser.END_TAG, null, "CycleRecords")
    }

    private fun readBodyTemperature(parser: XmlPullParser, list: MutableList<BodyTemperatureMeasurement>) {
        parser.require(XmlPullParser.START_TAG, null, "BodyTemperatureMeasurements")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Measurement") {
                list.add(readBodyTemperatureMeasurement(parser))
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "BodyTemperatureMeasurements") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "BodyTemperatureMeasurements")
    }

    private fun readBodyTemperatureMeasurement(parser: XmlPullParser): BodyTemperatureMeasurement {
        parser.require(XmlPullParser.START_TAG, null, "Measurement")

        var temperatureC = 0.0
        var timestamp = 0L
        var note = ""

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "TemperatureC" -> temperatureC = readDoubleTag(parser)
                    "Timestamp" -> timestamp = readLongTag(parser)
                    "Note" -> note = readStringTag(parser)
                    else -> skip(parser)
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Measurement") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "Measurement")

        if (temperatureC < 30.0 || temperatureC > 45.0) {
            warnings.add("Invalid temperature value: $temperatureC")
            temperatureC = temperatureC.coerceIn(30.0, 45.0)
        }

        return BodyTemperatureMeasurement(
            temperatureC = temperatureC,
            timestamp = timestamp,
            note = note
        )
    }

    private fun readBloodOxygen(parser: XmlPullParser, list: MutableList<BloodOxygenMeasurement>) {
        parser.require(XmlPullParser.START_TAG, null, "BloodOxygenMeasurements")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Measurement") {
                list.add(readBloodOxygenMeasurement(parser))
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "BloodOxygenMeasurements") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "BloodOxygenMeasurements")
    }

    private fun readBloodOxygenMeasurement(parser: XmlPullParser): BloodOxygenMeasurement {
        parser.require(XmlPullParser.START_TAG, null, "Measurement")

        var spo2Percent = 0
        var pulse = 0
        var timestamp = 0L
        var note = ""

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "Spo2Percent" -> spo2Percent = readIntTag(parser)
                    "Pulse" -> pulse = readIntTag(parser)
                    "Timestamp" -> timestamp = readLongTag(parser)
                    "Note" -> note = readStringTag(parser)
                    else -> skip(parser)
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Measurement") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "Measurement")

        if (spo2Percent < 50 || spo2Percent > 100) {
            warnings.add("Invalid SpO2 value: $spo2Percent")
            spo2Percent = spo2Percent.coerceIn(50, 100)
        }
        if (pulse != 0 && (pulse < 30 || pulse > 250)) {
            warnings.add("Invalid pulse value: $pulse")
            pulse = pulse.coerceIn(30, 250)
        }

        return BloodOxygenMeasurement(
            spo2Percent = spo2Percent,
            pulse = pulse,
            timestamp = timestamp,
            note = note
        )
    }

    private fun readCholesterol(parser: XmlPullParser, list: MutableList<CholesterolMeasurement>) {
        parser.require(XmlPullParser.START_TAG, null, "CholesterolMeasurements")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "Measurement") {
                list.add(readCholesterolMeasurement(parser))
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "CholesterolMeasurements") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "CholesterolMeasurements")
    }

    private fun readCholesterolMeasurement(parser: XmlPullParser): CholesterolMeasurement {
        parser.require(XmlPullParser.START_TAG, null, "Measurement")

        var totalCholesterol = 0.0
        var ldl = 0.0
        var hdl = 0.0
        var triglycerides = 0.0
        var timestamp = 0L
        var note = ""

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "TotalCholesterol" -> totalCholesterol = readDoubleTag(parser)
                    "Ldl" -> ldl = readDoubleTag(parser)
                    "Hdl" -> hdl = readDoubleTag(parser)
                    "Triglycerides" -> triglycerides = readDoubleTag(parser)
                    "Timestamp" -> timestamp = readLongTag(parser)
                    "Note" -> note = readStringTag(parser)
                    else -> skip(parser)
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "Measurement") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "Measurement")

        if (totalCholesterol < 0.5 || totalCholesterol > 20.0) {
            warnings.add("Invalid total cholesterol value: $totalCholesterol")
            totalCholesterol = totalCholesterol.coerceIn(0.5, 20.0)
        }
        fun clampFraction(value: Double, label: String): Double {
            return if (value < 0.0 || value > 20.0) {
                warnings.add("Invalid $label value: $value")
                value.coerceIn(0.0, 20.0)
            } else {
                value
            }
        }
        ldl = clampFraction(ldl, "LDL")
        hdl = clampFraction(hdl, "HDL")
        triglycerides = clampFraction(triglycerides, "triglycerides")

        return CholesterolMeasurement(
            totalCholesterol = totalCholesterol,
            ldl = ldl,
            hdl = hdl,
            triglycerides = triglycerides,
            timestamp = timestamp,
            note = note
        )
    }

    private fun readCycleRecords(parser: XmlPullParser, list: MutableList<CycleRecord>) {
        parser.require(XmlPullParser.START_TAG, null, "CycleRecords")

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "CycleRecord") {
                list.add(readCycleRecord(parser))
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "CycleRecords") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "CycleRecords")
    }

    private fun readCycleRecord(parser: XmlPullParser): CycleRecord {
        parser.require(XmlPullParser.START_TAG, null, "CycleRecord")

        var startEpochDay = 0L
        var endEpochDay: Long? = null
        var flowIntensity: String? = null
        var symptoms: String? = null
        var notes: String? = null
        var createdAt = System.currentTimeMillis()

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "StartEpochDay" -> startEpochDay = readLongTag(parser)
                    "EndEpochDay" -> {
                        val s = readStringTag(parser)
                        endEpochDay = if (s == "null" || s.isEmpty()) null else s.toLongOrNull()
                    }
                    "FlowIntensity" -> flowIntensity = readStringTag(parser).takeIf { it.isNotEmpty() }
                    "Symptoms" -> symptoms = readStringTag(parser).takeIf { it.isNotEmpty() }
                    "Notes" -> notes = readStringTag(parser).takeIf { it.isNotEmpty() }
                    "CreatedAt" -> createdAt = readLongTag(parser)
                    else -> skip(parser)
                }
            } else if (parser.eventType == XmlPullParser.END_TAG && parser.name == "CycleRecord") {
                break
            }
        }

        parser.require(XmlPullParser.END_TAG, null, "CycleRecord")

        return CycleRecord(
            startEpochDay = startEpochDay,
            endEpochDay = endEpochDay,
            flowIntensity = flowIntensity,
            symptoms = symptoms,
            notes = notes,
            createdAt = createdAt
        )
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
