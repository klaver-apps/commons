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
 * Style Ardoise d'une barre à bulle : le pouce discret [ScrollThumbDrawable] (fin, translucide,
 * qui s'élargit quand on le tient) et une bulle en accent.
 *
 * Remplace `updateColors()` de la bibliothèque, qui teinterait le pouce en accent. À rappeler quand
 * l'accent ou le contraste peuvent avoir changé (onResume) : le pouce est créé une seule fois.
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
