package com.healthmonitor.ui.screens

import com.healthmonitor.data.analytics.AnalyticsPeriod
import com.healthmonitor.data.analytics.HealthAlertType
import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import com.healthmonitor.data.repository.HealthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: HealthRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun stubFlows(
        bp: List<BloodPressureMeasurement> = emptyList(),
        sugar: List<BloodSugarMeasurement> = emptyList(),
        weight: List<WeightMeasurement> = emptyList(),
        uric: List<UricAcidMeasurement> = emptyList(),
        temperature: List<BodyTemperatureMeasurement> = emptyList(),
        oxygen: List<BloodOxygenMeasurement> = emptyList(),
        cholesterol: List<CholesterolMeasurement> = emptyList()
    ) {
        whenever(repository.getAllBloodPressureMeasurements()).thenReturn(flowOf(bp))
        whenever(repository.getAllBloodSugarMeasurements()).thenReturn(flowOf(sugar))
        whenever(repository.getAllWeightMeasurements()).thenReturn(flowOf(weight))
        whenever(repository.getAllUricAcidMeasurements()).thenReturn(flowOf(uric))
        whenever(repository.getAllBodyTemperatureMeasurements()).thenReturn(flowOf(temperature))
        whenever(repository.getAllBloodOxygenMeasurements()).thenReturn(flowOf(oxygen))
        whenever(repository.getAllCholesterolMeasurements()).thenReturn(flowOf(cholesterol))
    }

    @Test
    fun `uiState emits weekly digest with alerts`() = runTest {
        val now = System.currentTimeMillis()
        val bp = listOf(
            BloodPressureMeasurement(systolic = 150, diastolic = 95, pulse = 80, timestamp = now - 3_600_000),
            BloodPressureMeasurement(systolic = 145, diastolic = 92, pulse = 78, timestamp = now - 7_200_000),
            BloodPressureMeasurement(systolic = 142, diastolic = 91, pulse = 76, timestamp = now - 10_800_000)
        )
        stubFlows(bp = bp)

        val viewModel = AnalyticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as AnalyticsViewModel.UiState.Success
        assertEquals(AnalyticsPeriod.WEEK, state.period)
        assertEquals(3, state.digest.totalMeasurements)
        assertEquals(3, state.digest.bp!!.count)
        assertTrue(state.alerts.any { it.type == HealthAlertType.BP_HIGH_CONSECUTIVE })
    }

    @Test
    fun `setPeriod switches digest period and includes older data`() = runTest {
        val now = System.currentTimeMillis()
        val bp = listOf(
            BloodPressureMeasurement(
                systolic = 120,
                diastolic = 80,
                pulse = 70,
                timestamp = now - 15L * 24 * 60 * 60 * 1000
            )
        )
        stubFlows(bp = bp)

        val viewModel = AnalyticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        var state = viewModel.uiState.value as AnalyticsViewModel.UiState.Success
        assertEquals(AnalyticsPeriod.WEEK, state.period)
        assertEquals(0, state.digest.totalMeasurements)

        viewModel.setPeriod(AnalyticsPeriod.MONTH)
        testDispatcher.scheduler.advanceUntilIdle()

        state = viewModel.uiState.value as AnalyticsViewModel.UiState.Success
        assertEquals(AnalyticsPeriod.MONTH, state.period)
        assertEquals(1, state.digest.totalMeasurements)
        assertEquals(1, state.digest.bp!!.count)
    }

    @Test
    fun `uiState emits error when repository flow fails`() = runTest {
        stubFlows()
        whenever(repository.getAllBloodPressureMeasurements()).thenReturn(
            flow { throw IllegalStateException("boom") }
        )

        val viewModel = AnalyticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is AnalyticsViewModel.UiState.Error)
        assertEquals("boom", (state as AnalyticsViewModel.UiState.Error).message)
    }
}
