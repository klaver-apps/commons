package com.klaver.commons.activities

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.core.net.toUri
import com.klaver.commons.credits.CreditsInfo
import com.klaver.commons.credits.loadCredits
import com.klaver.credits.R

/**
 * "Credits and licenses" for an app that doesn't use Commons (Weather, Purr): the same screen as CreditsActivity of
 * Commons, in the theme the app gives with [CreditsTheme] (see commons/docs/credits.md). Declare the subclass in the
 * manifest (exported = false) and start it from the settings.
 */
abstract class BaseCreditsActivity : ComponentActivity() {
    /** The theme of the screen: the app's own theme, then [com.klaver.commons.compose.theme.ardoise.CreditsTheme]. */
    @Composable
    abstract fun Theme(content: @Composable () -> Unit)

    /** The credits shown: the generated assets, or the [com.klaver.commons.credits.CreditsProvider] of the app. */
    open fun credits(): CreditsInfo? = loadCredits()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val info = credits()
        if (info == null) {
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            Theme {
                CreditsNavigation(info = info, goBack = ::finish, openUrl = ::openUrl)
            }
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.klaver_credits_no_app, Toast.LENGTH_SHORT).show()
        }
    }
}
