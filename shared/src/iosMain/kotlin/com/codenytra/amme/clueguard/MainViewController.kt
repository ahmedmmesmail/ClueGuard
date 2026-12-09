package com.codenytra.amme.clueguard

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import com.codenytra.amme.clueguard.security.IosSecureClipboard

fun MainViewController() = ComposeUIViewController {
    val database = remember {
        getDatabase()
    }

    val clipboard = remember {
        IosSecureClipboard()
    }

    App(database = database, clipboard = clipboard)
}