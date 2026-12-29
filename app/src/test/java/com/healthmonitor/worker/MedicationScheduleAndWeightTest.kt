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
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
    fun `medication alarm ids are unique per id and slot and avoid bp and sugar ranges`() {
        val first = AlarmScheduler.medicationAlarmId(1L, 0)
        val secondSlot = AlarmScheduler.medicationAlarmId(1L, 1)
        val otherMed = AlarmScheduler.medicationAlarmId(2L, 0)

        assertNotEquals(first, secondSlot)
        assertNotEquals(first, otherMed)
        assertNotEquals(secondSlot, otherMed)
        assertFalse(first in AlarmScheduler.BP_ALARM_BASE_ID until AlarmScheduler.BP_ALARM_BASE_ID + 100)
        assertFalse(first in AlarmScheduler.SUGAR_ALARM_BASE_ID until AlarmScheduler.SUGAR_ALARM_BASE_ID + 100)
    }

    @Test
    fun `time validation accepts 24 hour values and rejects malformed strings`() {
        assertTrue(AlarmScheduler.isValidTime("08:00"))
        assertTrue(AlarmScheduler.isValidTime("8:05"))
        assertTrue(AlarmScheduler.isValidTime("23:59"))
        assertTrue(AlarmScheduler.isValidTime("00:00"))
        assertFalse(AlarmScheduler.isValidTime("24:00"))
        assertFalse(AlarmScheduler.isValidTime("12:60"))
        assertFalse(AlarmScheduler.isValidTime("abc"))
        assertFalse(AlarmScheduler.isValidTime(""))
    }

    @Test
    fun `next allowed alarm time stays today when reminder time is in future`() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 29, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val med = sampleMedication(scheduleType = "daily")

        val next = AlarmScheduler.calculateNextAllowedAlarmTime(med, 11, 30, now)
        assertNotNull(next)
        val nextCal = Calendar.getInstance().apply { timeInMillis = next!! }
        assertEquals(2026, nextCal.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, nextCal.get(Calendar.MONTH))
        assertEquals(29, nextCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(11, nextCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, nextCal.get(Calendar.MINUTE))
    }

    @Test
    fun `next allowed alarm time moves to next day when time has passed`() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 29, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val med = sampleMedication(scheduleType = "daily")

        val next = AlarmScheduler.calculateNextAllowedAlarmTime(med, 8, 0, now)
        assertNotNull(next)
        val nextCal = Calendar.getInstance().apply { timeInMillis = next!! }
        assertEquals(30, nextCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, nextCal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun `next allowed alarm time skips days disallowed by weekly schedule`() {
        // Tuesday, 29 December 2026 10:00; weekly schedule allows only Friday.
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 29, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val med = sampleMedication(
            scheduleType = "weekly",
            scheduleDaysOfWeek = Calendar.FRIDAY.toString()
        )

        val next = AlarmScheduler.calculateNextAllowedAlarmTime(med, 8, 0, now)
        assertNotNull(next)
        val nextCal = Calendar.getInstance().apply { timeInMillis = next!! }
        assertEquals(Calendar.FRIDAY, nextCal.get(Calendar.DAY_OF_WEEK))
        assertEquals(2027, nextCal.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, nextCal.get(Calendar.MONTH))
        assertEquals(1, nextCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, nextCal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun `next allowed alarm time is null when course is over`() {
        val start = 1_700_000_000_000L
        val med = sampleMedication(
            scheduleType = "course",
            courseDays = 5,
            lastPurchaseDate = start
        )
        val afterCourse = start + TimeUnit.DAYS.toMillis(10)
        assertNull(AlarmScheduler.calculateNextAllowedAlarmTime(med, 8, 0, afterCourse))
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
