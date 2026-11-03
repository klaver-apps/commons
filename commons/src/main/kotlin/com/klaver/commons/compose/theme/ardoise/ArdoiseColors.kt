package com.klaver.commons.compose.theme.ardoise

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.klaver.commons.helpers.AccentRoles
import com.klaver.commons.helpers.ArdoiseColor
import com.klaver.commons.helpers.getArdoiseColor

/**
 * Les jetons de couleur d'Ardoise pour le thème courant (clair/sombre, standard/contrasté).
 * Les valeurs viennent des ressources ardoise_colors.xml : une seule source pour les vues et Compose.
 */
@Immutable
data class ArdoiseColors(
    val isDark: Boolean,
    val isHighContrast: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceHigh: Color,
    val surfaceEdge: Color,
    val bar: Color,
    val line: Color,
    val lineStrong: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val placeholder: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val onAccentSoft: Color,
    val inverseAccent: Color,
    val success: Color,
    val danger: Color,
    val onDanger: Color,
    val dangerSoft: Color,
    val onDangerSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val onWarningSoft: Color,
    val inverseSurface: Color,
    val inverseInk: Color,
    val scrim: Color,
) {
    /** Liens : alias de l'accent, toujours soulignés. */
    val link: Color get() = accent

    /** Fond d'un élément ou d'un texte sélectionné. */
    val selection: Color get() = accentSoft

    /** Anneau de focus clavier / D-pad. */
    val focus: Color get() = accent

    companion object {
        fun from(context: Context, isDark: Boolean, highContrast: Boolean, accent: AccentRoles): ArdoiseColors {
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
    }
}

val LocalArdoiseColors = staticCompositionLocalOf<ArdoiseColors> {
    error("ArdoiseColors absent : envelopper le contenu dans AppTheme")
}

/**
 * Le ColorScheme Material 3 complet d'Ardoise (mapping du README § Jetpack Compose mapping) :
 * surfaces, textes et statuts fixes, rôles d'accent du téléphone ou du choix de l'app.
 */
fun ardoiseColorScheme(colors: ArdoiseColors): ColorScheme {
    val base = if (colors.isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = colors.accent,
        onPrimary = colors.onAccent,
        primaryContainer = colors.accentSoft,
        onPrimaryContainer = colors.onAccentSoft,
        inversePrimary = colors.inverseAccent,
        secondary = colors.accent,
        onSecondary = colors.onAccent,
        secondaryContainer = colors.accentSoft,
        onSecondaryContainer = colors.onAccentSoft,
        tertiary = colors.accent,
        onTertiary = colors.onAccent,
        tertiaryContainer = colors.accentSoft,
        onTertiaryContainer = colors.onAccentSoft,
        background = colors.bg,
        onBackground = colors.ink,
        surface = colors.bg,
        onSurface = colors.ink,
        surfaceVariant = colors.surfaceHigh,
        onSurfaceVariant = colors.inkSecondary,
        surfaceTint = Color.Transparent,
        inverseSurface = colors.inverseSurface,
        inverseOnSurface = colors.inverseInk,
        error = colors.danger,
        onError = colors.onDanger,
        errorContainer = colors.dangerSoft,
        onErrorContainer = colors.onDangerSoft,
        outline = colors.lineStrong,
        outlineVariant = colors.line,
        scrim = colors.scrim,
        surfaceBright = colors.surfaceRaised,
        surfaceDim = colors.bg,
        surfaceContainerLowest = colors.bg,
        surfaceContainerLow = colors.surface,
        surfaceContainer = colors.surface,
        surfaceContainerHigh = colors.surfaceRaised,
        surfaceContainerHighest = colors.surfaceHigh,
    )
}
