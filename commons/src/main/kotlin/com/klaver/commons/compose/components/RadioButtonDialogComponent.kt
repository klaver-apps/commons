package com.klaver.commons.compose.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import com.klaver.commons.compose.components.ardoise.ardoiseRadioButtonColors
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.klaver.commons.compose.alert_dialog.dialogTextColor
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.extensions.rememberMutableInteractionSource
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.compose.theme.SimpleTheme

@Composable
fun RadioButtonDialogComponent(
    modifier: Modifier = Modifier,
    setSelected: (selected: String) -> Unit,
    item: String,
    selected: String?
) {
    val interactionSource = rememberMutableInteractionSource()
    val indication = LocalIndication.current
    // Ardoise : toute la ligne (48dp au moins) est annoncée comme bouton radio
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ArdoiseSizes.touchMin)
            .selectable(
                selected = selected == item,
                role = Role.RadioButton,
                onClick = { setSelected(item) },
                interactionSource = interactionSource,
                indication = indication
            )
            .then(modifier)
    ) {
        RadioButton(
            selected = selected == item,
            onClick = null,
            enabled = true,
            colors = ardoiseRadioButtonColors(),
        )
        Text(
            text = item,
            modifier = Modifier.padding(start = ArdoiseSpacing.s3),
            color = dialogTextColor,
            style = SimpleTheme.typography.bodyLarge
        )
    }
}

@Composable
@MyDevices
private fun RadioButtonDialogComponentPreview() {
    AppThemeSurface {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
            contentAlignment = Alignment.Center
        ) {
            RadioButtonDialogComponent(
                setSelected = {}, item = "item", selected = "item",
                modifier = Modifier.padding(horizontal = ArdoiseSpacing.s4, vertical = ArdoiseSpacing.s4)
            )
        }
    }
}
