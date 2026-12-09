package com.codenytra.amme.clueguard.security

interface SecureClipboard {

    fun copyText(
        label: String,
        text: String
    )
}