package com.klaver.commons.compose.components.ardoise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.klaver.commons.compose.theme.ardoise.ArdoiseElevation
import com.klaver.commons.compose.theme.ardoise.ArdoisePillShape
import com.klaver.commons.compose.theme.ardoise.ArdoiseShapes
import com.klaver.commons.compose.theme.ardoise.ardoiseMenuBorder
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme
import com.klaver.commons.compose.theme.ardoise.ardoiseSurfaceEdge

/**
 * Couleurs de la barre du haut Ardoise : fond bg au repos, `bar` quand le contenu défile dessous ;
 * titre et icônes en ink, jamais l'accent.
 */
@Composable
fun ardoiseTopAppBarColors(): TopAppBarColors {
    val colors = ArdoiseTheme.colors
    return TopAppBarDefaults.topAppBarColors(
        containerColor = colors.bg,
        scrolledContainerColor = colors.bar,
        navigationIconContentColor = colors.ink,
        titleContentColor = colors.ink,
        actionIconContentColor = colors.ink,
    )
}

/**
 * Bouton d'action flottant (Fab) : 56dp, radius-lg, accent, ombre shadow-float. [label] est toujours le nom
 * accessible ; avec [extended], il est aussi affiché.
 */
@Composable
fun ArdoiseFab(
    icon: Painter,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    extended: Boolean = false,
) {
    val colors = ArdoiseTheme.colors
    val elevation = FloatingActionButtonDefaults.elevation(
        defaultElevation = ArdoiseTheme.floatElevation,
        pressedElevation = ArdoiseTheme.floatElevation,
        focusedElevation = ArdoiseTheme.floatElevation,
        hoveredElevation = ArdoiseTheme.floatElevation,
    )
    val fabModifier = modifier.ardoiseSurfaceEdge(ArdoiseShapes.large)
    if (extended) {
        ExtendedFloatingActionButton(
            onClick = onClick, modifier = fabModifier, shape = ArdoiseShapes.large,
            containerColor = colors.accent, contentColor = colors.onAccent, elevation = elevation,
            icon = { Icon(painter = icon, contentDescription = null) },
            text = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        )
    } else {
        FloatingActionButton(
            onClick = onClick, modifier = fabModifier, shape = ArdoiseShapes.large,
            containerColor = colors.accent, contentColor = colors.onAccent, elevation = elevation,
        ) {
            Icon(painter = icon, contentDescription = label)
        }
    }
}

/** Une action d'une barre d'outils flottante : icône seule, toujours libellée pour TalkBack. */
data class ArdoiseToolbarAction(
    val icon: Painter,
    val label: String,
    val onClick: () -> Unit,
    val selected: Boolean = false,
)

/**
 * Barre d'outils flottante (FloatingToolbar) : 2 à 4 actions de l'écran en pilule `bar`, plus le FAB accolé
 * pour l'action principale. Centrée à space-6 du bas ; le contenu garde 104dp de marge en bas.
 */
@Composable
fun ArdoiseFloatingToolbar(
    actions: List<ArdoiseToolbarAction>,
    modifier: Modifier = Modifier,
    primary: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = ArdoiseTheme.colors
    Row(
        modifier = modifier.padding(bottom = ArdoiseSpacing.s6),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ArdoiseSpacing.s3),
    ) {
        Surface(
            modifier = Modifier
                .height(ArdoiseSizes.topBar)
                .ardoiseSurfaceEdge(ArdoisePillShape),
            shape = ArdoisePillShape,
            color = colors.bar,
            shadowElevation = ArdoiseTheme.floatElevation,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = ArdoiseSpacing.s2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                actions.take(MAX_TOOLBAR_ACTIONS).forEach { action ->
                    IconButton(
                        onClick = action.onClick,
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = if (action.selected) colors.accent else colors.ink,
                        ),
                    ) {
                        Icon(painter = action.icon, contentDescription = action.label)
                    }
                }
            }
        }
        primary?.invoke(this)
    }
}

private const val MAX_TOOLBAR_ACTIONS = 4

/** Un onglet de la barre de navigation : icône pleine quand sélectionné, libellé toujours visible. */
data class ArdoiseNavItem(
    val icon: Painter,
    val selectedIcon: Painter,
    val label: String,
    val badge: String? = null,
)

/**
 * Barre de navigation (NavigationBar) : seulement pour une app à 3 à 5 domaines indépendants. 80dp, fond
 * `bar`, un trait `line` au-dessus, indicateur accent-soft en pilule, libellés caption.
 */
@Composable
fun ArdoiseNavigationBar(
    items: List<ArdoiseNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ArdoiseTheme.colors
    // a `line` on top separates the bar from the content that scrolls under it
    Column(modifier = modifier) {
        HorizontalDivider(thickness = ArdoiseSizes.line, color = colors.line)
        NavigationBar(
            modifier = Modifier.height(ArdoiseSizes.navBar),
            containerColor = colors.bar,
            tonalElevation = ArdoiseElevation.none,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(index) },
                    icon = { Icon(painter = if (selected) item.selectedIcon else item.icon, contentDescription = null) },
                    label = {
                        Text(
                            text = item.label, style = MaterialTheme.typography.labelSmall,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.semantics {
                        contentDescription = item.label
                        if (item.badge != null) stateDescription = item.badge
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = colors.accentSoft,
                        selectedIconColor = colors.onAccentSoft,
                        selectedTextColor = colors.ink,
                        unselectedIconColor = colors.inkSecondary,
                        unselectedTextColor = colors.inkSecondary,
                    ),
                )
            }
        }
    }
}

/**
 * Un élément de menu Ardoise. [supportingText] : une seconde ligne en caption ink-secondary (la taille
 * et l'usage d'un choix) ; [selected] : le choix en cours, libellé en semi-gras sur surface-high.
 */
data class ArdoiseMenuItem(
    val label: String,
    val onClick: () -> Unit,
    val icon: Painter? = null,
    val destructive: Boolean = false,
    val enabled: Boolean = true,
    val supportingText: String? = null,
    val selected: Boolean = false,
)

/**
 * Menu (Menu) : surface-raised, radius-md, ombre shadow-float, éléments de 48dp en body, séparateur `line`
 * entre groupes, élément destructif en danger, dernier et seul dans son groupe. Fine bordure `line` autour
 * du menu (surface-edge en contraste élevé).
 */
@Composable
fun ArdoiseDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    groups: List<List<ArdoiseMenuItem>>,
    modifier: Modifier = Modifier,
) {
    val colors = ArdoiseTheme.colors
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = ArdoiseShapes.medium,
        containerColor = colors.surfaceRaised,
        tonalElevation = ArdoiseElevation.none,
        shadowElevation = ArdoiseTheme.floatElevation,
        border = ardoiseMenuBorder(),
    ) {
        groups.forEachIndexed { groupIndex, group ->
            if (groupIndex > 0) {
                HorizontalDivider(thickness = ArdoiseSizes.line, color = colors.line)
            }
            group.forEach { item ->
                val contentColor = if (item.destructive) colors.danger else colors.ink
                DropdownMenuItem(
                    text = {
                        val label = @Composable {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (item.selected) FontWeight.SemiBold else null,
                            )
                        }
                        if (item.supportingText == null) {
                            label()
                        } else {
                            Column(modifier = Modifier.padding(vertical = ArdoiseSpacing.s2)) {
                                label()
                                Text(
                                    text = item.supportingText,
                                    style = ArdoiseTheme.textStyles.caption,
                                    color = colors.inkSecondary,
                                )
                            }
                        }
                    },
                    onClick = {
                        onDismissRequest()
                        item.onClick()
                    },
                    modifier = if (item.selected) {
                        Modifier.background(colors.surfaceHigh).semantics { selected = true }
                    } else {
                        Modifier
                    },
                    enabled = item.enabled,
                    leadingIcon = item.icon?.let { painter -> { Icon(painter = painter, contentDescription = null) } },
                    colors = MenuDefaults.itemColors(
                        textColor = contentColor,
                        leadingIconColor = contentColor,
                        disabledTextColor = colors.inkTertiary,
                        disabledLeadingIconColor = colors.inkTertiary,
                    ),
                    contentPadding = MenuDefaults.DropdownMenuItemContentPadding,
                )
            }
        }
    }
}
