package ireader.presentation.core.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import ireader.core.icons.Icons
import ireader.core.icons.filled.AutoStories
import ireader.core.startup.ScreenProfiler
import ireader.i18n.LAST_CHAPTER
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.badge
import ireader.i18n.resources.downloaded_chapters
import ireader.i18n.resources.go_to_last_chapter
import ireader.i18n.resources.hide_categorized_from_all
import ireader.i18n.resources.language
import ireader.i18n.resources.library_screen_label
import ireader.i18n.resources.local_manga
import ireader.i18n.resources.read_chapters
import ireader.i18n.resources.show_all_category_tab
import ireader.i18n.resources.show_category_tabs
import ireader.i18n.resources.show_count_in_category_tab
import ireader.i18n.resources.show_resume_card
import ireader.i18n.resources.tabs
import ireader.i18n.resources.unread_chapters
import ireader.presentation.core.IModalSheets
import ireader.presentation.core.LocalNavigator
import ireader.presentation.core.LocalVisibleTabIndex
import ireader.presentation.core.MainStarterScreen
import ireader.presentation.core.navigateTo
import ireader.presentation.ui.component.IScaffold
import ireader.presentation.ui.component.components.ReaderSwitchRow
import ireader.presentation.ui.component.isLandscape
import ireader.presentation.ui.home.library.LibraryController
import ireader.presentation.ui.home.library.LibraryScreenTopBar
import ireader.presentation.ui.home.library.components.LibraryOptionsSheet
import ireader.presentation.ui.home.library.components.libraryDisplayMode
import ireader.presentation.ui.home.library.components.section
import ireader.presentation.ui.home.library.components.setting
import ireader.presentation.ui.home.library.viewmodel.LibraryViewModel
import ireader.presentation.ui.settings.advance.OnShowImportEpub
import ireader.presentation.ui.settings.advance.OnShowImportPdf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Library screen specification - provides tab metadata and content
 * Updated to use Mihon-style StateFlow pattern
 */
object LibraryScreenSpec {
    
    @Composable
    fun getTitle(): String = localize(Res.string.library_screen_label)
    
    @Composable
    fun getIcon(): Painter = rememberVectorPainter(Icons.Filled.AutoStories)

    @OptIn(
        ExperimentalMaterial3Api::class,
        ExperimentalFoundationApi::class
    )
    @Composable
    fun TabContent() {
        // Mark when TabContent composable starts
        LaunchedEffect(Unit) {
            ScreenProfiler.mark("Library", "tab_content_composable_start")
        }
        val vm: LibraryViewModel = getIViewModel(key = "library")
        var showOpds by rememberSaveable { mutableStateOf(false) }
        if (showOpds) {
            ireader.presentation.ui.home.library.components.OpdsDialog(
                onImport = vm::importCatalogBook,
                onDismiss = { showOpds = false }
            )
        }
        // Mark after VM is obtained
        LaunchedEffect(vm) {
            ScreenProfiler.mark("Library", "vm_obtained")
        }
        val state by vm.state.collectAsState()

        // Refresh books when the library tab becomes visible (e.g., after returning from another screen)
        // This ensures the book list is always up-to-date when the user navigates back to the library
        val currentTabIndex = LocalVisibleTabIndex.current
        LaunchedEffect(currentTabIndex) {
            if (currentTabIndex == 0) {
                vm.refreshCurrentCategoryIfStale()
            }
        }
        
        // Track screen entry for profiling when returning to library
        LaunchedEffect(Unit) {
            // Check if returning from detail screen
            if (ScreenProfiler.isScreenActive("Navigation_DetailToLibrary")) {
                ScreenProfiler.mark("Navigation_DetailToLibrary", "library_content_entered")
                ScreenProfiler.finishScreen("Navigation_DetailToLibrary")
            }
            // Also track general library return
            if (!ScreenProfiler.isScreenActive("Library")) {
                ScreenProfiler.startScreen("Library_return")
                ScreenProfiler.mark("Library_return", "tab_content_entered")
            }
        }
        
        // Mark when books are loaded (not loading anymore)
        LaunchedEffect(state.isLoading) {
            if (!state.isLoading && ScreenProfiler.isScreenActive("Library_return")) {
                ScreenProfiler.mark("Library_return", "content_ready")
                ScreenProfiler.finishScreen("Library_return")
            }
        }
        
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        val navController = requireNotNull(LocalNavigator.current) { "LocalNavigator not provided" }
        val scope = rememberCoroutineScope()
        
        LaunchedEffect(state.selectionMode) {
            MainStarterScreen.showBottomNav(!state.selectionMode)
        }

        // Listen for filter sheet requests from double-tap on Library tab
        LaunchedEffect(Unit) {
            MainStarterScreen.libraryFilterSheetFlow().collectLatest { show ->
                if (show) {
                    sheetState.partialExpand()
                }
            }
        }

        val pullToRefreshState = rememberPullToRefreshState()

        IModalSheets(
            bottomSheetState = sheetState,
            sheetContent = { modifier ->
                val columns = if (isLandscape()) vm.columnInLandscape else vm.columnInPortrait
                val filters = vm.filters.value
                LibraryOptionsSheet(
                    modifier = modifier,
                    filters = remember(filters) { filters.toImmutableList() },
                    sorting = vm.sorting.value,
                    onToggleFilter = vm::toggleFilter,
                    onToggleSort = vm::toggleSort,
                ) {
                    libraryDisplayMode(vm.layouts, columns, vm::onLayoutTypeChange)
                    section(Res.string.badge)
                    setting(Res.string.read_chapters, vm.readBadge)
                    setting(Res.string.unread_chapters, vm.showUnreadChaptersBadge)
                    setting(Res.string.downloaded_chapters, vm.showDownloadedChaptersBadge)
                    setting(Res.string.go_to_last_chapter, vm.goToLastChapterBadge)
                    setting(Res.string.local_manga, vm.showLocalMangaBadge)
                    setting(Res.string.language, vm.showLanguageBadge)
                    section(Res.string.tabs)
                    setting(Res.string.show_category_tabs, vm.showCategoryTabs)
                    setting(Res.string.show_all_category_tab, vm.showAllCategoryTab)
                    setting(Res.string.hide_categorized_from_all, vm.hideCategorizedFromAll)
                    setting(Res.string.show_count_in_category_tab, vm.showCountInCategory)
                    item {
                        ReaderSwitchRow(
                            title = localize(Res.string.show_resume_card),
                            checked = vm.showResumeReadingCard.value,
                            onCheckedChange = vm::toggleResumeReadingCard,
                        )
                    }
                }
            }
        ) {
            IScaffold(
                topBar = { scrollBehavior ->
                    LibraryScreenTopBar(
                        state = state,
                        onSearch = { vm.setSearchMode(true) },
                        onQueryChange = vm::searchInLibrary,
                        onClearSearch = vm::clearSearch,
                        refreshUpdate = { vm.refreshUpdate() },
                        onClearSelection = { vm.unselectAll() },
                        onClickInvertSelection = { vm.flipAllInCurrentCategory() },
                        onClickSelectAll = { vm.selectAllInCurrentCategory() },
                        scrollBehavior = scrollBehavior,
                        onToggleFilters = {
                            scope.launch {
                                if (sheetState.isVisible) sheetState.hide() else sheetState.partialExpand()
                            }
                        },
                        isModalVisible = sheetState.isVisible,
                        onUpdateLibrary = { vm.updateLibrary() },
                        onUpdateAllBooks = { vm.updateAllBooks() },
                        onUpdateCategory = { vm.showUpdateCategoryDialog() },
                        onImportEpub = { vm.setShowImportEpubDialog(true) },
                        onImportPdf = { vm.setShowImportPdfDialog(true) },
                        onBrowseOpds = { showOpds = true },
                        onOpenRandom = {
                            vm.openRandomEntry()?.let { bookId ->
                                navController.navigateTo(BookDetailScreenSpec(bookId = bookId))
                            }
                        },
                        onSyncRemote = { vm.syncWithRemote() },
                    )
                }
            ) { scaffoldPadding ->
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { vm.refreshUpdate() },
                    state = pullToRefreshState
                ) {
                    LibraryController(
                        vm = vm,
                        state = state,
                        goToReader = { book ->
                            navController.navigateTo(
                                ReaderScreenSpec(bookId = book.id, chapterId = LAST_CHAPTER)
                            )
                        },
                        goToDetail = { book ->
                            // Start navigation profiling
                            ScreenProfiler.startScreen("Navigation_LibraryToDetail")
                            ScreenProfiler.mark("Navigation_LibraryToDetail", "click_detected")
                            navController.navigateTo(BookDetailScreenSpec(bookId = book.id))
                            ScreenProfiler.mark("Navigation_LibraryToDetail", "navigate_called")
                        },
                        scaffoldPadding = scaffoldPadding,
                        requestHideNavigator = { hide ->
                            scope.launch { MainStarterScreen.showBottomNav(!hide) }
                        },
                        onShowFilterSheet = { scope.launch { sheetState.partialExpand() } },
                        onNavigateToSources = {
                            scope.launch {
                                MainStarterScreen.switchToTab(3) // 3 = Extensions tab
                            }
                        }
                    )
                }
            }
        }
        
        // EPUB Import Dialog
        OnShowImportEpub(
            show = state.showImportEpubDialog,
            onFileSelected = { uris ->
                vm.setShowImportEpubDialog(false)
                if (uris.isNotEmpty()) {
                    vm.importEpubFiles(uris.map { it.toString() })
                }
            }
        )
        
        // PDF Import Dialog
        OnShowImportPdf(
            show = state.showImportPdfDialog,
            onFileSelected = { uris ->
                vm.setShowImportPdfDialog(false)
                if (uris.isNotEmpty()) {
                    vm.importPdfFiles(uris.map { it.toString() })
                }
            }
        )
        
        // Onboarding is now handled inside LibraryScreen's empty state
    }
}
