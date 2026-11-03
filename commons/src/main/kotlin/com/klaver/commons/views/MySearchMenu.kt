package com.klaver.commons.views

import android.view.inputmethod.EditorInfo
import com.klaver.commons.extensions.beVisibleIf
import com.klaver.commons.extensions.getProperTextColor
import com.klaver.commons.helpers.getArdoiseColor
import com.klaver.commons.helpers.ArdoiseColor
import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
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

    fun focusView() {
        binding.topToolbarSearch.requestFocus()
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
        binding.topToolbarSearchIcon.applyColorFilter(inkSecondary)
        binding.topToolbarSearchClear.applyColorFilter(inkSecondary)
        binding.toolbarContainer.background?.applyColorFilter(
            color = context.getArdoiseColor(ArdoiseColor.SURFACE_HIGH)
        )
        binding.topToolbarSearch.setTextColor(context.getProperTextColor())
        binding.topToolbarSearch.setHintTextColor(context.getArdoiseColor(ArdoiseColor.PLACEHOLDER))
        (context as? BaseSimpleActivity)?.updateTopBarColors(this, backgroundColor)
    }
}
