package com.klaver.commons.extensions

import android.content.Context
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.annotation.Px
import androidx.core.view.marginBottom
import androidx.core.view.marginLeft
import androidx.core.view.marginRight
import androidx.core.view.marginTop
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import com.klaver.commons.R
import com.klaver.commons.helpers.SHORT_ANIMATION_DURATION

fun View.beInvisibleIf(beInvisible: Boolean) = if (beInvisible) beInvisible() else beVisible()

fun View.beVisibleIf(beVisible: Boolean) = if (beVisible) beVisible() else beGone()

fun View.beGoneIf(beGone: Boolean) = beVisibleIf(!beGone)

fun View.beInvisible() {
    visibility = View.INVISIBLE
}

fun View.beVisible() {
    visibility = View.VISIBLE
}

fun View.beGone() {
    visibility = View.GONE
}

fun View.onGlobalLayout(callback: () -> Unit) {
    viewTreeObserver?.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
        override fun onGlobalLayout() {
            if (viewTreeObserver != null) {
                viewTreeObserver.removeOnGlobalLayoutListener(this)
                callback()
            }
        }
    })
}

fun View.isVisible() = visibility == View.VISIBLE

fun View.isInvisible() = visibility == View.INVISIBLE

fun View.isGone() = visibility == View.GONE

/** Retour haptique d'une touche (pavé PIN, schéma) ; le réglage système « Retour tactile » s'applique. */
fun View.performHapticFeedback() = performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)

fun View.fadeIn(duration: Long = SHORT_ANIMATION_DURATION) {
    animate().alpha(1f).setDuration(duration).withStartAction { beVisible() }.start()
}

fun View.fadeOut(duration: Long = SHORT_ANIMATION_DURATION) {
    animate().alpha(0f).setDuration(duration).withEndAction { beGone() }.start()
}

fun View.setupViewBackground(context: Context) {
    background = if (context.isDynamicTheme()) {
        resources.getDrawable(R.drawable.selector_clickable_you)
    } else {
        resources.getDrawable(R.drawable.selector_clickable)
    }
}

/**
 * Sets a click listener that prevents quick repeated clicks.
 */
fun View.setDebouncedClickListener(
    debounceInterval: Long = 500,
    onClick: (View) -> Unit
) {
    var lastClickTime = 0L
    setOnClickListener {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime >= debounceInterval) {
            lastClickTime = currentTime
            onClick(it)
        }
    }
}

fun View.ensureBasePadding(): IntArray {
    val key = R.id.tag_base_padding
    val base = getTag(key) as? IntArray
    if (base != null) return base
    val arr = intArrayOf(paddingLeft, paddingTop, paddingRight, paddingBottom)
    setTag(key, arr)
    return arr
}

fun View.updatePaddingWithBase(
    @Px left: Int? = null,
    @Px top: Int? = null,
    @Px right: Int? = null,
    @Px bottom: Int? = null,
) {
    val base = ensureBasePadding()
    updatePadding(
        left = left?.let { base[0] + it } ?: paddingLeft,
        top = top?.let { base[1] + it } ?: paddingTop,
        right = right?.let { base[2] + it } ?: paddingRight,
        bottom = bottom?.let { base[3] + it } ?: paddingBottom,
    )
}

fun View.ensureBaseMargin(): IntArray {
    val key = R.id.tag_base_margin
    val base = getTag(key) as? IntArray
    if (base != null) return base
    val arr = intArrayOf(marginLeft, marginTop, marginRight, marginBottom)
    setTag(key, arr)
    return arr
}

fun View.updateMarginWithBase(
    @Px left: Int? = null,
    @Px top: Int? = null,
    @Px right: Int? = null,
    @Px bottom: Int? = null,
) {
    val base = ensureBaseMargin()
    try {
        updateLayoutParams<ViewGroup.MarginLayoutParams> {
            leftMargin = left?.let { base[0] + it } ?: leftMargin
            topMargin = top?.let { base[1] + it } ?: topMargin
            rightMargin = right?.let { base[2] + it } ?: rightMargin
            bottomMargin = bottom?.let { base[3] + it } ?: bottomMargin
        }
    } catch (_: ClassCastException) {
    }
}

/** Ardoise : retour haptique d'un interrupteur, TOGGLE_ON ou TOGGLE_OFF selon le nouvel état. */
fun View.performToggleHaptic(checked: Boolean) = performHapticFeedback(
    if (checked) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.TOGGLE_OFF
)
