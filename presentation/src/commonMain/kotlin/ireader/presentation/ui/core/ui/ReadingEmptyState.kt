package ireader.presentation.ui.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** The optional badge identifies the section. Only offer actions with a working destination. */
@Composable
fun EmptyScreen(
    text: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    actions: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OpenBookIllustration(icon)
        Spacer(Modifier.height(20.dp))
        Text(
            text = text,
            modifier = Modifier.widthIn(max = 360.dp).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        if (!description.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = description,
                modifier = Modifier.widthIn(max = 288.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        if (actions != null) {
            Spacer(Modifier.height(24.dp))
            actions()
        }
    }
}

@Composable
fun EmptyScreenButton(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(onClick = onClick, modifier = modifier.heightIn(min = 48.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Text(text = label, modifier = Modifier.padding(start = 8.dp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun OpenBookIllustration(badge: ImageVector?) {
    val colors = MaterialTheme.colorScheme
    val ink = colors.primary
    val paper = lerp(ink, Color.White, 0.96f)
    Box(
        modifier = Modifier.size(width = 200.dp, height = 144.dp)
            .drawWithCache {
                // A 200 x 144 viewport. Cache the page curves once per size or palette change.
                fun path(data: String) = PathParser().parsePathString(data).toPath()
                val glow = path(
                    "M26 89 C13 47 51 10 95 11 C149 11 191 46 174 99 Q166 120 139 123 L60 123 " +
                        "Q33 119 26 89Z"
                )
                val shadow = path("M13 123 Q100 112 187 123 Q100 135 13 123Z")
                val cover = path(
                    "M17 57 Q16 51 23 51 Q65 48 100 65 Q135 48 177 51 Q184 51 183 57 L177 110 " +
                        "Q177 116 171 116 Q132 111 107 122 Q100 127 93 122 Q68 111 29 116 " +
                        "Q23 116 23 110Z"
                )
                val edges = path(
                    "M24 51 Q67 45 100 64 Q133 45 176 51 L171 110 Q127 105 100 119 Q73 105 29 110Z"
                )
                val left = path("M30 40 Q71 36 100 58 L100 116 Q76 99 34 104Z")
                val right = path("M100 58 Q129 36 170 40 L166 104 Q124 99 100 116Z")
                val fold = path("M88 50 L100 58 L112 50 L107 111 L100 116 L93 111Z")
                val script = path(
                    "M45 58 Q69 57 83 67 L83 70 Q67 61 45 61Z M46 69 Q66 68 84 78 L84 81 " +
                        "Q66 72 46 72Z M47 80 Q60 79 71 84 L71 87 Q59 83 47 83Z M117 78 Q132 69 153 69 " +
                        "L153 72 Q132 72 117 81Z M117 89 Q131 81 146 81 L146 84 Q131 84 117 92Z"
                )
                val bookmark = path("M129 43 Q137 41 144 40 L143 66 L136 61 L128 68Z")
                val stars = path(
                    "M64 7 Q65 18 75 19 Q65 20 64 31 Q63 20 53 19 Q63 18 64 7Z M179 23 " +
                        "Q180 30 187 31 Q180 32 179 39 Q178 32 171 31 Q178 30 179 23Z M12 92 " +
                        "Q13 100 20 101 Q13 102 12 110 Q11 102 4 101 Q11 100 12 92Z"
                )
                onDrawBehind {
                    val factor = minOf(size.width / 200f, size.height / 144f)
                    withTransform({
                        translate((size.width - 200f * factor) / 2, (size.height - 144f * factor) / 2)
                        scale(factor, factor, androidx.compose.ui.geometry.Offset.Zero)
                    }) {
                        drawPath(glow, ink, 0.08f)
                        drawPath(shadow, ink, 0.13f)
                        drawPath(cover, ink)
                        drawPath(edges, lerp(ink, paper, 0.62f))
                        drawPath(left, lerp(ink, paper, 0.9f))
                        drawPath(right, paper)
                        drawPath(fold, ink, 0.08f)
                        drawPath(script, ink, 0.36f)
                        drawPath(bookmark, Color(0xFFE58F43))
                        drawPath(stars, ink, 0.78f)
                    }
                }
            }
    ) {
        if (badge != null) {
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp).size(48.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.primary,
                contentColor = colors.onPrimary
            ) {
                Icon(badge, contentDescription = null, modifier = Modifier.padding(10.dp))
            }
        }
    }
}
