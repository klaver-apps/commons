package com.klaver.commons.samples.activities

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.PopupMenu
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.klaver.commons.R
import com.klaver.commons.activities.BaseSimpleActivity
import com.klaver.commons.dialogs.BottomSheetChooserDialog
import com.klaver.commons.dialogs.ConfirmationDialog
import com.klaver.commons.dialogs.RadioGroupDialog
import com.klaver.commons.extensions.getDatePickerDialogTheme
import com.klaver.commons.extensions.getPopupMenuTheme
import com.klaver.commons.extensions.getTimePickerDialogTheme
import com.klaver.commons.models.RadioItem
import com.klaver.commons.models.SimpleListItem
import java.util.Calendar

// Dialogues ouverts par ViewDialogsActivity, écrits comme les apps les ouvrent.

internal fun BaseSimpleActivity.confirmSimple() {
    ConfirmationDialog(
        activity = this,
        message = getString(R.string.proceed_with_deletion),
        positive = R.string.confirm,
        dialogTitle = getString(R.string.title)
    ) {}
}

internal fun BaseSimpleActivity.confirmDestructive() {
    ConfirmationDialog(
        activity = this,
        messageId = R.string.delete_consequence,
        positive = R.string.delete,
        dialogTitle = getString(R.string.delete_this_item_question),
        destructive = true
    ) {}
}

internal fun BaseSimpleActivity.materialBuilder() {
    MaterialAlertDialogBuilder(this)
        .setTitle(R.string.title)
        .setMessage(R.string.proceed_with_deletion)
        .setPositiveButton(R.string.confirm, null)
        .setNegativeButton(R.string.cancel, null)
        .show()
}

internal fun BaseSimpleActivity.radio() {
    val items = arrayListOf(RadioItem(1, "Un"), RadioItem(2, "Deux"), RadioItem(3, "Trois"))
    RadioGroupDialog(this, items, checkedItemId = 2, titleId = R.string.title) {}
}

internal fun BaseSimpleActivity.datePicker() {
    val now = Calendar.getInstance()
    DatePickerDialog(
        this, getDatePickerDialogTheme(), null,
        now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)
    ).show()
}

internal fun BaseSimpleActivity.timePicker() {
    val now = Calendar.getInstance()
    TimePickerDialog(
        this, getTimePickerDialogTheme(), null,
        now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true
    ).show()
}

internal fun BaseSimpleActivity.materialTimePicker() {
    MaterialTimePicker.Builder()
        .setTimeFormat(TimeFormat.CLOCK_24H)
        .build()
        .show(supportFragmentManager, "material_time_picker")
}

internal fun BaseSimpleActivity.sheetChooser() {
    val items = arrayOf(
        SimpleListItem(1, R.string.record_video, R.drawable.ic_camera_vector),
        SimpleListItem(2, R.string.record_audio, R.drawable.ic_microphone_vector, selected = true),
    )
    BottomSheetChooserDialog.createChooser(supportFragmentManager, R.string.title, items) {}
}

internal fun BaseSimpleActivity.plainSheet() {
    BottomSheetDialog(this).apply {
        setContentView(TextView(context).apply {
            setText(R.string.proceed_with_deletion)
            setTextAppearance(R.style.TextAppearance_Ardoise_Body)
            val padding = resources.getDimensionPixelSize(R.dimen.ardoise_space_6)
            setPadding(padding, padding, padding, padding)
        })
        show()
    }
}

/** Menu ancré en haut à droite, comme un menu « Plus d'options » (ancre de 1 px ajoutée au contenu). */
internal fun BaseSimpleActivity.popupMenu() {
    val content = findViewById<FrameLayout>(android.R.id.content)
    val anchor = View(this)
    content.addView(anchor, FrameLayout.LayoutParams(1, 1, Gravity.TOP or Gravity.END))
    anchor.post {
        PopupMenu(ContextThemeWrapper(this, getPopupMenuTheme()), anchor, Gravity.END).apply {
            menu.add(R.string.rename)
            menu.add(R.string.delete)
            show()
        }
    }
}
