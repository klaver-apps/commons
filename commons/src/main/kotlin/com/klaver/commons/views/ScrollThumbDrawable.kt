package com.klaver.commons.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.StateListDrawable
import android.util.LayoutDirection
import android.view.View
import android.view.animation.PathInterpolator
import androidx.annotation.ColorInt
import com.klaver.commons.helpers.ArdoiseColor
import com.klaver.commons.helpers.getArdoiseColor
import kotlin.math.roundToInt

/**
 * Discreet thumb of the draggable scrollbars: thin and translucent at rest, it widens and darkens
 * while held (pressed state), with an animated transition.
 *
 * Used by the bubble scrollbars (`RecyclerViewFastScroller.applyArdoiseStyle`), and by Notes for
 * the RecyclerView fast scroller and the editor's one. Extends [StateListDrawable] because the
 * RecyclerView fast scroller requires one, but draws itself instead of switching between child
 * drawables.
 */
class ScrollThumbDrawable(
    context: Context,
    @ColorInt color: Int = context.getArdoiseColor(ArdoiseColor.INK_SECONDARY),
) : StateListDrawable() {

    private val density = context.resources.displayMetrics.density
    private val restWidth = REST_WIDTH_DP * density
    private val pressedWidth = PRESSED_WIDTH_DP * density
    private val endInset = END_INSET_DP * density

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    /** Thumb color, drawn translucent (see [REST_ALPHA] and [PRESSED_ALPHA]). */
    @ColorInt
    var color: Int = color
        set(value) {
            field = value
            redraw()
        }

    /**
     * View redrawn during the transition when it does not register as the drawable's callback,
     * like the RecyclerView fast scroller.
     */
    var host: View? = null

    /** Alpha set by the fast scroller to show and hide the thumb. */
    private var fadeAlpha = 255

    /** 0 at rest, 1 while held. */
    private var progress = 0f
    private var pressed = false

    private val animator =
        ValueAnimator().apply {
            duration = TRANSITION_DURATION_MS
            interpolator = PathInterpolator(0.2f, 0f, 0f, 1f)
            addUpdateListener {
                progress = it.animatedValue as Float
                redraw()
            }
        }

    private fun redraw() {
        invalidateSelf()
        host?.invalidate()
    }

    override fun isStateful() = true

    override fun onStateChange(state: IntArray): Boolean {
        val isPressed = android.R.attr.state_pressed in state
        if (isPressed == pressed) return false
        pressed = isPressed
        animator.cancel()
        animator.setFloatValues(progress, if (isPressed) 1f else 0f)
        animator.start()
        return true
    }

    override fun jumpToCurrentState() {
        animator.cancel()
        progress = if (pressed) 1f else 0f
        redraw()
    }

    override fun draw(canvas: Canvas) {
        val width = restWidth + (pressedWidth - restWidth) * progress
        val bounds = bounds
        // Aligned to the end edge: the thumb widens toward the content
        val left =
            if (layoutDirection == LayoutDirection.RTL) bounds.left + endInset
            else bounds.right - endInset - width
        rect.set(left, bounds.top.toFloat(), left + width, bounds.bottom.toFloat())
        val alpha = REST_ALPHA + (PRESSED_ALPHA - REST_ALPHA) * progress
        paint.color = color
        paint.alpha = (Color.alpha(color) * alpha * fadeAlpha / 255f).roundToInt()
        canvas.drawRoundRect(rect, width / 2, width / 2, paint)
    }

    override fun setAlpha(alpha: Int) {
        fadeAlpha = alpha
        invalidateSelf()
    }

    override fun getAlpha() = fadeAlpha

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT

    /** Wide enough for the held thumb: the touch area does not change. */
    override fun getIntrinsicWidth() = (pressedWidth + endInset).roundToInt()

    /** Height of the fixed-size thumbs; the RecyclerView fast scroller sizes its own. */
    override fun getIntrinsicHeight() = (HEIGHT_DP * density).roundToInt()

    override fun mutate() = this

    companion object {
        private const val REST_WIDTH_DP = 6f
        private const val PRESSED_WIDTH_DP = 9f
        private const val END_INSET_DP = 5f
        private const val HEIGHT_DP = 48f
        private const val REST_ALPHA = 0.3f
        private const val PRESSED_ALPHA = 0.6f
        private const val TRANSITION_DURATION_MS = 200L
    }
}
