package com.klaver.commons.compose.theme.ardoise

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.dp

/*
 * Non-color tokens, mirroring the ardoise_dimens.xml, ardoise_integers.xml and res/interpolator/ardoise_*.xml
 * resources used by the views.
 */

/** Spacing, 4dp grid. */
@Immutable
object ArdoiseSpacing {
    val s1 = 4.dp
    val s2 = 8.dp
    val s3 = 12.dp
    val s4 = 16.dp
    val s5 = 20.dp
    val s6 = 24.dp
    val s8 = 32.dp
    val s10 = 40.dp

    /** Left/right screen margin. */
    val screen = s4

    /** Padding of sheets and dialogs. */
    val sheet = s5

    /** Between two list groups or two sections. */
    val betweenGroups = s6

    /** Bottom margin of content that scrolls under a floating bar. */
    val floatingBarClearance = 104.dp

    /** Maximum width of a reading column, of a sheet. */
    val readingMaxWidth = 640.dp
}

/** Fixed sizes of the controls. */
@Immutable
object ArdoiseSizes {
    val touchMin = 48.dp
    val controlLg = 52.dp
    val controlMd = 40.dp
    val controlSm = 32.dp
    val rowMin = 56.dp
    val rowMinTwoLine = 72.dp
    val topBar = 64.dp
    val navBar = 80.dp
    val icon = 24.dp
    val iconSmall = 20.dp
    val iconEmpty = 48.dp
    val leadTile = 32.dp
    val avatar = 40.dp
    val fab = 56.dp
    val accentSwatch = 44.dp
    val navIndicatorWidth = 64.dp
    val navIndicatorHeight = 32.dp
    val checkbox = 18.dp
    val line = 1.dp
    val controlBorder = 2.dp
    val focusRingGap = 2.dp
    val focusRing = 2.dp
    val focusRingHighContrast = 3.dp
    val blur = 20.dp
    val menuMinWidth = 200.dp
    val menuMaxWidth = 280.dp
}

/** Rayons. */
@Immutable
object ArdoiseRadius {
    val sm = 8.dp
    val md = 14.dp
    val lg = 20.dp
    val xl = 28.dp
    val checkbox = 4.dp
}

/** Material 3 shapes of the design tokens. */
val ArdoiseShapes = Shapes(
    extraSmall = RoundedCornerShape(ArdoiseRadius.sm),
    small = RoundedCornerShape(ArdoiseRadius.sm),
    medium = RoundedCornerShape(ArdoiseRadius.md),
    large = RoundedCornerShape(ArdoiseRadius.lg),
    extraLarge = RoundedCornerShape(ArdoiseRadius.xl),
)

/** Pill (radius-full): buttons, switches, search, navigation indicator, avatars. */
val ArdoisePillShape = CircleShape

/** Top corners of a bottom sheet (radius-xl). */
val ArdoiseSheetShape = RoundedCornerShape(
    topStart = CornerSize(ArdoiseRadius.xl), topEnd = CornerSize(ArdoiseRadius.xl),
    bottomEnd = CornerSize(0.dp), bottomStart = CornerSize(0.dp),
)

/** Floating shadow: only a soft shadow in light, almost none in dark, none in high contrast. */
@Immutable
object ArdoiseElevation {
    val floatLight = 6.dp
    val floatDark = 2.dp
    val none = 0.dp
}

/** Material state layers, drawn in ink (or on-accent on an accent background). */
@Immutable
object ArdoiseState {
    const val HOVER = 0.08f
    const val PRESSED = 0.12f
    const val FOCUS = 0.10f
    const val DRAGGED = 0.16f
    const val DISABLED = 0.38f

    val rippleAlpha = RippleAlpha(
        draggedAlpha = DRAGGED,
        focusedAlpha = FOCUS,
        hoveredAlpha = HOVER,
        pressedAlpha = PRESSED,
    )
}

/** Motion: 150 / 250 / 300 ms, nothing longer; standard, enter and exit curves. */
@Immutable
object ArdoiseMotion {
    const val STATE_MS = 150
    const val CONTROL_MS = 250
    const val SCREEN_MS = 300

    private const val STANDARD_X1 = 0.2f
    private const val DECELERATE_X1 = 0.05f
    private const val DECELERATE_Y1 = 0.7f
    private const val DECELERATE_X2 = 0.1f
    private const val ACCELERATE_X1 = 0.3f
    private const val ACCELERATE_X2 = 0.8f
    private const val ACCELERATE_Y2 = 0.15f

    /** cubic-bezier(0.2, 0, 0, 1): what moves on screen. */
    val Standard = CubicBezierEasing(STANDARD_X1, 0f, 0f, 1f)

    /** cubic-bezier(0.05, 0.7, 0.1, 1): what enters. */
    val Decelerate = CubicBezierEasing(DECELERATE_X1, DECELERATE_Y1, DECELERATE_X2, 1f)

    /** cubic-bezier(0.3, 0, 0.8, 0.15): what exits. */
    val Accelerate = CubicBezierEasing(ACCELERATE_X1, 0f, ACCELERATE_X2, ACCELERATE_Y2)
}
