package com.klaver.commons.views

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.core.animation.doOnEnd
import androidx.core.view.drawToBitmap
import com.duolingo.open.rtlviewpager.RtlViewPager
import com.klaver.commons.helpers.ArdoiseMotion
import kotlin.math.sign

/**
 * Pages des onglets d'un écran (Phone, Clock, dialogue de renommage), au comportement Ardoise (design, patterns
 * « Basculer entre deux vues d'un même écran ») :
 * - pas de balayage horizontal : on change d'onglet en le touchant, le glisser horizontal reste aux listes et au geste
 *   Retour du système ;
 * - changer de page la fait glisser directement depuis la page quittée, en 300 ms avec la courbe d'Ardoise, même entre
 *   deux onglets éloignés (sans défiler les pages intermédiaires). Sans animations système, la page change d'un coup.
 */
open class MyViewPager : RtlViewPager {

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)

    /** Image de la page quittée pendant le glissement, et sa position à l'écran. */
    private var slideSnapshot: Bitmap? = null
    private var slideSnapshotX = 0f
    private var slideAnimator: ValueAnimator? = null

    override fun onInterceptTouchEvent(ev: MotionEvent) = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(ev: MotionEvent) = false

    // une fois l'écran affiché, l'onglet choisi arrive en glissant
    override fun setCurrentItem(item: Int) {
        setCurrentItem(item, isLaidOut)
    }

    override fun setCurrentItem(item: Int, smoothScroll: Boolean) {
        // un nouvel onglet touché pendant un glissement : le précédent se termine aussitôt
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

        // la page ouverte arrive du côté où elle se trouve (à droite pour un onglet suivant, à gauche en RTL)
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
        // la page quittée, à côté de celle qui arrive (le canevas suit le défilement)
        slideSnapshot?.let { canvas.drawBitmap(it, scrollX + slideSnapshotX, scrollY.toFloat(), null) }
    }

    private fun canSlide() = ValueAnimator.areAnimatorsEnabled() && isLaidOut && width > 0 && adapter != null
}
