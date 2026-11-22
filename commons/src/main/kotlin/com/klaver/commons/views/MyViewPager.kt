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
 * Pages des onglets d'un écran (Phone, Clock, dialogue de renommage), au comportement Ardoise (design, patterns
 * « Basculer entre deux vues d'un même écran ») :
 * - pas de balayage horizontal : on change d'onglet en le touchant, le glisser horizontal reste aux listes et au geste
 *   Retour du système ;
 * - changer de page la fait glisser directement depuis la page quittée, en 300 ms avec la courbe d'Ardoise, même entre
 *   deux onglets éloignés (sans défiler les pages intermédiaires). Sans animations système, la page change d'un coup.
 *
 * Exception : les périodes d'un calendrier (mois, semaines, jours, années) sont un défilement dans le temps, pas des
 * onglets. [swipeEnabled] (attribut XML `app:swipeEnabled`, `false` par défaut) y rétablit le balayage : le doigt fait
 * défiler les pages comme un `ViewPager` ordinaire, et le changement par code ([setCurrentItem], flèches) garde le
 * glissement Ardoise. Ne jamais l'activer pour des onglets.
 */
open class MyViewPager : RtlViewPager {

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        context.withStyledAttributes(attrs, R.styleable.MyViewPager) {
            swipeEnabled = getBoolean(R.styleable.MyViewPager_swipeEnabled, false)
        }
    }

    /** Balayage horizontal entre les pages : seulement entre périodes d'un calendrier, jamais entre onglets. */
    var swipeEnabled = false

    /** Image de la page quittée pendant le glissement, et sa position à l'écran. */
    private var slideSnapshot: Bitmap? = null
    private var slideSnapshotX = 0f
    private var slideAnimator: ValueAnimator? = null

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (!swipeEnabled) {
            return false
        }

        // un doigt posé pendant un glissement Ardoise le termine aussitôt : le balayage part de la page arrivée
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
            slideAnimator?.end()
        }
        return try {
            super.onInterceptTouchEvent(ev)
        } catch (_: IllegalArgumentException) {
            // ViewPager perd parfois l'index du doigt actif au multitouch (pincer pour zoomer) : geste laissé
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
