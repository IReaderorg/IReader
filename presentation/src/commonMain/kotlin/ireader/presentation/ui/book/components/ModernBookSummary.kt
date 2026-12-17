package ireader.presentation.ui.book.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import ireader.core.icons.Icons
import ireader.core.icons.filled.ExpandLess
import ireader.core.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ireader.domain.models.entities.Book
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.component.components.PillIndication
import ireader.presentation.ui.core.modifier.clickableNoIndication
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

private val whitespaceLineRegex = Regex("[\\r\\n]{2,}", setOf(RegexOption.MULTILINE))

@Composable
fun ModernBookSummary(
    book: Book,
    isSummaryExpanded: Boolean,
    onSummaryExpand: () -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val colors = MaterialTheme.colorScheme
    val desc = book.description.takeIf { it.isNotBlank() } ?: localize(Res.string.description_placeholder)
    val description = remember(desc) { desc.replace(whitespaceLineRegex, "\n").trimEnd() }
    val genres = remember(book.genres) { book.genres.filter(String::isNotBlank) }
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)
            .animateContentSize(animationSpec = tween(120))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(
                role = Role.Button,
                interactionSource = null,
                indication = PillIndication(colors.primary),
                onClick = onSummaryExpand
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.localize(Res.string.synopsis),
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = if (isSummaryExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = strings.localize(
                    if (isSummaryExpanded) Res.string.collapse_synopsis else Res.string.expand_synopsis
                ),
                tint = colors.primary
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            maxLines = if (isSummaryExpanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 22.sp,
            modifier = Modifier.fillMaxWidth().clickableNoIndication(
                onClick = onSummaryExpand,
                onLongClick = { onCopy(desc) }
            )
        )
        if (genres.isNotEmpty()) {
            Text(
                text = strings.localize(Res.string.genres),
                color = colors.onSurface,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            val visible = if (isSummaryExpanded) genres.size else minOf(3, genres.size)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(visible) { index -> ModernGenreChip(genres[index], Modifier.align(Alignment.CenterVertically)) }
                if (visible < genres.size) {
                    Box(
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).clickable(
                            role = Role.Button,
                            interactionSource = null,
                            indication = PillIndication(colors.primary),
                            onClick = onSummaryExpand
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        ModernGenreChip("+${genres.size - visible}")
                    }
                }
            }
        }
    }
}

@Composable
private fun ModernGenreChip(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.background(
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f), RoundedCornerShape(12.dp)
        )
            .padding(horizontal = 12.dp, vertical = 7.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSecondaryContainer
    )
}
