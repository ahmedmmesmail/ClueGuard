@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package com.codenytra.amme.clueguard.backup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.codenytra.amme.clueguard.security.toNSData
import com.codenytra.amme.clueguard.topViewController
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.writeToURL
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.darwin.NSObject

private class ExportDelegate(
    private val onDone: (Boolean) -> Unit
) : NSObject(), UIDocumentPickerDelegateProtocol {
    var tempFile: NSURL? = null

    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>
    ) {
        cleanUp()
        onDone(true)
    }

    // Cancelling is not an error, the same as on Android.
    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        cleanUp()
    }

    fun cleanUp() {
        tempFile?.let { NSFileManager.defaultManager.removeItemAtURL(it, error = null) }
        tempFile = null
    }
}

@Composable
actual fun rememberBackupSaver(callBack: (Boolean) -> Unit): (fileData: ByteArray) -> Unit {
    val currentCallBack by rememberUpdatedState(callBack)
    // The picker keeps only a weak reference to its delegate, so we hold it here.
    val delegate = remember { ExportDelegate { currentCallBack(it) } }

    return remember(delegate) {
        { fileData: ByteArray ->
            delegate.cleanUp()
            val url = NSURL.fileURLWithPath(NSTemporaryDirectory() + "clueguard-backup.cg")
            val presenter = topViewController()
            if (presenter != null && fileData.toNSData().writeToURL(url, atomically = true)) {
                delegate.tempFile = url
                val picker = UIDocumentPickerViewController(
                    forExportingURLs = listOf(url),
                    asCopy = true
                )
                picker.delegate = delegate
                presenter.presentViewController(picker, animated = true, completion = null)
            } else {
                currentCallBack(false)
            }
        }
    }
}
