package ireader.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ireader.core.source.model.Filter
import ireader.core.source.model.Listing
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.BookItem
import ireader.domain.models.entities.CatalogBundled
import ireader.domain.models.entities.Category
import ireader.domain.models.entities.CategoryWithCount
import ireader.domain.models.entities.LibraryBook
import ireader.domain.models.library.LibraryFilter
import ireader.domain.models.library.LibrarySort
import ireader.domain.preferences.prefs.LibraryPreferences
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.available
import ireader.i18n.resources.installed
import ireader.presentation.ui.component.components.IrisSegmentedTabs
import ireader.presentation.ui.component.components.SegmentOption
import ireader.presentation.ui.home.explore.BrowseScaffold
import ireader.presentation.ui.home.explore.BrowseTopAppBar
import ireader.presentation.ui.home.explore.ExploreScreen
import ireader.presentation.ui.home.explore.FilterBottomSheet
import ireader.presentation.ui.home.explore.viewmodel.ExploreScreenState
import ireader.presentation.ui.home.library.LibraryScreenTopBar
import ireader.presentation.ui.home.library.components.LibraryOptionsSheet
import ireader.presentation.ui.home.library.ui.LibraryContent
import ireader.presentation.ui.home.library.ui.LibraryDisplayOptions
import ireader.presentation.ui.home.library.viewmodel.LibraryScreenState
import ireader.presentation.ui.home.sources.extension.UnifiedSourceTopAppBar
import ireader.presentation.ui.home.sources.extension.composables.CleanCatalogCard
import ireader.presentation.ui.home.sources.extension.composables.UserSourcesCreatorCard
import ireader.presentation.ui.home.updates.UpdateScreen
import ireader.presentation.ui.home.updates.component.UpdatesToolbar
import ireader.presentation.ui.home.updates.viewmodel.UpdatesScreenState
import ireader.presentation.ui.settings.MoreScreen
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UpdatesPreview(selecting: Boolean) {
    val state = UpdatesScreenState(
        isLoading = false,
        updates = persistentMapOf(
            LocalDateTime(2025, 11, 12, 9, 0) to persistentListOf(
                sampleUpdate(1, "The Glass Harbour", "The Last Crossing"),
                sampleUpdate(2, "Winter Atlas", "The night train", downloaded = true),
                sampleUpdate(3, "Quiet Places", "A door in the garden"),
                sampleUpdate(4, "The Blue Hour", "Letters at low tide")
            ),
            LocalDateTime(2025, 11, 11, 9, 0) to persistentListOf(
                sampleUpdate(5, "After Rain", "Spring", downloaded = true).copy(read = true),
                sampleUpdate(6, "On the Coast", "The watchtower"),
                sampleUpdate(7, "Pine Valley", "Homecoming")
            )
        ),
        selectedChapterIds = if (selecting) persistentSetOf(1L, 3L) else persistentSetOf()
    )
    Column {
        UpdatesToolbar(
            selectionSize = state.selectedCount,
            selectedCategoryId = null,
            onClickCancelSelection = {}, onClickSelectAll = {}, onClickFlipSelection = {},
            onClickRefresh = {}, onClickDelete = {}, onClickUpdateAll = {}, onClickUpdateSelected = {},
            categories = persistentListOf(Category(3L, "Favourites"))
        )
        UpdateScreen(
            state = state, onUpdate = {}, onLongUpdate = {}, onCoverUpdate = {}, onDownloadUpdate = {},
            onBottomBarDownload = {}, onBottomBarMarkAsRead = {}, onBottomBookMark = {},
            onRefresh = {}, onCheckForMore = { _, _ -> }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SourcesPreview() {
    Column {
        UnifiedSourceTopAppBar(
            searchMode = false,
            query = "",
            onValueChange = {},
            onConfirm = {},
            onSearchDisable = {},
            onSearchEnable = {},
            onRefresh = {},
            onSearchNavigate = {}
        )
        IrisSegmentedTabs(
            options = persistentListOf(
                SegmentOption(localize(Res.string.installed), 1),
                SegmentOption(localize(Res.string.available), 125)
            ),
            selectedIndex = 0,
            onSelectedChange = {},
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        UserSourcesCreatorCard(onClick = {})
        CleanCatalogCard(catalog = CatalogBundled(null, name = "Local source"), onClick = {}, onPinToggle = {})
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BrowsePreview(layout: DisplayMode, largeScreen: Boolean = false, onShowFilters: () -> Unit = {}) {
    val state = remember(layout) {
        val listings = listOf("Popular", "Latest", "Classics", "Rising").map { object : Listing(it) {} }
        val sort = Filter.Sort("Sort", arrayOf("Popular", "Rating")).apply {
            value = Filter.Sort.Selection(1, false)
        }
        val books = listOf(
            "Night Tide" to "Clara North",
            "Orchard of Glass" to "M. A. Singh",
            "Letters from the Lost Coast" to "Rina Bell",
            "An Atlas of Winter" to "Elias Ward",
            "The Forest Beyond the Sea" to "Hana Kim",
            "Midsummer" to "Lena Moritz",
            "A Stranger at Dawn" to "J. B. Webb",
            "Ash and Salt" to "Sam Archer",
            "High Water" to "Kei Hayashi",
            "After the Rain" to "Mira Diaz"
        ).mapIndexed { index, (title, author) ->
            Book(
                sourceId = 1, key = "/books/$index", title = title, author = author,
                favorite = index % 4 == 1,
                description = if (index == 0) "A ship returns with no crew and a new name." else ""
            )
        }
        ExploreScreenState(
            listings = listings, currentListing = listings.first(),
            appliedFilters = listOf(sort), modifiedFilters = listOf(Filter.Title(), sort),
            books = books, layout = layout, endReached = true
        )
    }
    val host = remember { SnackbarHostState() }
    BrowseScaffold(
        state = state,
        onShowFilters = onShowFilters,
        onSelectListing = { _, _ -> },
        snackbarHostState = host,
        topBar = { behavior ->
            BrowseTopAppBar(
                title = "Bookshop", canSearch = true, onValueChange = {}, onSearch = {},
                onSearchDisable = {}, onSearchEnable = {}, onWebView = {}, onPop = {},
                onLayoutTypeSelect = {}, currentLayout = state.layout, scrollBehavior = behavior,
                searchQuery = "", isSearchMode = false
            )
        }
    ) { bottomInset ->
        ExploreScreen(
            state = state,
            columns = LibraryPreferences.resolveColumns(LibraryPreferences.AUTO_COLUMNS, largeScreen),
            bottomInset = bottomInset,
            onPosition = { _, _ -> },
            loadItems = {}, onBook = {}, onWebView = {}, snackBarHostState = host
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryPreview(empty: Boolean, query: String? = null, largeScreen: Boolean = false) {
    val columns = LibraryPreferences.resolveColumns(LibraryPreferences.AUTO_COLUMNS, largeScreen)
    val books = remember {
        val titles = if (empty) emptyList() else listOf(
            "Winter Atlas", "Night Train", "The Blue Hour", "On the Coast", "A Map of Quiet Places", "Still Life",
            "Wanderer", "Pine Valley", "The Far Shore", "Salt Air", "Cloud Shadow", "After Rain"
        )
        mutableStateOf(titles.mapIndexed { index, title ->
            BookItem(id = index.toLong(), sourceId = 1, title = title, unread = index * 3)
        })
    }
    val state = LibraryScreenState(
        isLoading = false,
        inSearchMode = query != null,
        searchQuery = query,
        books = books.value.filter { query != null && it.title.contains(query, ignoreCase = true) }
            .map { LibraryBook(it.id, it.sourceId, it.id.toString(), it.title, status = 0, cover = "") }
            .toImmutableList(),
        categories = persistentListOf(
            CategoryWithCount(Category(id = 4, name = "All"), books.value.size),
            CategoryWithCount(Category(id = 5, name = "Favourites"), 0)
        ),
        columnsInPortrait = columns,
        columnsInLandscape = columns
    )
    Column {
        LibraryScreenTopBar(
            state = state,
            onSearch = {}, onQueryChange = {}, onClearSearch = {},
            onClickSelectAll = {}, onClickInvertSelection = {}, onClearSelection = {},
            onToggleFilters = {}, isModalVisible = false, refreshUpdate = {}
        )
        LibraryContent(
            state = state,
            display = LibraryDisplayOptions(
                showCategoryTabs = !empty,
                showCountInCategory = true,
                showUnreadChaptersBadge = true,
                showGoToLastChapterBadge = true
            ),
            booksForPage = { books },
            onBook = {}, onLongBook = {}, goToLatestChapter = {}, onPageChange = {},
            onNavigateToSources = {}, onShowFilterSheet = {}, onImportEpub = {}, onImportPdf = {},
            onSaveScrollPosition = { _, _, _ -> }, getScrollPosition = { 0 to 0 },
            onLoadMore = {}, onPrefetch = {}
        )
    }
}

@Composable
internal fun MorePreview(statusBarHeight: Int = 32) {
    MoreScreen(
        incognitoEnabled = false,
        cloudEnabled = true,
        onIncognitoChange = {},
        onDownloadScreen = {},
        onBackupScreen = {},
        onCategory = {},
        onSettings = {},
        onAbout = {},
        onHelp = {},
        windowInsets = WindowInsets(top = statusBarHeight.dp)
    )
}

@Composable
internal fun LibraryOptionsPreview() {
    val filters = persistentListOf(
        LibraryFilter(LibraryFilter.Type.Unread, LibraryFilter.Value.Included),
        LibraryFilter(LibraryFilter.Type.Completed, LibraryFilter.Value.Excluded),
        LibraryFilter(LibraryFilter.Type.Downloaded, LibraryFilter.Value.Missing),
        LibraryFilter(LibraryFilter.Type.InProgress, LibraryFilter.Value.Missing),
    )
    SheetPreview(height = 394.dp, behindSheet = { LibraryPreview(empty = false) }) {
        LibraryOptionsSheet(
            filters = filters,
            sorting = LibrarySort(LibrarySort.Type.LastRead, isAscending = false),
            onToggleFilter = {},
            onToggleSort = {},
            displaySettings = {}
        )
    }
}

@Composable
internal fun SourceFilterPreview() {
    val filters = remember {
        listOf(
            Filter.Title(),
            Filter.Author().apply { value = "Clara North" },
            Filter.Select("Language", arrayOf("Any", "English"), 1),
            Filter.Sort("Sort by", arrayOf("Popular", "Rating"), Filter.Sort.Selection(1, false)),
            Filter.Group(
                "Genres",
                listOf(
                    Filter.Genre("Fantasy", true).apply { value = true },
                    Filter.Genre("Horror", true).apply { value = false },
                    Filter.Genre("Mystery", true)
                )
            )
        )
    }
    SheetPreview(height = 650.dp, behindSheet = { BrowsePreview(DisplayMode.CompactGrid) }) {
        FilterBottomSheet(modifier = Modifier, filters = filters, onApply = {}, onReset = {})
    }
}

// Desktop popups have their own window. Frame the production sheet contents inside the captured viewport.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetPreview(
    height: Dp,
    behindSheet: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.clearAndSetSemantics {}) { behindSheet() }
        Box(Modifier.matchParentSize().background(BottomSheetDefaults.ScrimColor))
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(height),
            shape = BottomSheetDefaults.ExpandedShape,
            color = MaterialTheme.colorScheme.background
        ) {
            Column {
                BottomSheetDefaults.DragHandle(Modifier.align(Alignment.CenterHorizontally))
                content()
            }
        }
    }
}
