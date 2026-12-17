package ireader.presentation.ui.home.library

import ireader.presentation.ui.component.animations.AnimatedContent
import ireader.presentation.core.navigationFadeIn
import ireader.presentation.core.navigationFadeOut
import ireader.presentation.ui.component.components.IDropdownMenu
import ireader.presentation.ui.component.components.IDropdownMenuItem
import org.jetbrains.compose.resources.StringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape

import ireader.core.icons.Icons
import ireader.core.icons.filled.*
import ireader.core.icons.outlined.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.ui.component.components.Toolbar
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.home.HomeSearchField
import ireader.presentation.ui.home.HomeTitle
import ireader.presentation.ui.component.reusable_composable.TopAppBarBackButton
import ireader.presentation.ui.core.ui.DEFAULT_ELEVATION
import ireader.presentation.ui.home.library.viewmodel.LibraryScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreenTopBar(
    state: LibraryScreenState,
    onSearch: () -> Unit,
    onQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onClickSelectAll: () -> Unit,
    onClickInvertSelection: () -> Unit,
    onClearSelection: () -> Unit,
    onToggleFilters: () -> Unit,
    isModalVisible: Boolean,
    refreshUpdate: () -> Unit,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    onUpdateLibrary: () -> Unit = {},
    onUpdateAllBooks: () -> Unit = {},
    onUpdateCategory: () -> Unit = {},
    onImportEpub: () -> Unit = {},
    onImportPdf: () -> Unit = {},
    onBrowseOpds: () -> Unit = {},
    onOpenRandom: () -> Unit = {},
    onSyncRemote: () -> Unit = {}
) {
    AnimatedContent(
        targetState = state.selectedCount,
        contentKey = { it > 0 },
        modifier = modifier,
        transitionSpec = { (navigationFadeIn() togetherWith navigationFadeOut()) using null }
    ) { count ->
        if (count > 0) {
            EditModeTopAppBar(count, onClearSelection, onClickSelectAll, onClickInvertSelection, scrollBehavior)
        } else {
            RegularTopBar(
                state = state,
                onSearch = onSearch,
                onQueryChange = onQueryChange,
                onClearSearch = onClearSearch,
                onToggleFilters = onToggleFilters,
                isModalVisible = isModalVisible,
                scrollBehavior = scrollBehavior
            ) {
                LibraryMenu(
                    refreshUpdate = refreshUpdate,
                    onUpdateLibrary = onUpdateLibrary,
                    onUpdateAllBooks = onUpdateAllBooks,
                    onUpdateCategory = onUpdateCategory,
                    onImportEpub = onImportEpub,
                    onImportPdf = onImportPdf,
                    onBrowseOpds = onBrowseOpds,
                    onOpenRandom = onOpenRandom,
                    onSyncRemote = onSyncRemote
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegularTopBar(
    state: LibraryScreenState,
    onSearch: () -> Unit,
    onQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onToggleFilters: () -> Unit,
    isModalVisible: Boolean,
    scrollBehavior: TopAppBarScrollBehavior?,
    menu: @Composable () -> Unit
) {
    val searching = state.inSearchMode
    var query by remember(searching) { mutableStateOf(state.searchQuery.orEmpty()) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    Toolbar(
        title = {
            AnimatedContent(
                targetState = searching,
                transitionSpec = { (navigationFadeIn() togetherWith navigationFadeOut()) using null }
            ) { showSearch ->
                if (showSearch) {
                    HomeSearchField(
                        query = query,
                        onValueChange = {
                            query = it
                            onQueryChange(it)
                        },
                        onConfirm = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    )
                } else {
                    HomeTitle(localize(Res.string.library_screen_label))
                }
            }
        },
        actions = {
            if (searching) {
                AppIconButton(
                    imageVector = Icons.Default.Close,
                    contentDescription = localize(if (query.isEmpty()) Res.string.close else Res.string.clear_search),
                    onClick = {
                        if (query.isEmpty()) {
                            onClearSearch()
                        } else {
                            query = ""
                            onQueryChange("")
                        }
                    }
                )
            } else {
                TopBarActionButton(
                    icon = Icons.Default.Tune,
                    contentDescription = localize(Res.string.filter),
                    onClick = onToggleFilters,
                    isActive = isModalVisible || state.activeFilters.isNotEmpty()
                )
                TopBarActionButton(Icons.Outlined.Search, localize(Res.string.search), onSearch)
                menu()
            }
        },
        navigationIcon = { if (searching) TopAppBarBackButton { onClearSearch() } },
        scrollBehavior = scrollBehavior ?: TopAppBarDefaults.pinnedScrollBehavior(),
        backgroundColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun LibraryMenu(
    refreshUpdate: () -> Unit,
    onUpdateLibrary: () -> Unit,
    onUpdateAllBooks: () -> Unit,
    onUpdateCategory: () -> Unit,
    onImportEpub: () -> Unit,
    onImportPdf: () -> Unit,
    onBrowseOpds: () -> Unit,
    onOpenRandom: () -> Unit,
    onSyncRemote: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TopBarActionButton(Icons.Outlined.MoreVert, localize(Res.string.more_options), { expanded = true })
        IDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            @Composable
            fun Action(label: StringResource, icon: ImageVector, onSelect: () -> Unit) {
                IDropdownMenuItem(
                    text = { Text(localize(label)) },
                    onClick = {
                        expanded = false
                        onSelect()
                    },
                    leadingIcon = { Icon(icon, contentDescription = null) }
                )
            }

            Action(Res.string.update_library, Icons.Outlined.Update, onUpdateLibrary)
            Action(Res.string.update_all_books, Icons.Outlined.CloudDownload, onUpdateAllBooks)
            Action(Res.string.update_category, Icons.Outlined.Category, onUpdateCategory)
            Action(Res.string.opds_catalog, Icons.Outlined.Language, onBrowseOpds)
            Action(Res.string.import_epub, Icons.Outlined.FileUpload, onImportEpub)
            Action(Res.string.import_pdf, Icons.Outlined.PictureAsPdf, onImportPdf)
            Action(Res.string.open_random, Icons.Outlined.Shuffle, onOpenRandom)
            Action(Res.string.sync_remote, Icons.Outlined.CloudSync, onSyncRemote)
            Action(Res.string.refresh, Icons.Outlined.Refresh, refreshUpdate)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditModeTopAppBar(
    selectionSize: Int,
    onClickCancelSelection: () -> Unit,
    onClickSelectAll: () -> Unit,
    onClickInvertSelection: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    Toolbar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = localize(Res.string.selected),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Box(
                        modifier = Modifier.defaultMinSize(minWidth = 24.dp, minHeight = 24.dp)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "$selectionSize", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onClickCancelSelection) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = localize(Res.string.close),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        elevation = DEFAULT_ELEVATION,
        actions = {
            IconButton(onClick = onClickSelectAll) {
                Icon(
                    Icons.Default.SelectAll,
                    contentDescription = localize(Res.string.select_all),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onClickInvertSelection) {
                Icon(
                    Icons.Default.FlipToBack,
                    contentDescription = localize(Res.string.invert_selection),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        scrollBehavior = scrollBehavior,
        backgroundColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun TopBarActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    isActive: Boolean = false
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
