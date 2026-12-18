package com.klaver.commons.compose.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.klaver.commons.compose.theme.ardoise.LocalArdoiseColors

/** Contenu désactivé : jeton ink-tertiary. */
@get:ReadOnlyComposable
val disabledTextColor @Composable get() = LocalArdoiseColors.current.inkTertiary

/** Texte secondaire (sous-titres, métadonnées) : jeton ink-secondary. */
@get:ReadOnlyComposable
val textSubTitleColor
    @Composable get() = LocalArdoiseColors.current.inkSecondary

/** Icônes d'action : jeton ink. */
@get:ReadOnlyComposable
val iconsColor
    @Composable get() = LocalArdoiseColors.current.ink

@Composable
@ReadOnlyComposable
fun preferenceValueColor(isEnabled: Boolean) =
    if (isEnabled) LocalArdoiseColors.current.inkSecondary else disabledTextColor

@Composable
@ReadOnlyComposable
fun preferenceLabelColor(isEnabled: Boolean) = if (isEnabled) LocalArdoiseColors.current.ink else disabledTextColor

fun Color.isLitWell(threshold: Float = LUMINANCE_THRESHOLD) = luminance() > threshold

fun Color.isNotLitWell(threshold: Float = LUMINANCE_THRESHOLD) = luminance() < threshold
