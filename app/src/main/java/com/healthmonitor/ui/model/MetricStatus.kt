package com.healthmonitor.ui.model

enum class MetricStatus { NONE, NORMAL, WARNING, HIGH }

internal object MetricStatusRules {

    fun bloodPressure(systolic: Int, diastolic: Int): MetricStatus = when {
        systolic < 130 && diastolic < 85 -> MetricStatus.NORMAL
        systolic < 140 && diastolic < 90 -> MetricStatus.WARNING
        else -> MetricStatus.HIGH
    }

    fun glucose(level: Double): MetricStatus = when {
        level in 3.9..6.1 -> MetricStatus.NORMAL
        level in 6.1..7.8 -> MetricStatus.WARNING
        else -> MetricStatus.HIGH
    }

    fun uricAcid(level: Double): MetricStatus = when {
        level > 20.0 -> if (level <= 420.0) MetricStatus.NORMAL else MetricStatus.WARNING
        else -> if (level <= 7.0) MetricStatus.NORMAL else MetricStatus.WARNING
    }

    fun bmi(value: Double): MetricStatus = when {
        value <= 0.0 -> MetricStatus.NONE
        value in 18.5..24.9 -> MetricStatus.NORMAL
        value in 25.0..29.9 -> MetricStatus.WARNING
        else -> MetricStatus.HIGH
    }

    fun temperature(value: Double): MetricStatus = when {
        value in 36.0..37.3 -> MetricStatus.NORMAL
        value in 37.3..38.0 -> MetricStatus.WARNING
        else -> MetricStatus.HIGH
    }

    fun oxygenSaturation(percent: Int): MetricStatus = when {
        percent >= 95 -> MetricStatus.NORMAL
        percent >= 90 -> MetricStatus.WARNING
        else -> MetricStatus.HIGH
    }

    fun cholesterol(total: Double): MetricStatus = when {
        total <= 5.2 -> MetricStatus.NORMAL
        total <= 6.2 -> MetricStatus.WARNING
        else -> MetricStatus.HIGH
    }
}