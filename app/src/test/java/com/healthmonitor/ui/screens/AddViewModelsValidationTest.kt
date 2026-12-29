package com.healthmonitor.ui.screens

import com.healthmonitor.data.repository.HealthRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.mock

class AddViewModelsValidationTest {

    private val repo: HealthRepository = mock()

    // ---------- AddBloodPressureViewModel ----------

    @Test
    fun `blood pressure validate accepts valid values`() {
        val vm = AddBloodPressureViewModel(repo)
        val result = vm.validate(120, 80, 72)
        assertTrue(result.isValid)
    }

    @Test
    fun `blood pressure validate rejects zero systolic`() {
        val vm = AddBloodPressureViewModel(repo)
        val result = vm.validate(0, 80, 72)
        assertFalse(result.isValid)
        assertEquals("Systolic must be between 1 and 250", result.errorMessage)
    }

    @Test
    fun `blood pressure validate rejects high systolic`() {
        val vm = AddBloodPressureViewModel(repo)
        val result = vm.validate(300, 80, 72)
        assertFalse(result.isValid)
        assertEquals("Systolic must be between 1 and 250", result.errorMessage)
    }

    @Test
    fun `blood pressure validate rejects negative pulse`() {
        val vm = AddBloodPressureViewModel(repo)
        val result = vm.validate(120, 80, -10)
        assertFalse(result.isValid)
        assertEquals("Pulse must be between 1 and 200", result.errorMessage)
    }

    // ---------- AddBloodSugarViewModel ----------

    @Test
    fun `blood sugar validate accepts valid values`() {
        val vm = AddBloodSugarViewModel(repo)
        val result = vm.validate(5.5, 2.0)
        assertTrue(result.isValid)
    }

    @Test
    fun `blood sugar validate rejects zero glucose`() {
        val vm = AddBloodSugarViewModel(repo)
        val result = vm.validate(0.0, 2.0)
        assertFalse(result.isValid)
        assertEquals("Glucose level must be between 0.1 and 50.0", result.errorMessage)
    }

    @Test
    fun `blood sugar validate rejects high bread units`() {
        val vm = AddBloodSugarViewModel(repo)
        val result = vm.validate(5.5, 25.0)
        assertFalse(result.isValid)
        assertEquals("Bread units must be between 0.0 and 20.0", result.errorMessage)
    }

    // ---------- AddUricAcidViewModel ----------

    @Test
    fun `uric acid validate accepts valid values`() {
        val vm = AddUricAcidViewModel(repo)
        val result = vm.validate(5.0)
        assertTrue(result.isValid)
    }

    @Test
    fun `uric acid validate rejects zero`() {
        val vm = AddUricAcidViewModel(repo)
        val result = vm.validate(0.0)
        assertFalse(result.isValid)
        assertEquals("Uric acid level must be between 0.1 and 2000.0", result.errorMessage)
    }

    @Test
    fun `uric acid validate rejects too high`() {
        val vm = AddUricAcidViewModel(repo)
        val result = vm.validate(5000.0)
        assertFalse(result.isValid)
        assertEquals("Uric acid level must be between 0.1 and 2000.0", result.errorMessage)
    }

    // ---------- AddBodyTemperatureViewModel ----------

    @Test
    fun `body temperature validate accepts valid values`() {
        val vm = AddBodyTemperatureViewModel(repo)
        assertTrue(vm.validate(36.6).isValid)
    }

    @Test
    fun `body temperature validate rejects out of range values`() {
        val vm = AddBodyTemperatureViewModel(repo)
        assertFalse(vm.validate(20.0).isValid)
        assertFalse(vm.validate(50.0).isValid)
        assertFalse(vm.validate(null).isValid)
    }

    // ---------- AddBloodOxygenViewModel ----------

    @Test
    fun `blood oxygen validate accepts valid values with and without pulse`() {
        val vm = AddBloodOxygenViewModel(repo)
        assertTrue(vm.validate(98, 72).isValid)
        assertTrue(vm.validate(97, null).isValid)
    }

    @Test
    fun `blood oxygen validate rejects out of range values`() {
        val vm = AddBloodOxygenViewModel(repo)
        assertFalse(vm.validate(40, 70).isValid)
        assertFalse(vm.validate(101, 70).isValid)
        assertFalse(vm.validate(98, 10).isValid)
        assertFalse(vm.validate(98, 300).isValid)
    }

    // ---------- AddCholesterolViewModel ----------

    @Test
    fun `cholesterol validate accepts total only and full panel`() {
        val vm = AddCholesterolViewModel(repo)
        assertTrue(vm.validate(4.8, null, null, null).isValid)
        assertTrue(vm.validate(4.8, 2.9, 1.2, 1.1).isValid)
    }

    @Test
    fun `cholesterol validate rejects out of range values`() {
        val vm = AddCholesterolViewModel(repo)
        assertFalse(vm.validate(0.1, null, null, null).isValid)
        assertFalse(vm.validate(25.0, null, null, null).isValid)
        assertFalse(vm.validate(4.8, -0.1, null, null).isValid)
        assertFalse(vm.validate(4.8, null, 25.0, null).isValid)
        assertFalse(vm.validate(4.8, null, null, 25.0).isValid)
        assertFalse(vm.validate(null, null, null, null).isValid)
    }

    // ---------- AddEditMedicationViewModel ----------

    @Test
    fun `medication validate accepts valid values`() {
        val vm = AddEditMedicationViewModel(repo, mock<android.content.Context>())
        val result = vm.validate("Aspirin", "100mg", 1, 30, 5, 30)
        assertTrue(result.isValid)
    }

    @Test
    fun `medication validate rejects blank name`() {
        val vm = AddEditMedicationViewModel(repo, mock<android.content.Context>())
        val result = vm.validate("", "100mg", 1, 30, 5, 30)
        assertFalse(result.isValid)
        assertEquals("Name is required", result.errorMessage)
    }

    @Test
    fun `medication validate rejects blank dosage`() {
        val vm = AddEditMedicationViewModel(repo, mock<android.content.Context>())
        val result = vm.validate("Aspirin", "", 1, 30, 5, 30)
        assertFalse(result.isValid)
        assertEquals("Dosage is required", result.errorMessage)
    }

    @Test
    fun `medication validate rejects times per day out of range`() {
        val vm = AddEditMedicationViewModel(repo, mock<android.content.Context>())
        val result = vm.validate("Aspirin", "100mg", 0, 30, 5, 30)
        assertFalse(result.isValid)
        assertEquals("Times per day must be between 1 and 24", result.errorMessage)
    }

    @Test
    fun `medication validate combines multiple errors returns first`() {
        val vm = AddEditMedicationViewModel(repo, mock<android.content.Context>())
        val result = vm.validate("", "", 0, 30, 5, 30)
        assertFalse(result.isValid)
        assertEquals("Name is required", result.errorMessage)
    }
}
