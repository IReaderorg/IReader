package ireader.presentation.ui.home.explore

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ireader.core.source.HttpSource
import ireader.core.source.model.Filter
import ireader.core.source.model.Listing
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.Book
import ireader.i18n.asString
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.ui.component.SimpleCategoryDialog
import ireader.presentation.ui.component.components.BookImageCover
import ireader.presentation.ui.component.components.BookShimmerLoading
import ireader.presentation.ui.component.components.ReaderScrollableTabs
import ireader.presentation.ui.component.components.SegmentOption
import ireader.presentation.ui.component.isLandscape
import ireader.presentation.ui.component.list.BookViewportEffects
import ireader.presentation.ui.component.list.LayoutComposable
import ireader.presentation.ui.component.list.PaginationFooter
import ireader.presentation.ui.component.list.bookGridColumns
import ireader.presentation.ui.component.list.layouts.BookCoverBadge
import ireader.presentation.ui.component.list.layouts.BookImage
import ireader.presentation.ui.component.list.layouts.LinearBookItem
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.explore.viewmodel.ExploreDialog
import ireader.presentation.ui.home.explore.viewmodel.ExploreScreenState
import ireader.presentation.ui.home.explore.viewmodel.ExploreViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    vm: ExploreViewModel,
    state: ExploreScreenState,
    source: ireader.core.source.CatalogSource,
    onListingSelected: (Listing?, List<Filter<*>>) -> Unit,
    loadItems: (Boolean) -> Unit,
    onBook: (Book) -> Unit,
    onAppbarWebView: (url: String) -> Unit,
    snackBarHostState: SnackbarHostState,
    getColumnsForOrientation: CoroutineScope.(Boolean) -> StateFlow<Int>,
    modifier: Modifier = Modifier,
    onLongClick: (Book) -> Unit = {},
    onNavigateToBadgeStore: () -> Unit = {},
    onNavigateToDonation: () -> Unit = {},
    onNavigateToCategoryManagement: () -> Unit = {}
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    val pageError = state.error?.takeIf { state.hasContent && state.page > 1 }
    LaunchedEffect(pageError, state.page, snackBarHostState) {
        val message = pageError?.asString(localizeHelper)?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        val result = snackBarHostState.showSnackbar(
            message = message,
            actionLabel = localizeHelper.localize(Res.string.retry),
            duration = SnackbarDuration.Indefinite,
        )
        if (result == SnackbarResult.ActionPerformed) loadItems(false)
    }

    val columns = if (state.layout == DisplayMode.List) {
        0
    } else {
        val landscape = isLandscape()
        key(state.layout, landscape) {
            // Leave the old preference subscription behind when rotating or changing the layout.
            val scope = rememberCoroutineScope()
            val preferred by remember { scope.getColumnsForOrientation(landscape) }.collectAsState()
            bookGridColumns(preferred)
        }
    }

    val bottomInset = if (state.modifiedFilters.isEmpty()) 0.dp else 76.dp
    Column(modifier = modifier.fillMaxSize()) {
        ExploreListings(state, onSelect = onListingSelected)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when {
                // Initial loading state
                state.isInitialLoading -> {
                    BookShimmerLoading(columns = columns, layout = state.layout)
                }
                // Broken source state (parsing error, not network error)
                state.isBrokenSourceError -> {
                    BrokenSourceScreen(
                        sourceName = source.name,
                        source = source,
                        onRetry = { loadItems(true) },
                        onWebView = { src ->
                            (src as? HttpSource)?.let { onAppbarWebView(it.baseUrl) }
                        },
                        onNavigateToBadgeStore = onNavigateToBadgeStore,
                        onNavigateToDonation = onNavigateToDonation
                    )
                }
                !state.hasContent && !state.isLoading -> {
                    ExploreScreenError(
                        error = state.error?.asString(localizeHelper),
                        onRefresh = { loadItems(true) },
                        onWebView = if (source is HttpSource) ({ onAppbarWebView(source.baseUrl) }) else null,
                        modifier = Modifier.padding(bottom = bottomInset)
                    )
                }
                // Content state
                else -> {
                    ExploreBooks(
                        state = state,
                        columns = columns,
                        onBook = onBook,
                        onLongClick = onLongClick,
                        bottomInset = bottomInset,
                        onPosition = vm::saveScrollPosition,
                        onLoadMore = { loadItems(false) },
                    )
                }
            }
        }
    }

    // Handle dialogs
    when (val dialog = state.dialog) {
        is ExploreDialog.ChangeMangaCategory -> {
            SimpleCategoryDialog(
                categories = dialog.categories,
                preselectedIds = dialog.preselectedIds,
                onDismissRequest = { vm.dismissDialog() },
                onEditCategories = {
                    vm.dismissDialog()
                    onNavigateToCategoryManagement()
                },
                onConfirm = { selectedIds ->
                    vm.addBookToLibraryWithCategories(
                        book = dialog.book,
                        categoryIds = selectedIds,
                    )
                }
            )
        }
        else -> { /* No dialog to show */ }
    }
}

@Composable
fun ExploreBooks(
    state: ExploreScreenState,
    columns: Int,
    onBook: (Book) -> Unit,
    onLongClick: (Book) -> Unit,
    onPosition: (Int, Int) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    bottomInset: Dp = 0.dp,
) {
    val books = state.books
    key(state.layout, state.isSearchModeEnabled) {
        val list = rememberLazyListState(state.savedScrollIndex, state.savedScrollOffset)
        val grid = rememberLazyGridState(state.savedScrollIndex, state.savedScrollOffset)
        BookViewportEffects(
            list = list,
            grid = grid,
            isList = state.layout == DisplayMode.List,
            itemCount = books.size,
            onPosition = onPosition,
            onLoadMore = onLoadMore.takeUnless { state.endReached || state.isLoading || state.error != null },
        )
        LayoutComposable(
            itemCount = books.size,
            layout = state.layout,
            scrollState = list,
            gridState = grid,
            columns = columns,
            key = { index -> books[index].key.takeIf { it.isNotBlank() } ?: index },
            modifier = modifier,
            bottomInset = bottomInset,
            footer = if (state.isLoading) { { PaginationFooter() } } else null,
        ) { index ->
            val book = books[index]
            CatalogBook(
                book = book,
                layout = state.layout,
                onClick = { onBook(book) },
                onLongClick = { onLongClick(book) },
            )
        }
    }
}

@Composable
private fun CatalogBook(book: Book, layout: DisplayMode, onClick: () -> Unit, onLongClick: () -> Unit) {
    if (layout == DisplayMode.List) {
        LinearBookItem(
            book = book,
            author = book.author,
            modifier = Modifier.combinedClickable(role = Role.Button, onClick = onClick, onLongClick = onLongClick),
        ) {
            if (book.description.isNotBlank()) {
                Text(
                    text = book.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (book.favorite) InLibraryBadge()
                Text(
                    text = "#${book.sourceId}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    } else {
        BookImage(
            book = book,
            ratio = BookImageCover.Book.ratio,
            author = book.author,
            onlyCover = layout == DisplayMode.OnlyCover,
            comfortableMode = layout == DisplayMode.ComfortableGrid,
            onClick = { onClick() },
            onLongClick = { onLongClick() },
        ) {
            if (book.favorite) InLibraryBadge(Modifier.padding(8.dp))
        }
    }
}

@Composable
private fun InLibraryBadge(modifier: Modifier = Modifier) {
    BookCoverBadge(
        text = localize(Res.string.in_library),
        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
        textColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier,
    )
}

@Composable
fun ExploreListings(
    state: ExploreScreenState,
    onSelect: (Listing?, List<Filter<*>>) -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.isSearchModeEnabled) return
    val sort = state.modifiedFilters.firstOrNull { it is Filter.Sort } as? Filter.Sort
    val options = remember(state.listings, sort) {
        buildList {
            val names = mutableSetOf<String>()
            state.listings.forEach { listing ->
                add(FilterOption.FromListing(listing))
                names.add(listing.name.lowercase())
            }
            sort?.options?.forEachIndexed { index, name ->
                if (names.add(name.lowercase())) add(FilterOption.FromSort(index, name, sort))
            }
        }
    }
    if (options.size < 2) return

    // Applied filters survive navigation and search. The sheet can still contain uncommitted edits.
    val applied = state.appliedFilters?.firstOrNull { it is Filter.Sort } as? Filter.Sort
    val name = applied?.value?.let { applied.options.getOrNull(it.index) } ?: state.currentListing?.name
    val selection = options.firstOrNull { it.displayName.equals(name, ignoreCase = true) } ?: options.first()
    UnifiedFilterChips(
        options = options,
        selectedOption = selection,
        modifier = modifier,
        onOptionSelected = { option ->
            when (option) {
                is FilterOption.FromListing -> onSelect(option.listing, emptyList())
                is FilterOption.FromSort -> {
                    val filter = Filter.Sort(option.sortFilter.name, option.sortFilter.options)
                    filter.value = Filter.Sort.Selection(option.index, false)
                    onSelect(null, listOf(filter))
                }
            }
        }
    )
}

/**
 * Sealed class representing unified filter options from both Listing and Filter.Sort
 */
sealed class FilterOption {
    abstract val displayName: String
    
    data class FromListing(val listing: Listing) : FilterOption() {
        override val displayName: String = listing.name
    }
    
    data class FromSort(
        val index: Int,
        val optionName: String,
        val sortFilter: Filter.Sort
    ) : FilterOption() {
        override val displayName: String = optionName
    }
}

/**
 * Unified horizontal scrollable row of filter chips that combines Listing and Filter.Sort options
 */
@Composable
fun UnifiedFilterChips(
    options: List<FilterOption>,
    selectedOption: FilterOption?,
    onOptionSelected: (FilterOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = remember(options, selectedOption) {
        options.indexOfFirst { option ->
            when (option) {
                is FilterOption.FromListing -> selectedOption is FilterOption.FromListing &&
                    option.listing.name == selectedOption.listing.name
                is FilterOption.FromSort -> selectedOption is FilterOption.FromSort &&
                    option.index == selectedOption.index && option.optionName == selectedOption.optionName
            }
        }
    }
    ReaderScrollableTabs(
        modifier = modifier,
        itemCount = options.size,
        selectedIndex = selectedIndex,
        onSelectedChange = { onOptionSelected(options[it]) },
    ) { index -> SegmentOption(options[index].displayName) }
}
