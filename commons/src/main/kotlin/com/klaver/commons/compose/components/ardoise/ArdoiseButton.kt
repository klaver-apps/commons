package com.klaver.commons.compose.components.ardoise

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.klaver.commons.R
import com.klaver.commons.compose.theme.ardoise.ArdoisePillShape
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ArdoiseTextStyles
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme

/** Variantes du bouton Ardoise : un seul [Filled] par écran, une action destructrice jamais en principal. */
enum class ArdoiseButtonVariant { Filled, Tonal, Secondary, Plain, Danger, DangerPlain }

/**
 * Tailles : [Large] 52dp (action principale en bas d'écran), [Medium] 40dp visibles et 48dp touchables,
 * [Small] control-sm (32dp visibles, 48dp touchables) : le bouton d'une barre compacte (« Terminer · 3 »
 * de la caméra des documents de Notes), texte subtext en graisse de label sur une ligne, coupé par « … »
 * s'il manque de place, marges space-2 côté icône et space-3. Comme `ArdoiseButtonSize.Small` du PC.
 */
enum class ArdoiseButtonSize { Large, Medium, Small }

/**
 * Le bouton Ardoise, en pilule. [text] est un verbe à l'infinitif, sans article (« Créer la liste »).
 * Désactivé seulement si une aide visible dit ce qui manque.
 */
@Composable
fun ArdoiseButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ArdoiseButtonVariant = ArdoiseButtonVariant.Filled,
    size: ArdoiseButtonSize = ArdoiseButtonSize.Medium,
    icon: Painter? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    block: Boolean = false,
) {
    val colors = ArdoiseTheme.colors
    val height = when (size) {
        ArdoiseButtonSize.Large -> ArdoiseSizes.controlLg
        ArdoiseButtonSize.Medium -> ArdoiseSizes.controlMd
        ArdoiseButtonSize.Small -> ArdoiseSizes.controlSm
    }
    val small = size == ArdoiseButtonSize.Small
    val buttonModifier = modifier
        .then(if (block) Modifier.fillMaxWidth() else Modifier)
        .heightIn(min = height)
    val padding = if (small) {
        PaddingValues(
            start = if (icon != null || loading) ArdoiseSpacing.s2 else ArdoiseSpacing.s3,
            end = ArdoiseSpacing.s3,
        )
    } else {
        PaddingValues(horizontal = ArdoiseSpacing.s5)
    }
    val loadingLabel = stringResource(R.string.loading_progress)
    val stateModifier = if (loading) Modifier.semantics { stateDescription = loadingLabel } else Modifier
    val content: @Composable () -> Unit = {
        ButtonContent(text = text, icon = icon, loading = loading, small = small)
    }
    val isEnabled = enabled && !loading

    when (variant) {
        ArdoiseButtonVariant.Filled -> Button(
            onClick = onClick, modifier = buttonModifier.then(stateModifier), enabled = isEnabled,
            shape = ArdoisePillShape, contentPadding = padding,
        ) { content() }

        ArdoiseButtonVariant.Tonal -> FilledTonalButton(
            onClick = onClick, modifier = buttonModifier.then(stateModifier), enabled = isEnabled,
            shape = ArdoisePillShape, contentPadding = padding,
        ) { content() }

        ArdoiseButtonVariant.Secondary -> Button(
            onClick = onClick, modifier = buttonModifier.then(stateModifier), enabled = isEnabled,
            shape = ArdoisePillShape, contentPadding = padding,
            colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceHigh, contentColor = colors.ink),
        ) { content() }

        ArdoiseButtonVariant.Danger -> Button(
            onClick = onClick, modifier = buttonModifier.then(stateModifier), enabled = isEnabled,
            shape = ArdoisePillShape, contentPadding = padding,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.dangerSoft,
                contentColor = colors.onDangerSoft,
            ),
        ) { content() }

        ArdoiseButtonVariant.Plain -> TextButton(
            onClick = onClick, modifier = buttonModifier.then(stateModifier), enabled = isEnabled,
            shape = ArdoisePillShape, contentPadding = padding,
        ) { content() }

        ArdoiseButtonVariant.DangerPlain -> TextButton(
            onClick = onClick, modifier = buttonModifier.then(stateModifier), enabled = isEnabled,
            shape = ArdoisePillShape, contentPadding = padding,
            colors = ButtonDefaults.textButtonColors(contentColor = colors.danger),
        ) { content() }
    }
}

@Composable
private fun ButtonContent(text: String, icon: Painter?, loading: Boolean, small: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        when {
            loading -> CircularProgressIndicator(
                modifier = Modifier.size(ArdoiseSizes.iconSmall),
                color = LocalContentColor.current,
                strokeWidth = ArdoiseProgressDefaults.smallStroke,
            )

            icon != null -> Icon(
                painter = icon, contentDescription = null, modifier = Modifier.size(ArdoiseSizes.iconSmall),
            )
        }
        if (loading || icon != null) {
            Spacer(Modifier.width(ArdoiseSpacing.s2))
        }
        if (small) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = ArdoiseTextStyles.subtext.fontSize,
                    lineHeight = ArdoiseTextStyles.subtext.lineHeight,
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}
