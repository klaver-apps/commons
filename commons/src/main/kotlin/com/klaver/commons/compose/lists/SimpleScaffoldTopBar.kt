package com.klaver.commons.compose.lists

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.klaver.commons.R
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.extensions.rememberMutableInteractionSource
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.compose.theme.SimpleTheme
import com.klaver.commons.compose.components.ardoise.ardoiseTopAppBarColors
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme

@Composable
fun SimpleScaffoldTopBar(
    modifier: Modifier = Modifier,
    title: String,
    scrolledColor: Color,
    navigationIconInteractionSource: MutableInteractionSource = rememberMutableInteractionSource(),
    scrollBehavior: TopAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState()),
    statusBarColor: Int,
    colorTransitionFraction: Float,
    contrastColor: Color,
    goBack: () -> Unit,
) {
    Column(modifier = modifier) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    modifier = Modifier.fillMaxWidth(),
                    color = scrolledColor,
                    // Ardoise : « title » (24sp, 650), le titre d'un écran secondaire
                    style = SimpleTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                SimpleNavigationIcon(
                    goBack = goBack,
                    navigationIconInteractionSource = navigationIconInteractionSource,
                    iconColor = scrolledColor
                )
            },
            scrollBehavior = scrollBehavior,
            colors = simpleTopAppBarColors(statusBarColor, colorTransitionFraction, contrastColor),
            modifier = Modifier.topAppBarPaddings(),
            windowInsets = topAppBarInsets()
        )
        TopAppBarScrollLine(colorTransitionFraction)
    }
}

@Composable
fun SimpleScaffoldTopBar(
    modifier: Modifier = Modifier,
    title: @Composable (scrolledColor: Color) -> Unit,
    scrolledColor: Color,
    navigationIconInteractionSource: MutableInteractionSource = rememberMutableInteractionSource(),
    scrollBehavior: TopAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState()),
    statusBarColor: Int,
    colorTransitionFraction: Float,
    contrastColor: Color,
    goBack: () -> Unit,
) {
    Column(modifier = modifier) {
        TopAppBar(
            title = {
                title(scrolledColor)
            },
            navigationIcon = {
                SimpleNavigationIcon(
                    goBack = goBack,
                    navigationIconInteractionSource = navigationIconInteractionSource,
                    iconColor = scrolledColor
                )
            },
            scrollBehavior = scrollBehavior,
            colors = simpleTopAppBarColors(statusBarColor, colorTransitionFraction, contrastColor),
            modifier = Modifier.topAppBarPaddings(),
            windowInsets = topAppBarInsets()
        )
        TopAppBarScrollLine(colorTransitionFraction)
    }
}

@Composable
fun SimpleScaffoldTopBar(
    modifier: Modifier = Modifier,
    title: @Composable (scrolledColor: Color) -> Unit,
    actions: @Composable RowScope.() -> Unit,
    scrolledColor: Color,
    navigationIconInteractionSource: MutableInteractionSource = rememberMutableInteractionSource(),
    scrollBehavior: TopAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState()),
    statusBarColor: Int,
    colorTransitionFraction: Float,
    contrastColor: Color,
    goBack: () -> Unit,
) {
    Column(modifier = modifier) {
        TopAppBar(
            title = {
                title(scrolledColor)
            },
            navigationIcon = {
                SimpleNavigationIcon(
                    goBack = goBack,
                    navigationIconInteractionSource = navigationIconInteractionSource,
                    iconColor = scrolledColor
                )
            },
            actions = actions,
            scrollBehavior = scrollBehavior,
            colors = simpleTopAppBarColors(statusBarColor, colorTransitionFraction, contrastColor),
            modifier = Modifier.topAppBarPaddings(),
            windowInsets = topAppBarInsets()
        )
        TopAppBarScrollLine(colorTransitionFraction)
    }
}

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

/** Ardoise : fond bg au repos, `bar` une fois défilé, titre et icônes en ink (jamais l'accent). */
@Suppress("UNUSED_PARAMETER")
@Composable
fun simpleTopAppBarColors(
    statusBarColor: Int,
    colorTransitionFraction: Float,
    contrastColor: Color
) = ardoiseTopAppBarColors()

@Composable
fun topAppBarInsets() = TopAppBarDefaults.windowInsets.exclude(WindowInsets.navigationBars)

@Composable
fun Modifier.topAppBarPaddings(
    paddingValues: PaddingValues = WindowInsets.navigationBars.asPaddingValues()
): Modifier {
    val layoutDirection = LocalLayoutDirection.current
    return padding(
        top = paddingValues.calculateTopPadding(),
        start = paddingValues.calculateStartPadding(layoutDirection),
        end = paddingValues.calculateEndPadding(layoutDirection)
    )
}

/** Bouton retour : icône arrow_back d'Ardoise (retournée en droite-à-gauche), zone tactile de 48dp. */
@Composable
fun SimpleNavigationIcon(
    modifier: Modifier = Modifier,
    navigationIconInteractionSource: MutableInteractionSource = rememberMutableInteractionSource(),
    goBack: () -> Unit,
    iconColor: Color? = null
) {
    IconButton(
        onClick = goBack,
        modifier = modifier,
        interactionSource = navigationIconInteractionSource,
    ) {
        SimpleBackIcon(iconColor)
    }
}

@Composable
fun SimpleBackIcon(iconColor: Color?) {
    Icon(
        painter = painterResource(R.drawable.ardoise_ic_arrow_back),
        contentDescription = stringResource(id = R.string.back),
        tint = iconColor ?: ArdoiseTheme.colors.ink,
        modifier = Modifier.size(ArdoiseSizes.icon)
    )
}

@Composable
@MyDevices
private fun SimpleScaffoldTopBarPreview() {
    AppThemeSurface {
        SimpleScaffoldTopBar(
            title = "SettingsScaffoldTopBar",
            scrolledColor = Color.Black,
            navigationIconInteractionSource = rememberMutableInteractionSource(),
            goBack = {},
            statusBarColor = Color.Magenta.toArgb(),
            colorTransitionFraction = 1.0f,
            contrastColor = Color.White
        )
    }
}
