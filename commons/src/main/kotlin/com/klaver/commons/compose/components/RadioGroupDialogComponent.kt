package com.klaver.commons.compose.components

import androidx.compose.foundation.selection.selectableGroup
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.theme.AppThemeSurface

@Composable
fun RadioGroupDialogComponent(
    modifier: Modifier = Modifier,
    items: List<String>,
    selected: String?,
    verticalPadding: Dp = ArdoiseSpacing.s1,
    horizontalPadding: Dp = ArdoiseSpacing.sheet,
    setSelected: (selected: String) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
    ) {
        items.forEach { item ->
            RadioButtonDialogComponent(
                setSelected = setSelected,
                item = item,
                selected = selected,
                modifier = Modifier.padding(vertical = verticalPadding, horizontal = horizontalPadding)
            )
        }
    }
}

@Composable
@MyDevices
private fun RadioGroupDialogComponentPreview() {
    AppThemeSurface {
        RadioGroupDialogComponent(items = listOf(
            "Test 1",
            "Test 2",
            "Test 3",
            "Test 4",
            "Test 5",
            "Test 6",
        ), selected = null, setSelected = {})
    }
}
