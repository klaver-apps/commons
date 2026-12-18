package com.klaver.commons.views

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.core.animation.doOnEnd
import androidx.core.content.withStyledAttributes
import androidx.core.view.drawToBitmap
import com.duolingo.open.rtlviewpager.RtlViewPager
import com.klaver.commons.R
import com.klaver.commons.helpers.ArdoiseMotion
import kotlin.math.sign

/**
 * Tab pages of a screen (Phone, Clock, rename dialog), following the "Switch between two views of a same screen"
 * pattern:
 * - no horizontal swipe: tabs change by touching them, the horizontal drag is left to lists and to the system Back
 *   gesture;
 * - changing page slides it directly from the page left, in 300 ms with the standard easing curve, even between two
 *   distant tabs (without scrolling through the pages in between). Without system animations, the page changes at
 *   once.
 *
 * Exception: the periods of a calendar (months, weeks, days, years) are a scroll through time, not tabs.
 * [swipeEnabled] (XML attribute `app:swipeEnabled`, `false` by default) restores swiping there: the finger scrolls
 * the pages like an ordinary `ViewPager`, and page changes from code ([setCurrentItem], arrows) keep the slide. Never
 * enable it for tabs.
 */
open class MyViewPager : RtlViewPager {

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        context.withStyledAttributes(attrs, R.styleable.MyViewPager) {
            swipeEnabled = getBoolean(R.styleable.MyViewPager_swipeEnabled, false)
        }
    }

    /** Horizontal swipe between pages: only between periods of a calendar, never between tabs. */
    var swipeEnabled = false

    /** Image of the page being left during the slide, and its position on screen. */
    private var slideSnapshot: Bitmap? = null
    private var slideSnapshotX = 0f
    private var slideAnimator: ValueAnimator? = null

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (!swipeEnabled) {
            return false
        }

        // a finger put down during a slide ends it at once: the swipe starts from the page reached
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
            slideAnimator?.end()
        }
        return try {
            super.onInterceptTouchEvent(ev)
        } catch (_: IllegalArgumentException) {
            // ViewPager sometimes loses the index of the active pointer on multitouch (pinch to zoom): gesture ignored
            false
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (!swipeEnabled) {
            return false
        }

        return try {
            super.onTouchEvent(ev)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    // once the screen is displayed, the chosen tab slides in
    override fun setCurrentItem(item: Int) {
        setCurrentItem(item, isLaidOut)
    }

    override fun setCurrentItem(item: Int, smoothScroll: Boolean) {
        // a new tab tapped during a slide: the previous one finishes at once
        slideAnimator?.end()
        if (!smoothScroll || item == currentItem || !canSlide()) {
            super.setCurrentItem(item, false)
            return
        }

        val snapshot = drawToBitmap()
        val from = scrollX
        super.setCurrentItem(item, false)
        val to = scrollX
        if (to == from) {
            return
        }

        // the opened page comes in from the side where it lies (from the right for a next tab, from the left in RTL)
        val distance = width * (to - from).sign
        slideSnapshot = snapshot
        slideAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = ArdoiseMotion.SCREEN_CHANGE_MS
            interpolator = ArdoiseMotion.emphasized()
            addUpdateListener {
                val progress = it.animatedValue as Float
                slideSnapshotX = -distance * progress
                scrollTo((to - distance * (1 - progress)).toInt(), 0)
                invalidate()
            }
            doOnEnd {
                scrollTo(to, 0)
                slideSnapshot = null
                if (slideAnimator == this) {
                    slideAnimator = null
                }
                invalidate()
            }
            start()
        }
    }

    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        // the page being left, next to the incoming one (the canvas follows the scroll)
        slideSnapshot?.let { canvas.drawBitmap(it, scrollX + slideSnapshotX, scrollY.toFloat(), null) }
    }

    private fun canSlide() = ValueAnimator.areAnimatorsEnabled() && isLaidOut && width > 0 && adapter != null
}
