package com.klaver.commons.compose.lists

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import com.klaver.commons.compose.extensions.onEventValue
import com.klaver.commons.compose.system_ui_controller.rememberSystemUiController
import com.klaver.commons.compose.theme.SimpleTheme
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme
import com.klaver.commons.compose.theme.ardoise.readableWidth
import com.klaver.commons.compose.theme.isNotLitWell
import com.klaver.commons.extensions.getColoredMaterialStatusBarColor

@Composable
internal fun SystemUISettingsScaffoldStatusBarColor(scrolledColor: Color) {
    val systemUiController = rememberSystemUiController()
    DisposableEffect(systemUiController) {
        systemUiController.statusBarDarkContentEnabled = scrolledColor.isNotLitWell()
        onDispose { }
    }
}

@Composable
internal fun ScreenBoxSettingsScaffold(paddingValues: PaddingValues, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val layoutDirection = LocalLayoutDirection.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SimpleTheme.colorScheme.surface)
            .padding(
                top = paddingValues.calculateTopPadding(),
                start = paddingValues.calculateStartPadding(layoutDirection),
                end = paddingValues.calculateEndPadding(layoutDirection)
            )
    ) {
        // une colonne de lecture d'au plus 640dp, centrée sur grand écran
        Box(
            modifier = Modifier
                .readableWidth()
                .fillMaxHeight()
                .align(Alignment.TopCenter),
            content = content
        )
    }
}

/** Ardoise : la barre défilée prend le jeton `bar`, son contenu reste en ink. */
@Composable
internal fun statusBarAndContrastColor(context: Context): Pair<Int, Color> {
    val statusBarColor = onEventValue { context.getColoredMaterialStatusBarColor() }
    return Pair(statusBarColor, ArdoiseTheme.colors.ink)
}

@Composable
internal fun transitionFractionAndScrolledColor(
    scrollBehavior: TopAppBarScrollBehavior,
    contrastColor: Color,
    darkIcons: Boolean = true,
): Pair<Float, Color> {
    val systemUiController = rememberSystemUiController()
    val colorTransitionFraction = scrollBehavior.state.overlappedFraction
    val colors = ArdoiseTheme.colors
    systemUiController.setStatusBarColor(
        color = Color.Transparent,
        darkIcons = darkIcons && !colors.isDark
    )
    return Pair(colorTransitionFraction, contrastColor)
}
