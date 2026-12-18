package com.klaver.commons.compose.theme

import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import com.klaver.commons.compose.theme.ardoise.ArdoiseState

/**
 * Ardoise : calques d'état Material posés dans la couleur du contenu (ink, ou on-accent sur un fond accent),
 * aux opacités state-hover / pressed / focus / dragged.
 */
@Composable
fun dynamicRippleConfiguration() =
    RippleConfiguration(rippleAlpha = ArdoiseState.rippleAlpha)
