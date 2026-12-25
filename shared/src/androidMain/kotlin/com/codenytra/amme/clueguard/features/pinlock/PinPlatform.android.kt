package com.codenytra.amme.clueguard.features.pinlock

import com.codenytra.amme.clueguard.security.secureRandomBytes
import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

actual val isAppLockSupported: Boolean = true

actual fun randomSalt(size: Int): ByteArray = secureRandomBytes(size)

actual fun hashPin(pin: String, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(pin.toCharArray(), salt, 100_000, 256)
    try {
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    } finally {
        spec.clearPassword()
    }
}

private tailrec fun Context.findActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
actual fun rememberBiometricAuth(onSuccess: () -> Unit): BiometricAuth {
    val context = LocalContext.current
    val currentOnSuccess by rememberUpdatedState(onSuccess)
    val title = stringResource(Res.string.app_name)
    val subtitle = stringResource(Res.string.biometric_reason)
    val usePin = stringResource(Res.string.biometric_use_pin)

    return remember(context, title, subtitle, usePin) {
        val activity = context.findActivity()
        val available = activity != null &&
                BiometricManager.from(context).canAuthenticate(BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS

        BiometricAuth(available) {
            if (activity != null && available) {
                val prompt = BiometricPrompt(
                    activity,
                    ContextCompat.getMainExecutor(activity),
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(
                            result: BiometricPrompt.AuthenticationResult
                        ) {
                            currentOnSuccess()
                        }
                    }
                )
                prompt.authenticate(
                    BiometricPrompt.PromptInfo.Builder()
                        .setTitle(title)
                        .setSubtitle(subtitle)
                        .setNegativeButtonText(usePin)
                        .setAllowedAuthenticators(BIOMETRIC_STRONG)
                        .build()
                )
            }
        }
    }
}