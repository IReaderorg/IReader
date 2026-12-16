package ireader.domain.services.translationService

import ireader.core.log.Log
import ireader.core.util.synchronized
import ireader.core.source.LocalCatalogSource
import ireader.core.source.LocalSource
import ireader.core.source.model.Page
import ireader.core.source.model.Text
import ireader.domain.catalogs.interactor.GetLocalCatalog
import ireader.domain.data.engines.TranslateEngine
import ireader.domain.data.repository.BookRepository
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.models.entities.toChapterInfo
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.preferences.prefs.TranslationPreferences
import ireader.domain.services.common.ServiceResult
import ireader.domain.services.common.ServiceState
import ireader.domain.services.common.TranslationProgress
import ireader.domain.services.common.TranslationQueueResult
import ireader.domain.services.common.TranslationService
import ireader.domain.services.common.TranslationServiceConstants
import ireader.domain.services.common.TranslationStatus
import ireader.domain.usecases.remote.RemoteUseCases
import ireader.domain.usecases.translate.TranslationEnginesManager
import ireader.domain.usecases.translate.TranslationPriority
import ireader.domain.usecases.translate.TranslationQueueManager
import ireader.domain.usecases.translate.TranslationRetryHandler
import ireader.domain.usecases.translation.GetTranslatedChapterUseCase
import ireader.domain.usecases.translation.SaveTranslatedChapterUseCase
import ireader.i18n.LocalizeHelper
import ireader.i18n.asString
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.ExperimentalTime

/**
 * Implementation of TranslationService for mass chapter translation.
 * Handles rate limiting, progress tracking, and foreground service notifications.
 * 
 * Integrates with TranslationQueueManager to coordinate with metadata translations:
 * - Content translation has highest priority
 * - When content translation starts, metadata translations are cancelled
 * 
 * Reliability features:
 * - Automatic retry with exponential backoff for transient errors
 * - Error categorization (network, rate limit, auth, etc.)
 * - User-friendly error messages
 * - Circuit breaker pattern for repeated failures
 */
class TranslationServiceImpl(
    private val chapterRepository: ChapterRepository,
    private val bookRepository: BookRepository,
    private val translationEnginesManager: TranslationEnginesManager,
    private val saveTranslatedChapter: SaveTranslatedChapterUseCase,
    private val getTranslatedChapter: GetTranslatedChapterUseCase,
    private val translationPreferences: TranslationPreferences,
    private val readerPreferences: ReaderPreferences,
    private val remoteUseCases: RemoteUseCases,
    private val getLocalCatalog: GetLocalCatalog,
    private val localCatalogSource: LocalCatalogSource? = null,
    private val stateHolder: TranslationStateHolder = TranslationStateHolder(),
    private val autoShareTranslationUseCase: ireader.domain.community.cloudflare.AutoShareTranslationUseCase? = null,
    private val communityPreferences: ireader.domain.community.CommunityPreferences? = null,
    private val localizeHelper: LocalizeHelper,
    private val translationQueueManager: TranslationQueueManager? = null
) : TranslationService {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var translationJob: Job? = null
    
    private val _state = MutableStateFlow(ServiceState.IDLE)
    override val state: StateFlow<ServiceState> = _state.asStateFlow()
    
    override val translationProgress: StateFlow<Map<Long, TranslationProgress>> = stateHolder.translationProgress
    override val currentBookId: StateFlow<Long?> = stateHolder.currentBookId
    
    // Queue of chapters to translate
    private val queueLock = Any()
    private val translationQueue = mutableListOf<TranslationTask>()
    private var currentSourceLang: String = "en"
    private var currentTargetLang: String = "en"
    private var currentEngineId: Long = -1L
    
    // Rate limiting state
    private var requestCount = 0
    private var lastRequestTime = 0L
    
    // Retry handler for robust error handling
    private val retryHandler = TranslationRetryHandler()
    
    // Track consecutive failures for circuit breaker
    private var consecutiveFailures = 0
    private var lastFailureTime = 0L
    private val circuitBreakerThreshold = 5
    private val circuitBreakerCooldownMs = 60000L // 1 minute
    
    // Translation cache to avoid re-translating same paragraphs
    private val translationCache = TranslationCache(maxSize = 2000)
    
    // Offline engines that don't need rate limiting
    private val offlineEngineIds = setOf(
        0L,  // Google ML Kit (offline)
        4L,  // LibreTranslate (can be self-hosted)
        5L,  // Ollama (local)
        12L, // Gemini Nano (offline AI)
    )
    
    // Engines that require rate limiting (web-based AI)
    private val rateLimitedEngineIds = setOf(
        2L,  // OpenAI
        3L,  // DeepSeek API
        6L,  // ChatGPT WebView
        7L,  // DeepSeek WebView
        8L,  // Gemini API
        9L,  // OpenRouter
        10L, // NVIDIA NIM
        13L, // Claude AI
    )

    override suspend fun initialize() {
        Log.info { "TranslationService initialized" }
    }

    override suspend fun cleanup() {
        translationJob?.cancel()
        stateHolder.reset()
        synchronized(queueLock) {
            translationQueue.clear()
        }
        _state.value = ServiceState.IDLE
        Log.info { "TranslationService cleaned up" }
    }
    
    override suspend fun start() {
        _state.value = ServiceState.RUNNING
    }
    
    override suspend fun stop() {
        _state.value = ServiceState.STOPPED
        translationJob?.cancel()
    }
    
    override fun isRunning(): Boolean {
        return _state.value == ServiceState.RUNNING
    }

    override suspend fun queueChapters(
        bookId: Long,
        chapterIds: List<Long>,
        sourceLanguage: String,
        targetLanguage: String,
        engineId: Long,
        bypassWarning: Boolean,
        priority: Boolean
    ): ServiceResult<TranslationQueueResult> {
        if (chapterIds.isEmpty()) {
            return ServiceResult.Error("No chapters to translate")
        }
        
        Log.info { "Queueing ${chapterIds.size} chapters for translation (priority=$priority)" }
        
        // For priority requests (single chapter in reader), don't cancel existing translations
        // Just add to front of queue
        val currentBook = stateHolder.currentBookId.value
        if (!priority && currentBook != null && currentBook != bookId && stateHolder.isRunning.value) {
            // Cancel previous translation only for non-priority requests
            cancelAll()
            return ServiceResult.Success(TranslationQueueResult.PreviousTranslationCancelled(currentBook))
        }
        
        // Check rate limit warning (skip for priority/single chapter)
        val threshold = translationPreferences.translationWarningThreshold().get()
        val shouldBypass = bypassWarning || 
            translationPreferences.bypassTranslationWarning().get() ||
            isOfflineEngine(engineId) ||
            priority // Skip warning for priority (single chapter) requests
        
        if (!shouldBypass && chapterIds.size >= threshold && requiresRateLimiting(engineId)) {
            val delayMs = translationPreferences.translationRateLimitDelayMs().get()
            val estimatedTime = chapterIds.size * delayMs
            return ServiceResult.Success(
                TranslationQueueResult.RateLimitWarning(
                    chapterCount = chapterIds.size,
                    estimatedTime = estimatedTime,
                    message = "Translating ${chapterIds.size} chapters may take approximately ${estimatedTime / 60000} minutes and could exhaust API credits or result in IP blocking."
                )
            )
        }
        
        // Get book and chapter info
        val book = bookRepository.findBookById(bookId)
            ?: return ServiceResult.Error("Book not found")
        val chapters = chapterRepository.findChaptersByBookId(bookId)
            .filter { it.id in chapterIds }
        
        if (chapters.isEmpty()) {
            return ServiceResult.Error("No valid chapters found")
        }
        
        // Setup translation state
        currentSourceLang = sourceLanguage
        currentTargetLang = targetLanguage
        currentEngineId = engineId
        
        // For priority requests, add to existing queue instead of clearing
        if (priority && stateHolder.isRunning.value) {
            // Add to front of queue (priority)
            val newTasks = chapters.map { chapter ->
                TranslationTask(
                    chapterId = chapter.id,
                    bookId = bookId,
                    chapterName = chapter.name,
                    bookName = book.title,
                    needsDownload = chapter.isEmpty(),
                    sourceLang = currentSourceLang,
                    targetLang = currentTargetLang,
                    engineId = currentEngineId
                )
            }
            // Insert at front of queue
            synchronized(queueLock) {
                translationQueue.addAll(0, newTasks)
            }
            
            // Update progress for new chapters (this overwrites any old failed/completed status)
            chapters.forEach { chapter ->
                stateHolder.updateChapterProgress(
                    chapter.id,
                    TranslationProgress(
                        chapterId = chapter.id,
                        chapterName = chapter.name,
                        bookName = book.title,
                        status = TranslationStatus.QUEUED
                    )
                )
            }
            
            // Update total count
            stateHolder.setTotalChapters(stateHolder.totalChapters.value + chapters.size)
            
            Log.info { "Added ${chapters.size} priority chapters to front of queue" }
            return ServiceResult.Success(TranslationQueueResult.Success(chapters.size))
        }
        
        // Normal flow: clear queue and start fresh
        stateHolder.setCurrentBookId(bookId)
        stateHolder.setTotalChapters(chapters.size)
        stateHolder.setCompletedChapters(0)
        
        // IMPORTANT: Clear progress map to remove old entries from previous translations
        // This prevents "Translation Failed" notification from showing due to old failed entries
        stateHolder.setTranslationProgress(emptyMap())
        
        // Create translation tasks
        synchronized(queueLock) {
            translationQueue.clear()
            chapters.forEach { chapter ->
                val task = TranslationTask(
                    chapterId = chapter.id,
                    bookId = bookId,
                    chapterName = chapter.name,
                    bookName = book.title,
                    needsDownload = chapter.isEmpty(),
                    sourceLang = currentSourceLang,
                    targetLang = currentTargetLang,
                    engineId = currentEngineId
                )
                translationQueue.add(task)
            }
        }
        chapters.forEach { chapter ->
            stateHolder.updateChapterProgress(
                chapter.id,
                TranslationProgress(
                    chapterId = chapter.id,
                    chapterName = chapter.name,
                    bookName = book.title,
                    status = TranslationStatus.QUEUED
                )
            )
        }
        
        // Start translation
        startTranslation()
        
        return ServiceResult.Success(TranslationQueueResult.Success(chapters.size))
    }

    private fun startTranslation() {
        if (translationJob?.isActive == true) return
        
        _state.value = ServiceState.RUNNING
        stateHolder.setRunning(true)
        
        translationJob = scope.launch {
            // Register content translation with queue manager (cancels metadata translations)
            val requestId = translationQueueManager?.registerRequest(
                priority = TranslationPriority.CONTENT,
                description = "Chapter content translation",
                job = coroutineContext[kotlinx.coroutines.Job]
            )
            
            try {
                processQueue()
            } catch (e: CancellationException) {
                Log.info { "Translation cancelled" }
            } catch (e: Exception) {
                Log.error("Translation error", e)
            } finally {
                _state.value = ServiceState.IDLE
                stateHolder.setRunning(false)
                
                // Unregister from queue manager
                if (requestId != null) {
                    translationQueueManager?.unregisterRequest(requestId)
                }
            }
        }
    }


    private suspend fun processQueue() {
        val delayMs = translationPreferences.translationRateLimitDelayMs().get()
        val burstSize = TranslationServiceConstants.RATE_LIMIT_BURST_SIZE
        
        while (!stateHolder.isPaused.value) {
            val task = synchronized(queueLock) {
                if (translationQueue.isNotEmpty()) {
                    translationQueue.removeFirstOrNull()
                } else null
            } ?: break
            
            try {
                // Apply rate limiting for web-based engines
                if (requiresRateLimiting(currentEngineId)) {
                    applyRateLimit(delayMs, burstSize)
                }
                
                // Process the chapter
                processChapter(task)
                
                stateHolder.incrementCompleted()
                
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Failed to translate chapter ${task.chapterId}", e)
                stateHolder.updateChapterProgress(
                    task.chapterId,
                    TranslationProgress(
                        chapterId = task.chapterId,
                        chapterName = task.chapterName,
                        bookName = task.bookName,
                        status = TranslationStatus.FAILED,
                        errorMessage = e.message
                    )
                )
            }
        }
        
        // Reset state when done
        val isQueueEmpty = synchronized(queueLock) { translationQueue.isEmpty() }
        if (isQueueEmpty) {
            stateHolder.setCurrentBookId(null)
            
            // Clear progress map after a short delay to allow notification to show completion
            scope.launch {
                delay(3000)
                val stillEmpty = synchronized(queueLock) { translationQueue.isEmpty() }
                if (!stateHolder.isRunning.value && stillEmpty) {
                    stateHolder.setTranslationProgress(emptyMap())
                }
            }
        }
    }

    private suspend fun processChapter(task: TranslationTask) {
        var chapterContent: List<Page>? = null
        
        // Update status to downloading if needed
        if (task.needsDownload) {
            stateHolder.updateChapterProgress(
                task.chapterId,
                TranslationProgress(
                    chapterId = task.chapterId,
                    chapterName = task.chapterName,
                    bookName = task.bookName,
                    status = TranslationStatus.DOWNLOADING_CONTENT,
                    progress = 0.1f
                )
            )
            
            // Download chapter content (returns the content directly)
            chapterContent = downloadChapterContent(task)
        }
        
        // Update status to translating
        stateHolder.updateChapterProgress(
            task.chapterId,
            TranslationProgress(
                chapterId = task.chapterId,
                chapterName = task.chapterName,
                bookName = task.bookName,
                status = TranslationStatus.TRANSLATING,
                progress = 0.3f
            )
        )
        
        // Get chapter for metadata
        val chapter = chapterRepository.findChapterById(task.chapterId)
            ?: throw Exception("Chapter not found")
        
        // Use downloaded content or existing chapter content
        val contentToTranslate = chapterContent ?: chapter.content
        
        if (contentToTranslate.isEmpty()) {
            throw Exception("Chapter has no content to translate")
        }
        
        // Extract text content from pages
        val textContent = contentToTranslate.mapNotNull { page ->
            when (page) {
                is Text -> page.text
                else -> null
            }
        }
        
        if (textContent.isEmpty()) {
            throw Exception("Chapter has no text content to translate")
        }
        
        // Translate content with progress tracking
        val translatedContent = translateContentWithProgress(
            content = textContent,
            task = task,
            totalParagraphs = textContent.size
        )
        
        // Save translated content to translatedChapter table (not chapter table)
        saveTranslatedChapter.execute(
            chapter = chapter,
            translatedContent = translatedContent.map { Text(it) },
            sourceLanguage = currentSourceLang,
            targetLanguage = currentTargetLang,
            engineId = currentEngineId
        )
        
        // Submit to community if auto-share is enabled
        submitToCommunityIfEnabled(
            bookId = task.bookId,
            chapter = chapter,
            translatedContent = translatedContent.joinToString("\n\n"),
            sourceLanguage = currentSourceLang,
            targetLanguage = currentTargetLang
        )
        
        // Mark as completed
        stateHolder.updateChapterProgress(
            task.chapterId,
            TranslationProgress(
                chapterId = task.chapterId,
                chapterName = task.chapterName,
                bookName = task.bookName,
                status = TranslationStatus.COMPLETED,
                progress = 1f
            )
        )
    }

    private suspend fun downloadChapterContent(task: TranslationTask): List<Page> {
        val book = bookRepository.findBookById(task.bookId)
            ?: throw Exception("Book not found")
        
        // findChapterById uses the full mapper which includes content
        val chapter = chapterRepository.findChapterById(task.chapterId)
            ?: throw Exception("Chapter not found")
        
        // Check if this is a local source - local sources don't need remote download
        if (book.sourceId == LocalSource.SOURCE_ID) {
            Log.info { "Local source detected for chapter: ${chapter.name}" }
            
            // For imported books (EPUB/PDF), content is already stored in the chapter
            // findChapterById uses the full mapper, so content should be loaded
            if (!chapter.isEmpty()) {
                Log.info { "Using existing content from imported book (${chapter.content.size} pages)" }
                return chapter.content
            }
            
            // For scanned local novels, try to read from file system
            // Local file keys have format: local_local_FolderName|||FileName.ext
            if (chapter.key.contains("|||")) {
                Log.info { "Attempting to read from local file system for key: ${chapter.key}" }
                val localSource = localCatalogSource
                    ?: throw Exception("Local source not available")
                
                val content = localSource.getPageList(chapter.toChapterInfo(), emptyList())
                
                if (content.isNotEmpty()) {
                    Log.info { "Read ${content.size} pages from local file" }
                    // Save content to the chapter table
                    val updatedChapter = chapter.copy(content = content)
                    chapterRepository.insertChapter(updatedChapter)
                    return content
                }
            }
            
            // If we get here, the local source has no content
            throw Exception("Local source chapter has no content. The chapter may not have been properly imported.")
        }
        
        // For remote sources, use the existing download logic
        val catalog = getLocalCatalog.get(book.sourceId)
            ?: throw Exception("Source not found")
        
        var downloadedContent: List<Page>? = null
        var downloadError: String? = null
        
        remoteUseCases.getRemoteReadingContent(
            chapter = chapter,
            catalog = catalog,
            onSuccess = { downloadedChapter ->
                // Extract content from the returned chapter
                downloadedContent = downloadedChapter.content
            },
            onError = { error ->
                downloadError = error?.toString()
            }
        )
        
        if (downloadError != null) {
            throw Exception("Failed to download chapter: $downloadError")
        }
        
        val content = downloadedContent ?: throw Exception("Failed to download chapter content")
        
        // Save downloaded content to the chapter table before translation
        val updatedChapter = chapter.copy(content = content)
        chapterRepository.insertChapter(updatedChapter)
        
        return content
    }

    private suspend fun translateContentWithProgress(
        content: List<String>,
        task: TranslationTask,
        totalParagraphs: Int
    ): List<String> {
        val engine = (if (task.engineId > 0) {
            translationEnginesManager.getEngineById(task.engineId.toString())?.let {
                when (it) {
                    is ireader.domain.usecases.translate.TranslationEngineSource.BuiltIn -> it.engine
                    is ireader.domain.usecases.translate.TranslationEngineSource.Plugin -> 
                        ireader.domain.usecases.translate.PluginTranslateEngineAdapter(it.plugin, translationEnginesManager)
                }
            }
        } else null) ?: translationEnginesManager.get()
        val maxChars = engine.maxCharsPerRequest
        val maxParagraphs = engine.maxParagraphsPerRequest
        val delayMs = if (engine.isOffline) 0L else maxOf(engine.rateLimitDelayMs, 3000L)
        
        // Chunk content based on engine's max character limit AND max paragraph limit
        val chunks = chunkContent(content, maxChars, maxParagraphs)
        val result = mutableListOf<String>()
        val totalChunks = chunks.size
        var translatedParagraphCount = 0
        
        Log.info { "Translating $totalParagraphs paragraphs in $totalChunks chunks (max $maxChars chars, max $maxParagraphs paragraphs per chunk)" }
        
        for ((index, chunk) in chunks.withIndex()) {
            // Check circuit breaker before each chunk
            if (isCircuitBreakerOpen()) {
                throw Exception("Translation service temporarily unavailable due to repeated failures. Please try again later.")
            }
            
            // Update progress with chunk info (scaling smoothly across the 0.3 to 0.9 range)
            val progress = 0.3f + (index.toFloat() / totalChunks.toFloat()) * 0.6f
            stateHolder.updateChapterProgress(
                task.chapterId,
                TranslationProgress(
                    chapterId = task.chapterId,
                    chapterName = task.chapterName,
                    bookName = task.bookName,
                    status = TranslationStatus.TRANSLATING,
                    progress = progress,
                    currentChunk = index + 1,
                    totalChunks = totalChunks,
                    translatedParagraphs = translatedParagraphCount,
                    totalParagraphs = totalParagraphs
                )
            )
            
            // Check cache first for each paragraph in the chunk
            val cachedResults = mutableListOf<String?>()
            val uncachedParagraphs = mutableListOf<String>()
            val uncachedIndices = mutableListOf<Int>()
            
            for ((paraIndex, paragraph) in chunk.withIndex()) {
                val cached = translationCache.get(paragraph, task.sourceLang, task.targetLang)
                cachedResults.add(cached)
                if (cached == null) {
                    uncachedParagraphs.add(paragraph)
                    uncachedIndices.add(paraIndex)
                }
            }
            
            // If all paragraphs are cached, skip translation
            if (uncachedParagraphs.isEmpty()) {
                Log.info { "Chunk ${index + 1}/$totalChunks: All ${chunk.size} paragraphs cached" }
                result.addAll(cachedResults.filterNotNull())
                translatedParagraphCount += chunk.size
                continue
            }
            
            // Apply rate limiting between chunks for online engines
            if (index > 0 && !engine.isOffline) {
                Log.info { "Rate limiting: waiting ${delayMs}ms before next chunk" }
                delay(delayMs)
            }
            
            // Use retry handler for robust translation
            // For offline engines (like Ollama), use more retries with longer delays
            // because local LLMs may need time to load models into memory
            val retryResult = retryHandler.executeWithRetry(
                config = TranslationRetryHandler.RetryConfig(
                    maxRetries = if (engine.isOffline) 5 else 3,
                    initialDelayMs = if (engine.isOffline) 5000L else delayMs,
                    maxDelayMs = if (engine.isOffline) 120000L else 30000L,
                    backoffMultiplier = if (engine.isOffline) 1.5 else 2.0
                ),
                onError = { error, attempt, category ->
                    Log.warn { "Translation chunk ${index + 1} attempt $attempt failed (${category.name}): ${error.message}" }
                }
            ) {
                translateChunkWithTimeout(chunk, task)
            }
            
            when (retryResult) {
                is TranslationRetryHandler.RetryResult.Success -> {
                    // Sanitize: remove leftover PARAGRAPH_BREAK markers from dumb AI models
                    val translatedChunk = TranslateEngine.sanitizeTranslatedParagraphs(retryResult.value)
                        .map { TranslateEngine.sanitizeParagraphBreakMarkers(it) }
                    
                    // Cache the newly translated paragraphs
                    for ((i, translated) in translatedChunk.withIndex()) {
                        if (i < uncachedParagraphs.size) {
                            translationCache.put(uncachedParagraphs[i], task.sourceLang, task.targetLang, translated)
                        }
                    }
                    
                    // Merge cached and newly translated results
                    val mergedResult = mutableListOf<String>()
                    var translatedIndex = 0
                    for (i in chunk.indices) {
                        val cachedIndex = uncachedIndices.indexOf(i)
                        if (cachedIndex == -1) {
                            // This paragraph was cached
                            val cached = cachedResults[i]
                            if (cached != null) {
                                mergedResult.add(cached)
                            }
                        } else {
                            // This paragraph was just translated
                            if (translatedIndex < translatedChunk.size) {
                                mergedResult.add(translatedChunk[translatedIndex])
                                translatedIndex++
                            }
                        }
                    }
                    
                    result.addAll(mergedResult)
                    translatedParagraphCount += chunk.size
                    // Reset consecutive failures on success
                    consecutiveFailures = 0
                }
                is TranslationRetryHandler.RetryResult.Failure -> {
                    // Track failure for circuit breaker
                    recordFailure()
                    
                    val userMessage = retryHandler.getUserFriendlyMessage(
                        retryResult.error, 
                        retryResult.errorCategory,
                        engine.isOffline
                    )
                    throw Exception("Translation failed after ${retryResult.attempts} attempts: $userMessage")
                }
            }
        }
        
        return result
    }
    
    /**
     * Translate a single chunk with timeout protection.
     */
    private suspend fun translateChunkWithTimeout(
        chunk: List<String>,
        task: TranslationTask
    ): List<String> {
        var chunkResult: List<String>? = null
        var chunkError: Exception? = null
        
        try {
            translationEnginesManager.translateWithContext(
                texts = chunk,
                source = currentSourceLang,
                target = currentTargetLang,
                onProgress = { /* Progress tracking */ },
                onSuccess = { translations ->
                    chunkResult = translations
                },
                onError = { uiText ->
                    chunkError = Exception(uiText.asString(localizeHelper))
                }
            )
            
            if (chunkError != null) {
                throw chunkError!!
            }
            
            return chunkResult ?: throw Exception("Translation returned no result")
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            throw e
        }
    }
    
    /**
     * Check if circuit breaker is open (too many recent failures).
     */
    @OptIn(ExperimentalTime::class)
    private fun isCircuitBreakerOpen(): Boolean {
        if (consecutiveFailures < circuitBreakerThreshold) {
            return false
        }
        
        val now = kotlin.time.Clock.System.now().toEpochMilliseconds()
        val timeSinceLastFailure = now - lastFailureTime
        
        // Reset circuit breaker after cooldown period
        if (timeSinceLastFailure > circuitBreakerCooldownMs) {
            consecutiveFailures = 0
            return false
        }
        
        return true
    }
    
    /**
     * Record a failure for circuit breaker tracking.
     */
    @OptIn(ExperimentalTime::class)
    private fun recordFailure() {
        consecutiveFailures++
        lastFailureTime = kotlin.time.Clock.System.now().toEpochMilliseconds()
        Log.warn { "Translation failure recorded. Consecutive failures: $consecutiveFailures" }
    }
    
    /**
     * Reset circuit breaker state.
     */
    private fun resetCircuitBreaker() {
        consecutiveFailures = 0
        lastFailureTime = 0L
    }
    
    /**
     * Chunk content into smaller pieces based on max character limit and max paragraphs limit.
     * Tries to keep paragraphs together when possible.
     */
    private fun chunkContent(
        content: List<String>,
        maxChars: Int,
        maxParagraphs: Int = TranslateEngine.DEFAULT_MAX_PARAGRAPHS_PER_CHUNK
    ): List<List<String>> {
        val chunks = mutableListOf<List<String>>()
        var currentChunk = mutableListOf<String>()
        var currentChunkSize = 0
        val effectiveMaxParagraphs = if (maxParagraphs > 0) maxParagraphs else TranslateEngine.DEFAULT_MAX_PARAGRAPHS_PER_CHUNK
        
        for (text in content) {
            val textSize = text.length
            
            // If single text exceeds max, split it
            if (textSize > maxChars) {
                // First, add current chunk if not empty
                if (currentChunk.isNotEmpty()) {
                    chunks.add(currentChunk.toList())
                    currentChunk = mutableListOf()
                    currentChunkSize = 0
                }
                
                // Split large text into smaller pieces
                val splitTexts = splitLargeText(text, maxChars)
                for (splitText in splitTexts) {
                    chunks.add(listOf(splitText))
                }
            } else if (currentChunk.isNotEmpty() && (currentChunkSize + textSize > maxChars || currentChunk.size >= effectiveMaxParagraphs)) {
                // Current chunk is full or max paragraphs reached, start new one
                chunks.add(currentChunk.toList())
                currentChunk = mutableListOf(text)
                currentChunkSize = textSize
            } else {
                // Add to current chunk
                currentChunk.add(text)
                currentChunkSize += textSize
            }
        }
        
        // Add remaining chunk
        if (currentChunk.isNotEmpty()) {
            chunks.add(currentChunk.toList())
        }
        
        return chunks
    }
    
    /**
     * Split a large text into smaller pieces, trying to break at sentence boundaries.
     */
    private fun splitLargeText(text: String, maxChars: Int): List<String> {
        if (text.length <= maxChars) return listOf(text)
        
        val result = mutableListOf<String>()
        var remaining = text
        
        while (remaining.length > maxChars) {
            // Try to find a good break point (sentence end)
            var breakPoint = remaining.lastIndexOf(". ", maxChars)
            if (breakPoint == -1) breakPoint = remaining.lastIndexOf("。", maxChars)
            if (breakPoint == -1) breakPoint = remaining.lastIndexOf("! ", maxChars)
            if (breakPoint == -1) breakPoint = remaining.lastIndexOf("? ", maxChars)
            if (breakPoint == -1) breakPoint = remaining.lastIndexOf("\n", maxChars)
            
            // If no good break point, just break at max chars
            if (breakPoint == -1 || breakPoint < maxChars / 2) {
                breakPoint = maxChars
            } else {
                breakPoint += 1 // Include the punctuation
            }
            
            result.add(remaining.substring(0, breakPoint).trim())
            remaining = remaining.substring(breakPoint).trim()
        }
        
        if (remaining.isNotEmpty()) {
            result.add(remaining)
        }
        
        return result
    }

    @OptIn(ExperimentalTime::class)
    private suspend fun applyRateLimit(delayMs: Long, burstSize: Int) {
        requestCount++
        val now = kotlin.time.Clock.System.now().toEpochMilliseconds()
        
        if (requestCount > burstSize) {
            val timeSinceLastRequest = now - lastRequestTime
            if (timeSinceLastRequest < delayMs) {
                val waitTime = delayMs - timeSinceLastRequest
                delay(waitTime)
            }
        }
        
        lastRequestTime = kotlin.time.Clock.System.now().toEpochMilliseconds()
    }

    override suspend fun pause() {
        stateHolder.setPaused(true)
        _state.value = ServiceState.PAUSED
    }

    override suspend fun resume() {
        stateHolder.setPaused(false)
        val hasPending = synchronized(queueLock) { translationQueue.isNotEmpty() }
        if (hasPending) {
            startTranslation()
        }
    }

    override suspend fun cancelTranslation(chapterId: Long): ServiceResult<Unit> {
        synchronized(queueLock) {
            translationQueue.removeAll { it.chapterId == chapterId }
        }
        stateHolder.updateChapterProgress(
            chapterId,
            stateHolder.translationProgress.value[chapterId]?.copy(
                status = TranslationStatus.CANCELLED
            ) ?: TranslationProgress(chapterId = chapterId, status = TranslationStatus.CANCELLED)
        )
        return ServiceResult.Success(Unit)
    }

    override suspend fun cancelAll(): ServiceResult<Unit> {
        translationJob?.cancel()
        val tasks = synchronized(queueLock) {
            val copy = translationQueue.toList()
            translationQueue.clear()
            copy
        }
        tasks.forEach { task ->
            stateHolder.updateChapterProgress(
                task.chapterId,
                TranslationProgress(
                    chapterId = task.chapterId,
                    chapterName = task.chapterName,
                    bookName = task.bookName,
                    status = TranslationStatus.CANCELLED
                )
            )
        }
        stateHolder.reset()
        _state.value = ServiceState.IDLE
        return ServiceResult.Success(Unit)
    }

    override suspend fun retryTranslation(chapterId: Long): ServiceResult<Unit> {
        val progress = stateHolder.translationProgress.value[chapterId]
            ?: return ServiceResult.Error("Chapter not found in translation queue")
        
        if (progress.status != TranslationStatus.FAILED) {
            return ServiceResult.Error("Chapter is not in failed state")
        }
        
        val task = TranslationTask(
            chapterId = chapterId,
            bookId = stateHolder.currentBookId.value ?: return ServiceResult.Error("No active translation"),
            chapterName = progress.chapterName,
            bookName = progress.bookName,
            needsDownload = false,
            sourceLang = currentSourceLang,
            targetLang = currentTargetLang
        )
        
        synchronized(queueLock) {
            translationQueue.add(task)
        }
        stateHolder.updateChapterProgress(
            chapterId,
            progress.copy(
                status = TranslationStatus.QUEUED,
                retryCount = progress.retryCount + 1
            )
        )
        
        if (!stateHolder.isRunning.value) {
            startTranslation()
        }
        
        return ServiceResult.Success(Unit)
    }

    override fun getTranslationStatus(chapterId: Long): TranslationStatus? {
        return stateHolder.translationProgress.value[chapterId]?.status
    }

    override fun requiresRateLimiting(engineId: Long): Boolean {
        return engineId in rateLimitedEngineIds
    }

    override fun isOfflineEngine(engineId: Long): Boolean {
        return engineId in offlineEngineIds
    }
    
    /**
     * Submit translation to community if auto-share is enabled.
     * Uses Cloudflare D1/R2 for storage via AutoShareTranslationUseCase.
     * This is a fire-and-forget operation - failures are logged but don't affect the main translation flow.
     */
    private suspend fun submitToCommunityIfEnabled(
        bookId: Long,
        chapter: ireader.domain.models.entities.Chapter,
        translatedContent: String,
        sourceLanguage: String,
        targetLanguage: String
    ) {
        // Check if we have the use case
        val useCase = autoShareTranslationUseCase ?: return
        
        // Check if auto-share should be triggered
        if (!useCase.shouldAutoShare(currentEngineId)) return
        
        try {
            val book = bookRepository.findBookById(bookId) ?: return
            
            // Get original content for hash calculation
            val originalContent = chapter.content
                .filterIsInstance<Text>()
                .joinToString("\n\n") { it.text }
            
            useCase.shareTranslation(
                book = book,
                chapter = chapter,
                originalContent = originalContent,
                translatedContent = translatedContent,
                sourceLanguage = sourceLanguage,
                targetLanguage = targetLanguage,
                engineId = currentEngineId
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            // Don't fail the main translation if community submission fails
        }
    }
}

/**
 * Internal task representation for translation queue
 */
private data class TranslationTask(
    val chapterId: Long,
    val bookId: Long,
    val chapterName: String,
    val bookName: String,
    val needsDownload: Boolean,
    val sourceLang: String = "en",
    val targetLang: String = "en",
    val engineId: Long = 0L
)
