package com.klaver.commons.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.toUpperCase
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.compose.theme.SimpleTheme

/**
 * Titre de section des réglages : caption en capitales, ink-secondary (jamais l'accent), annoncé comme titre.
 * Il passe à la ligne au lieu d'être tronqué quand le texte grossit.
 */
@Composable
fun SettingsTitleTextComponent(
    modifier: Modifier = Modifier,
    text: String,
    color: Color = SimpleTheme.colorScheme.onSurfaceVariant,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    Box(modifier = Modifier.padding(top = ArdoiseSpacing.s6)) {
        Text(
            text = text.toUpperCase(Locale.current),
            modifier = modifier.semantics { heading() },
            color = color,
            style = SimpleTheme.typography.labelSmall,
            maxLines = maxLines,
            overflow = overflow
        )
    }
}

@MyDevices
@Composable
private fun SettingsTitleTextComponentPreview() = AppThemeSurface {
    SettingsTitleTextComponent(text = "Color customization")
}
