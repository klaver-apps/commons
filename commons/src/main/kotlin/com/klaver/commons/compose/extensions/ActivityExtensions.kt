package com.klaver.commons.compose.extensions

import android.app.Activity
import android.content.Context
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.klaver.commons.extensions.baseConfig
import com.klaver.commons.extensions.getInternalStoragePath
import com.klaver.commons.extensions.isAppInstalledOnSDCard
import com.klaver.commons.extensions.random
import com.klaver.commons.extensions.showAutomaticSupportPromptIfEligible
import com.klaver.commons.extensions.updateSDCardPath
import com.klaver.commons.helpers.isOreoMr1Plus
import com.klaver.commons.models.Release

fun ComponentActivity.appLaunchedCompose(
    appId: String,
) {
    baseConfig.internalStoragePath = getInternalStoragePath()
    updateSDCardPath()
    baseConfig.appId = appId
    // Ardoise : plus de bascule des alias d'icône (couleur d'icône fixe, voir checkAppIconColor)
    baseConfig.appRunCount++
    showAutomaticSupportPromptIfEligible()
}

fun ComponentActivity.checkWhatsNewCompose(releases: List<Release>, currVersion: Int, showWhatsNewDialog: (List<Release>) -> Unit) {
    if (baseConfig.lastVersion == 0) {
        baseConfig.lastVersion = currVersion
        return
    }

    val newReleases = arrayListOf<Release>()
    releases.filterTo(newReleases) { it.id > baseConfig.lastVersion }

    if (newReleases.isNotEmpty()) {
        showWhatsNewDialog(newReleases)
    }

    baseConfig.lastVersion = currVersion
}

const val DEVELOPER_PLAY_STORE_URL = "https://play.google.com/store/apps/dev?id=7297838378654322558"
@Deprecated("Klaver : contrôle anti-« version modifiée » de Fossify supprimé, ne fait plus rien.")
@Suppress("UnusedReceiverParameter", "UNUSED_PARAMETER")
fun Context.fakeVersionCheck(
    showConfirmationDialog: () -> Unit
) = Unit

fun ComponentActivity.appOnSdCardCheckCompose(
    showConfirmationDialog: () -> Unit
) {
    if (!baseConfig.wasAppOnSDShown && isAppInstalledOnSDCard()) {
        baseConfig.wasAppOnSDShown = true
        showConfirmationDialog()
    }
}

fun Activity.setShowWhenLockedCompat(showWhenLocked: Boolean) {
    if (isOreoMr1Plus()) {
        setShowWhenLocked(showWhenLocked)
    } else {
        val flagsToUpdate =
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
        if (showWhenLocked) {
            window.addFlags(flagsToUpdate)
        } else {
            window.clearFlags(flagsToUpdate)
        }
    }
}

fun Activity.setTurnScreenOnCompat(turnScreenOn: Boolean) {
    if (isOreoMr1Plus()) {
        setTurnScreenOn(turnScreenOn)
    } else {
        val flagToUpdate = WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        if (turnScreenOn) {
            window.addFlags(flagToUpdate)
        } else {
            window.clearFlags(flagToUpdate)
        }
    }
}

fun Activity.setFullscreenCompat(fullScreen: Boolean) {
    if (isOreoMr1Plus()) {
        // c'est l'utilisateur qui entre en plein écran et qui en sort : on ne masque que si c'est demandé
        val controller = WindowCompat.getInsetsController(window, window.decorView.rootView)
        if (fullScreen) {
            controller.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
    } else {
        val flagToUpdate = WindowManager.LayoutParams.FLAG_FULLSCREEN
        if (fullScreen) {
            window.addFlags(flagToUpdate)
        } else {
            window.clearFlags(flagToUpdate)
        }
    }
}
