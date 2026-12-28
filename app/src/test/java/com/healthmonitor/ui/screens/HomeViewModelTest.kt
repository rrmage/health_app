package com.healthmonitor.ui.screens

import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.UricAcidMeasurement
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class HomeViewModelTest {

    private lateinit var repository: HealthRepository
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        repository = mock()
        viewModel = HomeViewModel(repository)
    }

    @Test
    fun `uiState contains last measurements after load`() = runTest {
        val bp = BloodPressureMeasurement(systolic = 120, diastolic = 80, pulse = 72, timestamp = 1000L)
        val sugar = BloodSugarMeasurement(glucoseLevel = 5.5, timestamp = 2000L)
        val uricAcid = UricAcidMeasurement(uricAcidLevel = 5.0, timestamp = 3000L)
        val lowStock = listOf(
            Medication(name = "Low", dosage = "10mg", timesPerDay = 1, stockQuantity = 1,
                minStockThreshold = 5, lastPurchaseDate = 1000L, purchaseIntervalDays = 30)
        )
        val purchaseNeeded = listOf(
            Medication(name = "Buy", dosage = "10mg", timesPerDay = 1, stockQuantity = 0,
                minStockThreshold = 5, lastPurchaseDate = 1000L, purchaseIntervalDays = 1)
        )

        whenever(repository.getAllBloodPressureMeasurements()).thenReturn(flow { emitAll(listOf(bp)) })
        whenever(repository.getAllBloodSugarMeasurements()).thenReturn(flow { emitAll(listOf(sugar)) })
        whenever(repository.getAllUricAcidMeasurements()).thenReturn(flow { emitAll(listOf(uricAcid)) })
        whenever(repository.getLowStockMedications()).thenReturn(flow { emitAll(lowStock) })
        whenever(repository.getMedicationsNeedingPurchase()).thenReturn(flow { emitAll(purchaseNeeded) })

        viewModel.uiState.first()

        assertEquals(bp, viewModel.uiState.value.lastMeasurement)
        assertEquals(sugar, viewModel.uiState.value.lastSugarMeasurement)
        assertEquals(uricAcid, viewModel.uiState.value.lastUricAcidMeasurement)
        assertEquals(1, viewModel.uiState.value.lowStockMedications.size)
        assertEquals(1, viewModel.uiState.value.purchaseNeededMedications.size)
    }
}