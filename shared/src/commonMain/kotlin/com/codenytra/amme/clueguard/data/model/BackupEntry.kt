package com.codenytra.amme.clueguard.data.model

import kotlinx.serialization.Serializable

@Serializable
data class BackupEntry(
    val platform: String,
    val username: String,
    val password: String
)