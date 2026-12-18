package com.klaver.commons.views

import android.os.Bundle
import android.os.Parcelable
import android.view.inputmethod.EditorInfo
import com.klaver.commons.extensions.beVisibleIf
import com.klaver.commons.extensions.getProperTextColor
import com.klaver.commons.helpers.getArdoiseColor
import com.klaver.commons.helpers.ArdoiseColor
import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.os.BundleCompat
import androidx.core.view.ViewCompat
import androidx.core.view.updateLayoutParams
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import com.klaver.commons.R
import com.klaver.commons.activities.BaseSimpleActivity
import com.klaver.commons.databinding.MenuSearchBinding
import com.klaver.commons.extensions.adjustAlpha
import com.klaver.commons.extensions.applyColorFilter
import com.klaver.commons.extensions.getContrastColor
import com.klaver.commons.extensions.getProperBackgroundColor
import com.klaver.commons.extensions.getProperPrimaryColor
import com.klaver.commons.extensions.hideKeyboard
import com.klaver.commons.extensions.onTextChangeListener
import com.klaver.commons.extensions.removeBit
import com.klaver.commons.extensions.showKeyboard
import com.klaver.commons.helpers.LOWER_ALPHA
import com.klaver.commons.helpers.MEDIUM_ALPHA

open class MySearchMenu(context: Context, attrs: AttributeSet) : MyAppBarLayout(context, attrs) {
    var isSearchOpen = false
    var useArrowIcon = false
    var onSearchOpenListener: (() -> Unit)? = null
    var onSearchClosedListener: (() -> Unit)? = null
    var onSearchTextChangedListener: ((text: String) -> Unit)? = null
    var onNavigateBackClickListener: (() -> Unit)? = null

    val binding = MenuSearchBinding.inflate(LayoutInflater.from(context), this)

    override val toolbar: MaterialToolbar?
        get() = binding.topToolbar

    /** Large title of the root screen, above the search field, see [addLargeTitle]. */
    var largeTitle: ArdoiseLargeTitle? = null
        private set

    /**
     * Root screen: large title (the app name) above the search field. It collapses as soon as the content scrolls and
     * comes back when it is at the top again ([followScroll]); the search stays in place.
     *
     * The content view is sized for the collapsed bar: with the title expanded, its bottom goes off screen by the
     * height of the title. [onHiddenBottomChanged] receives that height, to subtract as a bottom margin of the
     * content to keep the Fab, the end of the list or the bottom tabs above the edge.
     */
    fun addLargeTitle(
        text: CharSequence,
        onHiddenBottomChanged: ((hiddenBottom: Int) -> Unit)? = null,
    ): ArdoiseLargeTitle {
        val title = ArdoiseLargeTitle(context).apply {
            this.text = text
            setTextColor(context.getProperTextColor())
        }

        val params = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            // the finger can scroll the title partway (nested scrolling): on release, it ends up expanded or
            // collapsed, never halfway
            scrollFlags = LayoutParams.SCROLL_FLAG_SCROLL or LayoutParams.SCROLL_FLAG_SNAP
        }
        addView(title, 0, params)
        largeTitle = title

        var hiddenBottom = 0
        addOnOffsetChangedListener { appBar, offset ->
            // the title fades out while collapsing, so that it does not pass under the status bar icons
            val range = appBar.totalScrollRange
            title.alpha = if (range == 0) 1f else 1f + offset.toFloat() / range

            val newHiddenBottom = range + offset
            if (newHiddenBottom != hiddenBottom) {
                hiddenBottom = newHiddenBottom
                onHiddenBottomChanged?.invoke(newHiddenBottom)
            }
        }
        return title
    }

    override fun getBehavior(): CoordinatorLayout.Behavior<AppBarLayout> = LargeTitleBehavior()

    /**
     * By default, the AppBarLayout follows any nested scrolling of the content, even when the content fits on screen:
     * the large title then collapsed and the page moved up with nothing to show. Here, the title only moves if the
     * touched content can really scroll; otherwise it stays in place (no effect for a bar without a large title).
     * A title that is already collapsed can still expand: content that fits on screen only with the title collapsed
     * does not lock it in that state.
     */
    private class LargeTitleBehavior : AppBarLayout.Behavior() {
        // last touched content, to know whether a drag on the bar itself should collapse the title
        private var lastTarget: View? = null

        init {
            setDragCallback(object : DragCallback() {
                override fun canDrag(appBarLayout: AppBarLayout): Boolean {
                    val target = lastTarget ?: return true
                    // like the default behavior (content at the top), and only if it can scroll
                    return target.isShown && !target.canScrollVertically(-1) &&
                        (target.canScrollVertically(1) || isCollapsed())
                }
            })
        }

        /** True while a finger drags the content (nested scroll of type touch, from start to release). */
        var isTouchScrolling = false
            private set

        /** State asked by [setLargeTitleExpanded] during a drag, applied on release (see [onStopNestedScroll]). */
        var pendingExpanded: Boolean? = null

        private fun isCollapsed() = topAndBottomOffset != 0

        override fun onStartNestedScroll(
            parent: CoordinatorLayout,
            child: AppBarLayout,
            directTargetChild: View,
            target: View,
            nestedScrollAxes: Int,
            type: Int,
        ): Boolean {
            lastTarget = target
            val canScroll = target.canScrollVertically(1) || target.canScrollVertically(-1) || isCollapsed()
            val started = canScroll &&
                super.onStartNestedScroll(parent, child, directTargetChild, target, nestedScrollAxes, type)
            if (started && type == ViewCompat.TYPE_TOUCH) {
                isTouchScrolling = true
                pendingExpanded = null
            }
            return started
        }

        /**
         * On release, the default behavior snaps the title to its nearest state. When the content reached (or left)
         * the top during the drag, the state asked by [setLargeTitleExpanded] wins instead: snapping a title that
         * had only started to expand used to fold it back at once, a glitch seen when slowly scrolling to the top.
         */
        override fun onStopNestedScroll(coordinatorLayout: CoordinatorLayout, abl: AppBarLayout, target: View, type: Int) {
            if (type != ViewCompat.TYPE_TOUCH) {
                super.onStopNestedScroll(coordinatorLayout, abl, target, type)
                return
            }

            isTouchScrolling = false
            val expanded = pendingExpanded
            pendingExpanded = null
            if (expanded == null) {
                super.onStopNestedScroll(coordinatorLayout, abl, target, type)
            } else {
                // no super call: its snap would cancel the animation below
                abl.setExpanded(expanded, true)
            }
        }
    }

    /**
     * True if the large title is collapsed, even partly. A pull-to-refresh must then let the downward gesture
     * expand the title first (nested scrolling), instead of taking it for itself.
     */
    val isLargeTitleCollapsed: Boolean
        get() {
            val behavior = (layoutParams as? CoordinatorLayout.LayoutParams)?.behavior as? AppBarLayout.Behavior
            return largeTitle != null && (behavior?.topAndBottomOffset ?: 0) != 0
        }

    /**
     * Expands the large title (content at the top) or collapses it; no effect during a search.
     *
     * While a finger scrolls the content, the title already follows the finger (nested scrolling): the animation
     * waits for the release. Started under the finger, it moved the content under it, which the list took for a
     * reverse gesture, and then the snap on release cancelled it.
     */
    fun setLargeTitleExpanded(expanded: Boolean) {
        if (largeTitle != null && !isSearchOpen) {
            val behavior = (layoutParams as? CoordinatorLayout.LayoutParams)?.behavior as? LargeTitleBehavior
            if (behavior?.isTouchScrolling == true) {
                behavior.pendingExpanded = expanded
            } else {
                setExpanded(expanded, true)
            }
        }
    }

    /** The large title collapses when [list] leaves the top and comes back when it returns there. */
    fun followScroll(list: RecyclerView) {
        var atTop = true
        list.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val isAtTop = !recyclerView.canScrollVertically(-1)
                if (isAtTop != atTop) {
                    atTop = isAtTop
                    setLargeTitleExpanded(isAtTop)
                }
            }
        })
    }

    /** Like [followScroll] for a list, for a [NestedScrollView] (replaces its scroll listener). */
    fun followScroll(scrollView: NestedScrollView) {
        var atTop = true
        scrollView.setOnScrollChangeListener { view: NestedScrollView, _, _, _, _ ->
            val isAtTop = !view.canScrollVertically(-1)
            if (isAtTop != atTop) {
                atTop = isAtTop
                setLargeTitleExpanded(isAtTop)
            }
        }
    }

    fun setupMenu() {
        binding.topToolbarSearchIcon.setOnClickListener {
            if (isSearchOpen) {
                closeSearch()
            } else if (useArrowIcon && onNavigateBackClickListener != null) {
                onNavigateBackClickListener!!()
            } else {
                binding.topToolbarSearch.requestFocus()
                (context as? Activity)?.showKeyboard(binding.topToolbarSearch)
            }
        }

        post {
            binding.topToolbarSearch.setOnFocusChangeListener { v, hasFocus ->
                if (hasFocus) {
                    openSearch()
                }
            }
        }

        binding.topToolbarSearch.onTextChangeListener { text ->
            // Clear button, visible as soon as there is text
            binding.topToolbarSearchClear.beVisibleIf(text.isNotEmpty())
            onSearchTextChangedListener?.invoke(text)
        }

        binding.topToolbarSearchClear.setOnClickListener {
            binding.topToolbarSearch.setText("")
            binding.topToolbarSearch.requestFocus()
        }

        binding.topToolbarSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                (context as? Activity)?.hideKeyboard()
                true
            } else {
                false
            }
        }
    }

    /** Button added to the right of the search field, see [setEndView]. */
    private var endView: View? = null

    /**
     * A round button to the right of the search field, for a filter of the screen (e.g. the unknown senders of
     * Messages). [view] takes a touch target (48dp); the search pill gets shorter by as much.
     */
    fun setEndView(view: View) {
        endView?.let { binding.searchBarContainer.removeView(it) }
        val size = resources.getDimensionPixelSize(R.dimen.ardoise_touch_min)
        val params = FrameLayout.LayoutParams(size, size, Gravity.END or Gravity.CENTER_VERTICAL)
        binding.searchBarContainer.addView(view, params)
        endView = view
        showEndView(true)
    }

    /** Shows or hides the button of [setEndView]; when hidden, the search pill takes the full width again. */
    fun showEndView(show: Boolean) {
        val view = endView ?: return
        view.beVisibleIf(show)
        val margin = if (show) {
            resources.getDimensionPixelSize(R.dimen.ardoise_touch_min) +
                resources.getDimensionPixelSize(R.dimen.ardoise_space_2)
        } else {
            0
        }
        binding.toolbarContainer.updateLayoutParams<FrameLayout.LayoutParams> { marginEnd = margin }
    }

    fun focusView() {
        binding.topToolbarSearch.requestFocus()
    }

    /**
     * The open state survives a recreation (rotation, theme, font size): otherwise the restored field kept its text
     * and its focus while the search stayed closed, and typing searched nothing any more.
     */
    override fun onSaveInstanceState(): Parcelable = Bundle().apply {
        putParcelable(STATE_SUPER, super.onSaveInstanceState())
        putBoolean(STATE_SEARCH_OPEN, isSearchOpen)
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is Bundle) {
            super.onRestoreInstanceState(state)
            return
        }

        super.onRestoreInstanceState(BundleCompat.getParcelable(state, STATE_SUPER, Parcelable::class.java))
        if (state.getBoolean(STATE_SEARCH_OPEN)) {
            // once the text of the field is restored (after this view), so that the screen searches the restored query
            post {
                if (!isSearchOpen) {
                    openSearch()
                }
            }
        }
    }

    private fun openSearch() {
        isSearchOpen = true
        onSearchOpenListener?.invoke()
        binding.topToolbarSearchIcon.setImageResource(R.drawable.ic_arrow_left_vector)
        binding.topToolbarSearchIcon.contentDescription = resources.getString(R.string.back)
    }

    fun closeSearch() {
        isSearchOpen = false
        onSearchClosedListener?.invoke()
        binding.topToolbarSearch.setText("")
        if (!useArrowIcon) {
            binding.topToolbarSearchIcon.setImageResource(R.drawable.ic_search_vector)
            binding.topToolbarSearchIcon.contentDescription = resources.getString(R.string.search)
        }
        (context as? Activity)?.hideKeyboard()
    }

    fun getCurrentQuery() = binding.topToolbarSearch.text.toString()

    fun updateHintText(text: String) {
        binding.topToolbarSearch.hint = text
    }

    @Suppress("unused", "EmptyFunctionBlock")
    @Deprecated("This feature is broken for now.")
    fun toggleHideOnScroll(hideOnScroll: Boolean) {}

    fun toggleForceArrowBackIcon(useArrowBack: Boolean) {
        this.useArrowIcon = useArrowBack
        val (icon, accessibilityString) = if (useArrowBack) {
            Pair(R.drawable.ic_arrow_left_vector, R.string.back)
        } else {
            Pair(R.drawable.ic_search_vector, R.string.search)
        }

        binding.topToolbarSearchIcon.setImageResource(icon)
        binding.topToolbarSearchIcon.contentDescription = resources.getString(accessibilityString)
    }

    /** SearchField: surface-high pill, ink-secondary magnifier, ink text, `placeholder` hint. */
    fun updateColors() {
        val backgroundColor = context.getProperBackgroundColor()
        val inkSecondary = context.getArdoiseColor(ArdoiseColor.INK_SECONDARY)

        setBackgroundColor(backgroundColor)
        largeTitle?.setTextColor(context.getProperTextColor())
        binding.topToolbarSearchIcon.applyColorFilter(inkSecondary)
        binding.topToolbarSearchClear.applyColorFilter(inkSecondary)
        binding.toolbarContainer.background?.applyColorFilter(
            color = context.getArdoiseColor(ArdoiseColor.SURFACE_HIGH)
        )
        binding.topToolbarSearch.setTextColor(context.getProperTextColor())
        binding.topToolbarSearch.setHintTextColor(context.getArdoiseColor(ArdoiseColor.PLACEHOLDER))
        (context as? BaseSimpleActivity)?.updateTopBarColors(this, backgroundColor)
    }

    private companion object {
        const val STATE_SUPER = "search_menu_super_state"
        const val STATE_SEARCH_OPEN = "search_menu_open"
    }
}
