package com.klaver.commons.extensions

import android.app.Activity
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.accessibility.AccessibilityManager
import com.google.android.material.snackbar.Snackbar
import com.klaver.commons.R
import com.klaver.commons.helpers.ArdoiseColor
import com.klaver.commons.helpers.getAccentRoles
import com.klaver.commons.helpers.getArdoiseColor

/** Durée minimale d'un snackbar avec action (Ardoise : 10 s au moins). */
private const val UNDO_SNACKBAR_MIN_MS = 10_000

/**
 * Ardoise (pattern « Annuler plutôt que confirmer ») : l'action réversible est déjà faite, le snackbar la nomme
 * (« « Courses » supprimé ») et propose « Annuler » au moins 10 s, en respectant le délai d'accessibilité du
 * système. [onUndo] doit ramener l'élément à sa place et y faire défiler l'écran.
 *
 * @param anchor vue au-dessus de laquelle afficher le snackbar (FAB, barre du bas), facultative
 */
fun Activity.showUndoSnackbar(message: String, anchor: View? = null, onUndo: () -> Unit): Snackbar {
    val root = findViewById<View>(android.R.id.content)
    val timeout = getSystemService(AccessibilityManager::class.java)?.getRecommendedTimeoutMillis(
        UNDO_SNACKBAR_MIN_MS,
        AccessibilityManager.FLAG_CONTENT_TEXT or AccessibilityManager.FLAG_CONTENT_CONTROLS
    ) ?: UNDO_SNACKBAR_MIN_MS

    return Snackbar.make(root, message, timeout)
        .setAction(R.string.undo) { onUndo() }
        .applyArdoiseStyle(this)
        .apply {
            if (anchor != null) {
                anchorView = anchor
            }
            show()
        }
}

/** Snackbar Ardoise : inverse-surface, texte inverse-ink, action inverse-accent, radius-md. */
fun Snackbar.applyArdoiseStyle(activity: Activity): Snackbar {
    val radius = activity.resources.getDimension(R.dimen.ardoise_radius_md)
    view.background = GradientDrawable().apply {
        cornerRadius = radius
        setColor(activity.getArdoiseColor(ArdoiseColor.INVERSE_SURFACE))
        setStroke(
            activity.resources.getDimensionPixelSize(R.dimen.ardoise_line_width),
            activity.getArdoiseColor(ArdoiseColor.SURFACE_EDGE)
        )
    }
    setTextColor(activity.getArdoiseColor(ArdoiseColor.INVERSE_INK))
    setActionTextColor(activity.getAccentRoles().inverseAccent)
    return this
}
