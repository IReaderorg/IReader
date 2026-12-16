package ireader.presentation.ui.book.viewmodel

import ireader.core.log.Log
import ireader.core.source.model.CommandList
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.CatalogLocal
import ireader.domain.models.entities.Chapter
import ireader.domain.usecases.remote.RemoteUseCases
import ireader.domain.usecases.translate.TranslateBookMetadataUseCase
import ireader.domain.utils.extensions.withUIContext
import ireader.i18n.UiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

/**
 * Delegate managing remote book/chapter refresh jobs and auto-translation of fetched metadata
 * for [BookDetailViewModel].
 */
class BookDetailRemoteRefreshDelegate(
    private val scope: CoroutineScope,
    private val remoteUseCases: RemoteUseCases,
    private val translateBookMetadataUseCase: TranslateBookMetadataUseCase?,
    private val successStateProvider: () -> BookDetailState.Success?,
    private val chaptersProvider: () -> List<Chapter>,
    private val updateSuccessState: ((BookDetailState.Success) -> BookDetailState.Success) -> Unit,
    private val updateBookAction: suspend (Book) -> Unit,
    private val insertChaptersAction: suspend (List<Chapter>) -> Unit,
    private val onSnackBar: suspend (UiText) -> Unit,
) {
    private var getBookDetailJob: Job? = null
    private var getChapterDetailJob: Job? = null

    internal suspend fun translateBookMetadata(book: Book): Book {
        val useCase = translateBookMetadataUseCase ?: return book

        val translateNames = useCase.isAutoTranslateNamesEnabled()
        val translateDescriptions = useCase.isAutoTranslateDescriptionsEnabled()
        if (!translateNames && !translateDescriptions) return book

        var translatedTitle = book.title
        var translatedDescription = book.description

        try {
            if (translateNames && book.title.isNotBlank()) {
                translatedTitle = useCase.translateText(book.title)
            }
            if (translateDescriptions && book.description.isNotBlank()) {
                translatedDescription = useCase.translateText(book.description)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "BookDetailRemoteRefreshDelegate: Failed to translate book metadata: ${e.message}" }
        }

        return book.copy(
            title = translatedTitle,
            description = translatedDescription,
        )
    }

    suspend fun getRemoteBookDetail(book: Book, catalog: CatalogLocal?): Book {
        updateSuccessState { it.copy(isRefreshingBook = true) }
        getBookDetailJob?.cancel()
        val job = scope.async {
            var resolved = book
            remoteUseCases.getBookDetail(
                book = book,
                catalog = catalog,
                onError = { message ->
                    withUIContext { updateSuccessState { it.copy(isRefreshingBook = false) } }
                    message?.let { onSnackBar(it) }
                },
                onSuccess = { resultBook ->
                    withUIContext { updateSuccessState { it.copy(isRefreshingBook = false) } }
                    val translatedBook = translateBookMetadata(resultBook)
                    resolved = translatedBook
                    updateBookAction(translatedBook)
                },
            )
            resolved
        }
        getBookDetailJob = job
        return job.await()
    }

    suspend fun getRemoteChapterDetailSilent(book: Book, catalog: CatalogLocal?) {
        withUIContext { updateSuccessState { it.copy(isRefreshingChapters = true) } }
        getChapterDetailJob?.cancel()
        val job = scope.async {
            remoteUseCases.getRemoteChapters(
                book = book,
                catalog = catalog,
                onError = { message ->
                    withUIContext { updateSuccessState { it.copy(isRefreshingChapters = false) } }
                    message?.let { onSnackBar(it) }
                },
                onSuccess = { result ->
                    withUIContext { updateSuccessState { it.copy(isRefreshingChapters = false) } }
                    insertChaptersAction(result)
                },
                commands = emptyList(),
                oldChapters = chaptersProvider(),
            )
        }
        getChapterDetailJob = job
        job.await()
    }

    fun refreshBookFromSource(book: Book? = null, catalog: CatalogLocal? = null) {
        val currentState = successStateProvider()
        val targetBook = book ?: currentState?.book ?: return
        val targetCatalog = catalog ?: currentState?.catalogSource
        scope.launch { getRemoteBookDetail(targetBook, targetCatalog) }
    }

    suspend fun getRemoteChapterDetail(
        book: Book?,
        catalog: CatalogLocal?,
        commands: CommandList = emptyList(),
    ) {
        if (book == null) return
        if (successStateProvider() != null) {
            updateSuccessState { it.copy(isRefreshingChapters = true) }
        }

        getChapterDetailJob?.cancel()
        getChapterDetailJob = scope.launch {
            remoteUseCases.getRemoteChapters(
                book = book,
                catalog = catalog,
                onError = { message ->
                    message?.let { onSnackBar(it) }
                    withUIContext { updateSuccessState { it.copy(isRefreshingChapters = false) } }
                },
                onSuccess = { result ->
                    insertChaptersAction(result)
                    withUIContext { updateSuccessState { it.copy(isRefreshingChapters = false) } }
                },
                commands = commands,
                oldChapters = chaptersProvider(),
            )
        }
    }

    fun refreshChaptersFromSource(commands: CommandList = emptyList()) {
        val currentState = successStateProvider() ?: return
        scope.launch {
            getRemoteChapterDetail(currentState.book, currentState.catalogSource, commands)
        }
    }

    fun cancel() {
        getBookDetailJob?.cancel()
        getChapterDetailJob?.cancel()
    }
}
