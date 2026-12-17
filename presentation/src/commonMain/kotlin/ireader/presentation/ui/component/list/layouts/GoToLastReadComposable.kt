package ireader.presentation.ui.component.list.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import ireader.core.icons.Icons
import ireader.core.icons.filled.ImportContacts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ireader.i18n.UiText
import ireader.i18n.asString
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.ui.component.reusable_composable.SuperSmallTextComposable
import ireader.presentation.ui.core.theme.LocalLocalizeHelper


@Composable
fun GoToLastReadComposable(modifier: Modifier = Modifier, size: Dp = 48.dp, onClick: () -> Unit) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
        AppIconButton(onClick = onClick, modifier = Modifier.size(size.coerceAtLeast(48.dp))) {
            Icon(
                imageVector = Icons.Default.ImportContacts,
                contentDescription = localize(Res.string.open_last_chapter),
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f), CircleShape)
                    .padding(6.dp)
                    .size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun TextBadge(modifier: Modifier = Modifier, text: UiText) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Box(
        modifier = modifier
            .padding(6.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        SuperSmallTextComposable(
            text = text.asString(localizeHelper),
            color = MaterialTheme.colorScheme.onPrimary,
            maxLine = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
