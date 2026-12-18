package com.klaver.commons.extensions

import android.app.Activity
import android.content.Context
import com.klaver.commons.R
import com.klaver.commons.helpers.accentChoice
import com.klaver.commons.helpers.isHighContrastEnabled

/**
 * A single theme (day/night through values-night). The parameters are kept so as not to break the apps, but no longer
 * change anything: the accent color comes from Settings › Appearance or from the phone.
 */
@Suppress("UNUSED_PARAMETER")
fun Activity.getThemeId(color: Int = 0, showTransparentTop: Boolean = false) = R.style.AppTheme_Ardoise

/**
 * Applies the theme overlays to the theme of [this]: high contrast if the phone asks for it, then the chosen accent
 * color. Call it right after setTheme(), before setContentView().
 */
fun Context.applyArdoiseThemeOverlays() {
    val highContrast = isHighContrastEnabled()
    if (highContrast) {
        theme.applyStyle(R.style.ThemeOverlay_Ardoise_HighContrast, true)
    }

    val choice = accentChoice
    theme.applyStyle(if (highContrast) choice.themeOverlayHighContrast else choice.themeOverlay, true)
}
