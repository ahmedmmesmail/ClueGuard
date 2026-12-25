package com.codenytra.amme.clueguard.features.settings.components

import org.jetbrains.compose.resources.StringResource
import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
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
    var message by remember { mutableStateOf<StringResource?>(null) }

    val saveFile = rememberBackupSaver { success ->
        message = if (success) Res.string.backup_saved else Res.string.backup_save_failed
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

    message?.let { messageRes ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text(stringResource(Res.string.backup_title)) },
            text = { Text(stringResource(messageRes)) },
            confirmButton = {
                TextButton(onClick = { message = null }) { Text(stringResource(Res.string.ok)) }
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
        title = { Text(stringResource(Res.string.backup_password_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(Res.string.backup_warning))
                PasswordField(password, stringResource(Res.string.password), !busy) { password = it }
                PasswordField(confirmation, stringResource(Res.string.confirm_password), !busy) { confirmation = it }
                if (mismatch) Text(stringResource(Res.string.passwords_mismatch))
                if (busy) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Text(stringResource(Res.string.backup_encrypting))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid && !busy,
                onClick = { onConfirm(password) }
            ) { Text(stringResource(Res.string.save)) }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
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
                    contentDescription = if (visible) stringResource(Res.string.hide_password) else stringResource(Res.string.show_password)
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
    )
}

private fun errorMessage(error: SecurityError): StringResource = when (error) {
    SecurityError.EMPTY_BACKUP -> Res.string.backup_empty
    SecurityError.KEY_NOT_FOUND,
    SecurityError.INVALID_KEY -> Res.string.backup_key_error
    else -> Res.string.backup_failed
}