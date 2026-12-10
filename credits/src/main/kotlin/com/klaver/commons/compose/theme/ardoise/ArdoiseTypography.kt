package com.klaver.commons.compose.theme.ardoise

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.klaver.credits.R

/** Graisses de la police variable Figtree (axe wght 300 à 900, défaut 300 : toujours fixer la graisse). */
private const val FIGTREE_MIN_WEIGHT = 300
private const val FIGTREE_MAX_WEIGHT = 900
private const val FIGTREE_WEIGHT_STEP = 50

/** Graisse du style `title` (entre SemiBold et Bold). */
private const val TITLE_WEIGHT = 650

/**
 * Figtree, la seule famille d'Ardoise. Toutes les graisses jusqu'à 900 sont déclarées pour que le réglage
 * système « Texte en gras » (fontWeightAdjustment, appliqué par Compose) trouve toujours une graisse.
 */
@OptIn(ExperimentalTextApi::class)
val FigtreeFontFamily = FontFamily(
    (FIGTREE_MIN_WEIGHT..FIGTREE_MAX_WEIGHT step FIGTREE_WEIGHT_STEP).map { weight ->
        Font(
            resId = R.font.figtree_variable,
            weight = FontWeight(weight),
            variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
        )
    }
)

/** Les sept styles d'Ardoise (tokens.json → type). Tailles en sp, rien sous 11sp, jamais de Light. */
object ArdoiseTextStyles {
    val largeTitle = TextStyle(
        fontFamily = FigtreeFontFamily, fontSize = 34.sp, lineHeight = 40.sp,
        fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em,
    )
    val title = TextStyle(
        fontFamily = FigtreeFontFamily, fontSize = 24.sp, lineHeight = 30.sp,
        fontWeight = FontWeight(TITLE_WEIGHT), letterSpacing = (-0.01).em,
    )
    val headline = TextStyle(
        fontFamily = FigtreeFontFamily, fontSize = 18.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.em,
    )
    val body = TextStyle(
        fontFamily = FigtreeFontFamily, fontSize = 16.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.Normal, letterSpacing = 0.em,
    )
    val label = TextStyle(
        fontFamily = FigtreeFontFamily, fontSize = 15.sp, lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.005.em,
    )
    val subtext = TextStyle(
        fontFamily = FigtreeFontFamily, fontSize = 14.sp, lineHeight = 20.sp,
        fontWeight = FontWeight.Normal, letterSpacing = 0.em,
    )
    val caption = TextStyle(
        fontFamily = FigtreeFontFamily, fontSize = 12.sp, lineHeight = 16.sp,
        fontWeight = FontWeight.Medium, letterSpacing = 0.02.em,
    )
}

/**
 * Mapping Ardoise → Material 3 (README § Jetpack Compose mapping). Les rôles non utilisés par Ardoise
 * reprennent le style le plus proche, pour qu'aucun composant M3 n'affiche une autre police ou taille.
 */
val ArdoiseTypography = Typography(
    displayLarge = ArdoiseTextStyles.largeTitle,
    displayMedium = ArdoiseTextStyles.largeTitle,
    displaySmall = ArdoiseTextStyles.largeTitle,
    headlineLarge = ArdoiseTextStyles.largeTitle,
    headlineMedium = ArdoiseTextStyles.title,
    headlineSmall = ArdoiseTextStyles.title,
    titleLarge = ArdoiseTextStyles.headline,
    titleMedium = ArdoiseTextStyles.body.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = ArdoiseTextStyles.label,
    bodyLarge = ArdoiseTextStyles.body,
    bodyMedium = ArdoiseTextStyles.subtext,
    bodySmall = ArdoiseTextStyles.caption,
    labelLarge = ArdoiseTextStyles.label,
    labelMedium = ArdoiseTextStyles.caption,
    labelSmall = ArdoiseTextStyles.caption,
)
