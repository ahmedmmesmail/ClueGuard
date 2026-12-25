package com.codenytra.amme.clueguard.security

import java.security.SecureRandom

private val random = SecureRandom()

actual fun secureRandomBytes(size: Int): ByteArray =
    ByteArray(size).also { random.nextBytes(it) }
