package com.klaver.commons.views

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.widget.TextView
import com.klaver.commons.R

/**
 * Large title of a root screen: the app name above the search field, in large-title (style
 * [R.style.Widget_Ardoise_LargeTitle]). [MySearchMenu.addLargeTitle] creates it in code; an app whose top bar is not
 * a [MySearchMenu] puts it in its layout, for a title identical from one app to another.
 *
 * A framework TextView, like the title of Contacts: the 700 weight of Figtree comes from `android:textFontWeight`.
 */
@SuppressLint("AppCompatCustomView")
class ArdoiseLargeTitle @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : TextView(context, attrs, 0, R.style.Widget_Ardoise_LargeTitle)
