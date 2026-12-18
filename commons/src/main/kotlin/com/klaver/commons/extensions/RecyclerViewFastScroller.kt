package com.klaver.commons.extensions

import android.graphics.drawable.GradientDrawable
import android.widget.ImageView
import androidx.core.widget.TextViewCompat
import com.klaver.commons.R
import com.klaver.commons.helpers.ArdoiseColor
import com.klaver.commons.helpers.getAccentRoles
import com.klaver.commons.helpers.getArdoiseColor
import com.klaver.commons.views.ScrollThumbDrawable
import com.qtalk.recyclerviewfastscroller.RecyclerViewFastScroller
import com.qtalk.recyclerviewfastscroller.R as FastScrollerR

/**
 * Fast scroller with a bubble: the discreet thumb [ScrollThumbDrawable] (thin, translucent, widening while held) and
 * an accent bubble.
 *
 * Replaces `updateColors()` of the library, which would tint the thumb with the accent. Call it again when the accent
 * or the contrast may have changed (onResume): the thumb is created only once.
 */
fun RecyclerViewFastScroller.applyArdoiseStyle() {
    val thumb =
        handleDrawable as? ScrollThumbDrawable
            ?: ScrollThumbDrawable(context).also { thumb ->
                val handle = findViewById<ImageView>(FastScrollerR.id.thumbIV)
                handle.setPadding(0, 0, 0, 0)
                handle.clearColorFilter()
                handleDrawable = thumb
                handleWidth = thumb.intrinsicWidth
                handleHeight = thumb.intrinsicHeight
                // La bibliothèque gère le toucher elle-même : la poignée n'est jamais pressée
                setHandleStateListener(
                    object : RecyclerViewFastScroller.HandleStateListener {
                        override fun onEngaged() {
                            handle.isPressed = true
                        }

                        override fun onDragged(offset: Float, position: Int) = Unit

                        override fun onReleased() {
                            handle.isPressed = false
                        }
                    }
                )
            }
    thumb.color = context.getArdoiseColor(ArdoiseColor.INK_SECONDARY)

    val accent = context.getAccentRoles()
    popupDrawable =
        GradientDrawable().apply {
            cornerRadius = resources.getDimension(R.dimen.ardoise_radius_md)
            setColor(accent.accent)
        }
    popupTextView.apply {
        TextViewCompat.setTextAppearance(this, R.style.TextAppearance_Ardoise_Label)
        setTextColor(accent.onAccent)
    }
}
