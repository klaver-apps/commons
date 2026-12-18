package com.klaver.commons.activities

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.klaver.commons.compose.screens.CreditsScreen
import com.klaver.commons.compose.screens.CreditsText
import com.klaver.commons.compose.screens.CreditsTextScreen
import com.klaver.commons.credits.CreditsComponent
import com.klaver.commons.credits.CreditsInfo
import com.klaver.commons.credits.CreditsLicense
import com.klaver.credits.R
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Page opened above the list: the license of the app, or a component (by its id). */
private const val APP_LICENSE_PAGE = "app-license"

/**
 * The list, and above it the opened page (kept when the screen is recreated); "Back" returns to the list. Used by
 * CreditsActivity (Commons) and [BaseCreditsActivity] (apps without Commons).
 */
@Composable
fun CreditsNavigation(info: CreditsInfo, goBack: () -> Unit, openUrl: (String) -> Unit) {
    var page by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler(enabled = page != null) { page = null }
    val component = info.components.firstOrNull { it.id == page }
    when {
        page == APP_LICENSE_PAGE -> CreditsTextScreen(
            title = info.license.name,
            goBack = { page = null },
            texts = listOf(licenseText(info.license)),
        )

        component != null -> ComponentPage(component, goBack = { page = null })
        else -> CreditsScreen(
            info = info,
            goBack = goBack,
            onOpenLicense = { page = APP_LICENSE_PAGE },
            onOpenSource = openUrl,
            onOpenComponent = { page = it.id },
        )
    }
}

@Composable
private fun ComponentPage(component: CreditsComponent, goBack: () -> Unit) {
    val notice = component.noticeAsset?.let {
        CreditsText(stringResource(R.string.klaver_credits_notice), assetText(it))
    }
    val details = listOf(
        stringResource(R.string.klaver_credits_author) to component.author,
        stringResource(R.string.klaver_credits_website) to component.url,
        stringResource(R.string.klaver_credits_license) to component.licenses.joinToString(", ") { it.name },
        stringResource(R.string.klaver_credits_modules) to component.modules.joinToString("\n"),
    ).filter { (_, value) -> value.isNotBlank() }
    CreditsTextScreen(
        title = component.name,
        goBack = goBack,
        details = details,
        texts = listOfNotNull(notice) + component.licenses.filter { it.textAsset != null }.map { licenseText(it) },
    )
}

@Composable
private fun licenseText(license: CreditsLicense): CreditsText =
    CreditsText(license.name, license.textAsset?.let { assetText(it) })

/** The text of the asset file [path], read off the UI thread; `null` while it is read. */
@Composable
private fun assetText(path: String): String? {
    val context = LocalContext.current
    val text by produceState<String?>(null, path) { value = withContext(Dispatchers.IO) { readAsset(context, path) } }
    return text
}

private fun readAsset(context: Context, path: String): String =
    try {
        context.assets.open(path).bufferedReader().use { it.readText() }
    } catch (_: IOException) {
        ""
    }
