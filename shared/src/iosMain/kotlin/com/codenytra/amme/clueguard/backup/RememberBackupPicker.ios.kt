@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package com.codenytra.amme.clueguard.backup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.codenytra.amme.clueguard.security.toByteArray
import com.codenytra.amme.clueguard.topViewController
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UniformTypeIdentifiers.UTTypeData
import platform.darwin.NSObject

private const val MAX_BACKUP_BYTES = 5 * 1024 * 1024

private class ImportDelegate(
    private val onPicked: (ByteArray?) -> Unit
) : NSObject(), UIDocumentPickerDelegateProtocol {

    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>
    ) {
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
        // asCopy = true: this is a temporary copy inside our own sandbox.
        val data = url?.let { NSData.dataWithContentsOfURL(it) }
        val bytes = data
            ?.takeIf { it.length.toLong() <= MAX_BACKUP_BYTES }
            ?.toByteArray()
        onPicked(bytes)
    }
}

@Composable
actual fun rememberBackupPicker(callBack: (ByteArray?) -> Unit): () -> Unit {
    val currentCallBack by rememberUpdatedState(callBack)
    val delegate = remember { ImportDelegate { currentCallBack(it) } }

    return remember(delegate) {
        {
            val presenter = topViewController()
            if (presenter == null) {
                currentCallBack(null)
            } else {
                val picker = UIDocumentPickerViewController(
                    forOpeningContentTypes = listOf(UTTypeData),
                    asCopy = true
                )
                picker.delegate = delegate
                presenter.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}
