package com.codenytra.amme.clueguard.security

/** Cryptographically secure random bytes from the operating system. */
expect fun secureRandomBytes(size: Int): ByteArray
