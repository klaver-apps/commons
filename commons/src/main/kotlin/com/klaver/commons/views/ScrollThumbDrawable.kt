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
 * Pouce discret des barres de défilement attrapables : fin et translucide au repos, il s'élargit et
 * fonce quand on le tient (état pressé), avec une transition animée.
 *
 * Utilisé par les barres à bulle (`RecyclerViewFastScroller.applyArdoiseStyle`), et par Notes pour
 * le fast scroller de RecyclerView et celui de l'éditeur. Hérite de [StateListDrawable] parce que le
 * fast scroller de RecyclerView en exige un, mais se dessine lui-même au lieu de basculer entre des
 * drawables enfants.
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

    /** Couleur du pouce, dessinée translucide (voir [REST_ALPHA] et [PRESSED_ALPHA]). */
    @ColorInt
    var color: Int = color
        set(value) {
            field = value
            redraw()
        }

    /**
     * Vue redessinée pendant la transition quand elle ne s'enregistre pas comme callback du
     * drawable, comme le fast scroller de RecyclerView.
     */
    var host: View? = null

    /** Alpha posé par le fast scroller pour faire apparaître et disparaître le pouce. */
    private var fadeAlpha = 255

    /** 0 au repos, 1 quand on le tient. */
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
        // Calé sur le bord de fin : le pouce s'élargit vers le contenu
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

    /** Assez large pour le pouce tenu : la zone qu'on touche ne change pas. */
    override fun getIntrinsicWidth() = (pressedWidth + endInset).roundToInt()

    /** Hauteur des pouces de taille fixe ; le fast scroller de RecyclerView dimensionne le sien. */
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
