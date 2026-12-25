package com.codenytra.amme.clueguard.features.settings

import androidx.compose.ui.platform.LocalUriHandler
import com.codenytra.amme.clueguard.features.locale.rememberLanguageSelector
import com.codenytra.amme.clueguard.features.locale.LocaleHelper
import clueguard.shared.generated.resources.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import clueguard.shared.generated.resources.Res
import clueguard.shared.generated.resources.share_app_message
import clueguard.shared.generated.resources.share_app_title
import com.codenytra.amme.clueguard.features.pinlock.PinManager
import com.codenytra.amme.clueguard.features.pinlock.PinSetupDialog
import com.codenytra.amme.clueguard.features.pinlock.isAppLockSupported
import com.codenytra.amme.clueguard.features.pinlock.rememberBiometricAuth
import com.codenytra.amme.clueguard.features.settings.components.BackupFlow
import com.codenytra.amme.clueguard.features.settings.components.ResetFlow
import com.codenytra.amme.clueguard.features.settings.components.RestoreFlow
import com.codenytra.amme.clueguard.rememberShareHandler
import com.codenytra.amme.clueguard.ui.components.FeedbackSheet
import com.codenytra.amme.clueguard.ui.components.LanguagePickerSheet
import org.jetbrains.compose.resources.stringResource

private data class SettingsOption(
    val title: String,
    val description: String,
    val icon: ImageVector
)

// TODO: make sure this page is published before releasing the app.
private const val PRIVACY_POLICY_URL = "https://ahmedmmesmail.github.io/clueguard-privacy-policy/"

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onAboutClick: () -> Unit,
    onOurAppsClick: () -> Unit,
    onAppearanceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPinSetup by rememberSaveable { mutableStateOf(false) }
    val biometric = rememberBiometricAuth {
        PinManager.updateBiometric(!PinManager.biometricEnabled)
    }

    var showFeedbackSheet by rememberSaveable { mutableStateOf(false) }
    var showLanguageSheet by rememberSaveable { mutableStateOf(false) }
    var showBackupDialog by rememberSaveable { mutableStateOf(false) }
    var restoreRequested by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    val uriHandler = LocalUriHandler.current

    val selectLanguage = rememberLanguageSelector()

    val share = rememberShareHandler()
    val shareMessage = stringResource(Res.string.share_app_message)
    val shareTitle = stringResource(Res.string.share_app_title)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.settings_title),
                        style = MaterialTheme.typography.titleLarge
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->

        if (showLanguageSheet) {
            LanguagePickerSheet(
                currentCode = LocaleHelper.currentCode,
                onSelect = { lang ->
                    showLanguageSheet = false
                    selectLanguage(lang.code)
                },
                onDismiss = { showLanguageSheet = false }
            )
        }
        if (showFeedbackSheet) {
            FeedbackSheet(onDismiss = { showFeedbackSheet = false })
        }
        BackupFlow(
            showDialog = showBackupDialog,
            onCloseDialog = { showBackupDialog = false }
        )

        RestoreFlow(
            requested = restoreRequested,
            onRequestHandled = { restoreRequested = false }
        )
        ResetFlow(
            showDialog = showResetDialog,
            onCloseDialog = { showResetDialog = false }
        )
        if (showPinSetup) PinSetupDialog(onClose = { showPinSetup = false })

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // ---------- General ----------
            item { SettingsSectionTitle(stringResource(Res.string.settings_general)) }

            item {
                SettingsRow(
                    option = SettingsOption(
                        title = stringResource(Res.string.settings_language),
                        description = stringResource(Res.string.settings_language_desc),
                        icon = Icons.Rounded.Language
                    ),
                    isFirst = true,
                    onClick = { showLanguageSheet = true }
                )
            }
            item {
                SettingsRow(
                    option = SettingsOption(
                        title = stringResource(Res.string.appearance_title),
                        description = stringResource(Res.string.settings_appearance_desc),
                        icon = Icons.Rounded.Palette
                    ),
                    onClick = { onAppearanceClick() }
                )
            }

            if (isAppLockSupported) {
                item {
                    SettingsRow(
                        option = SettingsOption(stringResource(Res.string.settings_app_lock), stringResource(Res.string.settings_app_lock_desc), Icons.Rounded.Lock),
                        isLast = !(PinManager.hasPin && biometric.isAvailable),
                        onClick = { showPinSetup = true }
                    )
                }
                if (PinManager.hasPin && biometric.isAvailable) {
                    item {
                        SettingsSwitchRow(
                            option = SettingsOption(stringResource(Res.string.settings_biometric), stringResource(Res.string.settings_biometric_desc), Icons.Rounded.Lock),
                            checked = PinManager.biometricEnabled,
                            onCheckedChange = { biometric.authenticate() },
                            isLast = true
                        )
                    }
                }
            }

            // ---------- Data ----------
            item { SettingsSectionTitle(stringResource(Res.string.settings_data)) }

            item {
                SettingsRow(
                    option = SettingsOption(
                        title = stringResource(Res.string.settings_backup),
                        description = stringResource(Res.string.settings_backup_desc),
                        icon = Icons.Rounded.Backup
                    ),
                    isFirst = true,
                    onClick = { showBackupDialog = true }
                )
            }

            item {
                SettingsRow(
                    option = SettingsOption(
                        title = stringResource(Res.string.settings_restore),
                        description = stringResource(Res.string.settings_restore_desc),
                        icon = Icons.Rounded.Restore
                    ),
                    onClick = { restoreRequested = true }
                )
            }

            item {
                SettingsRow(
                    option = SettingsOption(
                        title = stringResource(Res.string.settings_reset),
                        description = stringResource(Res.string.settings_reset_desc),
                        icon = Icons.Rounded.DeleteForever
                    ),
                    isLast = true,
                    onClick = {
                        showResetDialog = true
                    }
                )
            }

            // ---------- About ----------
            item { SettingsSectionTitle(stringResource(Res.string.settings_about)) }

            item {
                SettingsRow(
                    option = SettingsOption(
                        title = stringResource(Res.string.settings_share),
                        description = stringResource(Res.string.settings_share_desc),
                        icon = Icons.Rounded.Share
                    ),
                    isFirst = true,
                    onClick = {
                        share.shareText(
                            text = "$shareMessage https://play.google.com/store/apps/details?id=com.codenytra.amme.clueguard",
                            title = shareTitle
                        )
                    }
                )
            }

            item {
                SettingsRow(
                    option = SettingsOption(
                        title = stringResource(Res.string.settings_feedback),
                        description = stringResource(Res.string.settings_feedback_desc),
                        icon = Icons.Rounded.Feedback
                    ),
                    onClick = { showFeedbackSheet = true }
                )
            }

            item {
                SettingsRow(
                    option = SettingsOption(
                        title = stringResource(Res.string.settings_privacy),
                        description = stringResource(Res.string.settings_privacy_desc),
                        icon = Icons.Rounded.Policy
                    ),
                    onClick = { runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) } }
                )
            }
            item {
                SettingsRow(
                    option = SettingsOption(
                        title = stringResource(Res.string.settings_our_apps),
                        description = stringResource(Res.string.settings_our_apps_desc),
                        icon = Icons.Rounded.Apps
                    ),
                    onClick = { onOurAppsClick() }
                )
            }

            item {
                SettingsRow(
                    option = SettingsOption(
                        title = stringResource(Res.string.settings_about_app),
                        description = stringResource(Res.string.settings_about_app_desc),
                        icon = Icons.Rounded.Info
                    ),
                    isLast = true,
                    onClick = { onAboutClick() }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title.uppercase(),
        style = TextStyle(
            fontSize = 11.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.primary
        ),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 20.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingsIcon(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .background(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant
            )
            .clip(MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SettingsRow(
    option: SettingsOption,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    onClick: () -> Unit
) {

    val shape: Shape = when {
        isFirst && isLast -> MaterialTheme.shapes.extraLarge
        isFirst -> MaterialTheme.shapes.extraLarge.copy(
            bottomStart = CornerSize(
                4.dp
            ), bottomEnd = CornerSize(4.dp)
        )

        isLast -> MaterialTheme.shapes.extraLarge.copy(
            topStart = CornerSize(4.dp),
            topEnd = CornerSize(4.dp)
        )

        else -> MaterialTheme.shapes.small
    }

    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        ListItem(
            headlineContent = {
                Text(
                    text = option.title,
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            supportingContent = {
                Text(
                    text = option.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingContent = { SettingsIcon(option.icon) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClick = onClick)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsSwitchRow(
    option: SettingsOption,
    checked: Boolean,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    onCheckedChange: (Boolean) -> Unit
) {

    val shape: Shape = when {
        isFirst && isLast -> MaterialTheme.shapes.extraLarge
        isFirst -> MaterialTheme.shapes.extraLarge.copy(
            bottomStart = CornerSize(
                4.dp
            ), bottomEnd = CornerSize(4.dp)
        )

        isLast -> MaterialTheme.shapes.extraLarge.copy(
            topStart = CornerSize(4.dp),
            topEnd = CornerSize(4.dp)
        )

        else -> MaterialTheme.shapes.small
    }

    Surface(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        ListItem(
            headlineContent = { Text(option.title, style = MaterialTheme.typography.bodyLarge) },
            supportingContent = {
                Text(
                    option.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingContent = { SettingsIcon(option.icon) },
            trailingContent = { Switch(checked = checked, onCheckedChange = null) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}