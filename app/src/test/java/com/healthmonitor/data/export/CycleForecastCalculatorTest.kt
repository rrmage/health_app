package com.healthmonitor.data.export

import com.healthmonitor.data.local.CycleForecastCalculator
import com.healthmonitor.data.local.ForecastConfidence
import com.healthmonitor.data.model.CycleRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import java.time.LocalDate

class CycleForecastCalculatorTest {

    private fun epochDay(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day).toEpochDay()

    @Test
    fun `calculate returns null for empty list`() {
        assertNull(CycleForecastCalculator.calculate(emptyList()))
    }

    @Test
    fun `calculate with single record uses defaults and LOW confidence`() {
        val records = listOf(
            CycleRecord(
                id = 1,
                startEpochDay = epochDay(2024, 1, 1),
                endEpochDay = epochDay(2024, 1, 5),
                flowIntensity = "MEDIUM",
                symptoms = null,
                notes = null
            )
        )

        val forecast = CycleForecastCalculator.calculate(records)

        assertNotNull(forecast)
        assertEquals(28, forecast!!.averageCycleDays)
        assertEquals(5, forecast.averagePeriodDays)
        assertEquals(LocalDate.of(2024, 1, 29), forecast.nextPeriodStart)
        assertEquals(LocalDate.of(2024, 2, 2), forecast.predictedPeriodEnd)
        assertEquals(ForecastConfidence.LOW, forecast.confidence)
        assertSame(ForecastConfidence.LOW, forecast.confidence)
    }

    @Test
    fun `calculate with three even cycles computes averages and MEDIUM confidence`() {
        // 28-day cycles starting Jan 1, Jan 29, Feb 26
        val records = listOf(
            CycleRecord(id = 1, startEpochDay = epochDay(2024, 1, 1), endEpochDay = epochDay(2024, 1, 5)),
            CycleRecord(id = 2, startEpochDay = epochDay(2024, 1, 29), endEpochDay = epochDay(2024, 2, 2)),
            CycleRecord(id = 3, startEpochDay = epochDay(2024, 2, 26), endEpochDay = epochDay(2024, 3, 1))
        )

        val forecast = CycleForecastCalculator.calculate(records)

        assertNotNull(forecast)
        assertEquals(28, forecast!!.averageCycleDays) // (28 + 28) / 2 = 28
        assertEquals(5, forecast.averagePeriodDays)   // all 5 days
        assertEquals(LocalDate.of(2024, 3, 25), forecast.nextPeriodStart) // Feb 26 + 28 days
        assertEquals(ForecastConfidence.MEDIUM, forecast.confidence) // 2 cycle lengths
    }

    @Test
    fun `calculate with six even cycles gives HIGH confidence`() {
        val records = (0 until 6).mapIndexed { i, _ ->
            CycleRecord(
                id = (i + 1).toLong(),
                startEpochDay = epochDay(2024, 1, 1).plus(i * 28),
                endEpochDay = epochDay(2024, 1, 1).plus(i * 28).plus(4)
            )
        }

        val forecast = CycleForecastCalculator.calculate(records)

        assertNotNull(forecast)
        assertEquals(28, forecast!!.averageCycleDays)
        assertEquals(5, forecast.averagePeriodDays)
        assertSame(ForecastConfidence.HIGH, forecast.confidence) // 5 cycle lengths >= 4
    }

    @Test
    fun `calculate ignores outlier cycle lengths (10 and 90 days)`() {
        // Normal cycles: Jan 1 -> Jan 29 (28), Jan 29 -> Feb 26 (28)
        // Outliers: Feb 26 -> Mar 7 (10 days, too short), Mar 7 -> Jun 15 (100 days, too long)
        val records = listOf(
            CycleRecord(id = 1, startEpochDay = epochDay(2024, 1, 1), endEpochDay = epochDay(2024, 1, 5)),
            CycleRecord(id = 2, startEpochDay = epochDay(2024, 1, 29), endEpochDay = epochDay(2024, 2, 2)),
            CycleRecord(id = 3, startEpochDay = epochDay(2024, 2, 26), endEpochDay = epochDay(2024, 3, 7)),  // 10-day cycle - outlier
            CycleRecord(id = 4, startEpochDay = epochDay(2024, 3, 7), endEpochDay = epochDay(2024, 6, 15))   // 100-day cycle - outlier
        )

        val forecast = CycleForecastCalculator.calculate(records)

        assertNotNull(forecast)
        // Only 28 and 28 should remain (10 and 100 filtered out)
        assertEquals(28, forecast!!.averageCycleDays)
        assertEquals(ForecastConfidence.MEDIUM, forecast.confidence) // 2 valid cycle lengths
    }

    @Test
    fun `calculate excludes open record from period length calculation`() {
        val records = listOf(
            CycleRecord(id = 1, startEpochDay = epochDay(2024, 1, 1), endEpochDay = epochDay(2024, 1, 5)),  // 5 days
            CycleRecord(id = 2, startEpochDay = epochDay(2024, 1, 29), endEpochDay = null)                 // ongoing - excluded
        )

        val forecast = CycleForecastCalculator.calculate(records)

        assertNotNull(forecast)
        assertEquals(5, forecast!!.averagePeriodDays) // only first record counts
        assertEquals(ForecastConfidence.LOW, forecast.confidence) // only 1 cycle length
    }

    @Test
    fun `calculate ovulation and fertile window`() {
        val records = listOf(
            CycleRecord(id = 1, startEpochDay = epochDay(2024, 1, 1), endEpochDay = epochDay(2024, 1, 5)),
            CycleRecord(id = 2, startEpochDay = epochDay(2024, 1, 29), endEpochDay = epochDay(2024, 2, 2))
        )

        val forecast = CycleForecastCalculator.calculate(records)

        assertNotNull(forecast)
        // Next period: Jan 29 + 28 = Feb 26
        // Ovulation: Feb 26 - 14 = Feb 12
        // Fertile window: Feb 8 - Feb 13
        assertEquals(LocalDate.of(2024, 2, 26), forecast!!.nextPeriodStart)
        assertEquals(LocalDate.of(2024, 2, 12), forecast.estimatedOvulationDay)
        assertEquals(LocalDate.of(2024, 2, 8), forecast.fertileWindowStart)
        assertEquals(LocalDate.of(2024, 2, 13), forecast.fertileWindowEnd)
    }
}