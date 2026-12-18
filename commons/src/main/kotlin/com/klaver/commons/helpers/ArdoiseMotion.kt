package com.klaver.commons.helpers

import android.view.animation.Interpolator
import android.view.animation.PathInterpolator

/** Motion: durations and easing curves shared by the animations of the apps. */
object ArdoiseMotion {
    /** Changement d'écran ou d'onglet, feuille : jamais plus long. */
    const val SCREEN_CHANGE_MS = 300L

    /** Courbe de ce qui se déplace à l'écran, `cubic-bezier(0.2, 0, 0, 1)`. */
    fun emphasized(): Interpolator = PathInterpolator(EMPHASIZED_X1, 0f, 0f, 1f)

    private const val EMPHASIZED_X1 = 0.2f
}
