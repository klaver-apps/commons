package com.klaver.commons.compose.extensions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.klaver.commons.R
import com.klaver.commons.compose.alert_dialog.rememberAlertDialogState
import com.klaver.commons.dialogs.ConfirmationAlertDialog

@Deprecated("Klaver : contrôle anti-« version modifiée » de Fossify supprimé, ne fait plus rien.")
@Composable
fun FakeVersionCheck() = Unit

@Composable
fun CheckAppOnSdCard() {
    val context = LocalContext.current.getComponentActivity()
    val confirmationDialogAlertDialogState = rememberAlertDialogState().apply {
        DialogMember {
            ConfirmationAlertDialog(
                alertDialogState = this,
                messageId = R.string.app_on_sd_card,
                positive = R.string.close,
                negative = null
            ) {}
        }
    }
    LaunchedEffect(Unit) {
        context.appOnSdCardCheckCompose(confirmationDialogAlertDialogState::show)
    }
}
