package com.klaver.commons.extensions

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED
import android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED
import android.content.res.Configuration
import android.view.ViewGroup
import androidx.loader.content.CursorLoader
import com.klaver.commons.R
import com.klaver.commons.helpers.ArdoiseColor
import com.klaver.commons.helpers.getAccentRoles
import com.klaver.commons.helpers.getArdoiseColor
import com.klaver.commons.helpers.FontHelper
import com.klaver.commons.helpers.MyContentProvider
import com.klaver.commons.helpers.appIconColorStrings
import com.klaver.commons.helpers.ensureBackgroundThread
import com.klaver.commons.models.GlobalConfig
import com.klaver.commons.views.MyAppCompatCheckbox
import com.klaver.commons.views.MyAppCompatSpinner
import com.klaver.commons.views.MyAutoCompleteTextView
import com.klaver.commons.views.MyButton
import com.klaver.commons.views.MyCompatRadioButton
import com.klaver.commons.views.MyEditText
import com.klaver.commons.views.MyFloatingActionButton
import com.klaver.commons.views.MyMaterialSwitch
import com.klaver.commons.views.MySeekBar
import com.klaver.commons.views.MyTextInputLayout
import com.klaver.commons.views.MyTextView
import java.io.File

@Deprecated("Ardoise : un seul thème, qui suit toujours le téléphone.", ReplaceWith("true"))
@Suppress("FunctionOnlyReturningConstant") // API conservée pour les apps
fun Context.isDynamicTheme() = true

@Deprecated("Ardoise : le thème « Noir et blanc » est remplacé par le contraste élevé.", ReplaceWith("false"))
@Suppress("FunctionOnlyReturningConstant") // API conservée pour les apps
fun Context.isBlackAndWhiteTheme(): Boolean = false

@Deprecated("Ardoise : le thème « Blanc » n'existe plus.", ReplaceWith("false"))
@Suppress("FunctionOnlyReturningConstant") // API conservée pour les apps
fun Context.isWhiteTheme(): Boolean = false

fun Context.isSystemInDarkMode() = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_YES != 0

@Deprecated("Ardoise : minSdk 36, le thème dynamique existe toujours.", ReplaceWith("false"))
@Suppress("FunctionOnlyReturningConstant") // API conservée pour les apps
fun Context.isAutoTheme() = false

/** Texte principal : jeton Ardoise `ink`. */
fun Context.getProperTextColor() = getArdoiseColor(ArdoiseColor.INK)

/** Fond d'écran : jeton Ardoise `bg`. */
fun Context.getProperBackgroundColor() = getArdoiseColor(ArdoiseColor.BG)

/** Accent : choix de Réglages › Apparence, ou couleur du téléphone (Material You). */
fun Context.getProperPrimaryColor() = getAccentRoles().accent

/** Texte et icônes posés sur l'accent : rôle `on-accent`. */
fun Context.getProperOnPrimaryColor() = getAccentRoles().onAccent

fun Context.getProperStatusBarColor() = getProperBackgroundColor()

// get the color of the status bar with material activity, if the layout is scrolled down a bit
// Ardoise : une barre du haut défilée prend le jeton `bar`, jamais l'accent.
fun Context.getColoredMaterialStatusBarColor(): Int = getArdoiseColor(ArdoiseColor.BAR)

fun Context.updateTextColors(viewGroup: ViewGroup) {
    val textColor = getProperTextColor()
    val backgroundColor = getProperBackgroundColor()
    val accentColor = getProperPrimaryColor()

    val cnt = viewGroup.childCount
    (0 until cnt).map { viewGroup.getChildAt(it) }.forEach {
        when (it) {
            is MyTextView -> it.setColors(textColor, accentColor, backgroundColor)
            is MyAppCompatSpinner -> it.setColors(textColor, accentColor, backgroundColor)
            is MyCompatRadioButton -> it.setColors(textColor, accentColor, backgroundColor)
            is MyAppCompatCheckbox -> it.setColors(textColor, accentColor, backgroundColor)
            is MyMaterialSwitch -> it.setColors(textColor, accentColor, backgroundColor)
            is MyEditText -> it.setColors(textColor, accentColor, backgroundColor)
            is MyAutoCompleteTextView -> it.setColors(textColor, accentColor, backgroundColor)
            is MyFloatingActionButton -> it.setColors(textColor, accentColor, backgroundColor)
            is MySeekBar -> it.setColors(textColor, accentColor, backgroundColor)
            is MyButton -> it.setColors(textColor, accentColor, backgroundColor)
            is MyTextInputLayout -> it.setColors(textColor, accentColor, backgroundColor)
            is ViewGroup -> updateTextColors(it)
        }
    }
}

fun Context.getTimePickerDialogTheme() = R.style.MyDialogTheme

fun Context.getDatePickerDialogTheme() = R.style.MyDialogTheme

fun Context.getPopupMenuTheme(): Int = R.style.AppTheme_YouPopupMenuStyle

/**
 * Synchronise les réglages partagés par l'app Fossify « Thank You ». Ardoise : seules les unités de
 * stockage restent importées ; couleurs, police et coches ne sont plus personnalisables.
 */
fun Context.syncGlobalConfig(callback: (() -> Unit)? = null) {
    if (canAccessGlobalConfig()) {
        withGlobalConfig {
            baseConfig.useBinaryStorageUnits = it?.useBinaryStorageUnits ?: false
            callback?.invoke()
        }
    } else {
        baseConfig.useBinaryStorageUnits = false
        callback?.invoke()
    }
}

fun Context.withGlobalConfig(callback: (globalConfig: GlobalConfig?) -> Unit) {
    if (!isThankYouInstalled()) {
        callback(null)
    } else {
        val cursorLoader = getMyContentProviderCursorLoader()
        ensureBackgroundThread {
            callback(getGlobalConfig(cursorLoader))
        }
    }
}

fun Context.getGlobalConfig(cursorLoader: CursorLoader): GlobalConfig? {
    val cursor = cursorLoader.loadInBackground()
    cursor?.use {
        if (cursor.moveToFirst()) {
            try {
                return GlobalConfig(
                    themeType = cursor.getIntValue(MyContentProvider.COL_THEME_TYPE),
                    textColor = cursor.getIntValue(MyContentProvider.COL_TEXT_COLOR),
                    backgroundColor = cursor.getIntValue(MyContentProvider.COL_BACKGROUND_COLOR),
                    primaryColor = cursor.getIntValue(MyContentProvider.COL_PRIMARY_COLOR),
                    accentColor = cursor.getIntValue(MyContentProvider.COL_ACCENT_COLOR),
                    appIconColor = cursor.getIntValue(MyContentProvider.COL_APP_ICON_COLOR),
                    showCheckmarksOnSwitches = cursor.getIntValue(MyContentProvider.COL_SHOW_CHECKMARKS_ON_SWITCHES) != 0,
                    lastUpdatedTS = cursor.getIntValue(MyContentProvider.COL_LAST_UPDATED_TS),
                    fontType = cursor.getIntValueOr(MyContentProvider.COL_FONT_TYPE, -1),
                    fontName = cursor.getStringValueOr(MyContentProvider.COL_FONT_NAME, ""),
                    useBinaryStorageUnits = cursor.getIntValueOr(MyContentProvider.COL_USE_BINARY_STORAGE_UNITS, 0) != 0
                )
            } catch (_: Exception) {
            }
        }
    }
    return null
}

fun Context.ensureFontPresentLocally(fontName: String): Boolean {
    if (fontName.isEmpty()) return false
    val localFile = File(FontHelper.getFontsDir(this), fontName)
    if (localFile.exists()) return true

    val fontUri = MyContentProvider.FONTS_URI.buildUpon()
        .appendPath(fontName)
        .build()

    return try {
        contentResolver.openInputStream(fontUri)?.use { input ->
            localFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } != null
    } catch (_: Exception) {
        false
    }
}

fun Context.checkAppIconColor() {
    val appId = baseConfig.appId
    if (appId.isNotEmpty() && baseConfig.lastIconColor != baseConfig.appIconColor) {
        getAppIconColors().forEachIndexed { index, color ->
            toggleAppIconColor(appId, index, color, false)
        }

        getAppIconColors().forEachIndexed { index, color ->
            if (baseConfig.appIconColor == color) {
                toggleAppIconColor(appId, index, color, true)
            }
        }
    }
}

fun Context.toggleAppIconColor(appId: String, colorIndex: Int, color: Int, enable: Boolean) {
    val className = "${appId.removeSuffix(".debug")}.activities.SplashActivity${appIconColorStrings[colorIndex]}"
    val state = if (enable) COMPONENT_ENABLED_STATE_ENABLED else COMPONENT_ENABLED_STATE_DISABLED
    try {
        packageManager.setComponentEnabledSetting(ComponentName(appId, className), state, PackageManager.DONT_KILL_APP)
        if (enable) {
            baseConfig.lastIconColor = color
        }
    } catch (e: Exception) {
        showErrorToast(e)
    }
}

fun Context.getAppIconColors() = resources.getIntArray(R.array.md_app_icon_colors).toCollection(ArrayList())

/** Barre de navigation du bas : jeton Ardoise `bar`. */
fun Context.getBottomNavigationBackgroundColor(): Int = getArdoiseColor(ArdoiseColor.BAR)

/** Dialogues, sheets et menus : jeton Ardoise `surface-raised`. */
fun Context.getDialogBackgroundColor(): Int = getArdoiseColor(ArdoiseColor.SURFACE_RAISED)