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
        <HealthData version="1.2" exportDate="2024-01-15 10:00:00">
            <Note></Note>
            <MedicationNote></MedicationNote>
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
            <UricAcidMeasurements>\r\n                <Measurement>\r\n                    <UricAcidLevel>5.0</UricAcidLevel>\r\n                    <Timestamp>1700000000000</Timestamp>\r\n                    <Note></Note>\r\n                </Measurement>\r\n            </UricAcidMeasurements>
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
            <BloodSugarMeasurements>
                <Measurement>
                    <GlucoseLevel>5.5</GlucoseLevel>
                    <MeasurementType>fasting</MeasurementType>
                    <Timestamp>1700000000000</Timestamp>
                    <Note></Note>
                    <MedicationNote></MedicationNote>
                    <FoodNote></FoodNote>
                    <BreadUnits>0</BreadUnits>
                </Measurement>
            </BloodSugarMeasurements>
            <BloodPressureMeasurements>
                <Measurement>
                    <Systolic>120</Systolic>
                    <Diastolic>80</Diastolic>
                    <Pulse>72</Pulse>
                    <Timestamp>1700000000000</Timestamp>
                    <Note>Morning</Note>
                    <MedicationNote>Took Lisinopril</MedicationNote>
                </Measurement>
            </BloodPressureMeasurements>
        </HealthData>
    """.trimIndent()

    private val invalidXml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <InvalidRoot version="1.1">
            <BloodPressureMeasurements />
        </InvalidRoot>
    """.trimIndent()

    private val importer = HealthDataImporter()

    @Test
    fun `import parses valid XML correctly`() {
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
        assertEquals("daily", result.medications[0].scheduleType)
        assertEquals("", result.medications[0].scheduleDaysOfWeek)
        assertEquals(0, result.medications[0].courseDays)

        assertEquals(1, result.uricAcid.size)
        assertEquals(5.0, result.uricAcid[0].uricAcidLevel, 0.001)

        assertEquals(1, result.intakes.size)
        assertEquals("Aspirin", result.intakes[0].medicationName)
        assertEquals(false, result.intakes[0].isTaken)
        assertTrue(result.weight.isEmpty())
    }

    @Test
    fun `import parses weight measurements and medication schedule fields`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <HealthData version="1.2" exportDate="2024-01-15 10:00:00">
                <Medications>
                    <Medication>
                        <Id>1</Id>
                        <Name>WeeklyMed</Name>
                        <Dosage>5mg</Dosage>
                        <TimesPerDay>1</TimesPerDay>
                        <StockQuantity>10</StockQuantity>
                        <MinStockThreshold>2</MinStockThreshold>
                        <LastPurchaseDate>1000</LastPurchaseDate>
                        <PurchaseIntervalDays>30</PurchaseIntervalDays>
                        <ReminderEnabled>true</ReminderEnabled>
                        <ReminderTimes>08:00</ReminderTimes>
                        <ScheduleType>weekly</ScheduleType>
                        <ScheduleDaysOfWeek>2,6</ScheduleDaysOfWeek>
                        <CourseDays>14</CourseDays>
                    </Medication>
                    <Medication>
                        <Id>2</Id>
                        <Name>CourseMed</Name>
                        <Dosage>10mg</Dosage>
                        <TimesPerDay>2</TimesPerDay>
                        <StockQuantity>20</StockQuantity>
                        <MinStockThreshold>5</MinStockThreshold>
                        <LastPurchaseDate>2000</LastPurchaseDate>
                        <PurchaseIntervalDays>30</PurchaseIntervalDays>
                        <ReminderEnabled>true</ReminderEnabled>
                        <ReminderTimes>08:00|20:00</ReminderTimes>
                        <ScheduleType>course</ScheduleType>
                        <ScheduleDaysOfWeek>1,2</ScheduleDaysOfWeek>
                        <CourseDays>14</CourseDays>
                    </Medication>
                    <Medication>
                        <Id>3</Id>
                        <Name>UnknownMed</Name>
                        <Dosage>1mg</Dosage>
                        <TimesPerDay>1</TimesPerDay>
                        <StockQuantity>5</StockQuantity>
                        <MinStockThreshold>1</MinStockThreshold>
                        <LastPurchaseDate>3000</LastPurchaseDate>
                        <PurchaseIntervalDays>30</PurchaseIntervalDays>
                        <ReminderEnabled>false</ReminderEnabled>
                        <ReminderTimes></ReminderTimes>
                        <ScheduleType>hourly</ScheduleType>
                        <ScheduleDaysOfWeek></ScheduleDaysOfWeek>
                        <CourseDays>-5</CourseDays>
                    </Medication>
                </Medications>
                <WeightMeasurements>\r\n                    <Measurement>\r\n                        <WeightKg>82.5</WeightKg>\r\n                        <HeightCm>180.0</HeightCm>\r\n                        <Timestamp>1705312800000</Timestamp>\r\n                        <Note>Morning</Note>\r\n                    </Measurement>\r\n                </WeightMeasurements>
            </HealthData>
        """.trimIndent()

        val result = HealthDataImporter().import(StringReader(xml))

        assertEquals(3, result.medications.size)
        assertEquals("weekly", result.medications[0].scheduleType)
        assertEquals("2,6", result.medications[0].scheduleDaysOfWeek)
        assertEquals(0, result.medications[0].courseDays)
        assertEquals("course", result.medications[1].scheduleType)
        assertEquals("", result.medications[1].scheduleDaysOfWeek)
        assertEquals(14, result.medications[1].courseDays)
        assertEquals("daily", result.medications[2].scheduleType)
        assertEquals(0, result.medications[2].courseDays)

        assertEquals(1, result.weight.size)
        assertEquals(82.5, result.weight[0].weightKg, 0.001)
        assertEquals(180.0, result.weight[0].heightCm, 0.001)
        assertEquals(1705312800000L, result.weight[0].timestamp)
        assertEquals("Morning", result.weight[0].note)
    }

    @Test
    fun `validate returns false for invalid root element`() {
        val result = importer.validate(StringReader(invalidXml))

        assertFalse(result.isValid)
        assertTrue(result.errors.isNotEmpty())
    }

    @Test
    fun `validate returns true for valid XML`() {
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
                purchaseIntervalDays = 30, reminderEnabled = true, reminderTimes = listOf("08:00"),
                scheduleType = "weekly", scheduleDaysOfWeek = "2,4"
            ),
            com.healthmonitor.data.model.Medication(
                id = 43L, name = "CourseMed", dosage = "5mg", timesPerDay = 2,
                stockQuantity = 10, minStockThreshold = 2, lastPurchaseDate = 3500L,
                purchaseIntervalDays = 14, reminderEnabled = true, reminderTimes = listOf("08:00", "20:00"),
                scheduleType = "course", courseDays = 14
            )
        )
        val weight = listOf(
            com.healthmonitor.data.model.WeightMeasurement(
                weightKg = 72.5, heightCm = 178.0, timestamp = 6000L, note = "Check"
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

        exporter.export(bp, sugar, meds, uric, intakes, writer, weight)

        val imported = importer.import(StringReader(writer.toString()))

        assertEquals(2, imported.medications.size)
        assertEquals(42L, imported.medicationOriginalIds[0])
        assertEquals("TestMed", imported.medications[0].name)
        assertEquals("weekly", imported.medications[0].scheduleType)
        assertEquals("2,4", imported.medications[0].scheduleDaysOfWeek)
        assertEquals("course", imported.medications[1].scheduleType)
        assertEquals(14, imported.medications[1].courseDays)
        assertEquals(1, imported.intakes.size)
        assertEquals(42L, imported.intakes[0].medicationId)

        assertEquals(1, imported.weight.size)
        assertEquals(72.5, imported.weight[0].weightKg, 0.001)
        assertEquals(178.0, imported.weight[0].heightCm, 0.001)
        assertEquals(6000L, imported.weight[0].timestamp)
        assertEquals("Check", imported.weight[0].note)
    }

    @Test
    fun `export and import round trips temperature blood oxygen and cholesterol`() {
        val exporter = HealthDataExporter()
        val writer = StringWriter()
        val temperature = listOf(
            com.healthmonitor.data.model.BodyTemperatureMeasurement(
                temperatureC = 37.4, timestamp = 7000L, note = "Evening"
            )
        )
        val oxygen = listOf(
            com.healthmonitor.data.model.BloodOxygenMeasurement(
                spo2Percent = 96, pulse = 68, timestamp = 8000L, note = "Rest"
            )
        )
        val cholesterol = listOf(
            com.healthmonitor.data.model.CholesterolMeasurement(
                totalCholesterol = 5.4, ldl = 3.4, hdl = 1.1, triglycerides = 1.7,
                timestamp = 9000L, note = "Lab"
            )
        )

        exporter.export(
            bloodPressure = emptyList(),
            bloodSugar = emptyList(),
            medications = emptyList(),
            uricAcid = emptyList(),
            intakes = emptyList(),
            writer = writer,
            temperature = temperature,
            bloodOxygen = oxygen,
            cholesterol = cholesterol
        )

        val xml = writer.toString()
        val validation = HealthDataImporter().validate(StringReader(xml))
        assertTrue(validation.isValid)

        val imported = HealthDataImporter().import(StringReader(xml))
        assertEquals(1, imported.temperature.size)
        assertEquals(37.4, imported.temperature[0].temperatureC, 0.001)
        assertEquals(7000L, imported.temperature[0].timestamp)
        assertEquals("Evening", imported.temperature[0].note)

        assertEquals(1, imported.bloodOxygen.size)
        assertEquals(96, imported.bloodOxygen[0].spo2Percent)
        assertEquals(68, imported.bloodOxygen[0].pulse)
        assertEquals(8000L, imported.bloodOxygen[0].timestamp)
        assertEquals("Rest", imported.bloodOxygen[0].note)

        assertEquals(1, imported.cholesterol.size)
        assertEquals(5.4, imported.cholesterol[0].totalCholesterol, 0.001)
        assertEquals(3.4, imported.cholesterol[0].ldl, 0.001)
        assertEquals(1.1, imported.cholesterol[0].hdl, 0.001)
        assertEquals(1.7, imported.cholesterol[0].triglycerides, 0.001)
        assertEquals(9000L, imported.cholesterol[0].timestamp)
        assertEquals("Lab", imported.cholesterol[0].note)
    }

    @Test
    fun `import parses cycle records`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <HealthData version="1.2" exportDate="2024-01-15 10:00:00">
                <Note></Note>
                <MedicationNote></MedicationNote>
                <CycleRecords>
                    <CycleRecord>
                        <StartEpochDay>19590</StartEpochDay>
                        <EndEpochDay>19594</EndEpochDay>
                        <FlowIntensity>MEDIUM</FlowIntensity>
                        <Symptoms>cramps</Symptoms>
                        <Notes>day 1</Notes>
                        <CreatedAt>1000</CreatedAt>
                    </CycleRecord>
                    <CycleRecord>
                        <StartEpochDay>19618</StartEpochDay>
                        <EndEpochDay>19621</EndEpochDay>
                        <FlowIntensity>LIGHT</FlowIntensity>
                        <Symptoms></Symptoms>
                        <Notes></Notes>
                        <CreatedAt>2000</CreatedAt>
                    </CycleRecord>
                </CycleRecords>
            </HealthData>
        """.trimIndent()

        val validation = importer.validate(StringReader(xml))
        assertTrue(validation.isValid)

        val imported = importer.import(StringReader(xml))
        assertEquals(2, imported.cycleRecords.size)
        assertEquals(19590L, imported.cycleRecords[0].startEpochDay)
        assertEquals(19594L, imported.cycleRecords[0].endEpochDay)
        assertEquals("MEDIUM", imported.cycleRecords[0].flowIntensity)
        assertEquals("cramps", imported.cycleRecords[0].symptoms)
        assertEquals("day 1", imported.cycleRecords[0].notes)
    }
}

