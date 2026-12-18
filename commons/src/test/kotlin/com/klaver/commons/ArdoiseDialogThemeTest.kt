package com.klaver.commons

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.test.core.app.ApplicationProvider
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.klaver.commons.helpers.AccentChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import com.google.android.material.R as MaterialR

/**
 * Inflates the view-based dialogs of Commons with the real theme stack of an app activity (AppTheme.Ardoise, then
 * high contrast, then accent, like applyArdoiseThemeOverlays()): light / dark × standard / high contrast × each
 * accent.
 *
 * Guards against the crash "Failed to resolve attribute … 0x1010036": ThemeOverlay.App.MaterialAlertDialog redefined
 * android:textColorPrimary as ?android:attr/textColorPrimary (circular reference), and every Material dialog crashed
 * when inflating DialogTitle.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [36])
class ArdoiseDialogThemeTest(
    private val night: Boolean,
    private val highContrast: Boolean,
    private val accent: AccentChoice,
) {

    @Before
    fun setUp() {
        if (night) {
            RuntimeEnvironment.setQualifiers("+night")
        }
    }

    /** The context of an app activity, overlays included. */
    private fun activityContext(): Context {
        val application = ApplicationProvider.getApplicationContext<Context>()
        val context = ContextThemeWrapper(application, R.style.AppTheme_Ardoise)
        if (highContrast) {
            context.theme.applyStyle(R.style.ThemeOverlay_Ardoise_HighContrast, true)
        }

        context.theme.applyStyle(if (highContrast) accent.themeOverlayHighContrast else accent.themeOverlay, true)
        return context
    }

    private fun color(standard: Int, highContrastColor: Int) =
        activityContext().getColor(if (highContrast) highContrastColor else standard)

    @Test
    fun materialDialogThemeResolvesTextAndSurfaceColors() {
        val dialogContext = ContextThemeWrapper(activityContext(), R.style.ThemeOverlay_App_MaterialAlertDialog)
        val attrs = mapOf(
            "android:textColorPrimary" to android.R.attr.textColorPrimary,
            "android:textColorSecondary" to android.R.attr.textColorSecondary,
            "android:textColor" to android.R.attr.textColor,
            "colorOnSurface" to MaterialR.attr.colorOnSurface,
            "colorOnSurfaceVariant" to MaterialR.attr.colorOnSurfaceVariant,
            "colorSurface" to MaterialR.attr.colorSurface,
            "colorPrimary" to androidx.appcompat.R.attr.colorPrimary,
        )

        attrs.forEach { (name, attr) ->
            val value = TypedValue()
            val found = dialogContext.theme.resolveAttribute(attr, value, true)
            assertTrue("$name introuvable dans le thème de dialogue", found)
            assertNotEquals("$name ne se résout pas (référence circulaire ?)", TypedValue.TYPE_ATTRIBUTE, value.type)
        }
    }

    @Test
    fun materialAlertDialogInflatesWithArdoiseColors() {
        val dialog = MaterialAlertDialogBuilder(activityContext())
            .setTitle("Titre")
            .setMessage("Corps")
            .setPositiveButton("Confirmer", null)
            .setNegativeButton("Annuler", null)
            .create()
        dialog.create()

        val title = dialog.findViewById<TextView>(androidx.appcompat.R.id.alertTitle)
        val message = dialog.findViewById<TextView>(android.R.id.message)
        assertNotNull(title)
        assertNotNull(message)
        assertEquals("titre en ink", color(R.color.ardoise_ink, R.color.ardoise_ink_hc), title!!.currentTextColor)
        assertEquals(
            "corps en ink-secondary",
            color(R.color.ardoise_ink_secondary, R.color.ardoise_ink_secondary_hc),
            message!!.currentTextColor
        )
    }

    @Test
    fun appCompatAlertDialogInflates() {
        AlertDialog.Builder(activityContext()).setTitle("Titre").setMessage("Corps").create().create()
    }

    @Test
    fun pickersWithMyDialogThemeInflate() {
        DatePickerDialog(activityContext(), R.style.MyDialogTheme, null, YEAR, 0, 1).create()
        TimePickerDialog(activityContext(), R.style.MyDialogTheme, null, HOUR, 0, true).create()
    }

    @Test
    fun bottomSheetDialogInflates() {
        BottomSheetDialog(activityContext()).apply {
            setContentView(TextView(context).apply { text = "Contenu" })
            create()
        }
    }

    companion object {
        private const val YEAR = 2026
        private const val HOUR = 12

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "nuit={0} contraste={1} accent={2}")
        fun variants(): List<Array<Any>> = buildList {
            for (night in listOf(false, true)) {
                for (highContrast in listOf(false, true)) {
                    AccentChoice.entries.forEach { add(arrayOf(night, highContrast, it)) }
                }
            }
        }
    }
}
