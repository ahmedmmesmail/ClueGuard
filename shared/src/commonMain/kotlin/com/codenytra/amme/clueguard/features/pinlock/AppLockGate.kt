@file:OptIn(ExperimentalTime::class)

package com.codenytra.amme.clueguard.features.pinlock

import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.launch

/** Short trips away (file picker, share sheet) do not lock the app. */
private const val LOCK_AFTER_MS = 30_000L

/** Lives as long as the process: survives rotation, resets on a cold start. */
private object LockState {
    var locked by mutableStateOf(PinManager.hasPin)
    var openedOnce by mutableStateOf(!PinManager.hasPin)
    var stoppedAt: Long? = null

    fun unlock() {
        locked = false
        openedOnce = true
    }
}

@Composable
fun AppLockGate(content: @Composable () -> Unit) {
    if (!isAppLockSupported) {
        content()
        return
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        LockState.stoppedAt = Clock.System.now().toEpochMilliseconds()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        val away = LockState.stoppedAt?.let { Clock.System.now().toEpochMilliseconds() - it }
        if (away != null && away >= LOCK_AFTER_MS && PinManager.hasPin) LockState.locked = true
        LockState.stoppedAt = null
    }

    // Nothing is composed before the first unlock.
    if (LockState.openedOnce) content()

    if (LockState.locked) {
        // A dialog covers other dialogs too, and keeps the screen below alive.
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            PinLockScreen(onUnlocked = LockState::unlock)
        }
    }
}

@Composable
private fun PinLockScreen(onUnlocked: () -> Unit) {
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<PinError?>(null) }
    var busy by remember { mutableStateOf(false) }

    val biometric = rememberBiometricAuth(onSuccess = onUnlocked)
    val canUseBiometric = PinManager.biometricEnabled && biometric.isAvailable

    LaunchedEffect(Unit) {
        if (canUseBiometric) biometric.authenticate()
    }

    PinPad(
        title = stringResource(Res.string.pin_enter),
        error = error,
        enabled = !busy,
        onComplete = { pin ->
            busy = true
            scope.launch {
                if (PinManager.verifyPin(pin)) {
                    onUnlocked()
                } else {
                    val seconds = PinManager.secondsBlocked()
                    error = if (seconds > 0) PinError(Res.string.pin_wait, seconds.toInt())
                    else PinError(Res.string.pin_incorrect)
                }
                busy = false
            }
        }
    ) {
        if (canUseBiometric) {
            TextButton(onClick = biometric.authenticate) {
                Icon(Icons.Rounded.Fingerprint, contentDescription = null)
                Text(stringResource(Res.string.pin_use_biometric))
            }
        }
    }
}