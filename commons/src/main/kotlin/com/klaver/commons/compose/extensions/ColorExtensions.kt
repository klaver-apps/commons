package com.klaver.commons.compose.extensions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.klaver.commons.compose.theme.ardoise.LocalArdoiseColors

/** Ardoise : les liens prennent l'accent (et sont toujours soulignés, voir LinkifyTextComponent). */
@Composable
@ReadOnlyComposable
fun linkColor(): Color = LocalArdoiseColors.current.link
