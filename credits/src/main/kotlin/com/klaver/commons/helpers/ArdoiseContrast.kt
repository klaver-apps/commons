package com.klaver.commons.helpers

import android.app.UiModeManager
import android.content.Context
import android.os.Build

/**
 * Threshold of UiModeManager.getContrast() from which the high contrast themes apply: the "High" level of Android
 * (1.0). See [Ardoise.HIGH_CONTRAST_THRESHOLD] in Commons.
 */
const val ARDOISE_HIGH_CONTRAST_THRESHOLD = 1.0f

/** True when the phone asks for high contrast (dark-hc / light-hc themes of Ardoise). Always false before Android 14. */
fun Context.isHighContrastEnabled(): Boolean {
    // The contrast level exists since Android 14; :credits goes down to API 24 (apps without Commons).
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return false
    val uiModeManager = getSystemService(UiModeManager::class.java) ?: return false
    return uiModeManager.contrast >= ARDOISE_HIGH_CONTRAST_THRESHOLD
}
