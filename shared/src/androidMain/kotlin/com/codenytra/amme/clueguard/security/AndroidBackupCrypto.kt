package com.codenytra.amme.clueguard.security

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class AndroidBackupCrypto : BackupCrypto {

    private companion object {
        const val FORMAT_VERSION: Byte = 1
        const val SALT_LENGTH = 16
        const val IV_LENGTH = 16
        const val TAG_LENGTH = 32
        const val ITERATION_COUNT = 600_000
        const val KEY_LENGTH_BITS = 512
    }

    private val MAGIC = "CG".encodeToByteArray()

    override suspend fun encrypt(
        passKey: CharArray,
        data: ByteArray
    ): SecurityResult<ByteArray> {
        return withContext(Dispatchers.Default) {
            encryptBlocking(passKey, data)
        }
    }

    override suspend fun decrypt(
        passKey: CharArray,
        fileData: ByteArray
    ): SecurityResult<ByteArray> {
        return withContext(Dispatchers.Default) {
            decryptBlocking(passKey, fileData)
        }
    }

    private fun encryptBlocking(
        passKey: CharArray,
        data: ByteArray
    ): SecurityResult<ByteArray> {
        val salt = ByteArray(SALT_LENGTH).also { SecureRandom().nextBytes(it) }
        val iterationsCount = ByteBuffer.allocate(4).putInt(ITERATION_COUNT).array()
        val iv = ByteArray(IV_LENGTH).also { SecureRandom().nextBytes(it) }

        var encKey: ByteArray? = null
        var macKey: ByteArray? = null
        var keys: ByteArray? = null

        try {

            keys = deriveKeys(passKey, salt, ITERATION_COUNT)
            encKey = keys.copyOfRange(0, 32)
            macKey = keys.copyOfRange(32, 64)

            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(encKey, "AES"), IvParameterSpec(iv))
            val ciphertext = cipher.doFinal(data)

            val file = MAGIC + FORMAT_VERSION + salt + iterationsCount + iv + ciphertext

            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec(macKey, "HmacSHA256"))
            val tag = mac.doFinal(file)

            return SecurityResult.Success(file + tag)

        } catch (_: Exception) {
            return SecurityResult.Error(SecurityError.ENCRYPTION_FAILED)
        } finally {
            encKey?.fill(0)
            macKey?.fill(0)
            keys?.fill(0)
        }
    }

    private fun decryptBlocking(
        passKey: CharArray,
        fileData: ByteArray
    ): SecurityResult<ByteArray> {
        var encKey: ByteArray? = null
        var macKey: ByteArray? = null
        var keys: ByteArray? = null

        try {
            if (fileData.size < 87)
                return SecurityResult.Error(SecurityError.INVALID_CIPHERTEXT)

            if (!fileData.copyOfRange(0, MAGIC.size).contentEquals(MAGIC))
                return SecurityResult.Error(SecurityError.INVALID_CIPHERTEXT)

            if (fileData[MAGIC.size] != FORMAT_VERSION)
                return SecurityResult.Error(SecurityError.UNSUPPORTED_VERSION)

            val file = fileData.copyOfRange(0, fileData.size - TAG_LENGTH)
            val salt = file.copyOfRange(3, 3 + SALT_LENGTH)
            val iterations = ByteBuffer.wrap(fileData, 19, 4).int
            val iv = file.copyOfRange(23, 39)
            val tag = fileData.copyOfRange(fileData.size - TAG_LENGTH, fileData.size)
            val ciphertext = file.copyOfRange(39, file.size)

            if (iterations in ITERATION_COUNT..2_000_000) {
                keys = deriveKeys(passKey, salt, iterations)
                encKey = keys.copyOfRange(0, 32)
                macKey = keys.copyOfRange(32, 64)

                val mac = Mac.getInstance("HmacSHA256")
                mac.init(SecretKeySpec(macKey, "HmacSHA256"))

                if (MessageDigest.isEqual(mac.doFinal(file), tag)) {
                    val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
                    cipher.init(
                        Cipher.DECRYPT_MODE,
                        SecretKeySpec(encKey, "AES"),
                        IvParameterSpec(iv)
                    )
                    return SecurityResult.Success(cipher.doFinal(ciphertext))
                } else
                    return SecurityResult.Error(SecurityError.WRONG_PASSWORD_OR_CORRUPTED)
            } else
                return SecurityResult.Error(SecurityError.INVALID_CIPHERTEXT)


        } catch (_: Exception) {
            return SecurityResult.Error(SecurityError.DECRYPTION_FAILED)
        } finally {
            keys?.fill(0)
            encKey?.fill(0)
            macKey?.fill(0)
        }
    }

    private fun deriveKeys(
        passKey: CharArray,
        salt: ByteArray,
        iterations: Int
    ): ByteArray {
        val spec = PBEKeySpec(passKey, salt, iterations, KEY_LENGTH_BITS)
        try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            return factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}