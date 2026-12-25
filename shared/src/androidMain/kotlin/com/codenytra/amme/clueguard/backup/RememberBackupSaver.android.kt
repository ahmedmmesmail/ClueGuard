package com.codenytra.amme.clueguard.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun rememberBackupSaver(callBack: (Boolean) -> Unit): (fileData: ByteArray) -> Unit {

    val pending = remember { mutableStateOf<ByteArray?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream"),
        { uri ->
            val data = pending.value
            if (uri == null)
                return@rememberLauncherForActivityResult
            else if (data == null) {
                callBack(false)
                return@rememberLauncherForActivityResult
            }
            scope.launch {
                val res = try {
                    withContext(Dispatchers.IO) {
                        val stream = context.contentResolver.openOutputStream(uri)
                        if (stream == null)
                            false
                        else {
                            stream.use {
                                it.write(data)
                            }
                            true
                        }
                    }
                }
                catch (e: CancellationException) {
                    pending.value = null
                    throw e
                }
                catch (_: Exception) {
                    false
                }
                callBack(res)

                pending.value = null
            }
        })


    return {fileData ->
        pending.value = fileData
        launcher.launch("clueguard-backup.cg")

    }
}