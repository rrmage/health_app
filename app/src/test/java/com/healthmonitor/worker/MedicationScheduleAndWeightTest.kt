package com.healthmonitor.worker

import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.WeightMeasurement
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.ui.screens.AddWeightViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MedicationScheduleAndWeightTest {

    private fun sampleMedication(
        scheduleType: String = "daily",
        scheduleDaysOfWeek: String = "",
        courseDays: Int = 0,
        lastPurchaseDate: Long = 0L
    ) = Medication(
        id = 1L,
        name = "TestMed",
        dosage = "10mg",
        timesPerDay = 1,
        stockQuantity = 30,
        minStockThreshold = 5,
        lastPurchaseDate = lastPurchaseDate,
        purchaseIntervalDays = 30,
        reminderEnabled = true,
        reminderTimes = listOf("08:00"),
        scheduleType = scheduleType,
        scheduleDaysOfWeek = scheduleDaysOfWeek,
        courseDays = courseDays
    )

    @Test
    fun `daily schedule is always allowed`() {
        val med = sampleMedication(scheduleType = "daily")
        assertTrue(AlarmScheduler.isAllowedToday(med))
    }

    @Test
    fun `every other day allows day 0 and day 2, blocks day 1`() {
        val start = 1_700_000_000_000L
        val med = sampleMedication(scheduleType = "every_other_day", lastPurchaseDate = start)
        assertTrue(AlarmScheduler.isAllowedToday(med, start))
        assertFalse(AlarmScheduler.isAllowedToday(med, start + TimeUnit.DAYS.toMillis(1)))
        assertTrue(AlarmScheduler.isAllowedToday(med, start + TimeUnit.DAYS.toMillis(2)))
    }

    @Test
    fun `weekly schedule matches selected days of week`() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 29, 10, 0, 0) // Tuesday (DAY_OF_WEEK = 3)
        }
        val tuesdayDow = cal.get(Calendar.DAY_OF_WEEK)
        val medAllowed = sampleMedication(scheduleType = "weekly", scheduleDaysOfWeek = "$tuesdayDow,6")
        val medBlocked = sampleMedication(scheduleType = "weekly", scheduleDaysOfWeek = "1,2")
        val medEmpty = sampleMedication(scheduleType = "weekly", scheduleDaysOfWeek = "")

        assertTrue(AlarmScheduler.isAllowedToday(medAllowed, cal.timeInMillis))
        assertFalse(AlarmScheduler.isAllowedToday(medBlocked, cal.timeInMillis))
        assertTrue(AlarmScheduler.isAllowedToday(medEmpty, cal.timeInMillis))
    }

    @Test
    fun `course schedule allows days within course and blocks after`() {
        val start = 1_700_000_000_000L
        val med = sampleMedication(scheduleType = "course", courseDays = 5, lastPurchaseDate = start)
        assertTrue(AlarmScheduler.isAllowedToday(med, start))
        assertTrue(AlarmScheduler.isAllowedToday(med, start + TimeUnit.DAYS.toMillis(4)))
        assertFalse(AlarmScheduler.isAllowedToday(med, start + TimeUnit.DAYS.toMillis(5)))
    }

    @Test
    fun `weight measurement calculates bmi correctly`() {
        val withHeight = WeightMeasurement(weightKg = 72.0, heightCm = 180.0, timestamp = 0L)
        val withoutHeight = WeightMeasurement(weightKg = 72.0, heightCm = 0.0, timestamp = 0L)
        assertEquals(22.22, withHeight.bmi, 0.05)
        assertEquals(0.0, withoutHeight.bmi, 0.001)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `add weight viewmodel validates bounds`() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            val repo = mock<HealthRepository>()
            whenever(repo.getAllWeightMeasurements()).thenReturn(flowOf(emptyList()))
            val vm = AddWeightViewModel(repo)
            assertTrue(vm.validate(75.5, 178.0).isValid)
            assertTrue(vm.validate(75.5, 0.0).isValid)
            assertFalse(vm.validate(null, 178.0).isValid)
            assertFalse(vm.validate(0.5, 178.0).isValid)
            assertFalse(vm.validate(600.0, 178.0).isValid)
            assertFalse(vm.validate(75.5, 20.0).isValid)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
