package com.codenytra.amme.clueguard.features.pinlock

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** An error kept as a resource, so it is always shown in the current language. */
data class PinError(val message: StringResource, val seconds: Int? = null)

@Composable
fun PinError.text(): String =
    if (seconds == null) stringResource(message) else stringResource(message, seconds)
