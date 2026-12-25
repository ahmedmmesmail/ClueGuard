@file:OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)

package com.codenytra.amme.clueguard.security

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UnsafeNumber
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.CoreCrypto.CCCrypt
import platform.CoreCrypto.CCHmac
import platform.CoreCrypto.kCCAlgorithmAES
import platform.CoreCrypto.kCCDecrypt
import platform.CoreCrypto.kCCEncrypt
import platform.CoreCrypto.kCCHmacAlgSHA256
import platform.CoreCrypto.kCCOptionPKCS7Padding
import platform.CoreCrypto.kCCSuccess
import platform.posix.size_tVar

/**
 * Same file format as AndroidBackupCrypto, so a backup made on one platform
 * opens on the other:
 * "CG" | version | salt(16) | iterations(4, big endian) | iv(16) | ciphertext | HMAC(32)
 */
internal class IosBackupCrypto : BackupCrypto {

    private companion object {
        const val FORMAT_VERSION: Byte = 1
        const val SALT_LENGTH = 16
        const val IV_LENGTH = 16
        const val TAG_LENGTH = 32
        const val BLOCK_LENGTH = 16
        const val ITERATION_COUNT = 600_000
        const val MAX_ITERATION_COUNT = 2_000_000
        const val HEADER_LENGTH = 2 + 1 + SALT_LENGTH + 4 + IV_LENGTH
        const val MIN_FILE_LENGTH = HEADER_LENGTH + BLOCK_LENGTH + TAG_LENGTH
    }

    private val magic = "CG".encodeToByteArray()

    override suspend fun encrypt(
        passKey: CharArray,
        data: ByteArray
    ): SecurityResult<ByteArray> = withContext(Dispatchers.Default) {
        var keys: ByteArray? = null
        var encKey: ByteArray? = null
        var macKey: ByteArray? = null
        try {
            val salt = secureRandomBytes(SALT_LENGTH)
            val iv = secureRandomBytes(IV_LENGTH)
            keys = pbkdf2Sha256(passKey, salt, ITERATION_COUNT, 64)
            encKey = keys.copyOfRange(0, 32)
            macKey = keys.copyOfRange(32, 64)

            val ciphertext = aesCbc(encrypt = true, key = encKey, iv = iv, input = data)
                ?: return@withContext SecurityResult.Error(SecurityError.ENCRYPTION_FAILED)

            val iterations = ByteArray(4) { (ITERATION_COUNT ushr (24 - 8 * it)).toByte() }
            val file = magic + FORMAT_VERSION + salt + iterations + iv + ciphertext
            SecurityResult.Success(file + hmacSha256(macKey, file))
        } catch (_: Exception) {
            SecurityResult.Error(SecurityError.ENCRYPTION_FAILED)
        } finally {
            keys?.fill(0)
            encKey?.fill(0)
            macKey?.fill(0)
        }
    }

    override suspend fun decrypt(
        passKey: CharArray,
        fileData: ByteArray
    ): SecurityResult<ByteArray> = withContext(Dispatchers.Default) {
        var keys: ByteArray? = null
        var encKey: ByteArray? = null
        var macKey: ByteArray? = null
        try {
            if (fileData.size < MIN_FILE_LENGTH ||
                !fileData.copyOfRange(0, magic.size).contentEquals(magic)
            ) {
                return@withContext SecurityResult.Error(SecurityError.INVALID_CIPHERTEXT)
            }
            if (fileData[magic.size] != FORMAT_VERSION) {
                return@withContext SecurityResult.Error(SecurityError.UNSUPPORTED_VERSION)
            }

            val file = fileData.copyOfRange(0, fileData.size - TAG_LENGTH)
            val tag = fileData.copyOfRange(fileData.size - TAG_LENGTH, fileData.size)
            val salt = file.copyOfRange(3, 3 + SALT_LENGTH)
            var iterations = 0
            for (index in 19 until 23) {
                iterations = (iterations shl 8) or (file[index].toInt() and 0xFF)
            }
            if (iterations !in ITERATION_COUNT..MAX_ITERATION_COUNT) {
                return@withContext SecurityResult.Error(SecurityError.INVALID_CIPHERTEXT)
            }
            val iv = file.copyOfRange(23, HEADER_LENGTH)
            val ciphertext = file.copyOfRange(HEADER_LENGTH, file.size)

            keys = pbkdf2Sha256(passKey, salt, iterations, 64)
            encKey = keys.copyOfRange(0, 32)
            macKey = keys.copyOfRange(32, 64)

            // Check the MAC before decrypting anything.
            if (!constantTimeEquals(hmacSha256(macKey, file), tag)) {
                return@withContext SecurityResult.Error(SecurityError.WRONG_PASSWORD_OR_CORRUPTED)
            }
            val plaintext = aesCbc(encrypt = false, key = encKey, iv = iv, input = ciphertext)
                ?: return@withContext SecurityResult.Error(SecurityError.DECRYPTION_FAILED)
            SecurityResult.Success(plaintext)
        } catch (_: Exception) {
            SecurityResult.Error(SecurityError.DECRYPTION_FAILED)
        } finally {
            keys?.fill(0)
            encKey?.fill(0)
            macKey?.fill(0)
        }
    }

    private fun aesCbc(encrypt: Boolean, key: ByteArray, iv: ByteArray, input: ByteArray): ByteArray? {
        if (input.isEmpty()) return null
        val output = ByteArray(input.size + BLOCK_LENGTH)
        try {
            return memScoped {
                val written = alloc<size_tVar>()
                val status = key.usePinned { pinnedKey ->
                    iv.usePinned { pinnedIv ->
                        input.usePinned { pinnedInput ->
                            output.usePinned { pinnedOutput ->
                                CCCrypt(
                                    if (encrypt) kCCEncrypt else kCCDecrypt,
                                    kCCAlgorithmAES,
                                    kCCOptionPKCS7Padding,
                                    pinnedKey.addressOf(0),
                                    key.size.convert(),
                                    pinnedIv.addressOf(0),
                                    pinnedInput.addressOf(0),
                                    input.size.convert(),
                                    pinnedOutput.addressOf(0),
                                    output.size.convert(),
                                    written.ptr
                                )
                            }
                        }
                    }
                }
                if (status == kCCSuccess) output.copyOf(written.value.toInt()) else null
            }
        } finally {
            output.fill(0)
        }
    }

    private fun hmacSha256(key: ByteArray, data: ByteArray): ByteArray {
        val tag = ByteArray(TAG_LENGTH)
        key.usePinned { pinnedKey ->
            data.usePinned { pinnedData ->
                tag.usePinned { pinnedTag ->
                    CCHmac(
                        kCCHmacAlgSHA256,
                        pinnedKey.addressOf(0),
                        key.size.convert(),
                        pinnedData.addressOf(0),
                        data.size.convert(),
                        pinnedTag.addressOf(0)
                    )
                }
            }
        }
        return tag
    }

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var diff = 0
        for (index in a.indices) diff = diff or (a[index].toInt() xor b[index].toInt())
        return diff == 0
    }
}
