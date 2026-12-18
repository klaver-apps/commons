package com.klaver.commons.dialogs

import android.app.Activity
import android.view.View
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.CollectionInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.CollectionItemInfoCompat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import com.klaver.commons.R
import com.klaver.commons.compose.alert_dialog.AlertDialogState
import com.klaver.commons.compose.alert_dialog.rememberAlertDialogState
import com.klaver.commons.compose.bottom_sheet.bottomSheetDialogShape
import com.klaver.commons.compose.components.ardoise.ArdoiseListGroup
import com.klaver.commons.compose.components.ardoise.ArdoiseListRow
import com.klaver.commons.compose.components.ardoise.ArdoiseRowTrailing
import com.klaver.commons.compose.extensions.BooleanPreviewParameterProvider
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.databinding.DialogChoiceSheetBinding
import com.klaver.commons.databinding.ItemChoiceSheetRowBinding
import com.klaver.commons.extensions.applyFontToViewRecursively
import com.klaver.commons.extensions.beVisible
import com.klaver.commons.extensions.beVisibleIf
import com.klaver.commons.extensions.getProperPrimaryColor
import com.klaver.commons.extensions.onGlobalLayout
import com.klaver.commons.models.RadioItem

/**
 * Exclusive choice in a bottom sheet (Ardoise BottomSheet + ListGroup `choice`): the [titleId] title, then one row
 * per item, a check mark at the end of the [checkedItemId] row. Touching a row calls [callback] with its value and
 * closes the sheet; closing it without choosing (swipe down, scrim, back, drag handle) calls [cancelCallback].
 *
 * Works with any [Activity] (a material [BottomSheetDialog], no FragmentManager needed).
 *
 * [showOKButton] is kept for compatibility and has no effect: in a sheet the choice applies at once, and touching
 * the current (checked) row confirms it, which is what the « Choose » button did.
 */
class RadioGroupDialog(
    val activity: Activity, val items: ArrayList<RadioItem>, val checkedItemId: Int = -1, val titleId: Int = 0,
    @Suppress("UNUSED_PARAMETER") showOKButton: Boolean = false, val cancelCallback: (() -> Unit)? = null,
    val callback: (newValue: Any) -> Unit
) {
    private var dialog: BottomSheetDialog? = null
    private var wasChosen = false

    init {
        if (!activity.isDestroyed && !activity.isFinishing) {
            show()
        }
    }

    private fun show() {
        val sheet = BottomSheetDialog(activity, R.style.AppTheme_Material3_BottomSheetDialogTheme)
        val inflater = sheet.layoutInflater
        val binding = DialogChoiceSheetBinding.inflate(inflater)
        if (titleId != 0) {
            binding.choiceSheetTitle.setText(titleId)
            binding.choiceSheetTitle.beVisible()
        }

        val accent = activity.getProperPrimaryColor()
        var checkedRow: View? = null
        items.forEachIndexed { index, item ->
            val selected = item.id == checkedItemId
            val row = ItemChoiceSheetRowBinding.inflate(inflater, binding.choiceSheetGroup, false)
            row.choiceRowTitle.text = item.title
            row.choiceRowCheck.setColorFilter(accent)
            row.choiceRowCheck.beVisibleIf(selected)
            row.root.setOnClickListener { choose(item) }
            row.root.announceAsRadioButton(selected, index)
            binding.choiceSheetGroup.addView(row.root)
            if (selected) {
                checkedRow = row.root
            }
        }
        binding.choiceSheetGroup.announceAsRadioGroup(items.size)

        // a long list opens on the current choice
        checkedRow?.let { row ->
            binding.choiceSheetScroll.apply {
                onGlobalLayout {
                    scrollY = (row.bottom - height).coerceAtLeast(0)
                }
            }
        }

        activity.applyFontToViewRecursively(binding.root)
        sheet.setContentView(binding.root)
        // fully expanded: a list of choices makes no sense half shown
        sheet.behavior.skipCollapsed = true
        sheet.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        // swipe down, scrim, back and the drag handle cancel the sheet; a choice only dismisses it
        sheet.setOnCancelListener { cancelCallback?.invoke() }
        dialog = sheet
        sheet.show()
    }

    private fun choose(item: RadioItem) {
        if (wasChosen) {
            return
        }
        wasChosen = true
        callback(item.value)
        dialog?.dismiss()
    }

    /** TalkBack: the row is a radio button, checked on the current choice. */
    private fun View.announceAsRadioButton(selected: Boolean, index: Int) {
        ViewCompat.setAccessibilityDelegate(this, object : AccessibilityDelegateCompat() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfoCompat) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.className = RadioButton::class.java.name
                info.isCheckable = true
                info.isChecked = selected
                info.setCollectionItemInfo(CollectionItemInfoCompat.obtain(index, 1, 0, 1, false, selected))
            }
        })
    }

    /** TalkBack: the group is a radio group with a single choice. */
    private fun View.announceAsRadioGroup(count: Int) {
        ViewCompat.setAccessibilityDelegate(this, object : AccessibilityDelegateCompat() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfoCompat) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.className = RadioGroup::class.java.name
                info.setCollectionInfo(
                    CollectionInfoCompat.obtain(count, 1, false, CollectionInfoCompat.SELECTION_MODE_SINGLE)
                )
            }
        })
    }
}

/**
 * Compose counterpart of [RadioGroupDialog]: an exclusive choice in a modal bottom sheet (surface-raised, top
 * corners 28dp, drag handle, fully expanded, 640dp max width) holding an Ardoise ListGroup `choice`.
 *
 * Touching a row calls [callback] with its value, then the sheet slides down and [alertDialogState] is hidden;
 * closing it without choosing (swipe down, scrim, back) calls [cancelCallback]. [showOKButton] is kept for
 * compatibility and has no effect: the choice applies at once, touching the current row confirms it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadioGroupAlertDialog(
    alertDialogState: AlertDialogState,
    items: ImmutableList<RadioItem>,
    modifier: Modifier = Modifier,
    selectedItemId: Int = -1,
    titleId: Int = 0,
    @Suppress("UNUSED_PARAMETER") showOKButton: Boolean = false,
    cancelCallback: (() -> Unit)? = null,
    callback: (newValue: Any) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var selectedIndex by remember { mutableIntStateOf(items.indexOfFirst { it.id == selectedItemId }) }
    var wasChosen by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = {
            cancelCallback?.invoke()
            alertDialogState.hide()
        },
        sheetState = sheetState,
        sheetMaxWidth = ArdoiseSpacing.readingMaxWidth,
        shape = bottomSheetDialogShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = modifier.verticalScroll(rememberScrollState())) {
            if (titleId != 0) {
                Text(
                    text = stringResource(id = titleId),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .padding(horizontal = ArdoiseSpacing.s5)
                        .padding(bottom = ArdoiseSpacing.s4)
                        .semantics { heading() },
                )
            }
            ArdoiseListGroup(choice = true) {
                items.forEachIndexed { index, item ->
                    if (index > 0) {
                        // the validated group divider: 1dp `line`, inset 16dp on both sides
                        HorizontalDivider(
                            modifier = Modifier.padding(start = ArdoiseSpacing.s4, end = ArdoiseSpacing.s4),
                            thickness = ArdoiseSizes.line,
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                    ArdoiseListRow(
                        title = item.title,
                        trailing = ArdoiseRowTrailing.Selected(index == selectedIndex),
                        onClick = {
                            if (!wasChosen) {
                                wasChosen = true
                                selectedIndex = index
                                callback(item.value)
                                scope.launch { sheetState.hide() }.invokeOnCompletion { alertDialogState.hide() }
                            }
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(ArdoiseSpacing.s4))
        }
    }
}

@Composable
@MyDevices
private fun RadioGroupDialogAlertDialogPreview(@PreviewParameter(BooleanPreviewParameterProvider::class) showOKButton: Boolean) {
    AppThemeSurface {
        RadioGroupAlertDialog(
            alertDialogState = rememberAlertDialogState(),
            items = listOf(
                RadioItem(1, "Test"),
                RadioItem(2, "Test 2"),
                RadioItem(3, "Test 3"),
            ).toImmutableList(),
            selectedItemId = 1,
            titleId = R.string.title,
            showOKButton = showOKButton,
            cancelCallback = {}
        ) {}
    }
}
