package com.codenytra.amme.clueguard.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun rememberBackupPicker(callBack: (ByteArray?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
        { uri ->
            if (uri == null)
                return@rememberLauncherForActivityResult

            scope.launch {
                val res = try {
                    withContext(Dispatchers.IO) {
                        val size = context.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize }
                        if ( size == null || size > 1024 * 1024 * 5)
                            null
                        else {
                            val stream = context.contentResolver.openInputStream(uri)
                            stream?.use {
                                it.readBytes()
                            }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
                callBack(res)

            }
        })
    return {
        launcher.launch(arrayOf("*/*"))
    }
}