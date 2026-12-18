package com.klaver.commons.compose.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.compose.theme.SimpleTheme
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing

/** Séparateur Ardoise : 1dp en `line` (outlineVariant), en retrait de la marge d'une ligne (space-4). */
@Composable
fun SettingsHorizontalDivider(
    modifier: Modifier = Modifier,
    color: Color = SimpleTheme.colorScheme.outlineVariant,
    thickness: Dp = ArdoiseSizes.line,
) {
    HorizontalDivider(modifier = modifier.padding(start = ArdoiseSpacing.s4), color = color, thickness = thickness)
}


@Composable
@MyDevices
private fun SettingsHorizontalDividerPreview() {
    AppThemeSurface {
        SettingsHorizontalDivider()
    }
}
