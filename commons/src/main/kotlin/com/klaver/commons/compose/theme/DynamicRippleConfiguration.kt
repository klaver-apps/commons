package com.klaver.commons.compose.theme

import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import com.klaver.commons.compose.theme.ardoise.ArdoiseState

/**
 * Material state layers drawn in the content color (ink, or on-accent on an accent background), at the state-hover /
 * pressed / focus / dragged opacities.
 */
@Composable
fun dynamicRippleConfiguration() =
    RippleConfiguration(rippleAlpha = ArdoiseState.rippleAlpha)
