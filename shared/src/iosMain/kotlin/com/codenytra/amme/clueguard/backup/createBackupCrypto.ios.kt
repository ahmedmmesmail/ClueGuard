package com.codenytra.amme.clueguard.backup

import com.codenytra.amme.clueguard.security.BackupCrypto
import com.codenytra.amme.clueguard.security.IosBackupCrypto

actual fun createBackupCrypto(): BackupCrypto = IosBackupCrypto()
