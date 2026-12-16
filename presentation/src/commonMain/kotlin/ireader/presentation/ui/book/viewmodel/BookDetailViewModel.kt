package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import ireader.core.log.Log
import ireader.core.source.CatalogSource
import ireader.core.startup.ScreenProfiler
import ireader.core.source.Source
import ireader.core.source.model.Command
import ireader.core.source.model.CommandList
import ireader.core.util.IO
import ireader.domain.catalogs.CatalogStore
import ireader.domain.catalogs.interactor.GetLocalCatalog
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.CatalogLocal
import ireader.domain.models.entities.Chapter
import ireader.domain.models.entities.Recommendation
import ireader.domain.models.entities.isObsolete
import ireader.domain.models.entities.hasStaleSourceOrder
import ireader.domain.models.entities.isSameChapter
import ireader.domain.models.prefs.PreferenceValues
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.preferences.prefs.UiPreferences
import ireader.domain.services.book.BookCommand
import ireader.domain.services.book.BookController
import ireader.domain.services.bookdetail.BookDetailController
import ireader.domain.services.bookdetail.BookDetailCommand
import ireader.domain.services.bookdetail.BookDetailEvent as ControllerEvent
import ireader.domain.services.chapter.ChapterCommand
import ireader.domain.services.chapter.ChapterController
import ireader.domain.services.common.DownloadService
import ireader.domain.services.common.ServiceResult
import ireader.domain.services.common.TranslationService
import ireader.domain.services.common.TranslationQueueResult
import ireader.domain.services.common.TranslationProgress
import ireader.domain.services.common.TranslationStatus
import ireader.domain.services.common.ServiceState
import ireader.domain.services.platform.ClipboardService
import ireader.domain.services.platform.ShareService
import ireader.domain.usecases.book.BookDetailUseCases
import ireader.domain.usecases.book.BookUseCases
import ireader.domain.usecases.chapter.ChapterUseCases
import ireader.domain.usecases.epub.EpubCreator
import ireader.domain.usecases.prefetch.BookPrefetchService
import ireader.domain.usecases.source.CheckSourceAvailabilityUseCase
import ireader.domain.usecases.source.MigrateToSourceUseCase
import ireader.domain.usecases.sync.SyncUseCases
import ireader.domain.usecases.translate.TranslateBookMetadataUseCase
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.domain.utils.extensions.ioDispatcher
import ireader.domain.utils.extensions.withIOContext
import ireader.domain.utils.extensions.withUIContext
import ireader.i18n.LocalizeHelper
import ireader.i18n.UiText
import ireader.i18n.asString
import ireader.presentation.ui.book.components.ExportOptions
import ireader.presentation.ui.book.components.EpubExportProgress
import ireader.presentation.ui.book.helpers.PlatformHelper
import ireader.domain.utils.formatDecimal
import ireader.presentation.ui.core.viewmodel.BaseViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * BookDetailViewModel using sealed state pattern (Mihon architecture).
 * 
 * Refactored to use BookDetailUseCases aggregate to reduce constructor parameters.
 * Target: ≤12 constructor parameters (Requirements: 1.1, 1.4, 1.5)
 * 
 * Key optimizations:
 * - Single StateFlow for all UI state
 * - Immutable collections for Compose optimization
 * - Clear loading/success/error states
 * - Event-driven side effects via SharedFlow
 */
@Stable
class BookDetailViewModel(
    // Use case aggregate - groups 12 related use cases (Requirements: 1.1, 1.4, 1.5)
    private val bookDetailUseCases: BookDetailUseCases,
    private val getLocalCatalog: GetLocalCatalog,
    private val applicationScope: CoroutineScope,
    val createEpub: EpubCreator,
    val readerPreferences: ReaderPreferences,
    private val uiPreferences: UiPreferences,
    private val param: Param,
    private val checkSourceAvailabilityUseCase: CheckSourceAvailabilityUseCase,
    private val migrateToSourceUseCase: MigrateToSourceUseCase,
    private val catalogStore: CatalogStore,
    private val syncUseCases: SyncUseCases? = null,
    private val downloadService: DownloadService,
    private val bookUseCases: BookUseCases,
    private val chapterUseCases: ChapterUseCases,
    private val clipboardService: ClipboardService,
    private val shareService: ShareService,
    private val platformHelper: PlatformHelper,
    private val bookPrefetchService: BookPrefetchService? = null,
    private val translationService: TranslationService? = null,
    private val chapterController: ChapterController,
    private val bookController: BookController,
    private val bookDetailController: BookDetailController,
    private val localizeHelper: LocalizeHelper,
    private val trackingRepository: ireader.domain.data.repository.TrackingRepository? = null,
    private val translateBookMetadataUseCase: TranslateBookMetadataUseCase? = null,
    private val chapterRepository: ireader.domain.data.repository.ChapterRepository,
) : BaseViewModel() {
    
    // Convenience accessors for aggregate use cases (backward compatibility)
    private val localInsertUseCases get() = bookDetailUseCases.insertUseCases
    private val getChapterUseCase get() = bookDetailUseCases.getChapterUseCase
    private val getBookUseCases get() = bookDetailUseCases.getBookUseCases
    private val remoteUseCases get() = bookDetailUseCases.remoteUseCases
    private val deleteUseCase get() = bookDetailUseCases.deleteUseCase
    val historyUseCase get() = bookDetailUseCases.historyUseCase
    val exportNovelAsEpub get() = bookDetailUseCases.exportNovelAsEpub
    private val exportBookAsEpubUseCase get() = bookDetailUseCases.exportBookAsEpub
    private val getTranslatedChaptersByBookIdUseCase get() = bookDetailUseCases.getTranslatedChaptersByBookId
    val insertUseCases get() = bookDetailUseCases.insertUseCases

    data class Param(val bookId: Long?)

    /** Book whose chapter list settings are being edited. 0 falls back to global prefs. */
    private val bookId: Long get() = param.bookId ?: 0L

    // ==================== State Management ====================
    
    private val _state = MutableStateFlow<BookDetailState>(BookDetailState.Loading)
    val state: StateFlow<BookDetailState> = _state.asStateFlow()
    
    private val _events = MutableSharedFlow<BookDetailEvent>()
    val events = _events.asSharedFlow()
    
    // Jobs for cancellation
    private var subscriptionJob: Job? = null

    val chapterFilterDelegate = BookDetailChapterFilterDelegate(
        scope = scope,
        bookIdProvider = { bookId },
        readerPreferences = readerPreferences,
        getTranslationsMapAction = { getTranslatedChaptersByBookIdUseCase.getTranslationsMap(it) },
    )

    // Preferences - exposed for UI compatibility
    var filters get() = chapterFilterDelegate.filters
        set(_) {}
    var sorting get() = chapterFilterDelegate.sorting
        set(_) {}
    var layout by readerPreferences.showChapterNumberPreferences(bookId).asState()
    
    // Selection state - using SnapshotStateList for compatibility with existing UI
    var selection: SnapshotStateList<Long> = mutableStateListOf()
    val hasSelection: Boolean get() = selection.isNotEmpty()
    
    // Search state
    var searchMode by mutableStateOf(false)
    var query by mutableStateOf<String?>(null)
    
    // Delegates for chapter actions, EPUB export, mass translation, source switching,
    // chapter pagination, book actions & recommendations
    val chapterActionsDelegate = BookDetailChapterActionsDelegate(
        scope = scope,
        selection = selection,
        bookProvider = { book },
        chaptersProvider = { chapters },
        dispatchChapterCommand = { chapterController.dispatch(it) },
        deleteChaptersAction = { chapterUseCases.deleteChapters(it) },
        clearChapterContentAction = { chapterRepository.clearChapterContent(it) },
        queueChaptersDownload = { downloadService.queueChapters(it) },
        queueBooksDownload = { downloadService.queueBooks(it) },
        findHistoriesByBookId = { historyUseCase.findHistoriesByBookId(it) },
        onMessage = { emitEvent(BookDetailEvent.ShowSnackbar(it)) },
        onSnackBar = { showSnackBar(it) },
    )

    val epubExportDelegate = BookDetailEpubExportDelegate(
        scope = scope,
        bookProvider = { book },
        chaptersProvider = { chapters },
        getTranslatedChapters = { getTranslatedChaptersByBookIdUseCase(it) },
        createExportUri = { title, author -> platformHelper.createEpubExportUri(title, author) },
        exportBookAsEpub = { bookId, uri, opts, onProgress ->
            exportBookAsEpubUseCase(bookId = bookId, outputUri = uri, options = opts, onProgress = onProgress)
        },
        onMessage = { emitEvent(BookDetailEvent.ShowSnackbar(it)) },
    )

    val massTranslationDelegate = BookDetailMassTranslationDelegate(
        scope = scope,
        selection = selection,
        bookProvider = { book },
        readerPreferences = readerPreferences,
        translationService = translationService,
        onMessage = { emitEvent(BookDetailEvent.ShowSnackbar(it)) },
    )

    val sourceSwitchingDelegate = BookDetailSourceSwitchingDelegate(
        scope = scope,
        bookProvider = { book },
        catalogsProvider = { catalogStore.catalogs },
        catalogLookup = { catalogStore.get(it) },
        checkSourceAvailabilityAction = { checkSourceAvailabilityUseCase(it) },
        migrateToSourceAction = { bookId, targetSourceId, flags ->
            migrateToSourceUseCase(bookId, targetSourceId, flags)
        },
        onCheckPaginationSupport = { checkPaginationSupport() },
        onSnackBar = { showSnackBar(it) },
    )

    val paginationDelegate = BookDetailPaginationDelegate(
        scope = scope,
        successStateProvider = { _state.value as? BookDetailState.Success },
        updateSuccessState = { updateSuccessState(it) },
        supportsPaginatedChaptersAction = { remoteUseCases.getRemoteChapters.supportsPaginatedChapters(it) },
        getChapterPageCountAction = { b, cat -> remoteUseCases.getRemoteChapters.getChapterPageCount(b, cat) },
        getChapterPageAction = { b, cat, page -> remoteUseCases.getRemoteChapters.getChapterPage(book = b, catalog = cat, page = page) },
        insertChaptersAction = { localInsertUseCases.insertChapters(it) },
        updateChapterPageAction = { id, page -> bookUseCases.updateChapterPage(id, page) },
        onSnackBar = { showSnackBar(it) },
    )

    val bookActionsDelegate = BookDetailBookActionsDelegate(
        scope = scope,
        applicationScope = applicationScope,
        bookProvider = { book },
        updateSuccessState = { updateSuccessState(it) },
        getAvailableCategoriesAction = { bookUseCases.addToLibrary.getAvailableCategories() },
        addToLibraryWithCategoriesAction = { b, catIds -> bookUseCases.addToLibrary.awaitWithCategoriesFromBook(b, catIds) },
        getBookByIdAction = { bookUseCases.getBookById(it) },
        syncBookToRemoteAction = syncUseCases?.let { s -> { b -> s.syncBookToRemote(b) } },
        dispatchBookCommand = { bookController.dispatch(it) },
        removeFromLibraryAction = { b ->
            syncUseCases?.toggleBookInLibrary?.invoke(b) ?: deleteUseCase.unFavoriteBook(listOf(b.id))
        },
        updateArchiveStatusAction = { id, archived -> bookUseCases.updateArchiveStatus(id, isArchived = archived) },
        shareTextAction = { text, title -> shareService.shareText(text, title) },
        copyTextAction = { text, label -> clipboardService.copyText(text, label) },
        copyImageToCustomCoverAction = { uri, id -> platformHelper.copyImageToCustomCover(uri, id) },
        updateBookAction = { localInsertUseCases.updateBook.update(it) },
        onMessage = { emitEvent(BookDetailEvent.ShowSnackbar(it)) },
        onSnackBar = { showSnackBar(it) },
    )

    val recommendationsDelegate = BookDetailRecommendationsDelegate(
        scope = scope,
        uiPreferences = uiPreferences,
        remoteUseCases = remoteUseCases,
        localizeHelper = localizeHelper,
        catalogLookup = { getLocalCatalog.get(it) },
        findBookByKey = { getBookUseCases.findBookByKey(it) },
        findBookById = { getBookUseCases.findBookById(it) },
        insertBook = { localInsertUseCases.insertBook(it) },
        deleteBookById = { deleteUseCase.deleteBookById(it) },
        updateSuccessState = { updateSuccessState(it) },
        onEmitEvent = { _events.emit(it) },
    )

    val remoteRefreshDelegate = BookDetailRemoteRefreshDelegate(
        scope = scope,
        remoteUseCases = remoteUseCases,
        translateBookMetadataUseCase = translateBookMetadataUseCase,
        successStateProvider = { _state.value as? BookDetailState.Success },
        chaptersProvider = { chapters },
        updateSuccessState = { updateSuccessState(it) },
        updateBookAction = { localInsertUseCases.updateBook.update(it) },
        insertChaptersAction = { localInsertUseCases.insertChapters(it) },
        onSnackBar = { showSnackBar(it) },
    )

    // Mass Translation State (forwarded to massTranslationDelegate)
    var showTranslationOptionsDialog by massTranslationDelegate::showTranslationOptionsDialog
    var showTranslationWarningDialog by massTranslationDelegate::showTranslationWarningDialog
    var showTranslationProgressDialog by massTranslationDelegate::showTranslationProgressDialog
    var translationWarningChapterCount by massTranslationDelegate::translationWarningChapterCount
    var translationWarningEstimatedTime by massTranslationDelegate::translationWarningEstimatedTime
    var translationWarningEngineName by massTranslationDelegate::translationWarningEngineName
    var selectedTranslationEngineId by massTranslationDelegate::selectedTranslationEngineId
    var translationSourceLanguage by massTranslationDelegate::translationSourceLanguage
    var translationTargetLanguage by massTranslationDelegate::translationTargetLanguage

    // Dialog states
    var showDialog by mutableStateOf(false)
    var showMigrationDialog by sourceSwitchingDelegate::showMigrationDialog
    var showEpubExportDialog by epubExportDelegate::showEpubExportDialog
    var showImagePickerDialog by bookActionsDelegate::showImagePickerDialog
    var showCategorySelectionDialog by bookActionsDelegate::showCategorySelectionDialog
    var showCoverPreviewDialog by bookActionsDelegate::showCoverPreviewDialog
    val availableCategories: StateFlow<List<ireader.domain.models.entities.CategoryWithCount>>
        get() = bookActionsDelegate.availableCategories
    var showChapterRangeDownloadDialog: Boolean
        get() = chapterActionsDelegate.showChapterRangeDownloadDialog
        set(value) { chapterActionsDelegate.showChapterRangeDownloadDialog = value }
    var availableMigrationSources by sourceSwitchingDelegate::availableMigrationSources
    
    // Chapter range download state
    val chapterRangeStart: String get() = chapterActionsDelegate.chapterRangeStart
    val chapterRangeEnd: String get() = chapterActionsDelegate.chapterRangeEnd
    
    // Download next chapters state
    var showDownloadNextChaptersDialog: Boolean
        get() = chapterActionsDelegate.showDownloadNextChaptersDialog
        set(value) { chapterActionsDelegate.showDownloadNextChaptersDialog = value }
    val downloadNextStartChapter: String get() = chapterActionsDelegate.downloadNextStartChapter
    val downloadNextChapterCount: String get() = chapterActionsDelegate.downloadNextChapterCount
    
    // Translation export state
    val hasTranslationsForExport: Boolean get() = epubExportDelegate.hasTranslationsForExport
    val translationExportTargetLanguage: String get() = epubExportDelegate.translationExportTargetLanguage
    
    // Chapter translations map - maps chapter ID to whether it has translation
    val chapterTranslationsMap: Map<Long, Boolean> get() = chapterFilterDelegate.chapterTranslationsMap
    
    // EPUB export progress state
    val epubExportProgress: StateFlow<EpubExportProgress> get() = epubExportDelegate.epubExportProgress
    
    // Source switching state
    val sourceSwitchingState: SourceSwitchingState get() = sourceSwitchingDelegate.sourceSwitchingState
    
    // Scroll state persistence
    val savedScrollIndex: Int get() = chapterFilterDelegate.savedScrollIndex
    val savedScrollOffset: Int get() = chapterFilterDelegate.savedScrollOffset
    
    // Derived state from sealed state
    val book: Book? get() = (_state.value as? BookDetailState.Success)?.book
    val chapters: List<Chapter> get() = (_state.value as? BookDetailState.Success)?.chapters ?: emptyList()
    val source: Source? get() = (_state.value as? BookDetailState.Success)?.source
    val catalogSource: CatalogLocal? get() = (_state.value as? BookDetailState.Success)?.catalogSource
    val lastRead: Long? get() = (_state.value as? BookDetailState.Success)?.lastReadChapterId
    val detailIsLoading: Boolean get() = _state.value is BookDetailState.Loading || 
        (_state.value as? BookDetailState.Success)?.isRefreshingBook == true
    val chapterIsLoading: Boolean get() = (_state.value as? BookDetailState.Success)?.isRefreshingChapters == true
    val expandedSummary: Boolean get() = (_state.value as? BookDetailState.Success)?.isSummaryExpanded == true
    val modifiedCommands: List<Command<*>> get() = (_state.value as? BookDetailState.Success)?.modifiedCommands ?: emptyList()
    
    // Chapter pagination derived state
    val chapterCurrentPage: Int get() = (_state.value as? BookDetailState.Success)?.chapterCurrentPage ?: 1
    val chapterTotalPages: Int get() = (_state.value as? BookDetailState.Success)?.chapterTotalPages ?: 1
    val isLoadingChapterPage: Boolean get() = (_state.value as? BookDetailState.Success)?.isLoadingChapterPage ?: false
    val supportsPaginatedChapters: Boolean get() = (_state.value as? BookDetailState.Success)?.supportsPaginatedChapters ?: false
    val isPaginated: Boolean get() = (_state.value as? BookDetailState.Success)?.isPaginated ?: false
    val hasNextPage: Boolean get() = (_state.value as? BookDetailState.Success)?.hasNextPage ?: false
    val hasPreviousPage: Boolean get() = (_state.value as? BookDetailState.Success)?.hasPreviousPage ?: false
    
    // Current chapter index for "Download Next" feature (defaults to 0 since BookDetailState doesn't track this)
    val currentChapterIndex: Int get() = 0
    
    // Track if ViewModel has been initialized
    private var isInitialized = false

    init {
        val bookId = param.bookId
        if (bookId != null) {
            // Start screen profiling for performance benchmarking
            ScreenProfiler.startScreen("BookDetail_$bookId")
            ScreenProfiler.mark("BookDetail_$bookId", "vm_init_start")
            
            // OPTIMIZATION: Show Success state immediately with empty book - no shimmer needed
            _state.value = BookDetailState.Success.empty(bookId = bookId)
            initializeBook(bookId)
            
            // Load chapter translations in background
            loadChapterTranslations(bookId)
            
            // Subscribe to ChapterController state for selection sync (Requirements: 9.1, 9.4, 9.5)
            subscribeToChapterControllerState()
            
            // Subscribe to BookController state for book data sync (Requirements: 4.3)
            subscribeToBookControllerState()
            
            // Subscribe to BookDetailController state and events (Requirements: 3.1, 3.3, 3.4, 3.5)
            subscribeToBookDetailControllerState()
            subscribeToBookDetailControllerEvents()
            
            // Load book via BookController (SSOT pattern)
            bookController.dispatch(BookCommand.LoadBook(bookId))
            
            // Also load via BookDetailController for SSOT pattern (Requirements: 3.1)
            bookDetailController.dispatch(BookDetailCommand.LoadBook(bookId))
            
            isInitialized = true
        } else {
            _state.value = BookDetailState.Error("Invalid book ID")
            scope.launch {
                _events.emit(BookDetailEvent.ShowSnackbar("Something is wrong with this book"))
            }
        }
    }
    
    /**
     * Called when the screen becomes visible again (e.g., navigating back to it).
     * Ensures the subscription is active and data is fresh.
     * This is needed because the ViewModel is cached and reused across navigation.
     */
    fun onScreenResumed() {
        val bookId = param.bookId ?: return
        
        // Check if subscription is still active by checking if subscriptionJob is active
        val needsResubscription = subscriptionJob?.isActive != true
        val isInErrorState = _state.value is BookDetailState.Error
        val isEmptySuccessState = (_state.value as? BookDetailState.Success)?.let { 
            it.book.title == "Untitled" && it.chapters.isEmpty() 
        } ?: false
        
        if (needsResubscription || isInErrorState || isEmptySuccessState) {
            // Reset to loading state if in error or empty
            if (isInErrorState || isEmptySuccessState) {
                _state.value = BookDetailState.Success.empty(bookId = bookId)
            }
            
            // Re-initialize the book data
            initializeBook(bookId)
            
            // Reload via controllers
            bookController.dispatch(BookCommand.LoadBook(bookId))
            bookDetailController.dispatch(BookDetailCommand.LoadBook(bookId))
        }
    }
    
    /**
     * Subscribe to ChapterController state for selection synchronization.
     * This keeps the local selection state in sync with ChapterController.
     * Requirements: 9.1, 9.4, 9.5
     */
    private fun subscribeToChapterControllerState() {
        chapterController.state
            .onEach { chapterState ->
                // Sync selection state from ChapterController
                val controllerSelection = chapterState.selectedChapterIds
                if (selection.toSet() != controllerSelection) {
                    selection.clear()
                    selection.addAll(controllerSelection)
                }
            }
            .launchIn(scope)
    }
    
    /**
     * Subscribe to BookController state for book data synchronization.
     * This keeps the local state in sync with BookController (SSOT pattern).
     * Requirements: 4.3
     */
    private fun subscribeToBookControllerState() {
        bookController.state
            .onEach { bookState ->
                // Sync book-level data from BookController
                // This provides additional book state like reading progress, categories, etc.
                // The main book data is still loaded via the existing subscription mechanism
                // but BookController provides the SSOT for book operations
            }
            .launchIn(scope)
    }
    
    /**
     * Subscribe to BookDetailController state for book detail-specific state.
     * This provides SSOT for chapter selection, filtering, and sorting.
     * Requirements: 3.1, 3.3, 3.4, 3.5
     */
    private fun subscribeToBookDetailControllerState() {
        bookDetailController.state
            .onEach { controllerState ->
                // Sync filter and sort state from BookDetailController
                // The BookDetailController provides additional state management
                // for chapter filtering, sorting, and selection that complements
                // the existing ChapterController
            }
            .launchIn(scope)
    }
    
    /**
     * Subscribe to BookDetailController events for one-time occurrences.
     * Requirements: 3.4, 4.2, 4.3
     */
    private fun subscribeToBookDetailControllerEvents() {
        bookDetailController.events
            .onEach { event ->
                when (event) {
                    is ControllerEvent.Error -> {
                        Log.error { "BookDetailController error: ${event.error.toUserMessage()}" }
                        emitEvent(BookDetailEvent.ShowSnackbar(event.error.toUserMessage()))
                    }
                    is ControllerEvent.BookLoaded -> {
                        // Book loaded event handled
                    }
                    is ControllerEvent.ChaptersLoaded -> {
                        // Chapters loaded event handled
                    }
                    is ControllerEvent.NavigateToReader -> {
                        emitEvent(BookDetailEvent.NavigateToReader(event.bookId, event.chapterId))
                    }
                    is ControllerEvent.NavigateToWebView -> {
                        // Handle web view navigation if needed
                    }
                    is ControllerEvent.NavigateBack -> {
                        emitEvent(BookDetailEvent.NavigateBack)
                    }
                    is ControllerEvent.BookRefreshed -> {
                        // Book refreshed event handled
                    }
                    is ControllerEvent.ChaptersRefreshed -> {
                        // Chapters refreshed event handled
                    }
                    is ControllerEvent.SelectionChanged -> {
                        // Selection changed event handled
                    }
                    is ControllerEvent.ShowSnackbar -> {
                        emitEvent(BookDetailEvent.ShowSnackbar(event.message))
                    }
                    else -> {
                        Log.warn { "Unhandled BookDetailController event: $event" }
                    }
                }
            }
            .launchIn(scope)
    }

    // ==================== Initialization ====================
    
    private fun initializeBook(bookId: Long) {
        val screenTag = "BookDetail_$bookId"
        // OPTIMIZATION: Use immediate dispatcher for first frame
        // This ensures the book data is shown as fast as possible
        scope.launch(kotlinx.coroutines.Dispatchers.Main.immediate) {
            try {
                ScreenProfiler.mark(screenTag, "coroutine_started")
                
                // OPTIMIZATION: Check prefetch cache first for instant display
                val prefetchedData = bookPrefetchService?.getPrefetchedData(bookId)
                
                if (prefetchedData != null) {
                    // Use prefetched data for instant display
                    ScreenProfiler.mark(screenTag, "prefetch_cache_hit")
                    // Don't translate here - book should already have translated data from when it was saved
                    val book = prefetchedData.book
                    val chapters = prefetchedData.chapters
                    val lastReadChapterId = prefetchedData.lastReadChapterId
                    
                    // Get catalog source (fast, usually cached)
                    val catalogSource = try {
                        getLocalCatalog.get(book.sourceId)
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.error("Failed to get catalog for source ${book.sourceId}", e)
                        null
                    }
                    ScreenProfiler.mark(screenTag, "catalog_source_loaded")
                    
                    val source = catalogSource?.source
                    val commands = try {
                        if (source is CatalogSource) {
                            source.getCommands().toImmutableList()
                        } else persistentListOf()
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        persistentListOf()
                    }
                    
                    // Check if source supports pagination (will verify page count in background)
                    val supportsPagination = source?.supportsPaginatedChapters() ?: false
                    
                    // Determine if remote fetch will be needed
                    val needsRemoteFetch = (book.lastUpdate < 1L || chapters.isEmpty() || chapters.hasStaleSourceOrder()) && catalogSource?.source != null
                    
                    // Set initial state immediately from prefetch cache
                    // Keep refreshing indicators if remote fetch will be triggered
                    // Note: supportsPaginatedChapters stays false until we confirm page count > 1
                    val initialState = BookDetailState.Success(
                        book = book,
                        chapters = chapters.toImmutableList(),
                        source = source,
                        catalogSource = catalogSource,
                        lastReadChapterId = lastReadChapterId,
                        commands = commands,
                        modifiedCommands = commands,
                        isRefreshingBook = needsRemoteFetch && book.lastUpdate < 1L,
                        isRefreshingChapters = needsRemoteFetch,
                    )
                    _state.value = initialState
                    ScreenProfiler.mark(screenTag, "state_set_from_prefetch")
                    ScreenProfiler.finishScreen(screenTag)
                    
                    // Subscribe for updates in background
                    subscribeToBookAndChapters(bookId, catalogSource)
                    
                    // If source supports pagination, check page count in background
                    // This will set supportsPaginatedChapters=true only if pageCount > 1
                    if (supportsPagination) {
                        scope.launch(ioDispatcher) {
                            checkPaginationSupport()
                        }
                    }
                    
                    // Trigger remote fetch if book needs updating or has no chapters
                    if (needsRemoteFetch) {
                        scope.launch(ioDispatcher) {
                            if (book.lastUpdate < 1L) {
                                getRemoteBookDetailSilent(book, catalogSource)
                            }
                            getRemoteChapterDetailSilent(book, catalogSource)
                        }
                    }
                    
                    // Check source availability in background
                    scope.launch(ioDispatcher) {
                        checkSourceAvailability(bookId)
                    }
                    
                    // Load source recommendations in background
                    scope.launch(ioDispatcher) {
                        loadSourceRecommendations(book, catalogSource)
                    }
                    
                    return@launch
                }
                
                // No prefetch data - load from database
                ScreenProfiler.mark(screenTag, "prefetch_cache_miss")
                // First, try to get the book directly for immediate display
                // Use withContext(IO) only for the actual DB call
                // Don't translate here - book should already have translated data from when it was saved
                val book = withIOContext { getBookUseCases.findBookById(bookId) }
                ScreenProfiler.mark(screenTag, "book_loaded_from_db")
                val sourceId = book?.sourceId
                
                // OPTIMIZATION: Update Success state with book info immediately
                if (book != null) {
                    _state.value = BookDetailState.Success(
                        book = book,
                        chapters = persistentListOf(),
                        source = null,
                        catalogSource = null,
                        isRefreshingBook = true,
                        isRefreshingChapters = true,
                    )
                    ScreenProfiler.mark(screenTag, "success_state_with_book")
                }
                
                // Get catalog source in parallel with chapters if possible
                val catalogSourceDeferred = if (sourceId != null) {
                    scope.async(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            getLocalCatalog.get(sourceId)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.error("Failed to get catalog for source $sourceId", e)
                            null
                        }
                    }
                } else null
                
                // If book exists, immediately show it (don't wait for subscription)
                if (book != null) {
                    // Parallel fetch of chapters and history for faster initial display
                    val chaptersDeferred = scope.async(kotlinx.coroutines.Dispatchers.IO) {
                        getChapterUseCase.findChaptersByBookId(bookId)
                    }
                    val historyDeferred = scope.async(kotlinx.coroutines.Dispatchers.IO) {
                        historyUseCase.findHistoryByBookId(bookId)
                    }
                    
                    val catalogSource = catalogSourceDeferred?.await()
                    ScreenProfiler.mark(screenTag, "catalog_source_loaded")
                    val chapters = chaptersDeferred.await()
                    ScreenProfiler.mark(screenTag, "chapters_loaded_from_db")
                    val history = historyDeferred.await()
                    ScreenProfiler.mark(screenTag, "history_loaded")
                    
                    val source = catalogSource?.source
                    val commands = try {
                        if (source is CatalogSource) {
                            source.getCommands().toImmutableList()
                        } else persistentListOf()
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        persistentListOf()
                    }
                    
                    // Check if source supports pagination (will verify page count in background)
                    val supportsPagination = source?.supportsPaginatedChapters() ?: false
                    
                    // Trigger initial fetch if book needs updating (AFTER subscribing)
                    // Fetch remote data if:
                    // 1. Book has never been updated (lastUpdate < 1L), OR
                    // 2. Book has no chapters yet, OR
                    // 3. Stored chapters tie on sourceOrder (legacy downloaded rows)
                    // This runs in background and won't block UI
                    val needsRemoteFetch = (book.lastUpdate < 1L || chapters.isEmpty() || chapters.hasStaleSourceOrder()) && catalogSource?.source != null
                    
                    // Set initial state immediately - this triggers UI update
                    // Keep refreshing indicators if remote fetch will be triggered
                    // Note: supportsPaginatedChapters stays false until we confirm page count > 1
                    val initialState = BookDetailState.Success(
                        book = book,
                        chapters = chapters.toImmutableList(),
                        source = source,
                        catalogSource = catalogSource,
                        lastReadChapterId = history?.chapterId,
                        commands = commands,
                        modifiedCommands = commands,
                        isRefreshingBook = needsRemoteFetch && book.lastUpdate < 1L,
                        isRefreshingChapters = needsRemoteFetch,
                    )
                    _state.value = initialState
                    ScreenProfiler.mark(screenTag, "state_set_success")
                    ScreenProfiler.finishScreen(screenTag)
                    
                    // Subscribe for updates AFTER initial state is set
                    // This runs in background and won't block UI
                    subscribeToBookAndChapters(bookId, catalogSource)
                    
                    // If source supports pagination, check page count in background
                    // This will set supportsPaginatedChapters=true only if pageCount > 1
                    if (supportsPagination) {
                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            checkPaginationSupport()
                        }
                    }
                    
                    if (needsRemoteFetch) {
                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            // Fetch book details if never updated
                            if (book.lastUpdate < 1L) {
                                getRemoteBookDetailSilent(book, catalogSource)
                            }
                            // Always fetch chapters if empty or book never updated
                            getRemoteChapterDetailSilent(book, catalogSource)
                        }
                    }
                } else {
                    // Book not found - subscribe and wait
                    val catalogSource = catalogSourceDeferred?.await()
                    subscribeToBookAndChapters(bookId, catalogSource)
                }
                
                // Check source availability in background
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    checkSourceAvailability(bookId)
                }
                
                // Load source recommendations in background
                if (book != null) {
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        loadSourceRecommendations(book, catalogSourceDeferred?.await())
                    }
                }
                
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Error initializing book", e)
                _state.value = BookDetailState.Error(e.message ?: "Failed to load book")
            }
        }
    }
    
    // Fetch functions for initial load (delegated to BookDetailRemoteRefreshDelegate)
    private suspend fun getRemoteBookDetailSilent(book: Book, catalog: CatalogLocal?) =
        remoteRefreshDelegate.getRemoteBookDetailSilent(book, catalog)

    private suspend fun getRemoteChapterDetailSilent(book: Book, catalog: CatalogLocal?) =
        remoteRefreshDelegate.getRemoteChapterDetailSilent(book, catalog)
    
    private fun loadSourceRecommendations(book: Book, catalog: CatalogLocal?) =
        recommendationsDelegate.loadSourceRecommendations(book, catalog)
    
    private fun subscribeToBookAndChapters(bookId: Long, initialCatalog: CatalogLocal?) {
        // Cancel previous subscription if any
        subscriptionJob?.cancel()
        
        // Track if we've ever received a valid book
        var hasReceivedBook = false
        // Track number of null emissions for timeout
        var nullEmissionCount = 0
        val maxNullEmissions = 10 // After ~10 emissions without book, show error
        
        subscriptionJob = combine(
            getBookUseCases.subscribeBookById(bookId),
            getChapterUseCase.subscribeChaptersByBookId(bookId),
            historyUseCase.subscribeHistoryByBookId(bookId),
        ) { book, chapters, history ->
            if (book != null) {
                hasReceivedBook = true
                nullEmissionCount = 0 // Reset counter
                
                // Don't translate here - book should already have translated data from when it was saved
                
                // Safely get catalog and source - extension might not be installed
                val (catalog, source) = try {
                    val cat = getLocalCatalog.get(book.sourceId) ?: initialCatalog
                    cat to cat?.source
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error("Failed to load catalog for source ${book.sourceId}", e)
                    initialCatalog to initialCatalog?.source
                }
                
                val commands = try {
                    if (source is CatalogSource) {
                        source.getCommands().toImmutableList()
                    } else persistentListOf()
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error("Failed to get commands from source", e)
                    persistentListOf()
                }
                
                // Preserve refreshing state from current state
                val currentState = _state.value as? BookDetailState.Success
                
                BookDetailState.Success(
                    book = book,
                    chapters = chapters.toImmutableList(),
                    source = source,
                    catalogSource = catalog,
                    lastReadChapterId = history?.chapterId,
                    commands = commands,
                    modifiedCommands = currentState?.modifiedCommands ?: commands,
                    sourceRecommendations = currentState?.sourceRecommendations ?: persistentListOf(),
                    // Preserve UI state
                    isRefreshingBook = currentState?.isRefreshingBook ?: false,
                    isRefreshingChapters = currentState?.isRefreshingChapters ?: false,
                    isSummaryExpanded = currentState?.isSummaryExpanded ?: false,
                    selectedChapterIds = currentState?.selectedChapterIds ?: persistentSetOf(),
                    searchQuery = currentState?.searchQuery,
                    isSearchMode = currentState?.isSearchMode ?: false,
                    // Preserve pagination state
                    supportsPaginatedChapters = currentState?.supportsPaginatedChapters ?: false,
                    chapterCurrentPage = currentState?.chapterCurrentPage ?: 1,
                    chapterTotalPages = currentState?.chapterTotalPages ?: 1,
                    isLoadingChapterPage = currentState?.isLoadingChapterPage ?: false,
                )
            } else if (hasReceivedBook) {
                // Book was deleted after we had it - show error
                BookDetailState.Error("Book not found")
            } else {
                // Book not found yet - might be race condition
                nullEmissionCount++
                if (nullEmissionCount >= maxNullEmissions) {
                    // Timeout - book was never found, show error
                    Log.error { "BookDetailViewModel: Timeout waiting for book $bookId after $nullEmissionCount emissions" }
                    BookDetailState.Error("Book not found in database")
                } else {
                    // Still waiting - return null to filter out
                    null
                }
            }
        }
        .filterNotNull() // Filter out null emissions while waiting for book
        .distinctUntilChanged()
        .catch { e ->
            Log.error("Error subscribing to book data", e)
            _state.value = BookDetailState.Error(e.message ?: "Unknown error")
        }
        .onEach { newState ->
            _state.value = newState
        }
        .launchIn(scope)
    }

    // ==================== State Update Helpers ====================
    
    private inline fun updateSuccessState(
        crossinline update: (BookDetailState.Success) -> BookDetailState.Success
    ) {
        _state.update { current ->
            when (current) {
                is BookDetailState.Loading -> current
                is BookDetailState.Success -> update(current)
                is BookDetailState.Error -> current
            }
        }
    }
    
    private fun emitEvent(event: BookDetailEvent) {
        scope.launch { _events.emit(event) }
    }

    // ==================== Book Metadata Translation (delegated) ====================

    private suspend fun translateBookMetadata(book: Book): Book =
        remoteRefreshDelegate.translateBookMetadata(book)

    // ==================== Chapter Translations, Scroll & Preferences (delegated) ====================

    private fun loadChapterTranslations(bookId: Long) = chapterFilterDelegate.loadChapterTranslations(bookId)
    fun saveScrollPosition(index: Int, offset: Int) = chapterFilterDelegate.saveScrollPosition(index, offset)
    fun resetScrollPosition() = chapterFilterDelegate.resetScrollPosition()
    fun toggleFilter(type: ChaptersFilters.Type) = chapterFilterDelegate.toggleFilter(type)
    fun toggleSort(type: ChapterSort.Type) = chapterFilterDelegate.toggleSort(type)
    
    // ==================== Summary & Recommendations ====================
    
    var expandedSummaryState by mutableStateOf(false)
    
    fun toggleSummaryExpansion() {
        expandedSummaryState = !expandedSummaryState
        updateSuccessState { it.copy(isSummaryExpanded = expandedSummaryState) }
    }

    fun openRecommendation(recommendation: Recommendation) = recommendationsDelegate.openRecommendation(recommendation)

    // ==================== Library Actions (delegated to BookDetailBookActionsDelegate) ====================

    fun toggleInLibrary(book: Book) = bookActionsDelegate.toggleInLibrary(book)
    fun confirmCategorySelection(selectedCategoryIds: Set<Long>) = bookActionsDelegate.confirmCategorySelection(selectedCategoryIds)
    fun dismissCategorySelection() = bookActionsDelegate.dismissCategorySelection()

    // ==================== Remote Data Fetching (delegated to BookDetailRemoteRefreshDelegate) ====================

    suspend fun getRemoteBookDetail(book: Book?, catalog: CatalogLocal?) =
        remoteRefreshDelegate.getRemoteBookDetail(book, catalog)

    fun refreshBookFromSource(book: Book? = null, catalog: CatalogLocal? = null) =
        remoteRefreshDelegate.refreshBookFromSource(book, catalog)

    suspend fun getRemoteChapterDetail(
        book: Book?,
        catalog: CatalogLocal?,
        commands: CommandList = emptyList(),
    ) = remoteRefreshDelegate.getRemoteChapterDetail(book, catalog, commands)

    fun refreshChaptersFromSource(commands: CommandList = emptyList()) =
        remoteRefreshDelegate.refreshChaptersFromSource(commands)
    
    // ==================== Chapter Pagination (delegated to BookDetailPaginationDelegate) ====================

    fun checkPaginationSupport() = paginationDelegate.checkPaginationSupport()
    fun fetchChapterPage(page: Int) = paginationDelegate.fetchChapterPage(page)
    fun fetchNextChapterPage() = paginationDelegate.fetchNextChapterPage()
    fun fetchPreviousChapterPage() = paginationDelegate.fetchPreviousChapterPage()
    fun loadChapterPage(page: Int) = paginationDelegate.fetchChapterPage(page)
    fun nextChapterPage() = paginationDelegate.fetchNextChapterPage()
    fun previousChapterPage() = paginationDelegate.fetchPreviousChapterPage()
    fun loadAllChapters() = paginationDelegate.loadAllChapters()

    // ==================== Chapter Selection, Actions & Downloads (delegated) ====================

    fun toggleSelection(book: Book) {
        // Book selection placeholder; chapter selection is used here.
    }

    fun selectBetween() = chapterActionsDelegate.selectBetween()
    fun selectAllChapters() = chapterActionsDelegate.selectAllChapters()
    fun invertSelection() = chapterActionsDelegate.invertSelection()
    fun clearSelection() = chapterActionsDelegate.clearSelection()
    fun toggleChapterSelection(chapterId: Long) = chapterActionsDelegate.toggleChapterSelection(chapterId)

    fun deleteChapters(chapters: List<Chapter>) = chapterActionsDelegate.deleteChapters(chapters)
    fun deleteChapterContent(chapters: List<Chapter>) = chapterActionsDelegate.deleteChapterContent(chapters)

    fun downloadChapters() = chapterActionsDelegate.downloadChapters()
    fun startDownloadService(book: Book) = chapterActionsDelegate.startDownloadService(book)
    fun downloadUnreadChapters() = chapterActionsDelegate.downloadUnreadChapters()
    fun downloadUndownloadedChapters() = chapterActionsDelegate.downloadUndownloadedChapters()

    fun showChapterRangeDownloadDialog() = chapterActionsDelegate.showChapterRangeDownloadDialog()
    fun hideChapterRangeDownloadDialog() = chapterActionsDelegate.hideChapterRangeDownloadDialog()
    fun updateChapterRangeStart(value: String) = chapterActionsDelegate.updateChapterRangeStart(value)
    fun updateChapterRangeEnd(value: String) = chapterActionsDelegate.updateChapterRangeEnd(value)

    fun showDownloadNextChaptersDialog() = chapterActionsDelegate.showDownloadNextChaptersDialog()
    fun hideDownloadNextChaptersDialog() = chapterActionsDelegate.hideDownloadNextChaptersDialog()
    fun updateDownloadNextStartChapter(value: String) = chapterActionsDelegate.updateDownloadNextStartChapter(value)
    fun updateDownloadNextChapterCount(value: String) = chapterActionsDelegate.updateDownloadNextChapterCount(value)
    fun downloadNextChapters() = chapterActionsDelegate.downloadNextChapters()
    fun downloadChapterRange() = chapterActionsDelegate.downloadChapterRange()


    // ==================== Mass Translation (delegated to BookDetailMassTranslationDelegate) ====================

    fun showMassTranslationDialog() = massTranslationDelegate.showMassTranslationDialog()
    fun quickTranslateSelectedChapters() = massTranslationDelegate.quickTranslateSelectedChapters()
    fun startMassTranslation(
        engineId: Long = selectedTranslationEngineId,
        sourceLang: String = translationSourceLanguage,
        targetLang: String = translationTargetLanguage,
        bypassWarning: Boolean = false,
    ) = massTranslationDelegate.startMassTranslation(engineId, sourceLang, targetLang, bypassWarning)
    fun confirmMassTranslation() = massTranslationDelegate.confirmMassTranslation()
    fun pauseTranslation() = massTranslationDelegate.pauseTranslation()
    fun resumeTranslation() = massTranslationDelegate.resumeTranslation()
    fun cancelTranslation() = massTranslationDelegate.cancelTranslation()
    fun getTranslationService(): TranslationService? = massTranslationDelegate.getTranslationService()

    // ==================== Source Switching (delegated to BookDetailSourceSwitchingDelegate) ====================

    private fun checkSourceAvailability(bookId: Long) = sourceSwitchingDelegate.checkSourceAvailability(bookId)
    fun loadMigrationSources() = sourceSwitchingDelegate.loadMigrationSources()
    fun startMigration(
        targetSourceId: Long,
        flags: ireader.domain.models.migration.MigrationFlags = ireader.domain.models.migration.MigrationFlags(),
    ) = sourceSwitchingDelegate.startMigration(targetSourceId, flags)
    fun retryMigration() = sourceSwitchingDelegate.retryMigration()
    fun migrateToSource() = sourceSwitchingDelegate.migrateToSource()
    fun dismissSourceSwitchingBanner() = sourceSwitchingDelegate.dismissSourceSwitchingBanner()

    // ==================== Share, Clipboard, Archive & Custom Cover (delegated) ====================

    fun shareBook() = bookActionsDelegate.shareBook()
    fun copyToClipboard(label: String, text: String) = bookActionsDelegate.copyToClipboard(label, text)

    // ==================== EPUB Export (delegated to BookDetailEpubExportDelegate) ====================

    fun checkTranslationsForExport() = epubExportDelegate.checkTranslationsForExport()
    fun exportAsEpub(options: ExportOptions) = epubExportDelegate.exportAsEpub(options)
    fun dismissEpubExportProgress() = epubExportDelegate.dismissEpubExportProgress()

    fun archiveBook(book: Book) = bookActionsDelegate.archiveBook(book)
    fun unarchiveBook(book: Book) = bookActionsDelegate.unarchiveBook(book)

    // ==================== Navigation Helpers ====================
    
    fun getLastChapterIndex(): Int = chapterFilterDelegate.getLastChapterIndex(chapters, lastRead)

    // ==================== Snackbar ====================
    
    suspend fun showSnackBar(message: UiText) {
        _events.emit(BookDetailEvent.ShowSnackbar(message.asString(localizeHelper)))
    }
    
    fun showSnackBar(message: String) {
        scope.launch {
            _events.emit(BookDetailEvent.ShowSnackbar(message))
        }
    }
    
    // ==================== Commands ====================
    
    var modifiedCommandsState: List<Command<*>> by mutableStateOf(emptyList())
    
    fun updateModifiedCommands(commands: CommandList) {
        modifiedCommandsState = commands
        updateSuccessState { it.copy(modifiedCommands = commands.toImmutableList()) }
    }
    
    fun resetCommands() {
        val currentSource = source
        val commands = if (currentSource is CatalogSource) {
            currentSource.getCommands()
        } else emptyList()
        modifiedCommandsState = commands
        updateSuccessState { it.copy(modifiedCommands = commands.toImmutableList()) }
    }
    
    fun handleImageSelected(sourceUri: String) = bookActionsDelegate.handleImageSelected(sourceUri)
    fun updateCustomCoverFromLocal(localFileUri: String) = bookActionsDelegate.updateCustomCoverFromLocal(localFileUri)
    fun resetCustomCover() = bookActionsDelegate.resetCustomCover()
    
    // ==================== Tracking (delegated to BookDetailTrackingDelegate) ====================

    val trackingDelegate = BookDetailTrackingDelegate(
        scope = scope,
        bookIdProvider = { param.bookId },
        trackingRepository = trackingRepository,
        onMessage = { message -> emitEvent(BookDetailEvent.ShowSnackbar(message)) },
    )

    var showTrackingBottomSheet by trackingDelegate::showTrackingBottomSheet

    // AniList tracking state
    var isAniListLoggedIn by trackingDelegate::isAniListLoggedIn
    var isAniListTracked by trackingDelegate::isAniListTracked
    var aniListStatus by trackingDelegate::aniListStatus
    var aniListProgress by trackingDelegate::aniListProgress
    var aniListScore by trackingDelegate::aniListScore

    // MAL tracking state
    var isMalLoggedIn by trackingDelegate::isMalLoggedIn
    var isMalTracked by trackingDelegate::isMalTracked
    var malStatus by trackingDelegate::malStatus
    var malProgress by trackingDelegate::malProgress
    var malScore by trackingDelegate::malScore

    // Kitsu tracking state
    var isKitsuLoggedIn by trackingDelegate::isKitsuLoggedIn
    var isKitsuTracked by trackingDelegate::isKitsuTracked
    var kitsuStatus by trackingDelegate::kitsuStatus
    var kitsuProgress by trackingDelegate::kitsuProgress
    var kitsuScore by trackingDelegate::kitsuScore

    // MangaUpdates tracking state
    var isMangaUpdatesLoggedIn by trackingDelegate::isMangaUpdatesLoggedIn
    var isMangaUpdatesTracked by trackingDelegate::isMangaUpdatesTracked
    var mangaUpdatesStatus by trackingDelegate::mangaUpdatesStatus
    var mangaUpdatesProgress by trackingDelegate::mangaUpdatesProgress
    var mangaUpdatesScore by trackingDelegate::mangaUpdatesScore

    // MyNovelList tracking state
    var isMyNovelListLoggedIn by trackingDelegate::isMyNovelListLoggedIn
    var isMyNovelListTracked by trackingDelegate::isMyNovelListTracked
    var myNovelListStatus by trackingDelegate::myNovelListStatus
    var myNovelListProgress by trackingDelegate::myNovelListProgress
    var myNovelListScore by trackingDelegate::myNovelListScore

    // MangaBaka tracking state (public API — no login required)
    var isMangaBakaLoggedIn by trackingDelegate::isMangaBakaLoggedIn
    var isMangaBakaTracked by trackingDelegate::isMangaBakaTracked
    var mangaBakaStatus by trackingDelegate::mangaBakaStatus
    var mangaBakaProgress by trackingDelegate::mangaBakaProgress
    var mangaBakaScore by trackingDelegate::mangaBakaScore

    // Legacy compatibility properties
    var isTracked by trackingDelegate::isTracked
    var trackingStatus by trackingDelegate::trackingStatus
    var trackingProgress by trackingDelegate::trackingProgress
    var trackingScore by trackingDelegate::trackingScore

    // Search state
    var trackingSearchResults by trackingDelegate::trackingSearchResults
    var showTrackingSearchDialog by trackingDelegate::showTrackingSearchDialog
    var isSearchingTracking by trackingDelegate::isSearchingTracking
    var currentSearchServiceId by trackingDelegate::currentSearchServiceId

    init {
        trackingDelegate.loadInitialTrackingStatus()
    }

    fun showTrackingDialog() = trackingDelegate.showTrackingDialog()
    fun hideTrackingDialog() = trackingDelegate.hideTrackingDialog()
    fun searchOnService(serviceId: Int, query: String) = trackingDelegate.searchOnService(serviceId, query)
    fun searchOnAniList(query: String) = trackingDelegate.searchOnAniList(query)
    fun linkToService(serviceId: Int, searchResult: ireader.domain.models.entities.TrackSearchResult) =
        trackingDelegate.linkToService(serviceId, searchResult)
    fun linkToAniList(searchResult: ireader.domain.models.entities.TrackSearchResult) =
        trackingDelegate.linkToAniList(searchResult)
    fun removeTrackingFromService(serviceId: Int) = trackingDelegate.removeTrackingFromService(serviceId)
    fun removeTracking() = trackingDelegate.removeTracking()
    fun updateServiceStatus(serviceId: Int, status: String) = trackingDelegate.updateServiceStatus(serviceId, status)
    fun updateServiceProgress(serviceId: Int, progress: Int) = trackingDelegate.updateServiceProgress(serviceId, progress)
    fun updateServiceScore(serviceId: Int, score: Float) = trackingDelegate.updateServiceScore(serviceId, score)
    fun updateTrackingStatusValue(status: String) = trackingDelegate.updateTrackingStatusValue(status)
    fun updateTrackingProgress(progress: Int) = trackingDelegate.updateTrackingProgress(progress)
    fun updateTrackingScore(score: Float) = trackingDelegate.updateTrackingScore(score)
    fun updateTrackingStatus(tracked: Boolean, status: String?) = trackingDelegate.updateTrackingStatus(tracked, status)
    
    /**
     * Share text using platform-specific sharing mechanism.
     */
    fun shareText(text: String, title: String) {
        platformHelper.shareText(text, title)
    }
    
    // ==================== Cleanup ====================
    
    override fun onCleared() {
        super.onCleared()
        
        // Cancel all jobs when ViewModel is destroyed
        remoteRefreshDelegate.cancel()
        subscriptionJob?.cancel()
        recommendationsDelegate.cancel()
        
        // Cleanup ChapterController state for this book (Requirements: 9.4, 9.5)
        chapterController.dispatch(ChapterCommand.Cleanup)
        
        // Cleanup BookController state (Requirements: 4.3)
        bookController.dispatch(BookCommand.Cleanup)
        
        // Cleanup BookDetailController state (Requirements: 3.1, 3.3, 3.4, 3.5)
        bookDetailController.dispatch(BookDetailCommand.Cleanup)
        
        // Release BookDetailController resources
        bookDetailController.release()
    }
}
