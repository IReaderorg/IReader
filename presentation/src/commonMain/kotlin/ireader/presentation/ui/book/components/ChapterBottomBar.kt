package ireader.presentation.ui.book.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.*
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.core.navigationFadeIn
import ireader.presentation.core.navigationFadeOut
import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.components.AppIconMenu
import ireader.presentation.ui.component.components.IDropdownMenuItem
import ireader.presentation.ui.component.components.SelectionActions
import ireader.presentation.ui.component.reusable_composable.AppIconButton

@Composable
fun ChapterDetailBottomBar(
    visible: Boolean,
    allRead: Boolean,
    onDownload: () -> Unit,
    onBookmark: () -> Unit,
    onMarkAsRead: () -> Unit,
    onMarkPrevious: () -> Unit,
    onDeleteContent: () -> Unit,
    onDeleteChapters: () -> Unit,
    onTranslate: () -> Unit,
    onTranslateLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = navigationFadeIn(),
        exit = navigationFadeOut()
    ) {
        SelectionActions(Modifier.padding(vertical = 12.dp)) { slots ->
            AppIconButton(
                imageVector = Icons.Default.GetApp,
                contentDescription = localize(Res.string.download),
                onClick = onDownload
            )
            AppIconButton(
                imageVector = Icons.Default.Translate,
                contentDescription = localize(Res.string.translate_action),
                onClick = onTranslate,
                onLongClick = onTranslateLongPress
            )
            AppIconButton(
                imageVector = Icons.Default.BookmarkBorder,
                contentDescription = localize(Res.string.bookmark),
                onClick = onBookmark
            )
            AppIconButton(
                imageVector = if (allRead) Icons.Default.DoneOutline else Icons.Default.Done,
                contentDescription = localize(if (allRead) Res.string.mark_as_unread else Res.string.mark_as_read),
                onClick = onMarkAsRead
            )
            AppIconButton(
                imageVector = Icons.Default.PlaylistAddCheck,
                contentDescription = localize(Res.string.mark_previous_as_read),
                onClick = onMarkPrevious
            )
            if (slots >= 7) {
                AppIconButton(
                    imageVector = Icons.Default.Delete,
                    contentDescription = localize(Res.string.delete_content),
                    onClick = onDeleteContent
                )
                AppIconButton(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = localize(Res.string.delete_chapter),
                    onClick = onDeleteChapters
                )
            } else {
                AppIconMenu(Icons.Default.MoreVert, localize(Res.string.more_options)) { dismiss ->
                    IDropdownMenuItem(
                        localize(Res.string.delete_content), dismiss, onDeleteContent,
                        icon = Icons.Default.Delete
                    )
                    IDropdownMenuItem(
                        localize(Res.string.delete_chapter), dismiss, onDeleteChapters,
                        icon = Icons.Default.DeleteForever
                    )
                }
            }
        }
    }
}
