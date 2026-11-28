package com.klaver.commons.compose.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.klaver.commons.R
import com.klaver.commons.compose.components.ardoise.ArdoiseListDivider
import com.klaver.commons.compose.components.ardoise.ArdoiseListGroup
import com.klaver.commons.compose.components.ardoise.ArdoiseListRow
import com.klaver.commons.compose.components.ardoise.ArdoiseProgressIndicator
import com.klaver.commons.compose.components.ardoise.ArdoiseRowTrailing
import com.klaver.commons.compose.lists.SimpleColumnScaffold
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme
import com.klaver.commons.credits.CreditsComponent
import com.klaver.commons.credits.CreditsInfo
import com.klaver.commons.credits.CreditsLicense

/** Repères des tests. */
const val CREDITS_LICENSE_ROW_TAG = "credits-license"
const val CREDITS_SOURCE_ROW_TAG = "credits-source"
const val CREDITS_COMPONENT_ROW_TAG = "credits-component-"

/**
 * « Crédits et licences » : l'avis de l'app (nom, copyright, origine, logiciel libre sans garantie, GPL v3
 * §5(d)), sa licence et ses sources, puis les composants avec leur licence. Une ligne ouvre le texte complet
 * ([CreditsTextScreen]).
 */
@Composable
fun CreditsScreen(
    info: CreditsInfo,
    goBack: () -> Unit,
    onOpenLicense: () -> Unit,
    onOpenSource: (String) -> Unit,
    onOpenComponent: (CreditsComponent) -> Unit,
) {
    SimpleColumnScaffold(title = stringResource(R.string.credits_and_licenses), goBack = goBack) {
        ArdoiseListGroup {
            Column(modifier = Modifier.padding(ArdoiseSpacing.s4)) {
                Text(
                    text = info.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = ArdoiseTheme.colors.ink,
                )
                CreditsParagraph(info.copyright)
                info.origin?.let { CreditsParagraph(it) }
                CreditsParagraph(stringResource(R.string.credits_free_software, info.appName, info.license.name))
            }
        }
        ArdoiseListGroup {
            ArdoiseListRow(
                title = info.license.name,
                subtitle = stringResource(R.string.credits_read_full_text),
                trailing = ArdoiseRowTrailing.Chevron,
                onClick = onOpenLicense,
                modifier = Modifier.testTag(CREDITS_LICENSE_ROW_TAG),
            )
            // Pas de lien tant que l'adresse des sources n'existe pas
            if (info.sourceUrl.isNotBlank()) {
                ArdoiseListDivider()
                ArdoiseListRow(
                    title = stringResource(R.string.credits_source_code),
                    subtitle = info.sourceUrl,
                    trailing = ArdoiseRowTrailing.Chevron,
                    onClick = { onOpenSource(info.sourceUrl) },
                    modifier = Modifier.testTag(CREDITS_SOURCE_ROW_TAG),
                )
            }
        }
        ArdoiseListGroup(header = stringResource(R.string.credits_components)) {
            info.components.forEachIndexed { index, component ->
                if (index > 0) ArdoiseListDivider()
                ArdoiseListRow(
                    title = component.name,
                    subtitle = componentSummary(component),
                    trailing = ArdoiseRowTrailing.Chevron,
                    onClick = { onOpenComponent(component) },
                    modifier = Modifier.testTag(CREDITS_COMPONENT_ROW_TAG + component.id),
                )
            }
        }
    }
}

/** « Auteur · Licence » d'un composant (sans mot à traduire). */
fun componentSummary(component: CreditsComponent): String =
    (listOf(component.author) + component.licenses.map(CreditsLicense::name)).joinToString(" · ")

/** Un texte à lire, sous un en-tête : un avis, le texte complet d'une licence. */
data class CreditsText(val header: String, val text: String?)

/**
 * Le texte complet d'une licence, ou ce qu'il faut savoir d'un composant : [details] (auteur, site, licence)
 * puis [texts] (son avis, puis le texte de chaque licence). Un texte `null` est en cours de lecture.
 * Les textes se sélectionnent (copier).
 */
@Composable
fun CreditsTextScreen(
    title: String,
    goBack: () -> Unit,
    details: List<Pair<String, String>> = emptyList(),
    texts: List<CreditsText>,
) {
    SimpleColumnScaffold(title = title, goBack = goBack) {
        if (details.isNotEmpty()) {
            ArdoiseListGroup {
                details.forEachIndexed { index, (label, value) ->
                    if (index > 0) ArdoiseListDivider()
                    ArdoiseListRow(title = label, subtitle = value)
                }
            }
        }
        texts.forEach { text ->
            ArdoiseListGroup(header = text.header) {
                if (text.text == null) {
                    ArdoiseProgressIndicator(
                        label = stringResource(R.string.loading_progress),
                        modifier = Modifier.padding(ArdoiseSpacing.s4),
                    )
                } else {
                    SelectionContainer {
                        Text(
                            text = text.text.trimEnd(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ArdoiseTheme.colors.ink,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(ArdoiseSpacing.s4),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditsParagraph(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = ArdoiseTheme.colors.inkSecondary,
        modifier = Modifier.padding(top = ArdoiseSpacing.s2),
    )
}
