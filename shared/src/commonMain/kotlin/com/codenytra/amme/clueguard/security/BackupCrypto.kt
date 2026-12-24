package com.codenytra.amme.clueguard.security

interface BackupCrypto {

    suspend fun encrypt(
        passKey: CharArray,
        data: ByteArray
    ): SecurityResult<ByteArray>

    suspend fun decrypt(
        passKey: CharArray,
        fileData: ByteArray
    ): SecurityResult<ByteArray>
}