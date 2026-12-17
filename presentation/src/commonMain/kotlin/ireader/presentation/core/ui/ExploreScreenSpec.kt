package ireader.presentation.core.ui

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import ireader.core.source.HttpSource
import ireader.core.source.LocalSource
import ireader.core.source.model.Filter
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.Book
import ireader.domain.utils.extensions.launchIO
import ireader.i18n.UiText
import ireader.i18n.resources.*
import ireader.i18n.resources.source_not_available
import ireader.presentation.core.IModalSheets
import ireader.presentation.core.LocalNavigator
import ireader.presentation.core.NavigationRoutes
import ireader.presentation.core.ensureAbsoluteUrlForWebView
import ireader.presentation.core.navigateTo
import ireader.presentation.core.safePopBackStack
import ireader.presentation.ui.component.IScaffold
import ireader.presentation.ui.component.SimpleCategoryDialog
import ireader.presentation.ui.component.components.EmptyScreenComposable
import ireader.presentation.ui.component.hideKeyboard
import ireader.presentation.ui.component.isLandscape
import ireader.presentation.ui.component.list.bookGridColumns
import ireader.presentation.ui.core.ui.SnackBarListener
import ireader.presentation.ui.home.explore.BrowseFilterButton
import ireader.presentation.ui.home.explore.BrowseTopAppBar
import ireader.presentation.ui.home.explore.ExploreScreen
import ireader.presentation.ui.home.explore.FilterBottomSheet
import ireader.presentation.ui.home.explore.viewmodel.ExploreDialog
import ireader.presentation.ui.home.explore.viewmodel.ExploreViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(
    ExperimentalAnimationApi::class,
    ExperimentalMaterial3Api::class
)
data class ExploreScreenSpec(
    val sourceId: Long,
    val query: String?
) {
    @OptIn(
        ExperimentalMaterial3Api::class,
        ExperimentalComposeUiApi::class
    )
    @Composable
    fun Content() {
        // Scoped to the NavBackStackEntry: survives navigation to detail/search,
        // cleared only when explore itself is popped. Unique key per source+query prevents
        // collision when switching sources.
        val vm: ExploreViewModel = koinViewModel(
            key = "explore_${sourceId}_${query ?: ""}",
            parameters = { parametersOf(ExploreViewModel.Param(sourceId, query)) }
        )

        // Ensure data is loaded/fresh when screen is revisited (e.g. NavBackStackEntry reused or popped & reentered)
        LaunchedEffect(sourceId, query) {
            vm.onScreenResumed()
        }

        // Collect state as Compose state for efficient recomposition
        val state by vm.state.collectAsState()

        val navController = requireNotNull(LocalNavigator.current) { "LocalNavigator not provided" }
        val source = state.source
        val scope = rememberCoroutineScope()

        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        val snackBarHostState = SnackBarListener(vm)
        val onWebView: (() -> Unit)? = if (source is HttpSource) {
            {
                val absoluteUrl = ensureAbsoluteUrlForWebView(source.baseUrl, source)
                navController.navigateTo(
                    WebViewScreenSpec(
                        url = absoluteUrl,
                        sourceId = source.id,
                        chapterId = null,
                        bookId = null,
                        enableChaptersFetch = true,
                        enableBookFetch = true,
                        enableChapterFetch = false
                    )
                )
            }
        } else null

        IModalSheets(
            sheetContent = { modifier ->
                val focusManager = LocalFocusManager.current
                val keyboardController = LocalSoftwareKeyboardController.current

                FilterBottomSheet(
                    modifier = modifier,
                    onApply = {
                        val mFilters = state.modifiedFilters.filterNot { it.isDefaultValue() }
                        vm.stateFilters = mFilters
                        vm.searchQuery = null
                        vm.loadItems(reset = true)
                        hideKeyboard(
                            softwareKeyboardController = keyboardController,
                            focusManager
                        )
                        scope.launch { sheetState.hide() }
                    },
                    filters = state.modifiedFilters,
                    onReset = {
                        val defaultFilters = source?.getFilters() ?: emptyList()
                        vm.modifiedFilter = defaultFilters
                        vm.stateFilters = null
                        vm.loadItems(reset = true)
                        scope.launch { sheetState.hide() }
                    },
                    onUpdate = { filters ->
                        vm.modifiedFilter = filters
                    },
                    onDismiss = {
                        scope.launch { sheetState.hide() }
                    }
                )
            },
            bottomSheetState = sheetState
        ) {
            IScaffold(
                snackbarHostState = snackBarHostState,
                floatingActionButton = {
                    BrowseFilterButton(state, onClick = { scope.launch { sheetState.show() } })
                },
                topBar = { scrollBehavior ->
                    val focusManager = LocalFocusManager.current

                    BrowseTopAppBar(
                        scrollBehavior = scrollBehavior,
                        title = source?.name.orEmpty(),
                        canSearch = state.modifiedFilters.any { it is Filter.Title },
                        searchQuery = state.searchQuery ?: "",
                        isSearchMode = state.isSearchModeEnabled,
                        onValueChange = { vm.searchQuery = it },
                        onClearSearch = {
                            if (!state.searchQuery.isNullOrBlank()) {
                                vm.searchQuery = null
                                vm.stateListing = state.listings.firstOrNull()
                                vm.loadItems(reset = true)
                            }
                        },
                        onSearch = {
                            if (state.searchQuery.isNullOrBlank()) {
                                vm.searchQuery = null
                                vm.stateListing = state.listings.firstOrNull()
                            }
                            vm.loadItems(reset = true)
                            focusManager.clearFocus()
                        },
                        onSearchDisable = {
                            vm.toggleSearchMode(false)
                        },
                        onSearchEnable = {
                            vm.toggleSearchMode(true)
                        },
                        onWebView = onWebView,
                        onPop = { navController.safePopBackStack() },
                        onLayoutTypeSelect = { layout -> vm.saveLayoutType(layout) },
                        currentLayout = state.layout,
                        onOpenLocalFolder = if (source?.id == LocalSource.SOURCE_ID) {
                            {
                                val success = vm.openLocalFolderAction()
                                scope.launch {
                                    if (success) {
                                        vm.showSnackBar(UiText.DynamicString("Opening local folder..."))
                                    } else {
                                        vm.showSnackBar(UiText.DynamicString("Could not open folder: ${vm.getLocalFolderPath()}"))
                                    }
                                }
                            }
                        } else null
                    )
                }
            ) { scaffoldPadding ->
                if (source != null) {
                    val columns = if (state.layout == DisplayMode.List) {
                        0
                    } else {
                        val landscape = isLandscape()
                        key(state.layout, landscape) {
                            // Leave the old preference subscription behind when rotating or changing the layout.
                            val columnScope = rememberCoroutineScope()
                            val preferred by remember(vm) {
                                vm.getColumnsForOrientation(landscape, columnScope)
                            }.collectAsState()
                            bookGridColumns(preferred)
                        }
                    }
                    ExploreScreen(
                        state = state,
                        modifier = Modifier.padding(scaffoldPadding),
                        columns = columns,
                        onPosition = vm::saveScrollPosition,
                        onSelectListing = vm::selectListing,
                        loadItems = vm::loadItems,
                        onBook = { book ->
                            scope.launch {
                                handleBookClick(vm, book, navController)
                            }
                        },
                        onWebView = onWebView,
                        snackBarHostState = snackBarHostState,
                        onLongClick = { book -> scope.launchIO { vm.addToFavorite(book) } },
                        onNavigateToBadgeStore = {
                            navController.navigate(NavigationRoutes.spiritStones)
                        },
                        onNavigateToDonation = {
                            navController.navigate(NavigationRoutes.donation)
                        },
                    )
                } else {
                    EmptyScreenComposable(
                        UiText.MStringResource(Res.string.source_not_available),
                        onPopBackStack = { navController.safePopBackStack() }
                    )
                }
            }
        }

        val dialog = state.dialog
        if (dialog is ExploreDialog.ChangeMangaCategory) {
            SimpleCategoryDialog(
                categories = dialog.categories,
                preselectedIds = dialog.preselectedIds,
                onDismissRequest = vm::dismissDialog,
                onEditCategories = {
                    vm.dismissDialog()
                    navController.navigate(NavigationRoutes.category)
                },
                onConfirm = { selectedIds ->
                    vm.addBookToLibraryWithCategories(
                        book = dialog.book,
                        categoryIds = selectedIds,
                    )
                }
            )
        }
    }

    /**
     * Handle book click with proper error handling and navigation.
     * Uses the new explore book architecture - promotes book to library only when clicked.
     * If the book already exists in the library (especially if favorited), it opens that book.
     */
    private suspend fun handleBookClick(
        vm: ExploreViewModel,
        book: Book,
        navController: androidx.navigation.NavController
    ) {
        try {
            val result = vm.exploreBookUseCases.promoteToLibrary.fromBookWithStatus(book)

            if (result != null) {
                val (bookId, isFavorite) = result

                // Update local state with the correct ID and favorite status
                val updatedBook = book.copy(id = bookId, favorite = isFavorite)
                vm.updateBookInState(updatedBook)

                // Navigate to book detail
                navController.navigate(NavigationRoutes.bookDetail(bookId))
            } else {
                vm.showSnackBar(UiText.DynamicString("Failed to save book"))
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            ireader.core.log.Log.error("Error navigating to book", e)
            vm.showSnackBar(UiText.DynamicString("Error: ${e.message}"))
        }
    }
}
