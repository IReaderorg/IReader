package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ireader.core.log.Log
import ireader.domain.models.entities.Chapter
import ireader.domain.models.entities.TranslatedChapter
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.utils.extensions.ioDispatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Delegate managing per-book chapter filters, sorting preferences, scroll persistence,
 * and chapter translation lookup state for [BookDetailViewModel].
 */
@Stable
class BookDetailChapterFilterDelegate(
    private val scope: CoroutineScope,
    private val bookIdProvider: () -> Long,
    private val readerPreferences: ReaderPreferences,
    private val getTranslationsMapAction: suspend (Long) -> Map<Long, TranslatedChapter>,
) {
    val filters = mutableStateOf(
        ChaptersFilters.deserializeList(
            readerPreferences.chapterFilters(bookIdProvider()).get(),
            includeAll = true,
        ),
    )

    val sorting = mutableStateOf(loadSortingPreference())

    var chapterTranslationsMap by mutableStateOf<Map<Long, Boolean>>(emptyMap())
        private set

    var savedScrollIndex by mutableStateOf(0)
        private set

    var savedScrollOffset by mutableStateOf(0)
        private set

    fun loadChapterTranslations(bookId: Long) {
        scope.launch(ioDispatcher) {
            try {
                val translationsMap = getTranslationsMapAction(bookId)
                chapterTranslationsMap = translationsMap.mapValues { (_, translatedChapter) ->
                    translatedChapter.translatedContent.isNotEmpty()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Failed to load chapter translations", e)
                chapterTranslationsMap = emptyMap()
            }
        }
    }

    fun saveScrollPosition(index: Int, offset: Int) {
        savedScrollIndex = index
        savedScrollOffset = offset
    }

    fun resetScrollPosition() {
        savedScrollIndex = 0
        savedScrollOffset = 0
    }

    private fun loadSortingPreference(): ChapterSort {
        val bookId = bookIdProvider()
        val sortTypeName = readerPreferences.chapterSortType(bookId).get()
        val isAscending = readerPreferences.chapterSortAscending(bookId).get()
        return try {
            val type = ChapterSort.Type.valueOf(sortTypeName)
            ChapterSort(type, isAscending)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            ChapterSort.default
        }
    }

    private fun saveSortingPreference(sort: ChapterSort) {
        val bookId = bookIdProvider()
        readerPreferences.chapterSortType(bookId).set(sort.type.name)
        readerPreferences.chapterSortAscending(bookId).set(sort.isAscending)
    }

    fun removeFilter(type: ChaptersFilters.Type) = changeFilter(type) { ChaptersFilters.Value.Missing }

    fun toggleFilter(type: ChaptersFilters.Type) = changeFilter(type) { value ->
        when (value) {
            ChaptersFilters.Value.Included -> ChaptersFilters.Value.Excluded
            ChaptersFilters.Value.Excluded -> ChaptersFilters.Value.Missing
            ChaptersFilters.Value.Missing -> ChaptersFilters.Value.Included
        }
    }

    private fun changeFilter(type: ChaptersFilters.Type, change: (ChaptersFilters.Value) -> ChaptersFilters.Value) {
        val newFilters = filters.value.map { filter ->
            if (type == filter.type) filter.copy(value = change(filter.value)) else filter
        }
        filters.value = newFilters
        readerPreferences.chapterFilters(bookIdProvider()).set(newFilters.serialize())
    }

    fun toggleSort(type: ChapterSort.Type) {
        val currentSort = sorting.value
        val newSort = if (type == currentSort.type) {
            currentSort.copy(isAscending = !currentSort.isAscending)
        } else {
            currentSort.copy(type = type)
        }
        sorting.value = newSort
        saveSortingPreference(newSort)
    }

    /** Chapters are the final block of the lazy list, after a variable number of header rows. */
    fun getLastChapterIndex(visible: List<Chapter>, lastReadId: Long?, totalItemCount: Int): Int {
        if (lastReadId == null || totalItemCount < visible.size) return -1
        val index = visible.indexOfFirst { it.id == lastReadId }
        return if (index < 0) -1 else totalItemCount - visible.size + index
    }
}
