package ireader.presentation.ui.book.viewmodel

import ireader.core.log.Log
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.CatalogLocal
import ireader.domain.models.entities.Recommendation
import ireader.domain.models.prefs.PreferenceValues
import ireader.domain.preferences.prefs.UiPreferences
import ireader.domain.usecases.remote.RemoteUseCases
import ireader.domain.utils.extensions.ioDispatcher
import ireader.i18n.LocalizeHelper
import ireader.i18n.asString
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Delegate managing similar-title recommendation discovery and navigation
 * for [BookDetailViewModel].
 */
class BookDetailRecommendationsDelegate(
    private val scope: CoroutineScope,
    private val uiPreferences: UiPreferences,
    private val remoteUseCases: RemoteUseCases,
    private val localizeHelper: LocalizeHelper,
    private val catalogLookup: (Long) -> CatalogLocal?,
    private val findBookByKey: suspend (String) -> Book?,
    private val findBookById: suspend (Long) -> Book?,
    private val insertBook: suspend (Book) -> Long,
    private val deleteBookById: suspend (Long) -> Unit,
    private val updateSuccessState: ((BookDetailState.Success) -> BookDetailState.Success) -> Unit,
    private val onEmitEvent: suspend (BookDetailEvent) -> Unit,
) {
    private var getRecommendationsJob: Job? = null

    fun loadSourceRecommendations(book: Book, catalog: CatalogLocal?) {
        if (!uiPreferences.showSimilarTitles().get()) return
        if (catalog == null) return

        getRecommendationsJob?.cancel()
        updateSuccessState { it.copy(isLoadingRecommendations = true) }
        getRecommendationsJob = scope.launch(ioDispatcher) {
            val sourceFilter = uiPreferences.similarTitlesSource().get()
            val matchMode = uiPreferences.similarTitlesMatchMode().get()
            val maxCount = uiPreferences.similarTitlesMaxCount().get()

            when (matchMode) {
                PreferenceValues.SimilarTitlesMatchMode.ByName -> {
                    searchSimilarByName(book, sourceFilter, maxCount)
                }
                // ponytail: no installed source overrides getRecommendations yet, so
                // ByGenre/ByCategory always return empty — fall back to name search
                // until sources ship native recommendation support.
                PreferenceValues.SimilarTitlesMatchMode.ByGenre,
                PreferenceValues.SimilarTitlesMatchMode.ByCategory -> {
                    remoteUseCases.getSourceRecommendations(
                        book = book,
                        catalog = catalog,
                        onError = { message ->
                            Log.error { "Failed to load similar titles: ${message?.toString() ?: "unknown"}" }
                            updateSuccessState { it.copy(isLoadingRecommendations = false) }
                        },
                        onSuccess = { recommendations ->
                            if (recommendations.isNotEmpty()) {
                                applyRecommendationLimit(recommendations)
                            } else {
                                Log.debug { "Source returned no native recommendations; falling back to title search" }
                                searchSimilarByName(book, sourceFilter, maxCount)
                            }
                        },
                    )
                }
            }
        }
    }

    private suspend fun searchSimilarByName(
        book: Book,
        sourceFilter: PreferenceValues.SimilarTitlesSource,
        maxCount: Int,
    ) {
        remoteUseCases.getSimilarBooksByTitle(
            book = book,
            onError = { message ->
                Log.error { "Failed to load similar books by name: ${message?.toString() ?: "unknown"}" }
                updateSuccessState { it.copy(isLoadingRecommendations = false) }
            },
            onSuccess = { recommendations ->
                applyRecommendationLimit(recommendations)
            },
            maxResults = maxCount,
            sourceFilter = sourceFilter,
        )
    }

    internal fun applyRecommendationLimit(recommendations: List<Recommendation>) {
        val maxCount = uiPreferences.similarTitlesMaxCount().get()
        val limited = if (maxCount <= 0 || recommendations.size <= maxCount) {
            recommendations.toImmutableList()
        } else {
            recommendations.take(maxCount).toImmutableList()
        }
        updateSuccessState { it.copy(sourceRecommendations = limited, isLoadingRecommendations = false) }
    }

    fun openRecommendation(recommendation: Recommendation) {
        val catalog = catalogLookup(recommendation.sourceId)
        if (catalog == null) {
            scope.launch { onEmitEvent(BookDetailEvent.ShowSnackbar("Source not available")) }
            return
        }

        val tempBook = Book(
            key = recommendation.key,
            title = recommendation.title,
            cover = recommendation.cover,
            sourceId = recommendation.sourceId,
        )

        scope.launch {
            try {
                val existingBook = findBookByKey(recommendation.key)
                val isNewBook = existingBook == null
                val savedBookId = existingBook?.id ?: insertBook(tempBook)
                val savedBook = findBookById(savedBookId) ?: tempBook

                remoteUseCases.getBookDetail(
                    book = savedBook,
                    catalog = catalog,
                    onError = { message ->
                        if (isNewBook && savedBookId > 0) {
                            scope.launch { deleteBookById(savedBookId) }
                        }
                        onEmitEvent(BookDetailEvent.ShowSnackbar(message?.asString(localizeHelper) ?: "Failed to load book"))
                    },
                    onSuccess = { book ->
                        onEmitEvent(BookDetailEvent.NavigateToBookDetail(book.id))
                    },
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onEmitEvent(BookDetailEvent.ShowSnackbar("Failed to open recommendation: ${e.message}"))
            }
        }
    }

    fun cancel() {
        getRecommendationsJob?.cancel()
    }
}
