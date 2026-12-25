package com.codenytra.amme.clueguard.features.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import clueguard.shared.generated.resources.*
import com.russhwolf.settings.Settings
import org.jetbrains.compose.resources.StringResource

/** Tells the platform which language to load resources in. */
expect fun applyPlatformLocale(code: String)

/** Changes the language and refreshes whatever the platform needs to refresh. */
@Composable
expect fun rememberLanguageSelector(): (String) -> Unit

/** Layout direction for the selected language. */
@Composable
expect fun localeLayoutDirection(code: String): LayoutDirection

object LocaleHelper {
    private const val KEY_LOCALE = "selected_locale"
    const val DEFAULT_LOCALE = "default"

    data class AppLanguage(
        val code: String,
        val name: StringResource,
        val nativeName: StringResource,
        val flag: String,
        val isRTL: Boolean = false
    )

    val supportedLanguages = listOf(
        AppLanguage(DEFAULT_LOCALE, Res.string.auto, Res.string.settings_language_system, "⚙️"),
        AppLanguage("ar", Res.string.language_ar, Res.string.native_ar, "🇸🇦", isRTL = true),
        AppLanguage("en", Res.string.language_en, Res.string.native_en, "🇬🇧"),
        AppLanguage("es", Res.string.language_es, Res.string.native_es, "🇪🇸"),
        AppLanguage("fr", Res.string.language_fr, Res.string.native_fr, "🇫🇷"),
        AppLanguage("de", Res.string.language_de, Res.string.native_de, "🇩🇪"),
        AppLanguage("it", Res.string.language_it, Res.string.native_it, "🇮🇹"),
        AppLanguage("ru", Res.string.language_ru, Res.string.native_ru, "🇷🇺"),
        AppLanguage("pt", Res.string.language_pt, Res.string.native_pt, "🇵🇹"),
        AppLanguage("tr", Res.string.language_tr, Res.string.native_tr, "🇹🇷"),
        AppLanguage("zh", Res.string.language_zh, Res.string.native_zh, "🇨🇳"),
        AppLanguage("ja", Res.string.language_ja, Res.string.native_ja, "🇯🇵"),
        AppLanguage("hi", Res.string.language_hi, Res.string.native_hi, "🇮🇳"),
    )

    private val settings: Settings by lazy { Settings() }

    var currentCode by mutableStateOf(getSavedLocale())
        private set

    fun getSavedLocale(): String = settings.getString(KEY_LOCALE, DEFAULT_LOCALE)

    fun applySavedLocale() = applyPlatformLocale(getSavedLocale())

    fun select(code: String) {
        settings.putString(KEY_LOCALE, code)
        applyPlatformLocale(code)
        currentCode = code
    }
}

/** Rebuilds the content when the language changes, so every text is reloaded. */
@Composable
fun LocalizedContent(content: @Composable () -> Unit) {
    val code = LocaleHelper.currentCode

    key(code) {
        CompositionLocalProvider(LocalLayoutDirection provides localeLayoutDirection(code)) {
            content()
        }
    }
}
