package com.codenytra.amme.clueguard.security


import platform.UIKit.UIPasteboard

class IosSecureClipboard : SecureClipboard {

    override fun copyText(
        label: String,
        text: String
    ) {
        UIPasteboard.generalPasteboard.string = text
    }
}