package com.healthmonitor.data.export

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.StringWriter

class HealthDataExporterTest {

    @Test
    fun `export produces valid XML with HealthData root`() {
        val exporter = HealthDataExporter()
        val writer = StringWriter()

        val bp = emptyList<com.healthmonitor.data.model.BloodPressureMeasurement>()
        val sugar = emptyList<com.healthmonitor.data.model.BloodSugarMeasurement>()
        val meds = emptyList<com.healthmonitor.data.model.Medication>()
        val uric = emptyList<com.healthmonitor.data.model.UricAcidMeasurement>()
        val intakes = emptyList<com.healthmonitor.data.model.MedicationIntake>()

        exporter.export(bp, sugar, meds, uric, intakes, writer)

        val xml = writer.toString()
        assertTrue(xml.contains("<?xml"))
        assertTrue(xml.contains("<HealthData"))
        assertTrue(xml.contains("version=\"1.1\""))
        assertTrue(xml.contains("</HealthData>"))
    }

    @Test
    fun `export includes medication Id element`() {
        val exporter = HealthDataExporter()
        val writer = StringWriter()

        val meds = listOf(
            com.healthmonitor.data.model.Medication(
                id = 7L, name = "TestMed", dosage = "10mg", timesPerDay = 1,
                stockQuantity = 30, minStockThreshold = 5, lastPurchaseDate = 1000L,
                purchaseIntervalDays = 30, reminderEnabled = true, reminderTimes = listOf("08:00")
            )
        )

        exporter.export(
            bloodPressure = emptyList(),
            bloodSugar = emptyList(),
            medications = meds,
            uricAcid = emptyList(),
            intakes = emptyList(),
            writer = writer
        )

        val xml = writer.toString()
        assertTrue(xml.contains("<Id>7</Id>"))
        assertTrue(xml.contains("<Name>TestMed</Name>"))
    }
}