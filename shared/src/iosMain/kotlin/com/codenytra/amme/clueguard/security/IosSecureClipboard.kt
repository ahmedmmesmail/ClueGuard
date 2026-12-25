package com.codenytra.amme.clueguard.security

import platform.Foundation.NSDate
import platform.Foundation.dateByAddingTimeInterval
import platform.UIKit.UIPasteboard
import platform.UIKit.UIPasteboardOptionExpirationDate
import platform.UIKit.UIPasteboardOptionLocalOnly

class IosSecureClipboard : SecureClipboard {

    override fun copyText(
        label: String,
        text: String,
        sensitive: Boolean
    ) {
        val item: Map<Any?, Any?> = mapOf("public.utf8-plain-text" to text)
        // Local only: the value is not sent to other devices (Universal Clipboard).
        val options = mutableMapOf<Any?, Any?>(UIPasteboardOptionLocalOnly to true)
        if (sensitive) {
            // iOS removes the value itself, even if the app is closed.
            options[UIPasteboardOptionExpirationDate] =
                NSDate().dateByAddingTimeInterval(CLIPBOARD_CLEAR_SECONDS.toDouble())
        }
        UIPasteboard.generalPasteboard.setItems(listOf(item), options = options)
    }
}
