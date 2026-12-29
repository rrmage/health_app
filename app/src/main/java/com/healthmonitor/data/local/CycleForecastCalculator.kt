package com.healthmonitor.data.local

import com.healthmonitor.data.model.CycleRecord
import java.time.LocalDate
import kotlin.math.roundToInt

enum class ForecastConfidence { LOW, MEDIUM, HIGH }

data class CycleForecast(
    val averageCycleDays: Int,
    val averagePeriodDays: Int,
    val nextPeriodStart: LocalDate,
    val predictedPeriodEnd: LocalDate,
    val estimatedOvulationDay: LocalDate,
    val fertileWindowStart: LocalDate,
    val fertileWindowEnd: LocalDate,
    val confidence: ForecastConfidence
)

object CycleForecastCalculator {

    private const val DEFAULT_CYCLE_DAYS = 28
    private const val DEFAULT_PERIOD_DAYS = 5
    private const val MIN_VALID_CYCLE = 18
    private const val MAX_VALID_CYCLE = 45
    private const val MAX_SAMPLES = 6

    fun calculate(records: List<CycleRecord>): CycleForecast? {
        if (records.isEmpty()) return null

        val sorted = records.sortedBy { it.startEpochDay }
        val latestStart = LocalDate.ofEpochDay(sorted.last().startEpochDay)

        // Длины циклов между соседними датами начала, отбрасываем выбросы
        val cycleLengths = sorted
            .zipWithNext { prev, curr -> (curr.startEpochDay - prev.startEpochDay).toInt() }
            .filter { it in MIN_VALID_CYCLE..MAX_VALID_CYCLE }
            .takeLast(MAX_SAMPLES)

        val avgCycle = if (cycleLengths.isNotEmpty()) {
            cycleLengths.average().roundToInt()
        } else {
            DEFAULT_CYCLE_DAYS
        }

        // Длительность менструации по завершённым записям
        val periodLengths = sorted
            .mapNotNull { rec ->
                rec.endEpochDay?.let { (it - rec.startEpochDay + 1).toInt() }
            }
            .filter { it in 1..12 }
            .takeLast(MAX_SAMPLES)

        val avgPeriod = if (periodLengths.isNotEmpty()) {
            periodLengths.average().roundToInt()
        } else {
            DEFAULT_PERIOD_DAYS
        }

        val nextStart = latestStart.plusDays(avgCycle.toLong())
        val ovulation = nextStart.minusDays(14)

        val confidence = when {
            cycleLengths.size >= 4 -> ForecastConfidence.HIGH
            cycleLengths.size >= 2 -> ForecastConfidence.MEDIUM
            else -> ForecastConfidence.LOW
        }

        return CycleForecast(
            averageCycleDays = avgCycle,
            averagePeriodDays = avgPeriod,
            nextPeriodStart = nextStart,
            predictedPeriodEnd = nextStart.plusDays((avgPeriod - 1).toLong()),
            estimatedOvulationDay = ovulation,
            fertileWindowStart = ovulation.minusDays(4),
            fertileWindowEnd = ovulation.plusDays(1),
            confidence = confidence
        )
    }
}