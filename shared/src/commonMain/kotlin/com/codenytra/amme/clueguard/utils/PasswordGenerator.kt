package com.codenytra.amme.clueguard.utils

import com.codenytra.amme.clueguard.security.secureRandomBytes

private const val LOWER = "abcdefghijklmnopqrstuvwxyz"
private const val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
private const val DIGITS = "0123456789"
private const val SYMBOLS = "!@#$%&*"
private const val ALL = LOWER + UPPER + DIGITS + SYMBOLS

const val DEFAULT_PASSWORD_LENGTH = 16

/** Random password with at least one character of each group. */
fun passwordGenerator(length: Int = DEFAULT_PASSWORD_LENGTH): String {
    require(length >= 4) { "Password length must be at least 4" }

    val chars = CharArray(length)
    listOf(LOWER, UPPER, DIGITS, SYMBOLS).forEachIndexed { index, group ->
        chars[index] = group[secureIndex(group.length)]
    }
    for (index in 4 until length) {
        chars[index] = ALL[secureIndex(ALL.length)]
    }

    // Fisher-Yates, so the four guaranteed characters are not always first.
    for (index in chars.lastIndex downTo 1) {
        val other = secureIndex(index + 1)
        val temp = chars[index]
        chars[index] = chars[other]
        chars[other] = temp
    }

    return chars.concatToString().also { chars.fill('\u0000') }
}

/** Uniform number in 0 until [bound] (bound <= 256), without modulo bias. */
private fun secureIndex(bound: Int): Int {
    require(bound in 1..256)
    val limit = 256 - (256 % bound)
    while (true) {
        val value = secureRandomBytes(1)[0].toInt() and 0xFF
        if (value < limit) return value % bound
    }
}
