package ireader.presentation.ui.component.components

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** Uniform feedback for pills and circular controls, without a travelling ripple. */
data class PillIndication(val color: Color) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): Modifier.Node =
        PillNode(color, interactionSource)
}

private class PillNode(
    private val color: Color,
    private val source: InteractionSource
) : Modifier.Node(), DrawModifierNode {
    private var pressed = false
    private var hovered = false
    private var focused = false

    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collect {
                when (it) {
                    is PressInteraction.Press -> pressed = true
                    is PressInteraction.Release, is PressInteraction.Cancel -> pressed = false
                    is HoverInteraction.Enter -> hovered = true
                    is HoverInteraction.Exit -> hovered = false
                    is FocusInteraction.Focus -> focused = true
                    is FocusInteraction.Unfocus -> focused = false
                }
                invalidateDraw()
            }
        }
    }

    override fun onDetach() {
        pressed = false
        hovered = false
        focused = false
    }

    override fun ContentDrawScope.draw() {
        val radius = size.minDimension / 2
        if (pressed || hovered) {
            drawRoundRect(color, cornerRadius = CornerRadius(radius), alpha = if (pressed) 0.15f else 0.07f)
        }
        if (focused) {
            val inset = 1.dp.toPx()
            drawRoundRect(
                color,
                topLeft = Offset(inset, inset),
                size = Size(size.width - 2 * inset, size.height - 2 * inset),
                cornerRadius = CornerRadius(radius - inset),
                style = Stroke(2 * inset)
            )
        }
        drawContent()
    }
}
