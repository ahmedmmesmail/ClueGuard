package com.codenytra.amme.clueguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.codenytra.amme.clueguard.security.AndroidSecureClipboard
import kotlin.getValue

class MainActivity : ComponentActivity() {
    private val database by lazy {
        getDatabase(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)


        setContent {

            val context = LocalContext.current

            val clipboard = remember(context) {
                AndroidSecureClipboard(context)
            }

            App(
                database,
                clipboard
            )
        }
    }
}