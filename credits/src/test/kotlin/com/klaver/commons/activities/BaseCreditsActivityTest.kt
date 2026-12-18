package com.klaver.commons.activities

import android.os.Looper
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.klaver.commons.compose.theme.ardoise.ArdoiseColors
import com.klaver.commons.compose.theme.ardoise.CreditsTheme
import com.klaver.commons.credits.CreditsComponent
import com.klaver.commons.credits.CreditsInfo
import com.klaver.commons.credits.CreditsLicense
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The screen of an app without Commons (Weather, Purr) composes in its theme, light and dark. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BaseCreditsActivityTest {
    class LightCredits : BaseCreditsActivity() {
        @Composable
        override fun Theme(content: @Composable () -> Unit) =
            CreditsTheme(ArdoiseColors.fromColorScheme(lightColorScheme(), isDark = false), content)

        override fun credits() = SAMPLE
    }

    class DarkCredits : BaseCreditsActivity() {
        @Composable
        override fun Theme(content: @Composable () -> Unit) =
            CreditsTheme(ArdoiseColors.fromColorScheme(darkColorScheme(), isDark = true), content)

        override fun credits() = SAMPLE
    }

    class NoCredits : BaseCreditsActivity() {
        @Composable
        override fun Theme(content: @Composable () -> Unit) = content()
    }

    @Test
    fun theScreenComposesInALightTheme() {
        val activity = Robolectric.buildActivity(LightCredits::class.java).setup().get()
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(activity.isFinishing)
    }

    @Test
    fun theScreenComposesInADarkTheme() {
        val activity = Robolectric.buildActivity(DarkCredits::class.java).setup().get()
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(activity.isFinishing)
    }

    @Test
    fun withoutCreditsTheScreenCloses() {
        val activity = Robolectric.buildActivity(NoCredits::class.java).setup().get()
        assertTrue(activity.isFinishing)
    }

    companion object {
        private val apache = CreditsLicense("Apache License 2.0", null)
        val SAMPLE = CreditsInfo(
            appName = "Purr",
            copyright = "Copyright © 2026 Klaver",
            origin = null,
            license = CreditsLicense("GNU General Public License v3.0", null),
            sourceUrl = "https://github.com/klaver-apps/purr",
            components = listOf(
                CreditsComponent("compose", "androidx.compose.ui", "The Android Open Source Project", "", listOf(apache)),
            ),
        )
    }
}
