package com.healthmonitor.ui.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MetricStatusTest {

    @Test
    fun `blood pressure normal warning and high`() {
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.bloodPressure(120, 80))
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.bloodPressure(129, 84))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.bloodPressure(130, 85))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.bloodPressure(139, 89))
        assertEquals(MetricStatus.HIGH, MetricStatusRules.bloodPressure(140, 90))
        assertEquals(MetricStatus.HIGH, MetricStatusRules.bloodPressure(160, 100))
    }

    @Test
    fun `glucose normal warning and high`() {
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.glucose(3.9))
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.glucose(5.5))
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.glucose(6.1))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.glucose(6.2))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.glucose(7.8))
        assertEquals(MetricStatus.HIGH, MetricStatusRules.glucose(7.9))
        assertEquals(MetricStatus.HIGH, MetricStatusRules.glucose(3.8))
    }

    @Test
    fun `uric acid mg and umol per litre`() {
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.uricAcid(5.0))
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.uricAcid(7.0))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.uricAcid(7.1))
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.uricAcid(21.0))
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.uricAcid(420.0))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.uricAcid(421.0))
    }

    @Test
    fun `bmi normal warning high and unknown`() {
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.bmi(18.5))
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.bmi(22.0))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.bmi(25.0))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.bmi(29.9))
        assertEquals(MetricStatus.HIGH, MetricStatusRules.bmi(30.0))
        assertEquals(MetricStatus.NONE, MetricStatusRules.bmi(0.0))
        assertEquals(MetricStatus.NONE, MetricStatusRules.bmi(-1.0))
    }

    @Test
    fun `temperature normal warning and high`() {
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.temperature(36.0))
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.temperature(37.3))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.temperature(37.4))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.temperature(38.0))
        assertEquals(MetricStatus.HIGH, MetricStatusRules.temperature(38.1))
        assertEquals(MetricStatus.HIGH, MetricStatusRules.temperature(35.9))
    }

    @Test
    fun `oxygen saturation normal warning and high`() {
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.oxygenSaturation(100))
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.oxygenSaturation(95))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.oxygenSaturation(94))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.oxygenSaturation(90))
        assertEquals(MetricStatus.HIGH, MetricStatusRules.oxygenSaturation(89))
    }

    @Test
    fun `cholesterol normal warning and high`() {
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.cholesterol(4.0))
        assertEquals(MetricStatus.NORMAL, MetricStatusRules.cholesterol(5.2))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.cholesterol(5.3))
        assertEquals(MetricStatus.WARNING, MetricStatusRules.cholesterol(6.2))
        assertEquals(MetricStatus.HIGH, MetricStatusRules.cholesterol(6.3))
    }
}