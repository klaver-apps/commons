package com.klaver.commons.helpers

import android.annotation.SuppressLint
import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.annotation.StyleRes
import com.google.android.material.color.utilities.Hct
import com.google.android.material.color.utilities.MaterialDynamicColors
import com.google.android.material.color.utilities.SchemeTonalSpot
import com.klaver.commons.R
import com.klaver.commons.extensions.baseConfig

/**
 * Ardoise, le design system des apps Klaver : jetons de couleur partagés par les vues et Compose.
 *
 * Les surfaces, textes et statuts sont fixes (clair / sombre via values-night, plus une variante
 * contraste élevé). Seuls les rôles d'accent suivent le téléphone (Material You) ou le choix fait
 * dans Réglages › Apparence (voir [AccentChoice]).
 */
enum class ArdoiseColor(@ColorRes val standard: Int, @ColorRes val highContrast: Int) {
    BG(R.color.ardoise_bg, R.color.ardoise_bg_hc),
    SURFACE(R.color.ardoise_surface, R.color.ardoise_surface_hc),
    SURFACE_RAISED(R.color.ardoise_surface_raised, R.color.ardoise_surface_raised_hc),
    SURFACE_HIGH(R.color.ardoise_surface_high, R.color.ardoise_surface_high_hc),
    SURFACE_EDGE(R.color.ardoise_surface_edge, R.color.ardoise_surface_edge_hc),
    BAR(R.color.ardoise_bar, R.color.ardoise_bar_hc),
    LINE(R.color.ardoise_line, R.color.ardoise_line_hc),
    LINE_STRONG(R.color.ardoise_line_strong, R.color.ardoise_line_strong_hc),
    INK(R.color.ardoise_ink, R.color.ardoise_ink_hc),
    INK_SECONDARY(R.color.ardoise_ink_secondary, R.color.ardoise_ink_secondary_hc),
    INK_TERTIARY(R.color.ardoise_ink_tertiary, R.color.ardoise_ink_tertiary_hc),
    PLACEHOLDER(R.color.ardoise_placeholder, R.color.ardoise_placeholder_hc),
    SUCCESS(R.color.ardoise_success, R.color.ardoise_success_hc),
    DANGER(R.color.ardoise_danger, R.color.ardoise_danger_hc),
    ON_DANGER(R.color.ardoise_on_danger, R.color.ardoise_on_danger_hc),
    DANGER_SOFT(R.color.ardoise_danger_soft, R.color.ardoise_danger_soft_hc),
    ON_DANGER_SOFT(R.color.ardoise_on_danger_soft, R.color.ardoise_on_danger_soft_hc),
    WARNING(R.color.ardoise_warning, R.color.ardoise_warning_hc),
    WARNING_SOFT(R.color.ardoise_warning_soft, R.color.ardoise_warning_soft_hc),
    ON_WARNING_SOFT(R.color.ardoise_on_warning_soft, R.color.ardoise_on_warning_soft_hc),
    INVERSE_SURFACE(R.color.ardoise_inverse_surface, R.color.ardoise_inverse_surface_hc),
    INVERSE_INK(R.color.ardoise_inverse_ink, R.color.ardoise_inverse_ink_hc),
    SCRIM(R.color.ardoise_scrim, R.color.ardoise_scrim_hc),
    STATE_PRESSED(R.color.ardoise_state_pressed, R.color.ardoise_state_pressed_hc),
}

/** Les rôles d'accent d'Ardoise, déjà résolus pour le thème (clair/sombre) et le contraste courants. */
data class AccentRoles(
    @ColorInt val accent: Int,
    @ColorInt val onAccent: Int,
    @ColorInt val accentSoft: Int,
    @ColorInt val onAccentSoft: Int,
    @ColorInt val inverseAccent: Int,
)

/** Les ressources de couleur des rôles d'accent d'un préréglage. */
data class AccentRes(
    @ColorRes val accent: Int,
    @ColorRes val onAccent: Int,
    @ColorRes val accentSoft: Int,
    @ColorRes val onAccentSoft: Int,
    @ColorRes val inverseAccent: Int,
)

/**
 * Choix de la couleur d'accent (composant AccentPicker) : « Fond d'écran » par défaut, puis les
 * préréglages d'Ardoise. Les préréglages autres que Menthe sont générés par SchemeTonalSpot depuis
 * leur couleur source (ardoise_seed_*), Menthe a des valeurs fixes.
 */
enum class AccentChoice(
    val id: Int,
    @StyleRes val themeOverlay: Int,
    @StyleRes val themeOverlayHighContrast: Int,
    private val roles: AccentRes?,
    private val rolesHighContrast: AccentRes?,
) {
    SYSTEM(
        ACCENT_SYSTEM, R.style.ThemeOverlay_Ardoise_Accent_System, R.style.ThemeOverlay_Ardoise_Accent_System,
        null, null
    ),
    MINT(
        ACCENT_MINT, R.style.ThemeOverlay_Ardoise_Accent_Mint, R.style.ThemeOverlay_Ardoise_Accent_Mint_HighContrast,
        AccentRes(
            R.color.ardoise_mint_accent, R.color.ardoise_mint_on_accent, R.color.ardoise_mint_accent_soft,
            R.color.ardoise_mint_on_accent_soft, R.color.ardoise_mint_inverse_accent
        ),
        AccentRes(
            R.color.ardoise_mint_accent_hc, R.color.ardoise_mint_on_accent_hc, R.color.ardoise_mint_accent_soft_hc,
            R.color.ardoise_mint_on_accent_soft_hc, R.color.ardoise_mint_inverse_accent_hc
        ),
    ),
    OCEAN(
        ACCENT_OCEAN, R.style.ThemeOverlay_Ardoise_Accent_Ocean, R.style.ThemeOverlay_Ardoise_Accent_Ocean_HighContrast,
        AccentRes(
            R.color.ardoise_ocean_accent, R.color.ardoise_ocean_on_accent, R.color.ardoise_ocean_accent_soft,
            R.color.ardoise_ocean_on_accent_soft, R.color.ardoise_ocean_inverse_accent
        ),
        AccentRes(
            R.color.ardoise_ocean_accent_hc, R.color.ardoise_ocean_on_accent_hc, R.color.ardoise_ocean_accent_soft_hc,
            R.color.ardoise_ocean_on_accent_soft_hc, R.color.ardoise_ocean_inverse_accent_hc
        ),
    ),
    LAVENDER(
        ACCENT_LAVENDER,
        R.style.ThemeOverlay_Ardoise_Accent_Lavender,
        R.style.ThemeOverlay_Ardoise_Accent_Lavender_HighContrast,
        AccentRes(
            R.color.ardoise_lavender_accent, R.color.ardoise_lavender_on_accent, R.color.ardoise_lavender_accent_soft,
            R.color.ardoise_lavender_on_accent_soft, R.color.ardoise_lavender_inverse_accent
        ),
        AccentRes(
            R.color.ardoise_lavender_accent_hc, R.color.ardoise_lavender_on_accent_hc,
            R.color.ardoise_lavender_accent_soft_hc,
            R.color.ardoise_lavender_on_accent_soft_hc, R.color.ardoise_lavender_inverse_accent_hc
        ),
    ),
    CORAL(
        ACCENT_CORAL, R.style.ThemeOverlay_Ardoise_Accent_Coral, R.style.ThemeOverlay_Ardoise_Accent_Coral_HighContrast,
        AccentRes(
            R.color.ardoise_coral_accent, R.color.ardoise_coral_on_accent, R.color.ardoise_coral_accent_soft,
            R.color.ardoise_coral_on_accent_soft, R.color.ardoise_coral_inverse_accent
        ),
        AccentRes(
            R.color.ardoise_coral_accent_hc, R.color.ardoise_coral_on_accent_hc, R.color.ardoise_coral_accent_soft_hc,
            R.color.ardoise_coral_on_accent_soft_hc, R.color.ardoise_coral_inverse_accent_hc
        ),
    ),
    AMBER(
        ACCENT_AMBER, R.style.ThemeOverlay_Ardoise_Accent_Amber, R.style.ThemeOverlay_Ardoise_Accent_Amber_HighContrast,
        AccentRes(
            R.color.ardoise_amber_accent, R.color.ardoise_amber_on_accent, R.color.ardoise_amber_accent_soft,
            R.color.ardoise_amber_on_accent_soft, R.color.ardoise_amber_inverse_accent
        ),
        AccentRes(
            R.color.ardoise_amber_accent_hc, R.color.ardoise_amber_on_accent_hc, R.color.ardoise_amber_accent_soft_hc,
            R.color.ardoise_amber_on_accent_soft_hc, R.color.ardoise_amber_inverse_accent_hc
        ),
    );

    /** Rôles d'accent de ce choix, pour la configuration (clair / sombre) de [context]. */
    fun roles(context: Context, highContrast: Boolean): AccentRoles {
        val ids = if (highContrast) rolesHighContrast else roles
        if (ids != null) {
            return AccentRoles(
                accent = context.getColor(ids.accent),
                onAccent = context.getColor(ids.onAccent),
                accentSoft = context.getColor(ids.accentSoft),
                onAccentSoft = context.getColor(ids.onAccentSoft),
                inverseAccent = context.getColor(ids.inverseAccent),
            )
        }

        // Fond d'écran : les rôles du schéma dynamique du téléphone, tels quels...
        val systemRoles = AccentRoles(
            accent = context.getColor(R.color.ardoise_accent),
            onAccent = context.getColor(R.color.ardoise_on_accent),
            accentSoft = context.getColor(R.color.ardoise_accent_soft),
            onAccentSoft = context.getColor(R.color.ardoise_on_accent_soft),
            inverseAccent = context.getColor(R.color.ardoise_inverse_accent),
        )
        // ... et en contraste élevé, régénérés depuis la couleur du téléphone au niveau de contraste 1.0
        return if (highContrast) {
            Ardoise.schemeFromSeed(
                seed = context.getColor(android.R.color.system_primary_light),
                dark = context.isNightMode(),
                contrast = HIGH_CONTRAST_LEVEL,
            )
        } else {
            systemRoles
        }
    }

    companion object {
        fun fromId(id: Int) = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

object Ardoise {
    /**
     * Seuil de UiModeManager.getContrast() à partir duquel les thèmes contrastés s'appliquent : le niveau
     * « Élevé » d'Android (1.0). Le niveau « Moyen » (0.5) reste sur les thèmes standards : leurs textes
     * visent déjà 7:1, et les rôles d'accent du téléphone (Material You) suivent eux-mêmes ce niveau.
     */
    const val HIGH_CONTRAST_THRESHOLD = 1.0f

    /** Les rôles d'accent générés depuis une couleur source, avec le même algorithme que le système. */
    @SuppressLint("RestrictedApi")
    fun schemeFromSeed(@ColorInt seed: Int, dark: Boolean, contrast: Double): AccentRoles {
        val scheme = SchemeTonalSpot(Hct.fromInt(seed), dark, contrast)
        val colors = MaterialDynamicColors()
        return AccentRoles(
            accent = colors.primary().getArgb(scheme),
            onAccent = colors.onPrimary().getArgb(scheme),
            accentSoft = colors.secondaryContainer().getArgb(scheme),
            onAccentSoft = colors.onSecondaryContainer().getArgb(scheme),
            inverseAccent = colors.inversePrimary().getArgb(scheme),
        )
    }
}

private const val HIGH_CONTRAST_LEVEL = 1.0

/** Vrai quand le téléphone demande le contraste élevé (thèmes dark-hc / light-hc d'Ardoise). */
fun Context.isHighContrastEnabled(): Boolean {
    val uiModeManager = getSystemService(UiModeManager::class.java) ?: return false
    return uiModeManager.contrast >= Ardoise.HIGH_CONTRAST_THRESHOLD
}

fun Context.isNightMode(): Boolean =
    resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

/** La valeur d'un jeton Ardoise pour le thème et le contraste courants. */
@ColorInt
fun Context.getArdoiseColor(token: ArdoiseColor, highContrast: Boolean = isHighContrastEnabled()): Int =
    getColor(if (highContrast) token.highContrast else token.standard)

/** Le choix d'accent enregistré (Réglages › Apparence). */
val Context.accentChoice: AccentChoice get() = AccentChoice.fromId(baseConfig.accentChoice)

/** Les rôles d'accent courants : choix de l'app, thème clair/sombre et contraste du téléphone. */
fun Context.getAccentRoles(highContrast: Boolean = isHighContrastEnabled()): AccentRoles =
    accentChoice.roles(this, highContrast)

/**
 * Applique le thème choisi dans Réglages › Apparence (Automatique, Sombre, Clair) via
 * UiModeManager.setApplicationNightMode, pour que l'écran de lancement suive aussi.
 */
fun Context.applyArdoiseThemeMode(mode: Int = baseConfig.themeMode) {
    val nightMode = when (mode) {
        THEME_MODE_DARK -> UiModeManager.MODE_NIGHT_YES
        THEME_MODE_LIGHT -> UiModeManager.MODE_NIGHT_NO
        else -> UiModeManager.MODE_NIGHT_AUTO
    }
    getSystemService(UiModeManager::class.java)?.setApplicationNightMode(nightMode)
}
