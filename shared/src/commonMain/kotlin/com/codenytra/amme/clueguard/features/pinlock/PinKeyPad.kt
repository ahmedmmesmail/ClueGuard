package com.codenytra.amme.clueguard.features.pinlock

import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val PIN_LENGTH = 4

/**
 * Title, dots and keypad. Calls [onComplete] when 4 digits are typed.
 * [footer] is for extra actions under the keypad.
 */
@Composable
fun PinPad(
    title: String,
    error: PinError?,
    enabled: Boolean,
    onComplete: (String) -> Unit,
    footer: @Composable () -> Unit = {}
) {
    var input by remember(title) { mutableStateOf("") }

    fun onDigit(digit: String) {
        if (!enabled || input.length >= PIN_LENGTH) return
        input += digit
        if (input.length == PIN_LENGTH) {
            val pin = input
            input = ""
            onComplete(pin)
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(PIN_LENGTH) { index ->
                    Box(
                        Modifier.size(16.dp).clip(CircleShape).background(
                            if (index < input.length) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            }

            Text(
                text = error?.text().orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            listOf("123", "456", "789", " 0<").forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { key ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            when (key) {
                                ' ' -> {}
                                '<' -> IconButton(
                                    onClick = { input = input.dropLast(1) },
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Backspace, stringResource(Res.string.delete))
                                }

                                else -> FilledTonalButton(
                                    onClick = { onDigit(key.toString()) },
                                    enabled = enabled,
                                    modifier = Modifier.size(72.dp),
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(key.toString(), fontSize = 24.sp)
                                }
                            }
                        }
                    }
                }
            }

            }
            }

            footer()
        }
    }
}