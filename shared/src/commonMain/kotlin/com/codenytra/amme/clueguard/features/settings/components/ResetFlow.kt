package com.codenytra.amme.clueguard.features.settings.components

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
    var message by remember { mutableStateOf<String?>(null) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { if (!busy) onCloseDialog() },
            title = { Text("Delete everything?") },
            text = {
                Text(
                    "All saved passwords will be permanently deleted. " +
                            "This cannot be undone. Make a backup first if you need them."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            message = when (repository.resetVault()) {
                                is SecurityResult.Success -> "All passwords were deleted."
                                is SecurityResult.Error -> "Reset failed. Please try again."
                            }
                            busy = false
                            onCloseDialog()
                        }
                    }
                ) { Text("Delete all", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(enabled = !busy, onClick = onCloseDialog) { Text("Cancel") }
            }
        )
    }

    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("Reset") },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = { message = null }) { Text("OK") }
            }
        )
    }
}