package com.codenytra.amme.clueguard.features.appearance

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/** Material You colors, or null when the platform does not provide them. */
@Composable
expect fun wallpaperColorScheme(isDark: Boolean): ColorScheme?