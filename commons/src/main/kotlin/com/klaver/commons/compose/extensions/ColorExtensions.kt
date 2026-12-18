package com.klaver.commons.compose.extensions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.klaver.commons.compose.theme.ardoise.LocalArdoiseColors

/** Links take the accent color (and are always underlined, see LinkifyTextComponent). */
@Composable
@ReadOnlyComposable
fun linkColor(): Color = LocalArdoiseColors.current.link
