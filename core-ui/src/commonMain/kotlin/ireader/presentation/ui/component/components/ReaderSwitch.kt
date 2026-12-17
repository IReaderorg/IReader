/*
 * Adapted from Iris UI Kit, Copyright 2026 Markus-Q. Apache-2.0.
 * https://github.com/Markus-Q/ColorOS-17-Jetpack-Compose/tree/6eecaf8bdd7280ece47381d2567bba535feff734
 * The 44 × 24 dp track and stretching thumb use a single draw-time animation.
 */
package ireader.presentation.ui.component.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.ui.component.AnimationPolicy
import ireader.presentation.ui.component.LocalPerformanceConfig
import ireader.presentation.ui.component.animations.spring

@Composable
fun ReaderSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        ReaderSwitchTrack(checked, onCheckedChange, enabled)
    }
}

/** The parent owns tap, keyboard and accessibility. Only a horizontal drag belongs to the thumb. */
@Composable
internal fun ReaderSwitchTrack(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    enabled: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val onChange by rememberUpdatedState(onCheckedChange)
    val target = if (checked) 1f else 0f
    val instant = LocalEInkMode.current || AnimationPolicy.animationsDisabled ||
        LocalPerformanceConfig.current.animationDurationMs == 0
    val position = remember { Animatable(target) }
    var dragged by remember(enabled, rtl) { mutableFloatStateOf(Float.NaN) }
    var releases by remember { mutableIntStateOf(0) }
    // The pointer drives drawing directly. Continue from the last drag position on release.
    LaunchedEffect(target, instant, releases) {
        if (!dragged.isNaN()) {
            position.snapTo(dragged)
            dragged = Float.NaN
        }
        if (instant) {
            position.snapTo(target)
        } else if (position.value != target) {
            position.animateTo(target, spring(dampingRatio = 0.82f, stiffness = 600f))
        }
    }
    val drag = if (enabled) {
        Modifier.pointerInput(checked, rtl) {
            detectHorizontalDragGestures(
                onDragCancel = { releases++ },
                onDragEnd = {
                    val next = dragged >= 0.5f
                    releases++
                    if (next != checked) onChange?.invoke(next)
                }
            ) { change, _ ->
                val physical = ((change.position.x - size.height / 2f) / (size.width - size.height)).coerceIn(0f, 1f)
                dragged = if (rtl) 1f - physical else physical
            }
        }
    } else Modifier

    Canvas(Modifier.size(44.dp, 24.dp).then(drag)) {
        val progress = when {
            !dragged.isNaN() -> dragged
            instant -> target
            else -> position.value.coerceIn(0f, 1f)
        }
        drawSwitch(colors, enabled, progress, if (rtl) 1f - progress else progress)
    }
}

private fun DrawScope.drawSwitch(colors: ColorScheme, enabled: Boolean, progress: Float, fraction: Float) {
    val track = if (enabled) {
        lerp(colors.outline, colors.primary, progress)
    } else {
        colors.onSurface.copy(alpha = 0.12f)
    }
    val thumb = if (enabled) {
        lerp(colors.surface, colors.onPrimary, progress)
    } else {
        colors.onSurface.copy(alpha = 0.38f)
    }
    val inset = 3.dp.toPx()
    val diameter = size.height - 2 * inset
    val stretch = 8.dp.toPx() * fraction * (1f - fraction)
    drawRoundRect(track, cornerRadius = CornerRadius(size.height / 2))
    drawRoundRect(
        color = thumb,
        topLeft = Offset(inset + fraction * (size.width - size.height) - stretch, inset),
        size = Size(diameter + 2 * stretch, diameter),
        cornerRadius = CornerRadius(diameter / 2)
    )
}
