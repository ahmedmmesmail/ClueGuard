package com.codenytra.amme.clueguard.ui.components

import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.codenytra.amme.clueguard.features.password.PasswordAnalyzer
import com.codenytra.amme.clueguard.features.password.PasswordStrengthIndicator
import com.codenytra.amme.clueguard.utils.passwordGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPasswordSheet(
    error: String?,
    onDismiss: () -> Unit,
    isSaving: Boolean,
    onSave: (username: String, platform: String, password: String) -> Unit
) {

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    var username by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    val analysis = remember(password) {
        PasswordAnalyzer.analyze(password)
    }


    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),

            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = stringResource(Res.string.add_account),
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = platform,
                onValueChange = { platform = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(Res.string.account_or_platform)) },
                placeholder = { Text(stringResource(Res.string.platform_hint)) },
                singleLine = true
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(Res.string.username)) },
                placeholder = { Text(stringResource(Res.string.username_hint)) },
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
//                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(Res.string.password)) },
                    singleLine = true,
                    visualTransformation = if (isPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { isPasswordVisible = !isPasswordVisible }
                        ) {
                            Icon(
                                imageVector = if (isPasswordVisible) {
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
                                },
                                contentDescription = if (isPasswordVisible) stringResource(Res.string.hide_password) else stringResource(Res.string.show_password)
                            )
                        }
                    }
                )
                IconButton(
                    onClick = {
                        password = passwordGenerator()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Autorenew,
                        contentDescription = stringResource(Res.string.generate_password)
                    )
                }
            }

                if (password.isNotEmpty()) {

                    PasswordStrengthIndicator(
                        analysis = analysis
                    )
                }

                if (error != null) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = {
                        password.takeIf { it.isNotEmpty() }?.let {
                            onSave(
                                platform.trim(),
                                username.trim(),
                                it
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = platform.isNotBlank() && !isSaving
                ) {
                    Text(
                        text = if (isSaving) stringResource(Res.string.saving) else stringResource(Res.string.save)
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(Res.string.cancel))
                }
            }
        }
    }