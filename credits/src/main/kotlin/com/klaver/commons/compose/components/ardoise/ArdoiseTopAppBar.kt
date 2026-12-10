package com.klaver.commons.compose.components.ardoise

import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme

/**
 * Couleurs de la barre du haut Ardoise : fond bg au repos, `bar` quand le contenu défile dessous ;
 * titre et icônes en ink, jamais l'accent.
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
