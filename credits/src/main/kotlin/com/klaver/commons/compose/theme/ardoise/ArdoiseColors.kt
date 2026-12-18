package com.klaver.commons.compose.theme.ardoise

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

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

    /**
     * [from] (in Commons) builds the colors of the Ardoise themes from the resources of Commons; [fromColorScheme]
     * maps a Material 3 color scheme, for an app that doesn't use Commons.
     */
    companion object {
        /**
         * The Ardoise colors of an app that has its own Material 3 theme (Weather, Purr): surfaces, texts and lines
         * taken from [scheme], following the mapping of [ardoiseColorScheme] backwards.
         */
        fun fromColorScheme(scheme: ColorScheme, isDark: Boolean, isHighContrast: Boolean = false) = ArdoiseColors(
            isDark = isDark,
            isHighContrast = isHighContrast,
            bg = scheme.background,
            surface = scheme.surfaceContainer,
            surfaceRaised = scheme.surfaceContainerHigh,
            surfaceHigh = scheme.surfaceContainerHighest,
            surfaceEdge = scheme.outline,
            bar = scheme.surfaceContainer,
            line = scheme.outlineVariant,
            lineStrong = scheme.outline,
            ink = scheme.onBackground,
            inkSecondary = scheme.onSurfaceVariant,
            inkTertiary = scheme.onSurfaceVariant.copy(alpha = TERTIARY_ALPHA),
            placeholder = scheme.onSurfaceVariant.copy(alpha = TERTIARY_ALPHA),
            accent = scheme.primary,
            onAccent = scheme.onPrimary,
            accentSoft = scheme.primaryContainer,
            onAccentSoft = scheme.onPrimaryContainer,
            inverseAccent = scheme.inversePrimary,
            success = scheme.primary,
            danger = scheme.error,
            onDanger = scheme.onError,
            dangerSoft = scheme.errorContainer,
            onDangerSoft = scheme.onErrorContainer,
            warning = scheme.error,
            warningSoft = scheme.errorContainer,
            onWarningSoft = scheme.onErrorContainer,
            inverseSurface = scheme.inverseSurface,
            inverseInk = scheme.inverseOnSurface,
            scrim = scheme.scrim,
        )
    }
}

private const val TERTIARY_ALPHA = 0.7f

val LocalArdoiseColors = staticCompositionLocalOf<ArdoiseColors> {
    error("ArdoiseColors missing: wrap the content in AppTheme (Commons) or CreditsTheme")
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
