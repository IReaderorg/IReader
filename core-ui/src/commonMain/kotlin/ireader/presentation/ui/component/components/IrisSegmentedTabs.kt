/*
 * Adapted from Iris UI Kit, Copyright 2026 Markus-Q. Apache-2.0.
 * https://github.com/Markus-Q/ColorOS-17-Jetpack-Compose/tree/6eecaf8bdd7280ece47381d2567bba535feff734
 * IReader uses semantic tabs, Material colors, RTL geometry, counts and its own motion policy.
 */
package ireader.presentation.ui.component.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.AnimationPolicy
import ireader.presentation.ui.component.animations.spring
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.launch
import kotlin.math.PI

@Composable
fun IrisSegmentedTabs(
    options: ImmutableList<SegmentOption>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false
) {
    if (options.isEmpty()) return
    val selected = selectedIndex.takeIf { it in options.indices }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .selectableGroup()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(if (selected == null) Modifier else segmentIndicator(selected, options.size, reducedMotion))
            .padding(horizontal = 4.dp)
    ) {
        options.forEachIndexed { index, option ->
            val active = index == selected
            SegmentLabel(
                option = option,
                selected = active,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .selectable(
                        selected = active,
                        role = Role.Tab,
                        interactionSource = null,
                        indication = PillIndication(MaterialTheme.colorScheme.primary)
                    ) {
                        if (!active) onSelectedChange(index)
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun SegmentLabel(option: SegmentOption, selected: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val content = if (selected) colors.primary else colors.onSurfaceVariant
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        Text(
            text = option.label,
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = content,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (option.count > 0) {
            Text(
                text = option.count.toString(),
                modifier = Modifier.background(content.copy(alpha = 0.1f), CircleShape)
                    .padding(horizontal = 6.dp, vertical = 1.dp),
                style = MaterialTheme.typography.labelSmall,
                color = content,
                maxLines = 1
            )
        }
    }
}

private fun edgeSpring(response: Float) = spring<Float>(
    dampingRatio = 0.85f,
    stiffness = (2.0 * PI / response).let { (it * it).toFloat() }
)

@Composable
private fun segmentIndicator(index: Int, count: Int, reducedMotion: Boolean): Modifier {
    val enabled = !reducedMotion && AnimationPolicy.animationsEnabledState.value
    val start = remember(count, enabled) { Animatable(index.toFloat()) }
    val end = remember(count, enabled) { Animatable(index + 1f) }
    LaunchedEffect(index, count, enabled) {
        if (!enabled) return@LaunchedEffect
        val forward = index + 1f > end.targetValue
        // The leading edge settles first, so the thumb stretches slightly in transit.
        launch { start.animateTo(index.toFloat(), edgeSpring(if (forward) 0.47f else 0.405f)) }
        launch { end.animateTo(index + 1f, edgeSpring(if (forward) 0.405f else 0.47f)) }
    }
    val thumb = MaterialTheme.colorScheme.surface
    return Modifier.drawBehind {
        val inset = 4.dp.toPx()
        val segment = (size.width - 2 * inset) / count
        val x0 = inset + segment * if (enabled) start.value else index.toFloat()
        val x1 = inset + segment * if (enabled) end.value else index + 1f
        val left = if (layoutDirection == LayoutDirection.Rtl) size.width - x1 else x0
        drawRoundRect(
            color = thumb,
            topLeft = Offset(left, inset),
            size = Size(x1 - x0, size.height - 2 * inset),
            cornerRadius = CornerRadius(size.height / 2 - inset)
        )
    }
}
