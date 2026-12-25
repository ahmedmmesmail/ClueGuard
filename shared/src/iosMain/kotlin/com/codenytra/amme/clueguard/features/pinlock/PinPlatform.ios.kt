package com.codenytra.amme.clueguard.features.pinlock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import clueguard.shared.generated.resources.Res
import clueguard.shared.generated.resources.biometric_reason
import clueguard.shared.generated.resources.biometric_use_pin
import com.codenytra.amme.clueguard.security.pbkdf2Sha256
import com.codenytra.amme.clueguard.security.secureRandomBytes
import kotlinx.cinterop.ExperimentalForeignApi
import org.jetbrains.compose.resources.stringResource
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

actual val isAppLockSupported: Boolean = true

actual fun randomSalt(size: Int): ByteArray = secureRandomBytes(size)

actual fun hashPin(pin: String, salt: ByteArray): ByteArray =
    pbkdf2Sha256(pin.toCharArray(), salt, iterations = 100_000, keyBytes = 32)

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberBiometricAuth(onSuccess: () -> Unit): BiometricAuth {
    val currentOnSuccess by rememberUpdatedState(onSuccess)
    val reason = stringResource(Res.string.biometric_reason)
    val usePin = stringResource(Res.string.biometric_use_pin)

    return remember(reason, usePin) {
        val available = LAContext().canEvaluatePolicy(
            LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            error = null
        )
        BiometricAuth(available) {
            if (available) {
                // A new context for every attempt, so an old success is never reused.
                val context = LAContext()
                context.localizedCancelTitle = usePin
                context.localizedFallbackTitle = "" // the app has its own PIN screen
                context.evaluatePolicy(
                    LAPolicyDeviceOwnerAuthenticationWithBiometrics,
                    localizedReason = reason
                ) { success, _ ->
                    if (success) {
                        dispatch_async(dispatch_get_main_queue()) { currentOnSuccess() }
                    }
                }
            }
        }
    }
}
