package com.klaver.commons.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes
import androidx.core.view.MenuCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat.Type
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.color.MaterialColors
import com.klaver.commons.R
import com.klaver.commons.extensions.applyFontToViewRecursively
import com.klaver.commons.extensions.updatePaddingWithBase

open class MyAppBarLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppBarLayout(context, attrs, defStyleAttr) {
    private var cachedToolbar: MaterialToolbar? = null
    private var applyWindowInsets = true

    init {
        elevation = 0f
        ViewCompat.setElevation(this, 0f)
        stateListAnimator = null
        isLiftOnScroll = false
        isLifted = false
        // draw() paints the scroll line even when the bar has no background
        setWillNotDraw(false)

        context.withStyledAttributes(attrs, R.styleable.MyAppBarLayout) {
            applyWindowInsets = getBoolean(R.styleable.MyAppBarLayout_applyWindowInsets, true)
        }

        ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
            if (applyWindowInsets) {
                val system = insets.getInsetsIgnoringVisibility(Type.systemBars())
                view.updatePaddingWithBase(
                    top = system.top,
                    left = system.left,
                    right = system.right
                )
            }
            insets
        }
    }

    open val toolbar: MaterialToolbar?
        get() {
            for (i in 0 until childCount) {
                val child = getChildAt(i)
                if (child is MaterialToolbar) {
                    return child.also { cachedToolbar = it }
                }
            }

            return null
        }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        ViewCompat.requestApplyInsets(this)
        applyFontToToolbar()
        // Ardoise: a full-width `line` between two <group> of the overflow menu. The flag lives on the
        // toolbar's MenuBuilder, so menus inflated later (inflateMenu, menu.clear) keep it.
        if (!isInEditMode) toolbar?.menu?.let { MenuCompat.setGroupDividerEnabled(it, true) }
    }

    override fun onViewAdded(child: View) {
        super.onViewAdded(child)
        cachedToolbar = null
    }

    override fun onViewRemoved(child: View) {
        super.onViewRemoved(child)
        cachedToolbar = null
    }

    fun setApplyWindowInsets(apply: Boolean) {
        applyWindowInsets = apply
        if (apply) {
            ViewCompat.requestApplyInsets(this)
        } else {
            updatePaddingWithBase(top = 0, left = 0, right = 0)
        }
    }

    fun isApplyWindowInsetsEnabled(): Boolean = applyWindowInsets

    fun requireToolbar(): MaterialToolbar =
        toolbar ?: error("MyAppBarLayout requires a Toolbar/MaterialToolbar child")

    private val scrollLinePaint = Paint()
    private val scrollLineHeight = resources.getDimension(R.dimen.ardoise_line_width)
    private var scrollLineAlpha = 0f
    private var scrollLineAnimator: ValueAnimator? = null

    /**
     * Ardoise: a `line` under the bar once the content scrolls under it, shown with the `bar` color
     * (EdgeToEdgeActivity.setupMaterialScrollListener drives it) and hidden at rest.
     */
    fun setScrollLineVisible(visible: Boolean, animate: Boolean = true) {
        val target = if (visible) 1f else 0f
        scrollLineAnimator?.cancel()
        if (!animate) {
            scrollLineAlpha = target
            invalidate()
            return
        }
        scrollLineAnimator = ValueAnimator.ofFloat(scrollLineAlpha, target).apply {
            duration = SCROLL_LINE_DURATION_MS
            addUpdateListener {
                scrollLineAlpha = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun draw(canvas: Canvas) {
        super.draw(canvas)
        if (scrollLineAlpha > 0f) {
            val base = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOutlineVariant)
            scrollLinePaint.color = base
            scrollLinePaint.alpha = (Color.alpha(base) * scrollLineAlpha).toInt()
            canvas.drawRect(0f, height - scrollLineHeight, width.toFloat(), height.toFloat(), scrollLinePaint)
        }
    }

    fun applyFontToToolbar() {
        if (isInEditMode) return
        if (toolbar != null) {
            context.applyFontToViewRecursively(toolbar)
        }
    }

    private companion object {
        const val SCROLL_LINE_DURATION_MS = 250L
    }
}
