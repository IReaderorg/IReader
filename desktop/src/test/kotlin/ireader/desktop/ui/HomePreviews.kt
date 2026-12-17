package ireader.desktop.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.BookItem
import ireader.domain.models.entities.CatalogBundled
import ireader.domain.models.entities.Category
import ireader.domain.models.entities.CategoryWithCount
import ireader.domain.models.entities.LibraryBook
import ireader.domain.preferences.prefs.LibraryPreferences
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.available
import ireader.i18n.resources.installed
import ireader.presentation.ui.component.components.IrisSegmentedTabs
import ireader.presentation.ui.component.components.SegmentOption
import ireader.presentation.ui.home.library.LibraryScreenTopBar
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
