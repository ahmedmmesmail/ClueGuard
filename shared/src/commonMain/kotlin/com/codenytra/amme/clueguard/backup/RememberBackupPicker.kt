package com.codenytra.amme.clueguard.backup

import androidx.compose.runtime.Composable

@Composable
expect fun rememberBackupPicker(
    callBack: (ByteArray?) -> Unit,
) :() -> Unit