package com.klaver.commons.helpers

import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.LinearLayout
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat.Type
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import com.klaver.commons.R
import com.klaver.commons.activities.BaseSimpleActivity
import com.klaver.commons.databinding.InitialPermissionPageBinding
import com.klaver.commons.extensions.baseConfig
import com.klaver.commons.extensions.hasAllPermissions
import com.klaver.commons.extensions.hasPermission
import com.klaver.commons.extensions.updatePaddingWithBase
import com.klaver.commons.models.InitialPermissionStep
import com.klaver.commons.models.InitialPermissionSubStep

/**
 * Runs the first-launch steps of [BaseSimpleActivity.requestInitialPermissions]: one full-screen page per step,
 * laid over the activity content, the progress kept in [BaseConfig.initialPermissionStep].
 */
internal class InitialPermissionsFlow(
    private val activity: BaseSimpleActivity,
    private val steps: List<InitialPermissionStep>,
    private val onDone: () -> Unit,
) {
    private var page: InitialPermissionPageBinding? = null
    private var isFinished = false

    fun start() {
        // already running in this activity (called twice)
        if (activity.findViewById<View>(R.id.initial_permission_page) != null) {
            return
        }

        showStep(activity.baseConfig.initialPermissionStep)
    }

    // the activity went away: its next instance starts the flow again at the saved step
    private fun isStopped() = isFinished || activity.isFinishing || activity.isDestroyed

    private fun showStep(index: Int) {
        if (isStopped()) {
            return
        }

        if (index !in steps.indices) {
            finish()
            return
        }

        val step = steps[index]
        if (activity.hasAllPermissions(step.permissions)) {
            runOnGranted(index)
            return
        }

        showPage(index, step.icon, step.title, step.rationale, R.string.initial_permission_allow).apply {
            initialPermissionAction.setOnClickListener { requestPermissions(index, step.permissions) }
            initialPermissionLater.setOnClickListener { goToStep(index + 1) }
        }
    }

    // permissions of a same group (READ and WRITE_CALENDAR): only the first one shows a system dialog
    private fun requestPermissions(index: Int, permissions: List<Int>) {
        if (isStopped() || activity.isAskingPermissions) {
            return
        }

        val missing = permissions.firstOrNull { !activity.hasPermission(it) }
        if (missing == null) {
            runOnGranted(index)
            return
        }

        activity.handlePermission(missing) { granted ->
            if (granted) {
                requestPermissions(index, permissions)
            } else {
                goToStep(index + 1)
            }
        }
    }

    private fun runOnGranted(index: Int) {
        // onGranted may load something first: the page must not answer the step a second time meanwhile
        page?.apply {
            initialPermissionAction.isEnabled = false
            initialPermissionLater.isEnabled = false
        }

        var isAnswered = false
        steps[index].onGranted { subStep ->
            if (isAnswered || isStopped()) {
                return@onGranted
            }

            isAnswered = true
            if (subStep == null) {
                goToStep(index + 1)
            } else {
                showSubStep(index, subStep)
            }
        }
    }

    private fun showSubStep(index: Int, subStep: InitialPermissionSubStep) {
        showPage(index, subStep.icon, subStep.title, subStep.text, subStep.action).apply {
            val content = subStep.createContent(initialPermissionContent) { enabled ->
                initialPermissionAction.isEnabled = enabled
            }
            initialPermissionContent.addView(content)
            initialPermissionContent.isVisible = true
            initialPermissionAction.setOnClickListener {
                subStep.onAction()
                goToStep(index + 1)
            }
            initialPermissionLater.setOnClickListener { goToStep(index + 1) }
        }
    }

    // a step is done once answered; "Skip" goes straight past the last one
    private fun goToStep(index: Int) {
        if (isStopped()) {
            return
        }

        activity.baseConfig.initialPermissionStep = maxOf(activity.baseConfig.initialPermissionStep, index)
        showStep(index)
    }

    private fun showPage(
        index: Int,
        @DrawableRes icon: Int,
        @StringRes title: Int,
        @StringRes text: Int,
        @StringRes action: Int,
    ): InitialPermissionPageBinding {
        val binding = page ?: attachPage()
        binding.apply {
            initialPermissionProgress.text =
                activity.getString(R.string.initial_permission_progress, index + 1, steps.size)
            initialPermissionIcon.setImageResource(icon)
            initialPermissionTitle.setText(title)
            initialPermissionText.setText(text)
            initialPermissionContent.removeAllViews()
            initialPermissionContent.isVisible = false
            initialPermissionAction.setText(action)
            initialPermissionAction.isEnabled = true
            initialPermissionLater.isEnabled = true
        }
        return binding
    }

    private fun attachPage(): InitialPermissionPageBinding {
        val container = activity.findViewById<ViewGroup>(android.R.id.content)
        val binding = InitialPermissionPageBinding.inflate(activity.layoutInflater, container, false)
        binding.initialPermissionSkip.setOnClickListener { goToStep(steps.size) }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsetsIgnoringVisibility(Type.systemBars() or Type.displayCutout())
            view.updatePaddingWithBase(top = bars.top, bottom = bars.bottom)
            insets
        }
        if (activity.resources.configuration.screenHeightDp < SHORT_WINDOW_HEIGHT_DP) {
            binding.compactForShortWindow()
        }
        // on a large screen the page is a centered reading column (Ardoise, at most 640dp wide)
        val maxWidth = activity.resources.getDimensionPixelSize(R.dimen.ardoise_reading_max_width)
        binding.root.addOnLayoutChangeListener { view, left, _, right, _, _, _, _, _ ->
            val side = ((right - left - maxWidth) / 2).coerceAtLeast(0)
            if (view.paddingLeft != side || view.paddingRight != side) {
                view.post { view.updatePadding(left = side, right = side) }
            }
        }
        container.addView(binding.root, ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        ViewCompat.requestApplyInsets(binding.root)
        page = binding
        return binding
    }

    private fun finish() {
        isFinished = true
        page?.root?.let { (it.parent as? ViewGroup)?.removeView(it) }
        page = null
        onDone()
    }
}

// under it, a window is short (Android window size classes: compact height)
private const val SHORT_WINDOW_HEIGHT_DP = 480

/**
 * A short window (a phone in landscape) keeps room for the title, the text and the content of a sub-step (a list to
 * check) between the pinned top bar and buttons: no icon, less space above the title and around the buttons, and the
 * two buttons on one row, "Not now" then the main action at the end as in a dialog (BUG-35 of Calendar).
 */
private fun InitialPermissionPageBinding.compactForShortWindow() {
    val res = root.resources
    val small = res.getDimensionPixelSize(R.dimen.ardoise_space_2)
    initialPermissionIcon.isVisible = false
    initialPermissionTitle.updateLayoutParams<ViewGroup.MarginLayoutParams> { topMargin = 0 }
    initialPermissionBody.updatePadding(top = small)
    initialPermissionButtons.updatePadding(top = small, bottom = res.getDimensionPixelSize(R.dimen.ardoise_space_4))
    initialPermissionButtons.orientation = LinearLayout.HORIZONTAL
    initialPermissionButtons.removeView(initialPermissionLater)
    initialPermissionButtons.addView(initialPermissionLater, 0)
    initialPermissionLater.updateLayoutParams<LinearLayout.LayoutParams> {
        width = 0
        weight = 1f
        topMargin = 0
    }
    initialPermissionAction.updateLayoutParams<LinearLayout.LayoutParams> {
        width = 0
        weight = 1f
        marginStart = small
    }
}
