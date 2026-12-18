package com.klaver.commons.interfaces

import android.view.View
import androidx.annotation.DrawableRes
import com.klaver.commons.helpers.ArdoiseColor
import com.klaver.commons.helpers.getArdoiseColor
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.os.postDelayed
import com.klaver.commons.R
import com.klaver.commons.extensions.baseConfig
import com.klaver.commons.extensions.countdown
import com.klaver.commons.extensions.getProperTextColor
import com.klaver.commons.helpers.DEFAULT_PASSWORD_COUNTDOWN
import com.klaver.commons.helpers.MAX_PASSWORD_RETRY_COUNT

abstract class BaseSecurityTab(context: Context, attrs: AttributeSet) : ConstraintLayout(context, attrs), SecurityTab {

    abstract val protectionType: Int
    abstract val defaultTextRes: Int
    abstract val wrongTextRes: Int
    abstract val titleTextView: TextView

    lateinit var computedHash: String
    lateinit var requiredHash: String
    lateinit var hashListener: HashListener

    private val config = context.baseConfig
    private val handler = Handler(Looper.getMainLooper())

    open fun onLockedOutChange(lockedOut: Boolean) {}

    fun isLockedOut() = requiredHash.isNotEmpty() && getCountdown() > 0

    fun onCorrectPassword() {
        resetCountdown()
        handler.postDelayed(delayInMillis = 300) {
            hashListener.receivedHash(computedHash, protectionType)
        }
    }

    fun onIncorrectPassword() {
        config.passwordRetryCount += 1
        if (requiredHash.isNotEmpty() && shouldStartCountdown()) {
            onLockedOutChange(lockedOut = true)
            startCountdown()
        } else {
            // le message reste affiché jusqu'à la prochaine saisie (pas d'effacement minuté)
            showError(context.getString(wrongTextRes))
        }
    }

    fun maybeShowCountdown() {
        if (shouldStartCountdown()) {
            startCountdown()
        } else {
            updateCountdownText(0)
        }
    }

    private fun shouldStartCountdown() = config.passwordRetryCount >= MAX_PASSWORD_RETRY_COUNT

    private fun resetCountdown() {
        config.passwordRetryCount = 0
        config.passwordCountdownStartMs = 0
    }

    private fun getCountdown(): Int {
        val retryCount = config.passwordRetryCount
        if (retryCount >= MAX_PASSWORD_RETRY_COUNT) {
            val currentTimeMs = System.currentTimeMillis()
            val countdownStartMs = config.passwordCountdownStartMs

            if (countdownStartMs == 0L) {
                config.passwordCountdownStartMs = currentTimeMs
                return DEFAULT_PASSWORD_COUNTDOWN
            }

            val countdownWaitMs = DEFAULT_PASSWORD_COUNTDOWN * 1000L
            val elapsedMs = currentTimeMs - countdownStartMs

            return if (elapsedMs < countdownWaitMs) {
                val remainingMs = countdownWaitMs - elapsedMs
                val remainingSeconds = remainingMs / 1000L
                remainingSeconds.toInt()
            } else {
                0
            }
        }

        return 0
    }

    private fun startCountdown() {
        getCountdown().countdown(intervalMillis = 1000L) { count ->
            updateCountdownText(count)
            if (count == 0) {
                resetCountdown()
                onLockedOutChange(lockedOut = false)
            }
        }
    }

    private fun updateCountdownText(count: Int) {
        removeCallbacks()
        if (count > 0) {
            showError(context.getString(R.string.too_many_incorrect_attempts, count))
        } else {
            updateTitle(context.getString(defaultTextRes), context.getProperTextColor())
        }
    }

    private fun removeCallbacks() = handler.removeCallbacksAndMessages(null)

    private var isShowingError = false

    /** Erreur près du champ : texte en danger, icône `error` (jamais la couleur seule), annoncée par TalkBack. */
    protected fun showError(text: String) {
        isShowingError = true
        updateTitle(text, context.getArdoiseColor(ArdoiseColor.DANGER), R.drawable.ardoise_ic_error)
    }

    /** À appeler à chaque nouvelle saisie : le message d'erreur précédent disparaît. */
    protected fun clearError() {
        if (isShowingError && !isLockedOut()) {
            isShowingError = false
            updateTitle(context.getString(defaultTextRes), context.getProperTextColor())
        }
    }

    private fun updateTitle(text: String, @ColorInt color: Int, @DrawableRes icon: Int? = null) {
        titleTextView.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        titleTextView.text = text
        titleTextView.setTextColor(color)
        val drawable = icon?.let { context.getDrawable(it)?.mutate()?.apply { setTint(color) } }
        titleTextView.setCompoundDrawablesRelativeWithIntrinsicBounds(drawable, null, null, null)
        titleTextView.compoundDrawablePadding = context.resources.getDimensionPixelSize(R.dimen.ardoise_space_2)
    }

    override fun visibilityChanged(isVisible: Boolean) {}
}

