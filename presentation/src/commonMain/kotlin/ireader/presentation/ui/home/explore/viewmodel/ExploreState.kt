package ireader.presentation.ui.home.explore.viewmodel

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import ireader.core.source.model.Filter
import ireader.core.source.model.Listing
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.CatalogLocal
import ireader.i18n.UiText

/**
 * Immutable state for the Explore screen following Mihon's StateScreenModel pattern.
 * This ensures efficient recomposition and thread-safe state updates.
 */
@Immutable
data class ExploreScreenState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: UiText? = null,
    val layout: DisplayMode = DisplayMode.CompactGrid,
    val isSearchModeEnabled: Boolean = false,
    val searchQuery: String? = null,
    val catalog: CatalogLocal? = null,
    val isFilterEnabled: Boolean = false,
    val modifiedFilters: List<Filter<*>> = emptyList(),
    val appliedFilters: List<Filter<*>>? = null,
    val listings: List<Listing> = emptyList(),
    val currentListing: Listing? = null,
    val page: Int = 1,
    val endReached: Boolean = false,
    val books: List<Book> = emptyList(),
    // Pre-search state for restoring when search is cancelled
    val preSearchState: PreSearchState? = null,
    // Scroll position state for preserving scroll when returning
    val savedScrollIndex: Int = 0,
    val savedScrollOffset: Int = 0,
    // Dialog state
    val dialog: ExploreDialog? = null,
    // Broken source state - indicates parsing failure due to website changes
    val isSourceBroken: Boolean = false,
    // Plugin incompatibility state - indicates plugin compiled with different Kotlin version
    val isPluginIncompatible: Boolean = false
) {
    /** Search can return different metadata for a title. Share only its local library status. */
    internal fun withBookStatus(book: Book): ExploreScreenState {
        fun List<Book>.updated(): List<Book> {
            val index = indexOfFirst { it.sourceId == book.sourceId && it.key == book.key }
            if (index < 0) return this
            val old = this[index]
            if (old.id == book.id && old.favorite == book.favorite) return this
            return toMutableList().apply { set(index, old.copy(id = book.id, favorite = book.favorite)) }
        }

        val visible = books.updated()
        val saved = preSearchState?.let {
            val booksWithStatus = if (it.books === books) visible else it.books.updated()
            if (booksWithStatus === it.books) it else it.copy(books = booksWithStatus)
        }
        if (visible === books && saved === preSearchState) return this
        return copy(books = visible, preSearchState = saved)
    }

    internal fun enterSearch(): ExploreScreenState = if (isSearchModeEnabled) this else copy(
        isSearchModeEnabled = true,
        preSearchState = PreSearchState(
            books = books,
            currentListing = currentListing,
            appliedFilters = appliedFilters,
            page = page,
            endReached = endReached,
            savedScrollIndex = savedScrollIndex,
            savedScrollOffset = savedScrollOffset,
            error = error,
            isSourceBroken = isSourceBroken,
        )
    )

    internal fun restoreCatalog(): ExploreScreenState {
        val saved = preSearchState ?: return copy(isSearchModeEnabled = false, searchQuery = null)
        return copy(
            isSearchModeEnabled = false,
            searchQuery = null,
            books = saved.books,
            currentListing = saved.currentListing,
            appliedFilters = saved.appliedFilters,
            page = saved.page,
            endReached = saved.endReached,
            savedScrollIndex = saved.savedScrollIndex,
            savedScrollOffset = saved.savedScrollOffset,
            isLoading = false,
            error = saved.error,
            isSourceBroken = saved.isSourceBroken,
            preSearchState = null,
        )
    }

    /**
     * Derived property for the source from catalog
     */
    val source: ireader.core.source.CatalogSource?
        get() {
            val src = catalog?.source
            return if (src is ireader.core.source.CatalogSource) src else null
        }
    
    /**
     * Check if we're in initial loading state (first page)
     */
    val isInitialLoading: Boolean
        get() = isLoading && page == 1 && books.isEmpty()
    
    /**
     * Check if we have content to display
     */
    val hasContent: Boolean
        get() = books.isNotEmpty()
    
    val isErrorWithNoContent: Boolean
        get() = error != null && !hasContent && !isLoading && !isBrokenSourceError

    // The fetcher distinguishes parsing failures from transport failures. A bad second
    // page must never replace a shelf that the reader can still browse.
    val isLikelyBrokenSource: Boolean
        get() = isSourceBroken && (catalog?.sourceId ?: 0L) >= 0 && !hasContent

    val isBrokenSourceError: Boolean
        get() = isLikelyBrokenSource && !isLoading

    internal fun applySourceFilters(): ExploreScreenState = copy(
        appliedFilters = modifiedFilters.filter { it.activeSelections() > 0 },
        searchQuery = null,
    )

    val activeFilterCount: Int
        get() = appliedFilters.orEmpty().sumOf { it.activeSelections() }

    /**
     * Whether any non-default filters are currently applied.
     */
    val hasActiveFilters: Boolean
        get() = activeFilterCount > 0
}

// A group's own value is Unit. Sources need the group instance with its selected children.
private fun Filter<*>.activeSelections(): Int = when {
    this is Filter.Group -> filters.sumOf { it.activeSelections() }
    isDefaultValue() -> 0
    else -> 1
}

/**
 * Saved state before entering search mode, used to restore when search is cancelled.
 */
@Immutable
data class PreSearchState(
    val books: List<Book>,
    val currentListing: Listing?,
    val appliedFilters: List<Filter<*>>?,
    val page: Int,
    val endReached: Boolean,
    val savedScrollIndex: Int,
    val savedScrollOffset: Int,
    val error: UiText?,
    val isSourceBroken: Boolean,
)

/**
 * Sealed interface for explore screen dialogs
 */
sealed interface ExploreDialog {
    data object Filter : ExploreDialog
    data class AddToLibrary(val book: Book) : ExploreDialog
    data class Error(val message: UiText) : ExploreDialog
    
    /**
     * Dialog for selecting categories when adding a book to library.
     * Following Mihon's ChangeMangaCategory pattern.
     */
    data class ChangeMangaCategory(
        val book: Book,
        val categories: List<ireader.domain.models.entities.Category>,
        val preselectedIds: Set<Long> = emptySet()
    ) : ExploreDialog
}

/**
 * Sealed class representing different listing types following Mihon's pattern
 */
sealed class ExploreListing(open val query: String?, open val filters: List<Filter<*>>) {
    data object Popular : ExploreListing(query = QUERY_POPULAR, filters = emptyList())
    data object Latest : ExploreListing(query = QUERY_LATEST, filters = emptyList())
    data class Search(
        override val query: String?,
        override val filters: List<Filter<*>>
    ) : ExploreListing(query = query, filters = filters)
    
    companion object {
        const val QUERY_POPULAR = "POPULAR"
        const val QUERY_LATEST = "LATEST"
        
        fun valueOf(query: String?, listing: Listing?): ExploreListing {
            return when {
                query == QUERY_POPULAR -> Popular
                query == QUERY_LATEST -> Latest
                listing != null -> Popular // Default to popular if listing provided
                else -> Search(query = query, filters = emptyList())
            }
        }
    }
}
