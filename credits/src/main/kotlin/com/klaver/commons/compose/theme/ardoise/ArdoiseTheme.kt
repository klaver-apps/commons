package com.klaver.commons.compose.theme.ardoise

import android.app.UiModeManager
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import com.klaver.commons.helpers.isHighContrastEnabled

/** Access to the design tokens from Compose, in addition to MaterialTheme.colorScheme / typography / shapes. */
object ArdoiseTheme {
    val colors: ArdoiseColors
        @Composable
        @ReadOnlyComposable
        get() = LocalArdoiseColors.current

    val spacing get() = ArdoiseSpacing
    val sizes get() = ArdoiseSizes
    val radius get() = ArdoiseRadius
    val motion get() = ArdoiseMotion
    val state get() = ArdoiseState
    val textStyles get() = ArdoiseTextStyles

    /** Elevation of what floats (sheet, dialog, menu, snackbar, FAB) for the current theme. */
    val floatElevation: Dp
        @Composable
        @ReadOnlyComposable
        get() = with(LocalArdoiseColors.current) {
            when {
                isHighContrast -> ArdoiseElevation.none
                isDark -> ArdoiseElevation.floatDark
                else -> ArdoiseElevation.floatLight
            }
        }
}

/** True when "Remove animations" is on: short fades instead of slides. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** The phone's contrast level, updated live (dark-hc / light-hc themes). */
@Composable
fun rememberHighContrast(): Boolean {
    val context = LocalContext.current
    val view = LocalView.current
    if (view.isInEditMode) return false

    var highContrast by remember { mutableStateOf(context.isHighContrastEnabled()) }
    // Contrast listeners exist since Android 14; :credits goes down to API 24 (apps without Commons).
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        DisposableEffect(context) {
            val uiModeManager = context.getSystemService(UiModeManager::class.java)
            val listener = UiModeManager.ContrastChangeListener { highContrast = context.isHighContrastEnabled() }
            uiModeManager?.addContrastChangeListener(context.mainExecutor, listener)
            onDispose { uiModeManager?.removeContrastChangeListener(listener) }
        }
    }
    return highContrast
}

/** True when the system animations are disabled (duration scale at 0). */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    val view = LocalView.current
    if (view.isInEditMode) return false
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/** surface-edge border: invisible in the standard themes, 1dp with strong contrast in high contrast. */
@Composable
@ReadOnlyComposable
fun Modifier.ardoiseSurfaceEdge(shape: Shape = RectangleShape): Modifier {
    val colors = LocalArdoiseColors.current
    return if (colors.isHighContrast) border(ArdoiseSizes.line, colors.surfaceEdge, shape) else this
}

/**
 * Border of a menu (dropdown / overflow): a thin `line` border in the standard themes, surface-edge in high
 * contrast (one border only, it replaces [ardoiseSurfaceEdge]).
 */
@Composable
@ReadOnlyComposable
fun ardoiseMenuBorder(): BorderStroke {
    val colors = LocalArdoiseColors.current
    return BorderStroke(ArdoiseSizes.line, if (colors.isHighContrast) colors.surfaceEdge else colors.line)
}

/**
 * Keyboard / D-pad focus ring (focus-ring): a [gap] of background (bg) then [width] of accent around the element,
 * following its shape. Place this modifier before the clickable / toggleable of the element.
 */
fun Modifier.ardoiseFocusRing(colors: ArdoiseColors, shape: Shape): Modifier = this then FocusRingElement(
    ringColor = colors.focus,
    gapColor = colors.bg,
    width = if (colors.isHighContrast) ArdoiseSizes.focusRingHighContrast else ArdoiseSizes.focusRing,
    gap = ArdoiseSizes.focusRingGap,
    shape = shape,
)

private data class FocusRingElement(
    val ringColor: Color,
    val gapColor: Color,
    val width: Dp,
    val gap: Dp,
    val shape: Shape,
) : ModifierNodeElement<FocusRingNode>() {
    override fun create() = FocusRingNode(ringColor, gapColor, width, gap, shape)

    override fun InspectorInfo.inspectableProperties() {
        name = "ardoiseFocusRing"
        properties["ringColor"] = ringColor
        properties["width"] = width
        properties["shape"] = shape
    }

    override fun update(node: FocusRingNode) {
        node.ringColor = ringColor
        node.gapColor = gapColor
        node.width = width
        node.gap = gap
        node.shape = shape
        node.invalidateDraw()
    }
}

private class FocusRingNode(
    var ringColor: Color,
    var gapColor: Color,
    var width: Dp,
    var gap: Dp,
    var shape: Shape,
) : Modifier.Node(), FocusEventModifierNode, DrawModifierNode {
    private var focused = false

    override fun onFocusEvent(focusState: FocusState) {
        if (focused != focusState.hasFocus) {
            focused = focusState.hasFocus
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (!focused) return
        val gapPx = gap.toPx()
        val ringPx = width.toPx()
        drawRing(gapColor, gapPx / 2, gapPx)
        drawRing(ringColor, gapPx + ringPx / 2, ringPx)
    }

    // stroke centered at [offset] outside the edge of the element
    private fun ContentDrawScope.drawRing(color: Color, offset: Float, strokeWidth: Float) {
        val ringSize = Size(size.width + offset * 2, size.height + offset * 2)
        val outline = shape.createOutline(ringSize, layoutDirection, this)
        translate(-offset, -offset) {
            drawOutline(outline, color, style = Stroke(width = strokeWidth))
        }
    }
}

/**
 * A centered reading column, limited to 640dp on large screens (tablet, wide window). It fills the whole
 * available width up to that limit, even if its content does not measure it: a `matchParentSize()` child
 * (the scrolling column of the settings screens) gives no size to its parent, which would otherwise be 0 wide.
 */
fun Modifier.readableWidth(): Modifier = this
    .fillMaxWidth()
    .wrapContentWidth(Alignment.CenterHorizontally)
    .widthIn(max = ArdoiseSpacing.readingMaxWidth)
    .fillMaxWidth()
