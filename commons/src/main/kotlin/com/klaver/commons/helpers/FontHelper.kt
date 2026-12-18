package com.klaver.commons.helpers

import android.content.Context
import android.graphics.Typeface
import androidx.annotation.IntegerRes
import androidx.core.content.res.ResourcesCompat
import com.klaver.commons.R
import java.io.File

/**
 * A single family, Figtree (res/font/figtree.xml, variable font). The XML and Compose themes already apply it; this
 * helper serves views created in code and drawings on a Canvas. The former custom font of the original (file import,
 * monospace) no longer exists.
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
     * Figtree in one of the design weights, for views whose weight changes with their state (an unread conversation,
     * for example). [weightRes] is one of the `R.integer.ardoise_weight_*` tokens (400 to 700).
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
