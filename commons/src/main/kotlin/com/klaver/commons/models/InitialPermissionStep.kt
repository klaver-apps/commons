package com.klaver.commons.models

import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * One page of the first-launch flow, see [com.klaver.commons.activities.BaseSimpleActivity.requestInitialPermissions].
 *
 * The page shows [icon], [title] and [rationale] before the system request, with "Allow", "Not now" and "Skip".
 *
 * @param permissions Commons permission ids (`PERMISSION_*`), asked together in one system request (for example
 * `PERMISSION_WRITE_CALENDAR` and `PERMISSION_READ_CALENDAR`, which share a group). The step counts as granted
 * when all of them are granted. If they already are when the step comes up, the page is not shown and
 * [onGranted] runs directly.
 * @param icon an `ardoise_ic_*` drawable (24dp viewport), drawn at 48dp in an accent-soft circle.
 * @param title a question in sentence case, for example "Turn on reminders?".
 * @param rationale why the app needs it, in one or two sentences.
 * @param onGranted called once the permissions are granted, before the next step. It must call `next` exactly
 * once, with a [InitialPermissionSubStep] to show it before the next step (the CalDAV choice of Calendar), or
 * with null to go on. It may do background work first (`next` must then be called on the main thread).
 * Not called after a refusal, "Not now" or "Skip".
 */
class InitialPermissionStep(
    val permissions: List<Int>,
    @DrawableRes val icon: Int,
    @StringRes val title: Int,
    @StringRes val rationale: Int,
    val onGranted: (next: (subStep: InitialPermissionSubStep?) -> Unit) -> Unit = { next -> next(null) },
) {
    constructor(
        permission: Int,
        @DrawableRes icon: Int,
        @StringRes title: Int,
        @StringRes rationale: Int,
        onGranted: (next: (subStep: InitialPermissionSubStep?) -> Unit) -> Unit = { next -> next(null) },
    ) : this(listOf(permission), icon, title, rationale, onGranted)
}

/**
 * A page chained after a granted [InitialPermissionStep], on the same full-screen layout and with the same
 * "n of N" progress: [icon], [title], [text], then the view returned by [createContent], then [action] (filled
 * button) and "Not now" (goes to the next step without [onAction]).
 *
 * @param createContent builds the content shown under [text] (for example a list of checkboxes), inside a
 * scrolling column. `setActionEnabled` enables or disables the [action] button (enabled by default), for example
 * while nothing is checked.
 * @param onAction called when [action] is touched, then the flow goes to the next step.
 */
class InitialPermissionSubStep(
    @DrawableRes val icon: Int,
    @StringRes val title: Int,
    @StringRes val text: Int,
    @StringRes val action: Int,
    val createContent: (parent: ViewGroup, setActionEnabled: (Boolean) -> Unit) -> View,
    val onAction: () -> Unit,
)
