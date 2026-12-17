package ireader.presentation.ui.home.library.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.outlined.Delete
import ireader.core.icons.outlined.Done
import ireader.core.icons.outlined.DoneOutline
import ireader.core.icons.outlined.Download
import ireader.core.icons.outlined.DownloadForOffline
import ireader.core.icons.outlined.Label
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.core.navigationFadeIn
import ireader.presentation.core.navigationFadeOut
import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.components.SelectionActions
import ireader.presentation.ui.component.reusable_composable.AppIconButton


@Composable
internal fun LibrarySelectionBar(
    visible: Boolean,
    onClickChangeCategory: () -> Unit,
    onClickDownload: () -> Unit,
    onClickDownloadUnread: () -> Unit,
    onClickMarkAsRead: () -> Unit,
    onClickMarkAsUnread: () -> Unit,
    onClickDeleteDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = navigationFadeIn(),
        exit = navigationFadeOut()
    ) {
        SelectionActions(Modifier.padding(vertical = 6.dp)) {
            AppIconButton(
                imageVector = Icons.Outlined.Label,
                contentDescription = localize(Res.string.change_category),
                onClick = onClickChangeCategory
            )
            AppIconButton(
                imageVector = Icons.Outlined.Download,
                contentDescription = localize(Res.string.download),
                onClick = onClickDownload
            )
            AppIconButton(
                imageVector = Icons.Outlined.DownloadForOffline,
                contentDescription = localize(Res.string.download_unread),
                onClick = onClickDownloadUnread
            )
            AppIconButton(
                imageVector = Icons.Outlined.Done,
                contentDescription = localize(Res.string.mark_as_read),
                onClick = onClickMarkAsRead
            )
            AppIconButton(
                imageVector = Icons.Outlined.DoneOutline,
                contentDescription = localize(Res.string.mark_as_unread),
                onClick = onClickMarkAsUnread
            )
            AppIconButton(
                imageVector = Icons.Outlined.Delete,
                contentDescription = localize(Res.string.delete),
                onClick = onClickDeleteDownload
            )
        }
    }
}
