package com.codenytra.amme.clueguard.features.appearance

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.russhwolf.settings.Settings

/** Holds the appearance choices as Compose state and persists every change. */
class AppearanceState(private val settings: Settings = Settings()) {

    private companion object {
        const val KEY_THEME = "appearance.theme"
        const val KEY_DYNAMIC = "appearance.dynamic_color"
        const val KEY_BLACK = "appearance.black_theme"
        const val KEY_SEED = "appearance.seed_color"
    }

    var themeMode by mutableStateOf(
        ThemeMode.entries.firstOrNull { it.name == settings.getStringOrNull(KEY_THEME) }
            ?: ThemeMode.SYSTEM
    )
        private set

    var dynamicColor by mutableStateOf(settings.getBoolean(KEY_DYNAMIC, false))
        private set

    var blackTheme by mutableStateOf(settings.getBoolean(KEY_BLACK, false))
        private set

    var seedColor by mutableStateOf(settings.getIntOrNull(KEY_SEED)?.let { Color(it) })
        private set

    fun updateThemeMode(mode: ThemeMode) {
        themeMode = mode
        settings.putString(KEY_THEME, mode.name)
    }

    fun updateDynamicColor(enabled: Boolean) {
        dynamicColor = enabled
        settings.putBoolean(KEY_DYNAMIC, enabled)
    }

    fun updateBlackTheme(enabled: Boolean) {
        blackTheme = enabled
        settings.putBoolean(KEY_BLACK, enabled)
    }

    fun updateSeedColor(color: Color?) {
        seedColor = color
        if (color == null) settings.remove(KEY_SEED) else settings.putInt(KEY_SEED, color.toArgb())
    }
}

val LocalAppearance = staticCompositionLocalOf<AppearanceState> {
    error("AppearanceState was not provided")
}