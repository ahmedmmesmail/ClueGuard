package com.codenytra.amme.clueguard.utils

import com.codenytra.amme.clueguard.data.model.BackupEntry
import kotlinx.serialization.json.Json

object BackupSerializer {

    fun toBytes(entries: List<BackupEntry>): ByteArray {
       val data = Json.encodeToString( entries)
        return data.encodeToByteArray()
    }

    fun fromBytes(bytes: ByteArray): List<BackupEntry> {
        try {
            val data = bytes.decodeToString()
            return Json.decodeFromString(data)
        } catch (_: Exception) {
            throw IllegalArgumentException("Invalid backup data")
        }
    }
}