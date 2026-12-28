package com.healthmonitor.ui.utils

object Validator {

    /** Validates that a string is not blank. */
    fun notBlank(value: String, fieldName: String): ValidationResult {
        return if (value.isBlank()) {
            ValidationResult.Error("$fieldName is required")
        } else {
            ValidationResult.Success
        }
    }

    /** Validates that an integer is within [min, max]. */
    fun intRange(value: Int, min: Int, max: Int, fieldName: String): ValidationResult {
        return if (value < min || value > max) {
            ValidationResult.Error("$fieldName must be between $min and $max")
        } else {
            ValidationResult.Success
        }
    }

    /** Validates that a double is within [min, max]. */
    fun doubleRange(value: Double, min: Double, max: Double, fieldName: String): ValidationResult {
        return if (value < min || value > max) {
            ValidationResult.Error("$fieldName must be between $min and $max")
        } else {
            ValidationResult.Success
        }
    }

    /** Validates that a value is positive (> 0). */
    fun positive(value: Int, fieldName: String): ValidationResult {
        return intRange(value, 1, Int.MAX_VALUE, fieldName)
    }

    /** Combines multiple results, returning the first error or Success. */
    fun combine(vararg results: ValidationResult): ValidationResult {
        return results.firstOrNull { !it.isValid } ?: ValidationResult.Success
    }
}