package com.codenytra.amme.clueguard.features.appearance

import androidx.compose.runtime.Composable

/** Connects the stateless screen to the saved state. Use this in navigation. */
@Composable
fun AppearanceRoute(onNavigateBack: () -> Unit) {
    val appearance = LocalAppearance.current

    AppearanceScreen(
        themeMode = appearance.themeMode,
        dynamicColor = appearance.dynamicColor,
        blackTheme = appearance.blackTheme,
        seedColor = appearance.seedColor,
        onThemeModeChange = appearance::updateThemeMode,
        onDynamicColorChange = appearance::updateDynamicColor,
        onBlackThemeChange = appearance::updateBlackTheme,
        onSeedColorChange = appearance::updateSeedColor,
        onNavigateBack = onNavigateBack
    )
}