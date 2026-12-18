package com.klaver.commons.compose.theme.ardoise

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * The Ardoise theme of the credits screen in an app without Commons (Weather, Purr): Figtree and the Ardoise type
 * scale, shapes and Material 3 mapping, with the [colors] of the app. Inside the app's own MaterialTheme:
 *
 *     CreditsTheme(ArdoiseColors.fromColorScheme(MaterialTheme.colorScheme, isDark = isSystemInDarkTheme())) { … }
 *
 * Apps using Commons don't need it: AppTheme / AppThemeSurface already provide all this.
 */
@Composable
fun CreditsTheme(colors: ArdoiseColors, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ardoiseColorScheme(colors),
        typography = ArdoiseTypography,
        shapes = ArdoiseShapes,
    ) {
        CompositionLocalProvider(LocalArdoiseColors provides colors, content = content)
    }
}
