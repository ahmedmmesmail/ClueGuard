package com.codenytra.amme.clueguard.features.settings.components

import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.StringResource
import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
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
    var error by remember { mutableStateOf<StringResource?>(null) }
    var message by remember { mutableStateOf<StringResource?>(null) }
    var restoredCount by remember { mutableStateOf<Int?>(null) }

    val pickFile = rememberBackupPicker { data ->
        if (data == null) {
            message = Res.string.restore_file_error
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
                                restoredCount = result.data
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

    restoredCount?.let { count ->
        AlertDialog(
            onDismissRequest = { restoredCount = null },
            title = { Text(stringResource(Res.string.restore_title)) },
            text = { Text(pluralStringResource(Res.plurals.restored_passwords, count, count)) },
            confirmButton = {
                TextButton(onClick = { restoredCount = null }) { Text(stringResource(Res.string.ok)) }
            }
        )
    }

    message?.let { messageRes ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text(stringResource(Res.string.restore_title)) },
            text = { Text(stringResource(messageRes)) },
            confirmButton = {
                TextButton(onClick = { message = null }) { Text(stringResource(Res.string.ok)) }
            }
        )
    }
}

@Composable
private fun RestorePasswordDialog(
    busy: Boolean,
    error: StringResource?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(stringResource(Res.string.restore_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(Res.string.restore_warning),
                    color = MaterialTheme.colorScheme.error
                )
                PasswordField(password, stringResource(Res.string.backup_password), !busy) { password = it }
                if (error != null) Text(stringResource(error), color = MaterialTheme.colorScheme.error)
                if (busy) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Text(stringResource(Res.string.restore_working))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = password.isNotEmpty() && !busy,
                onClick = { onConfirm(password) }
            ) { Text(stringResource(Res.string.restore_confirm)) }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        }
    )
}

private fun restoreError(error: SecurityError): StringResource = when (error) {
    SecurityError.WRONG_PASSWORD_OR_CORRUPTED -> Res.string.restore_wrong_password
    SecurityError.INVALID_CIPHERTEXT -> Res.string.restore_invalid
    SecurityError.UNSUPPORTED_VERSION -> Res.string.restore_version
    SecurityError.EMPTY_BACKUP -> Res.string.restore_empty
    else -> Res.string.restore_failed
}