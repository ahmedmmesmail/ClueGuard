@file:OptIn(ExperimentalStdlibApi::class, ExperimentalTime::class)

package com.codenytra.amme.clueguard.features.pinlock

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.russhwolf.settings.Settings
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Stores only a salted hash of the PIN, never the PIN itself. */
object PinManager {

    private const val KEY_HASH = "pin.hash"
    private const val KEY_SALT = "pin.salt"
    private const val KEY_BIOMETRIC = "pin.biometric"
    private const val KEY_FAILURES = "pin.failures"
    private const val KEY_BLOCKED_UNTIL = "pin.blocked_until"
    private const val FREE_ATTEMPTS = 5

    private val settings = Settings()

    var hasPin by mutableStateOf(settings.hasKey(KEY_HASH))
        private set

    var biometricEnabled by mutableStateOf(settings.getBoolean(KEY_BIOMETRIC, false))
        private set

    private fun now() = Clock.System.now().toEpochMilliseconds()

    fun secondsBlocked(): Long =
        ((settings.getLong(KEY_BLOCKED_UNTIL, 0L) - now() + 999) / 1000).coerceAtLeast(0)

    suspend fun setPin(pin: String) {
        val salt = randomSalt(16)
        val hash = withContext(Dispatchers.Default) { hashPin(pin, salt) }
        settings.putString(KEY_SALT, salt.toHexString())
        settings.putString(KEY_HASH, hash.toHexString())
        resetFailures()
        hasPin = true
    }

    /** Returns false for a wrong PIN, and while attempts are blocked. */
    suspend fun verifyPin(pin: String): Boolean {
        if (secondsBlocked() > 0) return false
        val salt = settings.getStringOrNull(KEY_SALT)?.hexToByteArray() ?: return false
        val saved = settings.getStringOrNull(KEY_HASH) ?: return false
        val hash = withContext(Dispatchers.Default) { hashPin(pin, salt) }

        if (hash.toHexString() == saved) {
            resetFailures()
            return true
        }
        val failures = settings.getInt(KEY_FAILURES, 0) + 1
        settings.putInt(KEY_FAILURES, failures)
        if (failures >= FREE_ATTEMPTS) {
            // 30s, 60s, 120s ... capped at about 16 minutes
            val wait = 30_000L shl (failures - FREE_ATTEMPTS).coerceAtMost(5)
            settings.putLong(KEY_BLOCKED_UNTIL, now() + wait)
        }
        return false
    }

    fun updateBiometric(enabled: Boolean) {
        settings.putBoolean(KEY_BIOMETRIC, enabled)
        biometricEnabled = enabled
    }

    fun clearPin() {
        settings.remove(KEY_HASH)
        settings.remove(KEY_SALT)
        updateBiometric(false)
        resetFailures()
        hasPin = false
    }

    private fun resetFailures() {
        settings.remove(KEY_FAILURES)
        settings.remove(KEY_BLOCKED_UNTIL)
    }
}