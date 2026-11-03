package com.klaver.commons.dialogs

import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.klaver.commons.R
import com.klaver.commons.compose.theme.SimpleTheme
import com.klaver.commons.activities.BaseSimpleActivity
import com.klaver.commons.compose.alert_dialog.*
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.extensions.andThen
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.databinding.DialogEnterPasswordBinding
import com.klaver.commons.extensions.*

class EnterPasswordDialog(
    val activity: BaseSimpleActivity,
    private val callback: (password: String) -> Unit,
    private val cancelCallback: () -> Unit
) {

    private var dialog: AlertDialog? = null
    private val view: DialogEnterPasswordBinding = DialogEnterPasswordBinding.inflate(activity.layoutInflater, null, false)

    init {
        activity.getAlertDialogBuilder()
            .setPositiveButton(R.string.continue_action, null)
            .setNegativeButton(R.string.cancel, null)
            .apply {
                activity.setupDialogStuff(view.root, this, R.string.enter_password) { alertDialog ->
                    dialog = alertDialog
                    alertDialog.showKeyboard(view.password)
                    view.password.onImeDone {
                        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                    }
                    alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val password = view.password.value

                        if (password.isEmpty()) {
                            activity.toast(R.string.empty_password)
                            return@setOnClickListener
                        }

                        callback(password)
                    }

                    alertDialog.setOnDismissListener {
                        cancelCallback()
                    }
                }
            }
    }

    fun dismiss(notify: Boolean = true) {
        if (!notify) {
            dialog?.setOnDismissListener(null)
        }
        dialog?.dismiss()
    }

    fun clearPassword() {
        view.password.text?.clear()
    }
}

@Composable
fun EnterPasswordAlertDialog(
    alertDialogState: AlertDialogState,
    modifier: Modifier = Modifier,
    callback: (password: String) -> Unit,
    cancelCallback: () -> Unit
) {
    val localContext = LocalContext.current
    val focusRequester = remember { FocusRequester() }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val visualTransformation by remember {
        derivedStateOf {
            if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()
        }
    }
    AlertDialog(
        modifier = modifier.dialogBorder(),
        shape = dialogShape,
        containerColor = dialogContainerColor,
        tonalElevation = dialogElevation,
        onDismissRequest = alertDialogState::hide andThen cancelCallback,
        confirmButton = {
            TextButton(
                onClick = {
                    if (password.isEmpty()) {
                        localContext.toast(R.string.empty_password)
                    } else {
                        alertDialogState.hide()
                        callback(password)
                    }
                }
            ) {
                Text(text = stringResource(id = R.string.continue_action))
            }
        },
        dismissButton = {
            TextButton(
                onClick = alertDialogState::hide
            ) {
                Text(text = stringResource(id = R.string.cancel))
            }
        },
        title = {
            Text(
                text = stringResource(id = R.string.enter_password),
                color = dialogTextColor,
                style = SimpleTheme.typography.headlineSmall,
            )
        },
        text = {
            OutlinedTextField(
                visualTransformation = visualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    val image = passwordImageVector(passwordVisible)
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            painter = image,
                            contentDescription = stringResource(
                                if (passwordVisible) R.string.hide_password else R.string.show_password
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .semantics { contentType = ContentType.Password },
                value = password,
                onValueChange = {
                    password = it
                },
                label = {
                    Text(text = stringResource(id = R.string.password))
                },
                singleLine = true
            )
        }
    )
    ShowKeyboardWhenDialogIsOpenedAndRequestFocus(focusRequester = focusRequester)
}

@Composable
private fun passwordImageVector(passwordVisible: Boolean) = if (passwordVisible) {
    painterResource(R.drawable.ardoise_ic_visibility_off)
} else {
    painterResource(R.drawable.ardoise_ic_visibility)
}

@MyDevices
@Composable
private fun EnterPasswordAlertDialogPreview() {
    AppThemeSurface {
        EnterPasswordAlertDialog(rememberAlertDialogState(), callback = {}, cancelCallback = {})
    }
}
