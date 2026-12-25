package com.codenytra.amme.clueguard.backup

import com.codenytra.amme.clueguard.data.model.BackupEntry
import com.codenytra.amme.clueguard.data.repository.PasswordRepository
import com.codenytra.amme.clueguard.security.BackupCrypto
import com.codenytra.amme.clueguard.security.SecurityError
import com.codenytra.amme.clueguard.security.SecurityResult
import com.codenytra.amme.clueguard.utils.BackupSerializer
import kotlinx.coroutines.CancellationException

class BackupManager(
    private val repo: PasswordRepository,
    private val crypto: BackupCrypto
) {

    suspend fun createBackup(password: CharArray): SecurityResult<ByteArray> {
        val backupEntries = mutableListOf<BackupEntry>()
        var bytes: ByteArray? = null

        try {
            val entries = repo.getAll()
            if (entries.isEmpty())
                return SecurityResult.Error(SecurityError.EMPTY_BACKUP)
            entries.forEach { entry ->
                when (val revealedPassword = repo.reveal(entry.id)) {
                    is SecurityResult.Error ->
                        return SecurityResult.Error(revealedPassword.cause)

                    is SecurityResult.Success -> {
                        val backupEntry = BackupEntry(
                            password = revealedPassword.data,
                            platform = entry.platform,
                            username = entry.username
                        )
                        backupEntries.add(backupEntry)
                    }
                }
            }
            bytes = BackupSerializer.toBytes(backupEntries)
            val encryptedData = crypto.encrypt(password, bytes)
            return encryptedData
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return SecurityResult.Error(SecurityError.STORAGE_FAILED)
        } finally {
            bytes?.fill(0)
        }
    }

    suspend fun restoreBackup(password: CharArray, backupData: ByteArray): SecurityResult<Int> {
        var bytes: ByteArray? = null

        try {
            when (val decryptedData = crypto.decrypt(password, backupData)) {
                is SecurityResult.Error -> return decryptedData
                is SecurityResult.Success -> bytes = decryptedData.data
            }
            val entries = BackupSerializer.fromBytes(bytes)
            if (entries.isEmpty())
                return SecurityResult.Error(SecurityError.EMPTY_BACKUP)

            val res = repo.replaceAll(entries)
            if (res is SecurityResult.Error)
                return res

            return SecurityResult.Success(entries.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            return SecurityResult.Error(SecurityError.INVALID_CIPHERTEXT)
        } catch (_: Exception) {
            return SecurityResult.Error(SecurityError.STORAGE_FAILED)
        } finally {
            bytes?.fill(0)
        }
    }
}