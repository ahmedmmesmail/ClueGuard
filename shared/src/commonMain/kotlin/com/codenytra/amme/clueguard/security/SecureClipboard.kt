package com.codenytra.amme.clueguard.security

interface SecureClipboard {
    /** [sensitive] hides the preview where supported and clears the value later. */
    fun copyText(
        label: String,
        text: String,
        sensitive: Boolean
    )
}

const val CLIPBOARD_CLEAR_SECONDS = 60
