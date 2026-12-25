package com.codenytra.amme.clueguard.backup

import com.codenytra.amme.clueguard.security.AndroidBackupCrypto
import com.codenytra.amme.clueguard.security.BackupCrypto

actual fun createBackupCrypto(): BackupCrypto = AndroidBackupCrypto()