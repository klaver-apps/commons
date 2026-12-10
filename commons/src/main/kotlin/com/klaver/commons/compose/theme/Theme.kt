package com.klaver.commons.compose.theme

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.klaver.commons.compose.extensions.config
import com.klaver.commons.compose.theme.ardoise.ArdoiseColors
import com.klaver.commons.compose.theme.ardoise.ArdoiseShapes
import com.klaver.commons.compose.theme.ardoise.ArdoiseTypography
import com.klaver.commons.compose.theme.ardoise.LocalArdoiseColors
import com.klaver.commons.compose.theme.ardoise.LocalReduceMotion
import com.klaver.commons.compose.theme.ardoise.ardoiseColorScheme
import com.klaver.commons.compose.theme.ardoise.from
import com.klaver.commons.compose.theme.ardoise.rememberHighContrast
import com.klaver.commons.compose.theme.ardoise.rememberReduceMotion
import com.klaver.commons.compose.theme.model.Theme
import com.klaver.commons.compose.theme.model.Theme.Companion.systemDefaultMaterialYou
import com.klaver.commons.extensions.getSharedPrefs
import com.klaver.commons.helpers.ACCENT_CHOICE
import com.klaver.commons.helpers.AccentChoice
import com.klaver.commons.helpers.BaseConfig
import com.klaver.commons.helpers.isNightMode

/**
 * Thème Compose Ardoise : quatre schémas (sombre, clair et leurs versions contrastées), surfaces, textes et
 * statuts fixes ; seuls les rôles d'accent suivent le téléphone ou le choix fait dans Réglages › Apparence.
 */
@Composable
internal fun Theme(
    theme: Theme = systemDefaultMaterialYou(),
    dark: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val baseContext = LocalContext.current
    val baseConfig = remember { baseContext.config }
    val isDark = dark ?: isSystemInDarkTheme()
    // Les couleurs se lisent dans les ressources du thème demandé : un contexte de nuit (ou de jour) quand [dark] l'impose
    val context = remember(baseContext, isDark) { baseContext.withNightMode(isDark) }
    val highContrast = rememberHighContrast()
    val reduceMotion = rememberReduceMotion()
    val accentChoice = rememberAccentChoice(baseConfig, theme)

    val colors = remember(isDark, highContrast, accentChoice, context) {
        ArdoiseColors.from(context, isDark, highContrast, accentChoice.roles(context, highContrast))
    }

    SideEffect {
        if (!view.isInEditMode) {
            updateRecentsAppIcon(baseConfig, baseContext)
        }
    }

    MaterialTheme(
        colorScheme = ardoiseColorScheme(colors),
        typography = ArdoiseTypography,
        shapes = ArdoiseShapes,
        content = {
            CompositionLocalProvider(
                LocalArdoiseColors provides colors,
                LocalReduceMotion provides reduceMotion,
                LocalRippleConfiguration provides dynamicRippleConfiguration(),
                LocalTheme provides theme,
                LocalDimensions provides CommonDimensions
            ) {
                content()
            }
        },
    )
}

/**
 * The accent chosen in Settings › Appearance, observed: a new choice recolors the screen in place, without recreating
 * it (the Appearance screen itself, and the Compose screens hidden below it). Also read again when [theme] changes
 * (AppTheme renews it on each ON_START).
 */
@Composable
private fun rememberAccentChoice(baseConfig: BaseConfig, theme: Theme): AccentChoice {
    val view = LocalView.current
    if (view.isInEditMode) return AccentChoice.fromId(0)

    val accentChoice = remember(theme) { mutableStateOf(AccentChoice.fromId(baseConfig.accentChoice)) }
    DisposableEffect(baseConfig, accentChoice) {
        val prefs = baseConfig.context.getSharedPrefs()
        // SharedPreferences only keep a weak reference to their listeners: this one lives as long as the effect
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == ACCENT_CHOICE || key == null) {
                accentChoice.value = AccentChoice.fromId(baseConfig.accentChoice)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return accentChoice.value
}

/** Ce contexte, ou une copie dans le mode nuit [night] quand le sien est l'autre. */
private fun Context.withNightMode(night: Boolean): Context {
    if (isNightMode() == night) return this
    val configuration = Configuration(resources.configuration)
    configuration.uiMode = (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
        if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
    return createConfigurationContext(configuration)
}

val LocalTheme: ProvidableCompositionLocal<Theme> =
    staticCompositionLocalOf { Theme.Custom(1, 1, 1, 1) }
