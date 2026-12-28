package com.healthmonitor.data.export

import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.UricAcidMeasurement
import java.io.Writer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BloodPressureStats(
    val count: Int,
    val avgSystolic: Double,
    val avgDiastolic: Double,
    val avgPulse: Double,
    val minSystolic: Int,
    val maxSystolic: Int,
    val normalPercent: Int,
    val morningCount: Int,
    val eveningCount: Int
)

object HealthReportGenerator {

    fun calculateBloodPressureStats(measurements: List<BloodPressureMeasurement>): BloodPressureStats? {
        if (measurements.isEmpty()) return null
        val count = measurements.size
        val avgSys = measurements.map { it.systolic }.average()
        val avgDia = measurements.map { it.diastolic }.average()
        val avgPulse = measurements.map { it.pulse }.average()
        val minSys = measurements.minOf { it.systolic }
        val maxSys = measurements.maxOf { it.systolic }
        val normalCount = measurements.count { it.systolic in 90..129 && it.diastolic in 60..84 }
        val cal = java.util.Calendar.getInstance()
        var morning = 0
        var evening = 0
        measurements.forEach {
            cal.timeInMillis = it.timestamp
            val hour = cal.get(java.util.Calendar.HOUR_OF_DAY)
            if (hour in 5..11) morning++
            else if (hour >= 17 || hour < 5) evening++
        }
        return BloodPressureStats(
            count = count,
            avgSystolic = avgSys,
            avgDiastolic = avgDia,
            avgPulse = avgPulse,
            minSystolic = minSys,
            maxSystolic = maxSys,
            normalPercent = (normalCount * 100) / count,
            morningCount = morning,
            eveningCount = evening
        )
    }

    fun exportCsv(
        bloodPressure: List<BloodPressureMeasurement>,
        bloodSugar: List<BloodSugarMeasurement>,
        uricAcid: List<UricAcidMeasurement>,
        medications: List<Medication>,
        writer: Writer
    ) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        writer.appendLine("Category,DateTime,Value1,Value2,Value3,Note")

        bloodPressure.sortedByDescending { it.timestamp }.forEach { bp ->
            val dt = dateFormat.format(Date(bp.timestamp))
            writer.appendLine("BloodPressure,$dt,${bp.systolic},${bp.diastolic},${bp.pulse},${escapeCsv(bp.note)}")
        }
        bloodSugar.sortedByDescending { it.timestamp }.forEach { bs ->
            val dt = dateFormat.format(Date(bs.timestamp))
            writer.appendLine("BloodSugar,$dt,${bs.glucoseLevel},${escapeCsv(bs.measurementType)},,${escapeCsv(bs.note)}")
        }
        uricAcid.sortedByDescending { it.timestamp }.forEach { ua ->
            val dt = dateFormat.format(Date(ua.timestamp))
            writer.appendLine("UricAcid,$dt,${ua.uricAcidLevel},,,${escapeCsv(ua.note)}")
        }
        medications.forEach { med ->
            writer.appendLine("Medication,,${escapeCsv(med.name)},${escapeCsv(med.dosage)},${med.timesPerDay}/day,stock=${med.stockQuantity}")
        }
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
