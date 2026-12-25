package com.codenytra.amme.clueguard.data.repository

import com.codenytra.amme.clueguard.data.database.PasswordDao
import com.codenytra.amme.clueguard.data.model.BackupEntry
import com.codenytra.amme.clueguard.data.model.PasswordEntity
import com.codenytra.amme.clueguard.security.EncryptionManager
import com.codenytra.amme.clueguard.security.SecurityError
import com.codenytra.amme.clueguard.security.SecurityResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** What the list screen needs. Deliberately has NO password field. */
data class PasswordSummary(
    val id: Int,
    val platform: String,
    val username: String,
)

/**
 * The ONLY place where plaintext passwords meet the database:
 *   save   : plaintext -> encrypt -> DAO
 *   reveal : DAO -> decrypt -> plaintext (only when the user asks for it)
 */
class PasswordRepository(
    private val dao: PasswordDao,
    private val encryption: EncryptionManager,
) {

    private companion object {
        // Authenticated (not secret) label: ties the ciphertext to its purpose.
        val PASSWORD_CONTEXT = "clueguard.password.v1".encodeToByteArray()
    }

    suspend fun add(
        platform: String,
        username: String,
        password: String,
    ): SecurityResult<Unit> {
        val plainBytes = password.encodeToByteArray()
        return try {
            when (val result = encryption.encrypt(plainBytes, PASSWORD_CONTEXT)) {
                is SecurityResult.Success -> {
                    dao.insert(
                        PasswordEntity(
                            platform = platform,
                            username = username,
                            encryptedPassword = result.data,
                        )
                    )
                    SecurityResult.Success(Unit)
                }

                is SecurityResult.Error -> result
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            SecurityResult.Error(SecurityError.STORAGE_FAILED)
        } finally {
            plainBytes.fill(0) // best-effort wipe of the plaintext copy
        }
    }

    /** For the list screen: no decryption happens here. */
    fun observeAll(): Flow<List<PasswordSummary>> =
        dao.getAllAsFlow().map { list ->
            list.map { PasswordSummary(it.id, it.platform, it.username) }
        }

    suspend fun getAll(): List<PasswordEntity> =
        dao.getAll()

    /** Decrypts ONE password, only when the user taps "show" / "copy". */
    suspend fun reveal(id: Int): SecurityResult<String> {
        val entity = try {
            dao.findById(id)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return SecurityResult.Error(SecurityError.STORAGE_FAILED)
        } ?: return SecurityResult.Error(SecurityError.STORAGE_FAILED)

        return when (val result = encryption.decrypt(entity.encryptedPassword, PASSWORD_CONTEXT)) {
            is SecurityResult.Success -> {
                val text = result.data.decodeToString()
                result.data.fill(0)
                SecurityResult.Success(text)
            }

            is SecurityResult.Error -> result
        }
    }

    suspend fun update(
        id: Int,
        platform: String,
        username: String,
        newPassword: String?
    ): SecurityResult<Unit> {
        var plainBytes: ByteArray? = null
        return try {
            val entity =
                dao.findById(id) ?: return SecurityResult.Error(SecurityError.STORAGE_FAILED)
            val newEntity = entity.copy(
                platform = platform,
                username = username,
                encryptedPassword = (if (!newPassword.isNullOrBlank()) {
                    plainBytes = newPassword.encodeToByteArray()
                    when (val result = encryption.encrypt(plainBytes, PASSWORD_CONTEXT)) {
                        is SecurityResult.Success -> result.data
                        is SecurityResult.Error -> return result
                    }
                } else {
                    entity.encryptedPassword
                })
            )
            dao.update(newEntity)
            SecurityResult.Success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            SecurityResult.Error(SecurityError.STORAGE_FAILED)
        } finally {
            plainBytes?.fill(0) // best-effort wipe of the plaintext copy
        }
    }

    suspend fun delete(id: Int): SecurityResult<Unit> = try {
        dao.deleteById(id)
        SecurityResult.Success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        SecurityResult.Error(SecurityError.STORAGE_FAILED)
    }

    suspend fun resetVault(): SecurityResult<Unit> = try {
        dao.deleteAll()
        val result = encryption.deleteKey()
        if (result is SecurityResult.Error && result.cause != SecurityError.KEY_NOT_FOUND) result
        else SecurityResult.Success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        SecurityResult.Error(SecurityError.STORAGE_FAILED)
    }

    suspend fun getSummary(id: Int): PasswordSummary? {
        val entity = dao.findById(id) ?: return null
        return try {
            PasswordSummary(
                id = entity.id,
                platform = entity.platform,
                username = entity.username,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun replaceAll(backupEntry: List<BackupEntry>): SecurityResult<Unit> {
        try {
            val passwords = backupEntry.map {
                val plaintext = it.password.encodeToByteArray()
                val bytes = try {
                    encryption.encrypt(
                        plaintext,
                        PASSWORD_CONTEXT
                    )
                } finally {
                    plaintext.fill(0)
                }
                PasswordEntity(
                    platform = it.platform,
                    username = it.username,
                    encryptedPassword = when (bytes) {
                        is SecurityResult.Success -> bytes.data
                        is SecurityResult.Error -> return bytes
                    }
                )
            }
            dao.replaceAll(passwords)
        } catch (c: CancellationException) {
            throw c
        } catch (_: Exception) {
            return SecurityResult.Error(SecurityError.STORAGE_FAILED)
        }

        return SecurityResult.Success(Unit)
    }

}
