/*
 * Adapted from Iris UI Kit, Copyright 2026 Markus-Q. Apache-2.0.
 * IReader uses a 48 dp target, Material colors and a single draw-time transition.
 */
package ireader.presentation.ui.component.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.excluded
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.ui.component.AnimationPolicy
import ireader.presentation.ui.component.LocalPerformanceConfig
import ireader.presentation.ui.component.animations.animateFloatAsState
import ireader.presentation.ui.component.animations.tween

@Composable
fun ReaderCheckbox(
    checked: Boolean,
    label: String,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .toggleable(
                value = checked,
                interactionSource = null,
                indication = PillIndication(colors.primary),
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        ReaderCheckboxMark(checked)
    }
}

@Composable
fun ReaderFilterRow(
    title: String,
    state: ToggleableState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val excluded = state == ToggleableState.Indeterminate
    val description = if (excluded) localize(Res.string.excluded).trim() else null
    ReaderSettingsRow(
        title = title,
        description = null,
        icon = null,
        enabled = true,
        modifier = modifier
            .triStateToggleable(
                state = state,
                interactionSource = null,
                indication = PillIndication(MaterialTheme.colorScheme.primary),
                role = Role.Checkbox,
                onClick = onClick
            )
            .semantics { if (description != null) stateDescription = description }
    ) {
        if (excluded) {
            val colors = MaterialTheme.colorScheme
            Canvas(Modifier.size(20.dp)) {
                drawRoundRect(colors.error, cornerRadius = CornerRadius(6.dp.toPx()))
                drawLine(
                    color = colors.onError,
                    start = Offset(size.width * 0.24f, center.y),
                    end = Offset(size.width * 0.76f, center.y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        } else {
            ReaderCheckboxMark(state == ToggleableState.On)
        }
    }
}

@Composable
private fun ReaderCheckboxMark(checked: Boolean) {
    val colors = MaterialTheme.colorScheme
    val target = if (checked) 1f else 0f
    val animate = !LocalEInkMode.current && !AnimationPolicy.animationsDisabled &&
        LocalPerformanceConfig.current.animationDurationMs > 0
    val animation = if (animate) {
        animateFloatAsState(target, tween(150), label = "Checkbox")
    } else {
        null
    }
    Canvas(Modifier.size(20.dp)) {
        val progress = animation?.value ?: target
        val radius = CornerRadius(6.dp.toPx())
        if (progress < 1f) {
            val line = 1.7.dp.toPx()
            drawRoundRect(
                colors.outline,
                topLeft = Offset(line / 2, line / 2),
                size = Size(size.width - line, size.height - line),
                cornerRadius = radius,
                style = Stroke(line)
            )
        }
        if (progress > 0f) {
            drawRoundRect(colors.primary, cornerRadius = radius, alpha = progress)
            val w = size.width
            val start = Offset(0.22f * w, 0.5f * w)
            val elbow = Offset(0.44f * w, 0.7f * w)
            val end = Offset(0.81f * w, 0.31f * w)
            val stroke = 2.dp.toPx()
            val first = (progress / 0.36f).coerceAtMost(1f)
            drawLine(colors.onPrimary, start, start + (elbow - start) * first, stroke, StrokeCap.Round)
            if (progress > 0.36f) {
                val second = (progress - 0.36f) / 0.64f
                drawLine(colors.onPrimary, elbow, elbow + (end - elbow) * second, stroke, StrokeCap.Round)
            }
        }
    }
}
