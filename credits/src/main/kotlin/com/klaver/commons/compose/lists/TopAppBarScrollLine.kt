package com.klaver.commons.compose.lists

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme

/**
 * Ardoise : un trait `line` sous la barre une fois que le contenu passe dessous. Il apparaît avec la couleur `bar`
 * (même seuil que la couleur de TopAppBar sur [colorTransitionFraction]), invisible au repos.
 */
@Composable
fun TopAppBarScrollLine(colorTransitionFraction: Float, modifier: Modifier = Modifier) {
    val line = ArdoiseTheme.colors.line
    // same threshold as the container color of TopAppBar, which switches to `bar` past 0.01
    val visibility by animateFloatAsState(
        targetValue = if (colorTransitionFraction > 0.01f) 1f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "topAppBarScrollLine",
    )
    HorizontalDivider(
        modifier = modifier,
        thickness = ArdoiseSizes.line,
        color = line.copy(alpha = line.alpha * visibility),
    )
}
