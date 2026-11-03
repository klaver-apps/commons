package com.klaver.commons.compose.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.klaver.commons.R
import com.klaver.commons.compose.theme.ardoise.ArdoiseShapes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ardoiseSurfaceEdge
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.theme.SimpleTheme

/**
 * Groupe de réglages Ardoise (ListGroup) : en-tête en capitales `caption` ink-secondary au-dessus, lignes
 * dans une surface `surface` aux coins radius-lg, marges d'écran space-4, space-6 entre deux groupes.
 */
@Composable
fun SettingsGroup(
    modifier: Modifier = Modifier,
    title: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ArdoiseSpacing.screen)
            .padding(bottom = ArdoiseSpacing.betweenGroups),
    ) {
        if (title != null) {
            SettingsGroupTitle(title = title)
        }
        Surface(
            shape = ArdoiseShapes.large,
            color = SimpleTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .fillMaxWidth()
                .ardoiseSurfaceEdge(ArdoiseShapes.large),
        ) {
            Column(content = content)
        }
    }
}

/** En-tête de section : caption en capitales, ink-secondary (jamais l'accent), annoncé comme titre. */
@Composable
fun SettingsGroupTitle(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ArdoiseSpacing.s4)
            .padding(bottom = ArdoiseSpacing.s2)
            .semantics(mergeDescendants = true) { heading() },
        contentAlignment = Alignment.CenterStart
    ) {
        val titleStyle = SimpleTheme.typography.labelSmall.copy(color = SimpleTheme.colorScheme.onSurfaceVariant)
        ProvideTextStyle(value = titleStyle) { title() }
    }
}

@MyDevices
@Composable
private fun SettingsGroupPreview() {
    MaterialTheme {
        SettingsGroup(
            title = { Text(text = "Title", modifier = Modifier.padding(start = 40.dp)) }
        ) {
            ListItem(
                leadingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ardoise_ic_settings),
                        contentDescription = null
                    )
                },
                headlineContent = {
                    Text(text = "Settings group")
                }
            )
        }
    }
}
