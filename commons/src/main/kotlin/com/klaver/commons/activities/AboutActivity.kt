package com.klaver.commons.activities

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.Intent.ACTION_SEND
import android.content.Intent.ACTION_SENDTO
import android.content.Intent.EXTRA_EMAIL
import android.content.Intent.EXTRA_SUBJECT
import android.content.Intent.EXTRA_TEXT
import android.content.Intent.createChooser
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.klaver.commons.R
import com.klaver.commons.compose.alert_dialog.rememberAlertDialogState
import com.klaver.commons.compose.extensions.enableEdgeToEdgeSimple
import com.klaver.commons.compose.screens.AboutScreen
import com.klaver.commons.compose.screens.AboutSection
import com.klaver.commons.compose.screens.HelpUsSection
import com.klaver.commons.compose.screens.OtherSection
import com.klaver.commons.compose.screens.SocialSection
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.dialogs.ConfirmationAdvancedAlertDialog
import com.klaver.commons.extensions.baseConfig
import com.klaver.commons.extensions.getStoreUrl
import com.klaver.commons.extensions.isThankYouInstalled
import com.klaver.commons.extensions.launchAppRatingPage
import com.klaver.commons.extensions.launchMoreAppsFromUsIntent
import com.klaver.commons.extensions.launchPurchaseThankYouIntent
import com.klaver.commons.extensions.launchViewIntent
import com.klaver.commons.extensions.showErrorToast
import com.klaver.commons.extensions.toast
import com.klaver.commons.helpers.APP_ABOUT_CONFIG
import com.klaver.commons.helpers.APP_FAQ
import com.klaver.commons.helpers.APP_ICON_IDS
import com.klaver.commons.helpers.APP_LAUNCHER_NAME
import com.klaver.commons.helpers.APP_LICENSES
import com.klaver.commons.helpers.APP_NAME
import com.klaver.commons.helpers.APP_PACKAGE_NAME
import com.klaver.commons.helpers.APP_REPOSITORY_NAME
import com.klaver.commons.helpers.APP_VERSION_NAME
import com.klaver.commons.helpers.SHOW_FAQ_BEFORE_MAIL
import com.klaver.commons.models.AboutConfig
import com.klaver.commons.models.FAQItem

class AboutActivity : BaseComposeActivity() {
    private val appName get() = intent.getStringExtra(APP_NAME) ?: ""

    /** Configuration d'une app non Fossify (null : comportement Fossify d'origine). */
    private val aboutConfig: AboutConfig? by lazy {
        intent.getSerializableExtra(APP_ABOUT_CONFIG, AboutConfig::class.java)
    }

    private val contactEmail: String?
        get() = aboutConfig?.let { it.contactEmail?.takeIf(String::isNotBlank) }

    private var firstVersionClickTS = 0L
    private var clicksSinceFirstClick = 0

    companion object {
        private const val EASTER_EGG_TIME_LIMIT = 3000L
        private const val EASTER_EGG_REQUIRED_CLICKS = 7
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()
        setContent {
            val context = LocalContext.current
            val resources = context.resources
            AppThemeSurface {
                val showGoogleRelations =
                    remember { resources.getBoolean(R.bool.is_google_play_build) }
                val showGithubRelations = showGithubRelations()
                val config = aboutConfig
                val showDonationLinks = remember {
                    (!isThankYouInstalled() || !showGoogleRelations) && config?.showDonations != false
                }
                val showContributors = config?.showContributors != false
                val showInvite = showGoogleRelations || showGithubRelations
                val showEmail = config == null || contactEmail != null
                val onEmailClickAlertDialogState = getOnEmailClickAlertDialogState()
                AboutScreen(
                    goBack = ::finish,
                    helpUsSection = {
                        if (showGoogleRelations || showInvite || showContributors || showDonationLinks) {
                            HelpUsSection(
                                onRateThisAppClick = ::onRateThisAppClick,
                                onInviteClick = ::onInviteClick,
                                onContributorsClick = ::onContributorsClick,
                                showDonate = showDonationLinks,
                                onDonateClick = ::onDonateClick,
                                showInvite = showInvite,
                                showRateUs = showGoogleRelations,
                                showContributors = showContributors
                            )
                        }
                    },
                    aboutSection = {
                        val setupFAQ = showFAQ()
                        val showSection = if (config == null) {
                            setupFAQ || showGithubRelations
                        } else {
                            setupFAQ || showGithubRelations || showEmail
                        }
                        if (showSection) {
                            AboutSection(
                                setupFAQ = setupFAQ,
                                setupKnownIssues = showGithubRelations,
                                onFAQClick = ::launchFAQActivity,
                                onKnownIssuesClick = ::launchIssueTracker,
                                onEmailClick = {
                                    onEmailClick(onEmailClickAlertDialogState::show)
                                },
                                showEmail = showEmail,
                                emailLabel = contactEmail ?: stringResource(R.string.my_email)
                            )
                        }
                    },
                    socialSection = {
                        if (config?.showSocial != false) {
                            SocialSection(
                                onGithubClick = ::onGithubClick,
                                onRedditClick = ::onRedditClick,
                                onTelegramClick = ::onTelegramClick
                            )
                        }
                    }
                ) {
                    val (versionName, packageName) = getPackageInfo()
                    OtherSection(
                        showMoreApps = showGoogleRelations && config == null,
                        showPrivacyPolicy = config == null || !config.privacyPolicyUrl.isNullOrBlank(),
                        onMoreAppsClick = ::launchMoreAppsFromUsIntent,
                        onPrivacyPolicyClick = ::onPrivacyPolicyClick,
                        onLicenseClick = ::onLicenseClick,
                        versionName = versionName,
                        packageName = packageName,
                        onVersionClick = ::onVersionClick
                    )
                }
            }
        }
    }

    private fun getGithubUrl(): String {
        aboutConfig?.repositoryUrl?.takeIf(String::isNotBlank)?.let { return it.trimEnd('/') }
        return "https://github.com/FossifyOrg/${intent.getStringExtra(APP_REPOSITORY_NAME)}"
    }

    @Composable
    private fun showFAQ() =
        remember { !(intent.getSerializableExtra(APP_FAQ) as? ArrayList<FAQItem>).isNullOrEmpty() }

    @Composable
    private fun showGithubRelations() =
        remember {
            val config = aboutConfig
            if (config != null) {
                !config.repositoryUrl.isNullOrBlank()
            } else {
                !intent.getStringExtra(APP_REPOSITORY_NAME).isNullOrEmpty()
            }
        }

    @Composable
    private fun getPackageInfo(): Pair<String, String> {
        val versionName = remember { intent.getStringExtra(APP_VERSION_NAME) ?: "" }
        val packageName = remember { intent.getStringExtra(APP_PACKAGE_NAME) ?: "" }

        val fullVersion = stringResource(R.string.version_placeholder, versionName)
        return Pair(fullVersion, packageName)
    }

    @Composable
    private fun getOnEmailClickAlertDialogState() =
        rememberAlertDialogState().apply {
            DialogMember {
                ConfirmationAdvancedAlertDialog(
                    alertDialogState = this,
                    message = "${getString(R.string.before_asking_question_read_faq)}\n\n${getString(R.string.make_sure_latest)}",
                    messageId = null,
                    positive = R.string.read_faq,
                    negative = R.string.skip
                ) { success ->
                    if (success) {
                        launchFAQActivity()
                    } else {
                        launchEmailIntent()
                    }
                }
            }
        }

    private fun onEmailClick(
        showConfirmationAdvancedDialog: () -> Unit,
    ) {
        if (intent.getBooleanExtra(SHOW_FAQ_BEFORE_MAIL, false)
            && !baseConfig.wasBeforeAskingShown
        ) {
            baseConfig.wasBeforeAskingShown = true
            showConfirmationAdvancedDialog()
        } else {
            launchEmailIntent()
        }
    }

    private fun launchFAQActivity() {
        val faqItems = intent.getSerializableExtra(APP_FAQ) as ArrayList<FAQItem>
        Intent(applicationContext, FAQActivity::class.java).apply {
            putExtra(
                APP_ICON_IDS,
                intent.getIntegerArrayListExtra(APP_ICON_IDS) ?: ArrayList<String>()
            )
            putExtra(APP_LAUNCHER_NAME, intent.getStringExtra(APP_LAUNCHER_NAME) ?: "")
            putExtra(APP_FAQ, faqItems)
            startActivity(this)
        }
    }

    private fun launchIssueTracker() {
        launchViewIntent(
            "${getGithubUrl()}/issues?q=is:open+is:issue+label:bug"
        )
    }

    private fun launchEmailIntent() {
        val appVersion = getString(R.string.app_version, intent.getStringExtra(APP_VERSION_NAME))
        val deviceOS = getString(R.string.device_os, Build.VERSION.RELEASE)
        val newline = "\n"
        val separator = "------------------------------"
        val body = "$appVersion$newline$deviceOS$newline$separator$newline$newline"

        val address = contactEmail ?: if (packageName.startsWith("org.fossify")) {
            getString(R.string.my_email)
        } else {
            getString(R.string.my_fake_email)
        }

        val selectorIntent = Intent(ACTION_SENDTO)
            .setData("mailto:$address".toUri())
        val emailIntent = Intent(ACTION_SEND).apply {
            putExtra(EXTRA_EMAIL, arrayOf(address))
            putExtra(EXTRA_SUBJECT, appName)
            putExtra(EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            selector = selectorIntent
        }

        try {
            startActivity(emailIntent)
        } catch (e: ActivityNotFoundException) {
            val chooser = createChooser(emailIntent, getString(R.string.send_email))
            try {
                startActivity(chooser)
            } catch (e: Exception) {
                toast(R.string.no_email_client_found)
            }
        } catch (e: Exception) {
            showErrorToast(e)
        }
    }

    private fun onRateThisAppClick() {
        launchAppRatingPage()
    }

    private fun onInviteClick() {
        val storeUrl = when {
            resources.getBoolean(R.bool.is_google_play_build) -> getStoreUrl()
            else -> getGithubUrl()
        }

        val text = String.format(getString(R.string.share_text), appName, storeUrl)
        Intent().apply {
            action = ACTION_SEND
            putExtra(EXTRA_SUBJECT, appName)
            putExtra(EXTRA_TEXT, text)
            type = "text/plain"
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(createChooser(this, getString(R.string.invite_via)))
        }
    }

    private fun onContributorsClick() {
        val intent = Intent(applicationContext, ContributorsActivity::class.java)
        startActivity(intent)
    }

    private fun onDonateClick() {
        if (resources.getBoolean(R.bool.is_google_play_build)) {
            launchPurchaseThankYouIntent()
        } else {
            startActivity(Intent(applicationContext, DonationActivity::class.java))
        }
    }

    private fun onGithubClick() {
        launchViewIntent("https://github.com/FossifyOrg")
    }

    private fun onRedditClick() {
        launchViewIntent("https://www.reddit.com/r/Fossify")
    }


    private fun onTelegramClick() {
        launchViewIntent("https://t.me/Fossify")
    }

    private fun onPrivacyPolicyClick() {
        aboutConfig?.privacyPolicyUrl?.takeIf(String::isNotBlank)?.let {
            launchViewIntent(it)
            return
        }
        val appId = baseConfig.appId.removeSuffix(".debug")
            .removePrefix("org.fossify.")
        val url = "https://www.fossify.org/policy/$appId"
        launchViewIntent(url)
    }

    private fun onLicenseClick() {
        Intent(applicationContext, LicenseActivity::class.java).apply {
            putExtra(
                APP_ICON_IDS,
                intent.getIntegerArrayListExtra(APP_ICON_IDS) ?: ArrayList<String>()
            )
            putExtra(APP_LAUNCHER_NAME, intent.getStringExtra(APP_LAUNCHER_NAME) ?: "")
            putExtra(APP_LICENSES, intent.getLongExtra(APP_LICENSES, 0))
            startActivity(this)
        }
    }

    private fun onVersionClick() {
        if (firstVersionClickTS == 0L) {
            firstVersionClickTS = System.currentTimeMillis()
            Handler(Looper.getMainLooper()).postDelayed({
                firstVersionClickTS = 0L
                clicksSinceFirstClick = 0
            }, EASTER_EGG_TIME_LIMIT)
        }

        clicksSinceFirstClick++
        // Ardoise : plus d'interjection ni d'émoticône (« Hello :) ») en œuf de Pâques
        if (clicksSinceFirstClick >= EASTER_EGG_REQUIRED_CLICKS) {
            firstVersionClickTS = 0L
            clicksSinceFirstClick = 0
        }
    }
}
