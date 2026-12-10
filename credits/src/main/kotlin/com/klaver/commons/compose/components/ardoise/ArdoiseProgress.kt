package com.klaver.commons.compose.components.ardoise

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme

/** Épaisseurs de trait des indicateurs de progression Ardoise. */
object ArdoiseProgressDefaults {
    val stroke = 3.dp
    val smallStroke = 2.5.dp
    val linearHeight = 4.dp
}

/**
 * Indicateur de progression : circulaire (24dp, 20 dans un bouton) ou linéaire (4dp), déterminé si
 * [progress] est fourni. [label] dit à TalkBack ce qui charge. Le linéaire est l'accent posé sur sa
 * piste, comme `.ar-progress-linear` d'Ardoise : sans l'écart ni le point d'arrêt de Material 3.
 */
@Composable
fun ArdoiseProgressIndicator(
    label: String,
    modifier: Modifier = Modifier,
    linear: Boolean = false,
    progress: (() -> Float)? = null,
) {
    val colors = ArdoiseTheme.colors
    val semanticsModifier = modifier.semantics { contentDescription = label }
    when {
        linear && progress != null -> LinearProgressIndicator(
            progress = progress,
            modifier = semanticsModifier
                .fillMaxWidth()
                .height(ArdoiseProgressDefaults.linearHeight),
            color = colors.accent, trackColor = colors.surfaceHigh,
            gapSize = 0.dp, drawStopIndicator = {},
        )

        linear -> LinearProgressIndicator(
            modifier = semanticsModifier
                .fillMaxWidth()
                .height(ArdoiseProgressDefaults.linearHeight),
            color = colors.accent, trackColor = colors.surfaceHigh,
            gapSize = 0.dp,
        )

        progress != null -> CircularProgressIndicator(
            progress = progress,
            modifier = semanticsModifier.size(ArdoiseSizes.icon),
            color = colors.accent, trackColor = colors.surfaceHigh, strokeWidth = ArdoiseProgressDefaults.stroke,
        )

        else -> CircularProgressIndicator(
            modifier = semanticsModifier.size(ArdoiseSizes.icon),
            color = colors.accent, strokeWidth = ArdoiseProgressDefaults.stroke,
        )
    }
}
