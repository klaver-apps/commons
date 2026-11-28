package com.klaver.commons.activities

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.klaver.commons.R
import com.klaver.commons.compose.extensions.enableEdgeToEdgeSimple
import com.klaver.commons.compose.screens.CreditsScreen
import com.klaver.commons.compose.screens.CreditsText
import com.klaver.commons.compose.screens.CreditsTextScreen
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.credits.CreditsComponent
import com.klaver.commons.credits.CreditsInfo
import com.klaver.commons.credits.CreditsLicense
import com.klaver.commons.credits.CreditsProvider
import com.klaver.commons.extensions.toast
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Réglages › Crédits et licences : l'écran court d'une app qui sera distribuée (avis de copyright, sans
 * garantie, licence de l'app lisible hors ligne, sources, composants et leurs licences). Son contenu vient de
 * l'`Application` ([CreditsProvider]) ; sans elle, l'écran se ferme. Ouvert par
 * [BaseSimpleActivity.startCreditsActivity].
 */
class CreditsActivity : BaseComposeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val info = (application as? CreditsProvider)?.credits(this)
        if (info == null) {
            finish()
            return
        }
        enableEdgeToEdgeSimple()
        setContent {
            AppThemeSurface {
                CreditsNavigation(info = info, goBack = ::finish, openUrl = ::openUrl)
            }
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            toast(R.string.no_app_found)
        }
    }
}

/** Page ouverte au-dessus de la liste : la licence de l'app, ou un composant (par son identité). */
private const val APP_LICENSE_PAGE = "app-license"

/**
 * La liste, et au-dessus d'elle la page ouverte (gardée à la recréation de l'écran) ; « Retour » y ramène.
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
    val notice = component.noticeAsset?.let { CreditsText(stringResource(R.string.credits_notice), assetText(it)) }
    CreditsTextScreen(
        title = component.name,
        goBack = goBack,
        details = listOf(
            stringResource(R.string.credits_author) to component.author,
            stringResource(R.string.website) to component.url,
            stringResource(R.string.credits_license) to component.licenses.joinToString(", ") { it.name },
        ),
        texts = listOfNotNull(notice) + component.licenses.filter { it.textAsset != null }.map { licenseText(it) },
    )
}

@Composable
private fun licenseText(license: CreditsLicense): CreditsText =
    CreditsText(license.name, license.textAsset?.let { assetText(it) })

/** Le texte du fichier [path] des assets, lu hors du fil de l'interface ; `null` tant qu'il est lu. */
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
