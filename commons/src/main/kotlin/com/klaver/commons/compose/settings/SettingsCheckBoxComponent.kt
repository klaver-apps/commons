package com.klaver.commons.compose.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.klaver.commons.compose.components.ardoise.ardoiseCheckboxColors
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
fun SettingsCheckBoxComponent(
    modifier: Modifier = Modifier,
    label: String,
    value: String? = null,
    initialValue: Boolean = false,
    isPreferenceEnabled: Boolean = true,
    onChange: ((Boolean) -> Unit)? = null,
    checkboxColors: CheckboxColors = ardoiseCheckboxColors()
) {
    val interactionSource = rememberMutableInteractionSource()
    val indication = LocalIndication.current

    // Ardoise : toute la ligne coche la case, annoncée comme case à cocher par TalkBack
    ListItem(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = initialValue,
                enabled = isPreferenceEnabled,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                indication = indication,
                onValueChange = { onChange?.invoke(it) }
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
            Checkbox(
                checked = initialValue,
                onCheckedChange = null,
                enabled = isPreferenceEnabled,
                colors = checkboxColors,
            )
        }
    )
}

@MyDevices
@Composable
private fun SettingsCheckBoxComponentPreview(@PreviewParameter(BooleanPreviewParameterProvider::class) isChecked: Boolean) {
    var checked by remember { mutableStateOf(isChecked) }
    AppThemeSurface {
        SettingsCheckBoxComponent(
            label = "Some label",
            value = "Some value",
            initialValue = checked,
            onChange = {
                checked = it
            }
        )
    }
}
