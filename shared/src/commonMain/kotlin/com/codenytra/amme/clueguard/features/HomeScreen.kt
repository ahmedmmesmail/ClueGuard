package com.codenytra.amme.clueguard.features

import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.StringResource
import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import clueguard.shared.generated.resources.Res
import clueguard.shared.generated.resources.icon
import com.codenytra.amme.clueguard.BrandGradient
import com.codenytra.amme.clueguard.data.repository.LocalPasswordRepository
import com.codenytra.amme.clueguard.data.repository.PasswordSummary
import com.codenytra.amme.clueguard.security.SecurityResult
import com.codenytra.amme.clueguard.ui.components.AddPasswordSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(
    onSettingsClick: () -> Unit,
    onIconClick: () -> Unit,
    onPasswordClick: (Int) -> Unit
) {

    val repository = LocalPasswordRepository.current

    val passwords by repository.observeAll()
        .collectAsState(initial = emptyList())

    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<StringResource?>(null) }

    var isSaving by remember {
        mutableStateOf(false)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(BrandGradient)
                                .clickable(onClick = onIconClick)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.icon),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        Column {
                            Text(
                                text = stringResource(Res.string.app_name),
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text(
                                text = stringResource(Res.string.home_subtitle),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(Res.string.settings_title)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(Res.string.home_add_password)
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            Text(
                text = stringResource(Res.string.home_your_passwords),
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = pluralStringResource(Res.plurals.saved_accounts, passwords.size, passwords.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))

            if (passwords.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = passwords, key = { it.id }) { item ->
                        PasswordCard(
                            item = item,
                            onReveal = { repository.reveal(item.id) },
                            onCardClick = { onPasswordClick(item.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddPasswordSheet(
            error = saveError?.let { stringResource(it) },
            onDismiss = {
                showAddDialog = false
                saveError = null
            },
            isSaving = isSaving,
            onSave = { username, platform, password ->
                scope.launch {
                    when (repository.add(platform, username.trim(), password)) {
                        is SecurityResult.Success -> {
                            saveError = null
                            showAddDialog = false
                        }

                        is SecurityResult.Error -> {
                            saveError = Res.string.home_save_failed
                        }
                    }
                }
            }
        )
    }
}


@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 72.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Key,
                contentDescription = null,
                modifier = Modifier.size(52.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = stringResource(Res.string.home_empty_title),
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = stringResource(Res.string.home_empty_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PasswordCard(
    item: PasswordSummary,
    onReveal: suspend () -> SecurityResult<String>,
    onCardClick: () -> Unit = {}
) {
    // The decrypted password lives here only while it is visible.
    var revealedPassword by remember { mutableStateOf<String?>(null) }
    var revealError by remember { mutableStateOf(false) }
    val isPasswordVisible = revealedPassword != null
    val scope = rememberCoroutineScope()

    // Auto-hide (and drop the plaintext) after 15 seconds.
    LaunchedEffect(revealedPassword) {
        if (revealedPassword != null) {
            delay(6_000.milliseconds)
            revealedPassword = null
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth()
            .clickable(onClick = onCardClick)
            .clip(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(BrandGradient)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.platform,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = when {
                        revealError -> stringResource(Res.string.decrypt_failed)
                        revealedPassword != null -> revealedPassword!!
                        else -> "••••••••••••"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = {
                    if (isPasswordVisible) {
                        revealedPassword = null
                    } else {
                        scope.launch {
                            when (val result = onReveal()) {
                                is SecurityResult.Success -> {
                                    revealError = false
                                    revealedPassword = result.data
                                }

                                is SecurityResult.Error -> revealError = true
                            }
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = if (isPasswordVisible) {
                        Icons.Rounded.VisibilityOff
                    } else {
                        Icons.Rounded.Visibility
                    },
                    contentDescription = if (isPasswordVisible) {
                        stringResource(Res.string.hide_password)
                    } else {
                        stringResource(Res.string.show_password)
                    },
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}