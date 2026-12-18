package com.klaver.commons.compose.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.klaver.commons.compose.extensions.TransparentSystemBars
import com.klaver.commons.compose.theme.model.Theme
import com.klaver.commons.compose.theme.model.Theme.Companion.systemDefaultMaterialYou

/**
 * The Ardoise theme of an app in Compose. [systemBars]: the theme makes the system bars transparent,
 * their icons following the theme; `false` for a Compose part embedded in a screen of Views that
 * colors its bars itself (the editor of a note of Notes, whose bars follow the color of the note).
 * [dark]: `true` for a screen that is always dark, whatever the theme of the phone (the camera of a
 * scanner), `false` for one always light; `null` (default) follows the phone.
 */
@Composable
fun AppTheme(
    systemBars: Boolean = true,
    dark: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current

    val context = LocalContext.current
    val materialYouTheme = systemDefaultMaterialYou()
    var currentTheme: Theme by remember {
        mutableStateOf(
            if (view.isInEditMode) materialYouTheme else getTheme(
                context = context,
                materialYouTheme = materialYouTheme
            )
        )
    }
    LifecycleEventEffect(event = Lifecycle.Event.ON_START) {
        if (!view.isInEditMode) {
            currentTheme = getTheme(context = context, materialYouTheme = materialYouTheme)
        }
    }
    if (systemBars) TransparentSystemBars(darkIcons = !(dark ?: isSystemInDarkTheme()))
    Theme(theme = currentTheme, dark = dark) {
        content()
    }
}

@Composable
fun AppThemeSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AppTheme {
        Surface(modifier = modifier.fillMaxSize()) {
            content()
        }
    }
}
