package com.klaver.commons.compose.components.ardoise

import com.klaver.commons.extensions.performToggleHaptic
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.klaver.credits.R
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme

/** Couleurs de l'interrupteur Ardoise : éteint surface-high + bord line-strong, allumé accent + coche. */
@Composable
fun ardoiseSwitchColors(): SwitchColors {
    val colors = ArdoiseTheme.colors
    return SwitchDefaults.colors(
        checkedThumbColor = colors.onAccent,
        checkedTrackColor = colors.accent,
        checkedIconColor = colors.accent,
        checkedBorderColor = colors.accent,
        uncheckedThumbColor = colors.lineStrong,
        uncheckedTrackColor = colors.surfaceHigh,
        uncheckedBorderColor = colors.lineStrong,
        uncheckedIconColor = colors.surfaceHigh,
        disabledCheckedTrackColor = colors.inkTertiary.copy(alpha = ArdoiseTheme.state.DISABLED),
        disabledUncheckedBorderColor = colors.inkTertiary.copy(alpha = ArdoiseTheme.state.DISABLED),
        disabledUncheckedThumbColor = colors.inkTertiary.copy(alpha = ArdoiseTheme.state.DISABLED),
    )
}

/** La coche du pouce : toujours affichée quand l'interrupteur est activé (l'état ne dépend pas de la couleur). */
fun ardoiseSwitchThumb(checked: Boolean): (@Composable () -> Unit)? = if (checked) {
    {
        Icon(
            painter = painterResource(R.drawable.ardoise_ic_check),
            contentDescription = null,
            modifier = Modifier.size(SwitchDefaults.IconSize),
        )
    }
} else {
    null
}

/** Interrupteur Ardoise avec coche et retour haptique TOGGLE_ON / TOGGLE_OFF. */
@Composable
fun ArdoiseSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val view = LocalView.current
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange?.let { callback ->
            { value: Boolean ->
                view.performToggleHaptic(value)
                callback(value)
            }
        },
        modifier = modifier,
        enabled = enabled,
        thumbContent = ardoiseSwitchThumb(checked),
        colors = ardoiseSwitchColors(),
    )
}

/** Case à cocher Ardoise : bord line-strong, coche on-accent sur accent. */
@Composable
fun ardoiseCheckboxColors(): CheckboxColors {
    val colors = ArdoiseTheme.colors
    return CheckboxDefaults.colors(
        checkedColor = colors.accent,
        uncheckedColor = colors.lineStrong,
        checkmarkColor = colors.onAccent,
        disabledCheckedColor = colors.inkTertiary,
        disabledUncheckedColor = colors.inkTertiary,
    )
}

/** Bouton radio Ardoise : anneau line-strong, accent quand sélectionné. */
@Composable
fun ardoiseRadioButtonColors(): RadioButtonColors {
    val colors = ArdoiseTheme.colors
    return RadioButtonDefaults.colors(
        selectedColor = colors.accent,
        unselectedColor = colors.lineStrong,
        disabledSelectedColor = colors.inkTertiary,
        disabledUnselectedColor = colors.inkTertiary,
    )
}

/**
 * Une option radio : toute la ligne (48dp au moins) est sélectionnable et annoncée comme bouton radio.
 * À placer dans un conteneur `Modifier.selectableGroup()`.
 */
@Composable
fun ArdoiseRadioRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ArdoiseSizes.touchMin)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = ArdoiseSpacing.sheet),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ArdoiseSpacing.s3),
    ) {
        RadioButton(selected = selected, onClick = null, enabled = enabled, colors = ardoiseRadioButtonColors())
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) ArdoiseTheme.colors.ink else ArdoiseTheme.colors.inkTertiary,
        )
    }
}
