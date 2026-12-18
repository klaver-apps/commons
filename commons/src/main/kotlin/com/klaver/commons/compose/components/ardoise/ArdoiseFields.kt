package com.klaver.commons.compose.components.ardoise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.klaver.commons.R
import com.klaver.commons.compose.theme.ardoise.ArdoisePillShape
import com.klaver.commons.compose.theme.ardoise.ArdoiseShapes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.ardoise.ArdoiseTheme

/**
 * Champ de saisie (TextField) : libellé fixe au-dessus (jamais flottant), 52dp, fond surface, bord 1dp
 * line-strong → accent au focus, radius-md. Erreur sous le champ avec l'icône `error`, qui dit comment
 * corriger. [password] ajoute le bouton afficher / masquer et l'autoremplissage du mot de passe.
 */
@Composable
fun ArdoiseTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
    placeholder: String? = null,
    helper: String? = null,
    error: String? = null,
    optional: Boolean = false,
    password: Boolean = false,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: (() -> Unit)? = null,
) {
    val colors = ArdoiseTheme.colors
    var visible by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(ArdoiseSpacing.s1)) {
        Text(
            text = if (optional) stringResource(R.string.field_optional, label) else label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = fieldModifier
                .fillMaxWidth()
                .heightIn(min = ArdoiseSizes.controlLg)
                .then(if (password) Modifier.semantics { contentType = ContentType.Password } else Modifier),
            textStyle = MaterialTheme.typography.bodyLarge,
            placeholder = placeholder?.let { { Text(text = it, color = colors.placeholder) } },
            isError = error != null,
            singleLine = singleLine,
            shape = ArdoiseShapes.medium,
            visualTransformation = if (password && !visible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (password) KeyboardType.Password else keyboardType,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(onAny = { onImeAction?.invoke() }),
            trailingIcon = if (password) {
                {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            painter = painterResource(
                                if (visible) R.drawable.ardoise_ic_visibility_off else R.drawable.ardoise_ic_visibility
                            ),
                            contentDescription = stringResource(
                                if (visible) R.string.hide_password else R.string.show_password
                            ),
                        )
                    }
                }
            } else {
                null
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                errorContainerColor = colors.surface,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.lineStrong,
                errorBorderColor = colors.danger,
                focusedTextColor = colors.ink,
                unfocusedTextColor = colors.ink,
                cursorColor = colors.accent,
            ),
        )
        val hint = error ?: helper
        if (hint != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ArdoiseSpacing.s1),
            ) {
                if (error != null) {
                    Icon(
                        painter = painterResource(R.drawable.ardoise_ic_error), contentDescription = null,
                        tint = colors.danger, modifier = Modifier.size(ArdoiseSizes.iconSmall),
                    )
                }
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (error != null) colors.danger else colors.inkSecondary,
                )
            }
        }
    }
}

/**
 * Champ de recherche (SearchField) en pilule : loupe 20dp à gauche, bouton pour effacer à droite dès qu'il y a
 * du texte, 48dp de haut sur surface-high. [placeholder] nomme le périmètre (« Rechercher dans les listes »).
 */
@Composable
fun ArdoiseSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: Painter? = null,
    onSearch: (() -> Unit)? = null,
) {
    val colors = ArdoiseTheme.colors
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ArdoiseSizes.touchMin),
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = {
            Text(text = placeholder, color = colors.placeholder, style = MaterialTheme.typography.bodyLarge)
        },
        leadingIcon = {
            Icon(
                painter = leadingIcon ?: painterResource(R.drawable.ardoise_ic_search), contentDescription = null,
                tint = colors.inkSecondary, modifier = Modifier.size(ArdoiseSizes.iconSmall),
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ardoise_ic_cancel),
                        contentDescription = stringResource(R.string.clear_search),
                        tint = colors.inkSecondary, modifier = Modifier.size(ArdoiseSizes.iconSmall),
                    )
                }
            }
        } else {
            null
        },
        singleLine = true,
        shape = ArdoisePillShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceHigh,
            unfocusedContainerColor = colors.surfaceHigh,
            focusedIndicatorColor = colors.surfaceHigh.copy(alpha = 0f),
            unfocusedIndicatorColor = colors.surfaceHigh.copy(alpha = 0f),
            focusedTextColor = colors.ink,
            unfocusedTextColor = colors.ink,
            cursorColor = colors.accent,
        ),
    )
}
