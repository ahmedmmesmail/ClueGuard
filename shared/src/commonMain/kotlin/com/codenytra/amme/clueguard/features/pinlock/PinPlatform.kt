package com.codenytra.amme.clueguard.features.pinlock

import androidx.compose.runtime.Composable

/** App lock is implemented on Android only for now. */
expect val isAppLockSupported: Boolean

expect fun randomSalt(size: Int): ByteArray

/** Slow, salted hash of the PIN (PBKDF2). */
expect fun hashPin(pin: String, salt: ByteArray): ByteArray

class BiometricAuth(
    val isAvailable: Boolean,
    val authenticate: () -> Unit
)

@Composable
expect fun rememberBiometricAuth(onSuccess: () -> Unit): BiometricAuth