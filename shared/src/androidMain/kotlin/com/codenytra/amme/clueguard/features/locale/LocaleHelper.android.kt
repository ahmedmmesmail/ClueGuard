package com.codenytra.amme.clueguard.features.locale

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

actual fun applyPlatformLocale(code: String) {
    val locale = if (code == LocaleHelper.DEFAULT_LOCALE) {
        Resources.getSystem().configuration.locales[0] // the device language
    } else {
        Locale.forLanguageTag(code.replace('_', '-'))
    }
    Locale.setDefault(locale) // Compose Resources reads Locale.getDefault()
}

/**
 * The activity is recreated, so dialogs, sheets, the biometric prompt and the
 * layout direction all pick up the new language (see [withSavedLocale]).
 * The back stack is saved and restored by Android.
 */
@Composable
actual fun rememberLanguageSelector(): (String) -> Unit {
    val context = LocalContext.current
    return { code ->
        LocaleHelper.select(code)
        context.findActivity()?.recreate()
    }
}

/** Already set by the activity configuration. */
@Composable
actual fun localeLayoutDirection(code: String): LayoutDirection = LocalLayoutDirection.current

/** Used by MainActivity.attachBaseContext. */
fun Context.withSavedLocale(): Context {
    val code = LocaleHelper.getSavedLocale()
    if (code == LocaleHelper.DEFAULT_LOCALE) return this

    val locale = Locale.forLanguageTag(code.replace('_', '-'))
    Locale.setDefault(locale)
    val config = Configuration(resources.configuration).apply {
        setLocale(locale)
        setLayoutDirection(locale)
    }
    return createConfigurationContext(config)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
