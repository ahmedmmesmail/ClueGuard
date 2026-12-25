package com.codenytra.amme.clueguard.features.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.codenytra.amme.clueguard.backup.BackupManager
import com.codenytra.amme.clueguard.backup.createBackupCrypto
import com.codenytra.amme.clueguard.backup.rememberBackupPicker
import com.codenytra.amme.clueguard.data.repository.LocalPasswordRepository
import com.codenytra.amme.clueguard.security.SecurityError
import com.codenytra.amme.clueguard.security.SecurityResult
import kotlinx.coroutines.launch

/** Flow: pick a file -> enter its password (with warning) -> restore -> result. */
@Composable
fun RestoreFlow(
    requested: Boolean,
    onRequestHandled: () -> Unit
) {
    val repository = LocalPasswordRepository.current
    val manager = remember(repository) { BackupManager(repository, createBackupCrypto()) }
    val scope = rememberCoroutineScope()

    var fileData by remember { mutableStateOf<ByteArray?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    val pickFile = rememberBackupPicker { data ->
        if (data == null) {
            message = "Could not read this file."
        } else {
            error = null
            fileData = data
        }
    }

    LaunchedEffect(requested) {
        if (requested) {
            onRequestHandled()
            pickFile()
        }
    }

    fileData?.let { data ->
        RestorePasswordDialog(
            busy = busy,
            error = error,
            onDismiss = { fileData = null },
            onConfirm = { password ->
                busy = true
                error = null
                scope.launch {
                    val chars = password.toCharArray()
                    try {
                        when (val result = manager.restoreBackup(chars, data)) {
                            is SecurityResult.Success -> {
                                fileData = null
                                message = "Restored ${result.data} passwords."
                            }
                            // Keep the dialog open so the user can try again.
                            is SecurityResult.Error -> error = restoreError(result.cause)
                        }
                    } finally {
                        chars.fill('\u0000')
                        busy = false
                    }
                }
            }
        )
    }

    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("Restore") },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = { message = null }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun RestorePasswordDialog(
    busy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Restore backup") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "All passwords currently saved in the app will be deleted " +
                            "and replaced with the backup.",
                    color = MaterialTheme.colorScheme.error
                )
                PasswordField(password, "Backup password", !busy) { password = it }
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
                if (busy) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Text("Restoring your passwords, please wait...")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = password.isNotEmpty() && !busy,
                onClick = { onConfirm(password) }
            ) { Text("Replace and restore") }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun restoreError(error: SecurityError): String = when (error) {
    SecurityError.WRONG_PASSWORD_OR_CORRUPTED -> "Wrong password, or the file is damaged."
    SecurityError.INVALID_CIPHERTEXT -> "This is not a valid ClueGuard backup."
    SecurityError.UNSUPPORTED_VERSION -> "This backup was made by a different app version."
    SecurityError.EMPTY_BACKUP -> "This backup has no passwords."
    else -> "Restore failed. Your current passwords were not changed."
}