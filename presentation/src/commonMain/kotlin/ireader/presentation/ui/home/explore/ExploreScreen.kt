package ireader.presentation.ui.home.explore

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Add
import ireader.core.icons.filled.FilterList
import ireader.core.icons.filled.Public
import ireader.core.icons.filled.Refresh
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
    modifier: Modifier = Modifier,
    vm: ExploreViewModel,
    state: ExploreScreenState,
    source: ireader.core.source.CatalogSource,
    onFilterClick: () -> Unit,
    getBooks: (query: String?, listing: Listing?, filters: List<Filter<*>>) -> Unit,
    loadItems: (Boolean) -> Unit,
    onBook: (Book) -> Unit,
    onAppbarWebView: (url: String) -> Unit,
    onPopBackStack: () -> Unit,
    snackBarHostState: SnackbarHostState,
    showmodalSheet: () -> Unit,
    onLongClick: (Book) -> Unit = {},
    getColumnsForOrientation: CoroutineScope.(Boolean) -> StateFlow<Int>,
    prevPaddingValues: PaddingValues,
    onListingSelected: ((Listing) -> Unit)? = null,
    onNavigateToBadgeStore: () -> Unit = {},
    onNavigateToDonation: () -> Unit = {},
    onNavigateToCategoryManagement: () -> Unit = {}
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    // Snackbar state for errors
    val (showSnackBar, setShowSnackBar) = remember { mutableStateOf(false) }
    val (snackBarText, setSnackBarText) = remember { mutableStateOf("") }
    
    // Show snackbar for errors on subsequent pages
    if (showSnackBar) {
        LaunchedEffect(snackBarHostState.currentSnackbarData) {
            val result = snackBarHostState.showSnackbar(
                message = snackBarText,
                actionLabel = "Reload",
                duration = SnackbarDuration.Indefinite
            )
            when (result) {
                SnackbarResult.ActionPerformed -> {
                    setShowSnackBar(false)
                    vm.endReached = false
                    loadItems(false)
                }
                else -> {}
            }
        }
    }
    
    // Handle errors for pages > 1
    LaunchedEffect(state.error, state.page) {
        val error = state.error
        if (error != null && error.asString(localizeHelper).isNotBlank() && state.page > 1) {
            setShowSnackBar(true)
            setSnackBarText(error.asString(localizeHelper))
        }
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

    Scaffold(
        modifier = modifier,
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            val activeFilterCount = state.activeFilterCount
            val hasActiveFilters = state.hasActiveFilters
            
            ExtendedFloatingActionButton(
                modifier = Modifier.testTag("filter_button"),
                text = {
                    Text(
                        text = if (hasActiveFilters) {
                            "${localize(Res.string.filter)} ($activeFilterCount)"
                        } else {
                            localize(Res.string.filter)
                        },
                        color = if (hasActiveFilters) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        fontWeight = if (hasActiveFilters) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                    )
                },
                onClick = showmodalSheet,
                icon = {
                    BadgedBox(
                        badge = {
                            if (hasActiveFilters) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ) {
                                    Text("$activeFilterCount")
                                }
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = localize(Res.string.filter),
                            tint = if (hasActiveFilters) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                },
                containerColor = if (hasActiveFilters) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                },
                contentColor = if (hasActiveFilters) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                },
                shape = CircleShape
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { paddingValue ->
        // Get listings from source
        val listings = remember(source) { source.getListings() }
        
        // Get sort filter options from source filters
        val sortFilter = remember(state.modifiedFilters) {
            state.modifiedFilters.filterIsInstance<Filter.Sort>().firstOrNull()
        }
        
        // Build unified filter options - merge listings with sort filter options
        val filterOptions = remember(listings, sortFilter) {
            buildList {
                // Add listings first
                listings.forEach { listing ->
                    add(FilterOption.FromListing(listing))
                }
                // Add sort filter options (avoid duplicates by name)
                val listingNames = listings.map { it.name.lowercase() }.toSet()
                sortFilter?.options?.forEachIndexed { index, option ->
                    if (option.lowercase() !in listingNames) {
                        add(FilterOption.FromSort(index, option, sortFilter))
                    }
                }
            }
        }
        
        // Track selected filter option
        var selectedOption by remember(state.currentListing) {
            mutableStateOf<FilterOption?>(
                state.currentListing?.let { FilterOption.FromListing(it) }
                    ?: filterOptions.firstOrNull()
            )
        }
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(prevPaddingValues)
        ) {
            // Show unified filter chips row if there are multiple options and not in search mode
            if (filterOptions.size > 1 && !state.isSearchModeEnabled) {
                UnifiedFilterChips(
                    options = filterOptions,
                    selectedOption = selectedOption,
                    onOptionSelected = { option ->
                        selectedOption = option
                        when (option) {
                            is FilterOption.FromListing -> {
                                onListingSelected?.invoke(option.listing)
                                getBooks(null, option.listing, emptyList())
                            }
                            is FilterOption.FromSort -> {
                                val updatedSortFilter = Filter.Sort(
                                    option.sortFilter.name,
                                    option.sortFilter.options,
                                    Filter.Sort.Selection(option.index, false)
                                )
                                getBooks(null, null, listOf(updatedSortFilter))
                            }
                        }
                    }
                )
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    // Initial loading state
                    state.isInitialLoading -> {
                        BookShimmerLoading(columns = columns)
                    }
                    // Broken source state (parsing error, not network error)
                    state.isBrokenSourceError -> {
                        BrokenSourceScreen(
                            sourceName = source.name,
                            source = source,
                            onRetry = { getBooks(null, null, emptyList()) },
                            onWebView = { src -> 
                                (src as? HttpSource)?.let { onAppbarWebView(it.baseUrl) }
                            },
                            onNavigateToBadgeStore = onNavigateToBadgeStore,
                            onNavigateToDonation = onNavigateToDonation
                        )
                    }
                    // Error with no content (network error)
                    state.isErrorWithNoContent -> {
                        ExploreScreenError(
                            error = state.error?.asString(localizeHelper) ?: localize(Res.string.no_results_found),
                            source = source,
                            onRefresh = { getBooks(null, null, emptyList()) },
                            onWebView = { src -> 
                                (src as? HttpSource)?.let { onAppbarWebView(it.baseUrl) }
                            }
                        )
                    }
                    // Empty state in search mode (no results for search query - this is normal)
                    !state.hasContent && !state.isLoading && state.isSearchModeEnabled -> {
                        ExploreScreenError(
                            error = localize(Res.string.no_results_found),
                            source = source,
                            onRefresh = { getBooks(null, null, emptyList()) },
                            onWebView = { src -> 
                                (src as? HttpSource)?.let { onAppbarWebView(it.baseUrl) }
                            }
                        )
                    }
                    // Content state
                    else -> {
                        ExploreBooks(
                            state = state,
                            columns = columns,
                            onBook = onBook,
                            onLongClick = onLongClick,
                            bottomInset = 76.dp,
                            onPosition = vm::saveScrollPosition,
                            onLoadMore = { loadItems(false) },
                        )
                    }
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
            ratio = 2f / 3f,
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

/**
 * Error screen for the Explore screen with retry and webview options
 */
@Composable
fun ExploreScreenError(
    error: String,
    source: ireader.core.source.CatalogSource,
    onRefresh: () -> Unit,
    onWebView: (ireader.core.source.CatalogSource) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Random kaomoji for visual interest
        val kaomoji = remember { ireader.presentation.ui.core.ui.kaomojis.random() }
        
        Text(
            text = kaomoji,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = error,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Refresh button
            OutlinedButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = localize(Res.string.retry))
            }
            
            // WebView button (only for HTTP sources)
            if (source is HttpSource) {
                OutlinedButton(onClick = { onWebView(source) }) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = localize(Res.string.open_in_webView))
                }
            }
        }
    }
}
