package com.codenytra.amme.clueguard.backup

import androidx.compose.runtime.Composable

@Composable
expect fun rememberBackupSaver(
    callBack: (Boolean) -> Unit,
) :(fileData: ByteArray) -> Unit