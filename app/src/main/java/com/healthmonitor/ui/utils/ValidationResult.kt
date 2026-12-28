package com.healthmonitor.ui.utils

/**
 * Result of a validation operation.
 *
 * @param isValid whether the value passed validation
 * @param errorMessage human-readable error message (empty when [isValid] is true)
 */
data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String = ""
) {
    companion object {
        val Success = ValidationResult(isValid = true)
        fun Error(message: String) = ValidationResult(isValid = false, errorMessage = message)
    }
}