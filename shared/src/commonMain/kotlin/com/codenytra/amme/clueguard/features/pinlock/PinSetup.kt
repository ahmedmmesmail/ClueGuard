package com.codenytra.amme.clueguard.features.pinlock

import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

private enum class Step { VERIFY, ENTER, CONFIRM }

/** Set, change or remove the PIN. Changing or removing requires the old PIN. */
@Composable
fun PinSetupDialog(onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    val hadPin = remember { PinManager.hasPin }

    var step by remember { mutableStateOf(if (hadPin) Step.VERIFY else Step.ENTER) }
    var firstPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<PinError?>(null) }
    var busy by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!busy) onClose() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        PinPad(
            title = when (step) {
                Step.VERIFY -> stringResource(Res.string.pin_current)
                Step.ENTER -> stringResource(Res.string.pin_new)
                Step.CONFIRM -> stringResource(Res.string.pin_confirm)
            },
            error = error,
            enabled = !busy,
            onComplete = { pin ->
                error = null
                busy = true
                scope.launch {
                    when (step) {
                        Step.VERIFY ->
                            if (PinManager.verifyPin(pin)) {
                                step = Step.ENTER
                            } else {
                                val seconds = PinManager.secondsBlocked()
                                error = if (seconds > 0) PinError(Res.string.pin_wait, seconds.toInt())
                    else PinError(Res.string.pin_incorrect)
                            }

                        Step.ENTER -> {
                            firstPin = pin
                            step = Step.CONFIRM
                        }

                        Step.CONFIRM ->
                            if (pin == firstPin) {
                                PinManager.setPin(pin)
                                onClose()
                            } else {
                                error = PinError(Res.string.pin_mismatch)
                                step = Step.ENTER
                            }
                    }
                    busy = false
                }
            }
        ) {
            if (hadPin && step == Step.ENTER) {
                TextButton(onClick = {
                    PinManager.clearPin()
                    onClose()
                }) { Text(stringResource(Res.string.pin_turn_off)) }
            }
            TextButton(enabled = !busy, onClick = onClose) { Text(stringResource(Res.string.cancel)) }
        }
    }
}