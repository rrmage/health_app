package com.healthmonitor.data.healthconnect

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.BloodGlucoseRecord
import androidx.health.connect.client.records.BloodPressureRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.BloodGlucose
import androidx.health.connect.client.units.Mass
import androidx.health.connect.client.units.Pressure
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import java.time.Instant
import java.time.ZoneOffset
import kotlin.math.roundToInt

data class HealthConnectData(
    val bloodPressure: List<BloodPressureMeasurement> = emptyList(),
    val bloodSugar: List<BloodSugarMeasurement> = emptyList(),
    val weight: List<WeightMeasurement> = emptyList()
)

data class HealthConnectWriteCounts(
    val bloodPressure: Int = 0,
    val bloodSugar: Int = 0,
    val weight: Int = 0
)

object HealthConnectManager {

    private const val INSERT_CHUNK_SIZE = 500
    private const val MAX_READ_PAGES = 100
    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

    fun isAvailable(context: Context): Boolean {
        return HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
    }

    fun isUpdateRequired(context: Context): Boolean {
        return HealthConnectClient.getSdkStatus(context) ==
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED
    }

    fun getClient(context: Context): HealthConnectClient? {
        return if (isAvailable(context)) HealthConnectClient.getOrCreate(context) else null
    }

    val permissions = setOf(
        HealthPermission.getReadPermission(BloodPressureRecord::class),
        HealthPermission.getWritePermission(BloodPressureRecord::class),
        HealthPermission.getReadPermission(BloodGlucoseRecord::class),
        HealthPermission.getWritePermission(BloodGlucoseRecord::class),
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getWritePermission(WeightRecord::class)
    )

    suspend fun hasAllPermissions(client: HealthConnectClient): Boolean {
        return client.permissionController.getGrantedPermissions().containsAll(permissions)
    }

    // --- Model -> Health Connect record mappings ---

    private fun offsetAt(timestampMillis: Long): ZoneOffset =
        ZoneOffset.systemDefault().rules.getOffset(Instant.ofEpochMilli(timestampMillis))

    fun toBloodPressureRecord(m: BloodPressureMeasurement): BloodPressureRecord {
        val instant = Instant.ofEpochMilli(m.timestamp)
        return BloodPressureRecord(
            systolic = Pressure.millimetersOfMercury(m.systolic.toDouble()),
            diastolic = Pressure.millimetersOfMercury(m.diastolic.toDouble()),
            time = instant,
            zoneOffset = offsetAt(m.timestamp)
        )
    }

    fun typeToMealRelation(measurementType: String): Int = when (measurementType) {
        "fasting" -> BloodGlucoseRecord.RELATION_TO_MEAL_FASTING
        "before_meal" -> BloodGlucoseRecord.RELATION_TO_MEAL_BEFORE_MEAL
        "after_meal" -> BloodGlucoseRecord.RELATION_TO_MEAL_AFTER_MEAL
        else -> BloodGlucoseRecord.RELATION_TO_MEAL_GENERAL
    }

    fun mealRelationToType(relationToMeal: Int): String = when (relationToMeal) {
        BloodGlucoseRecord.RELATION_TO_MEAL_FASTING -> "fasting"
        BloodGlucoseRecord.RELATION_TO_MEAL_BEFORE_MEAL -> "before_meal"
        BloodGlucoseRecord.RELATION_TO_MEAL_AFTER_MEAL -> "after_meal"
        else -> "random"
    }

    fun toBloodGlucoseRecord(m: BloodSugarMeasurement): BloodGlucoseRecord {
        val instant = Instant.ofEpochMilli(m.timestamp)
        return BloodGlucoseRecord(
            level = BloodGlucose.millimolesPerLiter(m.glucoseLevel),
            time = instant,
            zoneOffset = offsetAt(m.timestamp),
            relationToMeal = typeToMealRelation(m.measurementType)
        )
    }

    fun toWeightRecord(m: WeightMeasurement): WeightRecord {
        val instant = Instant.ofEpochMilli(m.timestamp)
        return WeightRecord(
            weight = Mass.kilograms(m.weightKg),
            time = instant,
            zoneOffset = offsetAt(m.timestamp)
        )
    }

    // --- Health Connect record -> model mappings ---

    fun toBloodPressureMeasurement(record: BloodPressureRecord): BloodPressureMeasurement {
        return BloodPressureMeasurement(
            systolic = record.systolic.inMillimetersOfMercury.roundToInt(),
            diastolic = record.diastolic.inMillimetersOfMercury.roundToInt(),
            pulse = 0,
            timestamp = record.time.toEpochMilli(),
            note = ""
        )
    }

    fun toBloodSugarMeasurement(record: BloodGlucoseRecord): BloodSugarMeasurement {
        return BloodSugarMeasurement(
            glucoseLevel = record.level.inMillimolesPerLiter,
            measurementType = mealRelationToType(record.relationToMeal),
            timestamp = record.time.toEpochMilli(),
            note = ""
        )
    }

    fun toWeightMeasurement(record: WeightRecord): WeightMeasurement {
        return WeightMeasurement(
            weightKg = record.weight.inKilograms,
            timestamp = record.time.toEpochMilli(),
            note = ""
        )
    }

    // --- Write operations ---

    suspend fun writeBloodPressure(
        client: HealthConnectClient,
        measurements: List<BloodPressureMeasurement>
    ): Int {
        if (measurements.isEmpty()) return 0
        measurements.map(::toBloodPressureRecord)
            .chunked(INSERT_CHUNK_SIZE)
            .forEach { client.insertRecords(it) }
        return measurements.size
    }

    suspend fun writeBloodSugar(
        client: HealthConnectClient,
        measurements: List<BloodSugarMeasurement>
    ): Int {
        if (measurements.isEmpty()) return 0
        measurements.map(::toBloodGlucoseRecord)
            .chunked(INSERT_CHUNK_SIZE)
            .forEach { client.insertRecords(it) }
        return measurements.size
    }

    suspend fun writeWeight(
        client: HealthConnectClient,
        measurements: List<WeightMeasurement>
    ): Int {
        if (measurements.isEmpty()) return 0
        measurements.map(::toWeightRecord)
            .chunked(INSERT_CHUNK_SIZE)
            .forEach { client.insertRecords(it) }
        return measurements.size
    }

    suspend fun writeAll(
        client: HealthConnectClient,
        bloodPressure: List<BloodPressureMeasurement>,
        bloodSugar: List<BloodSugarMeasurement>,
        weight: List<WeightMeasurement>
    ): HealthConnectWriteCounts {
        return HealthConnectWriteCounts(
            bloodPressure = writeBloodPressure(client, bloodPressure),
            bloodSugar = writeBloodSugar(client, bloodSugar),
            weight = writeWeight(client, weight)
        )
    }

    // --- Read operations ---

    private suspend inline fun <reified T : Record> readAllRecords(
        client: HealthConnectClient,
        startMillis: Long,
        endMillis: Long
    ): List<T> {
        val start = Instant.ofEpochMilli(startMillis)
        val end = Instant.ofEpochMilli(endMillis)
        val records = mutableListOf<T>()
        var pageToken: String? = null
        var page = 0
        do {
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = T::class,
                    timeRangeFilter = TimeRangeFilter.between(start, end),
                    ascendingOrder = true,
                    pageToken = pageToken
                )
            )
            records.addAll(response.records)
            pageToken = response.pageToken
            page++
        } while (!pageToken.isNullOrEmpty() && page < MAX_READ_PAGES)
        return records
    }

    suspend fun readBloodPressure(
        client: HealthConnectClient,
        startMillis: Long = 0L,
        endMillis: Long = System.currentTimeMillis() + DAY_MILLIS
    ): List<BloodPressureMeasurement> {
        return readAllRecords<BloodPressureRecord>(client, startMillis, endMillis)
            .map(::toBloodPressureMeasurement)
            .filter { it.systolic in 30..300 && it.diastolic in 20..200 }
    }

    suspend fun readBloodSugar(
        client: HealthConnectClient,
        startMillis: Long = 0L,
        endMillis: Long = System.currentTimeMillis() + DAY_MILLIS
    ): List<BloodSugarMeasurement> {
        return readAllRecords<BloodGlucoseRecord>(client, startMillis, endMillis)
            .map(::toBloodSugarMeasurement)
            .filter { it.glucoseLevel in 0.1..50.0 }
    }

    suspend fun readWeight(
        client: HealthConnectClient,
        startMillis: Long = 0L,
        endMillis: Long = System.currentTimeMillis() + DAY_MILLIS
    ): List<WeightMeasurement> {
        return readAllRecords<WeightRecord>(client, startMillis, endMillis)
            .map(::toWeightMeasurement)
            .filter { it.weightKg in 1.0..500.0 }
    }

    suspend fun readAll(client: HealthConnectClient): HealthConnectData {
        return HealthConnectData(
            bloodPressure = readBloodPressure(client),
            bloodSugar = readBloodSugar(client),
            weight = readWeight(client)
        )
    }
}
