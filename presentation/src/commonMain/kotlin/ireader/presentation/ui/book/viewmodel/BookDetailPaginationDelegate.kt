package ireader.presentation.ui.book.viewmodel

import ireader.core.log.Log
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.CatalogLocal
import ireader.domain.models.entities.Chapter
import ireader.domain.models.entities.isSameChapter
import ireader.domain.usecases.remote.ChapterPageResult
import ireader.i18n.UiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Delegate managing paginated chapter loading and chapter deduplication/merging
 * for [BookDetailViewModel].
 */
class BookDetailPaginationDelegate(
    private val scope: CoroutineScope,
    private val successStateProvider: () -> BookDetailState.Success?,
    private val updateSuccessState: ((BookDetailState.Success) -> BookDetailState.Success) -> Unit,
    private val supportsPaginatedChaptersAction: (CatalogLocal?) -> Boolean,
    private val getChapterPageCountAction: suspend (Book, CatalogLocal?) -> Int,
    private val getChapterPageAction: suspend (Book, CatalogLocal?, Int) -> ChapterPageResult,
    private val insertChaptersAction: suspend (List<Chapter>) -> Unit,
    private val updateChapterPageAction: suspend (Long, Int) -> Unit,
    private val onSnackBar: suspend (UiText) -> Unit,
) {

    internal fun mergeWithStoredChapters(
        incoming: List<Chapter>,
        storedChapters: List<Chapter>,
    ): List<Chapter> {
        val merged = mutableListOf<Chapter>()
        for (chapter in incoming) {
            val stored = storedChapters.firstOrNull { it.isSameChapter(chapter) }
            val candidate = if (stored != null) {
                stored.copy(
                    key = chapter.key,
                    name = chapter.name,
                    number = chapter.number,
                    dateUpload = chapter.dateUpload,
                    sourceOrder = chapter.sourceOrder,
                    translator = chapter.translator,
                    type = chapter.type,
                )
            } else {
                chapter
            }
            if (merged.none { it.isSameChapter(candidate) }) {
                merged.add(candidate)
            }
        }
        return merged
    }

    fun checkPaginationSupport() {
        val currentState = successStateProvider() ?: return
        val catalog = currentState.catalogSource

        val supportsPagination = supportsPaginatedChaptersAction(catalog)
        if (!supportsPagination) {
            updateSuccessState { it.copy(supportsPaginatedChapters = false) }
            return
        }

        scope.launch {
            try {
                val pageCount = getChapterPageCountAction(currentState.book, catalog)
                if (pageCount > 1) {
                    val savedPage = currentState.book.chapterPage.coerceIn(1, pageCount)
                    updateSuccessState {
                        it.copy(
                            supportsPaginatedChapters = true,
                            chapterTotalPages = pageCount,
                            chapterCurrentPage = savedPage,
                        )
                    }
                    val updatedState = successStateProvider()
                    if (updatedState != null && updatedState.chapters.isEmpty()) {
                        fetchChapterPage(savedPage)
                    }
                } else {
                    updateSuccessState {
                        it.copy(
                            supportsPaginatedChapters = false,
                            chapterTotalPages = 1,
                            chapterCurrentPage = 1,
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Error checking pagination support: ${e.message}" }
                updateSuccessState { it.copy(supportsPaginatedChapters = false) }
            }
        }
    }

    fun fetchChapterPage(page: Int) {
        val currentState = successStateProvider() ?: return
        if (!currentState.supportsPaginatedChapters) return
        if (page < 1 || page > currentState.chapterTotalPages) return
        if (currentState.isLoadingChapterPage) return

        updateSuccessState { it.copy(isLoadingChapterPage = true, chapterCurrentPage = page) }

        scope.launch {
            try {
                val result = getChapterPageAction(currentState.book, currentState.catalogSource, page)
                when (result) {
                    is ChapterPageResult.Success -> {
                        val stored = successStateProvider()?.chapters ?: currentState.chapters
                        val chaptersToSave = mergeWithStoredChapters(result.chapters, stored)
                        if (chaptersToSave.isNotEmpty()) {
                            insertChaptersAction(chaptersToSave)
                        }
                        updateChapterPageAction(currentState.book.id, result.currentPage)
                        updateSuccessState { state ->
                            state.copy(
                                chapterCurrentPage = result.currentPage,
                                chapterTotalPages = result.totalPages,
                                isLoadingChapterPage = false,
                            )
                        }
                    }
                    is ChapterPageResult.Error -> {
                        updateSuccessState { it.copy(isLoadingChapterPage = false) }
                        result.error?.let { onSnackBar(it) }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Error fetching chapter page $page: ${e.message}" }
                updateSuccessState { it.copy(isLoadingChapterPage = false) }
            }
        }
    }

    fun fetchNextChapterPage() {
        val currentState = successStateProvider() ?: return
        if (currentState.hasNextPage) {
            fetchChapterPage(currentState.chapterCurrentPage + 1)
        }
    }

    fun fetchPreviousChapterPage() {
        val currentState = successStateProvider() ?: return
        if (currentState.hasPreviousPage) {
            fetchChapterPage(currentState.chapterCurrentPage - 1)
        }
    }

    fun loadAllChapters() {
        val currentState = successStateProvider() ?: return
        if (!currentState.supportsPaginatedChapters) return
        if (currentState.isLoadingChapterPage) return

        updateSuccessState { it.copy(isLoadingChapterPage = true) }

        scope.launch {
            try {
                val chaptersToSave = mutableListOf<Chapter>()
                val totalPages = currentState.chapterTotalPages

                for (page in 1..totalPages) {
                    updateSuccessState { it.copy(chapterCurrentPage = page) }
                    val result = getChapterPageAction(currentState.book, currentState.catalogSource, page)
                    when (result) {
                        is ChapterPageResult.Success -> {
                            val stored = successStateProvider()?.chapters ?: currentState.chapters
                            for (chapter in mergeWithStoredChapters(result.chapters, stored)) {
                                if (chaptersToSave.none { it.isSameChapter(chapter) }) {
                                    chaptersToSave.add(chapter)
                                }
                            }
                        }
                        is ChapterPageResult.Error -> {
                            Log.warn { "Failed to load page $page: ${result.error}" }
                        }
                    }
                }

                if (chaptersToSave.isNotEmpty()) {
                    insertChaptersAction(chaptersToSave)
                }

                updateSuccessState { state ->
                    state.copy(
                        chapterCurrentPage = totalPages,
                        isLoadingChapterPage = false,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Error loading all chapters: ${e.message}" }
                updateSuccessState { it.copy(isLoadingChapterPage = false) }
            }
        }
    }
}
