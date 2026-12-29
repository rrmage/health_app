package com.healthmonitor.data.analytics

import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import java.util.Calendar

private const val DAY_MS = 24L * 60 * 60 * 1000

enum class AnalyticsPeriod(val days: Int) {
    WEEK(7),
    MONTH(30)
}

data class BloodPressureDigest(
    val count: Int,
    val avgSystolic: Double,
    val avgDiastolic: Double,
    val avgPulse: Double,
    val normalPercent: Int,
    val morningCount: Int,
    val eveningCount: Int,
    val morningAvgSystolic: Double?,
    val morningAvgDiastolic: Double?,
    val eveningAvgSystolic: Double?,
    val eveningAvgDiastolic: Double?
)

data class HealthDigest(
    val period: AnalyticsPeriod,
    val totalMeasurements: Int,
    val bp: BloodPressureDigest?,
    val bpPreviousAvgSystolic: Double?,
    val bpPreviousAvgDiastolic: Double?,
    val sugarAvg: Double?,
    val sugarPreviousAvg: Double?,
    val sugarCount: Int,
    val uricAcidAvg: Double?,
    val uricAcidPreviousAvg: Double?,
    val weightLatestKg: Double?,
    val weightPeriodChangeKg: Double?,
    val weight30dChangeKg: Double?,
    val temperatureAvg: Double?,
    val temperatureMax: Double?,
    val spo2Avg: Double?,
    val spo2Min: Int?,
    val cholesterolLatestTotal: Double?,
    val cholesterolLatestTimestamp: Long?
)

enum class HealthAlertType {
    BP_HIGH_CONSECUTIVE,
    SUGAR_HIGH_CONSECUTIVE,
    FEVER,
    LOW_SPO2,
    WEIGHT_CHANGE,
    CHOLESTEROL_HIGH,
    URIC_ACID_HIGH
}

data class HealthAlert(
    val type: HealthAlertType,
    val severity: Severity,
    val value: Double,
    val secondaryValue: Double = 0.0,
    val count: Int = 0
) {
    enum class Severity { WARNING, DANGER }
}

object HealthAnalytics {

    private fun hourOf(timestamp: Long): Int {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    private fun inCurrentPeriod(timestamp: Long, start: Long, now: Long): Boolean =
        timestamp >= start && timestamp <= now

    private fun inPreviousPeriod(timestamp: Long, previousStart: Long, previousEnd: Long): Boolean =
        timestamp >= previousStart && timestamp < previousEnd

    fun buildDigest(
        now: Long,
        period: AnalyticsPeriod,
        bloodPressure: List<BloodPressureMeasurement>,
        bloodSugar: List<BloodSugarMeasurement>,
        weight: List<WeightMeasurement>,
        uricAcid: List<UricAcidMeasurement>,
        temperature: List<BodyTemperatureMeasurement>,
        bloodOxygen: List<BloodOxygenMeasurement>,
        cholesterol: List<CholesterolMeasurement>
    ): HealthDigest {
        val periodMs = period.days * DAY_MS
        val currentStart = now - periodMs
        val previousStart = now - 2 * periodMs
        val previousEnd = currentStart

        // Blood pressure
        val currentBp = bloodPressure.filter { inCurrentPeriod(it.timestamp, currentStart, now) }
        val previousBp = bloodPressure.filter { inPreviousPeriod(it.timestamp, previousStart, previousEnd) }
        val bpDigest = if (currentBp.isEmpty()) null else buildBpDigest(currentBp)
        val prevBpSys = previousBp.takeIf { it.isNotEmpty() }?.map { it.systolic }?.average()
        val prevBpDia = previousBp.takeIf { it.isNotEmpty() }?.map { it.diastolic }?.average()

        // Blood sugar
        val currentSugar = bloodSugar.filter { inCurrentPeriod(it.timestamp, currentStart, now) }
        val previousSugar = bloodSugar.filter { inPreviousPeriod(it.timestamp, previousStart, previousEnd) }
        val sugarAvg = currentSugar.takeIf { it.isNotEmpty() }?.map { it.glucoseLevel }?.average()
        val sugarPrevAvg = previousSugar.takeIf { it.isNotEmpty() }?.map { it.glucoseLevel }?.average()

        // Uric acid
        val currentUric = uricAcid.filter { inCurrentPeriod(it.timestamp, currentStart, now) }
        val previousUric = uricAcid.filter { inPreviousPeriod(it.timestamp, previousStart, previousEnd) }
        val uricAvg = currentUric.takeIf { it.isNotEmpty() }?.map { it.uricAcidLevel }?.average()
        val uricPrevAvg = previousUric.takeIf { it.isNotEmpty() }?.map { it.uricAcidLevel }?.average()

        // Weight
        val weightsUpToNow = weight.filter { it.timestamp <= now }.sortedBy { it.timestamp }
        val currentWeights = weightsUpToNow.filter { inCurrentPeriod(it.timestamp, currentStart, now) }
        val weightPeriodChange = if (currentWeights.size >= 2) {
            currentWeights.last().weightKg - currentWeights.first().weightKg
        } else null
        val weights30d = weightsUpToNow.filter { it.timestamp >= now - 30 * DAY_MS }
        val weight30dChange = if (weights30d.size >= 2) {
            weights30d.last().weightKg - weights30d.first().weightKg
        } else null

        // Temperature
        val currentTemp = temperature.filter { inCurrentPeriod(it.timestamp, currentStart, now) }
        val tempAvg = currentTemp.takeIf { it.isNotEmpty() }?.map { it.temperatureC }?.average()
        val tempMax = currentTemp.maxOfOrNull { it.temperatureC }

        // Blood oxygen
        val currentOxygen = bloodOxygen.filter { inCurrentPeriod(it.timestamp, currentStart, now) }
        val spo2Avg = currentOxygen.takeIf { it.isNotEmpty() }?.map { it.spo2Percent.toDouble() }?.average()
        val spo2Min = currentOxygen.minOfOrNull { it.spo2Percent }

        // Cholesterol (latest known value, measurements are infrequent)
        val latestCholesterol = cholesterol
            .filter { it.timestamp <= now }
            .maxByOrNull { it.timestamp }

        val totalMeasurements = currentBp.size + currentSugar.size + currentWeights.size +
            currentUric.size + currentTemp.size + currentOxygen.size +
            cholesterol.count { inCurrentPeriod(it.timestamp, currentStart, now) }

        return HealthDigest(
            period = period,
            totalMeasurements = totalMeasurements,
            bp = bpDigest,
            bpPreviousAvgSystolic = prevBpSys,
            bpPreviousAvgDiastolic = prevBpDia,
            sugarAvg = sugarAvg,
            sugarPreviousAvg = sugarPrevAvg,
            sugarCount = currentSugar.size,
            uricAcidAvg = uricAvg,
            uricAcidPreviousAvg = uricPrevAvg,
            weightLatestKg = weightsUpToNow.lastOrNull()?.weightKg,
            weightPeriodChangeKg = weightPeriodChange,
            weight30dChangeKg = weight30dChange,
            temperatureAvg = tempAvg,
            temperatureMax = tempMax,
            spo2Avg = spo2Avg,
            spo2Min = spo2Min,
            cholesterolLatestTotal = latestCholesterol?.totalCholesterol,
            cholesterolLatestTimestamp = latestCholesterol?.timestamp
        )
    }

    private fun buildBpDigest(measurements: List<BloodPressureMeasurement>): BloodPressureDigest {
        val count = measurements.size
        val morning = measurements.filter { hourOf(it.timestamp) in 5..11 }
        val evening = measurements.filter {
            val hour = hourOf(it.timestamp)
            hour >= 17 || hour < 5
        }
        val normalCount = measurements.count { it.systolic in 90..129 && it.diastolic in 60..84 }
        return BloodPressureDigest(
            count = count,
            avgSystolic = measurements.map { it.systolic }.average(),
            avgDiastolic = measurements.map { it.diastolic }.average(),
            avgPulse = measurements.map { it.pulse }.average(),
            normalPercent = (normalCount * 100) / count,
            morningCount = morning.size,
            eveningCount = evening.size,
            morningAvgSystolic = morning.takeIf { it.isNotEmpty() }?.map { it.systolic }?.average(),
            morningAvgDiastolic = morning.takeIf { it.isNotEmpty() }?.map { it.diastolic }?.average(),
            eveningAvgSystolic = evening.takeIf { it.isNotEmpty() }?.map { it.systolic }?.average(),
            eveningAvgDiastolic = evening.takeIf { it.isNotEmpty() }?.map { it.diastolic }?.average()
        )
    }

    private fun isHighSugar(measurement: BloodSugarMeasurement): Boolean {
        return when (measurement.measurementType) {
            "fasting", "before_meal" -> measurement.glucoseLevel > 7.0
            else -> measurement.glucoseLevel > 11.1
        }
    }

    fun detectAlerts(
        now: Long,
        bloodPressure: List<BloodPressureMeasurement> = emptyList(),
        bloodSugar: List<BloodSugarMeasurement> = emptyList(),
        weight: List<WeightMeasurement> = emptyList(),
        uricAcid: List<UricAcidMeasurement> = emptyList(),
        temperature: List<BodyTemperatureMeasurement> = emptyList(),
        bloodOxygen: List<BloodOxygenMeasurement> = emptyList(),
        cholesterol: List<CholesterolMeasurement> = emptyList()
    ): List<HealthAlert> {
        val alerts = mutableListOf<HealthAlert>()

        // 3 consecutive high blood pressure readings
        val recentBp = bloodPressure.sortedByDescending { it.timestamp }.take(3)
        if (recentBp.size == 3 && recentBp.all { it.systolic >= 140 || it.diastolic >= 90 }) {
            val latest = recentBp.first()
            alerts += HealthAlert(
                type = HealthAlertType.BP_HIGH_CONSECUTIVE,
                severity = HealthAlert.Severity.WARNING,
                value = latest.systolic.toDouble(),
                secondaryValue = latest.diastolic.toDouble(),
                count = 3
            )
        }

        // 3 consecutive high blood sugar readings
        val recentSugar = bloodSugar.sortedByDescending { it.timestamp }.take(3)
        if (recentSugar.size == 3 && recentSugar.all { isHighSugar(it) }) {
            alerts += HealthAlert(
                type = HealthAlertType.SUGAR_HIGH_CONSECUTIVE,
                severity = HealthAlert.Severity.WARNING,
                value = recentSugar.first().glucoseLevel,
                count = 3
            )
        }

        // Fever within the last 24 hours
        val recentTemp = temperature
            .filter { it.timestamp in (now - DAY_MS)..now }
            .maxByOrNull { it.timestamp }
        if (recentTemp != null && recentTemp.temperatureC >= 37.5) {
            alerts += HealthAlert(
                type = HealthAlertType.FEVER,
                severity = if (recentTemp.temperatureC >= 38.5) {
                    HealthAlert.Severity.DANGER
                } else {
                    HealthAlert.Severity.WARNING
                },
                value = recentTemp.temperatureC
            )
        }

        // Low blood oxygen within the last 24 hours
        val recentOxygen = bloodOxygen
            .filter { it.timestamp in (now - DAY_MS)..now }
            .maxByOrNull { it.timestamp }
        if (recentOxygen != null && recentOxygen.spo2Percent < 95) {
            alerts += HealthAlert(
                type = HealthAlertType.LOW_SPO2,
                severity = if (recentOxygen.spo2Percent < 90) {
                    HealthAlert.Severity.DANGER
                } else {
                    HealthAlert.Severity.WARNING
                },
                value = recentOxygen.spo2Percent.toDouble()
            )
        }

        // Weight change over the last 30 days
        val weights30d = weight
            .filter { it.timestamp in (now - 30 * DAY_MS)..now }
            .sortedBy { it.timestamp }
        if (weights30d.size >= 2) {
            val delta = weights30d.last().weightKg - weights30d.first().weightKg
            if (kotlin.math.abs(delta) >= 2.0) {
                alerts += HealthAlert(
                    type = HealthAlertType.WEIGHT_CHANGE,
                    severity = HealthAlert.Severity.WARNING,
                    value = delta
                )
            }
        }

        // Latest cholesterol above target
        val latestCholesterol = cholesterol.filter { it.timestamp <= now }.maxByOrNull { it.timestamp }
        if (latestCholesterol != null && latestCholesterol.totalCholesterol > 5.2) {
            alerts += HealthAlert(
                type = HealthAlertType.CHOLESTEROL_HIGH,
                severity = if (latestCholesterol.totalCholesterol > 6.2) {
                    HealthAlert.Severity.DANGER
                } else {
                    HealthAlert.Severity.WARNING
                },
                value = latestCholesterol.totalCholesterol
            )
        }

        // Latest uric acid above target (unit-aware: >20 treated as µmol/L)
        val latestUric = uricAcid.filter { it.timestamp <= now }.maxByOrNull { it.timestamp }
        if (latestUric != null) {
            val isMicromol = latestUric.uricAcidLevel > 20.0
            val threshold = if (isMicromol) 420.0 else 7.0
            if (latestUric.uricAcidLevel > threshold) {
                alerts += HealthAlert(
                    type = HealthAlertType.URIC_ACID_HIGH,
                    severity = HealthAlert.Severity.WARNING,
                    value = latestUric.uricAcidLevel
                )
            }
        }

        return alerts.sortedWith(
            compareByDescending<HealthAlert> { it.severity == HealthAlert.Severity.DANGER }
                .thenBy { it.type.ordinal }
        )
    }
}
