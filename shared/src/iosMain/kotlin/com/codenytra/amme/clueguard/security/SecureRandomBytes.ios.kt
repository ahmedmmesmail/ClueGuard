@file:OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)

package com.codenytra.amme.clueguard.security

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UnsafeNumber
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import platform.Security.SecRandomCopyBytes
import platform.Security.errSecSuccess
import platform.Security.kSecRandomDefault

actual fun secureRandomBytes(size: Int): ByteArray {
    val bytes = ByteArray(size)
    if (size > 0) {
        val status = bytes.usePinned {
            SecRandomCopyBytes(kSecRandomDefault, size.convert(), it.addressOf(0))
        }
        check(status == errSecSuccess) { "SecRandomCopyBytes failed" }
    }
    return bytes
}
