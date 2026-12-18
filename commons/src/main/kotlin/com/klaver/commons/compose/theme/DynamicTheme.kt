package com.klaver.commons.compose.theme

import android.content.Context
import com.klaver.commons.compose.theme.model.Theme

/**
 * Ardoise : il n'y a plus qu'un thème, qui suit le téléphone (clair/sombre, contraste, accent).
 * Les couleurs effectives sont fournies par [Theme] via LocalArdoiseColors et MaterialTheme.colorScheme.
 */
@Suppress("UNUSED_PARAMETER")
fun getTheme(context: Context, materialYouTheme: Theme.SystemDefaultMaterialYou): Theme = materialYouTheme
