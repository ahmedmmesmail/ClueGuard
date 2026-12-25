package com.codenytra.amme.clueguard

import com.codenytra.amme.clueguard.features.locale.LocaleHelper
import com.codenytra.amme.clueguard.features.locale.LocalizedContent
import com.codenytra.amme.clueguard.navigation.rememberAppBackStack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import com.codenytra.amme.clueguard.data.database.ClueGuardDatabase
import com.codenytra.amme.clueguard.data.database.LocalClueGuardDatabase
import com.codenytra.amme.clueguard.data.repository.LocalPasswordRepository
import com.codenytra.amme.clueguard.data.repository.PasswordRepository
import com.codenytra.amme.clueguard.features.appearance.AppearanceState
import com.codenytra.amme.clueguard.features.appearance.AppearanceTheme
import com.codenytra.amme.clueguard.features.appearance.LocalAppearance
import com.codenytra.amme.clueguard.features.pinlock.AppLockGate
import com.codenytra.amme.clueguard.navigation.AppNavigation
import com.codenytra.amme.clueguard.security.SecureClipboard
import com.codenytra.amme.clueguard.security.createEncryptionManager
import com.codenytra.amme.clueguard.ui.theme.ClueGuardAppTheme
import com.codenytra.amme.clueguard.ui.theme.ClueGuardDarkRed
import com.codenytra.amme.clueguard.ui.theme.ClueGuardRed

val BrandGradient = Brush.linearGradient(
    colors = listOf(ClueGuardRed, ClueGuardDarkRed)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    database: ClueGuardDatabase,
    clipboard: SecureClipboard
) {

    val appearance = remember { AppearanceState() }
    remember { LocaleHelper.applySavedLocale(); true }

    val repository = remember(database) {
        PasswordRepository(
            dao = database.passwordDao,
            encryption = createEncryptionManager()
        )
    }

    CompositionLocalProvider(
        LocalClueGuardDatabase provides database,
        LocalPasswordRepository provides repository,
        LocalAppearance provides appearance
    ) {
        // Above LocalizedContent, so changing the language keeps the current screen.
        val backStack = rememberAppBackStack()

        LocalizedContent {
            AppearanceTheme {
                AppLockGate {
                    AppNavigation(backStack, clipboard)
                }
            }
        }
    }
}