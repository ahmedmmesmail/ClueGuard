package com.codenytra.amme.clueguard.features.settings.components

import org.jetbrains.compose.resources.StringResource
import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.codenytra.amme.clueguard.data.repository.LocalPasswordRepository
import com.codenytra.amme.clueguard.security.SecurityResult
import kotlinx.coroutines.launch

/** Confirmation before permanently deleting every saved password. */
@Composable
fun ResetFlow(
    showDialog: Boolean,
    onCloseDialog: () -> Unit
) {
    val repository = LocalPasswordRepository.current
    val scope = rememberCoroutineScope()

    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<StringResource?>(null) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { if (!busy) onCloseDialog() },
            title = { Text(stringResource(Res.string.reset_confirm_title)) },
            text = {
                Text(
                    stringResource(Res.string.reset_message)
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            message = when (repository.resetVault()) {
                                is SecurityResult.Success -> Res.string.reset_done
                                is SecurityResult.Error -> Res.string.reset_failed
                            }
                            busy = false
                            onCloseDialog()
                        }
                    }
                ) { Text(stringResource(Res.string.reset_delete_all), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(enabled = !busy, onClick = onCloseDialog) { Text(stringResource(Res.string.cancel)) }
            }
        )
    }

    message?.let { messageRes ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text(stringResource(Res.string.reset_title)) },
            text = { Text(stringResource(messageRes)) },
            confirmButton = {
                TextButton(onClick = { message = null }) { Text(stringResource(Res.string.ok)) }
            }
        )
    }
}