package com.klaver.commons.views

import com.klaver.commons.helpers.getArdoiseColor
import com.klaver.commons.helpers.ArdoiseColor
import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import com.google.android.material.textfield.TextInputLayout
import com.klaver.commons.extensions.adjustAlpha
import com.klaver.commons.extensions.value
import com.klaver.commons.helpers.FontHelper
import com.klaver.commons.helpers.HIGHER_ALPHA
import com.klaver.commons.helpers.MEDIUM_ALPHA

open class MyTextInputLayout : TextInputLayout {
    constructor(context: Context) : super(context) {
        applyCustomFont()
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        applyCustomFont()
    }

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle) {
        applyCustomFont()
    }

    private fun applyCustomFont() {
        if (isInEditMode) return
        typeface = FontHelper.getTypeface(context)
    }

    // we need to use reflection to make some colors work well
    fun setColors(textColor: Int, accentColor: Int, backgroundColor: Int) {
        try {
            editText!!.setTextColor(textColor)
            editText!!.backgroundTintList = ColorStateList.valueOf(accentColor)

            // Ardoise : texte indicatif en `placeholder`, contour au repos en line-strong, accent au focus
            val placeholderColor = context.getArdoiseColor(ArdoiseColor.PLACEHOLDER)
            val hintColor = if (editText!!.value.isEmpty()) placeholderColor else textColor
            val defaultTextColor = TextInputLayout::class.java.getDeclaredField("defaultHintTextColor")
            defaultTextColor.isAccessible = true
            defaultTextColor.set(this, ColorStateList(arrayOf(intArrayOf(0)), intArrayOf(hintColor)))

            val focusedTextColor = TextInputLayout::class.java.getDeclaredField("focusedTextColor")
            focusedTextColor.isAccessible = true
            focusedTextColor.set(this, ColorStateList(arrayOf(intArrayOf(0)), intArrayOf(accentColor)))

            val defaultHintTextColor = context.getArdoiseColor(ArdoiseColor.LINE_STRONG)
            val boxColorState = ColorStateList(
                arrayOf(
                    intArrayOf(android.R.attr.state_active),
                    intArrayOf(android.R.attr.state_focused)
                ),
                intArrayOf(
                    defaultHintTextColor,
                    accentColor
                )
            )

            setEndIconTintList(ColorStateList(arrayOf(intArrayOf(0)), intArrayOf(hintColor)))
            setBoxStrokeColorStateList(boxColorState)
            defaultTextColor.set(this, ColorStateList(arrayOf(intArrayOf(0)), intArrayOf(defaultHintTextColor)))
            setHelperTextColor(ColorStateList.valueOf(context.getArdoiseColor(ArdoiseColor.INK_SECONDARY)))
        } catch (e: Exception) {
        }
    }
}
