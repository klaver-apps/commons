package com.klaver.commons.dialogs

import android.app.Activity
import com.klaver.commons.R
import com.klaver.commons.databinding.DialogMessageBinding
import com.klaver.commons.extensions.getAlertDialogBuilder
import com.klaver.commons.extensions.setupDialogStuff

internal class RateAppDialog(
    activity: Activity,
    onRate: () -> Unit,
    onShown: () -> Unit,
) {
    init {
        val view = DialogMessageBinding.inflate(activity.layoutInflater, null, false).apply {
            message.setText(R.string.rate_app_prompt)
        }

        activity.getAlertDialogBuilder()
            .setPositiveButton(R.string.rate_this_app) { _, _ -> onRate() }
            .setNegativeButton(R.string.later, null)
            .apply {
                activity.setupDialogStuff(
                    view = view.root,
                    dialog = this,
                    titleId = R.string.rate_this_app,
                ) { dialog ->
                    if (dialog.isShowing) {
                        onShown()
                    }
                }
            }
    }
}
