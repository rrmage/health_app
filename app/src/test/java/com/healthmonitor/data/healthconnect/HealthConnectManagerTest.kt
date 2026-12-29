package com.healthmonitor.data.healthconnect

import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.BloodGlucoseRecord
import androidx.health.connect.client.records.BloodPressureRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.response.ReadRecordsResponse
import org.mockito.Mockito.times

class HealthConnectManagerTest {

    @Test
    fun `permission set includes read and write for bp sugar and weight`() {
        assertEquals(
            setOf(
                "android.permission.health.READ_BLOOD_PRESSURE",
                "android.permission.health.WRITE_BLOOD_PRESSURE",
                "android.permission.health.READ_BLOOD_GLUCOSE",
                "android.permission.health.WRITE_BLOOD_GLUCOSE",
                "android.permission.health.READ_WEIGHT",
                "android.permission.health.WRITE_WEIGHT"
            ),
            HealthConnectManager.permissions
        )
    }

    @Test
    fun `blood pressure record roundtrips values and timestamp`() {
        val measurement = BloodPressureMeasurement(
            systolic = 128,
            diastolic = 82,
            pulse = 71,
            timestamp = 1705312800000L,
            note = "Morning"
        )

        val record = HealthConnectManager.toBloodPressureRecord(measurement)
        val restored = HealthConnectManager.toBloodPressureMeasurement(record)

        assertEquals(128, restored.systolic)
        assertEquals(82, restored.diastolic)
        assertEquals(0, restored.pulse)
        assertEquals(1705312800000L, restored.timestamp)
        assertEquals("", restored.note)
    }

    @Test
    fun `blood sugar record roundtrips level and measurement type`() {
        val types = mapOf(
            "fasting" to BloodGlucoseRecord.RELATION_TO_MEAL_FASTING,
            "before_meal" to BloodGlucoseRecord.RELATION_TO_MEAL_BEFORE_MEAL,
            "after_meal" to BloodGlucoseRecord.RELATION_TO_MEAL_AFTER_MEAL,
            "random" to BloodGlucoseRecord.RELATION_TO_MEAL_GENERAL
        )

        types.forEach { (type, relation) ->
            val measurement = BloodSugarMeasurement(
                glucoseLevel = 5.6,
                measurementType = type,
                timestamp = 1705312800000L,
                note = "Fingerstick"
            )

            val record = HealthConnectManager.toBloodGlucoseRecord(measurement)
            assertEquals(relation, record.relationToMeal)

            val restored = HealthConnectManager.toBloodSugarMeasurement(record)
            assertEquals(5.6, restored.glucoseLevel, 0.001)
            assertEquals(type, restored.measurementType)
            assertEquals(1705312800000L, restored.timestamp)
        }
    }

    @Test
    fun `meal relation mapping handles unknown relation`() {
        assertEquals(
            "random",
            HealthConnectManager.mealRelationToType(BloodGlucoseRecord.RELATION_TO_MEAL_UNKNOWN)
        )
    }

    @Test
    fun `weight record roundtrips kilograms and timestamp`() {
        val measurement = WeightMeasurement(
            weightKg = 82.5,
            heightCm = 180.0,
            timestamp = 1705312800000L,
            note = "Morning"
        )

        val record = HealthConnectManager.toWeightRecord(measurement)
        val restored = HealthConnectManager.toWeightMeasurement(record)

        assertEquals(82.5, restored.weightKg, 0.001)
        assertEquals(0.0, restored.heightCm, 0.001)
        assertEquals(1705312800000L, restored.timestamp)
        assertEquals("", restored.note)
    }

    @Test
    fun `writeAll inserts each record type and returns counts`() = runTest {
        val client = mock<HealthConnectClient>()
        val bp = listOf(
            BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 60, timestamp = 1000L)
        )
        val sugar = listOf(
            BloodSugarMeasurement(glucoseLevel = 5.0, timestamp = 2000L),
            BloodSugarMeasurement(glucoseLevel = 6.0, timestamp = 3000L)
        )
        val weight = listOf(
            WeightMeasurement(weightKg = 70.0, timestamp = 4000L)
        )

        val counts = HealthConnectManager.writeAll(client, bp, sugar, weight)

        assertEquals(1, counts.bloodPressure)
        assertEquals(2, counts.bloodSugar)
        assertEquals(1, counts.weight)
        verify(client, times(3)).insertRecords(any())
    }

    @Test
    fun `readBloodPressure maps records and drops impossible readings`() = runTest {
        val client = mock<HealthConnectClient>()
        val valid = HealthConnectManager.toBloodPressureRecord(
            BloodPressureMeasurement(systolic = 125, diastolic = 85, pulse = 70, timestamp = 1000L)
        )
        val invalid = HealthConnectManager.toBloodPressureRecord(
            BloodPressureMeasurement(systolic = 25, diastolic = 15, pulse = 70, timestamp = 2000L)
        )
        val response = mock<ReadRecordsResponse<BloodPressureRecord>>()
        whenever(response.records).thenReturn(listOf(valid, invalid))
        whenever(response.pageToken).thenReturn(null)
        whenever(client.readRecords(any<androidx.health.connect.client.request.ReadRecordsRequest<BloodPressureRecord>>()))
            .thenReturn(response)

        val result = HealthConnectManager.readBloodPressure(client)

        assertEquals(1, result.size)
        assertEquals(125, result[0].systolic)
        assertEquals(85, result[0].diastolic)
        assertEquals(1000L, result[0].timestamp)
    }

    @Test
    fun `readBloodSugar maps records`() = runTest {
        val client = mock<HealthConnectClient>()
        val valid = HealthConnectManager.toBloodGlucoseRecord(
            BloodSugarMeasurement(glucoseLevel = 5.5, timestamp = 1000L)
        )
        val response = mock<ReadRecordsResponse<BloodGlucoseRecord>>()
        whenever(response.records).thenReturn(listOf(valid))
        whenever(response.pageToken).thenReturn(null)
        whenever(client.readRecords(any<androidx.health.connect.client.request.ReadRecordsRequest<BloodGlucoseRecord>>()))
            .thenReturn(response)

        val result = HealthConnectManager.readBloodSugar(client)

        assertEquals(1, result.size)
        assertEquals(5.5, result[0].glucoseLevel, 0.001)
        assertEquals(1000L, result[0].timestamp)
    }

    @Test
    fun `readWeight maps and filters records`() = runTest {
        val client = mock<HealthConnectClient>()
        val valid = HealthConnectManager.toWeightRecord(
            WeightMeasurement(weightKg = 75.0, timestamp = 1000L)
        )
        val invalid = HealthConnectManager.toWeightRecord(
            WeightMeasurement(weightKg = 900.0, timestamp = 2000L)
        )
        val response = mock<ReadRecordsResponse<WeightRecord>>()
        whenever(response.records).thenReturn(listOf(valid, invalid))
        whenever(response.pageToken).thenReturn(null)
        whenever(client.readRecords(any<androidx.health.connect.client.request.ReadRecordsRequest<WeightRecord>>()))
            .thenReturn(response)

        val result = HealthConnectManager.readWeight(client)

        assertEquals(1, result.size)
        assertEquals(75.0, result[0].weightKg, 0.001)
    }
}
