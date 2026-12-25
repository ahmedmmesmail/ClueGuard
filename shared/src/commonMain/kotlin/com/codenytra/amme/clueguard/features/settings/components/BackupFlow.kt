package com.codenytra.amme.clueguard.features.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.codenytra.amme.clueguard.backup.BackupManager
import com.codenytra.amme.clueguard.backup.createBackupCrypto
import com.codenytra.amme.clueguard.backup.rememberBackupSaver
import com.codenytra.amme.clueguard.data.repository.LocalPasswordRepository
import com.codenytra.amme.clueguard.security.SecurityError
import com.codenytra.amme.clueguard.security.SecurityResult
import kotlinx.coroutines.launch

private const val MIN_BACKUP_PASSWORD_LENGTH = 4

/**
 * Keep this composable in the screen all the time: the file saver must stay
 * alive after the password dialog is closed.
 */
@Composable
fun BackupFlow(
    showDialog: Boolean,
    onCloseDialog: () -> Unit
) {
    val repository = LocalPasswordRepository.current
    val manager = remember(repository) { BackupManager(repository, createBackupCrypto()) }
    val scope = rememberCoroutineScope()

    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    val saveFile = rememberBackupSaver { success ->
        message = if (success) {
            "Backup saved. Do not change the .cg extension."
        } else {
            "Could not save the backup file."
        }
    }

    if (showDialog) {
        BackupPasswordDialog(
            busy = busy,
            onDismiss = onCloseDialog,
            onConfirm = { password ->
                busy = true
                scope.launch {
                    val chars = password.toCharArray()
                    try {
                        when (val result = manager.createBackup(chars)) {
                            is SecurityResult.Success -> saveFile(result.data)
                            is SecurityResult.Error -> message = errorMessage(result.cause)
                        }
                    } finally {
                        chars.fill('\u0000')
                        busy = false
                        onCloseDialog()
                    }
                }
            }
        )
    }

    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("Backup") },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = { message = null }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun BackupPasswordDialog(
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    // remember (not rememberSaveable): the password must not be written to saved state.
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }

    val mismatch = confirmation.isNotEmpty() && password != confirmation
    val valid = password.length >= MIN_BACKUP_PASSWORD_LENGTH && password == confirmation

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Backup password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("If you forget this password, the backup can never be opened.")
                PasswordField(password, "Password", !busy) { password = it }
                PasswordField(confirmation, "Confirm password", !busy) { confirmation = it }
                if (mismatch) Text("Passwords do not match")
                if (busy) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Text("Encrypting your passwords, please wait...")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid && !busy,
                onClick = { onConfirm(password) }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
internal fun PasswordField(
    value: String,
    label: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }, enabled = enabled) {
                Icon(
                    imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password"
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
    )
}

private fun errorMessage(error: SecurityError): String = when (error) {
    SecurityError.EMPTY_BACKUP -> "There are no passwords to back up."
    SecurityError.KEY_NOT_FOUND,
    SecurityError.INVALID_KEY -> "The device key cannot open your saved passwords."
    else -> "Backup failed. Please try again."
}