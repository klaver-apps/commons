package com.klaver.commons.samples.activities

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.klaver.commons.R
import com.klaver.commons.activities.BaseSimpleActivity
import com.klaver.commons.compose.extensions.enableEdgeToEdgeSimple
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.dialogs.ColorPickerDialog
import com.klaver.commons.dialogs.ConfirmationAdvancedDialog
import com.klaver.commons.dialogs.ConfirmationDialog
import com.klaver.commons.dialogs.CreateNewFolderDialog
import com.klaver.commons.dialogs.EnterPasswordDialog
import com.klaver.commons.dialogs.PermissionRequiredDialog
import com.klaver.commons.dialogs.WhatsNewDialog
import com.klaver.commons.extensions.getProperPrimaryColor
import com.klaver.commons.extensions.showPickSecondsDialog
import com.klaver.commons.helpers.AccentChoice
import com.klaver.commons.helpers.THEME_MODE_AUTO
import com.klaver.commons.helpers.THEME_MODE_DARK
import com.klaver.commons.helpers.THEME_MODE_LIGHT
import com.klaver.commons.helpers.accentChoice
import com.klaver.commons.helpers.applyArdoiseThemeMode
import com.klaver.commons.models.Release

/**
 * Banc d'essai des dialogues à vues de Commons (thème XML Ardoise, pas Compose) : chaque bouton ouvre un
 * dialogue tel que les apps l'ouvrent. Sert à vérifier qu'aucun ne plante au gonflage (DialogTitle,
 * sélecteurs, sheets) en clair, en sombre, en contraste élevé et avec chaque accent.
 *
 * Pilotable par adb sans toucher l'écran :
 * `adb shell am start -n com.klaver.commons.samples/.activities.ViewDialogsActivity --es open confirm_destructive`
 * Extras : `open` (clé d'un dialogue, voir [dialogs]), `hc` (booléen : surcouche de contraste élevé forcée),
 * `accent` (MINT, OCEAN, LAVENDER, CORAL, AMBER, SYSTEM : surcouche d'accent forcée, sans rien enregistrer),
 * `mode` (light, dark, auto : thème de l'app samples seule, via [applyArdoiseThemeMode] ; à passer sans `open`,
 * car le changement recrée l'activité).
 */
class ViewDialogsActivity : BaseSimpleActivity() {

    private val dialogs: List<Pair<String, () -> Unit>> by lazy {
        listOf(
            "confirm_simple" to { confirmSimple() },
            "confirm_destructive" to { confirmDestructive() },
            "confirm_untitled" to { ConfirmationDialog(this) {} },
            "confirm_advanced" to { ConfirmationAdvancedDialog(this) {} },
            "material_builder" to { materialBuilder() },
            "input_folder" to { CreateNewFolderDialog(this, cacheDir.path) {} },
            "input_password" to { EnterPasswordDialog(this, callback = {}, cancelCallback = {}) },
            "radio" to { radio() },
            "seconds" to { showPickSecondsDialog(curSeconds = 60) {} },
            "permission" to { PermissionRequiredDialog(this, R.string.permission_notifications_reminders, {}) },
            "color" to { ColorPickerDialog(this, getProperPrimaryColor()) { _, _ -> } },
            "whats_new" to { WhatsNewDialog(this, listOf(Release(1, R.string.temporarily_show_hidden))) },
            "date_mydialogtheme" to { datePicker() },
            "time_mydialogtheme" to { timePicker() },
            "time_material" to { materialTimePicker() },
            "sheet_chooser" to { sheetChooser() },
            "sheet_plain" to { plainSheet() },
            "popup_menu" to { popupMenu() },
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyForcedOverlays()
        enableEdgeToEdgeSimple()
        setContent {
            AppThemeSurface {
                DialogButtons()
            }
        }

        when (intent.getStringExtra(EXTRA_MODE)) {
            "light" -> applyArdoiseThemeMode(THEME_MODE_LIGHT)
            "dark" -> applyArdoiseThemeMode(THEME_MODE_DARK)
            "auto" -> applyArdoiseThemeMode(THEME_MODE_AUTO)
        }

        val toOpen = intent.getStringExtra(EXTRA_OPEN)
        if (savedInstanceState == null && toOpen != null) {
            window.decorView.post { dialogs.firstOrNull { it.first == toOpen }?.second?.invoke() }
        }
    }

    /** Contraste élevé et accent forcés par les extras, pour tester les surcouches sans changer de réglage. */
    private fun applyForcedOverlays() {
        val accentName = intent.getStringExtra(EXTRA_ACCENT)
        val accent = AccentChoice.entries.firstOrNull { it.name == accentName }
        val highContrast = intent.getBooleanExtra(EXTRA_HIGH_CONTRAST, false)
        if (highContrast) {
            theme.applyStyle(R.style.ThemeOverlay_Ardoise_HighContrast, true)
        }

        if (accent != null || highContrast) {
            val choice = accent ?: accentChoice
            theme.applyStyle(if (highContrast) choice.themeOverlayHighContrast else choice.themeOverlay, true)
        }
    }

    @Composable
    private fun DialogButtons() {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeButton("theme_light", THEME_MODE_LIGHT)
            ThemeButton("theme_dark", THEME_MODE_DARK)
            ThemeButton("theme_auto", THEME_MODE_AUTO)
            dialogs.forEach { (key, open) ->
                Button(onClick = open, modifier = Modifier.fillMaxWidth()) {
                    Text(key)
                }
            }
        }
    }

    @Composable
    private fun ThemeButton(label: String, mode: Int) {
        Button(onClick = { applyArdoiseThemeMode(mode) }, modifier = Modifier.fillMaxWidth()) {
            Text(label)
        }
    }

    override fun getAppIconIDs() = arrayListOf<Int>()

    override fun getAppLauncherName() = getString(com.klaver.commons.samples.R.string.commons_app_name)

    override fun getRepositoryName() = "General-Discussion"

    companion object {
        const val EXTRA_OPEN = "open"
        const val EXTRA_HIGH_CONTRAST = "hc"
        const val EXTRA_ACCENT = "accent"
        const val EXTRA_MODE = "mode"
    }
}
