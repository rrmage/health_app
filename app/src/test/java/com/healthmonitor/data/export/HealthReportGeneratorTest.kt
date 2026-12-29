package com.healthmonitor.data.export

import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.StringWriter

class HealthReportGeneratorTest {

    @Test
    fun `calculateBloodPressureStats returns null for empty list`() {
        assertNull(HealthReportGenerator.calculateBloodPressureStats(emptyList()))
    }

    @Test
    fun `calculateBloodPressureStats computes averages and normal percentage`() {
        val list = listOf(
            BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 70, timestamp = 1705302000000L),
            BloodPressureMeasurement(systolic = 140, diastolic = 90, pulse = 80, timestamp = 1705341600000L)
        )
        val stats = HealthReportGenerator.calculateBloodPressureStats(list)
        assertNotNull(stats)
        assertEquals(2, stats!!.count)
        assertEquals(130.0, stats.avgSystolic, 0.01)
        assertEquals(85.0, stats.avgDiastolic, 0.01)
        assertEquals(75.0, stats.avgPulse, 0.01)
        assertEquals(120, stats.minSystolic)
        assertEquals(140, stats.maxSystolic)
        assertEquals(50, stats.normalPercent)
    }

    @Test
    fun `exportCsv writes header and escapes commas`() {
        val writer = StringWriter()
        val bp = listOf(
            BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 72, timestamp = 1705302000000L, note = "Morning, rest")
        )
        val sugar = listOf(BloodSugarMeasurement(glucoseLevel = 5.5, measurementType = "fasting", timestamp = 1705302000000L))
        val ua = listOf(UricAcidMeasurement(uricAcidLevel = 350.0, timestamp = 1705302000000L))
        val meds = listOf(
            Medication(
                name = "Aspirin", dosage = "100mg", timesPerDay = 1,
                stockQuantity = 30, minStockThreshold = 5, lastPurchaseDate = 1000L, purchaseIntervalDays = 30
            )
        )

        val weight = listOf(
            WeightMeasurement(weightKg = 72.5, heightCm = 175.0, timestamp = 1705302000000L, note = "Check")
        )

        HealthReportGenerator.exportCsv(bp, sugar, ua, meds, writer, weight)
        val output = writer.toString()
        assertTrue(output.startsWith("Category,DateTime,Value1,Value2,Value3,Note"))
        assertTrue(output.contains("\"Morning, rest\""))
        assertTrue(output.contains("BloodSugar"))
        assertTrue(output.contains("UricAcid"))
        assertTrue(output.contains("Medication"))
        assertTrue(output.contains("Weight,"))
        assertTrue(output.contains("72.5"))
    }
}
