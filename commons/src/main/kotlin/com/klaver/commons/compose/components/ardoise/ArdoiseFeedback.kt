package com.klaver.commons.compose.components.ardoise

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.withTimeoutOrNull
import com.klaver.commons.R
import com.klaver.commons.compose.theme.ardoise.ArdoiseShapes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme
import com.klaver.commons.compose.theme.ardoise.ardoiseSurfaceEdge

/** Durée minimale d'un snackbar avec action, avant prise en compte du délai d'accessibilité du système. */
const val SNACKBAR_WITH_ACTION_MIN_MS = 10_000

/** Durée d'un snackbar sans action. */
const val SNACKBAR_WITHOUT_ACTION_MS = 4_000

/** Délai d'affichage qui respecte le réglage système « Délai pour agir » (accessibilité). */
fun Context.recommendedTimeoutMillis(baseMillis: Int, hasAction: Boolean): Long {
    val manager = getSystemService(AccessibilityManager::class.java) ?: return baseMillis.toLong()
    val flags = AccessibilityManager.FLAG_CONTENT_TEXT or
        (if (hasAction) AccessibilityManager.FLAG_CONTENT_CONTROLS else 0)
    return manager.getRecommendedTimeoutMillis(baseMillis, flags).toLong()
}

/**
 * Hôte de snackbar Ardoise : inverse-surface, radius-md, action en inverse-accent, marges space-4.
 * À placer au-dessus de la barre de navigation et du FAB.
 */
@Composable
fun ArdoiseSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    val colors = ArdoiseTheme.colors
    SnackbarHost(hostState = state, modifier = modifier) { data ->
        Snackbar(
            snackbarData = data,
            modifier = Modifier
                .padding(ArdoiseSpacing.s4)
                .ardoiseSurfaceEdge(ArdoiseShapes.medium),
            shape = ArdoiseShapes.medium,
            containerColor = colors.inverseSurface,
            contentColor = colors.inverseInk,
            actionColor = colors.inverseAccent,
            actionContentColor = colors.inverseAccent,
            dismissActionContentColor = colors.inverseInk,
        )
    }
}

/**
 * Affiche « [message] · Annuler » après une action réversible (« Courses » supprimée), au moins 10 s et
 * selon le délai d'accessibilité du système. [onUndo] est appelé si la personne touche « Annuler » :
 * ramener l'élément à sa place et y faire défiler l'écran.
 */
suspend fun SnackbarHostState.showUndoSnackbar(
    context: Context,
    message: String,
    onUndo: () -> Unit,
) {
    val timeout = context.recommendedTimeoutMillis(SNACKBAR_WITH_ACTION_MIN_MS, hasAction = true)
    val result = withTimeoutOrNull(timeout) {
        showSnackbar(
            message = message,
            actionLabel = context.getString(R.string.undo),
            withDismissAction = true,
            duration = SnackbarDuration.Indefinite,
        )
    }
    if (result == null) {
        currentSnackbarData?.dismiss()
    } else if (result == SnackbarResult.ActionPerformed) {
        onUndo()
    }
}

/** Affiche un message bref sans action (4 s, ou plus selon le délai d'accessibilité). */
suspend fun SnackbarHostState.showMessageSnackbar(context: Context, message: String) {
    val timeout = context.recommendedTimeoutMillis(SNACKBAR_WITHOUT_ACTION_MS, hasAction = false)
    withTimeoutOrNull(timeout) {
        showSnackbar(message = message, duration = SnackbarDuration.Indefinite)
    }
    currentSnackbarData?.dismiss()
}

/**
 * Écran ou zone vide (EmptyState) : icône 48dp en ink-secondary, phrase en headline, explication en
 * subtext, puis un bouton tonal pour la première action.
 */
@Composable
fun ArdoiseEmptyState(
    icon: Painter,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = ArdoiseTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ArdoiseSpacing.screen, vertical = ArdoiseSpacing.s8),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ArdoiseSpacing.s3),
    ) {
        Icon(
            painter = icon, contentDescription = null, tint = colors.inkSecondary,
            modifier = Modifier.size(ArdoiseSizes.iconEmpty),
        )
        Text(
            text = title, style = MaterialTheme.typography.titleLarge, color = colors.ink, textAlign = TextAlign.Center,
        )
        if (description != null) {
            Text(
                text = description, style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary, textAlign = TextAlign.Center,
            )
        }
        if (actionLabel != null && onAction != null) {
            ArdoiseButton(text = actionLabel, onClick = onAction, variant = ArdoiseButtonVariant.Tonal)
        }
    }
}

/** Ton d'un bandeau : toujours une icône, jamais la couleur seule. */
enum class ArdoiseBannerTone { Info, Warning, Danger, Success }

/**
 * Bandeau (Banner) : un message dans le contenu, qui dure tant que la situation dure. Radius-md,
 * fond tonal selon le ton, une seule action utile.
 */
@Composable
fun ArdoiseBanner(
    message: String,
    tone: ArdoiseBannerTone,
    modifier: Modifier = Modifier,
    title: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = ArdoiseTheme.colors
    val style = when (tone) {
        ArdoiseBannerTone.Info -> BannerStyle(
            colors.surfaceHigh, colors.ink, R.drawable.ardoise_ic_info, R.string.status_info
        )

        ArdoiseBannerTone.Warning -> BannerStyle(
            colors.warningSoft, colors.onWarningSoft, R.drawable.ardoise_ic_warning, R.string.status_warning
        )

        ArdoiseBannerTone.Danger -> BannerStyle(
            colors.dangerSoft, colors.onDangerSoft, R.drawable.ardoise_ic_error, R.string.status_error
        )

        ArdoiseBannerTone.Success -> BannerStyle(
            colors.surfaceHigh, colors.ink, R.drawable.ardoise_ic_check_circle, R.string.status_success
        )
    }
    val container = style.container
    val content = style.content
    val iconRes = style.icon
    val labelRes = style.label
    val iconTint = if (tone == ArdoiseBannerTone.Success) colors.success else content
    val toneLabel = stringResource(labelRes)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ArdoiseSpacing.screen)
            .ardoiseSurfaceEdge(ArdoiseShapes.medium)
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = ArdoiseShapes.medium,
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(ArdoiseSpacing.s4),
            horizontalArrangement = Arrangement.spacedBy(ArdoiseSpacing.s3),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = toneLabel,
                tint = iconTint,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ArdoiseSpacing.s1)) {
                if (title != null) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                }
                Text(text = message, style = MaterialTheme.typography.bodyMedium)
                if (actionLabel != null && onAction != null) {
                    TextButton(onClick = onAction) {
                        Text(text = actionLabel, style = MaterialTheme.typography.labelLarge, color = colors.accent)
                    }
                }
            }
        }
    }
}

private data class BannerStyle(val container: Color, val content: Color, val icon: Int, val label: Int)

/** Épaisseurs de trait des indicateurs de progression Ardoise. */
object ArdoiseProgressDefaults {
    val stroke = 3.dp
    val smallStroke = 2.5.dp
    val linearHeight = 4.dp
}

/**
 * Indicateur de progression : circulaire (24dp, 20 dans un bouton) ou linéaire (4dp), déterminé si
 * [progress] est fourni. [label] dit à TalkBack ce qui charge. Le linéaire est l'accent posé sur sa
 * piste, comme `.ar-progress-linear` d'Ardoise : sans l'écart ni le point d'arrêt de Material 3.
 */
@Composable
fun ArdoiseProgressIndicator(
    label: String,
    modifier: Modifier = Modifier,
    linear: Boolean = false,
    progress: (() -> Float)? = null,
) {
    val colors = ArdoiseTheme.colors
    val semanticsModifier = modifier.semantics { contentDescription = label }
    when {
        linear && progress != null -> LinearProgressIndicator(
            progress = progress,
            modifier = semanticsModifier
                .fillMaxWidth()
                .height(ArdoiseProgressDefaults.linearHeight),
            color = colors.accent, trackColor = colors.surfaceHigh,
            gapSize = 0.dp, drawStopIndicator = {},
        )

        linear -> LinearProgressIndicator(
            modifier = semanticsModifier
                .fillMaxWidth()
                .height(ArdoiseProgressDefaults.linearHeight),
            color = colors.accent, trackColor = colors.surfaceHigh,
            gapSize = 0.dp,
        )

        progress != null -> CircularProgressIndicator(
            progress = progress,
            modifier = semanticsModifier.size(ArdoiseSizes.icon),
            color = colors.accent, trackColor = colors.surfaceHigh, strokeWidth = ArdoiseProgressDefaults.stroke,
        )

        else -> CircularProgressIndicator(
            modifier = semanticsModifier.size(ArdoiseSizes.icon),
            color = colors.accent, strokeWidth = ArdoiseProgressDefaults.stroke,
        )
    }
}
