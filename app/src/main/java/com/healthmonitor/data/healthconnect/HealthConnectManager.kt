package com.healthmonitor.data.healthconnect

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.BloodPressureRecord
import androidx.health.connect.client.records.BloodGlucoseRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import java.time.Instant
import java.time.ZoneOffset

object HealthConnectManager {

    fun isAvailable(context: Context): Boolean {
        return HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
    }

    fun getClient(context: Context): HealthConnectClient? {
        return if (isAvailable(context)) HealthConnectClient.getOrCreate(context) else null
    }

    val permissions = setOf(
        HealthPermission.getReadPermission(BloodPressureRecord::class),
        HealthPermission.getWritePermission(BloodPressureRecord::class),
        HealthPermission.getReadPermission(BloodGlucoseRecord::class),
        HealthPermission.getWritePermission(BloodGlucoseRecord::class)
    )

    suspend fun writeBloodPressure(client: HealthConnectClient, measurements: List<BloodPressureMeasurement>) {
        val records = measurements.map { m ->
            BloodPressureRecord(
                systolic = androidx.health.connect.client.units.Pressure.millimetersOfMercury(m.systolic.toDouble()),
                diastolic = androidx.health.connect.client.units.Pressure.millimetersOfMercury(m.diastolic.toDouble()),
                time = Instant.ofEpochMilli(m.timestamp),
                zoneOffset = ZoneOffset.systemDefault().rules.getOffset(Instant.ofEpochMilli(m.timestamp))
            )
        }
        client.insertRecords(records)
    }

    suspend fun writeBloodSugar(client: HealthConnectClient, measurements: List<BloodSugarMeasurement>) {
        val records = measurements.map { m ->
            BloodGlucoseRecord(
                level = androidx.health.connect.client.units.BloodGlucose.millimolesPerLiter(m.glucoseLevel),
                time = Instant.ofEpochMilli(m.timestamp),
                zoneOffset = ZoneOffset.systemDefault().rules.getOffset(Instant.ofEpochMilli(m.timestamp))
            )
        }
        client.insertRecords(records)
    }
}
