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

    /** Grand titre de l'écran racine, au-dessus du champ de recherche, cf. [addLargeTitle]. */
    var largeTitle: ArdoiseLargeTitle? = null
        private set

    /**
     * Écran racine Ardoise : grand titre (le nom de l'app) au-dessus du champ de recherche. Il se replie dès que le
     * contenu défile et revient quand il est de nouveau en haut ([followScroll]) ; la recherche, elle, reste en place.
     *
     * La vue du contenu est dimensionnée pour la barre repliée : titre déplié, son bas sort de l'écran de la hauteur
     * du titre. [onHiddenBottomChanged] reçoit cette hauteur, à retirer en marge basse du contenu pour garder le Fab,
     * la fin de la liste ou les onglets du bas au-dessus du bord.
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
            // le doigt peut faire défiler le titre en partie (défilement imbriqué) : au lâcher, il finit déplié ou
            // replié, jamais à mi-course
            scrollFlags = LayoutParams.SCROLL_FLAG_SCROLL or LayoutParams.SCROLL_FLAG_SNAP
        }
        addView(title, 0, params)
        largeTitle = title

        var hiddenBottom = 0
        addOnOffsetChangedListener { appBar, offset ->
            // le titre s'efface en se repliant, pour ne pas passer sous les icônes de la barre d'état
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
     * Par défaut, l'AppBarLayout suit tout défilement imbriqué du contenu, même quand celui-ci tient à l'écran : le
     * grand titre se repliait alors et la page remontait sans rien avoir à montrer. Ici, le titre ne bouge que si le
     * contenu touché peut réellement défiler ; sinon il reste en place (sans effet pour une barre sans grand titre).
     * Un titre déjà replié, lui, peut toujours se déplier : un contenu qui ne tient à l'écran qu'avec le titre replié
     * ne le bloque pas dans cet état.
     */
    private class LargeTitleBehavior : AppBarLayout.Behavior() {
        // dernier contenu touché, pour savoir si un glissement sur la barre elle-même doit replier le titre
        private var lastTarget: View? = null

        init {
            setDragCallback(object : DragCallback() {
                override fun canDrag(appBarLayout: AppBarLayout): Boolean {
                    val target = lastTarget ?: return true
                    // comme le comportement par défaut (contenu en haut), et seulement s'il peut défiler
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
     * Vrai si le grand titre est replié, même en partie. Un tirer-pour-rafraîchir doit alors laisser le geste vers le
     * bas déplier d'abord le titre (défilement imbriqué), au lieu de le prendre pour lui.
     */
    val isLargeTitleCollapsed: Boolean
        get() {
            val behavior = (layoutParams as? CoordinatorLayout.LayoutParams)?.behavior as? AppBarLayout.Behavior
            return largeTitle != null && (behavior?.topAndBottomOffset ?: 0) != 0
        }

    /**
     * Déplie le grand titre (contenu en haut) ou le replie ; sans effet pendant une recherche.
     *
     * Pendant qu'un doigt fait défiler le contenu, le titre suit déjà le doigt (défilement imbriqué) : l'animation
     * attend le lâcher. Lancée sous le doigt, elle déplaçait le contenu sous lui, ce que la liste prenait pour un
     * geste inverse, puis le snap du lâcher l'annulait.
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

    /** Le grand titre se replie quand [list] quitte le haut et revient quand elle y retourne. */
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

    /** Comme [followScroll] pour une liste, pour une [NestedScrollView] (remplace son écouteur de défilement). */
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
            // Ardoise : bouton pour effacer, visible dès qu'il y a du texte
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

    /** Bouton ajouté à droite du champ de recherche, cf. [setEndView]. */
    private var endView: View? = null

    /**
     * Ardoise : un bouton rond à droite du champ de recherche, pour un filtre de l'écran (ex. : les expéditeurs
     * inconnus de Messages). [view] occupe une cible tactile (48dp) ; la pilule de recherche raccourcit d'autant.
     */
    fun setEndView(view: View) {
        endView?.let { binding.searchBarContainer.removeView(it) }
        val size = resources.getDimensionPixelSize(R.dimen.ardoise_touch_min)
        val params = FrameLayout.LayoutParams(size, size, Gravity.END or Gravity.CENTER_VERTICAL)
        binding.searchBarContainer.addView(view, params)
        endView = view
        showEndView(true)
    }

    /** Affiche ou masque le bouton de [setEndView] ; masqué, la pilule de recherche reprend toute la largeur. */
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

    /** Ardoise (SearchField) : pilule surface-high, loupe ink-secondary, texte ink, indicatif `placeholder`. */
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
