package com.klaver.commons.helpers

import android.app.UiModeManager
import android.content.Context

/**
 * Threshold of UiModeManager.getContrast() from which the high contrast themes apply: the "High" level of Android
 * (1.0). See [Ardoise.HIGH_CONTRAST_THRESHOLD] in Commons.
 */
const val ARDOISE_HIGH_CONTRAST_THRESHOLD = 1.0f

/** True when the phone asks for high contrast (dark-hc / light-hc themes of Ardoise). */
fun Context.isHighContrastEnabled(): Boolean {
    val uiModeManager = getSystemService(UiModeManager::class.java) ?: return false
    return uiModeManager.contrast >= ARDOISE_HIGH_CONTRAST_THRESHOLD
}
