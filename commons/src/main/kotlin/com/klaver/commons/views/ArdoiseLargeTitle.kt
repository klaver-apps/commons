package com.klaver.commons.views

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.widget.TextView
import com.klaver.commons.R

/**
 * Grand titre Ardoise d'un écran racine : le nom de l'app au-dessus du champ de recherche, en large-title
 * (style [R.style.Widget_Ardoise_LargeTitle]). [MySearchMenu.addLargeTitle] le crée en code ; une app dont la barre
 * du haut n'est pas un [MySearchMenu] le place dans sa mise en page, pour un titre identique d'une app à l'autre.
 *
 * TextView du framework, comme le titre de Contacts : la graisse 700 de Figtree vient de `android:textFontWeight`.
 */
@SuppressLint("AppCompatCustomView")
class ArdoiseLargeTitle @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : TextView(context, attrs, 0, R.style.Widget_Ardoise_LargeTitle)
