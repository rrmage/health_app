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
        assertTrue(xml.contains("version=\"1.2\""))
        assertTrue(xml.contains("</HealthData>"))
    }

    @Test
    fun `export includes temperature blood oxygen and cholesterol`() {
        val exporter = HealthDataExporter()
        val writer = StringWriter()

        exporter.export(
            bloodPressure = emptyList(),
            bloodSugar = emptyList(),
            medications = emptyList(),
            uricAcid = emptyList(),
            intakes = emptyList(),
            writer = writer,
            temperature = listOf(
                com.healthmonitor.data.model.BodyTemperatureMeasurement(
                    temperatureC = 36.7, timestamp = 1000L, note = "Morning"
                )
            ),
            bloodOxygen = listOf(
                com.healthmonitor.data.model.BloodOxygenMeasurement(
                    spo2Percent = 98, pulse = 72, timestamp = 2000L, note = "Rest"
                )
            ),
            cholesterol = listOf(
                com.healthmonitor.data.model.CholesterolMeasurement(
                    totalCholesterol = 4.8, ldl = 2.9, hdl = 1.3, triglycerides = 1.1,
                    timestamp = 3000L, note = "Lab"
                )
            )
        )

        val xml = writer.toString()
        assertTrue(xml.contains("<BodyTemperatureMeasurements>"))
        assertTrue(xml.contains("<TemperatureC>36.7</TemperatureC>"))
        assertTrue(xml.contains("<BloodOxygenMeasurements>"))
        assertTrue(xml.contains("<Spo2Percent>98</Spo2Percent>"))
        assertTrue(xml.contains("<Pulse>72</Pulse>"))
        assertTrue(xml.contains("<CholesterolMeasurements>"))
        assertTrue(xml.contains("<TotalCholesterol>4.8</TotalCholesterol>"))
        assertTrue(xml.contains("<Ldl>2.9</Ldl>"))
        assertTrue(xml.contains("<Triglycerides>1.1</Triglycerides>"))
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