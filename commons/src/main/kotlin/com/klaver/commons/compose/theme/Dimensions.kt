package com.klaver.commons.compose.theme

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import com.klaver.commons.compose.theme.ardoise.ArdoiseSizes
import com.klaver.commons.compose.theme.ardoise.ArdoiseSpacing
import com.klaver.commons.compose.theme.model.Dimensions

// 4dp grid (space-1 to space-4); the former off-grid 2dp extraSmall is now space-1
internal val CommonDimensions = Dimensions(
    padding = Dimensions.Paddings(
        extraSmall = ArdoiseSpacing.s1,
        small = ArdoiseSpacing.s1,
        medium = ArdoiseSpacing.s2,
        large = ArdoiseSpacing.s3,
        extraLarge = ArdoiseSpacing.s4,
    ),
    icon = Dimensions.IconSizes(
        extraSmall = ArdoiseSizes.icon,
        small = ArdoiseSizes.leadTile,
        medium = ArdoiseSizes.avatar,
        large = ArdoiseSizes.fab,
        extraLarge = ArdoiseSizes.topBar,
    )
)

val LocalDimensions: ProvidableCompositionLocal<Dimensions> =
    staticCompositionLocalOf { CommonDimensions }
