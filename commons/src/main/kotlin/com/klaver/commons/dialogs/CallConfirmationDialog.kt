package com.klaver.commons.dialogs

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.klaver.commons.R
import com.klaver.commons.activities.BaseSimpleActivity
import com.klaver.commons.compose.alert_dialog.*
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.compose.theme.SimpleTheme
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.databinding.DialogCallConfirmationBinding
import com.klaver.commons.extensions.applyColorFilter
import com.klaver.commons.extensions.getAlertDialogBuilder
import com.klaver.commons.extensions.getProperTextColor
import com.klaver.commons.extensions.setupDialogStuff

/**
 * Call confirmation (Dialog component): the title is the question ("Call Marie?"), the "Call" button places the call;
 * "Cancel", Back and touching outside the dialog close it without calling. The icon is decorative.
 */
class CallConfirmationDialog(val activity: BaseSimpleActivity, val callee: String, private val callback: () -> Unit) {
    private var view = DialogCallConfirmationBinding.inflate(activity.layoutInflater, null, false)

    init {
        view.callConfirmPhone.applyColorFilter(activity.getProperTextColor())
        activity.getAlertDialogBuilder()
            .setPositiveButton(R.string.call) { _, _ -> callback.invoke() }
            .setNegativeButton(R.string.cancel, null)
            .apply {
                val title = String.format(activity.getString(R.string.confirm_calling_person), callee)
                activity.setupDialogStuff(view.root, this, titleText = title)
            }
    }
}

/**
 * Call confirmation (Dialog component). Only the "Call" button places the call; "Cancel", Back and touching outside
 * the dialog close the dialog without calling (and call [onCancel]). The icon is decorative.
 */
@Composable
fun CallConfirmationAlertDialog(
    alertDialogState: AlertDialogState,
    callee: String,
    modifier: Modifier = Modifier,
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
        onDismissRequest = cancel,
        shape = dialogShape,
        tonalElevation = dialogElevation,
        confirmButton = {
            TextButton(
                onClick = {
                    alertDialogState.hide()
                    callback()
                }
            ) {
                Text(text = stringResource(id = R.string.call))
            }
        },
        dismissButton = {
            TextButton(onClick = cancel) {
                Text(text = stringResource(id = R.string.cancel))
            }
        },
        title = {
            val title = String.format(stringResource(R.string.confirm_calling_person, callee))
            Text(
                text = title,
                color = dialogTextColor,
                style = SimpleTheme.typography.headlineSmall,
            )
        },
        icon = {
            Image(
                painter = painterResource(R.drawable.ic_phone_vector),
                contentDescription = null,
                colorFilter = ColorFilter.tint(dialogTextColor),
                modifier = Modifier.size(ArdoiseSizes.icon),
            )
        }
    )
}

@Composable
@MyDevices
private fun CallConfirmationAlertDialogPreview() {
    AppThemeSurface {
        CallConfirmationAlertDialog(
            alertDialogState = rememberAlertDialogState(),
            callee = "Klaver"
        ) {}
    }
}
