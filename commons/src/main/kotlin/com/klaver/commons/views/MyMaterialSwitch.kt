package com.klaver.commons.views

import com.klaver.commons.extensions.performToggleHaptic
import android.graphics.Color
import android.view.HapticFeedbackConstants
import com.klaver.commons.helpers.getAccentRoles
import com.klaver.commons.helpers.getArdoiseColor
import com.klaver.commons.helpers.ArdoiseColor
import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import androidx.appcompat.content.res.AppCompatResources
import com.google.android.material.materialswitch.MaterialSwitch
import com.klaver.commons.R
import com.klaver.commons.extensions.adjustAlpha
import com.klaver.commons.extensions.applyFontToTextView
import com.klaver.commons.extensions.baseConfig
import com.klaver.commons.extensions.getContrastColor

open class MyMaterialSwitch : MaterialSwitch {
    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle)

    init {
        // Ardoise : la coche du pouce est toujours affichée quand l'interrupteur est activé
        thumbIconDrawable = AppCompatResources.getDrawable(context, R.drawable.ardoise_ic_check)
    }

    @Deprecated("Ardoise : la coche est toujours affichée quand l'interrupteur est activé.")
    @Suppress("UNUSED_PARAMETER")
    fun setShowCheckmark(showCheckmark: Boolean) = Unit

    override fun setChecked(checked: Boolean) {
        val changed = checked != isChecked
        super.setChecked(checked)
        // retour haptique TOGGLE_ON / TOGGLE_OFF (le réglage système « Retour tactile » s'applique)
        if (changed && isAttachedToWindow) {
            performToggleHaptic(checked)
        }
    }

    /** Ardoise : éteint = piste surface-high, bord et pouce line-strong ; allumé = piste accent, pouce on-accent. */
    fun setColors(textColor: Int, accentColor: Int, backgroundColor: Int) {
        val onPrimary = context.getAccentRoles().onAccent
        val outlineColor = context.getArdoiseColor(ArdoiseColor.LINE_STRONG)
        val trackColor = context.getArdoiseColor(ArdoiseColor.SURFACE_HIGH)

        setTextColor(textColor)
        trackTintList = ColorStateList(
            arrayOf(
                intArrayOf(-android.R.attr.state_checked),
                intArrayOf(android.R.attr.state_checked)
            ),
            intArrayOf(trackColor, accentColor)
        )

        thumbTintList = ColorStateList(
            arrayOf(
                intArrayOf(-android.R.attr.state_checked),
                intArrayOf(android.R.attr.state_checked)
            ),
            intArrayOf(outlineColor, onPrimary)
        )

        thumbIconTintList = ColorStateList(
            arrayOf(
                intArrayOf(-android.R.attr.state_checked),
                intArrayOf(android.R.attr.state_checked)
            ),
            intArrayOf(Color.TRANSPARENT, accentColor)
        )

        trackDecorationTintList = ColorStateList(
            arrayOf(
                intArrayOf(-android.R.attr.state_checked),
                intArrayOf(android.R.attr.state_checked)
            ),
            intArrayOf(outlineColor, accentColor)
        )
    }
}
