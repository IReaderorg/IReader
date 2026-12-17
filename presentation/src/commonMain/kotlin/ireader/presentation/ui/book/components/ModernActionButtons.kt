package ireader.presentation.ui.book.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Favorite
import ireader.core.icons.filled.FavoriteBorder
import ireader.core.icons.filled.Public
import ireader.core.icons.filled.SwapHoriz
import ireader.core.source.HttpSource
import ireader.core.source.Source
import ireader.i18n.resources.*
import ireader.presentation.ui.component.animations.animateColorAsState
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.component.components.PillIndication
import ireader.presentation.ui.component.components.ReaderGlassSurface
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

@Composable
fun ModernActionButtons(
    favorite: Boolean,
    source: Source?,
    onFavorite: () -> Unit,
    onWebView: () -> Unit,
    onMigrate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val colors = MaterialTheme.colorScheme
    val background = animateColorAsState(
        targetValue = if (favorite) colors.primaryContainer else colors.primary,
        animationSpec = tween(120)
    )
    val status = strings.localize(if (favorite) Res.string.in_library_1 else Res.string.book_not_in_library)
    val foreground = if (favorite) colors.onPrimaryContainer else colors.onPrimary
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                .background(background.value, CircleShape)
                .semantics { stateDescription = status }
                .clickable(
                    interactionSource = null,
                    indication = PillIndication(foreground),
                    role = Role.Button,
                    onClick = onFavorite
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                tint = foreground,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = strings.localize(if (favorite) Res.string.in_library_1 else Res.string.add_to_library),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = foreground
            )
        }
        if (source is HttpSource) {
            SecondaryActionButton(Icons.Default.Public, strings.localize(Res.string.webView), onWebView)
        }
        SecondaryActionButton(Icons.Default.SwapHoriz, strings.localize(Res.string.migrate), onMigrate)
    }
}

@Composable
private fun SecondaryActionButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    ReaderGlassSurface(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest) {
        AppIconButton(imageVector = icon, contentDescription = label, onClick = onClick)
    }
}
