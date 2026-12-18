package com.klaver.commons.compose.theme.ardoise

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.klaver.commons.helpers.AccentRoles
import com.klaver.commons.helpers.ArdoiseColor
import com.klaver.commons.helpers.getArdoiseColor

/**
 * The design-token colors of the current theme from the resources of Commons (ardoise_colors.xml: one source for the
 * views and Compose). [ArdoiseColors] itself is in the :credits module.
 */
fun ArdoiseColors.Companion.from(context: Context, isDark: Boolean, highContrast: Boolean, accent: AccentRoles): ArdoiseColors {
    fun token(token: ArdoiseColor) = Color(context.getArdoiseColor(token, highContrast))
    return ArdoiseColors(
        isDark = isDark,
        isHighContrast = highContrast,
        bg = token(ArdoiseColor.BG),
        surface = token(ArdoiseColor.SURFACE),
        surfaceRaised = token(ArdoiseColor.SURFACE_RAISED),
        surfaceHigh = token(ArdoiseColor.SURFACE_HIGH),
        surfaceEdge = token(ArdoiseColor.SURFACE_EDGE),
        bar = token(ArdoiseColor.BAR),
        line = token(ArdoiseColor.LINE),
        lineStrong = token(ArdoiseColor.LINE_STRONG),
        ink = token(ArdoiseColor.INK),
        inkSecondary = token(ArdoiseColor.INK_SECONDARY),
        inkTertiary = token(ArdoiseColor.INK_TERTIARY),
        placeholder = token(ArdoiseColor.PLACEHOLDER),
        accent = Color(accent.accent),
        onAccent = Color(accent.onAccent),
        accentSoft = Color(accent.accentSoft),
        onAccentSoft = Color(accent.onAccentSoft),
        inverseAccent = Color(accent.inverseAccent),
        success = token(ArdoiseColor.SUCCESS),
        danger = token(ArdoiseColor.DANGER),
        onDanger = token(ArdoiseColor.ON_DANGER),
        dangerSoft = token(ArdoiseColor.DANGER_SOFT),
        onDangerSoft = token(ArdoiseColor.ON_DANGER_SOFT),
        warning = token(ArdoiseColor.WARNING),
        warningSoft = token(ArdoiseColor.WARNING_SOFT),
        onWarningSoft = token(ArdoiseColor.ON_WARNING_SOFT),
        inverseSurface = token(ArdoiseColor.INVERSE_SURFACE),
        inverseInk = token(ArdoiseColor.INVERSE_INK),
        scrim = token(ArdoiseColor.SCRIM),
    )
}
