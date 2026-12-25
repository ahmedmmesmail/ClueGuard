package com.codenytra.amme.clueguard.features.locale

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.LayoutDirection
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

private const val LANGUAGES_KEY = "AppleLanguages"

actual fun applyPlatformLocale(code: String) {
    val defaults = NSUserDefaults.standardUserDefaults
    if (code == LocaleHelper.DEFAULT_LOCALE) {
        defaults.removeObjectForKey(LANGUAGES_KEY)
    } else {
        defaults.setObject(listOf(code), forKey = LANGUAGES_KEY)
    }
}

@Composable
actual fun rememberLanguageSelector(): (String) -> Unit = LocaleHelper::select

@Composable
actual fun localeLayoutDirection(code: String): LayoutDirection {
    val language = if (code == LocaleHelper.DEFAULT_LOCALE) {
        NSLocale.preferredLanguages.firstOrNull() as? String ?: "en"
    } else {
        code
    }
    val isRtl = listOf("ar", "fa", "he", "ur").any { language.startsWith(it) }
    return if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
}
