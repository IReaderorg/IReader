package ireader.presentation.ui.home.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import ireader.presentation.ui.component.animations.AnimatedContent
import ireader.presentation.ui.component.components.IDropdownMenu
import ireader.presentation.ui.component.components.IDropdownMenuItem
import ireader.presentation.ui.component.components.Toolbar
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.reusable_composable.AppTextField
import ireader.presentation.ui.component.reusable_composable.BigSizeTextComposable
import ireader.presentation.ui.component.reusable_composable.TopAppBarBackButton
import ireader.core.icons.Icons
import ireader.core.icons.filled.*
import ireader.core.icons.outlined.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ireader.domain.models.library.LibraryFilter
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.ui.core.ui.DEFAULT_ELEVATION
import ireader.presentation.ui.home.library.viewmodel.LibraryViewModel
import kotlinx.collections.immutable.ImmutableSet

@Suppress("ViewModelForwarding")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreenTopBar(
    state: LibraryViewModel,
    refreshUpdate: () -> Unit,
    onClearSelection: () -> Unit,
    onClickInvertSelection: () -> Unit,
    onClickSelectAll: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior?,
    hideModalSheet: () -> Unit,
    showModalSheet: () -> Unit,
    isModalVisible: Boolean,
    modifier: Modifier = Modifier,
    onUpdateLibrary: () -> Unit = {},
    onUpdateAllBooks: () -> Unit = {},
    onUpdateCategory: () -> Unit = {},
    onLibraryUpdateErrors: () -> Unit = {},
    onImportEpub: () -> Unit = {},
    onImportPdf: () -> Unit = {},
    onBrowseOpds: () -> Unit = {},
    onOpenRandom: () -> Unit = {},
    onSyncRemote: () -> Unit = {},
    onSearchLibrary: () -> Unit = {},
) {
    // Collect state reactively
    val screenState by state.state.collectAsState()
    val inSearchMode = screenState.inSearchMode
    val selectionSize = screenState.selectedCount
    val activeFilters = screenState.activeFilters

    // Use local state for immediate text field updates
    var localSearchQuery by remember { mutableStateOf(screenState.searchQuery.orEmpty()) }

    // Sync local state when search mode changes (e.g., when cleared)
    androidx.compose.runtime.LaunchedEffect(inSearchMode) {
        if (!inSearchMode) {
            localSearchQuery = ""
        }
    }

    val (showMoreMenu, setShowMoreMenu) = remember { mutableStateOf(false) }

    AnimatedContent(
        targetState = selectionSize,
        contentKey = { it > 0 },
        modifier = modifier,
    ) { count ->
        if (count > 0) {
            EditModeTopAppBar(
                selectionSize = count,
                onClickCancelSelection = onClearSelection,
                onClickSelectAll = onClickSelectAll,
                onClickInvertSelection = onClickInvertSelection,
                scrollBehavior = scrollBehavior
            )
        } else {
            RegularTopBar(
                state = state,
                inSearchMode = inSearchMode,
                searchQuery = localSearchQuery,
                onQueryChange = { query ->
                    localSearchQuery = query
                    state.searchInLibrary(query)
                },
                onSearchLibrary = onSearchLibrary,
                refreshUpdate = refreshUpdate,
                hideModalSheet = hideModalSheet,
                showModalSheet = showModalSheet,
                isModalVisible = isModalVisible,
                activeFilters = activeFilters,
                scrollBehavior = scrollBehavior,
                onUpdateLibrary = onUpdateLibrary,
                onUpdateAllBooks = onUpdateAllBooks,
                onUpdateCategory = onUpdateCategory,
                onLibraryUpdateErrors = onLibraryUpdateErrors,
                onImportEpub = onImportEpub,
                onImportPdf = onImportPdf,
                onBrowseOpds = onBrowseOpds,
                onOpenRandom = onOpenRandom,
                onSyncRemote = onSyncRemote,
                isShowMoreMenu = showMoreMenu,
                setShowMoreMenu = setShowMoreMenu,
            )
        }
    }
}

@Suppress("LongMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegularTopBar(
    state: LibraryViewModel,
    inSearchMode: Boolean,
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchLibrary: () -> Unit,
    refreshUpdate: () -> Unit,
    hideModalSheet: () -> Unit,
    showModalSheet: () -> Unit,
    isModalVisible: Boolean,
    activeFilters: ImmutableSet<LibraryFilter.Type>,
    scrollBehavior: TopAppBarScrollBehavior?,
    isShowMoreMenu: Boolean,
    onUpdateLibrary: () -> Unit,
    onUpdateAllBooks: () -> Unit,
    onUpdateCategory: () -> Unit,
    onLibraryUpdateErrors: () -> Unit,
    onImportEpub: () -> Unit,
    onImportPdf: () -> Unit,
    onBrowseOpds: () -> Unit,
    onOpenRandom: () -> Unit,
    onSyncRemote: () -> Unit,
    setShowMoreMenu: (Boolean) -> Unit,
) {
    val fieldFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    Toolbar(
        title = {
            AnimatedContent(
                targetState = inSearchMode,
                contentKey = { it },
            ) { isSearchMode ->
                if (!isSearchMode) {
                    BigSizeTextComposable(
                        text = localize(Res.string.library),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                } else {
                    AppTextField(
                        query = searchQuery,
                        onValueChange = onQueryChange,
                        onConfirm = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        },
                        modifier = Modifier.focusRequester(fieldFocusRequester)
                    )
                }
            }
        },
        actions = {
            if (!inSearchMode) {
                // Sort/Filter button
                TopBarActionButton(
                    icon = Icons.Outlined.Sort,
                    contentDescription = localize(Res.string.filter),
                    onClick = {
                        if (isModalVisible) {
                            hideModalSheet()
                        } else {
                            showModalSheet()
                        }
                    },
                    isActive = isModalVisible || activeFilters.isNotEmpty()
                )

                // Search button
                TopBarActionButton(
                    icon = Icons.Outlined.Search,
                    contentDescription = localize(Res.string.search),
                    onClick = {
                        state.setSearchMode(true)
                        onSearchLibrary()
                    }
                )

                // More options menu
                androidx.compose.foundation.layout.Box {
                    AppIconButton(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = localize(Res.string.more_options),
                        onClick = { setShowMoreMenu(true) },
                    )

                    IDropdownMenu(
                        expanded = isShowMoreMenu,
                        onDismissRequest = { setShowMoreMenu(false) }
                    ) {
                        IDropdownMenuItem(
                            text = { Text(localize(Res.string.update_library)) },
                            onClick = {
                                onUpdateLibrary()
                                setShowMoreMenu(false)
                            },
                            leadingIcon = { Icon(Icons.Outlined.Update, contentDescription = null) }
                        )
                        IDropdownMenuItem(
                            text = { Text(localize(Res.string.update_all_books)) },
                            onClick = {
                                onUpdateAllBooks()
                                setShowMoreMenu(false)
                            },
                            leadingIcon = { Icon(Icons.Outlined.CloudDownload, contentDescription = null) }
                        )
                        IDropdownMenuItem(
                            text = { Text(localize(Res.string.update_category)) },
                            onClick = {
                                onUpdateCategory()
                                setShowMoreMenu(false)
                            },
                            leadingIcon = { Icon(Icons.Outlined.Category, contentDescription = null) }
                        )
                        IDropdownMenuItem(
                            text = { Text(localize(Res.string.library_update_errors)) },
                            onClick = {
                                onLibraryUpdateErrors()
                                setShowMoreMenu(false)
                            },
                            leadingIcon = { Icon(Icons.Outlined.NewReleases, contentDescription = null) }
                        )
                        IDropdownMenuItem(
                            text = { Text(localize(Res.string.opds_catalog)) },
                            onClick = {
                                setShowMoreMenu(false)
                                onBrowseOpds()
                            },
                            leadingIcon = { Icon(Icons.Outlined.Language, contentDescription = null) }
                        )
                        IDropdownMenuItem(
                            text = { Text(localize(Res.string.import_epub)) },
                            onClick = {
                                onImportEpub()
                                setShowMoreMenu(false)
                            },
                            leadingIcon = { Icon(Icons.Outlined.FileUpload, contentDescription = null) }
                        )
                        IDropdownMenuItem(
                            text = { Text(localize(Res.string.import_pdf)) },
                            onClick = {
                                onImportPdf()
                                setShowMoreMenu(false)
                            },
                            leadingIcon = { Icon(Icons.Outlined.PictureAsPdf, contentDescription = null) }
                        )
                        IDropdownMenuItem(
                            text = { Text(localize(Res.string.open_random)) },
                            onClick = {
                                onOpenRandom()
                                setShowMoreMenu(false)
                            },
                            leadingIcon = { Icon(Icons.Outlined.Shuffle, contentDescription = null) }
                        )
                        IDropdownMenuItem(
                            text = { Text(localize(Res.string.sync_remote)) },
                            onClick = {
                                onSyncRemote()
                                setShowMoreMenu(false)
                            },
                            leadingIcon = { Icon(Icons.Outlined.CloudSync, contentDescription = null) }
                        )
                        IDropdownMenuItem(
                            text = { Text(localize(Res.string.refresh)) },
                            onClick = {
                                refreshUpdate()
                                setShowMoreMenu(false)
                            },
                            leadingIcon = { Icon(Icons.Outlined.Refresh, contentDescription = null) }
                        )
                    }
                }
            }
        },
        navigationIcon = {
            if (inSearchMode) {
                TopAppBarBackButton {
                    state.clearSearch()
                }
            }
        },
        scrollBehavior = scrollBehavior ?: TopAppBarDefaults.pinnedScrollBehavior(),
        backgroundColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun TopBarActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    isActive: Boolean = false
) {
    androidx.compose.material3.IconButton(onClick = onClick) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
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
                    androidx.compose.foundation.layout.Box(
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
            AppIconButton(
                imageVector = Icons.Default.Close,
                contentDescription = localize(Res.string.close),
                onClick = onClickCancelSelection,
                tint = MaterialTheme.colorScheme.onSurface
            )
        },
        elevation = DEFAULT_ELEVATION,
        actions = {
            AppIconButton(
                imageVector = Icons.Default.SelectAll,
                contentDescription = localize(Res.string.select_all),
                onClick = onClickSelectAll,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AppIconButton(
                imageVector = Icons.Default.FlipToBack,
                contentDescription = localize(Res.string.invert_selection),
                onClick = onClickInvertSelection,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        scrollBehavior = scrollBehavior,
        backgroundColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
