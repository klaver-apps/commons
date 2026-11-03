package com.klaver.commons.compose.bottom_sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.klaver.commons.compose.alert_dialog.dialogContainerColor
import com.klaver.commons.compose.alert_dialog.dialogElevation
import com.klaver.commons.compose.theme.ardoise.ArdoiseSheetShape
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme
import com.klaver.commons.compose.theme.ardoise.ardoiseSurfaceEdge

/** Ardoise : coins hauts radius-xl (28dp). */
val bottomSheetDialogShape = ArdoiseSheetShape

/** Bord surface-edge en contraste élevé (aucun dans les thèmes standards). */
@Composable
@ReadOnlyComposable
fun Modifier.bottomSheetDialogBorder(): Modifier = ardoiseSurfaceEdge(bottomSheetDialogShape)

/** Espace sous le contenu d'une sheet : la barre gestuelle du système, plus le padding de sheet (space-5). */
@Composable
fun BottomSheetSpacerEdgeToEdge() {
    Spacer(
        modifier = Modifier
            .windowInsetsBottomHeight(WindowInsets.navigationBars)
            .padding(bottom = ArdoiseSpacing.sheet)
    )
}

@Composable
fun BottomSheetColumnDialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .bottomSheetDialogBorder(),
        shape = bottomSheetDialogShape,
        color = dialogContainerColor,
        tonalElevation = dialogElevation,
        shadowElevation = ArdoiseTheme.floatElevation,
    ) {
        Column(modifier = Modifier.background(dialogContainerColor)) {
            content()
        }
    }
}

@Composable
fun BottomSheetBoxDialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .bottomSheetDialogBorder(),
        shape = bottomSheetDialogShape,
        color = dialogContainerColor,
        tonalElevation = dialogElevation,
        shadowElevation = ArdoiseTheme.floatElevation,
    ) {
        Box(modifier = Modifier.background(dialogContainerColor)) {
            content()
        }
    }
}

@Composable
fun BottomSheetDialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable (backgroundColor: Color) -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .bottomSheetDialogBorder(),
        shape = bottomSheetDialogShape,
        color = dialogContainerColor,
        tonalElevation = dialogElevation,
        shadowElevation = ArdoiseTheme.floatElevation,
    ) {
        content(dialogContainerColor)
    }
}


