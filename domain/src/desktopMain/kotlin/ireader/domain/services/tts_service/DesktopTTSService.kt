package ireader.domain.services.tts_service

import ireader.core.log.Log
import ireader.domain.catalogs.CatalogStore
import ireader.domain.data.repository.BookRepository
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.models.entities.Chapter
import ireader.domain.preferences.prefs.AppPreferences
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.services.tts_service.piper.PiperException
import ireader.domain.usecases.local.LocalGetChapterUseCase
import ireader.domain.usecases.remote.RemoteUseCases
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.time.Duration.Companion.minutes
import kotlin.time.ExperimentalTime

/**
 * Desktop TTS Service
 * Uses a simple word-by-word simulation for TTS
 * For production, consider integrating with FreeTTS, MaryTTS, or system TTS
 */
class DesktopTTSService : KoinComponent {
    private val bookRepo: BookRepository by inject()
    private val chapterRepo: ChapterRepository by inject()
    private val chapterUseCase: LocalGetChapterUseCase by inject()
    private val remoteUseCases: RemoteUseCases by inject()
    private val extensions: CatalogStore by inject()
    private val readerPreferences: ReaderPreferences by inject()
    val appPrefs: AppPreferences by inject()
    private val getTranslatedChapterUseCase: ireader.domain.usecases.translation.GetTranslatedChapterUseCase by inject()
    private val gradioTTSManager: GradioTTSManager by inject()
    private val domainHttpClient: ireader.domain.http.DomainHttpClient by inject()
    
    // Piper TTS components
    val synthesizer: ireader.domain.services.tts_service.piper.PiperSpeechSynthesizer by inject()
    private val audioEngine: ireader.domain.services.tts_service.piper.AudioPlaybackEngine by inject()
    private val modelManager: ireader.domain.services.tts_service.piper.PiperModelManager by inject()
    
    // Piper Voice Service for unified voice management
    private val piperVoiceService: PiperVoiceService by inject()
    
    // Kokoro TTS components (optional)
    private val kokoroEngine: ireader.domain.services.tts_service.kokoro.KokoroTTSEngine by lazy {
        val maxProcesses = appPrefs.maxConcurrentTTSProcesses().get()
        ireader.domain.services.tts_service.kokoro.KokoroTTSEngine(
            maxConcurrentProcesses = maxProcesses
        )
    }
    val kokoroAdapter: ireader.domain.services.tts_service.kokoro.KokoroTTSAdapter by lazy {
        ireader.domain.services.tts_service.kokoro.KokoroTTSAdapter(kokoroEngine, appPrefs).also {
            // Load saved voice preference on initialization
            it.loadVoiceFromPreferences()
        }
    }
    
    // TTS Engine selection
    private var currentEngine: TTSEngine = TTSEngine.PIPER
    var kokoroAvailable = false

    lateinit var state: DesktopTTSState
    private var serviceJob: Job? = null
    private var speechJob: Job? = null
    private var wordBoundaryJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var isSimulationMode = false
    
    // Monitoring and analytics
    private val performanceMonitor = ireader.domain.services.tts_service.piper.PerformanceMonitor()
    private val usageAnalytics = ireader.domain.services.tts_service.piper.UsageAnalytics(
        privacyMode = ireader.domain.services.tts_service.piper.PrivacyMode.BALANCED
    )
    
    // Audio caching for faster playback
    private val audioCache = TTSAudioCache(
        cacheDir = java.io.File(ireader.core.storage.AppDir, "tts_cache"),
        maxCacheSizeMB = 500
    )
    
    // Chapter audio downloader
    val chapterDownloader = ChapterAudioDownloader(
        audioDir = java.io.File(ireader.core.storage.AppDir, "chapter_audio")
    )
    
    // Process tracker for managing child processes
    private val processTracker = ProcessTracker()
    private val gradioCache = DesktopTTSGradioCache()
    private val processMonitor = DesktopTTSProcessMonitor(
        processTracker = processTracker,
        isKokoroAvailable = { kokoroAvailable },
        kokoroProcessCount = { kokoroAdapter.getActiveProcessCount() },
        maxConcurrentProcesses = { appPrefs.maxConcurrentTTSProcesses().get() },
    )
    private val voiceModelDelegate by lazy {
        DesktopTTSVoiceModelDelegate(
            appPrefs = appPrefs,
            modelManager = modelManager,
            piperVoiceService = piperVoiceService,
            synthesizer = synthesizer,
            usageAnalytics = usageAnalytics,
            stateProvider = { state },
            onSimulationMode = { reason -> enableSimulationMode(reason) },
            onApplySavedSettings = { applySavedTTSSettings() },
            onPiperReady = { isSimulationMode = false },
            onPauseReading = { pauseReading() },
            onStopReading = { stopReading() },
            onPlayReading = { playReading() },
        )
    }
    private val chapterAudioDelegate by lazy {
        DesktopTTSChapterAudioDelegate(
            chapterRepo = chapterRepo,
            appPrefs = appPrefs,
            audioCache = audioCache,
            chapterDownloader = chapterDownloader,
            synthesizer = synthesizer,
            kokoroAdapterProvider = { kokoroAdapter },
            stateProvider = { state },
            currentEngineProvider = { currentEngine },
            isKokoroAvailable = { kokoroAvailable },
            isGradioReady = { gradioAvailable && gradioPlayer != null },
            loadChapter = { chapterId -> loadChapter(chapterId) },
        )
    }
    
    // Track the paragraph index when speechJob started to detect manual navigation
    @Volatile
    private var speechJobStartParagraph: Int = -1

    companion object {
        const val TTS_SERVICE_NAME = "DESKTOP_TTS_SERVICE"
        const val ACTION_STOP = "actionStop"
        const val ACTION_PAUSE = "actionPause"
        const val ACTION_PLAY = "actionPlay"
        const val ACTION_NEXT = "actionNext"
        const val ACTION_PREVIOUS = "actionPrevious"
        const val ACTION_SKIP_NEXT = "actionSkipNext"
        const val ACTION_SKIP_PREV = "actionSkipPrev"
        const val ACTION_NEXT_PAR = "actionNextPar"
        const val ACTION_PREV_PAR = "actionPrevPar"
    }

    fun initialize() {
        state = DesktopTTSState()
        readPrefs()
        
        // Record session start for analytics
        usageAnalytics.recordSessionStart()
        
        // Start periodic cleanup task for zombie processes
        startProcessCleanupTask()
        
        // Initialize TTS engines
        serviceScope.launch {
            // Try to initialize Piper (always attempt)
            try {
                Log.info { "Initializing Piper TTS..." }
                // Load available and downloaded models
                loadAvailableModels()
                loadSelectedVoiceModel()
            } catch (e: UnsatisfiedLinkError) {
                Log.error { "Piper JNI library failed to load: ${e.message}" }
                enableSimulationMode(
                    "Piper TTS library failed to load. " +
                    "Please install Kokoro TTS from TTS Manager."
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Failed to load Piper: ${e.message}" }
                enableSimulationMode("Piper TTS not available. Please download a voice model or install Kokoro from TTS Manager.")
            }
            
            // Check if Kokoro is already installed (don't auto-install)
            try {
                val kokoroDir = java.io.File(ireader.core.storage.AppDir, "kokoro/kokoro-tts")
                
                // Only initialize if FULLY installed (repo exists AND dependencies installed)
                if (kokoroDir.exists() && kokoroDir.listFiles()?.isNotEmpty() == true) {
                    Log.info { "Found Kokoro repository, checking if fully installed..." }
                    
                    // Check if dependencies are installed without triggering installation
                    // Try to run kokoro --help to verify it's working
                    val pythonCheck = ProcessBuilder(
                        "python", "-m", "kokoro", "--help"
                    ).directory(kokoroDir)
                        .redirectErrorStream(true)
                        .start()
                    
                    val checkCompleted = pythonCheck.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)
                    val output = pythonCheck.inputStream.bufferedReader().readText()
                    
                    if (checkCompleted && pythonCheck.exitValue() == 0 && output.contains("--voice")) {
                        kokoroAvailable = true
                        Log.info { "Kokoro TTS available (fully installed)" }
                    } else {
                        Log.info { "Kokoro repository found but not fully installed (user can complete installation from TTS Manager)" }
                    }
                } else {
                    Log.info { "Kokoro not installed (user must install from TTS Manager)" }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.debug { "Kokoro check: ${e.message}" }
            }
            
            // If Piper failed, enable simulation mode
            if (!synthesizer.isInitialized()) {
                enableSimulationMode("Piper TTS not available. Please download a voice model or install Kokoro from TTS Manager.")
            }
            
            // Load Gradio TTS configuration from preferences (unified online TTS)
            try {
                val useGradio = appPrefs.useGradioTTS().get()
                val activeConfigId = appPrefs.activeGradioConfigId().get()
                
                Log.info { "Loading Gradio prefs: enabled=$useGradio, configId=$activeConfigId" }
                
                if (useGradio && activeConfigId.isNotEmpty()) {
                    configureGradioFromPreferences()
                    Log.info { "Gradio TTS configured from saved preferences: ${activeGradioConfig?.name}" }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Failed to load Gradio preferences: ${e.message}" }
            }
        }
    }
    
    enum class TTSEngine {
        PIPER,
        KOKORO,
        GRADIO,
        SIMULATION
    }
    
    // Gradio TTS components - using the new GradioTTSPlayer system
    private var gradioPlayer: ireader.domain.services.tts_service.player.GradioTTSPlayer? = null
    private var gradioHttpClient: ireader.domain.http.DomainHttpClient? = null
    private var gradioAudioPlayer: DesktopGradioAudioPlayer? = null
    private var gradioAdapter: GradioTTSEngineAdapter? = null  // Shared adapter for caching
    var gradioAvailable = false
    var activeGradioConfig: GradioTTSConfig? = null
    
    private suspend fun loadAvailableModels() = voiceModelDelegate.loadAvailableModels()

    private suspend fun loadSelectedVoiceModel() = voiceModelDelegate.loadSelectedVoiceModel()
    
    private fun applySavedTTSSettings() {
        try {
            // Apply speech rate from preferences
            val speechRate = state.speechSpeed.value
            if (speechRate > 0 && speechRate in 0.5f..2.0f) {
                try {
                    synthesizer.setSpeechRate(speechRate)
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error { "Failed to apply speech rate: ${e.message}" }
                }
            }
            
            // Note: Noise scale is not supported in subprocess mode
            // Piper's ONNX models have fixed quality characteristics
            
            // Note: Pitch and volume settings would be applied here if Piper supports them
            // Currently, Piper's ONNX models have fixed pitch and volume characteristics
            // These settings are stored in state but may not affect Piper synthesis
            
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Error applying TTS settings: ${e.message}" }
        }
    }
    
    private fun enableSimulationMode(reason: String? = null) {
        isSimulationMode = true
    }
    
    /**
     * Start periodic cleanup task for zombie processes
     * 
     * This task runs every 5 minutes to detect and clean up zombie processes
     * from Piper and Kokoro TTS engines.
     */
    private fun startProcessCleanupTask() = processMonitor.startPeriodicCleanup(serviceScope)

    fun getTotalActiveProcessCount(): Int = processMonitor.getTotalActiveProcessCount()

    fun getProcessStatistics(): Map<String, Int> = processMonitor.getProcessStatistics()
    
    private fun startWordBoundaryTracking(text: String) {
        // Cancel any existing word boundary tracking
        wordBoundaryJob?.cancel()
        
        wordBoundaryJob = serviceScope.launch {
            try {
                // Get word boundaries from synthesizer
                val boundaries = synthesizer.getWordBoundaries(text)
                
                if (boundaries.isEmpty()) {
                    return@launch
                }
                
                // Track the start time for synchronization
                val startTime = System.currentTimeMillis()
                
                // Emit word boundary events based on timing
                for (boundary in boundaries) {
                    // Calculate how long to wait before highlighting this word
                    val elapsed = System.currentTimeMillis() - startTime
                    val delay = boundary.startTimeMs - elapsed
                    
                    if (delay > 0) {
                        delay(delay)
                    }
                    
                    // Check if still playing
                    if (!state.isPlaying.value) {
                        break
                    }
                    
                    // Emit word boundary event for UI highlighting
                    state.currentWordBoundary = boundary
                }
                
                // Clear word boundary when done
                state.currentWordBoundary = null
                
            } catch (e: CancellationException) {
                state.currentWordBoundary = null
            } catch (e: Exception) {
                Log.error { "Error during word boundary tracking: ${e.message}" }
                state.currentWordBoundary = null
            }
        }
    }

    private fun readPrefs() {
        serviceScope.launch {
            state.setAutoNextChapter(readerPreferences.readerAutoNext().get())
            state.setCurrentLanguage(readerPreferences.speechLanguage().get())
            state.setCurrentVoice(appPrefs.speechVoice().get())
            state.setSpeechSpeed(readerPreferences.speechRate().get())
            state.setPitch(readerPreferences.speechPitch().get())
            state.setSleepTime(readerPreferences.sleepTime().get())
            state.setSleepMode(readerPreferences.sleepMode().get())
        }
        
        // Listen to preference changes
        serviceScope.launch {
            readerPreferences.readerAutoNext().changes().collect {
                state.setAutoNextChapter(it)
            }
        }
        serviceScope.launch {
            readerPreferences.speechLanguage().changes().collect {
                state.setCurrentLanguage(it)
            }
        }
        serviceScope.launch {
            appPrefs.speechVoice().changes().collect {
                state.setCurrentVoice(it)
            }
        }
        serviceScope.launch {
            readerPreferences.speechPitch().changes().collect {
                state.setPitch(it)
                // Apply pitch change if not in simulation mode
            }
        }
        serviceScope.launch {
            readerPreferences.speechRate().changes().collect {
                state.setSpeechSpeed(it)
                // Apply speech rate change if not in simulation mode
                if (!isSimulationMode) {
                    try {
                        synthesizer.setSpeechRate(it)
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.error { "Failed to apply speech rate: ${e.message}" }
                    }
                }
            }
        }
        serviceScope.launch {
            readerPreferences.sleepTime().changes().collect {
                state.setSleepTime(it)
            }
        }
        serviceScope.launch {
            readerPreferences.sleepMode().changes().collect {
                state.setSleepMode(it)
            }
        }
        
        // Listen to Piper model selection changes
        serviceScope.launch {
            appPrefs.selectedPiperModel().changes().collect { modelId ->
                if (modelId.isNotEmpty()) {
                    loadSelectedVoiceModel()
                }
            }
        }
    }

    suspend fun startReading(bookId: Long, chapterId: Long, autoPlay: Boolean = false) {
        val book = bookRepo.findBookById(bookId)
        val chapter = chapterRepo.findChapterById(chapterId)
        val chapters = chapterRepo.findChaptersByBookId(bookId)
        
        Log.info { "TTS startReading - book: ${book?.title}, chapter: ${chapter?.name}, content size: ${chapter?.content?.size}, sourceId: ${book?.sourceId}" }

        if (chapter != null && book != null) {
            // Try to get the source/catalog
            val source = extensions.get(book.sourceId)
            
            if (source == null) {
                Log.warn { "Source not installed for book: ${book.title}. TTS will work with cached content only." }
            }
            
            state.setTtsBook(book)
            state.setTtsChapters(chapters)
            state.setTtsCatalog(source)
            state.setCurrentReadingParagraph(0)
            
            // Always set the chapter content if available
            if (chapter.isEmpty()) {
                Log.info { "Chapter is empty" }
                if (source != null) {
                    Log.info { "Attempting to load chapter content from source..." }
                    loadChapter(chapterId)
                } else {
                    Log.error { "Cannot load chapter content: source is not installed. Please install the source extension." }
                    // Set error state to show snackbar in UI
                    state.sourceNotInstalledError = true
                }
            } else {
                Log.info { "Chapter has content, setting directly. Content items: ${chapter.content.size}" }
                state.setTtsChapter(chapter)
                
                // Log the extracted content
                val content = state.ttsContent.value
                Log.info { "TTS content after setting chapter: ${content?.size} paragraphs" }
                
                // If source is not installed, set warning state
                if (source == null) {
                    state.sourceNotInstalledError = true
                }
            }
            
            // Load translated content if TTS with translated text is enabled
            loadTranslatedContentForTTS(chapterId)
            
            // Only auto-play if explicitly requested
            if (autoPlay) {
                startService(ACTION_PLAY)
            }
        } else {
            Log.error { "TTS startReading failed - book: ${book?.title}, chapter: ${chapter?.name}" }
        }
    }
    
    private suspend fun loadTranslatedContentForTTS(chapterId: Long) {
        // Check if TTS with translated text is enabled
        val useTTSWithTranslatedText = readerPreferences.useTTSWithTranslatedText().get()
        
        if (!useTTSWithTranslatedText) {
            state.setTranslatedTTSContent(null)
            return
        }
        
        // Get translation preferences
        val targetLanguage = readerPreferences.translatorTargetLanguage().get()
        val engineId = readerPreferences.translatorEngine().get()
        
        try {
            // Try to get translated chapter
            val translatedChapter = getTranslatedChapterUseCase.execute(
                chapterId = chapterId,
                targetLanguage = targetLanguage,
                engineId = engineId
            )
            
            if (translatedChapter != null) {
                // Extract text from translated content
                val translatedText = translatedChapter.translatedContent
                    .filterIsInstance<ireader.core.source.model.Text>()
                    .map { it.text }
                    .filter { it.isNotBlank() }
                    .map { it.trim() }
                
                state.setTranslatedTTSContent(translatedText)
                Log.info { "Loaded translated content for TTS: ${translatedText.size} paragraphs" }
            } else {
                state.setTranslatedTTSContent(null)
                Log.info { "No translated content available for TTS, will use original text" }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error{ "Error loading translated content for TTS" }
            state.setTranslatedTTSContent(null)
        }
    }

    fun startService(action: String) {
        serviceJob = serviceScope.launch {
            try {
                when (action) {
                    ACTION_STOP -> {
                        stopReading()
                    }
                    ACTION_PAUSE -> {
                        pauseReading()
                    }
                    ACTION_PLAY -> {
                        playReading()
                    }
                    ACTION_SKIP_NEXT -> {
                        skipToNextChapter()
                    }
                    ACTION_SKIP_PREV -> {
                        skipToPreviousChapter()
                    }
                    ACTION_NEXT_PAR -> {
                        nextParagraph()
                    }
                    ACTION_PREV_PAR -> {
                        previousParagraph()
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Desktop TTS error" }
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    private suspend fun playReading() {
        state.setPlaying(true)
        state.setStartTime(kotlin.time.Clock.System.now())
        readText()
    }

    private fun pauseReading() {
        state.setPlaying(false)
        
        // Pause audio playback (responds within 200ms as per requirements)
        if (!isSimulationMode) {
            audioEngine.pause()
        }
        
        // Pause Gradio audio if active - this will also complete the playAndWait coroutine
        gradioAdapter?.pause()
        gradioAudioPlayer?.pause()
        
        // Cancel speech and word boundary jobs
        speechJob?.cancel()
        wordBoundaryJob?.cancel()
        
        // Record feature usage
        usageAnalytics.recordFeatureUsage("pause_reading")
    }

    private fun stopReading() {
        state.setPlaying(false)
        
        // Stop audio playback and clear buffers
        if (!isSimulationMode) {
            audioEngine.stop()
        }
        
        // Stop Gradio audio if active
        gradioAdapter?.stop()
        gradioAudioPlayer?.stop()
        
        // Clear Gradio audio cache
        clearGradioAudioCache()
        
        // Cancel all jobs
        speechJob?.cancel()
        wordBoundaryJob?.cancel()
        
        // Terminate all tracked processes
        val terminatedCount = processTracker.terminateAllProcesses()
        if (terminatedCount > 0) {
            Log.info { "Terminated $terminatedCount processes during stop" }
        }
        
        // Reset state
        state.setCurrentReadingParagraph(0)
        state.currentWordBoundary = null
        speechJobStartParagraph = -1
    }

    private suspend fun skipToNextChapter() {
        val chapter = state.ttsChapter.value ?: return
        val chapters = state.ttsChapters.value
        val index = getChapterIndex(chapter, chapters)
        
        // Stop audio playback before loading new chapter
        if (!isSimulationMode) {
            audioEngine.stop()
        }
        
        // Stop Gradio audio if active
        gradioAdapter?.stop()
        gradioAudioPlayer?.stop()
        
        // Clear Gradio audio cache for new chapter
        clearGradioAudioCache()
        
        // Cancel ongoing jobs
        speechJob?.cancel()
        wordBoundaryJob?.cancel()
        
        // Clear word boundary state
        state.currentWordBoundary = null
        speechJobStartParagraph = -1
        
        if (index < chapters.lastIndex) {
            val nextChapter = chapters[index + 1]
            loadChapter(nextChapter.id)
            state.setCurrentReadingParagraph(0)
            
            // Load translated content for the new chapter
            loadTranslatedContentForTTS(nextChapter.id)
            
            // Start reading if playing (responds within 500ms as per requirements)
            if (state.isPlaying.value) {
                readText()
            }
        }
        
        // Record feature usage
        usageAnalytics.recordFeatureUsage("skip_next_chapter")
    }

    private suspend fun skipToPreviousChapter() {
        val chapter = state.ttsChapter.value ?: return
        val chapters = state.ttsChapters.value
        val index = getChapterIndex(chapter, chapters)
        
        // Stop audio playback before loading new chapter
        if (!isSimulationMode) {
            audioEngine.stop()
        }
        
        // Stop Gradio audio if active
        gradioAdapter?.stop()
        gradioAudioPlayer?.stop()
        
        // Clear Gradio audio cache for new chapter
        clearGradioAudioCache()
        
        // Cancel ongoing jobs
        speechJob?.cancel()
        wordBoundaryJob?.cancel()
        
        // Clear word boundary state
        state.currentWordBoundary = null
        speechJobStartParagraph = -1
        
        if (index > 0) {
            val prevChapter = chapters[index - 1]
            loadChapter(prevChapter.id)
            state.setCurrentReadingParagraph(0)
            
            // Load translated content for the new chapter
            loadTranslatedContentForTTS(prevChapter.id)
            
            // Start reading if playing (responds within 500ms as per requirements)
            if (state.isPlaying.value) {
                readText()
            }
        }
        
        // Record feature usage
        usageAnalytics.recordFeatureUsage("skip_previous_chapter")
    }

    private fun nextParagraph() {
        // Use translated content if available, otherwise use original content
        val translatedContent = state.translatedTTSContent.value
        val content = if (translatedContent != null && translatedContent.isNotEmpty()) {
            translatedContent
        } else {
            state.ttsContent.value
        }
        
        content?.let { paragraphs ->
            if (state.currentReadingParagraph.value < paragraphs.lastIndex) {
                val wasPlaying = state.isPlaying.value
                val oldParagraph = state.currentReadingParagraph.value
                
                // Cancel ongoing jobs FIRST to prevent race conditions
                val oldSpeechJob = speechJob
                speechJob = null
                oldSpeechJob?.cancel()
                wordBoundaryJob?.cancel()
                
                // Stop current audio playback
                if (!isSimulationMode) {
                    audioEngine.stop()
                }
                
                // Stop Gradio audio if active
                gradioAdapter?.stop()
                gradioAudioPlayer?.stop()
                
                // Clear word boundary state
                state.currentWordBoundary = null
                
                // Move to next paragraph
                val newParagraph = oldParagraph + 1
                state.setCurrentReadingParagraph(newParagraph)
                
                // Start reading if was playing (responds within 500ms as per requirements)
                if (wasPlaying) {
                    serviceScope.launch {
                        // Wait a bit for the old job to fully cancel
                        oldSpeechJob?.join()
                        readText()
                    }
                }
            }
        }
    }

    private fun previousParagraph() {
        // Use translated content if available, otherwise use original content
        val translatedContent = state.translatedTTSContent.value
        val content = if (translatedContent != null && translatedContent.isNotEmpty()) {
            translatedContent
        } else {
            state.ttsContent.value
        }
        
        content?.let { paragraphs ->
            if (state.currentReadingParagraph.value > 0) {
                val wasPlaying = state.isPlaying.value
                val oldParagraph = state.currentReadingParagraph.value
                
                // Cancel ongoing jobs FIRST to prevent race conditions
                val oldSpeechJob = speechJob
                speechJob = null
                oldSpeechJob?.cancel()
                wordBoundaryJob?.cancel()
                
                // Stop current audio playback
                if (!isSimulationMode) {
                    audioEngine.stop()
                }
                
                // Stop Gradio audio if active
                gradioAdapter?.stop()
                gradioAudioPlayer?.stop()
                
                // Clear word boundary state
                state.currentWordBoundary = null
                
                // Move to previous paragraph
                val newParagraph = oldParagraph - 1
                state.setCurrentReadingParagraph(newParagraph)
                
                // Start reading if was playing (responds within 500ms as per requirements)
                if (wasPlaying) {
                    serviceScope.launch {
                        // Wait a bit for the old job to fully cancel
                        oldSpeechJob?.join()
                        readText()
                    }
                }
            }
        }
    }

    private suspend fun readText() {
        // Use translated content if available, otherwise use original content
        val translatedContent = state.translatedTTSContent.value
        val content = if (translatedContent != null && translatedContent.isNotEmpty()) {
            translatedContent
        } else {
            state.ttsContent.value
        }
        
        if (content == null || content.isEmpty()) {
            return
        }
        
        val currentParagraph = state.currentReadingParagraph.value
        
        if (currentParagraph >= content.size) {
            handleEndOfChapter()
            return
        }

        val text = content[currentParagraph]
        
        if (text.isBlank()) {
            advanceToNextParagraph()
            return
        }
        
        state.setUtteranceId(currentParagraph.toString())
        
        // Track the paragraph index when this speechJob starts
        // This is used to detect manual navigation (user tapping next/prev)
        speechJobStartParagraph = currentParagraph
        
        // Note: Gradio prefetching is now handled inside readTextWithGradio()
        // to ensure it starts before audio generation
        
        // Pre-generate upcoming paragraphs for Kokoro (speeds up playback)
        if (currentEngine == TTSEngine.KOKORO && currentParagraph % 3 == 0) {
            serviceScope.launch {
                preGenerateParagraphs(5)
            }
        }

        speechJob = serviceScope.launch {
            try {
                when (currentEngine) {
                    TTSEngine.PIPER -> readTextWithPiper(text)
                    TTSEngine.KOKORO -> readTextWithKokoro(text)
                    TTSEngine.GRADIO -> readTextWithGradio(text)
                    TTSEngine.SIMULATION -> readTextSimulation(text)
                }
            } catch (e: CancellationException) {
                audioEngine.stop()
            } catch (e: Exception) {
                Log.error { "Error during speech: ${e.message}" }
                advanceToNextParagraph()
            }
        }
    }
    
    private suspend fun readTextWithPiper(text: String) {
        // Check if synthesizer is initialized
        if (!synthesizer.isInitialized()) {
            Log.error { "Synthesizer is not initialized! Falling back to simulation mode." }
            enableSimulationMode("Synthesizer not initialized")
            readTextSimulation(text)
            return
        }
        
        // Performance monitoring - start timing
        val startTime = System.currentTimeMillis()
        
        // Generate audio using Piper
        val audioResult = synthesizer.synthesize(text)
        
        // Performance monitoring - record metrics
        val synthesisTime = System.currentTimeMillis() - startTime
        
        audioResult.onSuccess { audioData ->
            // Record performance metrics
            val voiceId = state.selectedVoiceModel?.id ?: "unknown"
            performanceMonitor.recordSynthesis(
                textLength = text.length,
                audioSize = audioData.samples.size,
                durationMs = synthesisTime,
                voiceId = voiceId
            )
            
            // Record usage analytics (privacy-preserving)
            val language = state.selectedVoiceModel?.language ?: "unknown"
            // Calculate duration from audio data: samples / (sampleRate * channels * bytesPerSample)
            val bytesPerSample = when (audioData.format) {
                ireader.domain.services.tts_service.piper.AudioData.AudioFormat.PCM_16 -> 2
                ireader.domain.services.tts_service.piper.AudioData.AudioFormat.PCM_24 -> 3
                ireader.domain.services.tts_service.piper.AudioData.AudioFormat.PCM_32 -> 4
            }
            val durationMs = (audioData.samples.size.toLong() * 1000L) / (audioData.sampleRate * audioData.channels * bytesPerSample)
            usageAnalytics.recordVoiceUsage(
                language = language,
                durationMs = durationMs,
                characterCount = text.length
            )
            
            // Start word boundary tracking for text highlighting
            startWordBoundaryTracking(text)
            
            // Play generated audio - this will block until playback completes
            try {
                audioEngine.play(audioData)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Audio playback error: ${e.message}" }
            }
            
            // Check sleep time
            checkSleepTime()
            
            // Move to next paragraph if still playing
            if (state.isPlaying.value) {
                advanceToNextParagraph()
            }
        }.onFailure { error ->
            // Record error metrics
            val voiceId = state.selectedVoiceModel?.id
            val errorType = error::class.simpleName ?: "UnknownError"
            
            performanceMonitor.recordError(
                operation = "synthesis",
                errorType = errorType,
                voiceId = voiceId,
                errorMessage = error.message
            )
            
            // Record crash/error in analytics
            usageAnalytics.recordCrash(
                errorType = errorType,
                errorMessage = error.message,
                stackTrace = error.stackTraceToString(),
                context = mapOf(
                    "operation" to "synthesis",
                    "voice_language" to (state.selectedVoiceModel?.language ?: "unknown"),
                    "text_length" to text.length.toString()
                )
            )
            
            Log.error { "Speech synthesis failed: ${error.message}" }
            
            // Handle specific error types
            when (error) {
                is PiperException.SynthesisException -> {
                    Log.error { "Synthesis error: ${error.getUserMessage()}" }
                }
                is PiperException.ResourceException -> {
                    Log.error { "Resource error: ${error.getUserMessage()}" }
                    // May need to reload voice model or free resources
                }
                else -> {
                    Log.error { "Unexpected error during synthesis" }
                }
            }
            
            // Skip to next paragraph on synthesis failure
            advanceToNextParagraph()
        }
    }
    
    /**
     * Format float to specified decimal places
     */
    private fun Float.format(decimals: Int): String {
        return "%.${decimals}f".format(this)
    }
    
    private suspend fun readTextSimulation(text: String) {
        // Calculate reading time based on word count and speech rate
        val words = text.split("\\s+".toRegex())
        val wordsPerMinute = 150 * state.speechSpeed.value // Base reading speed
        val readingTimeMs = (words.size / wordsPerMinute * 60 * 1000).toLong()
        
        delay(readingTimeMs)
        
        // Check sleep time
        checkSleepTime()
        
        if (state.isPlaying.value) {
            advanceToNextParagraph()
        }
    }
    
    private suspend fun readTextWithKokoro(text: String) {
        try {
            Log.debug { "Synthesizing with Kokoro: text length=${text.length}" }
            
            // Get voice from preferences
            val voice = appPrefs.selectedKokoroVoice().get()
            
            // Check cache first
            val cachedAudio = audioCache.get(text, voice, state.speechSpeed.value)
            
            val audioData = if (cachedAudio != null) {
                Log.debug { "Using cached audio for Kokoro" }
                cachedAudio
            } else {
                // Synthesize with Kokoro
                val result = kokoroAdapter.synthesize(text, voice, state.speechSpeed.value)
                
                result.onSuccess { audio ->
                    // Cache the generated audio
                    audioCache.put(text, voice, state.speechSpeed.value, audio)
                }.getOrNull()
            }
            
            if (audioData != null) {
                Log.debug { "Kokoro synthesis successful: ${audioData.samples.size} bytes" }
                
                // Play generated audio
                try {
                    audioEngine.play(audioData)
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error { "Audio playback error: ${e.message}" }
                }
                
                // Check sleep time
                checkSleepTime()
                
                // Move to next paragraph if still playing
                if (state.isPlaying.value) {
                    advanceToNextParagraph()
                }
            } else {
                Log.error { "Kokoro synthesis failed" }
                advanceToNextParagraph()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Kokoro error: ${e.message}" }
            advanceToNextParagraph()
        }
    }
    
    /**
     * Read text using Gradio TTS with simplified flow:
     * 1. Start prefetching next paragraphs immediately
     * 2. Get cached audio or generate new for current
     * 3. Play and wait for ACTUAL completion (not pause)
     * 4. Ensure next paragraph is cached before advancing
     * 5. Advance to next paragraph
     */
    private suspend fun readTextWithGradio(text: String) {
        val adapter = gradioAdapter
        if (adapter == null) {
            configureGradioFromPreferences()
            if (gradioAdapter == null) {
                readTextSimulation(text)
                return
            }
        }
        
        val activeAdapter = gradioAdapter ?: return
        val currentParagraph = state.currentReadingParagraph.value
        
        // Get content early for prefetching
        val translatedContent = state.translatedTTSContent.value
        val content = if (translatedContent != null && translatedContent.isNotEmpty()) {
            translatedContent
        } else {
            state.ttsContent.value
        } ?: return
        
        try {
            // Check if cancelled or not playing before starting
            if (!kotlinx.coroutines.currentCoroutineContext().isActive || !state.isPlaying.value) {
                return
            }
            
            // Apply speed from preferences
            val speed = appPrefs.gradioTTSSpeed().get()
            activeAdapter.setSpeed(speed)
            
            // IMPORTANT: Start prefetching BEFORE we do anything else
            // This gives the prefetch jobs a head start
            startPrefetchingNextParagraphs(currentParagraph, content)
            
            // Try to get cached audio first
            var audioData = getCachedGradioAudio(currentParagraph)
            
            if (audioData != null) {
                Log.info { "CACHE HIT: Using cached audio for paragraph $currentParagraph" }
                gradioCache.remove(currentParagraph)
            } else {
                Log.info { "CACHE MISS: Generating audio for paragraph $currentParagraph" }
                audioData = activeAdapter.generateAudio(text)
            }
            
            // Check if cancelled after generation
            if (!kotlinx.coroutines.currentCoroutineContext().isActive) return
            
            if (audioData == null) {
                Log.error { "Failed to generate audio for paragraph $currentParagraph" }
                if (state.isPlaying.value && kotlinx.coroutines.currentCoroutineContext().isActive) {
                    advanceToNextParagraph()
                }
                return
            }
            
            // Play and wait for ACTUAL completion
            Log.info { "Playing paragraph $currentParagraph (${audioData.size} bytes)" }
            val success = activeAdapter.playAndWait(audioData)
            
            // If playback was stopped (not paused), don't advance
            if (!success) {
                Log.debug { "Playback stopped for paragraph $currentParagraph" }
                return
            }
            
            // Check if we should continue (not cancelled, still playing)
            if (!kotlinx.coroutines.currentCoroutineContext().isActive || !state.isPlaying.value) return
            
            // Check sleep time
            checkSleepTime()
            
            // Ensure next paragraph is cached before advancing
            val nextParagraph = currentParagraph + 1
            if (nextParagraph < content.size) {
                val cached = ensureNextParagraphCached(nextParagraph, content)
                Log.info { "Next paragraph $nextParagraph cached: $cached" }
            }
            
            // Move to next paragraph
            if (state.isPlaying.value && kotlinx.coroutines.currentCoroutineContext().isActive) {
                advanceToNextParagraph()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Gradio TTS error: ${e.message}" }
            if (state.isPlaying.value && kotlinx.coroutines.currentCoroutineContext().isActive) {
                advanceToNextParagraph()
            }
        }
    }
    
    /**
     * Start prefetching next paragraphs in background
     * This is called at the START of readTextWithGradio to give prefetch a head start
     */
    private fun startPrefetchingNextParagraphs(currentParagraph: Int, content: List<String>) {
        val adapter = gradioAdapter ?: return
        gradioCache.startPrefetching(
            currentParagraph = currentParagraph,
            content = content,
            scope = serviceScope,
            isPlaying = { state.isPlaying.value },
            generateAudio = { text -> adapter.generateAudio(text) },
            onStateChanged = { updateCacheState() },
        )
    }

    private fun updateCacheState() = gradioCache.syncToState(state)
    
    private suspend fun advanceToNextParagraph() {
        // Check if the paragraph was manually changed by user (next/prev button)
        // If so, don't auto-advance because the user already navigated
        val currentParagraph = state.currentReadingParagraph.value
        if (speechJobStartParagraph != -1 && currentParagraph != speechJobStartParagraph) {
            // Paragraph was changed externally (manual navigation), don't advance
            return
        }
        
        // Use translated content if available, otherwise use original content
        val translatedContent = state.translatedTTSContent.value
        val content = if (translatedContent != null && translatedContent.isNotEmpty()) {
            translatedContent
        } else {
            state.ttsContent.value
        } ?: return
        
        if (currentParagraph < content.lastIndex) {
            state.setCurrentReadingParagraph(currentParagraph + 1)
            readText()
        } else {
            handleEndOfChapter()
        }
    }
    
    private suspend fun handleEndOfChapter() {
        if (state.autoNextChapter.value) {
            skipToNextChapter()
        } else {
            stopReading()
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun checkSleepTime() {
        val lastCheckPref = state.startTime.value
        val currentSleepTime = state.sleepTime.value.minutes
        val now = kotlin.time.Clock.System.now()
        if (lastCheckPref != null && now - lastCheckPref > currentSleepTime && state.sleepMode.value) {
            stopReading()
        }
    }
    
    private suspend fun ensureNextParagraphCached(nextParagraph: Int, content: List<String>): Boolean {
        val adapter = gradioAdapter
        return gradioCache.ensureParagraphCached(
            paragraph = nextParagraph,
            content = content,
            generateAudio = adapter?.let { { text -> it.generateAudio(text) } },
            onStateChanged = { updateCacheState() },
        )
    }

    fun getCachedGradioAudio(paragraph: Int): ByteArray? = gradioCache.get(paragraph)

    fun clearGradioAudioCache() = gradioCache.clear()

    fun getCachedParagraphCount(): Int = gradioCache.count()

    fun getCachedParagraphIndices(): Set<Int> = gradioCache.cachedIndices()

    fun getPrefetchingParagraphIndices(): Set<Int> = gradioCache.prefetchingIndices()

    fun getGradioCacheSize(): Long = gradioCache.getSizeBytes()

    fun isParagraphCached(paragraph: Int): Boolean = gradioCache.isCached(paragraph)

    fun isParagraphPrefetching(paragraph: Int): Boolean = gradioCache.isPrefetching(paragraph)

    private suspend fun loadChapter(chapterId: Long) {
        val localChapter = chapterRepo.findChapterById(chapterId)
        val source = state.ttsCatalog.value ?: return

        if (localChapter != null && !localChapter.isEmpty()) {
            state.setTtsChapter(localChapter)
            chapterUseCase.updateLastReadTime(localChapter, updateDateFetched = false)
        } else if (localChapter != null) {
            remoteUseCases.getRemoteReadingContent(
                chapter = localChapter,
                source,
                onSuccess = { result ->
                    if (result.content.joinToString().length > 1) {
                        state.setTtsChapter(result)
                        chapterUseCase.updateLastReadTime(result, updateDateFetched = true)
                        chapterRepo.findChaptersByBookId(result.bookId).let { res ->
                            state.setTtsChapters(res)
                        }
                    }
                },
                onError = {
                    Log.error { "Failed to load chapter: $it" }
                }
            )
        }
    }

    private fun getChapterIndex(chapter: Chapter, chapters: List<Chapter>): Int {
        val chaptersIds = chapters.map { it.name }
        val index = chaptersIds.indexOfFirst { it == chapter.name }
        return if (index != -1) index else throw Exception("Invalid chapter")
    }

    /**
     * Select and persist a Piper voice model
     * This will save the selection to preferences and reload the model
     */
    suspend fun selectVoiceModel(modelId: String) = voiceModelDelegate.selectVoiceModel(modelId)

    suspend fun switchVoiceModel(modelId: String, resumePlayback: Boolean = false) =
        voiceModelDelegate.switchVoiceModel(modelId, resumePlayback)

    suspend fun downloadVoiceModel(modelId: String, onProgress: (Float) -> Unit = {}) =
        voiceModelDelegate.downloadVoiceModel(modelId, onProgress)

    suspend fun deleteVoiceModel(modelId: String) = voiceModelDelegate.deleteVoiceModel(modelId)

    suspend fun updateDownloadedModels() = voiceModelDelegate.updateDownloadedModels()
    
    /**
     * Save TTS settings to preferences
     * Called when user modifies speech rate, pitch, or volume
     */
    fun saveTTSSettings() {
        try {
            readerPreferences.speechRate().set(state.speechSpeed.value)
            readerPreferences.speechPitch().set(state.pitch.value)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Failed to save TTS settings: ${e.message}" }
        }
    }
    
    /**
     * Update speech rate and save to preferences
     */
    fun setSpeechRate(rate: Float) {
        state.setSpeechSpeed(rate)
        saveTTSSettings()
        
        // Apply to synthesizer if not in simulation mode
        if (!isSimulationMode) {
            try {
                synthesizer.setSpeechRate(rate)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Failed to apply speech rate: ${e.message}" }
            }
        }
        
        // Record feature usage
        usageAnalytics.recordFeatureUsage("adjust_speech_rate")
    }
    
    /**
     * Update pitch and save to preferences
     */
    fun setPitch(pitch: Float) {
        state.setPitch(pitch)
        saveTTSSettings()
        
        // Note: Piper may not support runtime pitch changes
        // This is saved for future use or other TTS engines
    }

    /**
     * Get performance metrics for monitoring
     */
    fun getPerformanceMetrics(): ireader.domain.services.tts_service.piper.PerformanceMetrics {
        return performanceMonitor.getMetrics()
    }
    
    /**
     * Get performance report
     */
    fun getPerformanceReport(): ireader.domain.services.tts_service.piper.PerformanceReport {
        return performanceMonitor.generateReport()
    }
    
    /**
     * Reset performance metrics
     */
    fun resetPerformanceMetrics() {
        performanceMonitor.reset()
        Log.info { "Performance metrics reset" }
    }
    
    /**
     * Get usage analytics summary
     */
    fun getAnalyticsSummary(): ireader.domain.services.tts_service.piper.AnalyticsSummary {
        return usageAnalytics.generateSummary()
    }
    
    /**
     * Export analytics data
     */
    fun exportAnalyticsData(): ireader.domain.services.tts_service.piper.AnalyticsExport {
        return usageAnalytics.exportData()
    }
    
    /**
     * Clear analytics data
     */
    fun clearAnalyticsData() {
        usageAnalytics.clearAllData()
        Log.info { "Analytics data cleared" }
    }
    
    /**
     * Record feature usage for analytics
     */
    fun recordFeatureUsage(featureName: String) {
        usageAnalytics.recordFeatureUsage(featureName)
    }
    
    /**
     * Enable streaming synthesis for long texts
     * This processes text in chunks to improve responsiveness
     */
    suspend fun enableStreamingSynthesis(enabled: Boolean) {
        // Store preference for streaming synthesis
        // This would be used in readTextWithPiper to decide whether to use
        // synthesizer.synthesize() or synthesizer.synthesizeStream()
        Log.info { "Streaming synthesis ${if (enabled) "enabled" else "disabled"}" }
    }
    
    /**
     * Get current voice model information
     */
    fun getCurrentVoiceInfo(): VoiceInfo? {
        val model = state.selectedVoiceModel ?: return null
        
        return VoiceInfo(
            modelId = model.id,
            name = model.name,
            language = model.language,
            isDownloaded = model.isDownloaded,
            isActive = !isSimulationMode
        )
    }
    
    /**
     * Get TTS service status
     */
    fun getServiceStatus(): ServiceStatus {
        return ServiceStatus(
            isInitialized = !isSimulationMode,
            isPlaying = state.isPlaying.value,
            currentVoice = getCurrentVoiceInfo(),
            performanceMetrics = getPerformanceMetrics(),
            simulationMode = isSimulationMode
        )
    }
    
    /**
     * Get current TTS engine
     */
    fun getCurrentEngine(): TTSEngine {
        return currentEngine
    }
    
    /**
     * Set TTS engine
     */
    fun setEngine(engine: TTSEngine) {
        when (engine) {
            TTSEngine.PIPER -> {
                if (synthesizer.isInitialized()) {
                    currentEngine = TTSEngine.PIPER
                    isSimulationMode = false
                    Log.info { "Switched to Piper TTS" }
                } else {
                    Log.warn { "Piper not available" }
                }
            }
            TTSEngine.KOKORO -> {
                if (kokoroAvailable) {
                    currentEngine = TTSEngine.KOKORO
                    isSimulationMode = false
                    Log.info { "Switched to Kokoro TTS" }
                } else {
                    Log.warn { "Kokoro not available. Please install from TTS Manager." }
                }
            }
            TTSEngine.GRADIO -> {
                // Try to configure from preferences if not already available
                if (!gradioAvailable || gradioPlayer == null) {
                    Log.info { "Gradio not available, trying to configure from preferences..." }
                    configureGradioFromPreferences()
                }
                
                if (gradioAvailable && gradioPlayer != null) {
                    currentEngine = TTSEngine.GRADIO
                    isSimulationMode = false
                    Log.info { "Switched to Gradio TTS: ${activeGradioConfig?.name}" }
                } else {
                    Log.warn { "Gradio TTS not available. Please configure in TTS Settings." }
                }
            }
            TTSEngine.SIMULATION -> {
                currentEngine = TTSEngine.SIMULATION
                isSimulationMode = true
                Log.info { "Switched to Simulation mode" }
            }
        }
    }
    
    /**
     * Configure Generic Gradio TTS with a configuration using the new GradioTTSPlayer
     */
    fun configureGradio(config: GradioTTSConfig?) {
        if (config != null && config.spaceUrl.isNotEmpty() && config.enabled) {
            // Cleanup old player
            gradioPlayer?.release()
            gradioAudioPlayer?.release()
            
            // Resolve shared DomainHttpClient
            val httpClient = domainHttpClient
            val audioPlayer = DesktopGradioAudioPlayer()
            val adapter = GradioTTSEngineAdapter(
                config = config,
                httpClient = httpClient,
                audioPlayer = audioPlayer,
            )
            gradioHttpClient = httpClient
            gradioAudioPlayer = audioPlayer
            gradioAdapter = adapter
            gradioPlayer = ireader.domain.services.tts_service.player.GradioTTSPlayer(
                audioGenerator = adapter,
                audioPlayer = adapter,
                config = config,
                prefetchCount = 3,
            )
            
            activeGradioConfig = config
            gradioAvailable = true
            Log.info { "Gradio TTS configured with new player: ${config.name} (${config.spaceUrl})" }
        } else {
            // Cleanup all Gradio components
            gradioPlayer?.release()
            gradioAdapter?.release()
            gradioAudioPlayer?.release()
            gradioPlayer = null
            gradioAdapter = null
            gradioHttpClient = null
            gradioAudioPlayer = null
            activeGradioConfig = null
            gradioAvailable = false
            Log.info { "Gradio TTS disabled" }
        }
    }
    
    /**
     * Configure Gradio TTS from preferences
     */
    fun configureGradioFromPreferences() {
        val useGradioTTS = appPrefs.useGradioTTS().get()
        val activeConfigId = appPrefs.activeGradioConfigId().get()
        
        if (useGradioTTS && activeConfigId.isNotEmpty()) {
            val config = loadGradioConfig(activeConfigId)
            configureGradio(config)
        } else {
            configureGradio(null)
        }
    }
    
    /**
     * Load Gradio TTS configuration from preferences.
     * Uses GradioTTSManager as the single source of truth for all configs
     * (presets, plugins, and custom configs).
     */
    private fun loadGradioConfig(configId: String): GradioTTSConfig? {
        return try {
            // Use GradioTTSManager as single source of truth
            gradioTTSManager.getConfigByIdOrPreset(configId)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Failed to load Gradio config: ${e.message}" }
            GradioTTSPresets.getPresetById(configId)
        }
    }
    
    /**
     * Get list of available engines
     */
    fun getAvailableEngines(): List<TTSEngine> {
        return buildList {
            if (synthesizer.isInitialized()) add(TTSEngine.PIPER)
            if (kokoroAvailable) add(TTSEngine.KOKORO)
            if (gradioAvailable) add(TTSEngine.GRADIO)
            add(TTSEngine.SIMULATION)
        }
    }
    
    /**
     * Check Kokoro availability on-demand (only when needed)
     * This is called when opening TTS settings screen
     */
    suspend fun checkKokoroAvailability(): Boolean = withContext(Dispatchers.IO) {
        try {
            val kokoroDir = java.io.File(ireader.core.storage.AppDir, "kokoro/kokoro-tts")
            
            if (kokoroDir.exists() && kokoroDir.listFiles()?.isNotEmpty() == true) {
                Log.info { "Found Kokoro repository, checking if fully installed..." }
                
                // Check if dependencies are installed
                val pythonCheck = ProcessBuilder(
                    "python", "-m", "kokoro", "--help"
                ).directory(kokoroDir)
                    .redirectErrorStream(true)
                    .start()
                
                val checkCompleted = pythonCheck.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)
                val output = pythonCheck.inputStream.bufferedReader().readText()
                
                if (checkCompleted && pythonCheck.exitValue() == 0 && output.contains("--voice")) {
                    kokoroAvailable = true
                    Log.info { "Kokoro TTS available (fully installed)" }
                    return@withContext true
                } else {
                    Log.info { "Kokoro repository found but not fully installed" }
                    return@withContext false
                }
            } else {
                Log.info { "Kokoro not installed" }
                return@withContext false
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.debug { "Kokoro check: ${e.message}" }
            return@withContext false
        }
    }
    

    
    /**
     * Pre-generate audio for upcoming paragraphs
     * This speeds up playback by generating audio in advance
     */
    suspend fun preGenerateParagraphs(count: Int = 5) =
        chapterAudioDelegate.preGenerateParagraphs(count)

    suspend fun downloadChapterAudio(
        chapterId: Long,
        onProgress: (Int, Int) -> Unit = { _, _ -> },
    ): Result<java.io.File> = chapterAudioDelegate.downloadChapterAudio(chapterId, onProgress)

    fun getDownloadedChapters(): List<ChapterAudioDownloader.ChapterAudioInfo> =
        chapterAudioDelegate.getDownloadedChapters()

    fun deleteChapterAudio(chapterId: Long): Boolean =
        chapterAudioDelegate.deleteChapterAudio(chapterId)

    suspend fun getCacheStats(): TTSAudioCache.CacheStats = chapterAudioDelegate.getCacheStats()

    suspend fun clearCache() = chapterAudioDelegate.clearCache()
    
    /**
     * Get maximum concurrent TTS processes setting
     */
    fun getMaxConcurrentProcesses(): Int {
        return appPrefs.maxConcurrentTTSProcesses().get()
    }
    
    /**
     * Set maximum concurrent TTS processes (1-8)
     * Applies to Kokoro and Maya engines
     */
    fun setMaxConcurrentProcesses(max: Int) {
        val clamped = max.coerceIn(1, 8)
        appPrefs.maxConcurrentTTSProcesses().set(clamped)
        
        // Update Kokoro engine if initialized
        if (kokoroAvailable) {
            kokoroEngine.setMaxConcurrentProcesses(clamped)
        }
        
        // TODO: Update Maya engine when implemented
        
        Log.info { "Max concurrent TTS processes set to: $clamped" }
    }
    
    fun shutdown() {
        Log.info { "Shutting down DesktopTTSService" }
        
        // Shutdown monitoring and analytics (generates final reports)
        performanceMonitor.shutdown()
        usageAnalytics.shutdown()
        
        // Stop reading and cancel all jobs
        stopReading()
        serviceJob?.cancel()
        speechJob?.cancel()
        wordBoundaryJob?.cancel()
        
        // Cancel cleanup job
        processMonitor.stop()
        
        // Terminate all tracked processes before shutting down engines
        val terminatedCount = processTracker.terminateAllProcesses()
        if (terminatedCount > 0) {
            Log.info { "Terminated $terminatedCount tracked processes during shutdown" }
        }
        
        // Shutdown Piper components to release native resources
        if (!isSimulationMode) {
            try {
                synthesizer.shutdown()
                audioEngine.shutdown()
                Log.info { "Piper components shutdown successfully" }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Error shutting down Piper components: ${e.message}" }
            }
        }
        
        // Shutdown Kokoro and kill all Python processes
        if (kokoroAvailable) {
            try {
                Log.info { "Shutting down Kokoro TTS..." }
                kokoroAdapter.shutdown()
                Log.info { "Kokoro TTS shutdown successfully" }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Error shutting down Kokoro: ${e.message}" }
            }
        }
        
        // Shutdown Gradio TTS components
        if (gradioAvailable) {
            try {
                Log.info { "Shutting down Gradio TTS..." }
                gradioPlayer?.release()
                gradioAdapter?.release()
                gradioAudioPlayer?.release()
                gradioPlayer = null
                gradioAdapter = null
                gradioHttpClient = null
                gradioAudioPlayer = null
                gradioAvailable = false
                Log.info { "Gradio TTS shutdown successfully" }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Error shutting down Gradio: ${e.message}" }
            }
        }
        
        Log.info { "DesktopTTSService shutdown complete" }
    }
}

/**
 * Voice information data class
 */
data class VoiceInfo(
    val modelId: String,
    val name: String,
    val language: String,
    val isDownloaded: Boolean,
    val isActive: Boolean
)

/**
 * Service status data class
 */
data class ServiceStatus(
    val isInitialized: Boolean,
    val isPlaying: Boolean,
    val currentVoice: VoiceInfo?,
    val performanceMetrics: ireader.domain.services.tts_service.piper.PerformanceMetrics,
    val simulationMode: Boolean
)
