package ireader.presentation.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.Icons
import ireader.core.icons.filled.Autorenew
import ireader.core.icons.filled.Bookmark
import ireader.core.icons.filled.Brush
import ireader.core.icons.filled.BookmarkBorder
import ireader.core.icons.filled.MoreHoriz
import ireader.core.icons.filled.ExpandLess
import ireader.core.icons.filled.Extension
import ireader.core.icons.filled.Public
import ireader.core.icons.filled.Report
import ireader.core.icons.filled.Search
import ireader.core.icons.filled.Translate
import ireader.domain.models.entities.Chapter
import ireader.i18n.resources.*
import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.animations.fadeIn
import ireader.presentation.ui.component.animations.fadeOut
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.reader.components.ReaderControlSurface
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.viewmodel.ReaderScreenViewModel
import ireader.presentation.ui.reader.viewmodel.ReaderState

@Composable
fun ReaderScreenTopBar(
    modifier: Modifier = Modifier,
    isReaderModeEnable: Boolean,
    vm: ReaderScreenViewModel,
    chapter: Chapter?,
    onRefresh: () -> Unit,
    onRefreshFromRemote: () -> Unit,
    onWebView: () -> Unit,
    onBookMark: () -> Unit,
    onPopBackStack: () -> Unit,
    onChapterArt: () -> Unit = {},
    onPluginMenu: () -> Unit = {},
    hasPluginMenuItems: Boolean = false,
    finding: Boolean,
    isLoaded: Boolean = false,
) {
    // Android 17+ (issue #295): ask for ACCESS_LOCAL_NETWORK (Nearby devices)
    // with a rationale before translating to a LAN endpoint. On other platforms,
    // public endpoints, or when already granted, this proceeds immediately.
    val requestLocalNetworkPermission = ireader.presentation.core.ui.rememberLocalNetworkPermissionRequest(
        url = vm.translationEndpointUrl
    )
    val translateWithPermission = ireader.presentation.core.ui.rememberLocalNetworkPermissionWithRationale(
        url = vm.translationEndpointUrl,
        requestPermission = requestLocalNetworkPermission,
        onProceed = { vm.translateCurrentChapter(forceRetranslate = false) }
    )

    AnimatedVisibility(
        modifier = modifier,
        visible = (!isReaderModeEnable || !isLoaded) && !finding,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(90))
    ) {
        ReaderToolbar(
            title = vm.book?.title.orEmpty().ifBlank { chapter?.name.orEmpty() },
            expanded = vm.expandTopMenu,
            bookmarked = chapter?.bookmark == true,
            translating = vm.showTranslatedContent.value || vm.translationViewModel.isTranslating,
            onExpand = { vm.expandTopMenu = !vm.expandTopMenu },
            onBack = onPopBackStack,
            onRefresh = onRefresh,
            onRefreshFromRemote = onRefreshFromRemote,
            onBookmark = onBookMark,
            onFind = { vm.toggleFindInChapter() },
            onTranslate = {
                if ((vm.state.value as? ReaderState.Success)?.hasTranslation == true) {
                    vm.showTranslatedContent.value = !vm.showTranslatedContent.value
                } else {
                    translateWithPermission()
                }
            },
            onReport = { vm.toggleReportDialog() },
            onArt = onChapterArt,
            onPlugins = onPluginMenu.takeIf { hasPluginMenuItems },
            onWebView = onWebView.takeIf { !isLoaded || !vm.webViewIntegration.value },
            loaded = isLoaded,
            pageColor = vm.readerBackground,
            hasChapter = chapter != null
        )
    }
}

@Composable
fun ReaderToolbar(
    title: String,
    expanded: Boolean,
    bookmarked: Boolean,
    translating: Boolean,
    onExpand: () -> Unit,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onRefreshFromRemote: () -> Unit,
    onBookmark: () -> Unit,
    onFind: () -> Unit,
    onTranslate: () -> Unit,
    onReport: () -> Unit,
    onArt: () -> Unit,
    onPlugins: (() -> Unit)?,
    onWebView: (() -> Unit)?,
    modifier: Modifier = Modifier,
    pageColor: Color = MaterialTheme.colorScheme.surface,
    loaded: Boolean = true,
    hasChapter: Boolean = true
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    ReaderControlSurface(top = true, modifier = modifier, pageColor = pageColor) {
        Column(Modifier.padding(4.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AppIconButton(
                    modifier = Modifier.testTag("back_button"),
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.localize(Res.string.return_to_previous_screen),
                    onClick = onBack
                )
                Text(
                    text = title,
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (hasChapter) {
                    ChapterToolbarActions(
                        loaded, bookmarked, expanded, onBookmark, onRefresh, onRefreshFromRemote, onExpand, onWebView
                    )
                }
            }
            AnimatedVisibility(
                visible = hasChapter && loaded && expanded,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(90))
            ) {
                ReaderTools(translating, onFind, onTranslate, onArt, onPlugins, onWebView, onReport)
            }
        }
    }
}

@Composable
private fun ReaderTools(
    translating: Boolean,
    onFind: () -> Unit,
    onTranslate: () -> Unit,
    onArt: () -> Unit,
    onPlugins: (() -> Unit)?,
    onWebView: (() -> Unit)?,
    onReport: () -> Unit
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val colors = MaterialTheme.colorScheme
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        AppIconButton(
            imageVector = Icons.Default.Search,
            contentDescription = strings.localize(Res.string.find_in_chapter),
            onClick = onFind
        )
        AppIconButton(
            imageVector = Icons.Default.Translate,
            contentDescription = strings.localize(Res.string.translate_action),
            tint = if (translating) colors.primary else colors.onSurface,
            onClick = onTranslate
        )
        AppIconButton(
            imageVector = Icons.Default.Brush,
            contentDescription = strings.localize(Res.string.generate_chapter_art),
            onClick = onArt
        )
        if (onPlugins != null) {
            AppIconButton(
                imageVector = Icons.Default.Extension,
                contentDescription = strings.localize(Res.string.plugins),
                onClick = onPlugins
            )
        }
        if (onWebView != null) {
            AppIconButton(
                imageVector = Icons.Default.Public,
                contentDescription = strings.localize(Res.string.webView),
                onClick = onWebView
            )
        }
        AppIconButton(
            imageVector = Icons.Default.Report,
            contentDescription = strings.localize(Res.string.report_broken_chapter),
            onClick = onReport
        )
    }
}

@Composable
private fun ChapterToolbarActions(
    loaded: Boolean,
    bookmarked: Boolean,
    expanded: Boolean,
    onBookmark: () -> Unit,
    onRefresh: () -> Unit,
    onRefreshFromRemote: () -> Unit,
    onExpand: () -> Unit,
    onWebView: (() -> Unit)?
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val colors = MaterialTheme.colorScheme
    if (loaded) {
        AppIconButton(
            imageVector = if (bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = strings.localize(Res.string.bookmark),
            tint = if (bookmarked) colors.primary else colors.onSurface,
            onClick = onBookmark
        )
    }
    AppIconButton(
        imageVector = Icons.Default.Autorenew,
        contentDescription = strings.localize(Res.string.refresh),
        onClick = onRefresh,
        onLongClick = onRefreshFromRemote
    )
    if (loaded) {
        AppIconButton(
            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.MoreHoriz,
            contentDescription = strings.localize(
                if (expanded) Res.string.close else Res.string.expand_menu
            ),
            onClick = onExpand
        )
    } else if (onWebView != null) {
        AppIconButton(
            imageVector = Icons.Default.Public,
            contentDescription = strings.localize(Res.string.webView),
            onClick = onWebView
        )
    }
}
