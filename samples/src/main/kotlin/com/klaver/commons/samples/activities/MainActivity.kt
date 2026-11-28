package com.klaver.commons.samples.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import com.klaver.commons.activities.BaseSimpleActivity
import com.klaver.commons.activities.ManageBlockedNumbersActivity
import com.klaver.commons.compose.extensions.appLaunchedCompose
import com.klaver.commons.compose.extensions.enableEdgeToEdgeSimple
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.dialogs.ConfirmationDialog
import com.klaver.commons.extensions.toast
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
                MainScreen(
                    openColorCustomization = ::startCustomizationActivity,
                    openCredits = ::startCreditsActivity,
                    manageBlockedNumbers = {
                        startActivity(Intent(this@MainActivity, ManageBlockedNumbersActivity::class.java))
                    },
                    showComposeDialogs = {
                        startActivity(Intent(this@MainActivity, TestDialogActivity::class.java))
                    },
                    showViewDialogs = {
                        startActivity(Intent(this@MainActivity, ViewDialogsActivity::class.java))
                    },
                    openTestButton = {
                        // confirmation destructive Ardoise : seul « Supprimer » appelle le callback
                        ConfirmationDialog(
                            activity = this@MainActivity,
                            messageId = com.klaver.commons.R.string.delete_consequence,
                            positive = com.klaver.commons.R.string.delete,
                            dialogTitle = getString(com.klaver.commons.R.string.delete_this_item_question),
                            destructive = true
                        ) {
                            toast(com.klaver.commons.R.string.status_success)
                        }
                    },
                )
            }
        }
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
}
