package com.codenytra.amme.clueguard.features.appearance

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.codenytra.amme.clueguard.ui.theme.ClueGuardAppTheme
import com.materialkolor.rememberDynamicColorScheme

/**
 * Colors come from the app theme file by default. A wallpaper or palette choice
 * replaces them, and clearing the choice brings the theme file colors back.
 */
@Composable
fun AppearanceTheme(content: @Composable () -> Unit) {
    val appearance = LocalAppearance.current

    val isDark = when (appearance.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    ClueGuardAppTheme(darkTheme = isDark) {
        val seed = appearance.seedColor
        val wallpaper = if (appearance.dynamicColor) wallpaperColorScheme(isDark) else null

        var scheme: ColorScheme = when {
            wallpaper != null -> wallpaper
            seed != null -> rememberDynamicColorScheme(seedColor = seed, isDark = isDark)
            else -> MaterialTheme.colorScheme // from the theme file
        }
        if (isDark && appearance.blackTheme) {
            scheme = scheme.copy(background = Color.Black, surface = Color.Black)
        }

        MaterialTheme(colorScheme = scheme, content = content)
    }
}