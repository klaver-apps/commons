package com.klaver.commons.compose.components

import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.util.TypedValue
import android.widget.TextView
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.viewinterop.AndroidView
import com.klaver.commons.R
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.theme.AppThemeSurface
import com.klaver.commons.compose.theme.SimpleTheme
import com.klaver.commons.helpers.FontHelper
import com.klaver.commons.extensions.fromHtml
import com.klaver.commons.extensions.removeUnderlines

/**
 * Texte avec liens. Ardoise : les liens (accent) sont toujours soulignés, pour ne pas dépendre de la couleur ;
 * la taille vient de [style] (LocalTextStyle par défaut) sauf si [fontSize] est précisé.
 */
@Composable
fun LinkifyTextComponent(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = TextUnit.Unspecified,
    removeUnderlines: Boolean = false,
    textAlignment: Int = TextView.TEXT_ALIGNMENT_TEXT_START,
    style: TextStyle = LocalTextStyle.current,
    text: () -> Spanned
) {
    val context = LocalContext.current
    val customLinkifyTextView = remember {
        TextView(context)
    }
    val textColor = SimpleTheme.colorScheme.onSurface
    val linkTextColor = SimpleTheme.colorScheme.primary
    val textSize = if (fontSize.isSpecified) fontSize else style.fontSize
    val lineHeight = style.lineHeight
    AndroidView(modifier = modifier, factory = { customLinkifyTextView }) { textView ->
        textView.setTextColor(textColor.toArgb())
        textView.setLinkTextColor(linkTextColor.toArgb())
        textView.text = text()
        textView.textAlignment = textAlignment
        if (textSize.isSpecified) {
            textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize.value)
        }
        if (lineHeight.isSpecified) {
            textView.setLineHeight(TypedValue.COMPLEX_UNIT_SP, lineHeight.value)
        }
        textView.typeface = FontHelper.getTypeface(context)
        textView.movementMethod = LinkMovementMethod.getInstance()

        if (removeUnderlines) {
            customLinkifyTextView.removeUnderlines()
        }
    }
}

@Composable
@MyDevices
private fun LinkifyTextComponentPreview() = AppThemeSurface {
    val source = stringResource(id = R.string.contributors_label)
    LinkifyTextComponent {
        source.fromHtml()
    }
}
