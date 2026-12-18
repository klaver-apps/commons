package com.klaver.commons.helpers

import android.animation.ValueAnimator
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.animation.doOnEnd
import androidx.core.view.children
import androidx.core.view.drawToBitmap

/**
 * Slide between tabs (design, "Switch between two views of the same screen" pattern), for a screen whose tabs are
 * views shown or hidden in the same container (File Manager). Screens whose tabs are the pages of a
 * [com.klaver.commons.views.MyViewPager] already slide on their own.
 *
 * The tabs are pages laid side by side: the content of the tab being left goes out on one side while the content
 * of the opened tab comes in from the other, without a gap. The content being left slides as an image, taken just
 * before the change (tabs may share a view); the incoming one is the real one.
 */
class TabSlider(private val holder: FrameLayout) {

    private var animator: ValueAnimator? = null

    /**
     * Applies [change] (the tab change) while sliding the content: the opened tab comes in from the right if it
     * is after the tab being left ([forward]), from the left otherwise (the opposite in RTL).
     */
    fun slide(forward: Boolean, change: () -> Unit) {
        // a new tab tapped during a slide: the previous one finishes at once
        animator?.cancel()
        if (!canSlide()) {
            change()
            return
        }

        val snapshot = holder.drawToBitmap()
        change()

        val isRtl = holder.layoutDirection == View.LAYOUT_DIRECTION_RTL
        val from = holder.width.toFloat() * if (forward != isRtl) 1 else -1
        val pages = holder.children.toList()
        val image = ImageView(holder.context).apply {
            setImageBitmap(snapshot)
            scaleType = ImageView.ScaleType.MATRIX
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            // the image covers the whole container, padding included (reading column)
            layoutParams = FrameLayout.LayoutParams(holder.width, holder.height, Gravity.TOP or Gravity.LEFT).apply {
                leftMargin = -holder.paddingLeft
                topMargin = -holder.paddingTop
            }
        }
        holder.addView(image)

        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = ArdoiseMotion.SCREEN_CHANGE_MS
            interpolator = ArdoiseMotion.emphasized()
            addUpdateListener {
                val progress = it.animatedValue as Float
                image.translationX = -from * progress
                pages.forEach { page -> page.translationX = from * (1 - progress) }
            }
            doOnEnd {
                holder.removeView(image)
                pages.forEach { page -> page.translationX = 0f }
                if (animator == this) {
                    animator = null
                }
            }
            start()
        }
    }

    // "Remove animations": the tab changes without sliding; screen not displayed yet: nothing to slide
    private fun canSlide() =
        ValueAnimator.areAnimatorsEnabled() && holder.isLaidOut && holder.width > 0 && holder.height > 0
}
