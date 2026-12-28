package com.healthmonitor.ui.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorTest {

    @Test
    fun `notBlank accepts non-empty string`() {
        assertTrue(Validator.notBlank("hello", "Field").isValid)
    }

    @Test
    fun `notBlank rejects empty and blank`() {
        assertFalse(Validator.notBlank("", "Field").isValid)
        assertFalse(Validator.notBlank("   ", "Field").isValid)
    }

    @Test
    fun `notBlank error message contains field name`() {
        val result = Validator.notBlank("", "Name")
        assertFalse(result.isValid)
        assertTrue(result.errorMessage.contains("Name"))
    }

    @Test
    fun `intRange accepts values within bounds`() {
        assertTrue(Validator.intRange(10, 1, 100, "Value").isValid)
        assertTrue(Validator.intRange(1, 1, 100, "Value").isValid)
        assertTrue(Validator.intRange(100, 1, 100, "Value").isValid)
    }

    @Test
    fun `intRange rejects values outside bounds`() {
        assertFalse(Validator.intRange(0, 1, 100, "Value").isValid)
        assertFalse(Validator.intRange(101, 1, 100, "Value").isValid)
        assertFalse(Validator.intRange(-5, 1, 100, "Value").isValid)
    }

    @Test
    fun `doubleRange accepts values within bounds`() {
        assertTrue(Validator.doubleRange(5.5, 0.0, 10.0, "Value").isValid)
        assertTrue(Validator.doubleRange(0.0, 0.0, 10.0, "Value").isValid)
        assertTrue(Validator.doubleRange(10.0, 0.0, 10.0, "Value").isValid)
    }

    @Test
    fun `doubleRange rejects values outside bounds`() {
        assertFalse(Validator.doubleRange(-0.1, 0.0, 10.0, "Value").isValid)
        assertFalse(Validator.doubleRange(10.1, 0.0, 10.0, "Value").isValid)
    }

    @Test
    fun `combine returns first error`() {
        val result = Validator.combine(
            ValidationResult.Success,
            ValidationResult.Error("First error"),
            ValidationResult.Error("Second error")
        )
        assertFalse(result.isValid)
        assertEquals("First error", result.errorMessage)
    }

    @Test
    fun `combine returns success when all valid`() {
        val result = Validator.combine(
            ValidationResult.Success,
            ValidationResult.Success
        )
        assertTrue(result.isValid)
    }

    private fun assertEquals(expected: String, actual: String) {
        org.junit.Assert.assertEquals(expected, actual)
    }
}