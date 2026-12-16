package ireader.presentation.core.ui

import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.animations.slideInVertically
import ireader.presentation.ui.component.animations.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import ireader.core.icons.Icons
import ireader.core.icons.filled.Download
import ireader.core.icons.filled.DownloadDone
import ireader.core.icons.filled.Fullscreen
import ireader.core.icons.filled.FullscreenExit
import ireader.core.icons.filled.Place
import ireader.core.icons.filled.PlayArrow
import ireader.core.icons.filled.Settings
import ireader.core.icons.filled.Sort
import ireader.core.icons.filled.Timer
import ireader.core.icons.filled.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ireader.core.log.Log
import ireader.core.source.model.Text
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.models.entities.Chapter
import ireader.domain.preferences.prefs.AppPreferences
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.services.common.TranslationService
import ireader.domain.services.common.TranslationStatus
import ireader.domain.services.processstate.ProcessStateManager
import ireader.domain.services.processstate.TTSProcessState
import ireader.domain.services.tts_service.GradioTTSManager
import ireader.domain.services.tts_service.local.LocalTTSManager
import ireader.domain.services.tts_service.TTSChapterCache
import ireader.domain.services.tts_service.TTSChapterDownloadManager
import ireader.domain.services.tts_service.TTSTextMerger
import ireader.domain.services.tts_service.createTTSDownloadIntentProvider
import ireader.domain.services.chapter.ChapterNotifier
import ireader.domain.services.tts_service.v2.EngineType
import ireader.domain.services.tts_service.v2.GradioConfig
import ireader.domain.services.tts_service.v2.TTSController
import ireader.domain.services.tts_service.v2.TTSNotificationUseCase
import ireader.domain.services.tts_service.v2.TTSPreferencesUseCase
import ireader.domain.services.tts_service.v2.TTSSleepTimerUseCase
import ireader.domain.services.tts_service.v2.TTSV2ServiceStarter
import ireader.domain.usecases.translate.TranslationEnginesManager
import ireader.domain.usecases.translation.GetAllTranslationsForChapterUseCase
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.content
import ireader.i18n.resources.exit_fullscreen
import ireader.i18n.resources.find_current_chapter
import ireader.i18n.resources.no_chapters_available
import ireader.i18n.resources.reverse
import ireader.i18n.resources.text_to_speech
import ireader.presentation.core.IModalDrawer
import ireader.presentation.core.LocalNavigator
import ireader.presentation.core.NavigationRoutes
import ireader.presentation.core.safePopBackStack
import ireader.presentation.ui.component.IBackHandler
import ireader.presentation.ui.component.IScaffold
import ireader.presentation.ui.component.components.ChapterRow
import ireader.presentation.ui.component.isTableUi
import ireader.presentation.ui.component.list.scrollbars.IVerticalFastScroller
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.reusable_composable.BigSizeTextComposable
import ireader.presentation.ui.component.reusable_composable.TopAppBarBackButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.tts.CommonTTSActions
import ireader.presentation.ui.home.tts.CommonTTSScreenState
import ireader.presentation.ui.home.tts.SentenceHighlighter
import ireader.presentation.ui.home.tts.TTSContentDisplay
import ireader.presentation.ui.home.tts.TTSEngineSettingsScreen
import ireader.presentation.ui.home.tts.TTSVoiceSelectionScreen
import ireader.presentation.ui.home.tts.v2.SleepTimerDialog
import ireader.presentation.ui.home.tts.v2.TTSDisplayMode
import ireader.presentation.ui.home.tts.v2.TTSV2ViewModelFactory
import ireader.presentation.ui.home.tts.v2.shouldPauseOnExit
import ireader.presentation.ui.home.tts.v2.ttsFullscreenModifier
import ireader.presentation.ui.tts.components.SpotifyLikeTTSPlayer
import ireader.presentation.ui.tts.components.TTSSettingsDrawer
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

import ireader.presentation.ui.component.animations.openRespectingPolicy
import ireader.presentation.ui.component.animations.closeRespectingPolicy
import ireader.presentation.ui.component.animations.scrollToPageRespectingPolicy
/**
 * TTS V2 Screen Spec - Full-featured TTS screen using v2 architecture
 * 
 * Features:
 * - Clean architecture with single source of truth (TTSState)
 * - Command pattern for all interactions
 * - CommonTTSScreen UI components
 * - Sleep timer, notifications, preferences integration
 * - Chapter drawer for navigation
 * - Settings panel with all TTS options
 * - Translation support with auto-translate next chapter
 * - Sentence highlighting with WPM calibration
 * - Download chapter audio (for Gradio TTS)
 * - Fullscreen mode with tap-to-reveal controls
 */
class TTSV2ScreenSpec(
    val bookId: Long,
    val chapterId: Long,
    val sourceId: Long,
    val readingParagraph: Int = 0
) {
    @OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
    @Composable
    fun Content() {
        val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
        val navController = requireNotNull(LocalNavigator.current) { "LocalNavigator not provided" }
        val scope = rememberCoroutineScope()
        val isTabletOrDesktop = isTableUi()
        
        // Inject dependencies
        val controller: TTSController = koinInject()
        val sleepTimerUseCase: TTSSleepTimerUseCase = koinInject()
        val notificationUseCase: TTSNotificationUseCase = koinInject()
        val preferencesUseCase: TTSPreferencesUseCase = koinInject()
        val readerPreferences: ReaderPreferences = koinInject()
        val appPreferences: AppPreferences = koinInject()
        val chapterRepository: ChapterRepository = koinInject()
        val getAllTranslationsUseCase: GetAllTranslationsForChapterUseCase = koinInject()
        val translationService: TranslationService = koinInject()
        val translationEnginesManager: TranslationEnginesManager = koinInject()
        val downloadManager: TTSChapterDownloadManager = koinInject()
        val chapterCache: TTSChapterCache = koinInject()
        val serviceStarter: TTSV2ServiceStarter = koinInject()
        val gradioTTSManager: GradioTTSManager = koinInject()
        val localTTSManager: LocalTTSManager = koinInject()
        val processStateManager: ProcessStateManager = koinInject()
        val chapterNotifier: ChapterNotifier = koinInject()
        val trackReadingProgressUseCase: ireader.domain.usecases.statistics.TrackReadingProgressUseCase = koinInject()
        
        // Set up platform-specific intents for notification actions
        LaunchedEffect(Unit) {
            val intentProvider = createTTSDownloadIntentProvider()
            downloadManager.pauseIntent = intentProvider.getPauseIntent()
            downloadManager.cancelIntent = intentProvider.getCancelIntent()
        }
        
        // Download state
        val downloadProgress by downloadManager.progress.collectAsState()
        val downloadState by downloadManager.state.collectAsState()
        
        // Create ViewModel
        val viewModel = remember {
            TTSV2ViewModelFactory(
                controller = controller,
                sleepTimerUseCase = sleepTimerUseCase,
                notificationUseCase = notificationUseCase,
                preferencesUseCase = preferencesUseCase
            ).create()
        }
        
        // Collect v2 state
        val state by viewModel.adapter.state.collectAsState()
        val isPlaying by viewModel.adapter.isPlaying.collectAsState()
        val isLoading by viewModel.adapter.isLoading.collectAsState()
        val currentParagraph by remember(viewModel.adapter) {
            viewModel.adapter.currentParagraph.debounce(50)
        }.collectAsState(initial = 0)
        val previousParagraph by remember(viewModel.adapter) {
            viewModel.adapter.previousParagraph.debounce(50)
        }.collectAsState(initial = 0)
        
        // Chapter drawer state
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        var chapters by remember { mutableStateOf<List<Chapter>>(emptyList()) }
        var chaptersAscending by remember { mutableStateOf(true) }
        
        // Settings drawer state
        val settingsDrawerState = rememberDrawerState(DrawerValue.Closed)
        
        // Local UI state
        var immersiveMode by remember { mutableStateOf(readerPreferences.ttsImmersiveMode().get()) }
        var displayMode by rememberSaveable {
            mutableStateOf(if (immersiveMode) TTSDisplayMode.Fullscreen else TTSDisplayMode.Standard)
        }
        val fullScreenMode = displayMode == TTSDisplayMode.Fullscreen
        var showEngineSettings by remember { mutableStateOf(false) }
        var showVoiceSelection by remember { mutableStateOf(false) }
        var showSleepTimerDialog by remember { mutableStateOf(false) }
        var pauseOnExit by remember { mutableStateOf(readerPreferences.ttsPauseOnExit().get()) }

        // Pause only on a back action, not during rotation or when the app goes into the background.
        val leavePlayer: () -> Unit = {
            if (controller.state.value.shouldPauseOnExit(pauseOnExit, bookId)) {
                viewModel.adapter.pause()
            }
            navController.safePopBackStack()
        }
        val controlsObscured = drawerState.isOpen || settingsDrawerState.isOpen ||
            showEngineSettings || showVoiceSelection || showSleepTimerDialog
        IBackHandler(enabled = pauseOnExit && !controlsObscured, onBack = leavePlayer)
        val fullscreenModifier = ttsFullscreenModifier(displayMode, isPlaying, controlsObscured) {
            displayMode = it
        }
        
        // Translation state
        var isTranslatingChapter by remember { mutableStateOf(false) }
        var autoTranslateNextChapter by remember { mutableStateOf(readerPreferences.autoTranslateNextChapter().get()) }
        val readTranslatedText by readerPreferences.useTTSWithTranslatedText().changes().collectAsState(
            initial = readerPreferences.useTTSWithTranslatedText().get()
        )
        
        // Settings state from preferences
        var useCustomColors by remember { mutableStateOf(readerPreferences.ttsUseCustomColors().get()) }
        var customBackgroundColor by remember { 
            mutableStateOf(Color((readerPreferences.ttsBackgroundColor().get() and 0xFFFFFFFF).toInt()))
        }
        var customTextColor by remember { 
            mutableStateOf(Color((readerPreferences.ttsTextColor().get() and 0xFFFFFFFF).toInt()))
        }
        var currentParagraphColor by remember {
            mutableStateOf(Color((readerPreferences.ttsCurrentParagraphColor().get() and 0xFFFFFFFF).toInt()))
        }
        var currentParagraphHighlightColor by remember {
            mutableStateOf(Color((readerPreferences.ttsCurrentParagraphHighlightColor().get() and 0xFFFFFFFF).toInt()))
        }
        var otherTextColor by remember {
            mutableStateOf(Color((readerPreferences.ttsOtherTextColor().get() and 0xFFFFFFFF).toInt()))
        }
        var fontSize by remember { mutableStateOf(readerPreferences.ttsFontSize().get()) }
        var textAlignment by remember { 
            val savedAlignment = readerPreferences.ttsTextAlignment().get()
            mutableStateOf(
                when (savedAlignment) {
                    ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment.Left -> TextAlign.Start
                    ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment.Center -> TextAlign.Center
                    ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment.Right -> TextAlign.End
                    ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment.Justify -> TextAlign.Justify
                    else -> TextAlign.Start
                }
            )
        }
        var sleepModeEnabled by remember { mutableStateOf(readerPreferences.sleepMode().get()) }
        var sleepTimeMinutes by remember { mutableStateOf(readerPreferences.sleepTime().get().toInt()) }
        var sentenceHighlightEnabled by remember { mutableStateOf(readerPreferences.ttsSentenceHighlight().get()) }
        
        // Content filter state
        var contentFilterEnabled by remember { mutableStateOf(readerPreferences.contentFilterEnabled().get()) }
        var contentFilterPatterns by remember { mutableStateOf(readerPreferences.contentFilterPatterns().get()) }
        
        // Gradio TTS state - observe changes to react when user changes config in settings
        val useGradioTTS by appPreferences.useGradioTTS().changes().collectAsState(
            initial = appPreferences.useGradioTTS().get()
        )
        val savedGradioConfigId by appPreferences.activeGradioConfigId().changes().collectAsState(
            initial = appPreferences.activeGradioConfigId().get()
        )
        // Use default preset if no config is saved - derivedStateOf for efficient updates
        val activeGradioConfigId by remember {
            derivedStateOf { savedGradioConfigId.ifEmpty { "coqui_ireader" } }
        }

        // Local Server TTS state
        val useLocalTTS by appPreferences.useLocalTTS().changes().collectAsState(
            initial = appPreferences.useLocalTTS().get()
        )
        
        // Selected Piper voice model - observe changes to display in UI
        val selectedPiperModel by appPreferences.selectedPiperModel().changes().collectAsState(
            initial = appPreferences.selectedPiperModel().get()
        )
        // Always consider configured since we have a default preset - derivedStateOf for efficiency
        val isGradioConfigured by remember {
            derivedStateOf { activeGradioConfigId.isNotEmpty() }
        }
        
        // Chunk mode settings - observe changes to re-chunk when user changes word count
        val mergeWordsRemote by readerPreferences.ttsMergeWordsRemote().changes().collectAsState(
            initial = readerPreferences.ttsMergeWordsRemote().get()
        )
        val mergeWordsNative by readerPreferences.ttsMergeWordsNative().changes().collectAsState(
            initial = readerPreferences.ttsMergeWordsNative().get()
        )
        
        // Cache state
        val isChapterCached by remember(state.chapter?.id, state.paragraphs) {
            derivedStateOf { 
                val chId = state.chapter?.id ?: return@derivedStateOf false
                if (chapterCache.isCached(chId)) return@derivedStateOf true
                val cachedChunks = chapterCache.getCachedChunkIndices(chId)
                cachedChunks.isNotEmpty()
            }
        }
        
        val isChapterFullyCached by remember(state.chapter?.id, state.paragraphs) {
            derivedStateOf {
                val chId = state.chapter?.id ?: return@derivedStateOf false
                if (chapterCache.isCached(chId)) return@derivedStateOf true
                val totalChunks = if (mergeWordsRemote > 0 && state.paragraphs.isNotEmpty()) {
                    TTSTextMerger.mergeParagraphs(state.paragraphs, mergeWordsRemote).size
                } else {
                    state.paragraphs.size
                }
                if (totalChunks > 0) {
                    chapterCache.areAllChunksCached(chId, totalChunks)
                } else {
                    false
                }
            }
        }
        
        // Use derivedStateOf to avoid recomposition when downloadState changes to unrelated values
        val isDownloading by remember {
            derivedStateOf {
                downloadState == TTSChapterDownloadManager.DownloadState.DOWNLOADING ||
                    downloadState == TTSChapterDownloadManager.DownloadState.PAUSED
            }
        }
        
        // WPM Calibration state (rolling average)
        var calibratedWPM by remember { mutableStateOf<Float?>(null) }
        var isCalibrated by remember { mutableStateOf(false) }
        var lastParagraphStartTime by remember { mutableStateOf(0L) }
        var lastParagraphWordCount by remember { mutableStateOf(0) }
        var lastParagraphIndex by remember { mutableStateOf(-1) }
        var wpmHistory by remember { mutableStateOf(listOf<Float>()) }
        
        // Memoize colors
        val backgroundColor by remember(useCustomColors, customBackgroundColor) {
            derivedStateOf { if (useCustomColors) customBackgroundColor else Color.Unspecified }
        }
        val resolvedBackgroundColor = if (backgroundColor == Color.Unspecified) 
            MaterialTheme.colorScheme.background else backgroundColor
        
        val textColor by remember(useCustomColors, customTextColor) {
            derivedStateOf { if (useCustomColors) customTextColor else Color.Unspecified }
        }
        val resolvedTextColor = if (textColor == Color.Unspecified) 
            MaterialTheme.colorScheme.onBackground else textColor
        
        val lazyListState = rememberLazyListState()
        
        // Page mode state
        var pageMode by remember { mutableStateOf(false) }
        
        // Compute page count for pager: use chunk count when chunk mode is active, else paragraph count
        val chunkModeActive = state.chunkModeEnabled && state.totalChunks > 0
        val pageCount = if (chunkModeActive) state.totalChunks else state.paragraphs.size
        val currentPageIndex = if (chunkModeActive) state.currentChunkIndex else currentParagraph
        
        val pagerState = if (pageMode && pageCount > 0) {
            rememberPagerState(
                initialPage = currentPageIndex.coerceIn(0, pageCount - 1),
                pageCount = { pageCount }
            )
        } else null
        
        // Collect sleep timer state
        val sleepTimerState by viewModel.sleepTimerState?.collectAsState()
            ?: remember { mutableStateOf(null) }

        
        // Initialize TTS and load content
        LaunchedEffect(bookId, chapterId) {
            Log.warn { "TTSV2ScreenSpec: Loading chapter bookId=$bookId, chapterId=$chapterId" }
            
            // Load chapters list for drawer
            try {
                chapters = chapterRepository.findChaptersByBookId(bookId)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "TTSV2ScreenSpec: Failed to load chapters: ${e.message}" }
            }
            
            // Check if controller already has this EXACT book/chapter loaded (e.g., coming from notification)
            // IMPORTANT: Must check BOTH bookId AND chapterId to avoid showing stale data from different book
            val currentState = controller.state.value
            val sameBook = currentState.book?.id == bookId
            val sameChapter = currentState.chapter?.id == chapterId
            val hasContent = currentState.paragraphs.isNotEmpty()
            val alreadyLoaded = sameBook && sameChapter && hasContent
            
            if (alreadyLoaded) {
                Log.warn { "TTSV2ScreenSpec: Same book/chapter already loaded in controller, skipping reload" }
                // Just load translations if needed
                if (readTranslatedText) {
                    try {
                        val translations = getAllTranslationsUseCase.execute(chapterId)
                        if (translations.isNotEmpty()) {
                            val latestTranslation = translations.maxByOrNull { it.updatedAt }
                            latestTranslation?.let { translation ->
                                val translatedStrings = translation.translatedContent
                                    .filterIsInstance<Text>()
                                    .map { it.text }
                                    .filter { it.isNotBlank() }
                                if (translatedStrings.isNotEmpty()) {
                                    viewModel.adapter.setTranslatedContent(translatedStrings)
                                    viewModel.adapter.setShowTranslation(true)
                                }
                            }
                        } else {
                            // Automatically queue translation for current chapter
                            val engineId = translationEnginesManager.get().id
                            val sourceLang = readerPreferences.translatorOriginLanguage().get()
                            val targetLang = readerPreferences.translatorTargetLanguage().get()
                            translationService.queueChapters(
                                bookId = bookId,
                                chapterIds = listOf(chapterId),
                                sourceLanguage = sourceLang,
                                targetLanguage = targetLang,
                                engineId = engineId,
                                bypassWarning = true,
                                priority = true
                            )
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.warn { "TTSV2ScreenSpec: Translation not available: ${e.message}" }
                    }
                }
                
                // Ensure chunk mode is enabled if not already enabled (for both Gradio and Native TTS)
                if (!currentState.chunkModeEnabled) {
                    if (useGradioTTS && mergeWordsRemote > 0) {
                        Log.warn { "TTSV2ScreenSpec: Re-enabling chunk mode with $mergeWordsRemote words (was disabled)" }
                        viewModel.adapter.enableChunkMode(mergeWordsRemote)
                    } else if (!useGradioTTS && mergeWordsNative > 0) {
                        Log.warn { "TTSV2ScreenSpec: Re-enabling chunk mode for native TTS with $mergeWordsNative words (was disabled)" }
                        viewModel.adapter.enableChunkMode(mergeWordsNative)
                    }
                }
            } else {
                // Clear existing translation state
                viewModel.adapter.setTranslatedContent(null)
                viewModel.adapter.setShowTranslation(false)
                
                // Load translation BEFORE starting TTS
                var translatedStringsToUse: List<String>? = null
                if (readTranslatedText) {
                    try {
                        val translations = getAllTranslationsUseCase.execute(chapterId)
                        if (translations.isNotEmpty()) {
                            val latestTranslation = translations.maxByOrNull { it.updatedAt }
                            latestTranslation?.let { translation ->
                                val translatedStrings = translation.translatedContent
                                    .filterIsInstance<Text>()
                                    .map { it.text }
                                    .filter { it.isNotBlank() }
                                if (translatedStrings.isNotEmpty()) {
                                    translatedStringsToUse = translatedStrings
                                    viewModel.adapter.setTranslatedContent(translatedStrings)
                                    viewModel.adapter.setShowTranslation(true)
                                }
                            }
                        } else {
                            // Automatically queue translation for current chapter
                            val engineId = translationEnginesManager.get().id
                            val sourceLang = readerPreferences.translatorOriginLanguage().get()
                            val targetLang = readerPreferences.translatorTargetLanguage().get()
                            translationService.queueChapters(
                                bookId = bookId,
                                chapterIds = listOf(chapterId),
                                sourceLanguage = sourceLang,
                                targetLanguage = targetLang,
                                engineId = engineId,
                                bypassWarning = true,
                                priority = true
                            )
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.warn { "TTSV2ScreenSpec: Translation not available: ${e.message}" }
                    }
                }
                
                // Load chapter content
                viewModel.loadChapter(bookId, chapterId, readingParagraph)
            }
            
            // Configure Local Server TTS or Gradio TTS if enabled
            if (useLocalTTS && !alreadyLoaded) {
                Log.warn { "TTSV2ScreenSpec: Configuring Local Server TTS" }
                val localConfig = localTTSManager.config.value
                viewModel.adapter.useLocalTTS(localConfig)
                Log.warn { "TTSV2ScreenSpec: Local TTS configured: ${localConfig.serverUrl}" }
            } else if (useGradioTTS && activeGradioConfigId.isNotEmpty() && !alreadyLoaded) {
                Log.warn { "TTSV2ScreenSpec: Configuring Gradio TTS with config: $activeGradioConfigId" }
                val gradioTTSConfig = gradioTTSManager.getConfigByIdOrPreset(activeGradioConfigId)
                if (gradioTTSConfig != null) {
                    // Convert to v2 GradioConfig with original config for full functionality
                    val v2Config = GradioConfig(
                        id = gradioTTSConfig.id,
                        name = gradioTTSConfig.name,
                        spaceUrl = gradioTTSConfig.spaceUrl,
                        apiName = gradioTTSConfig.apiName,
                        enabled = gradioTTSConfig.enabled,
                        originalConfig = gradioTTSConfig  // Pass full config for parameters, apiType, etc.
                    )
                    // Use useGradioTTS which sets config and engine type together
                    viewModel.adapter.useGradioTTS(v2Config)
                    
                    // Enable chunk mode for Gradio TTS (merges paragraphs for better performance)
                    if (mergeWordsRemote > 0) {
                        viewModel.adapter.enableChunkMode(mergeWordsRemote)
                        Log.warn { "TTSV2ScreenSpec: Chunk mode enabled with $mergeWordsRemote words" }
                    }
                    
                    Log.warn { "TTSV2ScreenSpec: Gradio engine configured: ${gradioTTSConfig.name}" }
                } else {
                    Log.warn { "TTSV2ScreenSpec: Gradio config not found: $activeGradioConfigId" }
                }
            } else if (!useGradioTTS && !useLocalTTS && !alreadyLoaded) {
                // Native TTS - enable chunk mode if configured
                if (mergeWordsNative > 0) {
                    viewModel.adapter.enableChunkMode(mergeWordsNative)
                    Log.warn { "TTSV2ScreenSpec: Chunk mode enabled for native TTS with $mergeWordsNative words" }
                }
            }
            
            // Start background service for notification (Android only)
            serviceStarter.startService(bookId, chapterId, readingParagraph)
            
            // Load sentence highlight preference
            viewModel.adapter.setSentenceHighlight(sentenceHighlightEnabled)
        }
        
        // Watch for chapter changes (auto-next chapter)
        LaunchedEffect(state.chapter?.id) {
            val chapter = state.chapter ?: return@LaunchedEffect
            if (chapter.id == chapterId) return@LaunchedEffect // Skip initial chapter
            
            Log.warn { "TTSV2ScreenSpec: Chapter changed to ${chapter.id}" }
            
            // Clear and reload translation for new chapter
            viewModel.adapter.setTranslatedContent(null)
            
            try {
                val translations = getAllTranslationsUseCase.execute(chapter.id)
                if (translations.isNotEmpty()) {
                    val latestTranslation = translations.maxByOrNull { it.updatedAt }
                    latestTranslation?.let { translation ->
                        val translatedStrings = translation.translatedContent
                            .filterIsInstance<Text>()
                            .map { it.text }
                            .filter { it.isNotBlank() }
                        if (translatedStrings.isNotEmpty()) {
                            viewModel.adapter.setTranslatedContent(translatedStrings)
                            if (readTranslatedText) {
                                viewModel.adapter.setShowTranslation(true)
                            }
                        }
                    }
                } else if (readTranslatedText) {
                    // Automatically queue translation for the newly loaded chapter
                    val engineId = translationEnginesManager.get().id
                    val sourceLang = readerPreferences.translatorOriginLanguage().get()
                    val targetLang = readerPreferences.translatorTargetLanguage().get()
                    
                    Log.info { "TTSV2ScreenSpec: Auto-translating new chapter ${chapter.id}" }
                    translationService.queueChapters(
                        bookId = bookId,
                        chapterIds = listOf(chapter.id),
                        sourceLanguage = sourceLang,
                        targetLanguage = targetLang,
                        engineId = engineId,
                        bypassWarning = true,
                        priority = true
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.warn { "TTSV2ScreenSpec: Translation not available for chapter ${chapter.id}: ${e.message}" }
            }
            
            // Also pre-queue the next upcoming chapter for background translation
            if (readTranslatedText || autoTranslateNextChapter) {
                try {
                    val currentIndex = chapters.indexOfFirst { it.id == chapter.id }
                    if (currentIndex != -1 && currentIndex < chapters.size - 1) {
                        val nextChapter = chapters[currentIndex + 1]
                        val nextTranslations = getAllTranslationsUseCase.execute(nextChapter.id)
                        if (nextTranslations.isEmpty()) {
                            val engineId = translationEnginesManager.get().id
                            val sourceLang = readerPreferences.translatorOriginLanguage().get()
                            val targetLang = readerPreferences.translatorTargetLanguage().get()
                            
                            Log.info { "TTSV2ScreenSpec: Pre-translating next chapter ${nextChapter.id}" }
                            translationService.queueChapters(
                                bookId = bookId,
                                chapterIds = listOf(nextChapter.id),
                                sourceLanguage = sourceLang,
                                targetLanguage = targetLang,
                                engineId = engineId,
                                bypassWarning = true,
                                priority = false
                            )
                        }
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.warn { "TTSV2ScreenSpec: Failed to pre-queue next chapter translation: ${e.message}" }
                }
            }
            
            // Reset calibration for new chapter
            calibratedWPM = null
            isCalibrated = false
            lastParagraphStartTime = 0L
            lastParagraphWordCount = 0
            lastParagraphIndex = -1
            wpmHistory = emptyList()
        }
        
        // Watch for TTS engine and config changes (when user changes config in settings)
        var previousGradioConfigId by remember { mutableStateOf(activeGradioConfigId) }
        var previousUseGradioTTS by remember { mutableStateOf(useGradioTTS) }
        var previousUseLocalTTS by remember { mutableStateOf(useLocalTTS) }
        LaunchedEffect(activeGradioConfigId, useGradioTTS, useLocalTTS) {
            // Skip initial composition (values unchanged)
            val configChanged = previousGradioConfigId != activeGradioConfigId
            val useGradioChanged = previousUseGradioTTS != useGradioTTS
            val useLocalChanged = previousUseLocalTTS != useLocalTTS
            
            if (!configChanged && !useGradioChanged && !useLocalChanged) return@LaunchedEffect
            
            previousGradioConfigId = activeGradioConfigId
            previousUseGradioTTS = useGradioTTS
            previousUseLocalTTS = useLocalTTS
            
            Log.warn { "TTSV2ScreenSpec: TTS settings changed - config=$activeGradioConfigId, useGradio=$useGradioTTS, useLocal=$useLocalTTS" }
            
            if (useLocalTTS) {
                Log.warn { "TTSV2ScreenSpec: Switched to Local Server TTS" }
                viewModel.adapter.useLocalTTS(localTTSManager.config.value)
            } else if (useGradioTTS && activeGradioConfigId.isNotEmpty()) {
                val gradioTTSConfig = gradioTTSManager.getConfigByIdOrPreset(activeGradioConfigId)
                if (gradioTTSConfig != null) {
                    val v2Config = GradioConfig(
                        id = gradioTTSConfig.id,
                        name = gradioTTSConfig.name,
                        spaceUrl = gradioTTSConfig.spaceUrl,
                        apiName = gradioTTSConfig.apiName,
                        enabled = gradioTTSConfig.enabled,
                        originalConfig = gradioTTSConfig
                    )
                    // Use useGradioTTS which sets both config AND engine type
                    viewModel.adapter.useGradioTTS(v2Config)
                    
                    // Re-enable chunk mode if needed
                    if (mergeWordsRemote > 0) {
                        viewModel.adapter.enableChunkMode(mergeWordsRemote)
                    }
                    
                    Log.warn { "TTSV2ScreenSpec: Gradio engine updated to: ${gradioTTSConfig.name}" }
                }
            } else if (!useGradioTTS && !useLocalTTS) {
                // Switch back to native TTS
                viewModel.adapter.useNativeTTS()
                // Enable chunk mode for native TTS if configured
                if (mergeWordsNative > 0) {
                    viewModel.adapter.enableChunkMode(mergeWordsNative)
                    Log.warn { "TTSV2ScreenSpec: Switched to native TTS with chunk mode $mergeWordsNative words" }
                } else {
                    viewModel.adapter.disableChunkMode()
                    Log.warn { "TTSV2ScreenSpec: Switched to native TTS without chunk mode" }
                }
            }
        }
        
        // Watch for merge words changes (when user changes chunk word count in settings)
        var previousMergeWordsRemote by remember { mutableStateOf(mergeWordsRemote) }
        var previousMergeWordsNative by remember { mutableStateOf(mergeWordsNative) }
        
        // Watch for remote merge words changes (Gradio TTS)
        LaunchedEffect(mergeWordsRemote) {
            // Skip initial composition
            if (previousMergeWordsRemote == mergeWordsRemote) return@LaunchedEffect
            previousMergeWordsRemote = mergeWordsRemote
            
            Log.warn { "TTSV2ScreenSpec: Merge words remote changed to $mergeWordsRemote" }
            
            if (useGradioTTS && state.hasContent) {
                if (mergeWordsRemote > 0) {
                    // Re-enable chunk mode with new word count
                    viewModel.adapter.enableChunkMode(mergeWordsRemote)
                    Log.warn { "TTSV2ScreenSpec: Chunk mode re-enabled with $mergeWordsRemote words" }
                } else {
                    // Disable chunk mode
                    viewModel.adapter.disableChunkMode()
                    Log.warn { "TTSV2ScreenSpec: Chunk mode disabled" }
                }
            }
        }
        
        // Watch for native merge words changes (Native TTS)
        LaunchedEffect(mergeWordsNative) {
            // Skip initial composition
            if (previousMergeWordsNative == mergeWordsNative) return@LaunchedEffect
            previousMergeWordsNative = mergeWordsNative
            
            Log.warn { "TTSV2ScreenSpec: Merge words native changed to $mergeWordsNative" }
            
            if (!useGradioTTS && state.hasContent) {
                if (mergeWordsNative > 0) {
                    // Re-enable chunk mode with new word count
                    viewModel.adapter.enableChunkMode(mergeWordsNative)
                    Log.warn { "TTSV2ScreenSpec: Chunk mode re-enabled for native TTS with $mergeWordsNative words" }
                } else {
                    // Disable chunk mode
                    viewModel.adapter.disableChunkMode()
                    Log.warn { "TTSV2ScreenSpec: Chunk mode disabled for native TTS" }
                }
            }
        }
        
        // Auto-scroll to current paragraph/chunk only when it is NOT visible on screen
        // Prevents screen jumping on every single line, allowing comfortable reading while listening
        LaunchedEffect(currentParagraph, state.currentChunkIndex) {
            if (state.paragraphs.isNotEmpty() && currentParagraph < state.paragraphs.size) {
                delay(100)
                if (pageMode && pagerState != null) {
                    // Page mode: animate pager to current page if not already visible
                    val targetPage = if (chunkModeActive) {
                        state.currentChunkIndex.coerceIn(0, pagerState.pageCount - 1)
                    } else {
                        currentParagraph.coerceIn(0, pagerState.pageCount - 1)
                    }
                    if (pagerState.currentPage != targetPage) {
                        try {
                            pagerState.scrollToPageRespectingPolicy(targetPage)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            try { pagerState.scrollToPage(targetPage) } catch (_: Exception) {}
                        }
                    }
                } else {
                    // Scroll mode: only scroll list when current paragraph is NOT visible in the viewport
                    val layoutInfo = lazyListState.layoutInfo
                    val visibleItems = layoutInfo.visibleItemsInfo
                    val visibleItem = visibleItems.find { it.index == currentParagraph }
                    val isVisible = visibleItem != null &&
                        visibleItem.offset >= layoutInfo.viewportStartOffset &&
                        (visibleItem.offset + visibleItem.size * 0.5f) <= layoutInfo.viewportEndOffset

                    if (!isVisible) {
                        try {
                            lazyListState.animateScrollToItem(currentParagraph)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            try { lazyListState.scrollToItem(currentParagraph) } catch (_: Exception) {}
                        }
                    }
                }
            }
        }
        
        // WPM Calibration - rolling average
        val paragraphStartTime by viewModel.adapter.paragraphStartTime.collectAsState()
        LaunchedEffect(paragraphStartTime, currentParagraph, isPlaying) {
            if (state.paragraphs.isNotEmpty() && isPlaying && paragraphStartTime > 0) {
                if (lastParagraphIndex >= 0 && lastParagraphIndex != currentParagraph && 
                    lastParagraphStartTime > 0 && lastParagraphWordCount > 0) {
                    
                    val paragraphDuration = paragraphStartTime - lastParagraphStartTime
                    if (paragraphDuration > 300 && paragraphDuration < 60000) {
                        val measuredWPM = SentenceHighlighter.calculateCalibratedWPM(
                            lastParagraphWordCount,
                            paragraphDuration,
                            state.speed
                        )
                        wpmHistory = (wpmHistory + measuredWPM).takeLast(3)
                        calibratedWPM = wpmHistory.average().toFloat()
                        isCalibrated = true
                        viewModel.adapter.setCalibration(calibratedWPM, true)
                    }
                }
                
                lastParagraphIndex = currentParagraph
                lastParagraphStartTime = paragraphStartTime
                lastParagraphWordCount = if (currentParagraph < state.paragraphs.size) {
                    SentenceHighlighter.countTotalWords(state.paragraphs[currentParagraph])
                } else 0
            }
        }
        
        // Subscribe to ChapterNotifier for reactive chapter updates
        // This ensures TTS screen stays in sync when chapters are modified in the database
        // Performance: Uses changesForBookDebounced() to filter at source and debounce rapid changes
        LaunchedEffect(bookId) {
            chapterNotifier.changesForBookDebounced(bookId, debounceMs = 150).collect { change ->
                when (change) {
                    is ChapterNotifier.ChangeType.BookChaptersRefreshed -> {
                        Log.warn { "TTSV2ScreenSpec: ChapterNotifier - Chapters refreshed for book $bookId" }
                        // Reload chapters list for drawer
                        try {
                            chapters = chapterRepository.findChaptersByBookId(bookId)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.error { "TTSV2ScreenSpec: Failed to reload chapters: ${e.message}" }
                        }
                    }
                    is ChapterNotifier.ChangeType.ContentFetched -> {
                        if (change.chapterId == state.chapter?.id && !state.hasContent) {
                            Log.warn { "TTSV2ScreenSpec: ChapterNotifier - Content fetched for current chapter ${change.chapterId}" }
                            // Refresh content from controller
                            viewModel.adapter.refreshContent()
                        }
                    }
                    is ChapterNotifier.ChangeType.ChapterUpdated -> {
                        Log.warn { "TTSV2ScreenSpec: ChapterNotifier - Chapter ${change.chapterId} updated" }
                        // Reload chapters list
                        try {
                            chapters = chapterRepository.findChaptersByBookId(bookId)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.error { "TTSV2ScreenSpec: Failed to reload chapters: ${e.message}" }
                        }
                        // If current chapter was updated and has no content yet, refresh content
                        if (change.chapterId == state.chapter?.id && !state.hasContent) {
                            viewModel.adapter.refreshContent()
                        }
                    }
                    is ChapterNotifier.ChangeType.ChaptersUpdated -> {
                        Log.warn { "TTSV2ScreenSpec: ChapterNotifier - ${change.chapterIds.size} chapters updated" }
                        // Reload chapters list
                        try {
                            chapters = chapterRepository.findChaptersByBookId(bookId)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.error { "TTSV2ScreenSpec: Failed to reload chapters: ${e.message}" }
                        }
                        // If current chapter was updated and has no content yet, refresh content
                        if (change.chapterIds.contains(state.chapter?.id) && !state.hasContent) {
                            viewModel.adapter.refreshContent()
                        }
                    }
                    is ChapterNotifier.ChangeType.FullRefresh -> {
                        Log.warn { "TTSV2ScreenSpec: ChapterNotifier - Full refresh requested" }
                        try {
                            chapters = chapterRepository.findChaptersByBookId(bookId)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.error { "TTSV2ScreenSpec: Failed to reload chapters: ${e.message}" }
                        }
                    }
                    else -> {
                        // Handle other change types if needed
                    }
                }
            }
        }
        
        // Observe translation progress
        val translationProgress by translationService.translationProgress.collectAsState()
        LaunchedEffect(translationProgress) {
            val chapter = state.chapter ?: return@LaunchedEffect
            val progress = translationProgress[chapter.id] ?: return@LaunchedEffect
            
            if (progress.status == TranslationStatus.COMPLETED) {
                try {
                    val translations = getAllTranslationsUseCase.execute(chapter.id)
                    if (translations.isNotEmpty()) {
                        val latestTranslation = translations.maxByOrNull { it.updatedAt }
                        latestTranslation?.let { translation ->
                            val translatedStrings = translation.translatedContent
                                .filterIsInstance<Text>()
                                .map { it.text }
                                .filter { it.isNotBlank() }
                            if (translatedStrings.isNotEmpty()) {
                                viewModel.adapter.setTranslatedContent(translatedStrings)
                                if (readTranslatedText) {
                                    viewModel.adapter.setShowTranslation(true)
                                }
                            }
                        }
                    }
                    
                    // Auto-translate next chapter if enabled
                    if (autoTranslateNextChapter) {
                        val currentIndex = chapters.indexOfFirst { it.id == chapter.id }
                        if (currentIndex != -1 && currentIndex < chapters.size - 1) {
                            val nextChapter = chapters[currentIndex + 1]
                            val nextTranslations = getAllTranslationsUseCase.execute(nextChapter.id)
                            if (nextTranslations.isEmpty()) {
                                val engineId = translationEnginesManager.get().id
                                val sourceLang = readerPreferences.translatorOriginLanguage().get()
                                val targetLang = readerPreferences.translatorTargetLanguage().get()
                                
                                // Use priority = true to avoid cancelling existing mass translations
                                translationService.queueChapters(
                                    bookId = bookId,
                                    chapterIds = listOf(nextChapter.id),
                                    sourceLanguage = sourceLang,
                                    targetLanguage = targetLang,
                                    engineId = engineId,
                                    bypassWarning = true,
                                    priority = true  // Changed from false to true to avoid cancelling existing translations
                                )
                            }
                        }
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error { "TTSV2ScreenSpec: Failed to load translation: ${e.message}" }
                }
            }
        }
        
        // Sync sleep mode UI with timer state
        LaunchedEffect(sleepTimerState) {
            sleepTimerState?.let { timerState ->
                sleepModeEnabled = timerState.isEnabled
                if (timerState.remainingTimeMs > 0) {
                    sleepTimeMinutes = (timerState.remainingTimeMs / 60000).toInt().coerceAtLeast(1)
                }
            }
        }
        
        // Content filter changes are applied on next chapter load
        // No need to watch for changes during TTS playback as it would interrupt reading
        
        // Save TTS state periodically for process death recovery
        LaunchedEffect(state.chapter?.id, currentParagraph, isPlaying) {
            if (state.chapter != null) {
                // Debounce state saving to avoid excessive writes
                delay(500)
                processStateManager.saveTTSState(
                    TTSProcessState(
                        bookId = bookId,
                        chapterId = state.chapter?.id ?: chapterId,
                        sourceId = sourceId,
                        readingParagraph = currentParagraph,
                        wasPlaying = isPlaying,
                        timestamp = currentTimeToLong()
                    )
                )
            }
        }
        
        // Track reading time - records time spent in TTS screen
        DisposableEffect(key1 = Unit) {
            val startTime = currentTimeToLong()
            
            onDispose {
                val endTime = currentTimeToLong()
                val durationMillis = endTime - startTime
                
                // Only track if user spent at least 5 seconds listening (to avoid accidental opens)
                if (durationMillis >= 5000) {
                    scope.launch {
                        try {
                            trackReadingProgressUseCase.trackReadingTime(durationMillis)
                            
                            // Also update reading streak
                            trackReadingProgressUseCase.updateReadingStreak(endTime)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.error { "Failed to track TTS reading time" }
                        }
                    }
                }
            }
        }
        
        // Cleanup on dispose - only cleanup ViewModel resources, NOT the controller
        // The controller state should persist while the service is running
        DisposableEffect(Unit) {
            onDispose {
                // Don't call viewModel.onCleared() as it would reset the controller
                // The controller is managed by the service lifecycle
                Log.warn { "TTSV2ScreenSpec: Screen disposed, keeping controller state" }
                // Clear process state when user intentionally leaves the screen
                processStateManager.clearTTSState()
            }
        }

        
        // Create CommonTTSScreenState from v2 state
        val screenState by remember(
            state, currentParagraph, previousParagraph, isPlaying, isLoading,
            sleepTimerState, calibratedWPM, isCalibrated, paragraphStartTime, sentenceHighlightEnabled,
            selectedPiperModel, fullScreenMode
        ) {
            derivedStateOf {
                CommonTTSScreenState(
                    currentReadingParagraph = currentParagraph,
                    previousReadingParagraph = previousParagraph,
                    isPlaying = isPlaying,
                    isLoading = isLoading,
                    content = state.paragraphs,
                    translatedContent = state.translatedParagraphs,
                    showTranslation = state.showTranslation,
                    bilingualMode = state.bilingualMode,
                    chapterName = state.chapter?.name ?: "",
                    bookTitle = state.book?.title ?: "",
                    speechSpeed = state.speed,
                    autoNextChapter = state.autoNextChapter,
                    fullScreenMode = fullScreenMode,
                    cachedParagraphs = emptySet(),
                    loadingParagraphs = emptySet(),
                    showCacheIndicators = false, // Don't show cache indicators (green checkmarks) in v2
                    sleepTimeRemaining = sleepTimerState?.remainingTimeMs ?: 0L,
                    sleepModeEnabled = sleepTimerState?.isEnabled == true,
                    selectedVoiceModel = selectedPiperModel.takeIf { it.isNotEmpty() },
                    currentEngine = when (state.engineType) {
                        EngineType.NATIVE -> "Native TTS"
                        EngineType.GRADIO -> "Gradio TTS"
                        EngineType.LOCAL -> "Local Server TTS"
                    },
                    availableEngines = listOf("Native TTS", "Gradio TTS", "Local Server TTS"),
                    isTTSReady = state.isEngineReady,
                    paragraphStartTime = paragraphStartTime,
                    sentenceHighlightEnabled = sentenceHighlightEnabled,
                    calibratedWPM = calibratedWPM,
                    isCalibrated = isCalibrated,
                    mergedChunkParagraphs = state.currentChunkParagraphs,
                    isMergingEnabled = state.chunkModeEnabled,
                    currentMergedChunkIndex = state.currentChunkIndex,
                    totalMergedChunks = state.totalChunks,
                    allChunksParagraphIndices = state.allChunksParagraphIndices,
                    usingCachedAudio = state.isUsingCachedAudio
                )
            }
        }
        
        // Create actions - use derivedStateOf for state-dependent actions
        val actions = object : CommonTTSActions {
            override fun onPlay() { 
                // Restart service for notification when playing
                val chId = state.chapter?.id ?: chapterId
                serviceStarter.startService(bookId, chId, state.currentParagraphIndex)
                viewModel.adapter.play() 
            }
            override fun onPause() { viewModel.adapter.pause() }
            override fun onNextParagraph() {
                if (state.chunkModeEnabled) {
                    viewModel.adapter.nextChunk()
                } else {
                    viewModel.adapter.nextParagraph()
                }
            }
            override fun onPreviousParagraph() {
                if (state.chunkModeEnabled) {
                    viewModel.adapter.previousChunk()
                } else {
                    viewModel.adapter.previousParagraph()
                }
            }
            override fun onNextChapter() { viewModel.adapter.nextChapter() }
            override fun onPreviousChapter() { viewModel.adapter.previousChapter() }
            override fun onParagraphClick(index: Int) {
                viewModel.adapter.jumpToParagraph(index)
                // Bring the tapped paragraph to the top, so reading on is tap-by-tap instead of swiping.
                // Auto-follow only scrolls when the current paragraph is off screen, and a tapped one never is.
                if (!pageMode) scope.launch { lazyListState.animateScrollToItem(index) }
            }
            override fun onToggleBilingualMode() { viewModel.adapter.toggleBilingualMode() }
            override fun onToggleTranslation() {
                val newShow = !state.showTranslation
                readerPreferences.useTTSWithTranslatedText().set(newShow)
                viewModel.adapter.setShowTranslation(newShow)
                if (newShow && state.translatedParagraphs.isNullOrEmpty()) {
                    val chId = state.chapter?.id ?: chapterId
                    scope.launch {
                        try {
                            val translations = getAllTranslationsUseCase.execute(chId)
                            if (translations.isNotEmpty()) {
                                val latest = translations.maxByOrNull { it.updatedAt }
                                val strings = latest?.translatedContent?.filterIsInstance<Text>()?.map { it.text }?.filter { it.isNotBlank() }
                                if (!strings.isNullOrEmpty()) {
                                    viewModel.adapter.setTranslatedContent(strings)
                                    viewModel.adapter.setShowTranslation(true)
                                }
                            } else {
                                val engineId = translationEnginesManager.get().id
                                val sourceLang = readerPreferences.translatorOriginLanguage().get()
                                val targetLang = readerPreferences.translatorTargetLanguage().get()
                                translationService.queueChapters(
                                    bookId = bookId,
                                    chapterIds = listOf(chId),
                                    sourceLanguage = sourceLang,
                                    targetLanguage = targetLang,
                                    engineId = engineId,
                                    bypassWarning = true,
                                    priority = true
                                )
                            }
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.error { "TTSV2ScreenSpec: Failed on onToggleTranslation: ${e.message}" }
                        }
                    }
                }
            }
            override fun onToggleFullScreen() { displayMode = displayMode.toggleFullscreen() }
            override fun onSpeedChange(speed: Float) { viewModel.adapter.setSpeed(speed) }
            override fun onAutoNextChange(enabled: Boolean) { viewModel.adapter.setAutoNextChapter(enabled) }
            override fun onOpenSettings() { scope.launch { settingsDrawerState.openRespectingPolicy() } }
            override fun onSelectVoice() { showVoiceSelection = true }
            override fun onSelectEngine(engine: String) { showEngineSettings = true }
        }
        
        // Sorted chapters for drawer
        val sortedChapters by remember(chapters, chaptersAscending) {
            derivedStateOf { if (chaptersAscending) chapters else chapters.asReversed() }
        }
        
        val drawerScrollState = rememberLazyListState()
        
        // Scroll to current chapter when drawer opens
        LaunchedEffect(drawerState.targetValue) {
            if (state.chapter != null && drawerState.targetValue == DrawerValue.Open && chapters.isNotEmpty()) {
                val index = sortedChapters.indexOfFirst { it.id == state.chapter?.id }
                if (index != -1) {
                    scope.launch {
                        drawerScrollState.scrollToItem(
                            index,
                            -drawerScrollState.layoutInfo.viewportEndOffset / 2
                        )
                    }
                }
            }
        }
        
        // Main UI with Settings Drawer (right-side) and Chapter Drawer (left-side)
        TTSSettingsDrawer(
            drawerState = settingsDrawerState,
            useCustomColors = useCustomColors,
            customBackgroundColor = customBackgroundColor,
            customTextColor = customTextColor,
            currentParagraphColor = currentParagraphColor,
            currentParagraphHighlightColor = currentParagraphHighlightColor,
            otherTextColor = otherTextColor,
            fontSize = fontSize,
            textAlignment = textAlignment,
            sleepModeEnabled = sleepModeEnabled,
            sleepTimeMinutes = sleepTimeMinutes,
            speechSpeed = state.speed,
            speechPitch = state.pitch,
            autoNextChapter = state.autoNextChapter,
            pauseOnExit = pauseOnExit,
            pageMode = pageMode,
            immersiveMode = immersiveMode,
            useGradioTTS = useGradioTTS,
            currentEngineName = when (state.engineType) {
                EngineType.NATIVE -> "Native TTS"
                EngineType.GRADIO -> "Gradio TTS"
                EngineType.LOCAL -> "Local Server TTS"
            },
            readTranslatedText = readTranslatedText,
            hasTranslation = state.hasTranslation,
            sentenceHighlightEnabled = sentenceHighlightEnabled,
            contentFilterEnabled = contentFilterEnabled,
            contentFilterPatterns = contentFilterPatterns,
            onUseCustomColorsChange = { 
                useCustomColors = it
                scope.launch { readerPreferences.ttsUseCustomColors().set(it) }
            },
            onBackgroundColorChange = { color ->
                customBackgroundColor = color
                scope.launch { readerPreferences.ttsBackgroundColor().set(color.toArgb().toLong()) }
            },
            onTextColorChange = { color ->
                customTextColor = color
                scope.launch { readerPreferences.ttsTextColor().set(color.toArgb().toLong()) }
            },
            onCurrentParagraphColorChange = { color ->
                currentParagraphColor = color
                scope.launch { readerPreferences.ttsCurrentParagraphColor().set(color.toArgb().toLong()) }
            },
            onCurrentParagraphHighlightColorChange = { color ->
                currentParagraphHighlightColor = color
                scope.launch { readerPreferences.ttsCurrentParagraphHighlightColor().set(color.toArgb().toLong()) }
            },
            onOtherTextColorChange = { color ->
                otherTextColor = color
                scope.launch { readerPreferences.ttsOtherTextColor().set(color.toArgb().toLong()) }
            },
            onFontSizeChange = { 
                fontSize = it
                scope.launch { readerPreferences.ttsFontSize().set(it) }
            },
            onTextAlignmentChange = { alignment ->
                textAlignment = alignment
                val prefAlignment = when (alignment) {
                    TextAlign.Start -> ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment.Left
                    TextAlign.Center -> ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment.Center
                    TextAlign.End -> ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment.Right
                    TextAlign.Justify -> ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment.Justify
                    else -> ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment.Left
                }
                scope.launch { readerPreferences.ttsTextAlignment().set(prefAlignment) }
            },
            onSleepModeChange = { enabled ->
                sleepModeEnabled = enabled
                scope.launch { readerPreferences.sleepMode().set(enabled) }
                if (enabled) {
                    viewModel.startSleepTimer(sleepTimeMinutes)
                } else {
                    viewModel.cancelSleepTimer()
                }
            },
            onSleepTimeChange = { minutes ->
                sleepTimeMinutes = minutes
                scope.launch { readerPreferences.sleepTime().set(minutes.toLong()) }
                if (sleepModeEnabled) {
                    viewModel.startSleepTimer(minutes)
                }
            },
            onSpeedChange = { viewModel.adapter.setSpeed(it) },
            onPitchChange = { viewModel.adapter.setPitch(it) },
            onAutoNextChange = { enabled -> viewModel.adapter.setAutoNextChapter(enabled) },
            onCoquiTTSChange = { enabled ->
                if (enabled && !isGradioConfigured) {
                    showEngineSettings = true
                    scope.launch { settingsDrawerState.closeRespectingPolicy() }
                } else if (isGradioConfigured) {
                    scope.launch { appPreferences.useGradioTTS().set(enabled) }
                    if (enabled) {
                        val gradioTTSConfig = gradioTTSManager.getConfigByIdOrPreset(activeGradioConfigId)
                        if (gradioTTSConfig != null) {
                            val v2Config = GradioConfig(
                                id = gradioTTSConfig.id,
                                name = gradioTTSConfig.name,
                                spaceUrl = gradioTTSConfig.spaceUrl,
                                apiName = gradioTTSConfig.apiName,
                                enabled = gradioTTSConfig.enabled,
                                originalConfig = gradioTTSConfig
                            )
                            viewModel.adapter.useGradioTTS(v2Config)
                            val mergeWordCount = readerPreferences.ttsMergeWordsRemote().get()
                            if (mergeWordCount > 0) {
                                viewModel.adapter.enableChunkMode(mergeWordCount)
                            }
                        }
                    } else {
                        viewModel.adapter.useNativeTTS()
                    }
                }
            },
            onReadTranslatedTextChange = { enabled ->
                viewModel.adapter.setShowTranslation(enabled)
                scope.launch { readerPreferences.useTTSWithTranslatedText().set(enabled) }
            },
            onSentenceHighlightChange = { enabled ->
                sentenceHighlightEnabled = enabled
                viewModel.adapter.setSentenceHighlight(enabled)
                scope.launch { readerPreferences.ttsSentenceHighlight().set(enabled) }
            },
            onPageModeChange = { enabled -> pageMode = enabled },
            onImmersiveModeChange = { enabled ->
                immersiveMode = enabled
                readerPreferences.ttsImmersiveMode().set(enabled)
                displayMode = if (enabled) TTSDisplayMode.Fullscreen else TTSDisplayMode.Standard
            },
            onPauseOnExitChange = { enabled ->
                pauseOnExit = enabled
                readerPreferences.ttsPauseOnExit().set(enabled)
            },
            onContentFilterEnabledChange = { enabled ->
                contentFilterEnabled = enabled
                scope.launch { readerPreferences.contentFilterEnabled().set(enabled) }
            },
            onContentFilterPatternsChange = { patterns ->
                contentFilterPatterns = patterns
                scope.launch { readerPreferences.contentFilterPatterns().set(patterns) }
            },
            onOpenEngineSettings = {
                showEngineSettings = true
                scope.launch { settingsDrawerState.closeRespectingPolicy() }
            },
            onSelectVoice = {
                showVoiceSelection = true
                scope.launch { settingsDrawerState.closeRespectingPolicy() }
            },
            onNavigateToTextReplacement = {
                scope.launch { 
                    settingsDrawerState.closeRespectingPolicy()
                    navController.navigate(NavigationRoutes.textReplacement)
                }
            },
            onClose = {
                scope.launch { settingsDrawerState.closeRespectingPolicy() }
            }
        ) {
        // Main UI with Chapter Drawer
        IModalDrawer(
            state = drawerState,
            sheetContent = {
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(initialOffsetY = { -it }),
                    exit = slideOutVertically(targetOffsetY = { -it })
                ) {
                    TTSV2ScreenDrawer(
                        onReverseIcon = { chaptersAscending = !chaptersAscending },
                        onChapter = { ch ->
                            val wasPlaying = isPlaying
                            scope.launch {
                                drawerState.closeRespectingPolicy()
                                
                                // Clear translation state
                                viewModel.adapter.setTranslatedContent(null)
                                viewModel.adapter.setShowTranslation(false)
                                
                                // Load translation for new chapter
                                var translatedStringsToUse: List<String>? = null
                                try {
                                    val translations = getAllTranslationsUseCase.execute(ch.id)
                                    if (translations.isNotEmpty()) {
                                        val latestTranslation = translations.maxByOrNull { it.updatedAt }
                                        latestTranslation?.let { translation ->
                                            val translatedStrings = translation.translatedContent
                                                .filterIsInstance<Text>()
                                                .map { it.text }
                                                .filter { it.isNotBlank() }
                                            if (translatedStrings.isNotEmpty()) {
                                                translatedStringsToUse = translatedStrings
                                                viewModel.adapter.setTranslatedContent(translatedStrings)
                                                if (readTranslatedText) {
                                                    viewModel.adapter.setShowTranslation(true)
                                                }
                                            }
                                        }
                                    }
                                } catch (e: kotlinx.coroutines.CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    // Translation not available
                                }
                                
                                // Load new chapter
                                viewModel.loadChapter(bookId, ch.id, 0)
                                
                                // Resume playback if was playing
                                if (wasPlaying) {
                                    delay(500) // Wait for content to load
                                    viewModel.adapter.play()
                                }
                            }
                        },
                        chapter = state.chapter,
                        chapters = sortedChapters,
                        drawerScrollState = drawerScrollState,
                        onMap = { drawer ->
                            scope.launch {
                                try {
                                    val index = sortedChapters.indexOfFirst { it.id == state.chapter?.id }
                                    if (index != -1) {
                                        drawer.scrollToItem(
                                            index,
                                            -drawer.layoutInfo.viewportEndOffset / 2
                                        )
                                    }
                                } catch (e: Throwable) {
                                    // Ignore scroll errors
                                }
                            }
                        }
                    )
                }
            }
        ) {

        IScaffold(
            topBar = {
                if (!fullScreenMode) {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (state.chapter != null) {
                                    Text(
                                        text = state.chapter?.name ?: "",
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                                if (useGradioTTS && (isLoading || state.playbackState == ireader.domain.services.tts_service.v2.PlaybackState.LOADING)) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            TopAppBarBackButton(onClick = leavePlayer)
                        },
                        actions = {
                            IconButton(onClick = actions::onToggleFullScreen) {
                                val standard = displayMode == TTSDisplayMode.Standard
                                Icon(
                                    imageVector = if (standard) Icons.Default.Fullscreen else Icons.Default.FullscreenExit,
                                    contentDescription = localizeHelper.localize(
                                        if (standard) Res.string.fullscreen else Res.string.exit_fullscreen
                                    )
                                )
                            }
                            // Translate current chapter button
                            IconButton(
                                onClick = {
                                    val chapter = state.chapter ?: return@IconButton
                                    if (isTranslatingChapter) return@IconButton
                                    
                                    scope.launch {
                                        isTranslatingChapter = true
                                        try {
                                            val engineId = translationEnginesManager.get().id
                                            val sourceLang = readerPreferences.translatorOriginLanguage().get()
                                            val targetLang = readerPreferences.translatorTargetLanguage().get()
                                            
                                            translationService.queueChapters(
                                                bookId = bookId,
                                                chapterIds = listOf(chapter.id),
                                                sourceLanguage = sourceLang,
                                                targetLanguage = targetLang,
                                                engineId = engineId,
                                                bypassWarning = true,
                                                priority = true
                                            )
                                        } finally {
                                            isTranslatingChapter = false
                                        }
                                    }
                                },
                                enabled = state.chapter != null && !isTranslatingChapter
                            ) {
                                if (isTranslatingChapter) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Translate,
                                        contentDescription = localizeHelper.localize(Res.string.translate_chapter),
                                        tint = if (state.hasTranslation) 
                                            MaterialTheme.colorScheme.primary 
                                        else 
                                            LocalContentColor.current
                                    )
                                }
                            }
                            
                            // Download chapter audio button (only for Gradio TTS when caching is enabled)
                            if (useGradioTTS && readerPreferences.ttsChapterCacheEnabled().get()) {
                                val cacheDays = readerPreferences.ttsChapterCacheDays().get()
                                
                                IconButton(
                                    onClick = {
                                        val chapter = state.chapter ?: return@IconButton
                                        val book = state.book ?: return@IconButton
                                        
                                        if (isDownloading) {
                                            // If already downloading, cancel it
                                            downloadManager.cancel()
                                        } else if (isChapterCached) {
                                            // If already cached, remove from cache
                                            chapterCache.removeEntry(chapter.id)
                                            chapterCache.removeAllChunksForChapter(chapter.id)
                                        } else {
                                            // Start download using chunks
                                            val paragraphs = if (state.showTranslation && state.translatedParagraphs != null) {
                                                state.translatedParagraphs!!
                                            } else {
                                                state.paragraphs
                                            }
                                            
                                            if (paragraphs.isNotEmpty()) {
                                                val mergeWordCount = readerPreferences.ttsMergeWordsRemote().get()
                                                val mergedChunks = if (mergeWordCount > 0) {
                                                    TTSTextMerger.mergeParagraphs(paragraphs, mergeWordCount)
                                                } else {
                                                    paragraphs.mapIndexed { index, text ->
                                                        TTSTextMerger.MergedChunk(
                                                            mergedText = text,
                                                            originalParagraphIndices = listOf(index),
                                                            wordCount = text.split("\\s+".toRegex()).size
                                                        )
                                                    }
                                                }
                                                
                                                val chunksToDownload = mergedChunks.mapIndexed { index, chunk ->
                                                    TTSChapterDownloadManager.ChunkInfo(
                                                        index = index,
                                                        text = chunk.mergedText,
                                                        paragraphIndices = chunk.originalParagraphIndices
                                                    )
                                                }
                                                
                                                // Start chunk download
                                                downloadManager.startChunkDownload(
                                                    chapterId = chapter.id,
                                                    chapterName = chapter.name,
                                                    bookTitle = book.title,
                                                    chunks = chunksToDownload,
                                                    generateAudio = { text, index ->
                                                        viewModel.adapter.generateAudioForText(text)
                                                    },
                                                    onChunkComplete = { chunkIndex, audioData, paragraphIndices ->
                                                        chapterCache.cacheChunkAudio(
                                                            chapterId = chapter.id,
                                                            chunkIndex = chunkIndex,
                                                            audioData = audioData,
                                                            engineId = activeGradioConfigId,
                                                            cacheDays = cacheDays,
                                                            paragraphIndices = paragraphIndices
                                                        )
                                                    },
                                                    onComplete = {
                                                        Log.warn { "TTSV2: All ${chunksToDownload.size} chunks cached for chapter ${chapter.id}" }
                                                    },
                                                    onError = { error ->
                                                        Log.error { "TTSV2: Download failed: $error" }
                                                    }
                                                )
                                            }
                                        }
                                    },
                                    enabled = state.chapter != null && !isLoading
                                ) {
                                    when {
                                        isDownloading -> {
                                            if (downloadState == TTSChapterDownloadManager.DownloadState.PAUSED) {
                                                Icon(
                                                    Icons.Default.PlayArrow,
                                                    contentDescription = localizeHelper.localize(Res.string.resume_download),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            } else {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(24.dp),
                                                    strokeWidth = 2.dp,
                                                    progress = { downloadProgress?.progressFraction ?: 0f }
                                                )
                                            }
                                        }
                                        isChapterCached -> {
                                            Icon(
                                                Icons.Default.DownloadDone,
                                                contentDescription = if (isChapterFullyCached) 
                                                    "Chapter Fully Cached (tap to remove)" 
                                                else 
                                                    "Chapter Partially Cached (tap to remove)",
                                                tint = if (isChapterFullyCached) 
                                                    MaterialTheme.colorScheme.primary 
                                                else 
                                                    MaterialTheme.colorScheme.tertiary
                                            )
                                        }
                                        else -> {
                                            Icon(
                                                Icons.Default.Download,
                                                contentDescription = localizeHelper.localize(Res.string.download_chapter_audio),
                                                tint = LocalContentColor.current
                                            )
                                        }
                                    }
                                }
                            }
                            
                            // Sleep timer button
                            IconButton(onClick = { showSleepTimerDialog = true }) {
                                BadgedBox(
                                    badge = {
                                        if (sleepTimerState?.isEnabled == true) {
                                            Badge { Text(sleepTimerState?.remainingMinutes?.toString() ?: "") }
                                        }
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Timer,
                                        contentDescription = localizeHelper.localize(Res.string.sleep_timer),
                                        tint = if (sleepTimerState?.isEnabled == true)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (fullScreenMode) PaddingValues(0.dp) else paddingValues)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Content area
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        TTSContentDisplay(
                            state = screenState,
                            actions = actions,
                            lazyListState = lazyListState,
                            backgroundColor = resolvedBackgroundColor,
                            textColor = resolvedTextColor, // Legacy
                            currentParagraphColor = if (useCustomColors) currentParagraphColor else Color.Unspecified,
                            currentParagraphHighlightColor = if (useCustomColors) currentParagraphHighlightColor else Color.Transparent,
                            otherTextColor = if (useCustomColors) otherTextColor else Color.Unspecified,
                            highlightColor = MaterialTheme.colorScheme.primaryContainer,
                            fontSize = fontSize,
                            textAlignment = textAlignment,
                            isTabletOrDesktop = isTabletOrDesktop,
                            pageMode = pageMode,
                            pagerState = pagerState,
                            modifier = Modifier.fillMaxSize().then(fullscreenModifier)
                        )
                    }
                    
                    // Compact Spotify-like player at bottom (hidden in fullscreen)
                    if (!fullScreenMode) {
                        SpotifyLikeTTSPlayer(
                            isPlaying = isPlaying,
                            onPreviousChapter = {
                                viewModel.adapter.previousChapter()
                            },
                            onPrevious = {
                                if (state.chunkModeEnabled) {
                                    viewModel.adapter.previousChunk()
                                } else {
                                    viewModel.adapter.previousParagraph()
                                }
                            },
                            onPlayPause = {
                                if (isPlaying) {
                                    viewModel.adapter.pause()
                                } else {
                                    val chId = state.chapter?.id ?: chapterId
                                    serviceStarter.startService(bookId, chId, state.currentParagraphIndex)
                                    viewModel.adapter.play()
                                }
                            },
                            onNext = {
                                if (state.chunkModeEnabled) {
                                    viewModel.adapter.nextChunk()
                                } else {
                                    viewModel.adapter.nextParagraph()
                                }
                            },
                            onNextChapter = {
                                viewModel.adapter.nextChapter()
                            },
                            onSettings = {
                                scope.launch { settingsDrawerState.openRespectingPolicy() }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                
                // Engine Settings Screen (overlay)
                if (showEngineSettings) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { showEngineSettings = false }
                    ) {
                        TTSEngineSettingsScreen(
                            isDesktop = isTabletOrDesktop,
                            onDismiss = { showEngineSettings = false },
                            onNavigateToTTSManager = {
                                showEngineSettings = false
                                navController.navigate(NavigationRoutes.ttsEngineManager)
                            }
                        )
                    }
                }
                
                // Voice Selection Screen (overlay)
                if (showVoiceSelection) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { showVoiceSelection = false }
                    ) {
                        TTSVoiceSelectionScreen(
                            isDesktop = isTabletOrDesktop,
                            onDismiss = { showVoiceSelection = false }
                        )
                    }
                }
            }
        }
        } // Close IModalDrawer
        } // Close TTSSettingsDrawer
        
        // Sleep timer dialog
        if (showSleepTimerDialog) {
            SleepTimerDialog(
                currentState = sleepTimerState,
                onStart = { minutes -> viewModel.startSleepTimer(minutes) },
                onCancel = { viewModel.cancelSleepTimer() },
                onDismiss = { showSleepTimerDialog = false }
            )
        }
    }
}


/**
 * TTS V2 Screen Drawer - Chapter selection drawer
 */
@Composable
private fun TTSV2ScreenDrawer(
    modifier: Modifier = Modifier,
    chapter: Chapter?,
    onChapter: (chapter: Chapter) -> Unit,
    chapters: List<Chapter>,
    onReverseIcon: () -> Unit,
    drawerScrollState: LazyListState,
    onMap: (LazyListState) -> Unit,
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Column(
        modifier = modifier.fillMaxWidth(0.9f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(5.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            BigSizeTextComposable(
                text = localize(Res.string.content),
                modifier = Modifier.align(Alignment.Center)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppIconButton(
                    imageVector = Icons.Filled.Place,
                    contentDescription = localize(Res.string.find_current_chapter),
                    onClick = { onMap(drawerScrollState) }
                )
                AppIconButton(
                    imageVector = Icons.Default.Sort,
                    contentDescription = localize(Res.string.reverse),
                    onClick = { onReverseIcon() }
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))
        HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 1.dp)
        
        IVerticalFastScroller(listState = drawerScrollState) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = drawerScrollState
            ) {
                items(
                    count = chapters.size,
                    key = { index -> chapters[index].id }  // Stable key for better recomposition
                ) { index ->
                    ChapterRow(
                        modifier = Modifier,
                        chapter = chapters[index],
                        onItemClick = { onChapter(chapters[index]) },
                        isLastRead = chapter?.id == chapters[index].id,
                    )
                }
            }
        }
        
        if (chapters.isEmpty()) {
            Text(
                text = localizeHelper.localize(Res.string.no_chapters_available),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
