package com.healthmonitor.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class AppLockPreferencesHashTest {

    @Test
    fun hashPin_isDeterministicForSameSalt() {
        val salt = ByteArray(16) { it.toByte() }
        val h1 = AppLockPreferences.hashPin("1234", salt)
        val h2 = AppLockPreferences.hashPin("1234", salt)
        assertEquals(h1, h2)
    }

    @Test
    fun hashPin_differsForDifferentPins() {
        val salt = ByteArray(16) { it.toByte() }
        val h1 = AppLockPreferences.hashPin("1234", salt)
        val h2 = AppLockPreferences.hashPin("5678", salt)
        assertFalse(h1 == h2)
    }

    @Test
    fun hashPin_differsForDifferentSalts() {
        val salt1 = ByteArray(16) { it.toByte() }
        val salt2 = ByteArray(16) { (it + 1).toByte() }
        val h1 = AppLockPreferences.hashPin("1234", salt1)
        val h2 = AppLockPreferences.hashPin("1234", salt2)
        assertFalse(h1 == h2)
    }

    @Test
    fun hashPin_returnsBase64() {
        val salt = ByteArray(16) { it.toByte() }
        val hash = AppLockPreferences.hashPin("1234", salt)
        // Should be valid base64
        val decoded = Base64.getDecoder().decode(hash)
        assertEquals(32, decoded.size) // 256 bits = 32 bytes
    }

    @Test
    fun hashPin_emptyPin_doesNotCrash() {
        val salt = ByteArray(16) { it.toByte() }
        val hash = AppLockPreferences.hashPin("", salt)
        assertTrue(hash.isNotBlank())
    }
}