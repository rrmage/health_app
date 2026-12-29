package com.healthmonitor.data.export

import android.content.Context
import android.graphics.pdf.PdfDocument
import com.healthmonitor.R
import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import java.io.File
import java.io.FileOutputStream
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
        writer: Writer,
        weight: List<WeightMeasurement> = emptyList(),
        temperature: List<BodyTemperatureMeasurement> = emptyList(),
        bloodOxygen: List<BloodOxygenMeasurement> = emptyList(),
        cholesterol: List<CholesterolMeasurement> = emptyList()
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
        weight.sortedByDescending { it.timestamp }.forEach { w ->
            val dt = dateFormat.format(Date(w.timestamp))
            writer.appendLine("Weight,$dt,${w.weightKg},${w.heightCm},,${escapeCsv(w.note)}")
        }
        temperature.sortedByDescending { it.timestamp }.forEach { t ->
            val dt = dateFormat.format(Date(t.timestamp))
            writer.appendLine("Temperature,$dt,${t.temperatureC},,,${escapeCsv(t.note)}")
        }
        bloodOxygen.sortedByDescending { it.timestamp }.forEach { o ->
            val dt = dateFormat.format(Date(o.timestamp))
            writer.appendLine("BloodOxygen,$dt,${o.spo2Percent},${o.pulse},,${escapeCsv(o.note)}")
        }
        cholesterol.sortedByDescending { it.timestamp }.forEach { c ->
            val dt = dateFormat.format(Date(c.timestamp))
            writer.appendLine(
                "Cholesterol,$dt,${c.totalCholesterol},${c.ldl},${c.hdl}," +
                    escapeCsv("triglycerides=${c.triglycerides}; ${c.note}")
            )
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
        outputFile: File,
        weight: List<WeightMeasurement> = emptyList(),
        temperature: List<BodyTemperatureMeasurement> = emptyList(),
        bloodOxygen: List<BloodOxygenMeasurement> = emptyList(),
        cholesterol: List<CholesterolMeasurement> = emptyList()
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

        drawText(canvas, context.getString(R.string.pdf_title), 40f * density, yPos, titlePaint)
        yPos += 25f * density
        drawText(canvas, context.getString(R.string.pdf_export_date, exportDate), 40f * density, yPos, paint)
        yPos += 40f * density

        drawText(canvas, context.getString(R.string.pdf_bp_section), 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (bloodPressure.isEmpty()) {
            drawText(canvas, context.getString(R.string.pdf_no_data), 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            val stats = calculateBloodPressureStats(bloodPressure)
            if (stats != null) {
                drawText(canvas, context.getString(R.string.pdf_bp_count, stats.count), 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, context.getString(R.string.pdf_bp_avg_systolic, String.format(Locale.US, "%.1f", stats.avgSystolic)), 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, context.getString(R.string.pdf_bp_avg_diastolic, String.format(Locale.US, "%.1f", stats.avgDiastolic)), 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, context.getString(R.string.pdf_bp_avg_pulse, String.format(Locale.US, "%.0f", stats.avgPulse)), 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, context.getString(R.string.pdf_bp_min_max_systolic, stats.minSystolic, stats.maxSystolic), 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, context.getString(R.string.pdf_bp_normal_readings, stats.normalPercent), 40f * density, yPos, paint); yPos += 18f * density
                drawText(canvas, context.getString(R.string.pdf_bp_morning_evening, stats.morningCount, stats.eveningCount), 40f * density, yPos, paint); yPos += 25f * density
            }

            drawText(canvas, context.getString(R.string.pdf_bp_recent), 40f * density, yPos, paint); yPos += 18f * density
            bloodPressure.reversed().take(10).forEach { bp ->
                val dt = dateFormat.format(Date(bp.timestamp))
                drawText(canvas, context.getString(R.string.pdf_bp_reading, dt, bp.systolic, bp.diastolic, bp.pulse), 40f * density, yPos, paint)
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

        drawText(canvas, context.getString(R.string.pdf_sugar_section), 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (bloodSugar.isEmpty()) {
            drawText(canvas, context.getString(R.string.pdf_no_data), 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            bloodSugar.reversed().take(20).forEach { bs ->
                val dt = dateFormat.format(Date(bs.timestamp))
                val typeLabel = when (bs.measurementType) {
                    "fasting" -> context.getString(R.string.pdf_type_fasting)
                    "before_meal" -> context.getString(R.string.pdf_type_before_meal)
                    "after_meal" -> context.getString(R.string.pdf_type_after_meal)
                    "random" -> context.getString(R.string.pdf_type_random)
                    else -> bs.measurementType
                }
                drawText(canvas, context.getString(R.string.pdf_sugar_reading, dt, bs.glucoseLevel, typeLabel), 40f * density, yPos, paint)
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

        drawText(canvas, context.getString(R.string.pdf_uric_section), 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (uricAcid.isEmpty()) {
            drawText(canvas, context.getString(R.string.pdf_no_data), 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            uricAcid.reversed().take(20).forEach { ua ->
                val dt = dateFormat.format(Date(ua.timestamp))
                val unit = if (ua.uricAcidLevel > 20.0) context.getString(R.string.pdf_unit_micromol) else context.getString(R.string.pdf_unit_mgdl)
                drawText(canvas, context.getString(R.string.pdf_uric_reading, dt, ua.uricAcidLevel, unit), 40f * density, yPos, paint)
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

        drawText(canvas, context.getString(R.string.pdf_meds_section), 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (medications.isEmpty()) {
            drawText(canvas, context.getString(R.string.pdf_no_data), 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            medications.forEach { med ->
                drawText(canvas, context.getString(R.string.pdf_med_reading, med.name, med.dosage, med.timesPerDay), 40f * density, yPos, paint)
                drawText(canvas, context.getString(R.string.pdf_med_stock, med.stockQuantity, med.minStockThreshold, med.purchaseIntervalDays), 60f * density, yPos, paint)
                yPos += 28f * density
                if (yPos > pageHeight - 60f * density) {
                    document.finishPage(page)
                    page = newPage()
                    canvas = page.canvas
                    yPos = 40f * density
                }
            }
        }

        yPos += 15f * density
        if (yPos > pageHeight - 90f * density) {
            document.finishPage(page)
            page = newPage()
            canvas = page.canvas
            yPos = 40f * density
        }

        drawText(canvas, context.getString(R.string.pdf_weight_section), 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (weight.isEmpty()) {
            drawText(canvas, context.getString(R.string.pdf_no_data), 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            weight.reversed().take(20).forEach { w ->
                val dt = dateFormat.format(Date(w.timestamp))
                val bmi = if (w.bmi > 0.0) String.format(Locale.US, "%.1f", w.bmi) else "-"
                drawText(canvas, context.getString(R.string.pdf_weight_reading, dt, w.weightKg, bmi), 40f * density, yPos, paint)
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

        // ---------- Page 4: Temperature, SpO2, Cholesterol ----------
        page = newPage()
        yPos = 40f * density

        fun ensureSpace(linesNeeded: Int = 2, lineHeight: Float = 16f) {
            if (yPos > pageHeight - (linesNeeded * lineHeight + 50f) * density) {
                document.finishPage(page)
                page = newPage()
                canvas = page.canvas
                yPos = 40f * density
            }
        }

        drawText(canvas, context.getString(R.string.pdf_temperature_section), 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (temperature.isEmpty()) {
            drawText(canvas, context.getString(R.string.pdf_no_data), 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            temperature.reversed().take(20).forEach { t ->
                ensureSpace()
                val dt = dateFormat.format(Date(t.timestamp))
                val tempText = String.format(Locale.US, "%.1f", t.temperatureC)
                drawText(canvas, context.getString(R.string.pdf_temperature_reading, dt, tempText), 40f * density, yPos, paint)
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
        ensureSpace(2)
        drawText(canvas, context.getString(R.string.pdf_oxygen_section), 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (bloodOxygen.isEmpty()) {
            drawText(canvas, context.getString(R.string.pdf_no_data), 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            bloodOxygen.reversed().take(20).forEach { o ->
                val dt = dateFormat.format(Date(o.timestamp))
                drawText(
                    canvas,
                    context.getString(R.string.pdf_oxygen_reading, dt, o.spo2Percent, o.pulse),
                    40f * density,
                    yPos,
                    paint
                )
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
        ensureSpace(2)
        drawText(canvas, context.getString(R.string.pdf_cholesterol_section), 40f * density, yPos, sectionPaint)
        yPos += 20f * density

        if (cholesterol.isEmpty()) {
            drawText(canvas, context.getString(R.string.pdf_no_data), 40f * density, yPos, paint)
            yPos += 20f * density
        } else {
            cholesterol.reversed().take(20).forEach { c ->
                val dt = dateFormat.format(Date(c.timestamp))
                val total = String.format(Locale.US, "%.1f", c.totalCholesterol)
                val ldl = if (c.ldl > 0.0) String.format(Locale.US, "%.1f", c.ldl) else "-"
                val hdl = if (c.hdl > 0.0) String.format(Locale.US, "%.1f", c.hdl) else "-"
                val tg = if (c.triglycerides > 0.0) String.format(Locale.US, "%.1f", c.triglycerides) else "-"
                drawText(
                    canvas,
                    context.getString(R.string.pdf_cholesterol_reading, dt, total, ldl, hdl, tg),
                    40f * density,
                    yPos,
                    paint
                )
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

        // Write to file
        outputFile.parentFile?.mkdirs()
        try {
            FileOutputStream(outputFile).use { fos ->
                document.writeTo(fos)
            }
        } finally {
            document.close()
        }
    }
}
