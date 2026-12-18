package ireader.presentation.ui.book

import ireader.presentation.ui.component.animations.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.text.style.TextOverflow
import ireader.presentation.ui.component.animations.Crossfade
import ireader.presentation.ui.component.components.ReaderButtonSurface
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.filled.Autorenew
import ireader.core.icons.filled.Book
import ireader.core.icons.filled.Close
import ireader.core.icons.filled.Download
import ireader.core.icons.filled.FlipToBack
import ireader.core.icons.filled.Info
import ireader.core.icons.filled.SelectAll
import ireader.core.icons.filled.Share
import ireader.core.icons.filled.SyncAlt
import ireader.core.icons.filled.Tune
import ireader.core.icons.outlined.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ireader.core.source.Source
import ireader.core.source.model.Command
import ireader.i18n.LocalizeHelper
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.ui.component.components.IDropdownMenu
import ireader.presentation.ui.component.components.IDropdownMenuItem
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

/** The pinned toolbar has one slot for standard and multi-select actions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailTopAppBar(
    modifier: Modifier = Modifier,
    source: Source?,
    onDownload: () -> Unit,
    onRefresh: () -> Unit,
    onPopBackStack: () -> Unit,
    onCommand: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior?,
    hasSelection: Boolean,
    selectionSize: Int,
    onClickCancelSelection: () -> Unit,
    onClickSelectAll: () -> Unit,
    onClickInvertSelection: () -> Unit,
    onSelectBetween: () -> Unit,
    paddingValues: PaddingValues,
    onInfo: () -> Unit,
    onArchive: () -> Unit = {},
    onUnarchive: () -> Unit = {},
    isArchived: Boolean = false,
    onShareBook: () -> Unit = {},
    onExportEpub: () -> Unit = {},
    title: String? = null
) {
    Crossfade(
        targetState = hasSelection,
        modifier = modifier.padding(paddingValues),
        animationSpec = tween(120),
        label = "Chapter selection"
    ) { selecting ->
        if (selecting) {
            EditModeChapterDetailTopAppBar(
                selectionSize = selectionSize,
                onClickCancelSelection = onClickCancelSelection,
                onClickSelectAll = onClickSelectAll,
                onClickInvertSelection = onClickInvertSelection,
                onSelectBetween = onSelectBetween,
                scrollBehavior = scrollBehavior
            )
        } else {
            ModernRegularChapterDetailTopAppBar(
                onPopBackStack = onPopBackStack,
                scrollBehavior = scrollBehavior,
                onCommand = onCommand,
                onRefresh = onRefresh,
                source = source,
                onDownload = onDownload,
                onInfo = onInfo,
                onArchive = onArchive,
                onUnarchive = onUnarchive,
                isArchived = isArchived,
                onExportEpub = onExportEpub,
                onShareBook = onShareBook,
                title = title
            )
        }
    }
}

/**
 * Modern implementation with enhanced visual feedback and animations.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernRegularChapterDetailTopAppBar(
    modifier: Modifier = Modifier,
    source: Source?,
    onDownload: () -> Unit,
    onRefresh: () -> Unit,
    onPopBackStack: () -> Unit,
    onCommand: () -> Unit,
    onInfo: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior?,
    onArchive: () -> Unit = {},
    onUnarchive: () -> Unit = {},
    isArchived: Boolean = false,
    onShareBook: () -> Unit = {},
    onExportEpub: () -> Unit = {},
    title: String? = null
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    val (dropDownState, setDropDownState) = remember { mutableStateOf(false) }
    
    val colors = MaterialTheme.colorScheme
    val background = if (title == null) Color.Transparent else colors.surface.copy(alpha = 0.96f)
    TopAppBar(
        modifier = modifier,
        title = {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        navigationIcon = {
            val backButton = @Composable {
                AppIconButton(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = localizeHelper.localize(Res.string.go_back),
                    onClick = onPopBackStack
                )
            }
            if (title == null) {
                ReaderButtonSurface(Modifier.padding(start = 8.dp)) { backButton() }
            } else {
                backButton()
            }
        },
        actions = {
            val actionButtons = @Composable {
                Row {
                    AppIconButton(
                        imageVector = Icons.Default.Autorenew,
                        contentDescription = localizeHelper.localize(Res.string.refresh),
                        onClick = onRefresh
                    )
                    Box {
                        AppIconButton(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = localize(Res.string.more_options),
                            onClick = { setDropDownState(true) }
                        )
                        EnhancedDropdownMenu(
                            expanded = dropDownState,
                            onDismiss = { setDropDownState(false) },
                            source = source,
                            onShareBook = { setDropDownState(false); onShareBook() },
                            onExportEpub = { setDropDownState(false); onExportEpub() },
                            onInfo = { setDropDownState(false); onInfo() },
                            onCommand = { setDropDownState(false); onCommand() },
                            onDownload = { setDropDownState(false); onDownload() },
                            onArchive = { setDropDownState(false); onArchive() },
                            onUnarchive = { setDropDownState(false); onUnarchive() },
                            isArchived = isArchived,
                            localizeHelper = localizeHelper
                        )
                    }
                }
            }
            if (title == null) {
                ReaderButtonSurface(Modifier.padding(end = 8.dp)) { actionButtons() }
            } else {
                actionButtons()
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = background,
            scrolledContainerColor = background
        ),
        scrollBehavior = scrollBehavior
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnhancedDropdownMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    source: Source?,
    onShareBook: () -> Unit,
    onExportEpub: () -> Unit,
    onInfo: () -> Unit,
    onCommand: () -> Unit,
    onDownload: () -> Unit,
    onArchive: () -> Unit,
    onUnarchive: () -> Unit,
    isArchived: Boolean,
    localizeHelper: LocalizeHelper
) {
    IDropdownMenu(
        modifier = Modifier,
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        IDropdownMenuItem(
            text = { Text(text = localizeHelper.localize(Res.string.share)) },
            onClick = onShareBook,
            leadingIcon = {
                Icon(Icons.Default.Share, contentDescription = null)
            }
        )
        IDropdownMenuItem(
            text = { Text(text = localizeHelper.localize(Res.string.export_as_epub)) },
            onClick = onExportEpub,
            leadingIcon = {
                Icon(Icons.Default.Book, contentDescription = null)
            }
        )
        IDropdownMenuItem(
            text = { Text(text = localizeHelper.localize(Res.string.info)) },
            onClick = onInfo,
            leadingIcon = {
                Icon(Icons.Default.Info, contentDescription = null)
            }
        )
        if (source is ireader.core.source.CatalogSource && source.getCommands().any { it !is Command.Fetchers }) {
            IDropdownMenuItem(
                text = { Text(text = localizeHelper.localize(Res.string.advance_commands)) },
                onClick = onCommand,
                leadingIcon = {
                    Icon(Icons.Default.Tune, contentDescription = null)
                }
            )
        }
        IDropdownMenuItem(
            text = { Text(text = localizeHelper.localize(Res.string.download)) },
            onClick = onDownload,
            leadingIcon = {
                Icon(Icons.Default.Download, contentDescription = null)
            }
        )
        if (isArchived) {
            IDropdownMenuItem(
                text = { Text(text = localizeHelper.localize(Res.string.unarchive)) },
                onClick = onUnarchive
            )
        } else {
            IDropdownMenuItem(
                text = { Text(text = localizeHelper.localize(Res.string.archive)) },
                onClick = onArchive
            )
        }
    }
}

/**
 * Legacy implementation - delegates to modern version.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegularChapterDetailTopAppBar(
    modifier: Modifier = Modifier,
    source: Source?,
    onDownload: () -> Unit,
    onRefresh: () -> Unit,
    onPopBackStack: () -> Unit,
    onCommand: () -> Unit,
    onInfo: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior?,
    onArchive: () -> Unit = {},
    onUnarchive: () -> Unit = {},
    isArchived: Boolean = false,
    onShareBook: () -> Unit = {},
    onExportEpub: () -> Unit = {}
) {
    ModernRegularChapterDetailTopAppBar(
        modifier = modifier,
        source = source,
        onDownload = onDownload,
        onRefresh = onRefresh,
        onPopBackStack = onPopBackStack,
        onCommand = onCommand,
        onInfo = onInfo,
        scrollBehavior = scrollBehavior,
        onArchive = onArchive,
        onUnarchive = onUnarchive,
        isArchived = isArchived,
        onExportEpub = onExportEpub,
        onShareBook = onShareBook
    )
}

/**
 * Edit mode toolbar with enhanced animations and visual feedback.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditModeChapterDetailTopAppBar(
    modifier: Modifier = Modifier,
    selectionSize: Int,
    onClickCancelSelection: () -> Unit,
    onClickSelectAll: () -> Unit,
    onClickInvertSelection: () -> Unit,
    onSelectBetween: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    val colors = MaterialTheme.colorScheme
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = selectionSize.toString(),
                maxLines = 1,
                style = MaterialTheme.typography.titleLarge,
                color = colors.onPrimaryContainer
            )
        },
        navigationIcon = {
            AppIconButton(
                imageVector = Icons.Default.Close,
                contentDescription = localize(Res.string.close),
                onClick = onClickCancelSelection,
                tint = colors.onPrimaryContainer
            )
        },
        actions = {
            AppIconButton(
                imageVector = Icons.Default.SelectAll,
                contentDescription = localize(Res.string.select_all),
                onClick = onClickSelectAll,
                tint = colors.onPrimaryContainer
            )
            AppIconButton(
                imageVector = Icons.Default.FlipToBack,
                contentDescription = localize(Res.string.select_inverted),
                onClick = onClickInvertSelection,
                tint = colors.onPrimaryContainer
            )
            AppIconButton(
                imageVector = Icons.Default.SyncAlt,
                contentDescription = localize(Res.string.select_between),
                onClick = onSelectBetween,
                tint = colors.onPrimaryContainer
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.primaryContainer,
            scrolledContainerColor = colors.primaryContainer
        ),
        scrollBehavior = scrollBehavior
    )
}
