package com.klaver.commons.extensions

import android.app.Activity
import android.content.Context
import com.klaver.commons.R
import com.klaver.commons.helpers.accentChoice
import com.klaver.commons.helpers.isHighContrastEnabled

/**
 * Ardoise : un seul thème (jour/nuit via values-night). Les paramètres sont conservés pour ne pas casser
 * les apps, mais ne changent plus rien : la couleur d'accent vient de Réglages › Apparence ou du téléphone.
 */
@Suppress("UNUSED_PARAMETER")
fun Activity.getThemeId(color: Int = 0, showTransparentTop: Boolean = false) = R.style.AppTheme_Ardoise

/**
 * Applique au thème de [this] les surcouches Ardoise : contraste élevé si le téléphone le demande,
 * puis la couleur d'accent choisie. À appeler juste après setTheme(), avant setContentView().
 */
fun Context.applyArdoiseThemeOverlays() {
    val highContrast = isHighContrastEnabled()
    if (highContrast) {
        theme.applyStyle(R.style.ThemeOverlay_Ardoise_HighContrast, true)
    }

    val choice = accentChoice
    theme.applyStyle(if (highContrast) choice.themeOverlayHighContrast else choice.themeOverlay, true)
}
