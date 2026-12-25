package com.codenytra.amme.clueguard.features.password

import org.jetbrains.compose.resources.StringResource
import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.codenytra.amme.clueguard.data.repository.LocalPasswordRepository
import com.codenytra.amme.clueguard.data.repository.PasswordSummary
import com.codenytra.amme.clueguard.security.SecureClipboard
import com.codenytra.amme.clueguard.security.SecurityError
import com.codenytra.amme.clueguard.security.SecurityResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val ClueGuardRed = Color(0xFFFF2D42)

@Composable
fun PasswordScreen(
    id: Int,
    onBack: () -> Unit,
    clipboard: SecureClipboard
) {

    val repository = LocalPasswordRepository.current
    val scope = rememberCoroutineScope()
    val usernameLabel = stringResource(Res.string.username)
    val passwordLabel = stringResource(Res.string.password)

    var isLoading by remember { mutableStateOf(true) }

    var summary by remember {
        mutableStateOf<PasswordSummary?>(null)
    }

    var revealedPassword by remember {
        mutableStateOf<String?>(null)
    }

    var revealError by remember {
        mutableStateOf<StringResource?>(null)
    }

    var isRevealing by remember {
        mutableStateOf(false)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var saveError by remember {
        mutableStateOf<StringResource?>(null)
    }

    var showEditSheet by remember {
        mutableStateOf(false)
    }

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    var clipboardMessage by remember {
        mutableStateOf<StringResource?>(null)
    }

    // Load summary
    LaunchedEffect(id) {
        summary = repository.getSummary(id)
        isLoading = false
    }

    // Hide decrypted password after 15 seconds
    LaunchedEffect(revealedPassword) {
        if (revealedPassword != null) {
            delay(15_000L.milliseconds)
            revealedPassword = null
        }
    }

    // Remove clipboard feedback after a short time
    LaunchedEffect(clipboardMessage) {
        if (clipboardMessage != null) {
            delay(2_000L.milliseconds)
            clipboardMessage = null
        }
    }

    // Reveal password only when explicitly requested
    fun revealPassword() {
        if (isRevealing) return

        scope.launch {
            isRevealing = true

            when (val result = repository.reveal(id)) {

                is SecurityResult.Success -> {
                    revealError = null
                    revealedPassword = result.data
                }

                is SecurityResult.Error -> {
                    revealedPassword = null

                    revealError = when (result.cause) {
                        SecurityError.KEY_NOT_FOUND,
                        SecurityError.INVALID_KEY ->
                            Res.string.key_missing

                        else ->
                            Res.string.decrypt_failed
                    }
                }
            }

            isRevealing = false
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        containerColor = MaterialTheme.colorScheme.surface,

        topBar = {

            TopAppBar(

                title = {
                    Text(
                        text = summary?.platform ?: passwordLabel,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1
                    )
                },

                navigationIcon = {

                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(Res.string.back)
                        )
                    }
                },

                actions = {

                    if (summary != null) {

                        IconButton(
                            onClick = {
                                saveError = null
                                showEditSheet = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(Res.string.edit_account)
                            )
                        }

                        IconButton(
                            onClick = {
                                showDeleteDialog = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(Res.string.delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

    ) { innerPadding ->

        when {

            isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),

                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            summary == null -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),

                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = stringResource(Res.string.password_gone),
                            style = MaterialTheme.typography.titleMedium
                        )

                        TextButton(onClick = onBack) {
                            Text(stringResource(Res.string.go_back))
                        }
                    }
                }
            }

            else -> {

                val currentSummary = summary!!

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState()),

                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {

                    Spacer(Modifier.height(4.dp))

                    // Platform
                    DetailSection(
                        title = stringResource(Res.string.platform),
                        value = currentSummary.platform
                    )

                    HorizontalDivider()

                    // Username
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = usernameLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = currentSummary.username.ifBlank {
                                    stringResource(Res.string.not_provided)
                                },
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge
                            )

                            if (currentSummary.username.isNotBlank()) {

                                IconButton(
                                    onClick = {
                                        clipboard.copyText(
                                            usernameLabel,
                                            currentSummary.username,
                                            sensitive = false
                                        )

                                        clipboardMessage = Res.string.username_copied
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = stringResource(Res.string.copy_username)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    // Password
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = passwordLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = revealError?.let { stringResource(it) }
                                    ?: revealedPassword
                                    ?: "••••••••••••",

                                modifier = Modifier.weight(1f),

                                style = MaterialTheme.typography.bodyLarge,

                                color = if (revealError != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )

                            IconButton(
                                onClick = {

                                    if (revealedPassword != null) {
                                        revealedPassword = null
                                        revealError = null
                                    } else {
                                        revealPassword()
                                    }
                                },

                                enabled = !isRevealing
                            ) {

                                Icon(
                                    imageVector = if (revealedPassword != null) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },

                                    contentDescription = if (
                                        revealedPassword != null
                                    ) {
                                        stringResource(Res.string.hide_password)
                                    } else {
                                        stringResource(Res.string.show_password)
                                    }
                                )
                            }

                            IconButton(
                                onClick = {

                                    // Copy requires an explicit user action.
                                    scope.launch {

                                        when (
                                            val result = repository.reveal(id)
                                        ) {

                                            is SecurityResult.Success -> {

                                                clipboard.copyText(
                                                    passwordLabel,
                                                    result.data,
                                                    sensitive = true
                                                )

                                                clipboardMessage =
                                                    Res.string.password_copied
                                            }

                                            is SecurityResult.Error -> {

                                                clipboardMessage =
                                                    when (result.cause) {
                                                        SecurityError.KEY_NOT_FOUND,
                                                        SecurityError.INVALID_KEY ->
                                                            Res.string.encryption_key_missing

                                                        else ->
                                                            Res.string.copy_failed
                                                    }
                                            }
                                        }
                                    }
                                }
                            ) {

                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(Res.string.copy_password)
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    // Strength analysis
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = stringResource(Res.string.security),
                            style = MaterialTheme.typography.titleMedium
                        )

                        if (revealedPassword != null) {

                            val analysis = remember(revealedPassword) {
                                PasswordAnalyzer.analyze(
                                    revealedPassword.orEmpty()
                                )
                            }

                            PasswordStrengthIndicator(
                                analysis = analysis
                            )

                        } else {

                            Text(
                                text = stringResource(Res.string.analyze_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (clipboardMessage != null) {

                        Text(
                            text = clipboardMessage?.let { stringResource(it) }.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    // Edit Bottom Sheet
    if (showEditSheet && summary != null) {

        PasswordEditSheet(
            initialPlatform = summary!!.platform,
            initialUsername = summary!!.username,
            isSaving = isSaving,
            error = saveError?.let { stringResource(it) },

            onDismiss = {
                if (!isSaving) {
                    showEditSheet = false
                }
            },

            onSave = { platform, username, newPassword ->

                scope.launch {

                    isSaving = true
                    saveError = null

                    when (
                        val result = repository.update(
                            id = id,
                            platform = platform,
                            username = username,
                            newPassword = newPassword
                        )
                    ) {

                        is SecurityResult.Success -> {

                            summary = repository.getSummary(id)

                            revealedPassword = null
                            revealError = null

                            showEditSheet = false
                        }

                        is SecurityResult.Error -> {

                            saveError =
                                Res.string.save_changes_failed
                        }
                    }

                    isSaving = false
                }
            }
        )
    }

    // Delete confirmation
    if (showDeleteDialog) {

        AlertDialog(

            onDismissRequest = {
                showDeleteDialog = false
            },

            title = {
                Text(stringResource(Res.string.delete_title))
            },

            text = {
                Text(
                    stringResource(Res.string.delete_message, summary?.platform.orEmpty())
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showDeleteDialog = false

                        scope.launch {

                            when (repository.delete(id)) {

                                is SecurityResult.Success -> onBack()

                                is SecurityResult.Error -> {
                                    clipboardMessage = Res.string.delete_failed
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        stringResource(Res.string.delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text(stringResource(Res.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun DetailSection(
    title: String,
    value: String
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}