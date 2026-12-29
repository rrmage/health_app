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
import org.kxml2.io.KXmlSerializer
import java.io.Writer
import java.text.SimpleDateFormat
import java.util.*

class HealthDataExporter {

    fun export(
        bloodPressure: List<BloodPressureMeasurement>,
        bloodSugar: List<BloodSugarMeasurement>,
        medications: List<Medication>,
        uricAcid: List<UricAcidMeasurement>,
        intakes: List<MedicationIntake>,
        writer: Writer,
        weight: List<WeightMeasurement> = emptyList(),
        temperature: List<BodyTemperatureMeasurement> = emptyList(),
        bloodOxygen: List<BloodOxygenMeasurement> = emptyList(),
        cholesterol: List<CholesterolMeasurement> = emptyList(),
        cycleRecords: List<CycleRecord> = emptyList()
    ) {
        val xml = KXmlSerializer()
        xml.setOutput(writer)
        xml.startDocument("UTF-8", true)
        xml.startTag(null, "HealthData")
        xml.attribute(null, "version", "1.2")
        xml.attribute(null, "exportDate", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))

        // Blood Pressure
        xml.startTag(null, "BloodPressureMeasurements")
        bloodPressure.forEach { bp ->
            xml.startTag(null, "Measurement")
            xml.startTag(null, "Systolic").text(bp.systolic.toString()).endTag(null, "Systolic")
            xml.startTag(null, "Diastolic").text(bp.diastolic.toString()).endTag(null, "Diastolic")
            xml.startTag(null, "Pulse").text(bp.pulse.toString()).endTag(null, "Pulse")
            xml.startTag(null, "Timestamp").text(bp.timestamp.toString()).endTag(null, "Timestamp")
            xml.startTag(null, "Note").text(bp.note).endTag(null, "Note")
            xml.startTag(null, "MedicationNote").text(bp.medicationNote).endTag(null, "MedicationNote")
            xml.endTag(null, "Measurement")
        }
        xml.endTag(null, "BloodPressureMeasurements")

        // Blood Sugar
        xml.startTag(null, "BloodSugarMeasurements")
        bloodSugar.forEach { bs ->
            xml.startTag(null, "Measurement")
            xml.startTag(null, "GlucoseLevel").text(bs.glucoseLevel.toString()).endTag(null, "GlucoseLevel")
            xml.startTag(null, "MeasurementType").text(bs.measurementType).endTag(null, "MeasurementType")
            xml.startTag(null, "Timestamp").text(bs.timestamp.toString()).endTag(null, "Timestamp")
            xml.startTag(null, "Note").text(bs.note).endTag(null, "Note")
            xml.startTag(null, "MedicationNote").text(bs.medicationNote).endTag(null, "MedicationNote")
            xml.startTag(null, "FoodNote").text(bs.foodNote).endTag(null, "FoodNote")
            xml.startTag(null, "BreadUnits").text(bs.breadUnits.toString()).endTag(null, "BreadUnits")
            xml.endTag(null, "Measurement")
        }
        xml.endTag(null, "BloodSugarMeasurements")

        // Medications
        xml.startTag(null, "Medications")
        medications.forEach { med ->
            xml.startTag(null, "Medication")
            xml.startTag(null, "Id").text(med.id.toString()).endTag(null, "Id")
            xml.startTag(null, "Name").text(med.name).endTag(null, "Name")
            xml.startTag(null, "Dosage").text(med.dosage).endTag(null, "Dosage")
            xml.startTag(null, "TimesPerDay").text(med.timesPerDay.toString()).endTag(null, "TimesPerDay")
            xml.startTag(null, "StockQuantity").text(med.stockQuantity.toString()).endTag(null, "StockQuantity")
            xml.startTag(null, "MinStockThreshold").text(med.minStockThreshold.toString()).endTag(null, "MinStockThreshold")
            xml.startTag(null, "LastPurchaseDate").text(med.lastPurchaseDate.toString()).endTag(null, "LastPurchaseDate")
            xml.startTag(null, "PurchaseIntervalDays").text(med.purchaseIntervalDays.toString()).endTag(null, "PurchaseIntervalDays")
            xml.startTag(null, "ReminderEnabled").text(med.reminderEnabled.toString()).endTag(null, "ReminderEnabled")
            xml.startTag(null, "ReminderTimes").text(med.reminderTimes.joinToString("|")).endTag(null, "ReminderTimes")
            xml.startTag(null, "ScheduleType").text(med.scheduleType).endTag(null, "ScheduleType")
            xml.startTag(null, "ScheduleDaysOfWeek").text(med.scheduleDaysOfWeek).endTag(null, "ScheduleDaysOfWeek")
            xml.startTag(null, "CourseDays").text(med.courseDays.toString()).endTag(null, "CourseDays")
            xml.endTag(null, "Medication")
        }
        xml.endTag(null, "Medications")

        // Uric Acid
        xml.startTag(null, "UricAcidMeasurements")
        uricAcid.forEach { ua ->
            xml.startTag(null, "Measurement")
            xml.startTag(null, "UricAcidLevel").text(ua.uricAcidLevel.toString()).endTag(null, "UricAcidLevel")
            xml.startTag(null, "Timestamp").text(ua.timestamp.toString()).endTag(null, "Timestamp")
            xml.startTag(null, "Note").text(ua.note).endTag(null, "Note")
            xml.endTag(null, "Measurement")
        }
        xml.endTag(null, "UricAcidMeasurements")

        // Medication Intakes
        xml.startTag(null, "MedicationIntakes")
        intakes.forEach { intake ->
            xml.startTag(null, "Intake")
            xml.startTag(null, "MedicationId").text(intake.medicationId.toString()).endTag(null, "MedicationId")
            xml.startTag(null, "MedicationName").text(intake.medicationName).endTag(null, "MedicationName")
            xml.startTag(null, "Dosage").text(intake.dosage).endTag(null, "Dosage")
            xml.startTag(null, "ScheduledTime").text(intake.scheduledTime.toString()).endTag(null, "ScheduledTime")
            xml.startTag(null, "TakenTime").text(intake.takenTime?.toString() ?: "null").endTag(null, "TakenTime")
            xml.startTag(null, "IsTaken").text(intake.isTaken.toString()).endTag(null, "IsTaken")
            xml.startTag(null, "Note").text(intake.note).endTag(null, "Note")
            xml.endTag(null, "Intake")
        }
        xml.endTag(null, "MedicationIntakes")

        // Weight / BMI
        xml.startTag(null, "WeightMeasurements")
        weight.forEach { w ->
            xml.startTag(null, "Measurement")
            xml.startTag(null, "WeightKg").text(w.weightKg.toString()).endTag(null, "WeightKg")
            xml.startTag(null, "HeightCm").text(w.heightCm.toString()).endTag(null, "HeightCm")
            xml.startTag(null, "Timestamp").text(w.timestamp.toString()).endTag(null, "Timestamp")
            xml.startTag(null, "Note").text(w.note).endTag(null, "Note")
            xml.endTag(null, "Measurement")
        }
        xml.endTag(null, "WeightMeasurements")

        // Body Temperature
        xml.startTag(null, "BodyTemperatureMeasurements")
        temperature.forEach { t ->
            xml.startTag(null, "Measurement")
            xml.startTag(null, "TemperatureC").text(t.temperatureC.toString()).endTag(null, "TemperatureC")
            xml.startTag(null, "Timestamp").text(t.timestamp.toString()).endTag(null, "Timestamp")
            xml.startTag(null, "Note").text(t.note).endTag(null, "Note")
            xml.endTag(null, "Measurement")
        }
        xml.endTag(null, "BodyTemperatureMeasurements")

        // Blood Oxygen (SpO2)
        xml.startTag(null, "BloodOxygenMeasurements")
        bloodOxygen.forEach { o ->
            xml.startTag(null, "Measurement")
            xml.startTag(null, "Spo2Percent").text(o.spo2Percent.toString()).endTag(null, "Spo2Percent")
            xml.startTag(null, "Pulse").text(o.pulse.toString()).endTag(null, "Pulse")
            xml.startTag(null, "Timestamp").text(o.timestamp.toString()).endTag(null, "Timestamp")
            xml.startTag(null, "Note").text(o.note).endTag(null, "Note")
            xml.endTag(null, "Measurement")
        }
        xml.endTag(null, "BloodOxygenMeasurements")

        // Cholesterol
        xml.startTag(null, "CholesterolMeasurements")
        cholesterol.forEach { c ->
            xml.startTag(null, "Measurement")
            xml.startTag(null, "TotalCholesterol").text(c.totalCholesterol.toString()).endTag(null, "TotalCholesterol")
            xml.startTag(null, "Ldl").text(c.ldl.toString()).endTag(null, "Ldl")
            xml.startTag(null, "Hdl").text(c.hdl.toString()).endTag(null, "Hdl")
            xml.startTag(null, "Triglycerides").text(c.triglycerides.toString()).endTag(null, "Triglycerides")
            xml.startTag(null, "Timestamp").text(c.timestamp.toString()).endTag(null, "Timestamp")
            xml.startTag(null, "Note").text(c.note).endTag(null, "Note")
            xml.endTag(null, "Measurement")
        }
        xml.endTag(null, "CholesterolMeasurements")

        // Cycle Records
        xml.startTag(null, "CycleRecords")
        cycleRecords.forEach { cr ->
            xml.startTag(null, "CycleRecord")
            xml.startTag(null, "StartEpochDay").text(cr.startEpochDay.toString()).endTag(null, "StartEpochDay")
            xml.startTag(null, "EndEpochDay").text(cr.endEpochDay?.toString() ?: "null").endTag(null, "EndEpochDay")
            xml.startTag(null, "FlowIntensity").text(cr.flowIntensity ?: "").endTag(null, "FlowIntensity")
            xml.startTag(null, "Symptoms").text(cr.symptoms ?: "").endTag(null, "Symptoms")
            xml.startTag(null, "Notes").text(cr.notes ?: "").endTag(null, "Notes")
            xml.startTag(null, "CreatedAt").text(cr.createdAt.toString()).endTag(null, "CreatedAt")
            xml.endTag(null, "CycleRecord")
        }
        xml.endTag(null, "CycleRecords")

        xml.endTag(null, "HealthData")
        xml.endDocument()
        xml.flush()
    }
}
