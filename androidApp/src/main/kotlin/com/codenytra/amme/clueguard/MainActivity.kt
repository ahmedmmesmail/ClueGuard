package com.codenytra.amme.clueguard

import com.codenytra.amme.clueguard.features.locale.withSavedLocale
import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import com.codenytra.amme.clueguard.security.AndroidSecureClipboard

class MainActivity : FragmentActivity() {
    private val database by lazy {
        getDatabase(applicationContext)
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withSavedLocale())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // TODO: FLAG_SECURE (no screenshots / recents preview), only on the screens
        //  that show secrets, not the whole app. iOS needs its own privacy overlay
        //  for the app switcher.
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