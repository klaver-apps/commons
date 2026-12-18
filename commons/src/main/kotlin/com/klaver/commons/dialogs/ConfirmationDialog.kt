package com.klaver.commons.dialogs

import android.app.Activity
import android.content.DialogInterface
import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import com.klaver.commons.R
import com.klaver.commons.compose.alert_dialog.*
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.compose.theme.SimpleTheme
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme
import com.klaver.commons.databinding.DialogMessageBinding
import com.klaver.commons.extensions.getAlertDialogBuilder
import com.klaver.commons.extensions.setupDialogStuff
import com.klaver.commons.helpers.ArdoiseColor
import com.klaver.commons.helpers.getArdoiseColor

/**
 * A simple dialog without any view, just a messageId, a positive button and optionally a negative button.
 *
 * The title is the question, the body the consequence, the positive button repeats the verb ("Delete"), never "OK"
 * nor "Yes / No". Only the positive button triggers [callback]; Cancel, Back and touching outside the dialog call
 * [onCancel].
 *
 * @param activity has to be activity context to avoid some Theme.AppCompat issues
 * @param message the dialogs message, can be any String. If empty, messageId is used
 * @param messageId the dialogs messageId ID. Used only if message is empty
 * @param positive positive buttons text ID: a precise verb ("Delete", "Restore")
 * @param negative negative buttons text ID (optional)
 * @param destructive confirmation of an irreversible action: red button, the scrim does not dismiss
 * @param onCancel called when the user cancels (negative button, Back, touch outside the dialog)
 * @param callback called only by the positive button
 */
class ConfirmationDialog(
    activity: Activity,
    message: String = "",
    messageId: Int = R.string.proceed_with_deletion,
    positive: Int = R.string.confirm,
    negative: Int = R.string.cancel,
    val cancelOnTouchOutside: Boolean = true,
    dialogTitle: String = "",
    destructive: Boolean = false,
    onCancel: (() -> Unit)? = null,
    val callback: () -> Unit
) {
    private var dialog: AlertDialog? = null
    private var confirmed = false

    init {
        val view = DialogMessageBinding.inflate(activity.layoutInflater, null, false)
        view.message.text = message.ifEmpty { activity.resources.getString(messageId) }

        val builder = activity.getAlertDialogBuilder()
            .setPositiveButton(positive) { _, _ -> dialogConfirmed() }
            .setOnDismissListener {
                if (!confirmed) {
                    onCancel?.invoke()
                }
            }

        if (negative != 0) {
            builder.setNegativeButton(negative, null)
        }

        builder.apply {
            activity.setupDialogStuff(view.root, this, titleText = dialogTitle, cancelOnTouchOutside = cancelOnTouchOutside) { alertDialog ->
                dialog = alertDialog
                if (destructive) {
                    // le voile ne ferme pas une confirmation destructrice ; Retour l'annule toujours
                    alertDialog.setCanceledOnTouchOutside(false)
                    alertDialog.getButton(DialogInterface.BUTTON_POSITIVE)
                        ?.setTextColor(activity.getArdoiseColor(ArdoiseColor.DANGER))
                }
            }
        }
    }

    private fun dialogConfirmed() {
        confirmed = true
        dialog?.dismiss()
        callback()
    }
}

/**
 * Compose confirmation dialog. Only the confirm button triggers [callback]; the dismiss button, Back and touching
 * outside the dialog call [onCancel] and never confirm.
 *
 * Title in `title` (the question), body in `body` ink-secondary (the consequence), confirm button = the verb;
 * [destructive] makes it red (`danger-plain`) and the scrim no longer dismisses.
 */
@Composable
fun ConfirmationAlertDialog(
    alertDialogState: AlertDialogState,
    modifier: Modifier = Modifier,
    message: String = "",
    messageId: Int? = R.string.proceed_with_deletion,
    positive: Int? = R.string.confirm,
    negative: Int? = R.string.cancel,
    cancelOnTouchOutside: Boolean = true,
    dialogTitle: String = "",
    destructive: Boolean = false,
    onCancel: () -> Unit = {},
    callback: () -> Unit
) {
    val cancel = {
        alertDialogState.hide()
        onCancel()
    }

    androidx.compose.material3.AlertDialog(
        containerColor = dialogContainerColor,
        modifier = modifier
            .dialogBorder(),
        properties = DialogProperties(dismissOnClickOutside = cancelOnTouchOutside && !destructive),
        onDismissRequest = cancel,
        shape = dialogShape,
        tonalElevation = dialogElevation,
        dismissButton = {
            if (negative != null) {
                TextButton(onClick = cancel) {
                    Text(text = stringResource(id = negative))
                }
            }
        },
        confirmButton = {
            if (positive != null) {
                TextButton(
                    onClick = {
                        alertDialogState.hide()
                        callback()
                    },
                    colors = if (destructive) {
                        ButtonDefaults.textButtonColors(contentColor = ArdoiseTheme.colors.danger)
                    } else {
                        ButtonDefaults.textButtonColors()
                    }
                ) {
                    Text(text = stringResource(id = positive))
                }
            }
        },
        title = {
            if (dialogTitle.isNotBlank()) {
                Text(
                    text = dialogTitle,
                    color = dialogTextColor,
                    style = SimpleTheme.typography.headlineSmall,
                )
            }
        },
        text = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = message.ifEmpty { messageId?.let { stringResource(id = it) }.orEmpty() },
                style = SimpleTheme.typography.bodyLarge,
                color = SimpleTheme.colorScheme.onSurfaceVariant,
            )
        }
    )
}

@Composable
@MyDevices
private fun ConfirmationAlertDialogPreview() {
    AppThemeSurface {
        ConfirmationAlertDialog(
            alertDialogState = rememberAlertDialogState(),
            dialogTitle = stringResource(R.string.delete_this_item_question),
            messageId = R.string.delete_consequence,
            positive = R.string.delete,
            destructive = true,
        ) {}
    }
}
