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
 * Colors of the selection mode bar (long press in a list), for MyRecyclerViewAdapter and MyRecyclerViewListAdapter.
 *
 * - Background: `surface` + `surface-edge` border (AppTheme.ActionModeYou style), never a solid accent fill.
 * - Title (the "2 / 15" counter): TextAppearance.Ardoise.Title in `ink` (actionbar_title layout).
 * - Menu icons and "Close" button (`close`): `ink`, like the actions of the top bar.
 * - ⋮ menu: a full-width `line` between two <group>, like the menu of the top bar.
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
