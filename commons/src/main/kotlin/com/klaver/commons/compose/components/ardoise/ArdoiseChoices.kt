package com.klaver.commons.compose.components.ardoise

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.klaver.commons.R
import com.klaver.commons.compose.theme.ardoise.ArdoisePillShape
import com.klaver.commons.compose.theme.ardoise.ArdoiseShapes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme
import com.klaver.commons.helpers.AccentChoice

/**
 * Contrôle segmenté (SegmentedControl) : choix exclusif entre 2 et 4 options courtes qui changent la vue
 * en place. Piste surface-high en pilule, segment actif accent-soft ; 40dp visibles, 48dp touchables ;
 * haptique SEGMENT_TICK au changement.
 */
@Composable
fun ArdoiseSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = ArdoiseTheme.colors
    val view = LocalView.current
    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
    ) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = index == selectedIndex,
                onClick = {
                    if (index != selectedIndex) {
                        view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                        onSelect(index)
                    }
                },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index, count = options.size, baseShape = ArdoisePillShape,
                ),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colors.accentSoft,
                    activeContentColor = colors.onAccentSoft,
                    activeBorderColor = colors.surfaceHigh,
                    inactiveContainerColor = colors.surfaceHigh,
                    inactiveContentColor = colors.ink,
                    inactiveBorderColor = colors.surfaceHigh,
                ),
                icon = {},
                label = { Text(text = option, style = MaterialTheme.typography.labelLarge) },
            )
        }
    }
}

/** Libellé de chaque choix d'accent. */
val AccentChoice.labelRes: Int
    get() = when (this) {
        AccentChoice.SYSTEM -> R.string.accent_wallpaper
        AccentChoice.MINT -> R.string.accent_mint
        AccentChoice.OCEAN -> R.string.accent_ocean
        AccentChoice.LAVENDER -> R.string.accent_lavender
        AccentChoice.CORAL -> R.string.accent_coral
        AccentChoice.AMBER -> R.string.accent_amber
    }

/**
 * Le choix de la couleur d'accent (AccentPicker) : « Fond d'écran » puis les préréglages d'Ardoise.
 * Chaque pastille (44dp, zone tactile 48dp) montre la vraie couleur appliquée dans le thème courant ;
 * la sélection est un anneau ink et une coche on-accent. Haptique SEGMENT_TICK.
 */
@Composable
fun ArdoiseAccentPicker(
    selected: AccentChoice,
    onSelect: (AccentChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colors = ArdoiseTheme.colors
    val view = LocalView.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
            .padding(vertical = ArdoiseSpacing.s3),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        AccentChoice.entries.forEach { choice ->
            val roles = choice.roles(context, colors.isHighContrast)
            val isSelected = choice == selected
            val interactionSource = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .widthIn(min = ArdoiseSizes.touchMin)
                    .selectable(
                        selected = isSelected,
                        interactionSource = interactionSource,
                        // The ripple is drawn on the round swatch below, not on the whole column.
                        indication = null,
                        role = Role.RadioButton,
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                            onSelect(choice)
                        },
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(ArdoiseSpacing.s1),
            ) {
                Box(
                    modifier = Modifier
                        .size(ArdoiseSizes.touchMin)
                        .clip(CircleShape)
                        .indication(interactionSource, ripple())
                        .then(
                            if (isSelected) {
                                Modifier.border(ArdoiseSizes.controlBorder, colors.ink, CircleShape)
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(ArdoiseSizes.accentSwatch - ArdoiseSpacing.s1)
                            .clip(CircleShape)
                            .background(Color(roles.accent)),
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            isSelected -> Icon(
                                painter = painterResource(R.drawable.ardoise_ic_check), contentDescription = null,
                                tint = Color(roles.onAccent), modifier = Modifier.size(ArdoiseSizes.iconSmall),
                            )

                            choice == AccentChoice.SYSTEM -> Icon(
                                painter = painterResource(R.drawable.ardoise_ic_wallpaper), contentDescription = null,
                                tint = Color(roles.onAccent), modifier = Modifier.size(ArdoiseSizes.iconSmall),
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(choice.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * Puce de filtre (Chip) : 32dp visibles, 48dp touchables, radius-sm, bord line-strong ; sélectionnée en
 * accent-soft avec une coche.
 */
@Composable
fun ArdoiseChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ArdoiseTheme.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = text, style = MaterialTheme.typography.labelLarge) },
        modifier = modifier.heightIn(min = ArdoiseSizes.controlSm),
        leadingIcon = if (selected) {
            {
                Icon(
                    painter = painterResource(R.drawable.ardoise_ic_check), contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        } else {
            null
        },
        shape = ArdoiseShapes.small,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.accentSoft,
            selectedLabelColor = colors.onAccentSoft,
            selectedLeadingIconColor = colors.onAccentSoft,
            labelColor = colors.ink,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true, selected = selected,
            borderColor = colors.lineStrong, selectedBorderColor = colors.accentSoft,
        ),
    )
}
