package com.klaver.commons.samples.screens

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.klaver.commons.R
import com.klaver.commons.compose.extensions.MyDevices
import com.klaver.commons.compose.lists.SimpleScaffold
import com.klaver.commons.compose.lists.simpleTopAppBarColors
import com.klaver.commons.compose.lists.topAppBarInsets
import com.klaver.commons.compose.lists.topAppBarPaddings
import com.klaver.commons.compose.theme.AppThemeSurface

@Composable
fun MainScreen(
    openColorCustomization: () -> Unit,
    openCredits: () -> Unit,
    manageBlockedNumbers: () -> Unit,
    showComposeDialogs: () -> Unit,
    showViewDialogs: () -> Unit,
    openTestButton: () -> Unit,
) {
    SimpleScaffold(
        customTopBar = { scrolledColor: Color, _: MutableInteractionSource, scrollBehavior: TopAppBarScrollBehavior, statusBarColor: Int, colorTransitionFraction: Float, contrastColor: Color ->
            TopAppBar(
                title = {},
                scrollBehavior = scrollBehavior,
                colors = simpleTopAppBarColors(statusBarColor, colorTransitionFraction, contrastColor),
                modifier = Modifier.topAppBarPaddings(),
                windowInsets = topAppBarInsets()
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = openColorCustomization
            ) {
                Text(stringResource(id = R.string.color_customization))
            }
            Button(
                onClick = openCredits
            ) {
                Text(stringResource(id = R.string.credits_and_licenses))
            }
            Button(
                onClick = manageBlockedNumbers
            ) {
                Text("Manage blocked numbers")
            }
            Button(
                onClick = showComposeDialogs
            ) {
                Text("Compose dialogs")
            }
            Button(
                onClick = showViewDialogs
            ) {
                Text("View dialogs")
            }
            Button(
                onClick = openTestButton
            ) {
                Text("Test button")
            }
        }
    }
}

@Composable
@MyDevices
private fun MainScreenPreview() {
    AppThemeSurface {
        MainScreen(
            openColorCustomization = {},
            openCredits = {},
            manageBlockedNumbers = {},
            showComposeDialogs = {},
            showViewDialogs = {},
            openTestButton = {},
        )
    }
}
