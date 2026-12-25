package com.codenytra.amme.clueguard.security

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle

class AndroidSecureClipboard(
    context: Context
) : SecureClipboard {

    private val clipboardManager =
        context.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE)
                as ClipboardManager

    override fun copyText(
        label: String,
        text: String,
        sensitive: Boolean
    ) {
        // A new copy cancels the pending clear of the previous one.
        handler.removeCallbacksAndMessages(null)

        val clip = ClipData.newPlainText(label, text)
        if (sensitive) {
            clip.description.extras = PersistableBundle().apply {
                // Value of ClipDescription.EXTRA_IS_SENSITIVE (the constant is API 33+).
                putBoolean("android.content.extra.IS_SENSITIVE", true)
            }
        }
        clipboardManager.setPrimaryClip(clip)

        if (sensitive) {
            handler.postDelayed({ clearIfOurs(label) }, CLIPBOARD_CLEAR_SECONDS * 1000L)
        }
    }

    /**
     * Best effort: it does not run if the process was killed. In the background
     * Android 10+ hides the clipboard from us, so it is cleared without checking.
     */
    private fun clearIfOurs(label: String) {
        runCatching {
            val current = clipboardManager.primaryClipDescription?.label
            if (current != null && current != label) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                clipboardManager.clearPrimaryClip()
            } else {
                clipboardManager.setPrimaryClip(ClipData.newPlainText("", ""))
            }
        }
    }

    private companion object {
        val handler = Handler(Looper.getMainLooper())
    }
}
