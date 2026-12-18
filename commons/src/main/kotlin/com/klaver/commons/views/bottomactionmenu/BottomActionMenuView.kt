package com.klaver.commons.views.bottomactionmenu

import android.view.animation.AnimationUtils
import com.klaver.commons.helpers.CONTROL_ANIMATION_DURATION
import com.klaver.commons.helpers.SHORT_ANIMATION_DURATION
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.TimeInterpolator
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewPropertyAnimator
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.annotation.IdRes
import com.klaver.commons.R
import com.klaver.commons.extensions.applyColorFilter
import com.klaver.commons.extensions.beVisibleIf
import com.klaver.commons.extensions.toast
import com.klaver.commons.extensions.windowManager
import com.klaver.commons.helpers.isRPlus

class BottomActionMenuView : LinearLayout {
    companion object {
        // Ardoise : un contrôle entre en 250 ms (courbe d'entrée) et sort en 150 ms (courbe de sortie)
        private const val ENTER_ANIMATION_DURATION = CONTROL_ANIMATION_DURATION
        private const val EXIT_ANIMATION_DURATION = SHORT_ANIMATION_DURATION
    }

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle)

    private val inflater = LayoutInflater.from(context)
    private val itemsLookup = LinkedHashMap<Int, BottomActionMenuItem>()
    private val items: List<BottomActionMenuItem>
        get() = itemsLookup.values.toList().sortedWith(compareByDescending<BottomActionMenuItem> {
            it.showAsAction
        }.thenBy {
            it.icon != View.NO_ID
        }).filter { it.isVisible }

    private var currentAnimator: ViewPropertyAnimator? = null
    private var callback: BottomActionMenuCallback? = null
    private var itemPopup: BottomActionMenuItemPopup? = null

    init {
        orientation = HORIZONTAL
        elevation = 2f
    }

    fun setCallback(listener: BottomActionMenuCallback?) {
        this.callback = listener
    }

    fun hide() {
        slideDownToGone()
    }

    fun show() {
        slideUpToVisible()
    }

    private fun slideUpToVisible() {
        currentAnimator?.also {
            it.cancel()
            clearAnimation()
        }
        val interpolator = AnimationUtils.loadInterpolator(context, R.interpolator.ardoise_decelerate)
        animateChildTo(0, ENTER_ANIMATION_DURATION, interpolator, true)
    }

    private fun slideDownToGone() {
        currentAnimator?.also {
            currentAnimator?.cancel()
            clearAnimation()
        }
        animateChildTo(
            height + (layoutParams as MarginLayoutParams).bottomMargin,
            EXIT_ANIMATION_DURATION,
            AnimationUtils.loadInterpolator(context, R.interpolator.ardoise_accelerate)
        )
    }

    private fun animateChildTo(targetY: Int, duration: Long, interpolator: TimeInterpolator, visible: Boolean = false) {
        currentAnimator = animate()
            .translationY(targetY.toFloat())
            .setInterpolator(interpolator)
            .setDuration(duration)
            .setListener(
                object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        currentAnimator = null
                        beVisibleIf(visible)
                    }
                })
    }

    fun setup(items: List<BottomActionMenuItem>) {
        items.forEach { itemsLookup[it.id] = it }
        init()
    }

    fun add(item: BottomActionMenuItem) {
        setItem(item)
    }

    private fun setItem(item: BottomActionMenuItem?) {
        item?.let {
            val oldItem = itemsLookup[item.id]
            itemsLookup[item.id] = item
            if (oldItem != item) {
                init()
            }
        }
    }

    fun toggleItemVisibility(@IdRes itemId: Int, show: Boolean) {
        val item = itemsLookup[itemId]
        setItem(item?.copy(isVisible = show))
    }

    private fun init() {
        removeAllViews()
        val maxItemsBeforeOverflow = computeMaxItemsBeforeOverflow()
        val allItems = items
        for (i in allItems.indices) {
            if (i <= maxItemsBeforeOverflow) {
                drawNormalItem(allItems[i])
            } else {
                drawOverflowItem(allItems.slice(i until allItems.size))
                break
            }
        }
    }

    private fun computeMaxItemsBeforeOverflow(): Int {
        val itemsToShowAsAction = items.filter { it.showAsAction && it.icon != View.NO_ID }
        val itemMinWidth = context.resources.getDimensionPixelSize(R.dimen.cab_item_min_width)
        val totalActionWidth = (itemsToShowAsAction.size + 1) * itemMinWidth
        val screenWidth = if (isRPlus()) {
            context.windowManager.currentWindowMetrics.bounds.width()
        } else {
            context.windowManager.defaultDisplay.width
        }
        val result = if (screenWidth > totalActionWidth) {
            itemsToShowAsAction.size
        } else {
            screenWidth / itemMinWidth
        }
        return result - 1
    }

    private fun drawNormalItem(item: BottomActionMenuItem) {
        (inflater.inflate(R.layout.item_action_mode, this, false) as ImageView).apply {
            setupItem(item)
            setOnClickListener {
                if (itemPopup?.isShowing == true) {
                    itemPopup?.dismiss()
                } else {
                    callback?.onItemClicked(item)
                }
            }
            setOnLongClickListener {
                context.toast(item.title)
                true
            }
            addView(this)
        }
    }

    private fun drawOverflowItem(overFlowItems: List<BottomActionMenuItem>) {
        (inflater.inflate(R.layout.item_action_mode, this, false) as ImageView).apply {
            setImageResource(R.drawable.ic_three_dots_vector)
            val contentDesc = context.getString(R.string.more_info)
            contentDescription = contentDesc
            applyColorFilter(Color.WHITE)
            itemPopup = getOverflowPopup(overFlowItems)
            setOnClickListener {
                if (itemPopup?.isShowing == true) {
                    itemPopup?.dismiss()
                } else {
                    itemPopup?.show(it)
                }
            }
            setOnLongClickListener {
                context.toast(contentDesc)
                true
            }
            addView(this)
        }
    }

    private fun ImageView.setupItem(item: BottomActionMenuItem) {
        id = item.id
        contentDescription = item.title
        if (item.icon != View.NO_ID) {
            setImageResource(item.icon)
        }
        beVisibleIf(item.isVisible)
        applyColorFilter(Color.WHITE)
    }

    private fun getOverflowPopup(overFlowItems: List<BottomActionMenuItem>): BottomActionMenuItemPopup {
        return BottomActionMenuItemPopup(context, overFlowItems) {
            callback?.onItemClicked(it)
        }
    }
}
