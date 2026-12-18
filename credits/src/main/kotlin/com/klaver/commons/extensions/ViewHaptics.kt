package com.klaver.commons.extensions

import android.view.HapticFeedbackConstants
import android.view.View

/** Haptic feedback of a switch, TOGGLE_ON or TOGGLE_OFF depending on the new state. */
fun View.performToggleHaptic(checked: Boolean) = performHapticFeedback(
    if (checked) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.TOGGLE_OFF
)
