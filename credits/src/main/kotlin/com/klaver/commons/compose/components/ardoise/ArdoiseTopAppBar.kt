package com.klaver.commons.compose.components.ardoise

import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme

/**
 * Top bar colors: bg background at rest, `bar` when the content scrolls under it; title and icons in ink, never the
 * accent.
 */
@Composable
fun ardoiseTopAppBarColors(): TopAppBarColors {
    val colors = ArdoiseTheme.colors
    return TopAppBarDefaults.topAppBarColors(
        containerColor = colors.bg,
        scrolledContainerColor = colors.bar,
        navigationIconContentColor = colors.ink,
        titleContentColor = colors.ink,
        actionIconContentColor = colors.ink,
    )
}
