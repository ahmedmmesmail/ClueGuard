@file:OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)

package com.codenytra.amme.clueguard.security

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.UnsafeNumber
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import platform.CoreCrypto.CCKeyDerivationPBKDF
import platform.CoreCrypto.kCCPBKDF2
import platform.CoreCrypto.kCCPRFHmacAlgSHA256
import platform.CoreCrypto.kCCSuccess

/** PBKDF2-HMAC-SHA256. Same output as "PBKDF2WithHmacSHA256" on Android. */
internal fun pbkdf2Sha256(
    password: CharArray,
    salt: ByteArray,
    iterations: Int,
    keyBytes: Int
): ByteArray {
    val text = password.concatToString()
    val passwordLength = text.encodeToByteArray().size
    val derived = ByteArray(keyBytes)
    val status = salt.usePinned { pinnedSalt ->
        derived.usePinned { pinnedKey ->
            CCKeyDerivationPBKDF(
                kCCPBKDF2,
                text,
                passwordLength.convert(),
                pinnedSalt.addressOf(0).reinterpret<UByteVar>(),
                salt.size.convert(),
                kCCPRFHmacAlgSHA256,
                iterations.convert(),
                pinnedKey.addressOf(0).reinterpret<UByteVar>(),
                keyBytes.convert()
            )
        }
    }
    check(status == kCCSuccess) { "Key derivation failed" }
    return derived
}
