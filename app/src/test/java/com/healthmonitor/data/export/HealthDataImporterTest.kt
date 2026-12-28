package com.healthmonitor.data.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.StringReader
import java.io.StringWriter

class HealthDataImporterTest {

    private val validXml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <HealthData version="1.1" exportDate="2024-01-15 10:00:00">
            <BloodPressureMeasurements>
                <Measurement>
                    <Systolic>120</Systolic>
                    <Diastolic>80</Diastolic>
                    <Pulse>72</Pulse>
                    <Timestamp>1705312800000</Timestamp>
                    <Note>Morning</Note>
                    <MedicationNote>Took Lisinopril</MedicationNote>
                </Measurement>
            </BloodPressureMeasurements>
            <BloodSugarMeasurements>
                <Measurement>
                    <GlucoseLevel>5.5</GlucoseLevel>
                    <MeasurementType>fasting</MeasurementType>
                    <Timestamp>1705312800000</Timestamp>
                    <Note></Note>
                    <MedicationNote></MedicationNote>
                    <FoodNote></FoodNote>
                    <BreadUnits>0.0</BreadUnits>
                </Measurement>
            </BloodSugarMeasurements>
            <Medications>
                <Medication>
                    <Id>1</Id>
                    <Name>Aspirin</Name>
                    <Dosage>100mg</Dosage>
                    <TimesPerDay>1</TimesPerDay>
                    <StockQuantity>30</StockQuantity>
                    <MinStockThreshold>5</MinStockThreshold>
                    <LastPurchaseDate>1700000000000</LastPurchaseDate>
                    <PurchaseIntervalDays>30</PurchaseIntervalDays>
                    <ReminderEnabled>true</ReminderEnabled>
                    <ReminderTimes>08:00|20:00</ReminderTimes>
                </Medication>
            </Medications>
            <UricAcidMeasurements>
                <Measurement>
                    <UricAcidLevel>5.0</UricAcidLevel>
                    <Timestamp>1705312800000</Timestamp>
                    <Note></Note>
                </Measurement>
            </UricAcidMeasurements>
            <MedicationIntakes>
                <Intake>
                    <MedicationId>1</MedicationId>
                    <MedicationName>Aspirin</MedicationName>
                    <Dosage>100mg</Dosage>
                    <ScheduledTime>1705312800000</ScheduledTime>
                    <TakenTime>null</TakenTime>
                    <IsTaken>false</IsTaken>
                    <Note></Note>
                </Intake>
            </MedicationIntakes>
        </HealthData>
    """.trimIndent()

    private val invalidXml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <InvalidRoot version="1.1">
            <BloodPressureMeasurements />
        </InvalidRoot>
    """.trimIndent()

    @Test
    fun `import parses valid XML correctly`() {
        val importer = HealthDataImporter()
        val result = importer.import(StringReader(validXml))

        assertEquals(1, result.bloodPressure.size)
        assertEquals(120, result.bloodPressure[0].systolic)
        assertEquals(80, result.bloodPressure[0].diastolic)
        assertEquals(72, result.bloodPressure[0].pulse)
        assertEquals("Morning", result.bloodPressure[0].note)
        assertEquals("Took Lisinopril", result.bloodPressure[0].medicationNote)

        assertEquals(1, result.bloodSugar.size)
        assertEquals(5.5, result.bloodSugar[0].glucoseLevel, 0.001)
        assertEquals("fasting", result.bloodSugar[0].measurementType)

        assertEquals(1, result.medications.size)
        assertEquals("Aspirin", result.medications[0].name)
        assertEquals(1L, result.medicationOriginalIds[0])

        assertEquals(1, result.uricAcid.size)
        assertEquals(5.0, result.uricAcid[0].uricAcidLevel, 0.001)

        assertEquals(1, result.intakes.size)
        assertEquals("Aspirin", result.intakes[0].medicationName)
        assertEquals(false, result.intakes[0].isTaken)
    }

    @Test
    fun `validate returns false for invalid root element`() {
        val importer = HealthDataImporter()
        val result = importer.validate(StringReader(invalidXml))

        assertFalse(result.isValid)
        assertTrue(result.errors.isNotEmpty())
    }

    @Test
    fun `validate returns true for valid XML`() {
        val importer = HealthDataImporter()
        val result = importer.validate(StringReader(validXml))

        assertTrue(result.isValid)
    }

    @Test
    fun `export then import roundtrip preserves medication IDs`() {
        val exporter = HealthDataExporter()
        val writer = StringWriter()

        val bp = listOf(
            com.healthmonitor.data.model.BloodPressureMeasurement(
                systolic = 120, diastolic = 80, pulse = 72, timestamp = 1000L, note = "test"
            )
        )
        val sugar = listOf(
            com.healthmonitor.data.model.BloodSugarMeasurement(
                glucoseLevel = 5.5, measurementType = "fasting", timestamp = 2000L
            )
        )
        val meds = listOf(
            com.healthmonitor.data.model.Medication(
                id = 42L, name = "TestMed", dosage = "10mg", timesPerDay = 1,
                stockQuantity = 30, minStockThreshold = 5, lastPurchaseDate = 3000L,
                purchaseIntervalDays = 30, reminderEnabled = true, reminderTimes = listOf("08:00")
            )
        )
        val uric = listOf(
            com.healthmonitor.data.model.UricAcidMeasurement(
                uricAcidLevel = 5.0, timestamp = 4000L
            )
        )
        val intakes = listOf(
            com.healthmonitor.data.model.MedicationIntake(
                medicationId = 42L, medicationName = "TestMed", dosage = "10mg",
                scheduledTime = 5000L, takenTime = null, isTaken = false
            )
        )

        exporter.export(bp, sugar, meds, uric, intakes, writer)

        val importer = HealthDataImporter()
        val imported = importer.import(StringReader(writer.toString()))

        assertEquals(1, imported.medications.size)
        assertEquals(42L, imported.medicationOriginalIds[0])
        assertEquals("TestMed", imported.medications[0].name)
        assertEquals(1, imported.intakes.size)
        assertEquals(42L, imported.intakes[0].medicationId)
    }
}