package com.klaver.commons.compose.theme

import android.content.Context
import com.klaver.commons.compose.theme.model.Theme

/**
 * There is only one theme left, which follows the phone (light/dark, contrast, accent). The actual colors are
 * provided by [Theme] through LocalArdoiseColors and MaterialTheme.colorScheme.
 */
@Suppress("UNUSED_PARAMETER")
fun getTheme(context: Context, materialYouTheme: Theme.SystemDefaultMaterialYou): Theme = materialYouTheme
