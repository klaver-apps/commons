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

/** Minimum duration of a snackbar with an action (at least 10 s). */
private const val UNDO_SNACKBAR_MIN_MS = 10_000

/**
 * "Undo rather than confirm" pattern: the reversible action is already done, the snackbar names it ('"Groceries"
 * deleted') and offers "Undo" for at least 10 s, honoring the accessibility timeout of the system. [onUndo] must
 * bring the item back to its place and scroll the screen to it.
 *
 * @param anchor view above which the snackbar shows (FAB, bottom bar), optional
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

/** Snackbar: inverse-surface, inverse-ink text, inverse-accent action, radius-md. */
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
