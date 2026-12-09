package com.codenytra.amme.clueguard.security


import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ClipDescription
import android.os.PersistableBundle

class AndroidSecureClipboard(
    context: Context
) : SecureClipboard {

    private val clipboardManager =
        context.getSystemService(Context.CLIPBOARD_SERVICE)
                as ClipboardManager

    override fun copyText(
        label: String,
        text: String
    ) {
        val clip = ClipData.newPlainText(
            label,
            text
        )

        clip.description.extras = PersistableBundle().apply {
            putBoolean(
                ClipDescription.EXTRA_IS_SENSITIVE,
                true
            )
        }

        clipboardManager.setPrimaryClip(clip)
    }
}