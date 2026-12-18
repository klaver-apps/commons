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
 * Glissement entre onglets (design, patterns « Basculer entre deux vues d'un même écran »), pour un écran dont les
 * onglets sont des vues affichées ou masquées dans un même conteneur (File Manager). Les écrans dont les onglets sont
 * les pages d'un [com.klaver.commons.views.MyViewPager] glissent déjà d'eux-mêmes.
 *
 * Les onglets sont des pages posées côte à côte : le contenu de l'onglet quitté part d'un côté pendant que celui de
 * l'onglet ouvert arrive de l'autre, sans coupure. Le contenu quitté glisse sous forme d'image, prise juste avant le
 * changement (des onglets peuvent partager une vue) ; celui qui arrive est le vrai.
 */
class TabSlider(private val holder: FrameLayout) {

    private var animator: ValueAnimator? = null

    /**
     * Applique [change] (le changement d'onglet) en faisant glisser le contenu : l'onglet ouvert arrive par la droite
     * s'il est après l'onglet quitté ([forward]), par la gauche sinon (l'inverse en RTL).
     */
    fun slide(forward: Boolean, change: () -> Unit) {
        // un nouvel onglet touché pendant un glissement : le précédent se termine aussitôt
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
            // l'image couvre tout le conteneur, marges intérieures comprises (colonne de lecture)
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

    // « Supprimer les animations » : l'onglet change sans glisser ; écran pas encore affiché : rien à faire glisser
    private fun canSlide() =
        ValueAnimator.areAnimatorsEnabled() && holder.isLaidOut && holder.width > 0 && holder.height > 0
}
