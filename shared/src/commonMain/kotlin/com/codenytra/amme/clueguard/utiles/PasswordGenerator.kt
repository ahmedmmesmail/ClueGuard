package com.codenytra.amme.clueguard.utiles

import kotlin.random.Random

private val secureRandom = Random
private val length = Random.nextInt(12, 16)

fun passwordGenerator(): String {
    val upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val lower = "abcdefghijklmnopqrstuvwxyz"
    val numbers = "1234567890"
    val symbols = "!@#$%&*"
    val allChars =  upper + lower + numbers + symbols

    val password = buildList {
        add(lower[secureRandom.nextInt(lower.length)])
        add(upper[secureRandom.nextInt(upper.length)])
        add(numbers[secureRandom.nextInt(numbers.length)])
        add(symbols[secureRandom.nextInt(symbols.length)])

        repeat(length - 4) {
            add(allChars[secureRandom.nextInt(allChars.length)])
        }
    }.toMutableList()

    password.shuffle(secureRandom)

    return password.joinToString("")
}