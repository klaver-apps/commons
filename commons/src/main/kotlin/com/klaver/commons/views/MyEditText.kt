package com.klaver.commons.views

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.content.withStyledAttributes
import com.klaver.commons.R
import com.klaver.commons.extensions.adjustAlpha
import com.klaver.commons.extensions.applyColorFilter
import com.klaver.commons.extensions.applyFontToTextView
import com.klaver.commons.helpers.ArdoiseColor
import com.klaver.commons.helpers.MEDIUM_ALPHA
import com.klaver.commons.helpers.getArdoiseColor

open class MyEditText : AppCompatEditText {
    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        init(attrs)
    }

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle) {
        init(attrs)
    }

    /** Champ Ardoise (style Widget.Ardoise.TextField) : la boîte garde son fond, sans teinte d'accent. */
    private var isArdoiseTextField = false

    private fun init(attrs: AttributeSet? = null) {
        if (attrs != null) {
            context.withStyledAttributes(attrs, R.styleable.MyEditText) {
                isArdoiseTextField = getBoolean(R.styleable.MyEditText_ardoiseTextField, false)
            }
        }
        if (!isInEditMode) context.applyFontToTextView(this)
    }

    fun setColors(textColor: Int, accentColor: Int, backgroundColor: Int) {
        if (!isArdoiseTextField) {
            background?.mutate()?.applyColorFilter(accentColor)
        }

        // requires android:textCursorDrawable="@null" in xml to color the cursor too
        setTextColor(textColor)
        setHintTextColor(
            if (isArdoiseTextField) context.getArdoiseColor(ArdoiseColor.PLACEHOLDER) else textColor.adjustAlpha(MEDIUM_ALPHA)
        )
        setLinkTextColor(accentColor)
    }
}
