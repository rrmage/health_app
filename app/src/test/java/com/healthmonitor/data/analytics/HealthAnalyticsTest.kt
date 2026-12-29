package com.healthmonitor.data.analytics

import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class HealthAnalyticsTest {

    private fun ts(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month, day, hour, minute, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun addDays(base: Long, days: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = base
        cal.add(Calendar.DAY_OF_YEAR, days)
        return cal.timeInMillis
    }

    private val now = ts(2026, Calendar.JUNE, 15, 12)

    private fun digest(
        period: AnalyticsPeriod = AnalyticsPeriod.WEEK,
        bp: List<BloodPressureMeasurement> = emptyList(),
        sugar: List<BloodSugarMeasurement> = emptyList(),
        weight: List<WeightMeasurement> = emptyList(),
        uric: List<UricAcidMeasurement> = emptyList(),
        temperature: List<BodyTemperatureMeasurement> = emptyList(),
        oxygen: List<BloodOxygenMeasurement> = emptyList(),
        cholesterol: List<CholesterolMeasurement> = emptyList()
    ) = HealthAnalytics.buildDigest(
        now = now,
        period = period,
        bloodPressure = bp,
        bloodSugar = sugar,
        weight = weight,
        uricAcid = uric,
        temperature = temperature,
        bloodOxygen = oxygen,
        cholesterol = cholesterol
    )

    @Test
    fun `weekly digest compares current and previous periods`() {
        val bp = listOf(
            BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 70, timestamp = addDays(now, -1)),
            BloodPressureMeasurement(systolic = 130, diastolic = 85, pulse = 80, timestamp = addDays(now, -2)),
            BloodPressureMeasurement(systolic = 140, diastolic = 90, pulse = 76, timestamp = addDays(now, -8)),
            BloodPressureMeasurement(systolic = 150, diastolic = 95, pulse = 84, timestamp = addDays(now, -9))
        )
        val sugar = listOf(
            BloodSugarMeasurement(glucoseLevel = 5.5, timestamp = addDays(now, -1)),
            BloodSugarMeasurement(glucoseLevel = 6.5, timestamp = addDays(now, -2)),
            BloodSugarMeasurement(glucoseLevel = 7.0, timestamp = addDays(now, -8))
        )
        val weight = listOf(
            WeightMeasurement(weightKg = 80.0, heightCm = 180.0, timestamp = addDays(now, -25)),
            WeightMeasurement(weightKg = 82.0, heightCm = 180.0, timestamp = addDays(now, -3)),
            WeightMeasurement(weightKg = 83.0, heightCm = 180.0, timestamp = addDays(now, -1))
        )
        val uric = listOf(
            UricAcidMeasurement(uricAcidLevel = 350.0, timestamp = addDays(now, -1)),
            UricAcidMeasurement(uricAcidLevel = 300.0, timestamp = addDays(now, -8))
        )
        val temperature = listOf(
            BodyTemperatureMeasurement(temperatureC = 36.6, timestamp = addDays(now, -1)),
            BodyTemperatureMeasurement(temperatureC = 37.0, timestamp = addDays(now, -2))
        )
        val oxygen = listOf(
            BloodOxygenMeasurement(spo2Percent = 98, timestamp = addDays(now, -1)),
            BloodOxygenMeasurement(spo2Percent = 96, timestamp = addDays(now, -2))
        )
        val cholesterol = listOf(
            CholesterolMeasurement(totalCholesterol = 5.6, timestamp = addDays(now, -100)),
            CholesterolMeasurement(totalCholesterol = 4.8, timestamp = addDays(now, -20))
        )

        val result = digest(
            bp = bp, sugar = sugar, weight = weight, uric = uric,
            temperature = temperature, oxygen = oxygen, cholesterol = cholesterol
        )

        val bpDigest = result.bp
        assertNotNull(bpDigest)
        assertEquals(2, bpDigest!!.count)
        assertEquals(125.0, bpDigest.avgSystolic, 0.001)
        assertEquals(82.5, bpDigest.avgDiastolic, 0.001)
        assertEquals(75.0, bpDigest.avgPulse, 0.001)
        assertEquals(50, bpDigest.normalPercent)
        assertEquals(145.0, result.bpPreviousAvgSystolic!!, 0.001)
        assertEquals(92.5, result.bpPreviousAvgDiastolic!!, 0.001)

        assertEquals(6.0, result.sugarAvg!!, 0.001)
        assertEquals(7.0, result.sugarPreviousAvg!!, 0.001)
        assertEquals(2, result.sugarCount)

        assertEquals(350.0, result.uricAcidAvg!!, 0.001)
        assertEquals(300.0, result.uricAcidPreviousAvg!!, 0.001)

        assertEquals(83.0, result.weightLatestKg!!, 0.001)
        assertEquals(1.0, result.weightPeriodChangeKg!!, 0.001)
        assertEquals(3.0, result.weight30dChangeKg!!, 0.001)

        assertEquals(36.8, result.temperatureAvg!!, 0.001)
        assertEquals(37.0, result.temperatureMax!!, 0.001)
        assertEquals(97.0, result.spo2Avg!!, 0.001)
        assertEquals(96, result.spo2Min)
        assertEquals(4.8, result.cholesterolLatestTotal!!, 0.001)
        assertEquals(11, result.totalMeasurements)
    }

    @Test
    fun `monthly period includes older measurements`() {
        val bp = listOf(
            BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 70, timestamp = addDays(now, -15)),
            BloodPressureMeasurement(systolic = 130, diastolic = 85, pulse = 75, timestamp = addDays(now, -1))
        )

        val week = digest(period = AnalyticsPeriod.WEEK, bp = bp)
        assertEquals(1, week.bp!!.count)

        val month = digest(period = AnalyticsPeriod.MONTH, bp = bp)
        assertEquals(2, month.bp!!.count)
        assertEquals(125.0, month.bp!!.avgSystolic, 0.001)
    }

    @Test
    fun `morning and evening blood pressure averages`() {
        val bp = listOf(
            BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 70, timestamp = ts(2026, Calendar.JUNE, 14, 8)),
            BloodPressureMeasurement(systolic = 130, diastolic = 85, pulse = 72, timestamp = ts(2026, Calendar.JUNE, 14, 14)),
            BloodPressureMeasurement(systolic = 140, diastolic = 90, pulse = 74, timestamp = ts(2026, Calendar.JUNE, 14, 20))
        )

        val result = digest(bp = bp).bp!!

        assertEquals(3, result.count)
        assertEquals(1, result.morningCount)
        assertEquals(1, result.eveningCount)
        assertEquals(120.0, result.morningAvgSystolic!!, 0.001)
        assertEquals(80.0, result.morningAvgDiastolic!!, 0.001)
        assertEquals(140.0, result.eveningAvgSystolic!!, 0.001)
        assertEquals(90.0, result.eveningAvgDiastolic!!, 0.001)
        assertEquals(130.0, result.avgSystolic, 0.001)
    }

    @Test
    fun `empty data produces empty digest`() {
        val result = digest()

        assertEquals(0, result.totalMeasurements)
        assertNull(result.bp)
        assertNull(result.sugarAvg)
        assertNull(result.uricAcidAvg)
        assertNull(result.weightLatestKg)
        assertNull(result.weightPeriodChangeKg)
        assertNull(result.weight30dChangeKg)
        assertNull(result.temperatureAvg)
        assertNull(result.spo2Avg)
        assertNull(result.cholesterolLatestTotal)
    }

    @Test
    fun `detectAlerts returns all relevant anomalies with danger first`() {
        val bp = listOf(
            BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 70, timestamp = addDays(now, -5)),
            BloodPressureMeasurement(systolic = 150, diastolic = 95, pulse = 80, timestamp = addDays(now, -3)),
            BloodPressureMeasurement(systolic = 145, diastolic = 92, pulse = 78, timestamp = addDays(now, -2)),
            BloodPressureMeasurement(systolic = 142, diastolic = 91, pulse = 76, timestamp = addDays(now, -1))
        )
        val sugar = listOf(
            BloodSugarMeasurement(glucoseLevel = 5.0, measurementType = "fasting", timestamp = addDays(now, -4)),
            BloodSugarMeasurement(glucoseLevel = 8.0, measurementType = "fasting", timestamp = addDays(now, -3)),
            BloodSugarMeasurement(glucoseLevel = 8.2, measurementType = "fasting", timestamp = addDays(now, -2)),
            BloodSugarMeasurement(glucoseLevel = 8.5, measurementType = "fasting", timestamp = addDays(now, -1))
        )
        val weight = listOf(
            WeightMeasurement(weightKg = 80.0, timestamp = addDays(now, -25)),
            WeightMeasurement(weightKg = 83.0, timestamp = addDays(now, -1))
        )
        val temperature = listOf(
            BodyTemperatureMeasurement(temperatureC = 38.6, timestamp = addDays(now, 0) - 60 * 60 * 1000)
        )
        val oxygen = listOf(
            BloodOxygenMeasurement(spo2Percent = 92, timestamp = addDays(now, 0) - 2 * 60 * 60 * 1000)
        )
        val cholesterol = listOf(
            CholesterolMeasurement(totalCholesterol = 6.5, timestamp = addDays(now, -10))
        )
        val uric = listOf(
            UricAcidMeasurement(uricAcidLevel = 450.0, timestamp = addDays(now, -1))
        )

        val alerts = HealthAnalytics.detectAlerts(
            now = now,
            bloodPressure = bp,
            bloodSugar = sugar,
            weight = weight,
            uricAcid = uric,
            temperature = temperature,
            bloodOxygen = oxygen,
            cholesterol = cholesterol
        )

        assertEquals(7, alerts.size)
        assertEquals(HealthAlertType.FEVER, alerts.first().type)
        assertEquals(HealthAlert.Severity.DANGER, alerts.first().severity)
        val types = alerts.map { it.type }.toSet()
        assertEquals(HealthAlertType.values().toSet(), types)

        val bpAlert = alerts.first { it.type == HealthAlertType.BP_HIGH_CONSECUTIVE }
        assertEquals(142.0, bpAlert.value, 0.001)
        assertEquals(91.0, bpAlert.secondaryValue, 0.001)
        assertEquals(3, bpAlert.count)

        val sugarAlert = alerts.first { it.type == HealthAlertType.SUGAR_HIGH_CONSECUTIVE }
        assertEquals(8.5, sugarAlert.value, 0.001)
        assertEquals(3, sugarAlert.count)

        val weightAlert = alerts.first { it.type == HealthAlertType.WEIGHT_CHANGE }
        assertEquals(3.0, weightAlert.value, 0.001)
    }

    @Test
    fun `normal values produce no alerts`() {
        val bp = (1..3).map {
            BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 70, timestamp = addDays(now, -it))
        }
        val sugar = (1..3).map {
            BloodSugarMeasurement(glucoseLevel = 5.5, measurementType = "fasting", timestamp = addDays(now, -it))
        }
        val weight = listOf(
            WeightMeasurement(weightKg = 70.5, timestamp = addDays(now, -5)),
            WeightMeasurement(weightKg = 71.0, timestamp = addDays(now, -1))
        )
        val temperature = listOf(
            BodyTemperatureMeasurement(temperatureC = 36.7, timestamp = now - 60 * 60 * 1000)
        )
        val oxygen = listOf(
            BloodOxygenMeasurement(spo2Percent = 98, timestamp = now - 60 * 60 * 1000)
        )
        val cholesterol = listOf(
            CholesterolMeasurement(totalCholesterol = 4.8, timestamp = addDays(now, -10))
        )
        val uric = listOf(
            UricAcidMeasurement(uricAcidLevel = 5.5, timestamp = addDays(now, -1))
        )

        val alerts = HealthAnalytics.detectAlerts(
            now = now,
            bloodPressure = bp,
            bloodSugar = sugar,
            weight = weight,
            uricAcid = uric,
            temperature = temperature,
            bloodOxygen = oxygen,
            cholesterol = cholesterol
        )

        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `stale fever is ignored`() {
        val temperature = listOf(
            BodyTemperatureMeasurement(temperatureC = 38.6, timestamp = addDays(now, -3))
        )

        val alerts = HealthAnalytics.detectAlerts(now = now, temperature = temperature)

        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `uric acid alert respects units`() {
        val mgHigh = HealthAnalytics.detectAlerts(
            now = now,
            uricAcid = listOf(UricAcidMeasurement(uricAcidLevel = 7.5, timestamp = addDays(now, -1)))
        )
        assertTrue(mgHigh.any { it.type == HealthAlertType.URIC_ACID_HIGH })

        val micromolNormal = HealthAnalytics.detectAlerts(
            now = now,
            uricAcid = listOf(UricAcidMeasurement(uricAcidLevel = 380.0, timestamp = addDays(now, -1)))
        )
        assertTrue(micromolNormal.isEmpty())

        val micromolHigh = HealthAnalytics.detectAlerts(
            now = now,
            uricAcid = listOf(UricAcidMeasurement(uricAcidLevel = 430.0, timestamp = addDays(now, -1)))
        )
        assertTrue(micromolHigh.any { it.type == HealthAlertType.URIC_ACID_HIGH })
    }
}
