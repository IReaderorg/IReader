package ireader.presentation.ui.book.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ireader.i18n.resources.*
import ireader.presentation.ui.component.components.PillIndication
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

@Composable
fun BookStatsCard(
    chapterCount: Int,
    readCount: Int,
    onTracking: (() -> Unit)? = null,
    isTracked: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val colors = MaterialTheme.colorScheme
    val progress = if (chapterCount > 0) (readCount.toFloat() / chapterCount).coerceIn(0f, 1f) else 0f
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Stat(strings.localize(Res.string.chapters), chapterCount.toString(), Modifier.weight(1f))
            Stat(strings.localize(Res.string.read), readCount.toString(), Modifier.weight(1f))
            val tracking = if (onTracking == null) Modifier else Modifier.clickable(
                role = Role.Button,
                interactionSource = null,
                indication = PillIndication(colors.primary),
                onClick = onTracking
            )
            Stat(
                label = strings.localize(Res.string.tracking),
                value = strings.localize(if (isTracked) Res.string.book_tracked else Res.string.book_not_tracked),
                modifier = Modifier.weight(1.55f).then(tracking),
                interactive = onTracking != null
            )
        }
        Box(
            Modifier.fillMaxWidth().padding(top = 8.dp)
                .height(5.dp).background(colors.primary.copy(alpha = 0.12f), CircleShape)
                .semantics { progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f) }
        ) {
            Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(colors.primary, CircleShape))
        }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier = Modifier, interactive: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.heightIn(min = 48.dp).semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = value,
            color = if (interactive) colors.primary else colors.onSurface,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center
        )
        Text(
            text = label, color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center
        )
    }
}
