package com.klaver.commons.helpers

import android.content.Context
import android.graphics.Typeface
import androidx.annotation.IntegerRes
import androidx.core.content.res.ResourcesCompat
import com.klaver.commons.R
import java.io.File

/**
 * Ardoise : une seule famille, Figtree (res/font/figtree.xml, police variable). Les thèmes XML et Compose
 * l'appliquent déjà ; cet utilitaire sert aux vues créées dans le code et aux dessins sur Canvas.
 * L'ancienne police personnalisée de Fossify (import d'un fichier, monospace) n'existe plus.
 */
object FontHelper {
    private const val REGULAR_WEIGHT = 400
    private var cachedTypeface: Typeface? = null
    private val weightedTypefaces = mutableMapOf<Int, Typeface>()

    /** Figtree en graisse 400. Les paramètres sont conservés pour compatibilité et ignorés. */
    @Suppress("UNUSED_PARAMETER")
    fun getTypeface(
        context: Context,
        fontType: Int? = null,
        fontFileName: String? = null
    ): Typeface {
        cachedTypeface?.let { return it }
        val family = ResourcesCompat.getFont(context, R.font.figtree) ?: return Typeface.DEFAULT
        return Typeface.create(family, REGULAR_WEIGHT, false).also { cachedTypeface = it }
    }

    /**
     * Figtree dans une graisse Ardoise, pour les vues dont la graisse change selon l'état (une conversation non lue,
     * par exemple). [weightRes] est un des jetons `R.integer.ardoise_weight_*` (400 à 700).
     */
    fun getWeightedTypeface(context: Context, @IntegerRes weightRes: Int, italic: Boolean = false): Typeface {
        val weight = context.resources.getInteger(weightRes)
        val key = if (italic) -weight else weight
        return weightedTypefaces.getOrPut(key) {
            val family = ResourcesCompat.getFont(context, R.font.figtree) ?: Typeface.DEFAULT
            Typeface.create(family, weight, italic)
        }
    }

    fun clearCache() {
        cachedTypeface = null
        weightedTypefaces.clear()
    }

    @Deprecated("Ardoise : plus de police importée.")
    fun getFontsDir(context: Context): File {
        return File(context.filesDir, "fonts").apply {
            if (!exists()) mkdirs()
        }
    }

    @Deprecated("Ardoise : plus de police importée.")
    @Suppress("UNUSED_PARAMETER", "FunctionOnlyReturningConstant") // API conservée pour les apps
    fun saveFontData(context: Context, fontData: ByteArray, fileName: String): Boolean = false

    @Deprecated("Ardoise : plus de police importée.")
    @Suppress("UNUSED_PARAMETER", "FunctionOnlyReturningConstant") // API conservée pour les apps
    fun getFontData(context: Context, fileName: String): ByteArray? = null

    @Deprecated("Ardoise : plus de police importée.")
    @Suppress("UNUSED_PARAMETER", "FunctionOnlyReturningConstant") // API conservée pour les apps
    fun deleteFont(context: Context, fileName: String): Boolean = true
}
