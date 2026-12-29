package com.healthmonitor.ui.screens

import android.content.Context
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.repository.HealthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class AddScreenViewModelStateTest {

    @Test
    fun `blood sugar save emits Saved only after repository insert`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = mock<HealthRepository>()
            whenever(repo.insertBloodSugarMeasurement(any())).thenReturn(1L)
            val vm = AddBloodSugarViewModel(repo)

            vm.saveMeasurement(5.5, "fasting", "", "", "", 0.0, 1000L)
            advanceUntilIdle()

            assertEquals(AddBloodSugarViewModel.UiState.Saved, vm.uiState.value)
            verify(repo).insertBloodSugarMeasurement(any())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `blood sugar invalid input emits Error and does not navigate`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = mock<HealthRepository>()
            val vm = AddBloodSugarViewModel(repo)

            vm.saveMeasurement(0.0, "fasting", "", "", "", 0.0, 1000L)
            advanceUntilIdle()

            assertTrue(vm.uiState.value is AddBloodSugarViewModel.UiState.Error)
            verify(repo, org.mockito.kotlin.never()).insertBloodSugarMeasurement(any())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `uric acid save emits Saved only after repository insert`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = mock<HealthRepository>()
            whenever(repo.insertUricAcidMeasurement(any())).thenReturn(1L)
            val vm = AddUricAcidViewModel(repo)

            vm.saveMeasurement(5.0, "note", 1000L)
            advanceUntilIdle()

            assertEquals(AddUricAcidViewModel.UiState.Saved, vm.uiState.value)
            verify(repo).insertUricAcidMeasurement(any())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `medication save emits Saved and inserts new medication with transient zero id`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = mock<HealthRepository>()
            whenever(repo.insertMedication(any())).thenReturn(42L)
            val vm = AddEditMedicationViewModel(repo, mock<Context>())

            vm.saveMedication(
                id = 0L,
                name = "Aspirin",
                dosage = "100mg",
                timesPerDay = 1,
                stockQuantity = 30,
                minStockThreshold = 5,
                purchaseIntervalDays = 30,
                reminderTimes = listOf("08:00"),
                reminderEnabled = true,
                scheduleType = "daily"
            )
            advanceUntilIdle()

            assertEquals(AddEditMedicationViewModel.UiState.Saved, vm.uiState.value)
            val captor = argumentCaptor<Medication>()
            verify(repo).insertMedication(captor.capture())
            assertEquals(0L, captor.firstValue.id)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `medication save rejects weekly schedule without days`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = mock<HealthRepository>()
            val vm = AddEditMedicationViewModel(repo, mock<Context>())

            vm.saveMedication(
                id = 0L,
                name = "Aspirin",
                dosage = "100mg",
                timesPerDay = 1,
                stockQuantity = 30,
                minStockThreshold = 5,
                purchaseIntervalDays = 30,
                reminderTimes = listOf("08:00"),
                reminderEnabled = true,
                scheduleType = "weekly",
                scheduleDaysOfWeek = ""
            )
            advanceUntilIdle()

            val state = vm.uiState.value
            assertTrue(state is AddEditMedicationViewModel.UiState.Error)
            assertEquals(
                "Select at least one day of the week",
                (state as AddEditMedicationViewModel.UiState.Error).message
            )
            verify(repo, org.mockito.kotlin.never()).insertMedication(any())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `medication save rejects malformed reminder time`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = mock<HealthRepository>()
            val vm = AddEditMedicationViewModel(repo, mock<Context>())

            vm.saveMedication(
                id = 0L,
                name = "Aspirin",
                dosage = "100mg",
                timesPerDay = 1,
                stockQuantity = 30,
                minStockThreshold = 5,
                purchaseIntervalDays = 30,
                reminderTimes = listOf("25:99"),
                reminderEnabled = true
            )
            advanceUntilIdle()

            val state = vm.uiState.value
            assertTrue(state is AddEditMedicationViewModel.UiState.Error)
            assertEquals(
                "Reminder times must use HH:mm format",
                (state as AddEditMedicationViewModel.UiState.Error).message
            )
            verify(repo, org.mockito.kotlin.never()).insertMedication(any())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `medication save rejects course with zero duration`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = mock<HealthRepository>()
            val vm = AddEditMedicationViewModel(repo, mock<Context>())

            vm.saveMedication(
                id = 0L,
                name = "Aspirin",
                dosage = "100mg",
                timesPerDay = 1,
                stockQuantity = 30,
                minStockThreshold = 5,
                purchaseIntervalDays = 30,
                reminderTimes = listOf("08:00"),
                reminderEnabled = true,
                scheduleType = "course",
                courseDays = 0
            )
            advanceUntilIdle()

            val state = vm.uiState.value
            assertTrue(state is AddEditMedicationViewModel.UiState.Error)
            assertEquals(
                "Course duration must be between 1 and 365 days",
                (state as AddEditMedicationViewModel.UiState.Error).message
            )
            verify(repo, org.mockito.kotlin.never()).insertMedication(any())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `delete medication removes it and cancels its alarm`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = mock<HealthRepository>()
            val context = mock<Context>()
            whenever(repo.getAllMedications()).thenReturn(flowOf(emptyList()))
            val vm = MedicationsViewModel(repo, context)
            advanceUntilIdle()

            val medication = Medication(
                id = 7L, name = "Aspirin", dosage = "100mg", timesPerDay = 1,
                stockQuantity = 30, minStockThreshold = 5, lastPurchaseDate = 1000L,
                purchaseIntervalDays = 30, reminderEnabled = true, reminderTimes = listOf("08:00")
            )
            vm.deleteMedication(medication)
            advanceUntilIdle()

            verify(repo).deleteMedication(medication)
            verify(context).getSystemService(Context.ALARM_SERVICE)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
