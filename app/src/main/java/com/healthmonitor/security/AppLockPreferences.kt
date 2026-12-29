package com.healthmonitor.security

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object AppLockPreferences {
    private const val PREFS_NAME = "app_lock_prefs"
    private const val KEY_LOCK_ENABLED = "lock_enabled"
    private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
    private const val KEY_PIN_HASH = "pin_hash"
    private const val KEY_PIN_SALT = "pin_salt"
    private const val KEY_PIN_SCHEME = "pin_scheme"

    private const val SCHEME_PBKDF2 = "pbkdf2-sha256"
    private const val PBKDF2_ITERATIONS = 120_000

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isLockEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_LOCK_ENABLED, false) && hasPin(context)

    fun isBiometricEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_BIOMETRIC_ENABLED, false)

    fun setBiometricEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun hasPin(context: Context): Boolean =
        !prefs(context).getString(KEY_PIN_HASH, null).isNullOrBlank()

    fun setPin(context: Context, pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.getEncoder().encodeToString(salt)
        val hashB64 = hashPin(pin, salt)
        prefs(context).edit()
            .putString(KEY_PIN_SALT, saltB64)
            .putString(KEY_PIN_HASH, hashB64)
            .putString(KEY_PIN_SCHEME, SCHEME_PBKDF2)
            .putBoolean(KEY_LOCK_ENABLED, true)
            .apply()
    }

    fun clearPin(context: Context) {
        prefs(context).edit()
            .remove(KEY_PIN_SALT)
            .remove(KEY_PIN_HASH)
            .remove(KEY_PIN_SCHEME)
            .putBoolean(KEY_LOCK_ENABLED, false)
            .putBoolean(KEY_BIOMETRIC_ENABLED, false)
            .apply()
    }

    fun verifyPin(context: Context, pin: String): Boolean {
        val prefs = prefs(context)
        val saltB64 = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val expectedHash = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val salt = try {
            Base64.getDecoder().decode(saltB64)
        } catch (e: IllegalArgumentException) {
            return false
        }

        val scheme = prefs.getString(KEY_PIN_SCHEME, null)
        val computedHash = if (scheme == null) {
            // Legacy format from older app versions: single salted SHA-256.
            legacySha256Hash(pin, salt)
        } else {
            hashPin(pin, salt)
        }

        val matches = MessageDigest.isEqual(
            computedHash.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
        if (matches && scheme == null) {
            // Transparently upgrade legacy PIN hashes to PBKDF2 after a successful login.
            setPin(context, pin)
        }
        return matches
    }

    /**
     * PBKDF2WithHmacSHA256 with a random per-PIN salt (120k iterations, 256-bit output).
     * Much more expensive to brute-force offline than a single SHA-256 round for a 4-digit PIN.
     */
    internal fun hashPin(pin: String, salt: ByteArray): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        try {
            val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
            return Base64.getEncoder().encodeToString(key)
        } finally {
            spec.clearPassword()
        }
    }

    private fun legacySha256Hash(pin: String, salt: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val digest = md.digest(pin.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(digest)
    }
}
