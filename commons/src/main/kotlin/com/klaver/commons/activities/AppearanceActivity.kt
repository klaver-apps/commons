package com.klaver.commons.activities

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.klaver.commons.R
import com.klaver.commons.compose.components.ardoise.ArdoiseAccentPicker
import com.klaver.commons.compose.components.ardoise.ArdoiseListGroup
import com.klaver.commons.compose.components.ardoise.ArdoiseListRow
import com.klaver.commons.compose.components.ardoise.ArdoiseRowTrailing
import com.klaver.commons.compose.components.ardoise.ArdoiseSegmentedControl
import com.klaver.commons.compose.extensions.enableEdgeToEdgeSimple
import com.klaver.commons.compose.lists.SimpleColumnScaffold
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.extensions.baseConfig
import com.klaver.commons.helpers.AccentChoice
import com.klaver.commons.helpers.THEME_MODE_AUTO
import com.klaver.commons.helpers.THEME_MODE_DARK
import com.klaver.commons.helpers.THEME_MODE_LIGHT
import com.klaver.commons.helpers.applyArdoiseThemeMode

/**
 * Réglages › Apparence, le seul réglage visuel propre aux apps Ardoise : Thème (Automatique, Sombre, Clair)
 * et Couleur d'accent (« Fond d'écran » par défaut). Les deux s'appliquent tout de suite, cet écran compris.
 * La taille du texte, les animations et le retour tactile restent ceux du téléphone.
 */
class AppearanceActivity : BaseComposeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()
        setContent {
            AppThemeSurface {
                AppearanceScreen(
                    goBack = ::finish,
                    initialThemeMode = baseConfig.themeMode,
                    onThemeModeChange = { mode ->
                        baseConfig.themeMode = mode
                        // le système recrée l'écran avec le nouveau mode, écran de lancement compris
                        applyArdoiseThemeMode(mode)
                    },
                    initialAccent = AccentChoice.fromId(baseConfig.accentChoice),
                    onAccentChange = { choice ->
                        // the Compose theme observes this setting: the screen recolors in place, no recreate()
                        baseConfig.accentChoice = choice.id
                    },
                    openDisplaySettings = { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) },
                )
            }
        }
    }
}

private val THEME_MODES = listOf(THEME_MODE_AUTO, THEME_MODE_DARK, THEME_MODE_LIGHT)

@Composable
private fun AppearanceScreen(
    goBack: () -> Unit,
    initialThemeMode: Int,
    onThemeModeChange: (Int) -> Unit,
    initialAccent: AccentChoice,
    onAccentChange: (AccentChoice) -> Unit,
    openDisplaySettings: () -> Unit,
) {
    var themeIndex by remember { mutableIntStateOf(THEME_MODES.indexOf(initialThemeMode).coerceAtLeast(0)) }
    var accent by remember { mutableStateOf(initialAccent) }
    SimpleColumnScaffold(title = stringResource(R.string.appearance), goBack = goBack) {
        val themeLabel = stringResource(R.string.theme_mode)
        ArdoiseListGroup(header = themeLabel) {
            ArdoiseSegmentedControl(
                options = listOf(
                    stringResource(R.string.theme_mode_auto),
                    stringResource(R.string.theme_mode_dark),
                    stringResource(R.string.theme_mode_light),
                ),
                selectedIndex = themeIndex,
                onSelect = { index ->
                    themeIndex = index
                    onThemeModeChange(THEME_MODES[index])
                },
                label = themeLabel,
                modifier = Modifier.padding(ArdoiseSpacing.s3),
            )
        }
        ArdoiseListGroup(header = stringResource(R.string.accent_color)) {
            ArdoiseAccentPicker(
                selected = accent,
                onSelect = { choice ->
                    accent = choice
                    onAccentChange(choice)
                },
            )
        }
        ArdoiseListGroup(footer = stringResource(R.string.appearance_footer)) {
            ArdoiseListRow(
                title = stringResource(R.string.open_system_display_settings),
                leadingIcon = painterResource(R.drawable.ardoise_ic_tune),
                trailing = ArdoiseRowTrailing.Chevron,
                onClick = openDisplaySettings,
            )
        }
    }
}
