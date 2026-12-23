package com.clipfloat

import android.content.Context
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

@Immutable
data class SecuritySettings(
    val enabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val lockOnOpen: Boolean = true,
    val hasPassword: Boolean = false
)

sealed interface BiometricAuthEvent {
    data object Success : BiometricAuthEvent
    data object Cancelled : BiometricAuthEvent
    data class Error(val message: String) : BiometricAuthEvent
}

object SecurityManager {
    private const val PREFS_NAME = "clipfloat_security_prefs"
    private const val KEY_ENABLED = "protection_enabled"
    private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
    private const val KEY_LOCK_ON_OPEN = "lock_on_open"
    private const val KEY_PASSWORD_HASH = "password_hash_v1"
    private const val KEY_PASSWORD_SALT = "password_salt_v1"
    private const val PBKDF2_ITERATIONS = 12000
    private const val KEY_LENGTH_BITS = 256
    const val MIN_PASSWORD_LENGTH = 4

    private val _authEvents = MutableSharedFlow<BiometricAuthEvent>(extraBufferCapacity = 8)
    val authEvents: SharedFlow<BiometricAuthEvent> = _authEvents.asSharedFlow()

    internal fun emitAuthEvent(event: BiometricAuthEvent) {
        _authEvents.tryEmit(event)
    }

    fun isBiometricAvailable(context: Context): Boolean {
        return runCatching {
            val manager = BiometricManager.from(context)
            val result = manager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            result == BiometricManager.BIOMETRIC_SUCCESS
        }.getOrDefault(false)
    }

    fun loadSettings(context: Context): SecuritySettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hasPassword = !prefs.getString(KEY_PASSWORD_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_PASSWORD_SALT, null).isNullOrBlank()
        val enabled = prefs.getBoolean(KEY_ENABLED, false) && hasPassword
        val biometricEnabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false) && enabled
        val lockOnOpen = prefs.getBoolean(KEY_LOCK_ON_OPEN, true)
        return SecuritySettings(
            enabled = enabled,
            biometricEnabled = biometricEnabled,
            lockOnOpen = lockOnOpen,
            hasPassword = hasPassword
        )
    }

    fun enableWithPassword(
        context: Context,
        password: String,
        biometricEnabled: Boolean,
        lockOnOpen: Boolean
    ): SecuritySettings {
        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(hash, Base64.NO_WRAP)
        val canUseBiometric = biometricEnabled && isBiometricAvailable(context)

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, true)
            .putBoolean(KEY_BIOMETRIC_ENABLED, canUseBiometric)
            .putBoolean(KEY_LOCK_ON_OPEN, lockOnOpen)
            .putString(KEY_PASSWORD_SALT, saltB64)
            .putString(KEY_PASSWORD_HASH, hashB64)
            .apply()

        return loadSettings(context)
    }

    fun updateOptions(
        context: Context,
        biometricEnabled: Boolean,
        lockOnOpen: Boolean
    ): SecuritySettings {
        val current = loadSettings(context)
        if (!current.enabled) return current
        val canUseBiometric = biometricEnabled && isBiometricAvailable(context)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_BIOMETRIC_ENABLED, canUseBiometric)
            .putBoolean(KEY_LOCK_ON_OPEN, lockOnOpen)
            .apply()
        return loadSettings(context)
    }

    fun disableProtection(context: Context): SecuritySettings {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, false)
            .putBoolean(KEY_BIOMETRIC_ENABLED, false)
            .remove(KEY_PASSWORD_SALT)
            .remove(KEY_PASSWORD_HASH)
            .apply()
        return loadSettings(context)
    }

    fun verifyPassword(context: Context, candidate: String): Boolean {
        if (candidate.isEmpty()) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saltB64 = prefs.getString(KEY_PASSWORD_SALT, null) ?: return false
        val hashB64 = prefs.getString(KEY_PASSWORD_HASH, null) ?: return false
        return try {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val expected = Base64.decode(hashB64, Base64.NO_WRAP)
            verifyPasswordHash(candidate, salt, expected)
        } catch (_: Exception) {
            false
        }
    }

    internal fun generateSalt(): ByteArray {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes
    }

    internal fun hashPassword(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            skf.generateSecret(spec).encoded
        } catch (_: Exception) {
            val md = MessageDigest.getInstance("SHA-256")
            md.update(salt)
            md.digest(password.toByteArray(Charsets.UTF_8))
        } finally {
            spec.clearPassword()
        }
    }

    internal fun verifyPasswordHash(candidate: String, salt: ByteArray, expectedHash: ByteArray): Boolean {
        val computed = hashPassword(candidate, salt)
        return MessageDigest.isEqual(computed, expectedHash)
    }
}
