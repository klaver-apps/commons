package com.klaver.commons.compose.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.view.WindowCompat
import com.klaver.commons.compose.components.ardoise.ArdoiseListDivider
import com.klaver.commons.compose.components.ardoise.ArdoiseListGroup
import com.klaver.commons.compose.components.ardoise.ArdoiseListRow
import com.klaver.commons.compose.components.ardoise.ArdoiseProgressIndicator
import com.klaver.commons.compose.components.ardoise.ArdoiseRowTrailing
import com.klaver.commons.compose.components.ardoise.ardoiseTopAppBarColors
import com.klaver.commons.compose.lists.TopAppBarScrollLine
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme
import com.klaver.commons.compose.theme.ardoise.readableWidth
import com.klaver.commons.credits.CreditsComponent
import com.klaver.commons.credits.CreditsInfo
import com.klaver.commons.credits.CreditsLicense
import com.klaver.credits.R

/** Test tags. */
const val CREDITS_LICENSE_ROW_TAG = "credits-license"
const val CREDITS_SOURCE_ROW_TAG = "credits-source"
const val CREDITS_COMPONENT_ROW_TAG = "credits-component-"

/**
 * "Credits and licenses": the notice of the app (name, copyright, origin, free software without warranty, GPL v3
 * §5(d)), its license and its sources, then the components with their license. A row opens the full text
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
    CreditsScaffold(title = stringResource(R.string.klaver_credits_title), goBack = goBack) {
        ArdoiseListGroup {
            Column(modifier = Modifier.padding(ArdoiseSpacing.s4)) {
                Text(
                    text = info.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = ArdoiseTheme.colors.ink,
                )
                CreditsParagraph(info.copyright)
                info.origin?.let { CreditsParagraph(it) }
                CreditsParagraph(stringResource(R.string.klaver_credits_free_software, info.appName, info.license.name))
            }
        }
        ArdoiseListGroup {
            ArdoiseListRow(
                title = info.license.name,
                subtitle = stringResource(R.string.klaver_credits_read_full_text),
                trailing = ArdoiseRowTrailing.Chevron,
                onClick = onOpenLicense,
                modifier = Modifier.testTag(CREDITS_LICENSE_ROW_TAG),
            )
            // No link as long as the address of the sources doesn't exist
            if (info.sourceUrl.isNotBlank()) {
                ArdoiseListDivider()
                ArdoiseListRow(
                    title = stringResource(R.string.klaver_credits_source_code),
                    subtitle = info.sourceUrl,
                    trailing = ArdoiseRowTrailing.Chevron,
                    onClick = { onOpenSource(info.sourceUrl) },
                    modifier = Modifier.testTag(CREDITS_SOURCE_ROW_TAG),
                )
            }
        }
        ArdoiseListGroup(header = stringResource(R.string.klaver_credits_components)) {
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

/** "Author · License" of a component (no word to translate). */
fun componentSummary(component: CreditsComponent): String =
    (listOf(component.author) + component.licenses.map(CreditsLicense::name)).filter { it.isNotBlank() }
        .joinToString(" · ")

/** A text to read, under a header: a notice, the full text of a license. */
data class CreditsText(val header: String, val text: String?)

/**
 * The full text of a license, or what to know about a component: [details] (author, website, license) then [texts]
 * (its notice, then the text of each license). A `null` text is being read. The texts can be selected (copy).
 */
@Composable
fun CreditsTextScreen(
    title: String,
    goBack: () -> Unit,
    details: List<Pair<String, String>> = emptyList(),
    texts: List<CreditsText>,
) {
    CreditsScaffold(title = title, goBack = goBack) {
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
                        label = stringResource(R.string.klaver_credits_loading),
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

/**
 * The secondary screen of Ardoise, as SimpleColumnScaffold of Commons draws it: top bar with the back button and the
 * `title` style, `line` under it once the content scrolls below, reading column of at most 640dp. Kept here so that
 * apps without Commons show the same screen.
 */
@Composable
private fun CreditsScaffold(title: String, goBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val colors = ArdoiseTheme.colors
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    SystemBarIcons(dark = colors.isDark)
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            val layoutDirection = LocalLayoutDirection.current
            val navigationBars = WindowInsets.navigationBars.asPaddingValues()
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = title,
                            modifier = Modifier.fillMaxWidth(),
                            color = colors.ink,
                            style = MaterialTheme.typography.headlineSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = goBack) {
                            Icon(
                                painter = painterResource(R.drawable.ardoise_ic_arrow_back),
                                contentDescription = stringResource(R.string.klaver_credits_back),
                                tint = colors.ink,
                                modifier = Modifier.size(ArdoiseSizes.icon),
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = ardoiseTopAppBarColors(),
                    modifier = Modifier.padding(
                        top = navigationBars.calculateTopPadding(),
                        start = navigationBars.calculateStartPadding(layoutDirection),
                        end = navigationBars.calculateEndPadding(layoutDirection),
                    ),
                    windowInsets = TopAppBarDefaults.windowInsets.exclude(WindowInsets.navigationBars),
                )
                TopAppBarScrollLine(scrollBehavior.state.overlappedFraction)
            }
        },
    ) { paddingValues ->
        val layoutDirection = LocalLayoutDirection.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateStartPadding(layoutDirection),
                    end = paddingValues.calculateEndPadding(layoutDirection),
                )
        ) {
            Box(
                modifier = Modifier
                    .readableWidth()
                    .fillMaxHeight()
                    .align(Alignment.TopCenter)
            ) {
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    content()
                    Spacer(modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()))
                }
            }
        }
    }
}

/** Dark status and navigation bar icons on a light theme, light ones on a dark theme (edge to edge). */
@Composable
private fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view, dark) {
        view.context.findActivity()?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
        onDispose { }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
