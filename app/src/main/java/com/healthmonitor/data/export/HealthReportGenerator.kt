package com.healthmonitor.data.export

import android.content.Context
import android.graphics.pdf.PdfDocument
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.UricAcidMeasurement
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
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

    fun generatePdf(
        context: Context,
        bloodPressure: List<BloodPressureMeasurement>,
        bloodSugar: List<BloodSugarMeasurement>,
        uricAcid: List<UricAcidMeasurement>,
        medications: List<Medication>,
        outputFile: File
    ) {
        val density = context.resources.displayMetrics.density
        val pageWidth = (595.0f * density).toInt()
        val pageHeight = (842.0f * density).toInt()

        val document = PdfDocument()
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 12f * density
            isAntiAlias = true
        }
        val titlePaint = android.graphics.Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 18f * density
            isAntiAlias = true
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        }
        val sectionPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 14f * density
            isAntiAlias = true
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val exportDate = dateFormat.format(Date())

        var yPos = 40f * density
        var pageNumber = 0

        fun newPage(): PdfDocument.Page {
            pageNumber++
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            return document.startPage(pageInfo)
        }

        fun drawText(canvas: android.graphics.Canvas, text: String, x: Float, y: Float, p: android.graphics.Paint = paint) {
            canvas.drawText(text, x, y, p)
        }

        // ---------- Page 1: Header + BP stats ----------
        var page = newPage()
        var canvas = page.canvas

        drawText(canvas, "Health Monitor - Medical Report", 40f * density, yPos, titlePaint)
        yPos += 25f * density
        drawText(canvas, "Export date: $exportDate", 40f * density, yPos, paint)
        yPos += 40f * density

        drawText(canvas, "1. Blood Pressure Measurements", 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (bloodPressure.isEmpty()) {
            drawText(canvas, "No data", 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            val stats = calculateBloodPressureStats(bloodPressure)
            if (stats != null) {
                drawText(canvas, "  Count: ${stats.count}", 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, "  Avg Systolic: ${"%.1f".format(stats.avgSystolic)} mmHg", 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, "  Avg Diastolic: ${"%.1f".format(stats.avgDiastolic)} mmHg", 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, "  Avg Pulse: ${"%.0f".format(stats.avgPulse)} bpm", 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, "  Min/Max Systolic: ${stats.minSystolic}/${stats.maxSystolic} mmHg", 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, "  Normal readings: ${stats.normalPercent}%", 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, "  Morning: ${stats.morningCount}, Evening: ${stats.eveningCount}", 40f * density, yPos, paint); yPos += 25f * density
            }

            drawText(canvas, "  Recent readings (last 10):", 40f * density, yPos, paint); yPos += 18f * density
            bloodPressure.reversed().take(10).forEach { bp ->
                val dt = dateFormat.format(Date(bp.timestamp))
                drawText(canvas, "    $dt - ${bp.systolic}/${bp.diastolic} mmHg, pulse ${bp.pulse}", 40f * density, yPos, paint)
                yPos += 16f * density
                if (yPos > pageHeight - 60f * density) {
                    document.finishPage(page)
                    page = newPage()
                    canvas = page.canvas
                    yPos = 40f * density
                }
            }
        }

        document.finishPage(page)

        // ---------- Page 2: Blood Sugar ----------
        page = newPage()
        yPos = 40f * density

        drawText(canvas, "2. Blood Sugar Measurements", 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (bloodSugar.isEmpty()) {
            drawText(canvas, "No data", 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            bloodSugar.reversed().take(20).forEach { bs ->
                val dt = dateFormat.format(Date(bs.timestamp))
                val typeLabel = when (bs.measurementType) {
                    "fasting" -> "Fasting"
                    "before_meal" -> "Before meal"
                    "after_meal" -> "After meal"
                    "random" -> "Random"
                    else -> bs.measurementType
                }
                drawText(canvas, "  $dt - ${bs.glucoseLevel} mmol/L ($typeLabel)", 40f * density, yPos, paint)
                yPos += 16f * density
                if (yPos > pageHeight - 60f * density) {
                    document.finishPage(page)
                    page = newPage()
                    canvas = page.canvas
                    yPos = 40f * density
                }
            }
        }

        document.finishPage(page)

        // ---------- Page 3: Uric Acid + Medications ----------
        page = newPage()
        yPos = 40f * density

        drawText(canvas, "3. Uric Acid Measurements", 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (uricAcid.isEmpty()) {
            drawText(canvas, "No data", 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            uricAcid.reversed().take(20).forEach { ua ->
                val dt = dateFormat.format(Date(ua.timestamp))
                val unit = if (ua.uricAcidLevel > 20.0) "µmol/L" else "mg/dL"
                drawText(canvas, "  $dt - ${ua.uricAcidLevel} $unit", 40f * density, yPos, paint)
                yPos += 16f * density
                if (yPos > pageHeight - 60f * density) {
                    document.finishPage(page)
                    page = newPage()
                    canvas = page.canvas
                    yPos = 40f * density
                }
            }
        }

        yPos += 15f * density

        drawText(canvas, "4. Medications", 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (medications.isEmpty()) {
            drawText(canvas, "No data", 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            medications.forEach { med ->
                drawText(canvas, "  ${med.name} - ${med.dosage}, ${med.timesPerDay}x/day", 40f * density, yPos, paint)
                drawText(canvas, "    Stock: ${med.stockQuantity} (min ${med.minStockThreshold}), Purchase every ${med.purchaseIntervalDays} days", 60f * density, yPos, paint)
                yPos += 28f * density
                if (yPos > pageHeight - 60f * density) {
                    document.finishPage(page)
                    page = newPage()
                    canvas = page.canvas
                    yPos = 40f * density
                }
            }
        }

        document.finishPage(page)

        // Write to file
        outputFile.parentFile.mkdirs()
        try {
            FileOutputStream(outputFile).use { fos ->
                document.writeTo(fos)
            }
        } finally {
            document.close()
        }
    }
}
