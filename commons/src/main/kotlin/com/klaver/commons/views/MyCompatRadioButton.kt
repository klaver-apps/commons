package com.klaver.commons.views

import com.klaver.commons.R
import com.klaver.commons.helpers.getArdoiseColor
import com.klaver.commons.helpers.ArdoiseColor
import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatRadioButton
import com.klaver.commons.extensions.adjustAlpha
import com.klaver.commons.extensions.applyFontToTextView

open class MyCompatRadioButton : AppCompatRadioButton {
    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle) {
        init()
    }

    private fun init() {
        minimumHeight = resources.getDimensionPixelSize(R.dimen.ardoise_touch_min)
    }

    fun setColors(textColor: Int, accentColor: Int, backgroundColor: Int) {
        setTextColor(textColor)
        val colorStateList = ColorStateList(
            arrayOf(
                intArrayOf(-android.R.attr.state_checked),
                intArrayOf(android.R.attr.state_checked)
            ),
            intArrayOf(context.getArdoiseColor(ArdoiseColor.LINE_STRONG), accentColor)
        )
        supportButtonTintList = colorStateList
    }
}
