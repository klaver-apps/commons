package com.klaver.commons.samples.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import com.klaver.commons.activities.BaseSimpleActivity
import com.klaver.commons.activities.ManageBlockedNumbersActivity
import com.klaver.commons.compose.extensions.DEVELOPER_PLAY_STORE_URL
import com.klaver.commons.compose.extensions.FAKE_VERSION_APP_LABEL
import com.klaver.commons.compose.extensions.appLaunchedCompose
import com.klaver.commons.compose.extensions.enableEdgeToEdgeSimple
import com.klaver.commons.compose.extensions.onEventValue
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.dialogs.ConfirmationDialog
import com.klaver.commons.extensions.launchMoreAppsFromUsIntent
import com.klaver.commons.extensions.launchViewIntent
import com.klaver.commons.helpers.LICENSE_AUTOFITTEXTVIEW
import com.klaver.commons.models.FAQItem
import com.klaver.commons.samples.BuildConfig
import com.klaver.commons.samples.R
import com.klaver.commons.samples.screens.MainScreen

class MainActivity : BaseSimpleActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appLaunchedCompose(BuildConfig.APPLICATION_ID)
        enableEdgeToEdgeSimple()
        setContent {
            AppThemeSurface {
                val showMoreApps = onEventValue {
                    resources.getBoolean(com.klaver.commons.R.bool.is_google_play_build)
                }

                MainScreen(
                    openColorCustomization = ::startCustomizationActivity,
                    manageBlockedNumbers = {
                        startActivity(Intent(this@MainActivity, ManageBlockedNumbersActivity::class.java))
                    },
                    showComposeDialogs = {
                        startActivity(Intent(this@MainActivity, TestDialogActivity::class.java))
                    },
                    openTestButton = {
                        ConfirmationDialog(
                            this@MainActivity,
                            FAKE_VERSION_APP_LABEL,
                            positive = com.klaver.commons.R.string.ok,
                            negative = 0
                        ) {
                            launchViewIntent(DEVELOPER_PLAY_STORE_URL)
                        }
                    },
                    showMoreApps = showMoreApps,
                    openAbout = ::launchAbout,
                    moreAppsFromUs = ::launchMoreAppsFromUsIntent
                )
            }
        }
    }

    private fun launchAbout() {
        val licenses = LICENSE_AUTOFITTEXTVIEW

        val faqItems = arrayListOf(
            FAQItem(com.klaver.commons.R.string.faq_1_title_commons, com.klaver.commons.R.string.faq_1_text_commons),
            FAQItem(com.klaver.commons.R.string.faq_1_title_commons, com.klaver.commons.R.string.faq_1_text_commons),
            FAQItem(com.klaver.commons.R.string.faq_4_title_commons, com.klaver.commons.R.string.faq_4_text_commons)
        )

        if (resources.getBoolean(com.klaver.commons.R.bool.is_google_play_build)) {
            faqItems.add(FAQItem(com.klaver.commons.R.string.faq_2_title_commons, com.klaver.commons.R.string.faq_2_text_commons))
            faqItems.add(FAQItem(com.klaver.commons.R.string.faq_6_title_commons, com.klaver.commons.R.string.faq_6_text_commons))
        }

        startAboutActivity(
            appNameId = R.string.commons_app_name,
            licenseMask = licenses,
            versionName = BuildConfig.VERSION_NAME,
            faqItems = faqItems,
            showFAQBeforeMail = true,
        )
    }

    override fun getAppLauncherName() = getString(R.string.commons_app_name)

    override fun getAppIconIDs() = arrayListOf(
        R.mipmap.ic_launcher_red,
        R.mipmap.ic_launcher_pink,
        R.mipmap.ic_launcher_purple,
        R.mipmap.ic_launcher_deep_purple,
        R.mipmap.ic_launcher_indigo,
        R.mipmap.ic_launcher_blue,
        R.mipmap.ic_launcher_light_blue,
        R.mipmap.ic_launcher_cyan,
        R.mipmap.ic_launcher_teal,
        R.mipmap.ic_launcher,
        R.mipmap.ic_launcher_light_green,
        R.mipmap.ic_launcher_lime,
        R.mipmap.ic_launcher_yellow,
        R.mipmap.ic_launcher_amber,
        R.mipmap.ic_launcher_orange,
        R.mipmap.ic_launcher_deep_orange,
        R.mipmap.ic_launcher_brown,
        R.mipmap.ic_launcher_blue_grey,
        R.mipmap.ic_launcher_grey_black
    )

    override fun getRepositoryName() = "General-Discussion"
}
