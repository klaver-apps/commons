package com.klaver.commons.compose.alert_dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import kotlinx.coroutines.android.awaitFrame
import com.klaver.commons.compose.theme.SimpleTheme
import com.klaver.commons.compose.theme.ardoise.ArdoiseElevation
import com.klaver.commons.compose.theme.ardoise.ArdoiseShapes
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme
import com.klaver.commons.compose.theme.ardoise.ardoiseSurfaceEdge

/** Ardoise : dialogues, sheets et menus sur surface-raised (rôle surfaceContainerHigh). */
val dialogContainerColor
    @ReadOnlyComposable
    @Composable get() = SimpleTheme.colorScheme.surfaceContainerHigh

@Composable
@ReadOnlyComposable
fun Modifier.dialogBackgroundShapeAndBorder(): Modifier = this
    .fillMaxWidth()
    .background(dialogContainerColor, dialogShape)
    .dialogBorder()

/** Ardoise : radius-xl (28dp). */
val dialogShape = ArdoiseShapes.extraLarge

/** Pas de teinte tonale Material : la profondeur vient de la clarté des surfaces. */
val dialogElevation = ArdoiseElevation.none

val dialogTextColor @Composable @ReadOnlyComposable get() = SimpleTheme.colorScheme.onSurface

/** Bord surface-edge en contraste élevé (aucun dans les thèmes standards). */
@Composable
@ReadOnlyComposable
fun Modifier.dialogBorder(): Modifier = ardoiseSurfaceEdge(dialogShape)

@Composable
fun DialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .dialogBorder(),
        shape = dialogShape,
        color = dialogContainerColor,
        tonalElevation = dialogElevation,
        shadowElevation = ArdoiseTheme.floatElevation,
    ) {
        content()
    }
}

@Composable
fun ShowKeyboardWhenDialogIsOpenedAndRequestFocus(
    keyboardController: SoftwareKeyboardController? = LocalSoftwareKeyboardController.current,
    focusRequester: FocusRequester?
) {
    LaunchedEffect(Unit) {
        //await two frames to render the scrim and the dialog
        awaitFrame()
        awaitFrame()
        keyboardController?.show()
        focusRequester?.requestFocus()
    }
}
