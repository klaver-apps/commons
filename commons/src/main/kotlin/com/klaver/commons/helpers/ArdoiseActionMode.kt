package com.klaver.commons.helpers

import android.app.Activity
import android.view.Menu
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.ActionMenuView
import androidx.core.view.MenuCompat
import androidx.core.view.children
import androidx.core.view.forEach
import com.klaver.commons.extensions.onGlobalLayout

/**
 * Ardoise : couleurs de la barre du mode sélection (appui long dans une liste), pour
 * MyRecyclerViewAdapter et MyRecyclerViewListAdapter.
 *
 * - Fond : `surface` + bord `surface-edge` (style AppTheme.ActionModeYou), jamais un aplat d'accent.
 * - Titre (le compteur « 2 / 15 ») : TextAppearance.Ardoise.Title en `ink` (layout actionbar_title).
 * - Icônes du menu et bouton « Fermer » (`close`) : `ink`, comme les actions de la barre du haut.
 * - Menu ⋮ : un trait `line` pleine largeur entre deux <group>, comme le menu de la barre du haut.
 */
fun Activity.applyArdoiseActionModeStyle(menu: Menu?, titleView: TextView) {
    val ink = getArdoiseColor(ArdoiseColor.INK)
    titleView.setTextColor(ink)
    if (menu != null) {
        menu.forEach { it.icon?.mutate()?.setTint(ink) }
    }

    titleView.onGlobalLayout {
        findViewById<ImageView>(androidx.appcompat.R.id.action_mode_close_button)?.setColorFilter(ink)
        // [menu] is an AppCompat MenuWrapperICS on which setGroupDividerEnabled does nothing: enable it on the
        // MenuBuilder held by the ActionMenuView, a sibling of the title in the action mode bar.
        (titleView.parent as? ViewGroup)?.children?.filterIsInstance<ActionMenuView>()?.firstOrNull()?.let {
            MenuCompat.setGroupDividerEnabled(it.menu, true)
        }
    }
}
