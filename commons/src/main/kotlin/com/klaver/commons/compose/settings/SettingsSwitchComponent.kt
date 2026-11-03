package com.klaver.commons.compose.settings

import com.klaver.commons.extensions.performToggleHaptic
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import com.klaver.commons.compose.components.ardoise.ardoiseSwitchColors
import com.klaver.commons.compose.components.ardoise.ardoiseSwitchThumb
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.klaver.commons.compose.extensions.BooleanPreviewParameterProvider
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.extensions.rememberMutableInteractionSource
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.compose.theme.SimpleTheme
import com.klaver.commons.compose.theme.preferenceLabelColor
import com.klaver.commons.compose.theme.preferenceValueColor

@Composable
fun SettingsSwitchComponent(
    modifier: Modifier = Modifier,
    label: String,
    value: String? = null,
    initialValue: Boolean = false,
    isPreferenceEnabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") showCheckmark: Boolean = true,
    onChange: ((Boolean) -> Unit)? = null,
    switchColors: SwitchColors = ardoiseSwitchColors()
) {
    val interactionSource = rememberMutableInteractionSource()
    val indication = LocalIndication.current
    val view = LocalView.current

    // Ardoise : toute la ligne bascule l'interrupteur, annoncé comme tel par TalkBack ; la coche est toujours
    // affichée quand c'est activé (le réglage d'accessibilité showCheckmarksOnSwitches n'a plus d'effet).
    ListItem(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = initialValue,
                enabled = isPreferenceEnabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = indication,
                onValueChange = {
                    view.performToggleHaptic(it)
                    onChange?.invoke(it)
                }
            ),
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            headlineColor = preferenceLabelColor(isEnabled = isPreferenceEnabled),
            supportingColor = preferenceValueColor(isEnabled = isPreferenceEnabled)
        ),
        headlineContent = {
            Text(text = label)
        },
        supportingContent = {
            AnimatedVisibility(visible = !value.isNullOrBlank()) {
                Text(text = value.toString())
            }
        },
        trailingContent = {
            Switch(
                checked = initialValue,
                onCheckedChange = null,
                thumbContent = ardoiseSwitchThumb(initialValue),
                enabled = isPreferenceEnabled,
                colors = switchColors,
            )
        }
    )
}

@MyDevices
@Composable
private fun SettingsSwitchComponentPreview(@PreviewParameter(BooleanPreviewParameterProvider::class) isChecked: Boolean) {
    var checked by remember { mutableStateOf(isChecked) }
    AppThemeSurface {
        SettingsSwitchComponent(
            label = "Some label",
            value = "Some value",
            initialValue = checked,
            showCheckmark = false,
            onChange = {
                checked = it
            }
        )
    }
}
