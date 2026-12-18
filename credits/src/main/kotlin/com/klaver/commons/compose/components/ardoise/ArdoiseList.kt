package com.klaver.commons.compose.components.ardoise

import com.klaver.commons.extensions.performToggleHaptic
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.toUpperCase
import com.klaver.credits.R
import com.klaver.commons.compose.theme.ardoise.ArdoiseShapes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme
import com.klaver.commons.compose.theme.ardoise.ardoiseSurfaceEdge

/**
 * Section header above a group: uppercase caption, ink-secondary (never the accent),
 * announced as a heading by TalkBack.
 */
@Composable
fun ArdoiseSectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.toUpperCase(Locale.current),
        modifier = modifier
            .padding(start = ArdoiseSpacing.s4, end = ArdoiseSpacing.s4, bottom = ArdoiseSpacing.s2)
            .semantics { heading() },
        style = MaterialTheme.typography.labelSmall,
        color = ArdoiseTheme.colors.inkSecondary,
    )
}

/**
 * Inset grouped list (ListGroup): the model of the settings and detail screens.
 * `surface` surface, radius-lg corners, space-4 screen margins, space-6 between two groups.
 * [choice]: the rows form an exclusive choice (radio button group for TalkBack).
 */
@Composable
fun ArdoiseListGroup(
    modifier: Modifier = Modifier,
    header: String? = null,
    footer: String? = null,
    choice: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ArdoiseSpacing.screen)
            .padding(bottom = ArdoiseSpacing.betweenGroups)
    ) {
        if (header != null) {
            ArdoiseSectionHeader(text = header)
        }
        Surface(
            shape = ArdoiseShapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .fillMaxWidth()
                .ardoiseSurfaceEdge(ArdoiseShapes.large),
        ) {
            Column(
                modifier = if (choice) Modifier.selectableGroup() else Modifier,
                content = content,
            )
        }
        if (footer != null) {
            Text(
                text = footer,
                modifier = Modifier
                    .padding(horizontal = ArdoiseSpacing.s4)
                    .padding(top = ArdoiseSpacing.s2),
                style = MaterialTheme.typography.bodyMedium,
                color = ArdoiseTheme.colors.inkSecondary,
            )
        }
    }
}

/**
 * Separator between two rows of a group, aligned with the text: inset by 16dp on both sides; with a leading
 * icon, aligned with the text at the start (16 + 32 + 12 = 60dp) and up to the end edge.
 */
@Composable
fun ArdoiseListDivider(modifier: Modifier = Modifier, hasLeadingIcon: Boolean = false) {
    val start = if (hasLeadingIcon) {
        ArdoiseSpacing.s4 + ArdoiseSizes.leadTile + ArdoiseSpacing.s3
    } else {
        ArdoiseSpacing.s4
    }
    val end = if (hasLeadingIcon) 0.dp else ArdoiseSpacing.s4
    HorizontalDivider(
        modifier = modifier.padding(start = start, end = end),
        thickness = ArdoiseSizes.line,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

/** The trailing element of a row: only one per row. */
sealed interface ArdoiseRowTrailing {
    /** Opens a screen. */
    data object Chevron : ArdoiseRowTrailing

    /** Exclusive choice in a `choice` group (check mark when selected). */
    data class Selected(val selected: Boolean) : ArdoiseRowTrailing

    /** Switch: the whole row toggles it. */
    data class SwitchControl(val checked: Boolean, val onCheckedChange: (Boolean) -> Unit) : ArdoiseRowTrailing

    /** Checkbox: the whole row toggles it. */
    data class CheckboxControl(val checked: Boolean, val onCheckedChange: (Boolean) -> Unit) : ArdoiseRowTrailing

    /**
     * An element of its own, touchable alone (icon button, small button): download, cancel, ⋮ menu
     * of a row. The row keeps its own touch handling ([ArdoiseListRow] `onClick`).
     */
    class Content(val content: @Composable () -> Unit) : ArdoiseRowTrailing
}

/**
 * A list row (ListRow): 56dp minimum (72 with a subtitle), nothing is truncated when the text
 * grows. A switch or a checkbox is announced as such and the whole row toggles it.
 *
 * [error]: the row reports a failure (a download that did not complete): its leading icon and its
 * subtitle in `danger`, the title stays in `ink` (unlike [destructive]). [below]: below the title
 * and the subtitle, across the width of the text (the bar of a download in progress).
 */
@Composable
fun ArdoiseListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    leadingIcon: Painter? = null,
    trailing: ArdoiseRowTrailing? = null,
    destructive: Boolean = false,
    enabled: Boolean = true,
    error: Boolean = false,
    below: (@Composable ColumnScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = ArdoiseTheme.colors
    val view = LocalView.current
    val interactive = Modifier.rowInteraction(trailing, enabled, onClick) { checked ->
        view.performToggleHaptic(checked)
    }
    val titleColor = when {
        !enabled -> colors.inkTertiary
        destructive -> colors.danger
        else -> colors.ink
    }
    val secondaryColor = if (enabled) colors.inkSecondary else colors.inkTertiary
    val subtitleColor = if (error && enabled) colors.danger else secondaryColor
    val minHeight = if (subtitle != null) ArdoiseSizes.rowMinTwoLine else ArdoiseSizes.rowMin

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .then(interactive)
            .padding(horizontal = ArdoiseSpacing.s4, vertical = ArdoiseSpacing.s2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ArdoiseSpacing.s3),
    ) {
        if (leadingIcon != null) {
            Box(modifier = Modifier.size(ArdoiseSizes.leadTile), contentAlignment = Alignment.Center) {
                Icon(
                    painter = leadingIcon, contentDescription = null,
                    tint = if (destructive || error) colors.danger else colors.inkSecondary,
                    modifier = Modifier.size(ArdoiseSizes.icon),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = titleColor)
            if (subtitle != null) {
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = subtitleColor)
            }
            below?.invoke(this)
        }
        if (value != null) {
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = secondaryColor)
        }
        RowTrailing(trailing = trailing, enabled = enabled)
    }
}

/** The behavior of the whole row: toggle (switch, checkbox), exclusive choice or plain tap. */
private fun Modifier.rowInteraction(
    trailing: ArdoiseRowTrailing?,
    enabled: Boolean,
    onClick: (() -> Unit)?,
    onToggleHaptic: (Boolean) -> Unit,
): Modifier = this then when (trailing) {
    is ArdoiseRowTrailing.SwitchControl -> Modifier.toggleable(
        value = trailing.checked, enabled = enabled, role = Role.Switch,
        onValueChange = {
            onToggleHaptic(it)
            trailing.onCheckedChange(it)
        },
    )

    is ArdoiseRowTrailing.CheckboxControl -> Modifier.toggleable(
        value = trailing.checked, enabled = enabled, role = Role.Checkbox, onValueChange = trailing.onCheckedChange,
    )

    is ArdoiseRowTrailing.Selected -> Modifier.selectable(
        selected = trailing.selected, enabled = enabled, role = Role.RadioButton, onClick = { onClick?.invoke() },
    )

    else -> if (onClick != null) Modifier.clickable(enabled = enabled, onClick = onClick) else Modifier
}

@Composable
private fun RowTrailing(trailing: ArdoiseRowTrailing?, enabled: Boolean) {
    val colors = ArdoiseTheme.colors
    when (trailing) {
        ArdoiseRowTrailing.Chevron -> Icon(
            painter = painterResource(R.drawable.ardoise_ic_chevron_right), contentDescription = null,
            tint = colors.inkSecondary,
        )

        is ArdoiseRowTrailing.Selected -> if (trailing.selected) {
            Icon(
                painter = painterResource(R.drawable.ardoise_ic_check), contentDescription = null, tint = colors.accent,
            )
        }

        is ArdoiseRowTrailing.SwitchControl -> Switch(
            checked = trailing.checked, onCheckedChange = null, enabled = enabled,
            thumbContent = ardoiseSwitchThumb(trailing.checked), colors = ardoiseSwitchColors(),
        )

        is ArdoiseRowTrailing.CheckboxControl -> Checkbox(
            checked = trailing.checked, onCheckedChange = null, enabled = enabled, colors = ardoiseCheckboxColors(),
        )

        is ArdoiseRowTrailing.Content -> trailing.content()

        null -> Unit
    }
}

/** Card (Card): `surface`, radius-lg, 16dp padding, no border (surface-edge border in high contrast). */
@Composable
fun ArdoiseCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    val cardModifier = modifier.ardoiseSurfaceEdge(ArdoiseShapes.large)
    val inner: @Composable ColumnScope.() -> Unit = {
        Column(modifier = Modifier.padding(ArdoiseSpacing.s4), content = content)
    }
    if (onClick != null) {
        Card(onClick = onClick, modifier = cardModifier, shape = ArdoiseShapes.large, colors = colors, content = inner)
    } else {
        Card(modifier = cardModifier, shape = ArdoiseShapes.large, colors = colors, content = inner)
    }
}
