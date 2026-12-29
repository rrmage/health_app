package com.healthmonitor.ui.screens

import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import com.healthmonitor.data.repository.HealthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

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

    @Test
    fun `uiState contains last measurements after load`() = runTest {
        val bp = BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 72, timestamp = 1000L)
        val sugar = BloodSugarMeasurement(glucoseLevel = 5.5, timestamp = 2000L)
        val uricAcid = UricAcidMeasurement(uricAcidLevel = 5.0, timestamp = 3000L)
        val weight = WeightMeasurement(weightKg = 74.5, heightCm = 180.0, timestamp = 4000L)
        val temperature = BodyTemperatureMeasurement(temperatureC = 36.7, timestamp = 5000L)
        val oxygen = BloodOxygenMeasurement(spo2Percent = 98, pulse = 70, timestamp = 6000L)
        val cholesterol = CholesterolMeasurement(totalCholesterol = 4.6, timestamp = 7000L)
        val lowStock = listOf(
            Medication(name = "Low", dosage = "10mg", timesPerDay = 1, stockQuantity = 1,
                minStockThreshold = 5, lastPurchaseDate = 1000L, purchaseIntervalDays = 30)
        )
        val purchaseNeeded = listOf(
            Medication(name = "Buy", dosage = "10mg", timesPerDay = 1, stockQuantity = 0,
                minStockThreshold = 5, lastPurchaseDate = 1000L, purchaseIntervalDays = 1)
        )

        whenever(repository.getAllBloodPressureMeasurements()).thenReturn(flowOf(listOf(bp)))
        whenever(repository.getAllBloodSugarMeasurements()).thenReturn(flowOf(listOf(sugar)))
        whenever(repository.getAllUricAcidMeasurements()).thenReturn(flowOf(listOf(uricAcid)))
        whenever(repository.getAllWeightMeasurements()).thenReturn(flowOf(listOf(weight)))
        whenever(repository.getAllBodyTemperatureMeasurements()).thenReturn(flowOf(listOf(temperature)))
        whenever(repository.getAllBloodOxygenMeasurements()).thenReturn(flowOf(listOf(oxygen)))
        whenever(repository.getAllCholesterolMeasurements()).thenReturn(flowOf(listOf(cholesterol)))
        whenever(repository.getLowStockMedications()).thenReturn(flowOf(lowStock))
        whenever(repository.getMedicationsNeedingPurchase()).thenReturn(flowOf(purchaseNeeded))

        val viewModel = HomeViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(bp, viewModel.uiState.value.lastMeasurement)
        assertEquals(sugar, viewModel.uiState.value.lastSugarMeasurement)
        assertEquals(uricAcid, viewModel.uiState.value.lastUricAcidMeasurement)
        assertEquals(weight, viewModel.uiState.value.lastWeightMeasurement)
        assertEquals(temperature, viewModel.uiState.value.lastTemperatureMeasurement)
        assertEquals(oxygen, viewModel.uiState.value.lastBloodOxygenMeasurement)
        assertEquals(cholesterol, viewModel.uiState.value.lastCholesterolMeasurement)
        assertEquals(1, viewModel.uiState.value.lowStockMedications.size)
        assertEquals(1, viewModel.uiState.value.purchaseNeededMedications.size)
    }
}
